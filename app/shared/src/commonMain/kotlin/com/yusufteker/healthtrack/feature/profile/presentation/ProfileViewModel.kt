package com.yusufteker.healthtrack.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.MealPreferencesCatalog
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.RestModeConfig
import com.yusufteker.healthtrack.core.model.SyncStatus
import com.yusufteker.healthtrack.core.model.WeightEntry
import com.yusufteker.healthtrack.core.model.calculateMacroTargets
import com.yusufteker.healthtrack.core.model.calculateProteinTarget
import com.yusufteker.healthtrack.core.model.toDeviceHealthSnapshot
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.network.formatActionableApiError
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import com.yusufteker.healthtrack.core.sync.GamificationManager
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.sync.SyncState
import com.yusufteker.healthtrack.core.utils.BackgroundHealthSyncController
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import com.yusufteker.healthtrack.theme.AppThemeColor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal enum class ProfileWeightPersistAction {
    UPSERT_TODAY_WEIGHT,
    UPDATE_LATEST_TARGET_ONLY,
    NONE
}

internal fun resolveProfileWeightPersistAction(
    hasUserModifiedWeight: Boolean,
    ensureInitialWeight: Boolean,
    existingWeights: List<WeightEntry>,
    targetWeightKg: Double
): ProfileWeightPersistAction {
    if (hasUserModifiedWeight || (ensureInitialWeight && existingWeights.isEmpty())) {
        return ProfileWeightPersistAction.UPSERT_TODAY_WEIGHT
    }
    val latest = existingWeights.maxByOrNull { it.date }
    if (latest != null && latest.targetWeightKg != targetWeightKg) {
        return ProfileWeightPersistAction.UPDATE_LATEST_TARGET_ONLY
    }
    return ProfileWeightPersistAction.NONE
}

