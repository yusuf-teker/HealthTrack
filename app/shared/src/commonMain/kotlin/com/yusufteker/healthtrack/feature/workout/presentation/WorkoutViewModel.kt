package com.yusufteker.healthtrack.feature.workout.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import com.yusufteker.healthtrack.core.model.DailyStepTelemetry
import com.yusufteker.healthtrack.core.model.HealthReminderType
import com.yusufteker.healthtrack.core.model.QuickWorkoutShortcut
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.SyncStatus
import com.yusufteker.healthtrack.core.model.WorkoutDurationEstimator
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutQuickShortcutsConfig
import com.yusufteker.healthtrack.core.model.WorkoutTelemetryHelper
import com.yusufteker.healthtrack.core.model.WorkoutTitleFormatter
import com.yusufteker.healthtrack.core.model.toDeviceHealthSnapshot
import com.yusufteker.healthtrack.core.network.AiQuotaExceededException
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.network.formatActionableApiError
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.QuickShortcutsResolver
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.sync.WorkoutProgramGenerator
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.sync.WorkoutActivityRange
import kotlinx.datetime.LocalDate
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class WorkoutViewModel(
    private val database: HealthDatabase,
    private val apiClient: HealthApiClient,
    private val tokenStorage: TokenStorage,
    private val syncEngine: SyncEngine,
    private val deviceHealthSyncManager: DeviceHealthSyncManager
) : ViewModel() {

    private val profilePrefs = tokenStorage.profile
    private val reminderPrefs = tokenStorage.reminders
    private val popupPrefs = tokenStorage.popups
    private val deviceSyncPrefs = tokenStorage.deviceSync
    private val nutritionPrefs = tokenStorage.nutrition

    private val _state = MutableStateFlow(
        WorkoutState(
            userWeightKg = profilePrefs.getWeight().takeIf { it > 0.0 } ?: 75.0,
            reminderFrequency = reminderPrefs.getWorkoutReminderFrequency()
        )
    )
    val state: StateFlow<WorkoutState> = _state.asStateFlow()

    private val _effects = Channel<WorkoutEffect>(Channel.BUFFERED)
    val effects: Flow<WorkoutEffect> = _effects.receiveAsFlow()

    private var workoutObservationJob: Job? = null
    private var allWorkoutsObservationJob: Job? = null
    private var foodObservationJob: Job? = null
    private var weightObservationJob: Job? = null
    private var programObservationJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                nutritionPrefs.workoutQuickShortcutsFlow,
                LocalizationManager.languageFlow
            ) { config, lang -> config to lang }.collect { (config, lang) ->
                _state.update { current ->
                    current.copy(
                        workoutShortcutsConfig = config,
                        quickWorkouts = QuickShortcutsResolver.resolveQuickWorkouts(
                            allWorkouts = current.allWorkouts,
                            config = config,
                            language = lang
                        ),
                        quickWorkoutCandidates = QuickShortcutsResolver.collectWorkoutCandidates(
                            allWorkouts = current.allWorkouts,
                            language = lang
                        )
                    )
                }
            }
        }
        viewModelScope.launch {
            combine(
                deviceSyncPrefs.hasConnectedDeviceFlow,
                deviceSyncPrefs.isHuaweiConnectedFlow,
                popupPrefs.workoutDeviceTipDismissedFlow
            ) { dev, hw, dismissed ->
                !(dev || hw) && !dismissed
            }.collect { showTip ->
                _state.update {
                    it.copy(showWatchConnectTip = showTip)
                }
            }
        }
        viewModelScope.launch {
            tokenStorage.sessionFlow
                .distinctUntilChangedBy { it.hasActiveSession to it.userId }
                .collect { session ->
                    if (session.hasActiveSession && session.userId != 0) {
                        _state.update {
                            it.copy(
                                isGuest = session.isGuest,
                                aiQuota = if (session.isGuest) null else it.aiQuota
                            )
                        }
                        observeWorkoutsAndCalories(session.userId, _state.value.selectedDate)
                        observeAllWorkoutsHistory(session.userId)
                        observeWeight(session.userId)
                        observeActiveProgram(session.userId)
                        refreshAiQuota()
                        refreshPendingSharedProgramsCount()
                        syncHuaweiSilentlyIfConnected()
                    } else {
                        workoutObservationJob?.cancel()
                        allWorkoutsObservationJob?.cancel()
                        foodObservationJob?.cancel()
                        weightObservationJob?.cancel()
                        programObservationJob?.cancel()
                        _state.value = WorkoutState()
                    }
                }
        }
    }

    private fun guestAiRequiredMessage(): String = trEn(
        "AI analizini kullanmak için ücretsiz hesap oluşturun veya giriş yapın (günlük 3 ücretsiz AI hakkı).",
        "Create a free account or sign in to use AI analysis (includes 3 free daily AI analyses)."
    )

    private fun refreshAiQuota() {
        val hasCustomKey = !profilePrefs.getCustomGeminiApiKey().isNullOrBlank()
        val isGuest = tokenStorage.isGuest()
        _state.update {
            it.copy(
                hasCustomGeminiKey = hasCustomKey,
                isGuest = isGuest,
                aiQuota = if (isGuest) null else it.aiQuota
            )
        }
        if (hasCustomKey || !tokenStorage.isAuthenticated()) return
        viewModelScope.launch {
            apiClient.getAiQuota().onSuccess { quota ->
                _state.update { it.copy(aiQuota = quota) }
            }
        }
    }

    private fun refreshPendingSharedProgramsCount() {
        if (tokenStorage.isGuest() || !tokenStorage.isAuthenticated()) return
        viewModelScope.launch {
            apiClient.getSharedWorkoutPrograms().onSuccess { overview ->
                _state.update { it.copy(pendingSharedProgramsCount = overview.pendingCount) }
            }
        }
    }

    fun onIntent(intent: WorkoutIntent) {
        when (intent) {
            is WorkoutIntent.OnDateChanged -> {
                _state.update { it.copy(selectedDate = intent.newDate) }
                val userId = tokenStorage.getUserId()
                if (userId != 0) {
                    observeWorkoutsAndCalories(userId, intent.newDate)
                }
            }
            is WorkoutIntent.OnRawTextChanged -> {
                val detected = SportType.detectAll(intent.text)
                _state.update { current ->
                    current.copy(
                        rawText = intent.text,
                        selectedSport = when {
                            intent.text.isBlank() -> null
                            detected.isNotEmpty() -> SportType.fromRawText(intent.text)
                            else -> current.selectedSport
                        }
                    )
                }
            }
            is WorkoutIntent.OnSportSelected -> _state.update { it.copy(selectedSport = intent.sport) }
            is WorkoutIntent.OnManualCaloriesChanged -> _state.update { it.copy(manualCalories = intent.value) }
            is WorkoutIntent.OnManualDurationChanged -> _state.update { it.copy(manualDuration = intent.value) }
            is WorkoutIntent.OnTargetCaloriesChanged -> _state.update { it.copy(targetCalories = intent.value) }
            is WorkoutIntent.OnCalculateAiClicked -> calculateWithAi()
            is WorkoutIntent.OnSaveManualClicked -> saveManualWorkout()
            is WorkoutIntent.OnWatchSyncStarted -> {
                _state.update { it.copy(isSyncingWatch = true, errorMessage = null, infoMessage = null) }
            }
            is WorkoutIntent.OnWatchSnapshotReceived -> {
                viewModelScope.launch {
                    val lang = LocalizationManager.currentLanguage
                    intent.result.onSuccess { snapshot ->
                        val summary = deviceHealthSyncManager.mergeSnapshot(snapshot)
                        if (!intent.isSilent) {
                            val msg = summary.toUserMessage(lang)
                            _state.update { it.copy(isSyncingWatch = false, infoMessage = msg) }
                        } else {
                            _state.update { it.copy(isSyncingWatch = false) }
                        }
                    }.onFailure { err ->
                        if (!intent.isSilent) {
                            _state.update {
                                it.copy(
                                    isSyncingWatch = false,
                                    errorMessage = err.message ?: trEn("Saat antrenman verileri alınamadı.", "Could not read watch workout data.", lang)
                                )
                            }
                        } else {
                            _state.update { it.copy(isSyncingWatch = false) }
                        }
                    }
                }
            }
            is WorkoutIntent.OnDeleteWorkout -> deleteWorkout(intent.id)
            is WorkoutIntent.OnRepeatWorkout -> repeatWorkout(intent.workout)
            is WorkoutIntent.OnReminderFrequencyChanged -> {
                reminderPrefs.setWorkoutReminderFrequency(intent.frequency)
                _state.update { it.copy(reminderFrequency = intent.frequency, isReminderDialogOpen = false) }
                val lang = LocalizationManager.currentLanguage
                val msg = if (intent.frequency == com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.OFF) {
                    trEn("Spora teşvik bildirimleri kapatıldı.", "Workout motivation alerts turned off.", lang)
                } else {
                    trEnFmt("Spor hatırlatıcısı güncellendi: {0}", "Workout reminder updated: {0}", intent.frequency.localizedTitle(lang), lang = lang)
                }
                _state.update { it.copy(infoMessage = msg) }
            }
            is WorkoutIntent.OnSetReminderDialogOpen -> _state.update { it.copy(isReminderDialogOpen = intent.isOpen) }
            is WorkoutIntent.OnDismissWatchConnectTip -> {
                popupPrefs.setWorkoutDeviceTipDismissed(true)
                _state.update { it.copy(showWatchConnectTip = false) }
            }
            is WorkoutIntent.OnQuickLogProgramDayClicked -> quickLogProgramDay()
            is WorkoutIntent.OnDismissErrorMessage -> _state.update { it.copy(errorMessage = null) }
            is WorkoutIntent.OnDismissInfoMessage -> _state.update { it.copy(infoMessage = null) }
            is WorkoutIntent.OnActivityRangeChanged -> _state.update {
                it.copy(
                    activityRange = intent.range,
                    activityPeriodOffset = 0,
                    activitySportFilter = null
                )
            }
            is WorkoutIntent.OnActivityMetricChanged -> _state.update {
                it.copy(activityMetric = intent.metric)
            }
            is WorkoutIntent.OnActivityPeriodShifted -> _state.update {
                it.copy(activityPeriodOffset = (it.activityPeriodOffset + intent.delta).coerceAtMost(0))
            }
            is WorkoutIntent.OnActivitySportFilterToggled -> _state.update {
                val next = if (it.activitySportFilter == intent.sport) null else intent.sport
                it.copy(activitySportFilter = next)
            }
            is WorkoutIntent.OnQuickLogWorkoutShortcut -> quickLogWorkoutShortcut(intent.shortcut)
            is WorkoutIntent.OnSaveWorkoutShortcutsConfig -> saveWorkoutShortcutsConfig(intent.config)
        }
    }

    private fun observeWorkoutsAndCalories(userId: Int, date: String) {
        workoutObservationJob?.cancel()
        workoutObservationJob = viewModelScope.launch {
            database.observeWorkouts(userId, date).collect { list ->
                val stepLog = list.firstOrNull { it.isDailySteps }
                val explicitWorkouts = list.filter { !it.isDailySteps }

                val explicitBurned = explicitWorkouts.sumOf { it.caloriesBurned }
                val explicitDuration = explicitWorkouts.sumOf { it.durationMinutes }

                val stepTelemetry = stepLog?.let {
                    WorkoutTelemetryHelper.parseDailyStepTelemetry(it, explicitWorkouts)
                }

                val totalBurned = explicitBurned + (stepTelemetry?.netCaloriesBurned ?: 0)
                val totalDuration = explicitDuration + (if (explicitWorkouts.isEmpty() && stepTelemetry != null) stepTelemetry.durationMinutes else 0)

                _state.update { current ->
                    current.copy(
                        workouts = explicitWorkouts,
                        dailySteps = stepTelemetry,
                        totalCaloriesBurned = totalBurned,
                        totalDurationMinutes = totalDuration,
                        netCalories = current.consumedCalories - totalBurned
                    )
                }
            }
        }

        foodObservationJob?.cancel()
        foodObservationJob = viewModelScope.launch {
            database.observeFoods(userId, date).collect { foodList ->
                val consumed = foodList.sumOf { it.totalCalories }
                _state.update { current ->
                    current.copy(
                        consumedCalories = consumed,
                        netCalories = consumed - current.totalCaloriesBurned
                    )
                }
            }
        }
    }

    private fun observeAllWorkoutsHistory(userId: Int) {
        allWorkoutsObservationJob?.cancel()
        allWorkoutsObservationJob = viewModelScope.launch {
            database.observeAllWorkouts(userId).collect { allList ->
                val sorted = allList.sortedWith(
                    compareByDescending<WorkoutLog> { it.date }
                        .thenByDescending { it.updatedAt }
                )
                val lang = LocalizationManager.currentLanguage
                val config = nutritionPrefs.getWorkoutQuickShortcutsConfig(userId)
                _state.update {
                    it.copy(
                        allWorkouts = sorted,
                        workoutShortcutsConfig = config,
                        quickWorkouts = QuickShortcutsResolver.resolveQuickWorkouts(
                            allWorkouts = sorted,
                            config = config,
                            language = lang
                        ),
                        quickWorkoutCandidates = QuickShortcutsResolver.collectWorkoutCandidates(
                            allWorkouts = sorted,
                            language = lang
                        )
                    )
                }
            }
        }
    }

    private fun observeWeight(userId: Int) {
        weightObservationJob?.cancel()
        weightObservationJob = viewModelScope.launch {
            database.observeWeights(userId).collect { weightList ->
                val latest = weightList.maxByOrNull { it.date }
                if (latest != null) {
                    _state.update { it.copy(userWeightKg = latest.weightKg) }
                } else {
                    val fallback = profilePrefs.getWeight()
                    if (fallback > 0.0) {
                        _state.update { it.copy(userWeightKg = fallback) }
                    }
                }
            }
        }
    }

    private fun resolveEffectiveRawText(
        rawText: String,
        selectedSport: SportType?,
        durationMinutes: Int?
    ): String {
        val trimmed = rawText.trim()
        if (trimmed.isBlank()) {
            if (selectedSport != null && selectedSport != SportType.OTHER) {
                val dur = durationMinutes?.takeIf { it > 0 } ?: selectedSport.defaultDurationMinutes
                return trEn("$dur dk ${selectedSport.titleTr}", "$dur min ${selectedSport.titleEn}")
            }
            return ""
        }
        if (SportType.detectAll(trimmed).isEmpty() && selectedSport != null && selectedSport != SportType.OTHER) {
            return "$trimmed ${selectedSport.localizedTitle()}"
        }
        return trimmed
    }

    private fun calculateWithAi() {
        val snapshot = _state.value
        val parsedDur = snapshot.manualDuration.trim().toIntOrNull()
        val rawText = resolveEffectiveRawText(
            rawText = snapshot.rawText,
            selectedSport = snapshot.selectedSport,
            durationMinutes = parsedDur
        )
        val date = snapshot.selectedDate
        val userId = tokenStorage.getUserId()
        val weight = snapshot.userWeightKg

        if (!tokenStorage.isAuthenticated()) {
            _state.update { it.copy(errorMessage = guestAiRequiredMessage()) }
            return
        }

        if (rawText.isBlank()) {
            _state.update {
                it.copy(
                    errorMessage = trEn(
                        "Lütfen önce yapılan sporu yazınız (Örn: 30 dk koşu, 20 dk ağırlık).",
                        "Please enter your workout first (e.g., 30 min run, 20 min weights)."
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isCalculatingAi = true, errorMessage = null, infoMessage = null) }

            val result = apiClient.analyzeWorkout(rawText, weight, date)
            result.onSuccess { aiResult ->
                val now = currentTime()
                val reconciled = WorkoutDurationEstimator.reconcileAiEstimate(
                    rawText = rawText,
                    aiDurationMinutes = aiResult.durationMinutes,
                    aiCaloriesBurned = aiResult.caloriesBurned,
                    userWeightKg = weight
                )
                val cleanTitle = aiResult.title?.trim()?.takeIf { it.isNotBlank() }
                    ?: WorkoutTitleFormatter.formatDisplayTitle(
                        rawText = rawText,
                        durationMinutes = reconciled.durationMinutes,
                        aiAnalysis = aiResult.summary
                    )
                val workout = WorkoutLog(
                    id = Uuid.random().toString(),
                    userId = userId,
                    date = date,
                    rawText = cleanTitle,
                    caloriesBurned = reconciled.caloriesBurned,
                    durationMinutes = reconciled.durationMinutes,
                    targetCalories = _state.value.targetCalories,
                    targetDurationMinutes = _state.value.targetDurationMinutes,
                    aiAnalysis = aiResult.summary,
                    createdAt = now,
                    updatedAt = now,
                    syncStatus = SyncStatus.PENDING
                )

                database.upsertWorkout(workout)
                com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy.markDomainEngaged(
                    tokenStorage = tokenStorage,
                    type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                    nowMs = now
                )
                _state.update {
                    it.copy(
                        isCalculatingAi = false,
                        rawText = "",
                        manualCalories = "",
                        manualDuration = "",
                        selectedSport = null,
                        infoMessage = trEnFmt("AI ile spor analizi tamamlandı: {0} kcal yakıldı.", "AI workout analysis complete: {0} kcal burned.", reconciled.caloriesBurned)
                    )
                }
                launch { syncEngine.sync() }
                refreshAiQuota()
            }.onFailure { err ->
                if (err is AiQuotaExceededException) {
                    _state.update {
                        it.copy(
                            isCalculatingAi = false,
                            errorMessage = err.message,
                            aiQuota = err.quota ?: it.aiQuota
                        )
                    }
                    return@onFailure
                }
                Napier.w("analyzeWorkout failure: ${err.message ?: "Bilinmeyen hata"}", tag = "WorkoutViewModel")
                val displayMsg = formatActionableApiError(
                    error = err,
                    operationTr = "AI spor analizi",
                    operationEn = "AI workout analysis"
                )

                _state.update {
                    it.copy(
                        isCalculatingAi = false,
                        errorMessage = displayMsg
                    )
                }
            }
        }
    }

    private fun saveManualWorkout() {
        val snapshot = _state.value
        val rawCalText = snapshot.manualCalories.trim()
        val rawDurText = snapshot.manualDuration.trim()
        val parsedCal = rawCalText.toIntOrNull()
        val parsedDur = rawDurText.toIntOrNull()

        if ((rawCalText.isNotEmpty() && parsedCal == null) || (parsedCal != null && parsedCal !in 0..5000)) {
            _state.update {
                it.copy(
                    errorMessage = trEn(
                        "Yakılan kalori 0 ile 5.000 kcal arasında olmalıdır.",
                        "Calories burned must be between 0 and 5,000 kcal."
                    )
                )
            }
            return
        }

        if ((rawDurText.isNotEmpty() && parsedDur == null) || (parsedDur != null && parsedDur !in 0..600)) {
            _state.update {
                it.copy(
                    errorMessage = trEn(
                        "Antrenman süresi 0 ile 600 dakika arasında olmalıdır.",
                        "Workout duration must be between 0 and 600 minutes."
                    )
                )
            }
            return
        }

        val rawText = resolveEffectiveRawText(
            rawText = snapshot.rawText,
            selectedSport = snapshot.selectedSport,
            durationMinutes = parsedDur
        )

        if (rawText.isBlank() && (parsedCal ?: 0) == 0 && (parsedDur ?: 0) == 0) {
            _state.update {
                it.copy(
                    errorMessage = trEn(
                        "Lütfen aktivite adı, kalori veya süre giriniz.",
                        "Please enter an activity name, calories, or duration."
                    )
                )
            }
            return
        }

        val detectedSport = SportType.fromRawText(rawText)
        val dur = parsedDur ?: if (rawText.isNotBlank()) {
            WorkoutDurationEstimator.estimateForManualWorkout(rawText, detectedSport)
        } else {
            0
        }
        val weightScale = (snapshot.userWeightKg / 75.0).coerceIn(0.6, 1.8)
        val cal = parsedCal ?: if (rawText.isNotBlank()) {
            val baseDur = detectedSport.defaultDurationMinutes.coerceAtLeast(1).toDouble()
            (detectedSport.defaultCalories * (dur / baseDur) * weightScale).roundToInt().coerceAtLeast(15)
        } else {
            0
        }
        val date = snapshot.selectedDate
        val userId = tokenStorage.getUserId()

        viewModelScope.launch {
            val now = currentTime()
            val cleanTitle = if (rawText.isNotBlank()) {
                WorkoutTitleFormatter.formatDisplayTitle(rawText = rawText, durationMinutes = dur)
            } else {
                trEnFmt("Egzersiz ({0} kcal)", "Workout ({0} kcal)", cal)
            }
            val workout = WorkoutLog(
                id = Uuid.random().toString(),
                userId = userId,
                date = date,
                rawText = cleanTitle,
                caloriesBurned = cal,
                durationMinutes = dur,
                targetCalories = snapshot.targetCalories,
                targetDurationMinutes = snapshot.targetDurationMinutes,
                aiAnalysis = trEn("Elle girildi", "Entered manually"),
                createdAt = now,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
            database.upsertWorkout(workout)
            com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                nowMs = now
            )
            _state.update {
                it.copy(
                    rawText = "",
                    manualCalories = "",
                    manualDuration = "",
                    selectedSport = null,
                    infoMessage = trEnFmt("Egzersiz kaydedildi: {0} kcal yakıldı.", "Workout saved: {0} kcal burned.", cal)
                )
            }
            launch { syncEngine.sync() }
        }
    }

    private fun quickLogWorkoutShortcut(shortcut: QuickWorkoutShortcut) {
        val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: return
        val snapshot = _state.value
        viewModelScope.launch {
            val now = currentTime()
            val workout = WorkoutLog(
                id = Uuid.random().toString(),
                userId = userId,
                date = snapshot.selectedDate,
                rawText = shortcut.title,
                caloriesBurned = shortcut.caloriesBurned.coerceAtLeast(0),
                durationMinutes = shortcut.durationMinutes.coerceAtLeast(0),
                targetCalories = snapshot.targetCalories,
                targetDurationMinutes = snapshot.targetDurationMinutes,
                aiAnalysis = trEn("Hızlı spor kısayolu", "Quick workout shortcut"),
                createdAt = now,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
            database.upsertWorkout(workout)
            com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                nowMs = now
            )
            _state.update {
                it.copy(
                    infoMessage = trEnFmt(
                        "✓ {0} (-{1} kcal) eklendi.",
                        "✓ Logged {0} (-{1} kcal).",
                        shortcut.title,
                        shortcut.caloriesBurned
                    )
                )
            }
            launch { syncEngine.sync() }
        }
    }

    private fun saveWorkoutShortcutsConfig(config: WorkoutQuickShortcutsConfig) {
        val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: return
        nutritionPrefs.saveWorkoutQuickShortcutsConfig(config, userId)
        val lang = LocalizationManager.currentLanguage
        _state.update { current ->
            current.copy(
                workoutShortcutsConfig = config,
                quickWorkouts = QuickShortcutsResolver.resolveQuickWorkouts(
                    allWorkouts = current.allWorkouts,
                    config = config,
                    language = lang
                ),
                infoMessage = trEn(
                    "Hızlı sporların güncellendi ve widget ile senkronize edildi.",
                    "Quick workouts updated and synced to your widget."
                )
            )
        }
    }

    private fun deleteWorkout(id: String) {
        viewModelScope.launch {
            database.deleteWorkout(id)
            launch { syncEngine.sync() }
        }
    }

    private fun observeActiveProgram(userId: Int) {
        programObservationJob?.cancel()
        programObservationJob = viewModelScope.launch {
            database.observeActiveWorkoutProgram(userId).collect { program ->
                _state.update { it.copy(activeWorkoutProgram = program) }
            }
        }
    }

    private fun quickLogProgramDay() {
        val snapshot = _state.value
        val program = snapshot.activeWorkoutProgram ?: return
        val dayIndex = runCatching { LocalDate.parse(snapshot.selectedDate).dayOfWeek.ordinal }.getOrDefault(0)
        val weekNum = program.activeWeekNumber
        val day = program.dayFor(weekNum, dayIndex) ?: return
        if (day.isRestDay || day.exercises.isEmpty()) {
            _state.update {
                it.copy(
                    infoMessage = trEn(
                        "Seçili gün dinlenme günü olarak işaretli.",
                        "Selected day is marked as a rest day."
                    )
                )
            }
            return
        }

        val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: return
        val lang = LocalizationManager.currentLanguage
        val log = WorkoutProgramGenerator.buildWorkoutLogForDay(
            userId = userId,
            dateIso = snapshot.selectedDate,
            userWeightKg = snapshot.userWeightKg,
            day = day,
            programName = program.name,
            weekNumber = weekNum,
            language = lang
        )

        viewModelScope.launch {
            database.upsertWorkout(log)
            com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                nowMs = log.createdAt
            )
            val updatedProgram = program.copy(
                weeks = program.weeks.map { week ->
                    if (week.weekNumber != weekNum) week
                    else week.copy(
                        days = week.days.map { d ->
                            if (d.dayIndex == dayIndex) d.copy(loggedDatesIso = d.loggedDatesIso + snapshot.selectedDate) else d
                        }
                    )
                }
            )
            database.saveWorkoutProgram(updatedProgram)
            _state.update {
                it.copy(
                    activeWorkoutProgram = updatedProgram,
                    infoMessage = trEnFmt("Program günü kaydedildi: {0} kcal yakıldı.", "Program day logged: {0} kcal burned.", log.caloriesBurned)
                )
            }
            launch { syncEngine.sync() }
        }
    }

    private fun repeatWorkout(source: WorkoutLog) {
        val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: return
        val now = currentTime()
        val targetDate = if (_state.value.activityRange == WorkoutActivityRange.DAY) {
            _state.value.selectedDate
        } else {
            getTodayIso()
        }
        val repeated = source.copy(
            id = "w_${now}_${kotlin.random.Random.nextInt(1000, 9999)}",
            userId = userId,
            date = targetDate,
            createdAt = now,
            updatedAt = now,
            isDeleted = false,
            syncStatus = SyncStatus.PENDING
        )
        viewModelScope.launch {
            database.upsertWorkout(repeated)
            com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                nowMs = now
            )
            val lang = LocalizationManager.currentLanguage
            val title = repeated.rawText.ifBlank { trEn("Antrenman", "Workout", lang) }
            _state.update {
                it.copy(
                    infoMessage = trEnFmt(
                        "Tekrar eklendi: {0} (-{1} kcal)",
                        "Logged again: {0} (-{1} kcal)",
                        title,
                        repeated.caloriesBurned,
                        lang = lang
                    )
                )
            }
            launch { syncEngine.sync() }
        }
    }

    private fun syncHuaweiSilentlyIfConnected() {
        if (!tokenStorage.isAuthenticated() || !deviceSyncPrefs.isAutoDeviceSyncEnabled() || !deviceSyncPrefs.isHuaweiConnected()) {
            return
        }
        val now = currentTime()
        if (now - deviceSyncPrefs.getLastHuaweiSyncMs() < 5 * 60 * 1000L) {
            return
        }
        viewModelScope.launch {
            apiClient.syncHuaweiHealth(days = 7).onSuccess { dto ->
                deviceSyncPrefs.setHuaweiConnected(dto.connected)
                if (dto.connected && !dto.needsReauth) {
                    deviceHealthSyncManager.mergeSnapshot(
                        dto.toDeviceHealthSnapshot(),
                        syncToCloud = true
                    )
                    deviceSyncPrefs.setLastHuaweiSyncMs(currentTime())
                }
            }
        }
    }

    private fun currentTime(): Long = com.yusufteker.healthtrack.core.utils.currentTimeMillis()
}