@OptIn(ExperimentalUuidApi::class)
class ProfileViewModel(
    private val database: HealthDatabase,
    private val tokenStorage: TokenStorage,
    private val syncEngine: SyncEngine,
    private val settings: Settings,
    private val deviceHealthSyncManager: DeviceHealthSyncManager,
    private val apiClient: HealthApiClient,
    private val gamificationManager: GamificationManager? = null,
    private val friendActivityMonitor: FriendActivityMonitor? = null
) : ViewModel() {

    private val profilePrefs = tokenStorage.profile
    private val reminderPrefs = tokenStorage.reminders
    private val popupPrefs = tokenStorage.popups
    private val deviceSyncPrefs = tokenStorage.deviceSync
    private val nutritionPrefs = tokenStorage.nutrition
    private val socialPrefs = tokenStorage.social

    private val _state = MutableStateFlow(createInitialState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effects = Channel<ProfileEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var hasUserModifiedWeight = false
    private var weightObservationJob: Job? = null
    private var goalObservationJob: Job? = null
    private var streakObservationJob: Job? = null
    private var socialSearchJob: Job? = null
    private var friendProfileJob: Job? = null

    init {
        observeSession()
        observeSyncState()
        observePremiumStatus()
        viewModelScope.launch {
            LocalizationManager.languageFlow.collect { lang ->
                _state.update { it.copy(language = lang) }
            }
        }
        viewModelScope.launch {
            deviceSyncPrefs.isHuaweiConnectedFlow.collect { connected ->
                _state.update { it.copy(isHuaweiConnected = connected) }
            }
        }
        viewModelScope.launch {
            nutritionPrefs.restModeFlow.collect { restConfig ->
                _state.update { it.copy(restModeConfig = restConfig) }
            }
        }
        viewModelScope.launch {
            nutritionPrefs.excludedFoodIngredientsFlow.collect { excluded ->
                _state.update { it.copy(excludedIngredients = excluded) }
            }
        }
        viewModelScope.launch {
            nutritionPrefs.favoriteFoodIngredientsFlow.collect { favorites ->
                _state.update { it.copy(favoriteIngredients = favorites) }
            }
        }
    }

    private fun observeSession() {
        viewModelScope.launch {
            tokenStorage.sessionFlow
                .distinctUntilChangedBy { it.hasActiveSession to it.userId }
                .collect { session ->
                    if (session.hasActiveSession && session.userId != 0) {
                        hasUserModifiedWeight = false
                        _state.value = createInitialState()
                        observeLatestWeight(session.userId)
                        observeNutritionGoal(session.userId)
                        observeStreak(session.userId)
                        if (session.isAuthenticated) {
                            refreshAiQuota()
                            refreshSocialData()
                            refreshHuaweiStatus()
                        }
                    } else {
                        weightObservationJob?.cancel()
                        goalObservationJob?.cancel()
                        streakObservationJob?.cancel()
                        hasUserModifiedWeight = false
                        _state.value = createInitialState()
                    }
                }
        }
    }

    private fun observePremiumStatus() {
        viewModelScope.launch {
            tokenStorage.isPremiumFlow.collect { isPrem ->
                _state.update { it.copy(isPremium = isPrem) }
            }
        }
        viewModelScope.launch {
            tokenStorage.premiumUntilFlow.collect { until ->
                _state.update { it.copy(premiumUntil = until) }
            }
        }
    }

    private fun refreshAiQuota() {
        if (!profilePrefs.getCustomGeminiApiKey().isNullOrBlank() || !tokenStorage.isAuthenticated()) return
        viewModelScope.launch {
            apiClient.getAiQuota().onSuccess { quota ->
                _state.update { it.copy(aiQuota = quota) }
            }
        }
    }

    private fun observeNutritionGoal(userId: Int) {
        if (userId == 0) return
        goalObservationJob?.cancel()
        goalObservationJob = viewModelScope.launch {
            database.observeNutritionGoal(userId).collect { goal ->
                val resolvedFitnessGoal = if (goal.updatedAt > 0L && goal.fitnessGoal.isNotBlank()) {
                    goal.parsedFitnessGoal
                } else if (goal.fitnessGoal.isNotBlank() && goal.fitnessGoal != FitnessGoal.MAINTAIN.id) {
                    goal.parsedFitnessGoal
                } else {
                    profilePrefs.getFitnessGoal()
                }
                if (profilePrefs.getFitnessGoal() != resolvedFitnessGoal) {
                    profilePrefs.setFitnessGoal(resolvedFitnessGoal)
                }
                _state.update {
                    it.copy(
                        nutritionGoal = goal,
                        fitnessGoal = resolvedFitnessGoal
                    )
                }
            }
        }
    }

    private fun createInitialState(): ProfileState {
        val userId = tokenStorage.getUserId()
        val name = tokenStorage.getName()
        val username = tokenStorage.getUsername()
        val profileImageUrl = tokenStorage.getProfileImageUrl()
        val height = profilePrefs.getHeight().takeIf { it > 0.0 } ?: 175.0
        val targetWeight = profilePrefs.getTargetWeight().takeIf { it > 0.0 } ?: 70.0
        val weight = profilePrefs.getWeight().takeIf { it > 0.0 } ?: 72.0
        val age = profilePrefs.getAge().takeIf { it > 0 } ?: 26
        val gender = profilePrefs.getGender().takeIf { it.isNotBlank() } ?: "MALE"
        val fitnessGoal = profilePrefs.getFitnessGoal()
        val workoutReminder = reminderPrefs.getWorkoutReminderFrequency()
        val weightReminder = reminderPrefs.getWeightReminderFrequency()
        val weightReminderHour = reminderPrefs.getWeightReminderHour()
        val weightReminderMinute = reminderPrefs.getWeightReminderMinute()
        val foodReminder = reminderPrefs.isFoodReminderEnabled()
        val dailyRecapPopupEnabled = popupPrefs.isDailyRecapPopupEnabled()
        val weeklySummaryPopupEnabled = popupPrefs.isWeeklySummaryPopupEnabled()
        val widgetReminderEnabled = popupPrefs.isWidgetReminderEnabled()
        val workoutDeviceTipEnabled = !popupPrefs.isWorkoutDeviceTipDismissed()
        val weightScaleTipEnabled = !popupPrefs.isWeightScaleTipDismissed()
        val autoDeviceSync = deviceSyncPrefs.isAutoDeviceSyncEnabled()
        val hasConnectedDevice = deviceSyncPrefs.hasConnectedDevice()
        val isHuaweiConnected = deviceSyncPrefs.isHuaweiConnected()
        val lastDeviceSyncSummary = deviceSyncPrefs.getLastDeviceSyncSummary()
        val isDark = settings.getBoolean("dark_mode", true)
        val accent = AppThemeColor.fromId(settings.getString("theme_accent", AppThemeColor.OCEAN.id))
        val customGeminiApiKey = profilePrefs.getCustomGeminiApiKey().orEmpty()

        return ProfileState(
            userId = userId,
            isGuest = tokenStorage.isGuest(),
            name = name,
            username = username,
            profileImageUrl = profileImageUrl,
            weightKg = weight,
            targetWeightKg = targetWeight,
            heightCm = height,
            age = age,
            gender = gender,
            fitnessGoal = fitnessGoal,
            workoutReminderFrequency = workoutReminder,
            weightReminderFrequency = weightReminder,
            weightReminderHour = weightReminderHour,
            weightReminderMinute = weightReminderMinute,
            foodReminderEnabled = foodReminder,
            dailyRecapPopupEnabled = dailyRecapPopupEnabled,
            weeklySummaryPopupEnabled = weeklySummaryPopupEnabled,
            widgetReminderEnabled = widgetReminderEnabled,
            workoutDeviceTipEnabled = workoutDeviceTipEnabled,
            weightScaleTipEnabled = weightScaleTipEnabled,
            isAutoDeviceSyncEnabled = autoDeviceSync,
            hasConnectedDevice = hasConnectedDevice,
            isHuaweiConnected = isHuaweiConnected,
            lastDeviceSyncSummary = lastDeviceSyncSummary,
            isDarkMode = isDark,
            themeAccent = accent,
            language = LocalizationManager.currentLanguage,
            customGeminiApiKey = customGeminiApiKey,
            mutedWorkoutFriendIds = socialPrefs.getMutedWorkoutFriendIds(userId),
            restModeConfig = nutritionPrefs.getRestModeConfig(),
            excludedIngredients = nutritionPrefs.getExcludedFoodIngredients(userId),
            favoriteIngredients = nutritionPrefs.getFavoriteFoodIngredients(userId)
        )
    }

    private fun observeLatestWeight(userId: Int) {
        if (userId == 0) return

        weightObservationJob?.cancel()
        weightObservationJob = viewModelScope.launch {
            database.observeWeights(userId).collect { entries ->
                val sorted = entries.sortedBy { it.date }
                val latest = sorted.lastOrNull()
                val latestBodyFat = sorted.lastOrNull { it.bodyFatPercent != null }?.bodyFatPercent
                if (latest != null) {
                    _state.update { current ->
                        current.copy(
                            weightKg = if (!hasUserModifiedWeight) latest.weightKg else current.weightKg,
                            latestBodyFatPercent = latestBodyFat,
                            latestWeightDate = latest.date,
                            targetWeightKg = latest.targetWeightKg ?: current.targetWeightKg
                        )
                    }
                }
            }
        }
    }

    private fun observeSyncState() {
        viewModelScope.launch {
            syncEngine.syncState.collect { syncState ->
                _state.update { it.copy(isSyncing = syncState is SyncState.Syncing) }
            }
        }
    }

    private var autoSaveJob: Job? = null

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.OnWeightChanged -> {
                val w = kotlin.math.round(intent.weight * 10) / 10.0
                if (w == _state.value.weightKg) return
                hasUserModifiedWeight = true
                _state.update { it.copy(weightKg = w) }
                scheduleAutoSave(debounceMs = 350L)
            }
            is ProfileIntent.OnTargetWeightChanged -> {
                val t = kotlin.math.round(intent.target * 10) / 10.0
                if (t == _state.value.targetWeightKg) return
                _state.update { it.copy(targetWeightKg = t) }
                scheduleAutoSave(debounceMs = 350L)
            }
            is ProfileIntent.OnHeightChanged -> {
                val h = kotlin.math.round(intent.height * 10) / 10.0
                if (h == _state.value.heightCm) return
                _state.update { it.copy(heightCm = h) }
                scheduleAutoSave(debounceMs = 350L)
            }
            is ProfileIntent.OnAgeChanged -> {
                val a = intent.age.coerceIn(10, 120)
                if (a == _state.value.age) return
                _state.update { it.copy(age = a) }
                scheduleAutoSave(debounceMs = 350L)
            }
            is ProfileIntent.OnGenderChanged -> {
                if (intent.gender == _state.value.gender) return
                _state.update { it.copy(gender = intent.gender) }
                scheduleAutoSave(debounceMs = 0L)
            }
            is ProfileIntent.OnFitnessGoalChanged -> {
                if (intent.goal == _state.value.fitnessGoal) return
                val s = _state.value
                val macros = calculateMacroTargets(s.weightKg, s.heightCm, s.age, s.gender, intent.goal, bodyFatPercent = s.latestBodyFatPercent)
                profilePrefs.setFitnessGoal(intent.goal)
                _state.update { current ->
                    current.copy(
                        fitnessGoal = intent.goal,
                        nutritionGoal = current.nutritionGoal.copy(
                            calories = macros.calories,
                            proteinG = macros.proteinG,
                            carbsG = macros.carbsG,
                            fatG = macros.fatG,
                            fitnessGoal = intent.goal.id
                        )
                    )
                }
                scheduleAutoSave(debounceMs = 0L)
            }
            is ProfileIntent.OnSaveNutritionGoal -> {
                autoSaveJob?.cancel()
                viewModelScope.launch {
                    val userId = tokenStorage.getUserId()
                    val s = _state.value
                    val updated = intent.goal.copy(
                        userId = userId,
                        fitnessGoal = intent.fitnessGoal.id,
                        heightCm = intent.goal.heightCm ?: s.heightCm.takeIf { it > 0.0 },
                        age = intent.goal.age ?: s.age.takeIf { it > 0 },
                        gender = intent.goal.gender ?: s.gender.takeIf { it.isNotBlank() },
                        updatedAt = currentTimeMillis(),
                        syncStatus = SyncStatus.PENDING
                    )
                    profilePrefs.setFitnessGoal(intent.fitnessGoal)
                    if (gamificationManager != null) {
                        gamificationManager.runQuietly { database.upsertNutritionGoal(updated) }
                    } else {
                        database.upsertNutritionGoal(updated)
                    }
                    val lang = LocalizationManager.currentLanguage
                    _state.update { it.copy(nutritionGoal = updated, fitnessGoal = intent.fitnessGoal) }
                    _effects.send(
                        ProfileEffect.ShowToast(
                            trEn(
                                "${intent.fitnessGoal.localizedTitle(lang)} ve besin hedefleri güncellendi.",
                                "${intent.fitnessGoal.localizedTitle(lang)} and nutrition targets updated.",
                                lang
                            )
                        )
                    )
                    launch { syncEngine.sync() }
                }
            }
            is ProfileIntent.OnWorkoutReminderFrequencyChanged -> {
                reminderPrefs.setWorkoutReminderFrequency(intent.frequency)
                _state.update { it.copy(workoutReminderFrequency = intent.frequency) }
                val lang = LocalizationManager.currentLanguage
                val msg = if (intent.frequency == com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.OFF) {
                    trEn("Spora teşvik bildirimi kapatıldı.", "Workout reminder notifications turned off.", lang)
                } else {
                    trEn(
                        "Spora teşvik sıklığı: ${intent.frequency.localizedTitle(lang)} olarak ayarlandı.",
                        "Workout reminder frequency set to: ${intent.frequency.localizedTitle(lang)}.",
                        lang
                    )
                }
                viewModelScope.launch {
                    _effects.send(ProfileEffect.ShowToast(msg))
                }
            }
            is ProfileIntent.OnWeightReminderFrequencyChanged -> {
                onIntent(ProfileIntent.OnWeightReminderSettingsChanged(intent.frequency, state.value.weightReminderHour, state.value.weightReminderMinute))
            }
            is ProfileIntent.OnWeightReminderSettingsChanged -> {
                reminderPrefs.setWeightReminderFrequency(intent.frequency)
                reminderPrefs.setWeightReminderHour(intent.hour)
                reminderPrefs.setWeightReminderMinute(intent.minute)
                _state.update {
                    it.copy(
                        weightReminderFrequency = intent.frequency,
                        weightReminderHour = intent.hour,
                        weightReminderMinute = intent.minute
                    )
                }
                val lang = LocalizationManager.currentLanguage
                val timeStr = "${intent.hour.toString().padStart(2, '0')}:${intent.minute.toString().padStart(2, '0')}"
                val msg = if (intent.frequency == com.yusufteker.healthtrack.core.model.WeightReminderFrequency.OFF) {
                    trEn("Tartılma hatırlatıcısı kapatıldı.", "Weigh-in reminder turned off.", lang)
                } else {
                    trEn(
                        "Tartılma hatırlatıcısı: ${intent.frequency.localizedTitle(lang)} ($timeStr) olarak ayarlandı.",
                        "Weigh-in reminder set to: ${intent.frequency.localizedTitle(lang)} ($timeStr).",
                        lang
                    )
                }
                viewModelScope.launch {
                    _effects.send(ProfileEffect.ShowToast(msg))
                }
            }
            is ProfileIntent.OnFoodReminderChanged -> {
                reminderPrefs.setFoodReminderEnabled(intent.enabled)
                _state.update { it.copy(foodReminderEnabled = intent.enabled) }
                val lang = LocalizationManager.currentLanguage
                val msg = if (intent.enabled) {
                    trEn("13:30 öğün hatırlatıcısı açıldı.", "1:30 PM meal reminder enabled.", lang)
                } else {
                    trEn("Öğün hatırlatıcısı kapatıldı.", "Meal reminder turned off.", lang)
                }
                viewModelScope.launch {
                    _effects.send(ProfileEffect.ShowToast(msg))
                }
            }
            is ProfileIntent.OnDailyRecapPopupEnabledChanged -> {
                popupPrefs.setDailyRecapPopupEnabled(intent.enabled)
                _state.update { it.copy(dailyRecapPopupEnabled = intent.enabled) }
            }
            is ProfileIntent.OnWeeklySummaryPopupEnabledChanged -> {
                popupPrefs.setWeeklySummaryPopupEnabled(intent.enabled)
                _state.update { it.copy(weeklySummaryPopupEnabled = intent.enabled) }
            }
            is ProfileIntent.OnWidgetReminderEnabledChanged -> {
                popupPrefs.setWidgetReminderEnabled(intent.enabled)
                _state.update { it.copy(widgetReminderEnabled = intent.enabled) }
            }
            is ProfileIntent.OnWorkoutDeviceTipEnabledChanged -> {
                popupPrefs.setWorkoutDeviceTipDismissed(!intent.enabled)
                _state.update { it.copy(workoutDeviceTipEnabled = intent.enabled) }
            }
            is ProfileIntent.OnWeightScaleTipEnabledChanged -> {
                popupPrefs.setWeightScaleTipDismissed(!intent.enabled)
                _state.update { it.copy(weightScaleTipEnabled = intent.enabled) }
            }
            is ProfileIntent.OnAutoDeviceSyncChanged -> {
                deviceSyncPrefs.setAutoDeviceSyncEnabled(intent.enabled)
                BackgroundHealthSyncController.syncSchedule(intent.enabled)
                _state.update { it.copy(isAutoDeviceSyncEnabled = intent.enabled) }
            }
            is ProfileIntent.OnThemeModeChanged -> {
                settings.putBoolean("dark_mode", intent.isDark)
                _state.update { it.copy(isDarkMode = intent.isDark) }
            }
            is ProfileIntent.OnThemeAccentChanged -> {
                settings.putString("theme_accent", intent.accent.id)
                _state.update { it.copy(themeAccent = intent.accent) }
            }
            is ProfileIntent.OnLanguageChanged -> {
                LocalizationManager.setLanguage(intent.language, settings)
                _state.update { it.copy(language = intent.language) }
            }
            is ProfileIntent.OnActivateRestMode -> {
                val today = getTodayIso()
                val current = nutritionPrefs.getRestModeConfig(today)
                val endIso = intent.durationDays?.let { days ->
                    shiftDateIso(today, (days - 1).coerceAtLeast(0))
                }
                val newConfig = RestModeConfig(
                    isEnabled = true,
                    reason = intent.reason,
                    startDateIso = if (current.isActiveOn(today) && current.startDateIso.isNotBlank()) current.startDateIso else today,
                    endDateIso = endIso,
                    muteReminders = intent.muteReminders,
                    historicalProtectedDates = current.historicalProtectedDates
                )
                nutritionPrefs.saveRestModeConfig(newConfig)
                _state.update { it.copy(restModeConfig = newConfig) }
                val lang = LocalizationManager.currentLanguage
                viewModelScope.launch {
                    _effects.send(
                        ProfileEffect.ShowToast(
                            trEn(
                                "Dinlenme modu aktif — serin korunuyor 🌿",
                                "Rest mode active — your streak is protected 🌿",
                                lang
                            )
                        )
                    )
                }
            }
            ProfileIntent.OnDisableRestMode -> {
                val disabled = nutritionPrefs.disableRestMode()
                _state.update { it.copy(restModeConfig = disabled) }
                val lang = LocalizationManager.currentLanguage
                viewModelScope.launch {
                    _effects.send(
                        ProfileEffect.ShowToast(
                            trEn(
                                "Dinlenme modu kapatıldı. Hoş geldin! 💪",
                                "Rest mode turned off. Welcome back! 💪",
                                lang
                            )
                        )
                    )
                }
            }
            is ProfileIntent.OnToggleExcludedIngredient -> updateExcludedIngredient(intent.keyOrText, toggle = true)
            is ProfileIntent.OnAddCustomExcludedIngredient -> updateExcludedIngredient(intent.rawText, toggle = false)
            is ProfileIntent.OnToggleFavoriteIngredient -> updateFavoriteIngredient(intent.keyOrText, toggle = true)
            is ProfileIntent.OnAddCustomFavoriteIngredient -> updateFavoriteIngredient(intent.rawText, toggle = false)
            is ProfileIntent.OnSaveCustomGeminiApiKey -> {
                val trimmed = intent.apiKey.trim()
                profilePrefs.setCustomGeminiApiKey(trimmed)
                _state.update { it.copy(customGeminiApiKey = trimmed) }
                val lang = LocalizationManager.currentLanguage
                viewModelScope.launch {
                    _effects.send(
                        ProfileEffect.ShowToast(
                            trEn("Özel Gemini API anahtarı kaydedildi.", "Custom Gemini API key saved.", lang)
                        )
                    )
                }
            }
            ProfileIntent.OnClearCustomGeminiApiKey -> {
                profilePrefs.setCustomGeminiApiKey(null)
                _state.update { it.copy(customGeminiApiKey = "") }
                val lang = LocalizationManager.currentLanguage
                viewModelScope.launch {
                    _effects.send(
                        ProfileEffect.ShowToast(
                            trEn(
                                "Özel API anahtarı kaldırıldı, varsayılan AI kullanılacak.",
                                "Custom API key removed; default AI will be used.",
                                lang
                            )
                        )
                    )
                }
            }
            ProfileIntent.OnSyncClicked -> {
                viewModelScope.launch {
                    val lang = LocalizationManager.currentLanguage
                    val success = syncEngine.sync(forceFullPull = true)
                    if (!success) {
                        _effects.send(
                            ProfileEffect.ShowToast(
                                trEn(
                                    "Senkronizasyon tamamlanamadı veya çevrimdışı.",
                                    "Sync could not finish or you are offline.",
                                    lang
                                )
                            )
                        )
                    }
                }
            }
            ProfileIntent.OnDeviceSyncStarted -> {
                _state.update { it.copy(isDeviceSyncing = true, errorMessage = null, infoMessage = null) }
            }
            is ProfileIntent.OnDeviceSnapshotReceived -> {
                viewModelScope.launch {
                    val lang = LocalizationManager.currentLanguage
                    intent.result.onSuccess { snapshot ->
                        val summary = deviceHealthSyncManager.mergeSnapshot(snapshot)
                        val msg = summary.toUserMessage(lang)
                        _state.update {
                            it.copy(
                                isDeviceSyncing = false,
                                hasConnectedDevice = true,
                                lastDeviceSyncSummary = msg
                            )
                        }
                    }.onFailure { err ->
                        val msg = err.message ?: trEn("Cihaz senkronizasyonu başarısız oldu.", "Device sync failed.", lang)
                        _state.update {
                            it.copy(
                                isDeviceSyncing = false,
                                errorMessage = msg
                            )
                        }
                    }
                }
            }
            ProfileIntent.OnConnectHuaweiClicked -> connectHuawei()
            ProfileIntent.OnSyncHuaweiClicked -> syncHuaweiNow(showConnectedFeedback = false)
            ProfileIntent.OnDisconnectHuaweiClicked -> disconnectHuawei()
            is ProfileIntent.OnHuaweiOAuthCallback -> handleHuaweiCallback(intent.status, intent.reason)
            ProfileIntent.OnRefreshHuaweiStatus -> refreshHuaweiStatus()
            ProfileIntent.OnLogoutClicked -> {
                viewModelScope.launch {
                    database.clearAll()
                    tokenStorage.clearSession()
                    _effects.send(ProfileEffect.LoggedOut)
                }
            }
            ProfileIntent.OnDeleteAccountConfirmed -> {
                viewModelScope.launch {
                    _state.update { it.copy(isDeletingAccount = true, errorMessage = null) }
                    apiClient.deleteAccount()
                        .onSuccess {
                            database.clearAll()
                            tokenStorage.clearSession()
                            _state.update { it.copy(isDeletingAccount = false) }
                            _effects.send(ProfileEffect.LoggedOut)
                        }
                        .onFailure { error ->
                            val lang = LocalizationManager.currentLanguage
                            _state.update {
                                it.copy(
                                    isDeletingAccount = false,
                                    errorMessage = formatActionableApiError(
                                        error = error,
                                        operationTr = "Hesap silme",
                                        operationEn = "Account deletion",
                                        language = lang
                                    )
                                )
                            }
                        }
                }
            }
            ProfileIntent.OnSaveProfileClicked -> saveProfile()
            ProfileIntent.OnScreenAppeared -> {
                val currentFitnessGoal = profilePrefs.getFitnessGoal()
                _state.update { current ->
                    current.copy(
                        fitnessGoal = currentFitnessGoal,
                        profileImageUrl = tokenStorage.getProfileImageUrl(),
                        dailyRecapPopupEnabled = popupPrefs.isDailyRecapPopupEnabled(),
                        weeklySummaryPopupEnabled = popupPrefs.isWeeklySummaryPopupEnabled(),
                        widgetReminderEnabled = popupPrefs.isWidgetReminderEnabled(),
                        workoutDeviceTipEnabled = !popupPrefs.isWorkoutDeviceTipDismissed(),
                        weightScaleTipEnabled = !popupPrefs.isWeightScaleTipDismissed(),
                        isAutoDeviceSyncEnabled = deviceSyncPrefs.isAutoDeviceSyncEnabled()
                    )
                }
                refreshSocialData()
                refreshHuaweiStatus()
            }
            is ProfileIntent.OnUploadProfileImage -> uploadProfileImage(intent.imageBytes)
            ProfileIntent.OnRefreshSocial -> refreshSocialData()
            is ProfileIntent.OnFriendSearchQueryChanged -> {
                _state.update { it.copy(friendSearchQuery = intent.query) }
                searchUsersDebounced(intent.query)
            }
            is ProfileIntent.OnToggleFollowUser -> toggleFollowUser(intent.userId)
            is ProfileIntent.OnRemoveFollower -> removeFollower(intent.userId)
            is ProfileIntent.OnToggleFriendWorkoutTracking -> toggleFriendWorkoutTracking(intent.friendUserId)
            is ProfileIntent.OnSelectFriendProfile -> selectFriendProfile(intent.user)
            is ProfileIntent.OnAcceptFollowRequest -> acceptFollowRequest(intent.requestId)
            is ProfileIntent.OnRejectFollowRequest -> rejectFollowRequest(intent.requestId)
            ProfileIntent.OnDismissInfoMessage -> _state.update { it.copy(infoMessage = null) }
            ProfileIntent.OnDismissErrorMessage -> _state.update { it.copy(errorMessage = null) }
        }
    }

    private fun observeStreak(userId: Int) {
        val manager = gamificationManager ?: return
        streakObservationJob?.cancel()
        streakObservationJob = viewModelScope.launch {
            manager.observeSummary(userId).collect { summary ->
                _state.update { it.copy(streakDays = summary.currentStreakDays) }
            }
        }
    }

    private fun refreshSocialData() {
        if (!tokenStorage.isLoggedIn()) return
        viewModelScope.launch {
            _state.update { it.copy(isLoadingSocial = true) }
            try {
                coroutineScope {
                    val profileDeferred = async { apiClient.getMyProfile() }
                    val followersDeferred = async { apiClient.getFollowers() }
                    val followingDeferred = async { apiClient.getFollowing() }
                    val requestsDeferred = async { apiClient.getFollowRequests() }
                    val mutedDeferred = async { apiClient.getMutedWorkoutFriendIds() }

                    val profileRes = profileDeferred.await()
                    val followersRes = followersDeferred.await()
                    val followingRes = followingDeferred.await()
                    val requestsRes = requestsDeferred.await()
                    val mutedRes = mutedDeferred.await()

                    mutedRes.onSuccess { mutedList ->
                        socialPrefs.syncMutedWorkoutFriendIds(mutedList)
                    }

                    profileRes.onSuccess { p ->
                        if (p.profileImageUrl != tokenStorage.getProfileImageUrl()) {
                            tokenStorage.setProfileImageUrl(p.profileImageUrl)
                        }
                        _state.update {
                            it.copy(
                                name = p.name.ifBlank { it.name },
                                username = p.username.ifBlank { it.username },
                                profileImageUrl = p.profileImageUrl ?: it.profileImageUrl,
                                followersCount = p.followersCount,
                                followingCount = p.followingCount,
                                mutedWorkoutFriendIds = socialPrefs.getMutedWorkoutFriendIds()
                            )
                        }
                    }
                    followersRes.onSuccess { list ->
                        _state.update {
                            it.copy(
                                followers = list,
                                followersCount = maxOf(it.followersCount, list.size)
                            )
                        }
                    }
                    followingRes.onSuccess { list ->
                        _state.update {
                            it.copy(
                                following = list,
                                followingCount = maxOf(it.followingCount, list.size)
                            )
                        }
                    }
                    if (followersRes.isSuccess || followingRes.isSuccess) {
                        val uniqueFriends = (
                            (followersRes.getOrNull() ?: _state.value.followers).map { it.id } +
                                (followingRes.getOrNull() ?: _state.value.following).map { it.id }
                            ).toSet().size
                        socialPrefs.setFriendsCount(uniqueFriends)
                    }
                    requestsRes.onSuccess { list ->
                        friendActivityMonitor?.updatePendingFollowRequestsCount(list.size)
                        _state.update { it.copy(followRequests = list) }
                    }
                }
            } finally {
                _state.update { it.copy(isLoadingSocial = false) }
            }
        }
    }

    private fun toggleFriendWorkoutTracking(friendUserId: Int) {
        if (friendUserId <= 0) return
        val currentMuted = _state.value.mutedWorkoutFriendIds
        val isCurrentlyMuted = currentMuted.contains(friendUserId)
        val willBeEnabled = isCurrentlyMuted
        socialPrefs.setFriendWorkoutTrackingEnabled(friendUserId, willBeEnabled)
        val updatedMuted = if (willBeEnabled) currentMuted - friendUserId else currentMuted + friendUserId
        val lang = LocalizationManager.currentLanguage
        val message = if (willBeEnabled) {
            trEn("Arkadaşının spor takibi ve bildirimleri açıldı.", "Workout tracking & alerts enabled for this friend.", lang)
        } else {
            trEn("Arkadaşının spor bildirimleri sessize alındı.", "Workout notifications muted for this friend.", lang)
        }
        _state.update {
            it.copy(mutedWorkoutFriendIds = updatedMuted, infoMessage = message)
        }
        viewModelScope.launch {
            apiClient.toggleFriendWorkoutNotifications(friendUserId)
        }
    }

    private fun uploadProfileImage(imageBytes: ByteArray) {
        if (imageBytes.isEmpty()) return
        viewModelScope.launch {
            val lang = LocalizationManager.currentLanguage
            _state.update { it.copy(isUploadingProfileImage = true, errorMessage = null) }
            apiClient.uploadProfileImage(imageBytes)
                .onSuccess { imageUrl ->
                    tokenStorage.setProfileImageUrl(imageUrl)
                    _state.update {
                        it.copy(
                            isUploadingProfileImage = false,
                            profileImageUrl = imageUrl,
                            infoMessage = trEn("Profil fotoğrafı güncellendi.", "Profile photo updated.", lang)
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isUploadingProfileImage = false,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Fotoğraf yükleme",
                                operationEn = "Photo upload",
                                language = lang
                            )
                        )
                    }
                }
        }
    }

    private fun searchUsersDebounced(query: String) {
        socialSearchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _state.update { it.copy(searchResults = emptyList(), isSearchingFriends = false) }
            return
        }
        socialSearchJob = viewModelScope.launch {
            delay(320)
            _state.update { it.copy(isSearchingFriends = true) }
            apiClient.searchUsers(trimmed)
                .onSuccess { users ->
                    _state.update { it.copy(searchResults = users, isSearchingFriends = false) }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isSearchingFriends = false,
                            errorMessage = formatActionableApiError(err, "Kullanıcı arama", "User search")
                        )
                    }
                }
        }
    }

    private fun toggleFollowUser(targetUserId: Int) {
        viewModelScope.launch {
            val lang = LocalizationManager.currentLanguage
            val snapshot = _state.value
            val matchingSearch = snapshot.searchResults.firstOrNull { it.id == targetUserId }
            val matchingFollower = snapshot.followers.firstOrNull { it.id == targetUserId }
            val matchingSelected = snapshot.selectedFriendProfile?.takeIf { it.id == targetUserId }
            val matchingHealth = snapshot.selectedFriendHealthProfile?.takeIf { it.userId == targetUserId }

            val wasFollowing = matchingHealth?.isFollowedByMe
                ?: matchingSelected?.isFollowedByMe
                ?: matchingSearch?.isFollowedByMe
                ?: matchingFollower?.isFollowedByMe
                ?: snapshot.following.any { it.id == targetUserId }
            val priorReqStatus = matchingHealth?.followRequestStatus
                ?: matchingSelected?.followRequestStatus
                ?: matchingSearch?.followRequestStatus
                ?: matchingFollower?.followRequestStatus
            val wasPending = !wasFollowing && priorReqStatus == "PENDING"
            val nextReqStatus = if (!wasFollowing && !wasPending) "PENDING" else null

            _state.update { it.copy(pendingActionUserIds = it.pendingActionUserIds + targetUserId) }
            apiClient.toggleFollowUser(targetUserId)
                .onSuccess {
                    val currentQuery = _state.value.friendSearchQuery.trim()
                    if (currentQuery.length >= 2) {
                        apiClient.searchUsers(currentQuery).onSuccess { users ->
                            _state.update { it.copy(searchResults = users) }
                        }
                    }
                    refreshSocialData()
                    _state.update { current ->
                        val updatedSelected = current.selectedFriendProfile?.takeIf { it.id == targetUserId }?.copy(
                            isFollowedByMe = false,
                            followRequestStatus = nextReqStatus
                        ) ?: current.selectedFriendProfile
                        val updatedHealth = current.selectedFriendHealthProfile?.takeIf { it.userId == targetUserId }?.copy(
                            isFollowedByMe = false,
                            followRequestStatus = nextReqStatus
                        ) ?: current.selectedFriendHealthProfile
                        current.copy(
                            selectedFriendProfile = updatedSelected,
                            selectedFriendHealthProfile = updatedHealth,
                            pendingActionUserIds = current.pendingActionUserIds - targetUserId
                        )
                    }
                    if (_state.value.selectedFriendProfile?.id == targetUserId) {
                        apiClient.getFriendHealthProfile(targetUserId).onSuccess { profile ->
                            _state.update { current ->
                                if (current.selectedFriendProfile?.id == targetUserId) {
                                    current.copy(selectedFriendHealthProfile = profile)
                                } else {
                                    current
                                }
                            }
                        }
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            pendingActionUserIds = it.pendingActionUserIds - targetUserId,
                            errorMessage = formatActionableApiError(err, "Takip işlemi", "Follow action", language = lang)
                        )
                    }
                }
        }
    }

    private fun removeFollower(followerUserId: Int) {
        viewModelScope.launch {
            val lang = LocalizationManager.currentLanguage
            _state.update { it.copy(pendingActionUserIds = it.pendingActionUserIds + followerUserId) }
            apiClient.removeFollower(followerUserId)
                .onSuccess {
                    _state.update { current ->
                        val updatedFollowers = current.followers.filterNot { it.id == followerUserId }
                        current.copy(
                            followers = updatedFollowers,
                            followersCount = updatedFollowers.size,
                            pendingActionUserIds = current.pendingActionUserIds - followerUserId,
                            infoMessage = trEn("Takipçi çıkarıldı.", "Follower removed.", lang)
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            pendingActionUserIds = it.pendingActionUserIds - followerUserId,
                            errorMessage = formatActionableApiError(err, "Takipçi çıkarma", "Remove follower", language = lang)
                        )
                    }
                }
        }
    }

    private fun acceptFollowRequest(requestId: Int) {
        viewModelScope.launch {
            val lang = LocalizationManager.currentLanguage
            apiClient.acceptFollowRequest(requestId)
                .onSuccess {
                    _state.update {
                        val remaining = it.followRequests.filterNot { r -> r.id == requestId }
                        friendActivityMonitor?.updatePendingFollowRequestsCount(remaining.size)
                        it.copy(
                            followRequests = remaining,
                            infoMessage = trEn("Arkadaşlık isteği kabul edildi.", "Friend request accepted.", lang)
                        )
                    }
                    refreshSocialData()
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(errorMessage = formatActionableApiError(err, "İstek kabulü", "Accept request", language = lang))
                    }
                }
        }
    }

    private fun rejectFollowRequest(requestId: Int) {
        viewModelScope.launch {
            val lang = LocalizationManager.currentLanguage
            apiClient.rejectFollowRequest(requestId)
                .onSuccess {
                    _state.update {
                        val remaining = it.followRequests.filterNot { r -> r.id == requestId }
                        friendActivityMonitor?.updatePendingFollowRequestsCount(remaining.size)
                        it.copy(followRequests = remaining)
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(errorMessage = formatActionableApiError(err, "İstek reddi", "Reject request", language = lang))
                    }
                }
        }
    }

    private fun selectFriendProfile(user: FriendUserDto?) {
        friendProfileJob?.cancel()
        if (user == null) {
            _state.update {
                it.copy(
                    selectedFriendProfile = null,
                    selectedFriendHealthProfile = null,
                    isLoadingFriendProfile = false,
                    friendProfileError = null
                )
            }
            return
        }
        _state.update {
            it.copy(
                selectedFriendProfile = user,
                selectedFriendHealthProfile = null,
                isLoadingFriendProfile = true,
                friendProfileError = null
            )
        }
        if (_state.value.isGuest) {
            _state.update { it.copy(isLoadingFriendProfile = false) }
            return
        }
        friendProfileJob = viewModelScope.launch {
            val lang = LocalizationManager.currentLanguage
            apiClient.getFriendHealthProfile(user.id)
                .onSuccess { profile ->
                    _state.update {
                        it.copy(
                            selectedFriendHealthProfile = profile,
                            isLoadingFriendProfile = false,
                            friendProfileError = null
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoadingFriendProfile = false,
                            friendProfileError = formatActionableApiError(
                                err,
                                "Arkadaş profili yükleme",
                                "Load friend profile",
                                language = lang
                            )
                        )
                    }
                }
        }
    }

    private fun scheduleAutoSave(debounceMs: Long) {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            if (debounceMs > 0) {
                delay(debounceMs)
            }
            persistProfileChanges()
        }
    }

    // ── Profile Persistence & Nutrition Goals ────────────────────────────

    private fun persistBodyMetricsToPrefs(s: ProfileState) {
        profilePrefs.setWeight(s.weightKg)
        profilePrefs.setTargetWeight(s.targetWeightKg)
        profilePrefs.setHeight(s.heightCm)
        profilePrefs.setAge(s.age)
        profilePrefs.setGender(s.gender)
        profilePrefs.setFitnessGoal(s.fitnessGoal)
    }

    private suspend fun persistProfileChanges(ensureInitialWeight: Boolean = false) {
        val s = _state.value
        val userId = s.userId
        if (userId == 0) return

        try {
            persistBodyMetricsToPrefs(s)
            settings.putBoolean("dark_mode", s.isDarkMode)
            settings.putString("theme_accent", s.themeAccent.id)

            // Update Nutrition Goal with recalculated calories + macros (goal, weight, height, age, gender)
            val macros = calculateMacroTargets(s.weightKg, s.heightCm, s.age, s.gender, s.fitnessGoal, bodyFatPercent = s.latestBodyFatPercent)
            val currentGoal = database.observeNutritionGoal(userId).firstOrNull() ?: NutritionGoal(id = "goal_$userId", userId = userId)
            val updatedGoal =
                currentGoal.copy(
                    calories = macros.calories,
                    proteinG = macros.proteinG,
                    carbsG = macros.carbsG,
                    fatG = macros.fatG,
                    fitnessGoal = s.fitnessGoal.id,
                    heightCm = s.heightCm.takeIf { it > 0.0 },
                    age = s.age.takeIf { it > 0 },
                    gender = s.gender.takeIf { it.isNotBlank() },
                    updatedAt = currentTimeMillis(),
                    syncStatus = SyncStatus.PENDING
                )
            // Target changes re-score history; never celebrate badges caused by a goal switch
            if (gamificationManager != null) {
                gamificationManager.runQuietly { database.upsertNutritionGoal(updatedGoal) }
            } else {
                database.upsertNutritionGoal(updatedGoal)
            }
            _state.update { it.copy(nutritionGoal = updatedGoal) }

            // Kilo ve hedef kilo kaydı kontrolü:
            val today = getTodayIso()
            val existingWeights = database.getWeights(userId).sortedBy { it.date }
            val todayEntry = existingWeights.find { it.date == today }
            val now = currentTimeMillis()

            when (
                resolveProfileWeightPersistAction(
                    hasUserModifiedWeight = hasUserModifiedWeight,
                    ensureInitialWeight = ensureInitialWeight,
                    existingWeights = existingWeights,
                    targetWeightKg = s.targetWeightKg
                )
            ) {
                ProfileWeightPersistAction.UPSERT_TODAY_WEIGHT -> {
                    val entry = WeightEntry(
                        id = todayEntry?.id ?: "weight_${userId}_${today}",
                        userId = userId,
                        date = today,
                        weightKg = s.weightKg,
                        targetWeightKg = s.targetWeightKg,
                        bodyFatPercent = todayEntry?.bodyFatPercent,
                        muscleMassKg = todayEntry?.muscleMassKg,
                        musclePercent = todayEntry?.musclePercent,
                        note = todayEntry?.note ?: trEn("Profil Kilo Kaydı", "Profile Weight Entry"),
                        createdAt = todayEntry?.createdAt ?: now,
                        updatedAt = now,
                        syncStatus = SyncStatus.PENDING
                    )
                    if (gamificationManager != null) {
                        gamificationManager.runQuietly { database.upsertWeight(entry) }
                    } else {
                        database.upsertWeight(entry)
                    }
                    hasUserModifiedWeight = false
                }
                ProfileWeightPersistAction.UPDATE_LATEST_TARGET_ONLY -> {
                    val latest = existingWeights.lastOrNull()
                    if (latest != null && latest.targetWeightKg != s.targetWeightKg) {
                        database.upsertWeight(
                            latest.copy(
                                targetWeightKg = s.targetWeightKg,
                                updatedAt = now,
                                syncStatus = SyncStatus.PENDING
                            )
                        )
                    }
                }
                ProfileWeightPersistAction.NONE -> Unit
            }

            // Cloud sync in background
            syncEngine.sync()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Quietly retain offline SSOT
        }
    }

    private fun saveProfile() {
        viewModelScope.launch {
            val lang = LocalizationManager.currentLanguage
            _state.update { it.copy(isSaving = true) }
            try {
                persistProfileChanges(ensureInitialWeight = true)
                val savedMsg = trEn("Değişiklikler kaydedildi.", "Changes saved.", lang)
                _state.update { it.copy(isSaving = false) }
                _effects.send(ProfileEffect.ShowToast(savedMsg))
                _effects.send(ProfileEffect.NavigateBack)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = formatActionableApiError(
                            error = e,
                            operationTr = "Profil kaydı",
                            operationEn = "Saving profile",
                            language = lang
                        )
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        val s = _state.value
        if (s.userId != 0 && tokenStorage.hasActiveSession() && tokenStorage.getUserId() == s.userId) {
            persistBodyMetricsToPrefs(s)
        }
    }

    // ── Huawei Health Cloud Sync ─────────────────────────────────────────

    private fun refreshHuaweiStatus() {
        if (!tokenStorage.isAuthenticated()) return
        val wasConnected = _state.value.isHuaweiConnected || deviceSyncPrefs.isHuaweiConnected()
        viewModelScope.launch {
            apiClient.getHuaweiStatus().onSuccess { status ->
                deviceSyncPrefs.setHuaweiConnected(status.connected)
                _state.update {
                    it.copy(
                        isHuaweiConnected = status.connected,
                        isHuaweiNeedsReauth = status.needsReauth
                    )
                }
                if (!wasConnected && status.connected && !status.needsReauth) {
                    syncHuaweiNow(showConnectedFeedback = true)
                }
            }
        }
    }

    private fun connectHuawei() {
        val lang = LocalizationManager.currentLanguage
        if (!tokenStorage.isAuthenticated()) {
            _state.update {
                it.copy(
                    errorMessage = trEn(
                        "Huawei Sağlık bağlamak için lütfen önce hesabınıza giriş yapın.",
                        "Please sign in to your account before connecting Huawei Health.",
                        lang
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isHuaweiBusy = true, errorMessage = null, infoMessage = null) }
            apiClient.getHuaweiAuthUrl()
                .onSuccess { res ->
                    _state.update { it.copy(isHuaweiBusy = false) }
                    _effects.send(ProfileEffect.OpenExternalUrl(res.authUrl))
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isHuaweiBusy = false,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Huawei Sağlık bağlantısı",
                                operationEn = "Huawei Health connection",
                                language = lang
                            )
                        )
                    }
                }
        }
    }

    private fun handleHuaweiCallback(status: String, reason: String?) {
        val lang = LocalizationManager.currentLanguage
        if (status.equals("connected", ignoreCase = true)) {
            deviceSyncPrefs.setHuaweiConnected(true)
            _state.update {
                it.copy(
                    isHuaweiConnected = true,
                    isHuaweiNeedsReauth = false,
                    errorMessage = null
                )
            }
            syncHuaweiNow(showConnectedFeedback = true)
        } else {
            val detail = reason?.trim()?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            _state.update {
                it.copy(
                    isHuaweiBusy = false,
                    errorMessage = trEn(
                        "Huawei Sağlık yetkilendirmesi tamamlanamadı$detail.",
                        "Huawei Health authorization could not complete$detail.",
                        lang
                    )
                )
            }
        }
    }

    private fun syncHuaweiNow(showConnectedFeedback: Boolean) {
        val lang = LocalizationManager.currentLanguage
        if (!tokenStorage.isAuthenticated()) {
            _state.update {
                it.copy(
                    isHuaweiBusy = false,
                    errorMessage = trEn(
                        "Huawei Sağlık eşitlemesi için oturum açmanız gerekiyor.",
                        "Please sign in to sync Huawei Health.",
                        lang
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isHuaweiBusy = true, errorMessage = null, infoMessage = null) }
            apiClient.syncHuaweiHealth(days = 7)
                .onSuccess { dto ->
                    deviceSyncPrefs.setHuaweiConnected(dto.connected)
                    if (!dto.connected || dto.needsReauth) {
                        val reauthMsg = trEn(
                            "Huawei Sağlık yetkisinin yenilenmesi gerekiyor. Lütfen yeniden bağlanın.",
                            "Huawei Health authorization needs to be renewed. Please reconnect.",
                            lang
                        )
                        _state.update {
                            it.copy(
                                isHuaweiBusy = false,
                                isHuaweiConnected = dto.connected,
                                isHuaweiNeedsReauth = dto.needsReauth,
                                errorMessage = reauthMsg
                            )
                        }
                        return@onSuccess
                    }
                    val snapshot = dto.toDeviceHealthSnapshot()
                    val summary = deviceHealthSyncManager.mergeSnapshot(snapshot)
                    deviceSyncPrefs.setLastHuaweiSyncMs(currentTimeMillis())
                    val baseMsg = if (showConnectedFeedback && summary.totalChanges == 0 && dto.warnings.isEmpty()) {
                        trEn(
                            "Huawei Sağlık bağlandı ✓ Verileriniz eşitlendi.",
                            "Huawei Health connected ✓ Your data is synced.",
                            lang
                        )
                    } else {
                        summary.toUserMessage(lang)
                    }
                    val activityRecordsWarning = dto.warnings.firstOrNull {
                        it.startsWith("activityRecords", ignoreCase = true)
                    }
                    val warningErrorMessage = when {
                        activityRecordsWarning != null && activityRecordsWarning.contains("403_scope_not_approved") -> trEn(
                            "Huawei egzersiz kayıtları izni (activityrecord.read) AppGallery Connect tarafında henüz aktif değil. Günlük adımlar eşitlendi.",
                            "Huawei workout records permission (activityrecord.read) is not yet enabled on AppGallery Connect. Daily steps synced.",
                            lang
                        )
                        activityRecordsWarning != null && activityRecordsWarning.contains("(403)") -> trEn(
                            "Huawei egzersiz kayıtlarına erişim reddedildi: $activityRecordsWarning",
                            "Huawei denied workout records access: $activityRecordsWarning",
                            lang
                        )
                        activityRecordsWarning != null -> trEn(
                            "Huawei egzersiz kayıtları alınamadı: $activityRecordsWarning",
                            "Could not fetch Huawei workout records: $activityRecordsWarning",
                            lang
                        )
                        else -> null
                    }
                    val warningSummarySuffix = when {
                        activityRecordsWarning != null &&
                            (activityRecordsWarning.contains("403_scope_not_approved") || activityRecordsWarning.contains("(403)")) -> trEn(
                            "\n⚠️ Egzersiz izni bekleniyor (403)",
                            "\n⚠️ Workout permission pending (403)",
                            lang
                        )
                        activityRecordsWarning != null -> trEn(
                            "\n⚠️ Egzersiz kayıtları alınamadı",
                            "\n⚠️ Workout records unavailable",
                            lang
                        )
                        dto.warnings.isNotEmpty() -> trEn(
                            "\n⚠️ Uyarı: ${dto.warnings.first()}",
                            "\n⚠️ Warning: ${dto.warnings.first()}",
                            lang
                        )
                        else -> ""
                    }
                    val msg = baseMsg + warningSummarySuffix
                    _state.update {
                        it.copy(
                            isHuaweiBusy = false,
                            isHuaweiConnected = true,
                            isHuaweiNeedsReauth = false,
                            hasConnectedDevice = true,
                            lastHuaweiSyncSummary = msg,
                            lastDeviceSyncSummary = msg,
                            errorMessage = warningErrorMessage
                        )
                    }
                    if (showConnectedFeedback) {
                        _effects.send(
                            ProfileEffect.ShowToast(
                                trEn(
                                    "Huawei Sağlık bağlandı ✓",
                                    "Huawei Health connected ✓",
                                    lang
                                )
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isHuaweiBusy = false,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Huawei Sağlık eşitlemesi",
                                operationEn = "Huawei Health sync",
                                language = lang
                            )
                        )
                    }
                }
        }
    }

    private fun disconnectHuawei() {
        val lang = LocalizationManager.currentLanguage
        viewModelScope.launch {
            _state.update { it.copy(isHuaweiBusy = true, errorMessage = null, infoMessage = null) }
            apiClient.disconnectHuaweiHealth()
                .onSuccess {
                    deviceSyncPrefs.setHuaweiConnected(false)
                    deviceSyncPrefs.setLastHuaweiSyncMs(0L)
                    val msg = trEn("Huawei Sağlık bağlantısı kesildi.", "Huawei Health disconnected.", lang)
                    _state.update {
                        it.copy(
                            isHuaweiBusy = false,
                            isHuaweiConnected = false,
                            isHuaweiNeedsReauth = false,
                            lastHuaweiSyncSummary = null
                        )
                    }
                    _effects.send(ProfileEffect.ShowToast(msg))
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isHuaweiBusy = false,
                            errorMessage = formatActionableApiError(
                                error = err,
                                operationTr = "Huawei bağlantısı kesme",
                                operationEn = "Huawei disconnect",
                                language = lang
                            )
                        )
                    }
                }
        }
    }

    private fun updateExcludedIngredient(raw: String, toggle: Boolean) {
        val key = MealPreferencesCatalog.normalizeKey(raw, MealPreferencesCatalog.allergyPresets)
        if (key.isBlank()) return
        val userId = tokenStorage.getUserId()

        _state.update { current ->
            val wasPresent = key in current.excludedIngredients
            val newExcluded = if (toggle && wasPresent) {
                current.excludedIngredients - key
            } else {
                current.excludedIngredients + key
            }
            val addedNow = key in newExcluded && !wasPresent
            val newFavorites = if (addedNow) {
                current.favoriteIngredients - MealPreferencesCatalog.conflictingFavoritesForExcluded(key)
            } else {
                current.favoriteIngredients
            }

            if (userId != 0) {
                nutritionPrefs.setExcludedFoodIngredients(newExcluded, userId)
                nutritionPrefs.setFavoriteFoodIngredients(newFavorites, userId)
            }

            current.copy(
                excludedIngredients = newExcluded,
                favoriteIngredients = newFavorites
            )
        }
    }

    private fun updateFavoriteIngredient(raw: String, toggle: Boolean) {
        val key = MealPreferencesCatalog.normalizeKey(raw, MealPreferencesCatalog.favoritePresets)
        if (key.isBlank()) return
        val userId = tokenStorage.getUserId()

        _state.update { current ->
            val wasPresent = key in current.favoriteIngredients
            val newFavorites = if (toggle && wasPresent) {
                current.favoriteIngredients - key
            } else {
                current.favoriteIngredients + key
            }
            val addedNow = key in newFavorites && !wasPresent
            val newExcluded = if (addedNow) {
                current.excludedIngredients - MealPreferencesCatalog.conflictingExcludesForFavorite(key)
            } else {
                current.excludedIngredients
            }

            if (userId != 0) {
                nutritionPrefs.setFavoriteFoodIngredients(newFavorites, userId)
                nutritionPrefs.setExcludedFoodIngredients(newExcluded, userId)
            }

            current.copy(
                excludedIngredients = newExcluded,
                favoriteIngredients = newFavorites
            )
        }
    }
}
