package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.ExerciseWeightMode
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.PlannedExercise
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
import com.yusufteker.healthtrack.core.model.ReadyWorkoutCatalog
import com.yusufteker.healthtrack.core.model.SharedWorkoutProgramDto
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.UserBiometrics
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutPlannerPreferences
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.core.model.toShareRequest
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.network.formatActionableApiError
import com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.sync.WorkoutProgramGenerator
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlin.math.abs
import kotlin.math.round
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class WorkoutPlannerViewModel(
    private val database: HealthDatabase,
    private val apiClient: HealthApiClient,
    private val tokenStorage: TokenStorage,
    private val syncEngine: SyncEngine
) : ViewModel() {

    private val _state = MutableStateFlow(WorkoutPlannerState())
    val state: StateFlow<WorkoutPlannerState> = _state.asStateFlow()

    private val _effects = Channel<WorkoutPlannerEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var restTimerJob: Job? = null

    init {
        loadInitialData()
    }

    private fun currentUserId(): Int = tokenStorage.getUserId().takeIf { it != 0 } ?: -1

    private fun loadInitialData() {
        viewModelScope.launch {
            val userId = currentUserId()
            val goal = database.observeNutritionGoal(userId).firstOrNull()
            val weights = database.observeWeights(userId).firstOrNull().orEmpty()
            val latestWeightEntry = weights.filterNot { it.isDeleted }
                .maxByOrNull { it.date }
            val latestWeight = latestWeightEntry?.weightKg
                ?: tokenStorage.profile.getWeight().takeIf { it > 0.0 }
                ?: 75.0
            val resolvedHeight = goal?.heightCm?.takeIf { it > 100.0 }
                ?: tokenStorage.profile.getHeight().takeIf { it > 100.0 }
                ?: 175.0
            val resolvedAge = goal?.age?.takeIf { it in 12..100 }
                ?: tokenStorage.profile.getAge().takeIf { it in 12..100 }
                ?: 28
            val resolvedGender = goal?.gender?.takeIf { it.isNotBlank() }
                ?: tokenStorage.profile.getGender().takeIf { it.isNotBlank() }
                ?: "MALE"
            val biometrics = UserBiometrics(
                weightKg = latestWeight,
                heightCm = resolvedHeight,
                age = resolvedAge,
                gender = resolvedGender,
                bodyFatPercent = latestWeightEntry?.bodyFatPercent,
                muscleMassKg = latestWeightEntry?.muscleMassKg,
                musclePercent = latestWeightEntry?.musclePercent
            )

            val savedPrefs = database.getWorkoutPlannerPreferencesSync(userId)
            val existingProgram = database.getActiveWorkoutProgramSync(userId)
            val savedPrograms = database.getSavedWorkoutProgramsSync(userId)
            val todayIso = getTodayIso()
            val todayDayIndex = runCatching { LocalDate.parse(todayIso).dayOfWeek.ordinal }.getOrDefault(0)

            val resolvedGoal = goal?.parsedFitnessGoal ?: existingProgram?.goal ?: FitnessGoal.BUILD_MUSCLE
            val resolvedDaysPerWeek = existingProgram?.daysPerWeek ?: savedPrefs?.defaultDaysPerWeek ?: 4
            val mergedFavorites = buildSet {
                savedPrefs?.favoriteEquipment?.let(::addAll)
                existingProgram?.inventory?.favoriteEquipment?.let(::addAll)
            }
            val mergedEquipWeights = buildMap {
                savedPrefs?.equipmentWeightsKg?.let(::putAll)
                existingProgram?.inventory?.equipmentWeightsKg?.let(::putAll)
            }
            val baseInventory = existingProgram?.inventory ?: savedPrefs?.inventory ?: _state.value.inventory
            val resolvedRestDays = if (baseInventory.restDayIndices.isEmpty() && resolvedDaysPerWeek < 7) {
                (0..6).toSet() - WorkoutProgramGenerator.trainingDayIndicesForCount(resolvedDaysPerWeek)
            } else {
                baseInventory.restDayIndices
            }
            val resolvedInventory = baseInventory.copy(
                favoriteEquipment = mergedFavorites,
                equipmentWeightsKg = mergedEquipWeights,
                restDayIndices = resolvedRestDays
            )
            val mergedLastWeights = buildMap {
                savedPrefs?.exerciseLastWeightsKg?.let(::putAll)
                existingProgram?.exerciseLastWeightsKg?.let(::putAll)
            }

            _state.update { current ->
                current.copy(
                    isLoading = false,
                    mode = if (existingProgram != null) WorkoutPlannerMode.DASHBOARD else WorkoutPlannerMode.WIZARD,
                    wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                    userWeightKg = latestWeight,
                    userBiometrics = biometrics,
                    todayIso = todayIso,
                    fitnessGoal = resolvedGoal,
                    experienceLevel = existingProgram?.level ?: savedPrefs?.defaultLevel ?: WorkoutExperienceLevel.INTERMEDIATE,
                    duration = existingProgram?.duration ?: savedPrefs?.defaultDuration ?: WorkoutProgramDuration.WEEKLY,
                    daysPerWeek = resolvedDaysPerWeek,
                    sessionMinutes = existingProgram?.sessionMinutes ?: savedPrefs?.defaultSessionMinutes ?: 45,
                    inventory = resolvedInventory,
                    activeProgram = existingProgram,
                    savedPrograms = savedPrograms,
                    selectedWeekNumber = existingProgram?.activeWeekNumber ?: 1,
                    selectedDayIndex = todayDayIndex,
                    lastWeightsKg = mergedLastWeights,
                    favoriteEquipment = mergedFavorites,
                    equipmentWeightsKg = mergedEquipWeights,
                    isGuest = tokenStorage.isGuest() || userId <= 0
                )
            }
            if (!tokenStorage.isGuest() && userId > 0) {
                refreshSharedPrograms(silent = true)
            }
        }
    }

    fun onIntent(intent: WorkoutPlannerIntent) {
        when (intent) {
            WorkoutPlannerIntent.OnCloseClicked -> {
                stopRestTimer()
                _effects.trySend(WorkoutPlannerEffect.ClosePlanner)
            }
            WorkoutPlannerIntent.OnBackPressed -> handleBackPress()

            // Studio & Ready-Made Templates
            is WorkoutPlannerIntent.OnSelectStudioTab -> _state.update { current ->
                current.copy(
                    studioTab = intent.tab,
                    creationMode = when (intent.tab) {
                        WorkoutStudioTab.MANUAL_CUSTOM -> ProgramCreationMode.MANUAL
                        else -> ProgramCreationMode.AI_SMART
                    }
                )
            }
            WorkoutPlannerIntent.OnOpenReadyTemplates -> _state.update {
                it.copy(
                    mode = WorkoutPlannerMode.WIZARD,
                    studioTab = WorkoutStudioTab.READY_PROGRAMS,
                    wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                    isEditingEquipmentOnly = false
                )
            }
            is WorkoutPlannerIntent.OnReadyCategorySelected -> _state.update {
                it.copy(readyProgramCategory = intent.category)
            }
            is WorkoutPlannerIntent.OnReadySearchQueryChanged -> _state.update {
                it.copy(readyProgramSearchQuery = intent.query)
            }
            is WorkoutPlannerIntent.OnPreviewReadyTemplate -> _state.update {
                it.copy(
                    previewingReadyTemplateId = intent.templateId,
                    previewReadyDuration = WorkoutProgramDuration.WEEKLY
                )
            }
            is WorkoutPlannerIntent.OnPreviewReadyDurationSelected -> _state.update {
                it.copy(previewReadyDuration = intent.duration)
            }
            is WorkoutPlannerIntent.OnStartReadyTemplate -> startReadyTemplate(
                templateId = intent.templateId,
                duration = intent.duration,
                asSavedOnly = false
            )
            is WorkoutPlannerIntent.OnSaveReadyTemplateToLibrary -> startReadyTemplate(
                templateId = intent.templateId,
                duration = intent.duration,
                asSavedOnly = true
            )
            WorkoutPlannerIntent.OnQuickGenerateNow -> {
                _state.update { it.copy(creationMode = ProgramCreationMode.AI_SMART) }
                generateOrSaveWizard()
            }
            WorkoutPlannerIntent.OnQuickCreateManualNow -> createQuickManualAndOpenPicker()

            is WorkoutPlannerIntent.OnSelectWizardStep -> _state.update {
                it.copy(wizardStep = intent.step)
            }
            WorkoutPlannerIntent.OnNextWizardStep -> {
                val step = _state.value.wizardStep
                when (step) {
                    WorkoutWizardStep.MODE_AND_GOAL -> _state.update {
                        it.copy(wizardStep = WorkoutWizardStep.ENVIRONMENT_AND_DAYS)
                    }
                    WorkoutWizardStep.ENVIRONMENT_AND_DAYS -> _state.update { current ->
                        val activeDays = (0..6).filterNot { current.inventory.isRestDay(it) }
                        val nextFocusDay = if (current.wizardFocusedDayIndex in activeDays) {
                            current.wizardFocusedDayIndex
                        } else {
                            activeDays.firstOrNull() ?: 0
                        }
                        current.copy(
                            wizardStep = WorkoutWizardStep.DAY_MUSCLE_FOCUS,
                            wizardFocusedDayIndex = nextFocusDay
                        )
                    }
                    WorkoutWizardStep.DAY_MUSCLE_FOCUS -> _state.update {
                        it.copy(wizardStep = WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS)
                    }
                    WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS -> generateOrSaveWizard()
                }
            }
            is WorkoutPlannerIntent.OnCreationModeSelected -> _state.update {
                it.copy(creationMode = intent.mode)
            }
            is WorkoutPlannerIntent.OnDurationSelected -> _state.update {
                it.copy(duration = intent.duration)
            }
            is WorkoutPlannerIntent.OnGoalSelected -> _state.update {
                it.copy(fitnessGoal = intent.goal)
            }
            is WorkoutPlannerIntent.OnLevelSelected -> _state.update {
                it.copy(experienceLevel = intent.level)
            }
            is WorkoutPlannerIntent.OnSplitSelected -> _state.update {
                it.copy(preferredSplit = intent.split)
            }
            is WorkoutPlannerIntent.OnDaysPerWeekChanged -> _state.update { current ->
                val clamped = intent.days.coerceIn(1, 7)
                val updatedInventory = if (current.inventory.environment == TrainingEnvironment.HYBRID) {
                    val (dayEnvs, restDays) = buildDefaultHybridSchedule(clamped)
                    current.inventory.copy(
                        dayEnvironments = dayEnvs,
                        restDayIndices = restDays
                    )
                } else {
                    val restDays = (0..6).toSet() - WorkoutProgramGenerator.trainingDayIndicesForCount(clamped)
                    current.inventory.copy(restDayIndices = restDays)
                }
                current.copy(
                    daysPerWeek = clamped,
                    inventory = updatedInventory
                )
            }
            is WorkoutPlannerIntent.OnSessionMinutesChanged -> _state.update {
                it.copy(sessionMinutes = intent.minutes.coerceIn(20, 90))
            }
            is WorkoutPlannerIntent.OnProgramNameChanged -> _state.update {
                it.copy(customProgramName = intent.name)
            }
            is WorkoutPlannerIntent.OnSmartOnlyFavoritesChanged -> _state.update {
                it.copy(smartOnlyFavorites = intent.onlyFavorites)
            }

            is WorkoutPlannerIntent.OnEnvironmentSelected -> _state.update { current ->
                val updatedInventory = if (intent.environment == TrainingEnvironment.HYBRID) {
                    if (current.inventory.restDayIndices.isEmpty() && current.daysPerWeek < 7) {
                        val (dayEnvs, restDays) = buildDefaultHybridSchedule(current.daysPerWeek)
                        current.inventory.copy(
                            environment = intent.environment,
                            dayEnvironments = dayEnvs,
                            restDayIndices = restDays
                        )
                    } else {
                        current.inventory.copy(environment = intent.environment)
                    }
                } else {
                    val restDays = if (current.inventory.restDayIndices.isEmpty() && current.daysPerWeek < 7) {
                        (0..6).toSet() - WorkoutProgramGenerator.trainingDayIndicesForCount(current.daysPerWeek)
                    } else {
                        current.inventory.restDayIndices
                    }
                    current.inventory.copy(
                        environment = intent.environment,
                        restDayIndices = restDays
                    )
                }
                val defaultTab = when (intent.environment) {
                    TrainingEnvironment.GYM -> TrainingEnvironment.GYM
                    TrainingEnvironment.HOME, TrainingEnvironment.HYBRID -> TrainingEnvironment.HOME
                }
                current.copy(
                    inventory = updatedInventory,
                    activeEquipmentTab = defaultTab,
                    equipmentMuscleFilter = null
                )
            }
            is WorkoutPlannerIntent.OnToggleTrainingDay -> _state.update { current ->
                val inv = current.inventory
                val currentRest = inv.restDayIndices.toMutableSet()
                val idx = intent.dayIndex.coerceIn(0, 6)
                if (idx in currentRest) {
                    currentRest.remove(idx)
                } else {
                    val activeCount = (0..6).count { it !in currentRest }
                    if (activeCount > 1) {
                        currentRest.add(idx)
                    }
                }
                val newActiveDays = (0..6).count { it !in currentRest }.coerceIn(1, 7)
                val prunedFocus = inv.dayMuscleFocus.filterKeys { it !in currentRest }
                val activeDays = (0..6).filterNot { it in currentRest }
                val nextFocusDay = if (current.wizardFocusedDayIndex in activeDays) {
                    current.wizardFocusedDayIndex
                } else {
                    activeDays.firstOrNull() ?: 0
                }
                current.copy(
                    daysPerWeek = newActiveDays,
                    wizardFocusedDayIndex = nextFocusDay,
                    inventory = inv.copy(
                        restDayIndices = currentRest,
                        dayMuscleFocus = prunedFocus
                    )
                )
            }
            is WorkoutPlannerIntent.OnToggleHybridDayEnvironment -> _state.update { current ->
                val inv = current.inventory
                val currentMap = inv.dayEnvironments.toMutableMap()
                val currentRest = inv.restDayIndices.toMutableSet()
                val idx = intent.dayIndex.coerceIn(0, 6)

                if (idx in currentRest) {
                    // Rest -> Gym
                    currentRest.remove(idx)
                    currentMap[idx] = TrainingEnvironment.GYM
                } else {
                    val existing = currentMap[idx] ?: TrainingEnvironment.GYM
                    if (existing == TrainingEnvironment.GYM) {
                        // Gym -> Home
                        currentMap[idx] = TrainingEnvironment.HOME
                    } else {
                        // Home -> Rest (keep at least 1 active training day in the week)
                        val activeCount = (0..6).count { it !in currentRest }
                        if (activeCount > 1) {
                            currentRest.add(idx)
                        } else {
                            currentMap[idx] = TrainingEnvironment.GYM
                        }
                    }
                }
                val newActiveDays = (0..6).count { it !in currentRest }.coerceIn(1, 7)
                val prunedFocus = inv.dayMuscleFocus.filterKeys { it !in currentRest }
                val activeDays = (0..6).filterNot { it in currentRest }
                val nextFocusDay = if (current.wizardFocusedDayIndex in activeDays) {
                    current.wizardFocusedDayIndex
                } else {
                    activeDays.firstOrNull() ?: 0
                }
                current.copy(
                    daysPerWeek = newActiveDays,
                    wizardFocusedDayIndex = nextFocusDay,
                    inventory = inv.copy(
                        dayEnvironments = currentMap,
                        restDayIndices = currentRest,
                        dayMuscleFocus = prunedFocus
                    )
                )
            }

            is WorkoutPlannerIntent.OnSelectWizardFocusDay -> _state.update {
                it.copy(wizardFocusedDayIndex = intent.dayIndex.coerceIn(0, 6))
            }
            is WorkoutPlannerIntent.OnToggleWizardDayMuscle -> toggleWizardDayMuscle(
                dayIndex = intent.dayIndex,
                muscle = intent.muscle
            )
            is WorkoutPlannerIntent.OnClearWizardDayFocus -> _state.update { current ->
                current.copy(
                    inventory = current.inventory.copy(
                        dayMuscleFocus = current.inventory.dayMuscleFocus - intent.dayIndex
                    )
                )
            }
            WorkoutPlannerIntent.OnResetAllWizardDayFocus -> _state.update { current ->
                current.copy(
                    inventory = current.inventory.copy(dayMuscleFocus = emptyMap())
                )
            }
            WorkoutPlannerIntent.OnSetAllWizardDaysFullBody -> _state.update { current ->
                val activeDays = (0..6).filterNot { current.inventory.isRestDay(it) }
                val allFullBody = activeDays.associateWith { setOf(MuscleCategory.FULL_BODY) }
                current.copy(
                    inventory = current.inventory.copy(dayMuscleFocus = allFullBody)
                )
            }
            is WorkoutPlannerIntent.OnSetEquipmentGridColumns -> _state.update {
                it.copy(equipmentGridColumns = intent.columns.coerceIn(2, 3))
            }

            is WorkoutPlannerIntent.OnSelectEquipmentTab -> _state.update {
                val safeTab = if (intent.tab == TrainingEnvironment.GYM) {
                    TrainingEnvironment.GYM
                } else {
                    TrainingEnvironment.HOME
                }
                it.copy(
                    activeEquipmentTab = safeTab,
                    equipmentMuscleFilter = null
                )
            }
            is WorkoutPlannerIntent.OnEquipmentMuscleFilterSelected -> _state.update {
                it.copy(equipmentMuscleFilter = intent.muscle, showOnlyFavoriteEquipment = false)
            }
            is WorkoutPlannerIntent.OnSetEquipmentFavoriteFilter -> _state.update {
                it.copy(
                    showOnlyFavoriteEquipment = intent.onlyFavorites,
                    equipmentMuscleFilter = if (intent.onlyFavorites) null else it.equipmentMuscleFilter
                )
            }
            is WorkoutPlannerIntent.OnToggleEquipment -> toggleEquipment(intent.equipment)
            is WorkoutPlannerIntent.OnToggleFavoriteEquipment -> toggleFavoriteEquipment(intent.equipment)
            is WorkoutPlannerIntent.OnApplyEquipmentPreset -> applyEquipmentPreset(intent.preset)
            is WorkoutPlannerIntent.OnToggleHomeDumbbellWeight -> toggleHomeDumbbellWeight(intent.weightKg)
            is WorkoutPlannerIntent.OnNewHomeWeightInputChanged -> _state.update {
                it.copy(newHomeWeightInput = intent.input)
            }
            WorkoutPlannerIntent.OnAddCustomHomeWeight -> addCustomHomeWeight()
            WorkoutPlannerIntent.OnGenerateOrSaveWizard -> generateOrSaveWizard()

            WorkoutPlannerIntent.OnOpenNewProgramWizard -> _state.update {
                it.copy(
                    mode = WorkoutPlannerMode.WIZARD,
                    studioTab = WorkoutStudioTab.READY_PROGRAMS,
                    wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                    isEditingEquipmentOnly = false
                )
            }
            WorkoutPlannerIntent.OnOpenEditEquipment -> _state.update {
                it.copy(
                    mode = WorkoutPlannerMode.WIZARD,
                    wizardStep = WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS,
                    isEditingEquipmentOnly = true
                )
            }
            is WorkoutPlannerIntent.OnSetSaveProgramDialogOpen -> _state.update { current ->
                current.copy(
                    isSaveProgramDialogOpen = intent.isOpen,
                    saveProgramNameInput = if (intent.isOpen) {
                        current.activeProgram?.name.orEmpty()
                    } else {
                        current.saveProgramNameInput
                    }
                )
            }
            is WorkoutPlannerIntent.OnSaveProgramNameInputChanged -> _state.update {
                it.copy(saveProgramNameInput = intent.name)
            }
            WorkoutPlannerIntent.OnConfirmSaveCurrentProgram -> confirmSaveCurrentProgram()
            is WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen -> _state.update {
                it.copy(isSavedProgramsSheetOpen = intent.isOpen)
            }
            is WorkoutPlannerIntent.OnStartSavedProgramForWeek -> startSavedProgramForWeek(intent.programId)
            is WorkoutPlannerIntent.OnDeleteSavedProgram -> deleteSavedProgram(intent.programId)
            is WorkoutPlannerIntent.OnSelectWeek -> {
                _state.update { it.copy(selectedWeekNumber = intent.weekNumber) }
                val prog = _state.value.activeProgram
                if (prog != null && prog.activeWeekNumber != intent.weekNumber) {
                    persistProgram(prog.copy(activeWeekNumber = intent.weekNumber))
                }
            }
            is WorkoutPlannerIntent.OnSelectDay -> {
                stopRestTimer()
                _state.update {
                    it.copy(
                        selectedDayIndex = intent.dayIndex.coerceIn(0, 6),
                        isWorkoutSessionActive = false,
                        sessionStartEpochMs = null,
                        completedSetsByExercise = emptyMap(),
                        completedExerciseIds = emptySet()
                    )
                }
            }
            is WorkoutPlannerIntent.OnToggleDayRest -> toggleDayRest(intent.dayIndex)
            is WorkoutPlannerIntent.OnSetDayFocusSheetOpen -> _state.update { current ->
                val initialMuscles = if (intent.isOpen) {
                    current.currentDay?.exercises
                        ?.mapNotNull { ExerciseCatalog.byId(it.exerciseId)?.primaryMuscle }
                        ?.toSet()
                        .orEmpty()
                } else {
                    current.selectedDayFocusMuscles
                }
                current.copy(
                    isDayFocusSheetOpen = intent.isOpen,
                    selectedDayFocusMuscles = initialMuscles
                )
            }
            is WorkoutPlannerIntent.OnToggleDayFocusMuscle -> _state.update { current ->
                val next = if (intent.muscle in current.selectedDayFocusMuscles) {
                    current.selectedDayFocusMuscles - intent.muscle
                } else {
                    current.selectedDayFocusMuscles + intent.muscle
                }
                current.copy(selectedDayFocusMuscles = next)
            }
            is WorkoutPlannerIntent.OnApplyDayFocusPreset -> _state.update {
                it.copy(selectedDayFocusMuscles = intent.muscles)
            }
            WorkoutPlannerIntent.OnConfirmRegenerateSelectedDay -> regenerateSelectedDay()
            WorkoutPlannerIntent.OnQuickLogSelectedDay -> quickLogSelectedDay()
            WorkoutPlannerIntent.OnStartWorkoutSession -> {
                stopRestTimer()
                _state.update {
                    it.copy(
                        isWorkoutSessionActive = true,
                        isFullScreenWorkoutPlayerOpen = true,
                        activeWorkoutExerciseIndex = 0,
                        sessionStartEpochMs = currentTimeMillis(),
                        completedSetsByExercise = emptyMap(),
                        completedExerciseIds = emptySet()
                    )
                }
            }
            is WorkoutPlannerIntent.OnSetFullScreenWorkoutPlayerOpen -> {
                _state.update { current ->
                    val maxIdx = (current.currentDay?.exercises?.size ?: 1).coerceAtLeast(1) - 1
                    current.copy(
                        isFullScreenWorkoutPlayerOpen = intent.isOpen,
                        activeWorkoutExerciseIndex = current.activeWorkoutExerciseIndex.coerceIn(0, maxIdx)
                    )
                }
            }
            is WorkoutPlannerIntent.OnSelectWorkoutExerciseIndex -> {
                _state.update { current ->
                    val maxIdx = (current.currentDay?.exercises?.size ?: 1).coerceAtLeast(1) - 1
                    current.copy(
                        activeWorkoutExerciseIndex = intent.index.coerceIn(0, maxIdx)
                    )
                }
            }
            is WorkoutPlannerIntent.OnCompleteExerciseAndAdvance -> completeExerciseAndAdvance(intent.plannedExerciseId)
            WorkoutPlannerIntent.OnCancelWorkoutSession -> {
                stopRestTimer()
                _state.update {
                    it.copy(
                        isWorkoutSessionActive = false,
                        isFullScreenWorkoutPlayerOpen = false,
                        activeWorkoutExerciseIndex = 0,
                        sessionStartEpochMs = null,
                        completedSetsByExercise = emptyMap(),
                        completedExerciseIds = emptySet()
                    )
                }
            }
            is WorkoutPlannerIntent.OnToggleExerciseCompleted -> toggleExerciseCompleted(intent.plannedExerciseId)
            is WorkoutPlannerIntent.OnToggleSetCompleted -> toggleSetCompleted(intent.plannedExerciseId, intent.setIndex)
            is WorkoutPlannerIntent.OnAdjustRestTimer -> adjustRestTimer(intent.deltaSeconds)
            WorkoutPlannerIntent.OnSkipRestTimer -> stopRestTimer()
            WorkoutPlannerIntent.OnFinishAndLogWorkoutSession -> finishAndLogWorkoutSession()
            is WorkoutPlannerIntent.OnLogSingleExercise -> logSingleExercise(intent.plannedExerciseId)
            is WorkoutPlannerIntent.OnQuickAdjustExerciseWeight -> quickAdjustExerciseWeight(
                intent.plannedExerciseId,
                intent.deltaKg
            )
            is WorkoutPlannerIntent.OnMoveExerciseOrder -> moveExerciseOrder(
                intent.plannedExerciseId,
                intent.moveUp
            )
            is WorkoutPlannerIntent.OnSetCopyDaySheetOpen -> _state.update {
                it.copy(isCopyDaySheetOpen = intent.isOpen)
            }
            is WorkoutPlannerIntent.OnCopySelectedDayTo -> copySelectedDayTo(intent.targetDayIndices)

            is WorkoutPlannerIntent.OnOpenExerciseDetail -> _state.update {
                it.copy(detailExerciseId = intent.exerciseId)
            }
            is WorkoutPlannerIntent.OnOpenEditPlannedExercise -> _state.update {
                it.copy(editingPlannedExerciseId = intent.plannedExerciseId)
            }
            is WorkoutPlannerIntent.OnUpdatePlannedExercise -> updatePlannedExercise(intent)
            is WorkoutPlannerIntent.OnRemovePlannedExercise -> removePlannedExercise(intent.plannedExerciseId)
            is WorkoutPlannerIntent.OnOpenSwapExercise -> _state.update {
                it.copy(swappingPlannedExerciseId = intent.plannedExerciseId)
            }
            is WorkoutPlannerIntent.OnSwapPlannedExercise -> swapPlannedExercise(
                intent.plannedExerciseId,
                intent.newExerciseId
            )

            is WorkoutPlannerIntent.OnSetAddExerciseSheetOpen -> _state.update {
                it.copy(
                    isAddExerciseSheetOpen = intent.isOpen,
                    addedInCurrentPickerIds = if (intent.isOpen) emptySet() else emptySet(),
                    catalogMuscleFilter = if (!intent.isOpen) null else it.catalogMuscleFilter,
                    catalogSearchQuery = if (!intent.isOpen) "" else it.catalogSearchQuery
                )
            }
            is WorkoutPlannerIntent.OnCatalogMuscleFilterSelected -> _state.update {
                it.copy(catalogMuscleFilter = intent.muscle)
            }
            is WorkoutPlannerIntent.OnCatalogSearchQueryChanged -> _state.update {
                it.copy(catalogSearchQuery = intent.query)
            }
            is WorkoutPlannerIntent.OnCatalogOnlyCompatibleChanged -> _state.update {
                it.copy(catalogOnlyCompatible = intent.onlyCompatible)
            }
            is WorkoutPlannerIntent.OnCatalogOnlyFavoritesChanged -> _state.update {
                it.copy(catalogOnlyFavorites = intent.onlyFavorites)
            }
            is WorkoutPlannerIntent.OnAddExerciseToSelectedDay -> addExerciseToSelectedDay(intent.exerciseId)

            // In-App Weekly Program Sharing & Inbox
            is WorkoutPlannerIntent.OnOpenShareProgramSheet -> openShareProgramSheet(intent.program)
            WorkoutPlannerIntent.OnCloseShareProgramSheet -> _state.update {
                it.copy(
                    isShareProgramSheetOpen = false,
                    programBeingShared = null,
                    selectedShareFriendIds = emptySet(),
                    shareFriendSearchQuery = "",
                    shareNoteInput = "",
                    shareErrorMessage = null
                )
            }
            is WorkoutPlannerIntent.OnToggleShareFriend -> _state.update { current ->
                val next = if (intent.friendId in current.selectedShareFriendIds) {
                    current.selectedShareFriendIds - intent.friendId
                } else {
                    current.selectedShareFriendIds + intent.friendId
                }
                current.copy(selectedShareFriendIds = next, shareErrorMessage = null)
            }
            is WorkoutPlannerIntent.OnShareFriendSearchQueryChanged -> _state.update {
                it.copy(shareFriendSearchQuery = intent.query)
            }
            is WorkoutPlannerIntent.OnShareNoteChanged -> _state.update {
                it.copy(shareNoteInput = intent.note.take(250))
            }
            WorkoutPlannerIntent.OnConfirmShareProgram -> confirmShareProgram()
            is WorkoutPlannerIntent.OnSetSharedInboxSheetOpen -> {
                _state.update { it.copy(isSharedInboxSheetOpen = intent.isOpen) }
                if (intent.isOpen && !tokenStorage.isGuest() && currentUserId() > 0) {
                    refreshSharedPrograms(silent = false)
                }
            }
            WorkoutPlannerIntent.OnRefreshSharedPrograms -> refreshSharedPrograms(silent = false)
            is WorkoutPlannerIntent.OnPreviewSharedProgram -> _state.update {
                it.copy(previewingSharedProgram = intent.share)
            }
            is WorkoutPlannerIntent.OnAcceptSharedProgram -> acceptSharedProgram(
                share = intent.share,
                startImmediately = intent.startImmediately
            )
            is WorkoutPlannerIntent.OnDeclineSharedProgram -> declineSharedProgram(intent.shareId)
            is WorkoutPlannerIntent.OnDeleteSharedProgram -> deleteSharedProgram(intent.shareId)
        }
    }

    private fun handleBackPress() {
        val snapshot = _state.value
        when {
            snapshot.mode == WorkoutPlannerMode.GENERATING -> return
            snapshot.previewingReadyTemplateId != null -> _state.update { it.copy(previewingReadyTemplateId = null) }
            snapshot.isCopyDaySheetOpen -> _state.update { it.copy(isCopyDaySheetOpen = false) }
            snapshot.previewingSharedProgram != null -> _state.update { it.copy(previewingSharedProgram = null) }
            snapshot.isShareProgramSheetOpen -> _state.update { it.copy(isShareProgramSheetOpen = false, programBeingShared = null) }
            snapshot.isSharedInboxSheetOpen -> _state.update { it.copy(isSharedInboxSheetOpen = false) }
            snapshot.detailExerciseId != null -> _state.update { it.copy(detailExerciseId = null) }
            snapshot.editingPlannedExerciseId != null -> _state.update { it.copy(editingPlannedExerciseId = null) }
            snapshot.swappingPlannedExerciseId != null -> _state.update { it.copy(swappingPlannedExerciseId = null) }
            snapshot.isAddExerciseSheetOpen -> _state.update { it.copy(isAddExerciseSheetOpen = false, addedInCurrentPickerIds = emptySet()) }
            snapshot.mode == WorkoutPlannerMode.WIZARD && snapshot.isEditingEquipmentOnly -> _state.update {
                it.copy(mode = WorkoutPlannerMode.DASHBOARD, isEditingEquipmentOnly = false)
            }
            snapshot.mode == WorkoutPlannerMode.WIZARD && snapshot.wizardStep != WorkoutWizardStep.MODE_AND_GOAL -> {
                val prev = when (snapshot.wizardStep) {
                    WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS -> WorkoutWizardStep.DAY_MUSCLE_FOCUS
                    WorkoutWizardStep.DAY_MUSCLE_FOCUS -> WorkoutWizardStep.ENVIRONMENT_AND_DAYS
                    WorkoutWizardStep.ENVIRONMENT_AND_DAYS -> WorkoutWizardStep.MODE_AND_GOAL
                    WorkoutWizardStep.MODE_AND_GOAL -> WorkoutWizardStep.MODE_AND_GOAL
                }
                _state.update { it.copy(wizardStep = prev) }
            }
            snapshot.mode == WorkoutPlannerMode.WIZARD && snapshot.activeProgram != null -> _state.update {
                it.copy(mode = WorkoutPlannerMode.DASHBOARD)
            }
            else -> _effects.trySend(WorkoutPlannerEffect.ClosePlanner)
        }
    }

    private fun toggleWizardDayMuscle(dayIndex: Int, muscle: MuscleCategory) {
        _state.update { current ->
            val currentMap = current.inventory.dayMuscleFocus.toMutableMap()
            val existing = currentMap[dayIndex].orEmpty()
            val nextSet = if (muscle == MuscleCategory.FULL_BODY) {
                if (MuscleCategory.FULL_BODY in existing && existing.size == 1) {
                    emptySet()
                } else {
                    setOf(MuscleCategory.FULL_BODY)
                }
            } else {
                val withoutFullBody = existing - MuscleCategory.FULL_BODY
                if (muscle in withoutFullBody) {
                    withoutFullBody - muscle
                } else {
                    withoutFullBody + muscle
                }
            }
            if (nextSet.isEmpty()) {
                currentMap.remove(dayIndex)
            } else {
                currentMap[dayIndex] = nextSet
            }
            current.copy(
                inventory = current.inventory.copy(dayMuscleFocus = currentMap)
            )
        }
    }

    private fun buildDefaultHybridSchedule(daysPerWeek: Int): Pair<Map<Int, TrainingEnvironment>, Set<Int>> {
        val activeDays = WorkoutProgramGenerator.trainingDayIndicesForCount(daysPerWeek).sorted()
        val restDays = (0..6).toSet() - activeDays.toSet()
        val dayMap = mutableMapOf<Int, TrainingEnvironment>()
        activeDays.forEachIndexed { order, dayIdx ->
            dayMap[dayIdx] = if (order % 2 == 0) TrainingEnvironment.GYM else TrainingEnvironment.HOME
        }
        return dayMap to restDays
    }

    private fun applyEquipmentPreset(preset: Set<WorkoutEquipment>) {
        _state.update { current ->
            val inv = current.inventory
            val targetEnv = if (inv.environment == TrainingEnvironment.HYBRID) {
                current.activeEquipmentTab
            } else {
                inv.environment
            }
            val updatedInv = when (targetEnv) {
                TrainingEnvironment.HOME -> inv.copy(homeEquipment = preset)
                TrainingEnvironment.GYM, TrainingEnvironment.HYBRID -> inv.copy(gymEquipment = preset)
            }
            current.copy(inventory = updatedInv)
        }
    }

    private fun toggleEquipment(equipment: WorkoutEquipment) {
        _state.update { current ->
            val inv = current.inventory
            val targetEnv = if (inv.environment == TrainingEnvironment.HYBRID) {
                current.activeEquipmentTab
            } else {
                inv.environment
            }
            val updatedInv = when (targetEnv) {
                TrainingEnvironment.HOME -> {
                    val nextHome = if (equipment in inv.homeEquipment) {
                        inv.homeEquipment - equipment
                    } else {
                        inv.homeEquipment + equipment
                    }
                    inv.copy(homeEquipment = nextHome)
                }
                TrainingEnvironment.GYM, TrainingEnvironment.HYBRID -> {
                    val nextGym = if (equipment in inv.gymEquipment) {
                        inv.gymEquipment - equipment
                    } else {
                        inv.gymEquipment + equipment
                    }
                    inv.copy(gymEquipment = nextGym)
                }
            }
            current.copy(inventory = updatedInv)
        }
    }

    private fun toggleFavoriteEquipment(equipment: WorkoutEquipment) {
        val nextFavs = if (equipment in _state.value.favoriteEquipment) {
            _state.value.favoriteEquipment - equipment
        } else {
            _state.value.favoriteEquipment + equipment
        }
        _state.update { current ->
            current.copy(
                favoriteEquipment = nextFavs,
                inventory = current.inventory.copy(favoriteEquipment = nextFavs)
            )
        }
        val snapshot = _state.value
        val userId = currentUserId()
        viewModelScope.launch {
            database.saveWorkoutPlannerPreferences(
                WorkoutPlannerPreferences(
                    userId = userId,
                    inventory = snapshot.inventory.copy(favoriteEquipment = nextFavs),
                    defaultDaysPerWeek = snapshot.daysPerWeek,
                    defaultSessionMinutes = snapshot.sessionMinutes,
                    defaultLevel = snapshot.experienceLevel,
                    defaultDuration = snapshot.duration,
                    exerciseLastWeightsKg = snapshot.lastWeightsKg,
                    favoriteEquipment = nextFavs,
                    equipmentWeightsKg = snapshot.equipmentWeightsKg,
                    updatedAt = currentTimeMillis()
                )
            )
            snapshot.activeProgram?.let { prog ->
                val updatedProg = prog.copy(
                    inventory = prog.inventory.copy(favoriteEquipment = nextFavs),
                    updatedAt = currentTimeMillis()
                )
                database.saveWorkoutProgram(updatedProg)
                _state.update { it.copy(activeProgram = updatedProg) }
            }
        }
    }

    private fun toggleHomeDumbbellWeight(weightKg: Double) {
        _state.update { current ->
            val existing = current.inventory.homeDumbbellWeightsKg
            val next = if (existing.any { abs(it - weightKg) < 0.05 }) {
                existing.filterNot { abs(it - weightKg) < 0.05 }
            } else {
                (existing + weightKg).sorted()
            }
            current.copy(inventory = current.inventory.copy(homeDumbbellWeightsKg = next))
        }
    }

    private fun addCustomHomeWeight() {
        val raw = _state.value.newHomeWeightInput.trim().replace(',', '.')
        val parsed = raw.toDoubleOrNull()
        if (parsed == null || parsed <= 0.0 || parsed > 100.0) {
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn("Geçerli bir ağırlık girin (0.5 - 100 kg).", "Enter a valid weight (0.5 - 100 kg).")
                )
            )
            return
        }
        val rounded = (round(parsed * 2.0) / 2.0)
        _state.update { current ->
            val existing = current.inventory.homeDumbbellWeightsKg
            val next = if (existing.any { abs(it - rounded) < 0.05 }) {
                existing
            } else {
                (existing + rounded).sorted()
            }
            current.copy(
                inventory = current.inventory.copy(homeDumbbellWeightsKg = next),
                newHomeWeightInput = ""
            )
        }
    }

    private fun generateOrSaveWizard() {
        val snapshot = _state.value
        val activeSelected = when (snapshot.inventory.environment) {
            TrainingEnvironment.HOME -> snapshot.inventory.homeEquipment
            TrainingEnvironment.GYM -> snapshot.inventory.gymEquipment
            TrainingEnvironment.HYBRID -> snapshot.inventory.homeEquipment + snapshot.inventory.gymEquipment
        }
        if (activeSelected.isEmpty()) {
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn("En az 1 ekipman seçmelisin.", "Please select at least 1 piece of equipment.")
                )
            )
            return
        }
        if (!snapshot.isEditingEquipmentOnly &&
            snapshot.creationMode == ProgramCreationMode.AI_SMART &&
            snapshot.smartOnlyFavorites &&
            snapshot.favoriteEquipment.isEmpty()
        ) {
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn(
                        "Sadece favoriler için en az 1 ekipmanı yıldızla (⭐) veya bu seçeneği kapat.",
                        "Star (⭐) at least 1 favorite equipment or disable Favorites-Only mode."
                    )
                )
            )
            return
        }
        val userId = currentUserId()
        viewModelScope.launch {
            val enrichedInventory = snapshot.inventory.copy(
                favoriteEquipment = snapshot.favoriteEquipment,
                equipmentWeightsKg = snapshot.equipmentWeightsKg
            )
            val prefs = WorkoutPlannerPreferences(
                userId = userId,
                inventory = enrichedInventory,
                defaultDaysPerWeek = snapshot.daysPerWeek,
                defaultSessionMinutes = snapshot.sessionMinutes,
                defaultLevel = snapshot.experienceLevel,
                defaultDuration = snapshot.duration,
                exerciseLastWeightsKg = snapshot.lastWeightsKg,
                favoriteEquipment = snapshot.favoriteEquipment,
                equipmentWeightsKg = snapshot.equipmentWeightsKg,
                updatedAt = currentTimeMillis()
            )
            database.saveWorkoutPlannerPreferences(prefs)

            if (snapshot.isEditingEquipmentOnly && snapshot.activeProgram != null) {
                val updated = snapshot.activeProgram.copy(inventory = snapshot.inventory)
                database.saveWorkoutProgram(updated)
                _state.update {
                    it.copy(
                        activeProgram = updated,
                        mode = WorkoutPlannerMode.DASHBOARD,
                        isEditingEquipmentOnly = false
                    )
                }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        trEn("Ekipman envanterin güncellendi.", "Equipment inventory updated.")
                    )
                )
                return@launch
            }

            val program = if (snapshot.creationMode == ProgramCreationMode.AI_SMART) {
                _state.update {
                    it.copy(
                        mode = WorkoutPlannerMode.GENERATING,
                        generatingCompletedSteps = 0
                    )
                }
                val generated = WorkoutProgramGenerator.generateSmartProgram(
                    userId = userId,
                    goal = snapshot.fitnessGoal,
                    level = snapshot.experienceLevel,
                    duration = snapshot.duration,
                    daysPerWeek = snapshot.daysPerWeek,
                    sessionMinutes = snapshot.sessionMinutes,
                    inventory = enrichedInventory,
                    preferredSplit = snapshot.preferredSplit,
                    lastWeightsKg = snapshot.lastWeightsKg,
                    programName = snapshot.customProgramName,
                    biometrics = snapshot.userBiometrics,
                    onlyFavorites = snapshot.smartOnlyFavorites,
                    dayMuscleFocus = enrichedInventory.dayMuscleFocus
                )
                for (step in 1..5) {
                    delay(340)
                    _state.update { it.copy(generatingCompletedSteps = step) }
                }
                delay(280)
                generated
            } else {
                WorkoutProgramGenerator.createBlankManualProgram(
                    userId = userId,
                    duration = snapshot.duration,
                    daysPerWeek = snapshot.daysPerWeek,
                    sessionMinutes = snapshot.sessionMinutes,
                    inventory = enrichedInventory,
                    goal = snapshot.fitnessGoal,
                    level = snapshot.experienceLevel,
                    lastWeightsKg = snapshot.lastWeightsKg,
                    programName = snapshot.customProgramName,
                    dayMuscleFocus = enrichedInventory.dayMuscleFocus
                )
            }

            database.saveWorkoutProgram(program)
            val firstTrainingDay = program.weekFor(1)?.days?.firstOrNull { !it.isRestDay }?.dayIndex ?: 0
            val todayDayIndex = runCatching { LocalDate.parse(snapshot.todayIso).dayOfWeek.ordinal }.getOrDefault(0)
            val initialDay = if (program.dayFor(1, todayDayIndex)?.isRestDay == false) todayDayIndex else firstTrainingDay

            _state.update {
                it.copy(
                    activeProgram = program,
                    mode = WorkoutPlannerMode.DASHBOARD,
                    wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                    isEditingEquipmentOnly = false,
                    selectedWeekNumber = 1,
                    selectedDayIndex = initialDay
                )
            }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    if (snapshot.creationMode == ProgramCreationMode.AI_SMART) {
                        trEn("Programın oluşturuldu! İstediğin hareketi ve kg'ı düzenleyebilirsin.", "Your program is ready! Edit any exercise or weight anytime.")
                    } else {
                        trEn("Özel şablon hazır! Günlere hareket eklemeye başlayabilirsin.", "Custom template ready! Start adding exercises to your days.")
                    }
                )
            )
        }
    }

    private fun toggleDayRest(dayIndex: Int) {
        val program = _state.value.activeProgram ?: return
        val weekNum = _state.value.selectedWeekNumber
        val updatedProgram = updateDayInProgram(program, weekNum, dayIndex) { day ->
            val nextRest = !day.isRestDay
            val (activeTitleTr, activeTitleEn) = if (!nextRest && (day.titleTr.contains("Dinlenme") || day.titleEn.contains("Rest"))) {
                val customMuscles = program.inventory.dayMuscleFocus[dayIndex]?.takeIf { it.isNotEmpty() }
                if (customMuscles != null) {
                    WorkoutProgramGenerator.buildDayTitleForMuscles(
                        MuscleCategory.entries.filter { it in customMuscles }
                    )
                } else {
                    "Tüm Vücut Antrenmanı" to "Full Body Workout"
                }
            } else {
                day.titleTr to day.titleEn
            }
            day.copy(
                isRestDay = nextRest,
                titleTr = if (nextRest) "Dinlenme Günü" else activeTitleTr,
                titleEn = if (nextRest) "Rest Day" else activeTitleEn
            )
        }
        persistProgram(updatedProgram)
    }

    private fun updatePlannedExercise(intent: WorkoutPlannerIntent.OnUpdatePlannedExercise) {
        val program = _state.value.activeProgram ?: return
        val weekNum = _state.value.selectedWeekNumber
        val dayIdx = _state.value.selectedDayIndex
        var updatedExerciseId: String? = null

        val updatedProgram = updateDayInProgram(program, weekNum, dayIdx) { day ->
            day.copy(
                exercises = day.exercises.map { ex ->
                    if (ex.id == intent.plannedExerciseId) {
                        updatedExerciseId = ex.exerciseId
                        ex.copy(
                            sets = intent.sets.coerceIn(1, 10),
                            reps = intent.reps.coerceIn(1, 120),
                            weightKg = intent.weightKg?.coerceIn(0.5, 500.0),
                            restSeconds = intent.restSeconds.coerceIn(15, 240)
                        )
                    } else {
                        ex
                    }
                }
            )
        }

        val nextLastWeights = _state.value.lastWeightsKg.toMutableMap()
        val nextEquipWeights = _state.value.equipmentWeightsKg.toMutableMap()
        val exId = updatedExerciseId
        val newWeight = intent.weightKg
        if (exId != null && newWeight != null && newWeight > 0.0) {
            nextLastWeights[exId] = newWeight
            ExerciseCatalog.byId(exId)?.requiredEquipment
                ?.firstOrNull { it.supportsWeightKg }
                ?.let { eq -> nextEquipWeights[eq.id] = newWeight }
        }

        val finalProgram = updatedProgram.copy(
            exerciseLastWeightsKg = nextLastWeights,
            inventory = updatedProgram.inventory.copy(equipmentWeightsKg = nextEquipWeights)
        )
        _state.update {
            it.copy(
                editingPlannedExerciseId = null,
                lastWeightsKg = nextLastWeights,
                equipmentWeightsKg = nextEquipWeights,
                inventory = it.inventory.copy(equipmentWeightsKg = nextEquipWeights)
            )
        }
        persistProgram(finalProgram, nextLastWeights)
    }

    private fun removePlannedExercise(plannedExerciseId: String) {
        val program = _state.value.activeProgram ?: return
        val weekNum = _state.value.selectedWeekNumber
        val dayIdx = _state.value.selectedDayIndex
        val updatedProgram = updateDayInProgram(program, weekNum, dayIdx) { day ->
            day.copy(exercises = day.exercises.filterNot { it.id == plannedExerciseId })
        }
        persistProgram(updatedProgram)
    }

    private fun swapPlannedExercise(plannedExerciseId: String, newExerciseId: String) {
        val program = _state.value.activeProgram ?: return
        val def = ExerciseCatalog.byId(newExerciseId) ?: return
        val weekNum = _state.value.selectedWeekNumber
        val dayIdx = _state.value.selectedDayIndex
        val (dayEnv, _) = program.inventory.equipmentForDay(dayIdx)
        val equipSaved = def.requiredEquipment.firstOrNull { it.supportsWeightKg }
            ?.let { _state.value.equipmentWeightsKg[it.id] }
        val rawWeight = _state.value.lastWeightsKg[def.id] ?: equipSaved ?: def.defaultStartingWeightKg
        val snappedWeight = if (rawWeight != null && dayEnv == TrainingEnvironment.HOME &&
            (def.weightMode == ExerciseWeightMode.DUMBBELL_EACH || WorkoutEquipment.KETTLEBELL in def.requiredEquipment)
        ) {
            program.inventory.snapHomeWeight(rawWeight, def.requiredEquipment)
        } else {
            rawWeight
        }

        val updatedProgram = updateDayInProgram(program, weekNum, dayIdx) { day ->
            day.copy(
                exercises = day.exercises.map { ex ->
                    if (ex.id == plannedExerciseId) {
                        ex.copy(
                            exerciseId = def.id,
                            sets = def.defaultSets,
                            reps = def.defaultReps,
                            weightKg = snappedWeight,
                            restSeconds = def.defaultRestSeconds
                        )
                    } else {
                        ex
                    }
                }
            )
        }
        _state.update { it.copy(swappingPlannedExerciseId = null) }
        persistProgram(updatedProgram)
        _effects.trySend(
            WorkoutPlannerEffect.ShowToast(
                trEn("${def.nameTr} ile değiştirildi.", "Swapped to ${def.nameEn}.")
            )
        )
    }

    private fun addExerciseToSelectedDay(exerciseId: String) {
        val program = _state.value.activeProgram ?: return
        val def = ExerciseCatalog.byId(exerciseId) ?: return
        val weekNum = _state.value.selectedWeekNumber
        val dayIdx = _state.value.selectedDayIndex
        val (dayEnv, _) = program.inventory.equipmentForDay(dayIdx)
        val equipSaved = def.requiredEquipment.firstOrNull { it.supportsWeightKg }
            ?.let { _state.value.equipmentWeightsKg[it.id] }
        val rawWeight = _state.value.lastWeightsKg[def.id] ?: equipSaved ?: def.defaultStartingWeightKg
        val snappedWeight = if (rawWeight != null && dayEnv == TrainingEnvironment.HOME &&
            (def.weightMode == ExerciseWeightMode.DUMBBELL_EACH || WorkoutEquipment.KETTLEBELL in def.requiredEquipment)
        ) {
            program.inventory.snapHomeWeight(rawWeight, def.requiredEquipment)
        } else {
            rawWeight
        }

        val newEntry = PlannedExercise(
            id = Uuid.random().toString(),
            exerciseId = def.id,
            sets = def.defaultSets,
            reps = def.defaultReps,
            weightKg = snappedWeight,
            restSeconds = def.defaultRestSeconds
        )

        val updatedProgram = updateDayInProgram(program, weekNum, dayIdx) { day ->
            day.copy(
                isRestDay = false,
                exercises = day.exercises + newEntry
            )
        }
        _state.update {
            it.copy(
                addedInCurrentPickerIds = it.addedInCurrentPickerIds + def.id
            )
        }
        persistProgram(updatedProgram)
        _effects.trySend(
            WorkoutPlannerEffect.ShowToast(
                trEn("${def.nameTr} güne eklendi.", "Added ${def.nameEn} to day.")
            )
        )
    }

    private fun quickLogSelectedDay() {
        val snapshot = _state.value
        val program = snapshot.activeProgram ?: return
        val day = snapshot.currentDay ?: return
        if (day.isRestDay || day.exercises.isEmpty()) {
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn("Bu günde kaydedilecek hareket bulunmuyor.", "No exercises in this day to log.")
                )
            )
            return
        }

        val userId = currentUserId()
        val todayIso = snapshot.todayIso
        val lang = LocalizationManager.currentLanguage
        val log = WorkoutProgramGenerator.buildWorkoutLogForDay(
            userId = userId,
            dateIso = todayIso,
            userWeightKg = snapshot.userWeightKg,
            day = day,
            programName = program.name,
            weekNumber = snapshot.selectedWeekNumber,
            language = lang,
            biometrics = snapshot.userBiometrics
        )

        viewModelScope.launch {
            database.upsertWorkout(log)
            SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                nowMs = log.createdAt
            )

            // Update last known weights & logged marker
            val nextLastWeights = snapshot.lastWeightsKg.toMutableMap()
            val nextEquipWeights = snapshot.equipmentWeightsKg.toMutableMap()
            day.exercises.forEach { ex ->
                ex.weightKg?.takeIf { it > 0.0 }?.let { w ->
                    nextLastWeights[ex.exerciseId] = w
                    ExerciseCatalog.byId(ex.exerciseId)?.requiredEquipment
                        ?.firstOrNull { it.supportsWeightKg }
                        ?.let { eq -> nextEquipWeights[eq.id] = w }
                }
            }
            val updatedProgram = updateDayInProgram(
                program.copy(
                    exerciseLastWeightsKg = nextLastWeights,
                    inventory = program.inventory.copy(equipmentWeightsKg = nextEquipWeights)
                ),
                snapshot.selectedWeekNumber,
                day.dayIndex
            ) { d ->
                d.copy(loggedDatesIso = d.loggedDatesIso + todayIso)
            }
            database.saveWorkoutProgram(updatedProgram)

            database.getWorkoutPlannerPreferencesSync(userId)?.let { existingPrefs ->
                database.saveWorkoutPlannerPreferences(
                    existingPrefs.copy(
                        exerciseLastWeightsKg = nextLastWeights,
                        equipmentWeightsKg = nextEquipWeights
                    )
                )
            }

            _state.update {
                it.copy(
                    activeProgram = updatedProgram,
                    lastWeightsKg = nextLastWeights,
                    equipmentWeightsKg = nextEquipWeights,
                    isWorkoutSessionActive = false,
                    completedExerciseIds = emptySet(),
                    loggedExerciseIdsToday = it.loggedExerciseIdsToday + day.exercises.map { ex -> ex.id }
                )
            }
            launch { syncEngine.sync() }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEnFmt("Antrenman tek tıkla kaydedildi: {0} kcal yakıldı ({1} dk)!", "Workout logged in one tap: {0} kcal burned ({1} min)!", log.caloriesBurned, log.durationMinutes)
                )
            )
        }
    }

    private fun finishAndLogWorkoutSession() {
        val snapshot = _state.value
        val program = snapshot.activeProgram ?: return
        val day = snapshot.currentDay ?: return
        val completed = day.exercises.filter { ex ->
            ex.id in snapshot.completedExerciseIds ||
                snapshot.completedSetsByExercise[ex.id].orEmpty().isNotEmpty()
        }
        if (completed.isEmpty()) {
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn("Kaydetmek için en az 1 set veya hareketi işaretle.", "Check off at least 1 set or exercise to log.")
                )
            )
            return
        }
        stopRestTimer()

        val userId = currentUserId()
        val todayIso = snapshot.todayIso
        val lang = LocalizationManager.currentLanguage
        val log = WorkoutProgramGenerator.buildWorkoutLogForExercises(
            userId = userId,
            dateIso = todayIso,
            userWeightKg = snapshot.userWeightKg,
            day = day,
            selectedExercises = completed,
            programName = program.name,
            weekNumber = snapshot.selectedWeekNumber,
            language = lang,
            biometrics = snapshot.userBiometrics
        )

        viewModelScope.launch {
            database.upsertWorkout(log)
            SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                nowMs = log.createdAt
            )

            val nextLastWeights = snapshot.lastWeightsKg.toMutableMap()
            val nextEquipWeights = snapshot.equipmentWeightsKg.toMutableMap()
            completed.forEach { ex ->
                ex.weightKg?.takeIf { it > 0.0 }?.let { w ->
                    nextLastWeights[ex.exerciseId] = w
                    ExerciseCatalog.byId(ex.exerciseId)?.requiredEquipment
                        ?.firstOrNull { it.supportsWeightKg }
                        ?.let { eq -> nextEquipWeights[eq.id] = w }
                }
            }
            val updatedProgram = updateDayInProgram(
                program.copy(
                    exerciseLastWeightsKg = nextLastWeights,
                    inventory = program.inventory.copy(equipmentWeightsKg = nextEquipWeights)
                ),
                snapshot.selectedWeekNumber,
                day.dayIndex
            ) { d ->
                d.copy(loggedDatesIso = d.loggedDatesIso + todayIso)
            }
            database.saveWorkoutProgram(updatedProgram)
            database.getWorkoutPlannerPreferencesSync(userId)?.let { existingPrefs ->
                database.saveWorkoutPlannerPreferences(
                    existingPrefs.copy(
                        exerciseLastWeightsKg = nextLastWeights,
                        equipmentWeightsKg = nextEquipWeights
                    )
                )
            }

            _state.update {
                it.copy(
                    activeProgram = updatedProgram,
                    lastWeightsKg = nextLastWeights,
                    equipmentWeightsKg = nextEquipWeights,
                    isWorkoutSessionActive = false,
                    isFullScreenWorkoutPlayerOpen = false,
                    activeWorkoutExerciseIndex = 0,
                    sessionStartEpochMs = null,
                    completedSetsByExercise = emptyMap(),
                    completedExerciseIds = emptySet(),
                    loggedExerciseIdsToday = it.loggedExerciseIdsToday + completed.map { ex -> ex.id }
                )
            }
            launch { syncEngine.sync() }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEnFmt("{0}/{1} hareket kaydedildi: {2} kcal yakıldı!", "Logged {0}/{1} exercises: {2} kcal burned!", completed.size, day.exercises.size, log.caloriesBurned)
                )
            )
        }
    }

    private fun logSingleExercise(plannedExerciseId: String) {
        val snapshot = _state.value
        val program = snapshot.activeProgram ?: return
        val day = snapshot.currentDay ?: return
        val planned = day.exercises.firstOrNull { it.id == plannedExerciseId } ?: return
        val def = ExerciseCatalog.byId(planned.exerciseId) ?: return

        val userId = currentUserId()
        val todayIso = snapshot.todayIso
        val lang = LocalizationManager.currentLanguage
        val log = WorkoutProgramGenerator.buildWorkoutLogForExercises(
            userId = userId,
            dateIso = todayIso,
            userWeightKg = snapshot.userWeightKg,
            day = day,
            selectedExercises = listOf(planned),
            programName = program.name,
            weekNumber = snapshot.selectedWeekNumber,
            language = lang,
            biometrics = snapshot.userBiometrics
        )

        viewModelScope.launch {
            database.upsertWorkout(log)
            SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = com.yusufteker.healthtrack.core.model.HealthReminderType.WORKOUT,
                nowMs = log.createdAt
            )

            val nextLastWeights = snapshot.lastWeightsKg.toMutableMap()
            val nextEquipWeights = snapshot.equipmentWeightsKg.toMutableMap()
            planned.weightKg?.takeIf { it > 0.0 }?.let { w ->
                nextLastWeights[planned.exerciseId] = w
                def.requiredEquipment.firstOrNull { it.supportsWeightKg }?.let { eq ->
                    nextEquipWeights[eq.id] = w
                }
            }
            val updatedProgram = program.copy(
                exerciseLastWeightsKg = nextLastWeights,
                inventory = program.inventory.copy(equipmentWeightsKg = nextEquipWeights)
            )
            database.saveWorkoutProgram(updatedProgram)
            database.getWorkoutPlannerPreferencesSync(userId)?.let { existingPrefs ->
                database.saveWorkoutPlannerPreferences(
                    existingPrefs.copy(
                        exerciseLastWeightsKg = nextLastWeights,
                        equipmentWeightsKg = nextEquipWeights
                    )
                )
            }

            _state.update {
                it.copy(
                    activeProgram = updatedProgram,
                    lastWeightsKg = nextLastWeights,
                    equipmentWeightsKg = nextEquipWeights,
                    loggedExerciseIdsToday = it.loggedExerciseIdsToday + planned.id
                )
            }
            launch { syncEngine.sync() }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn(
                        "${def.nameTr} kaydedildi (${log.caloriesBurned} kcal)!",
                        "Logged ${def.nameEn} (${log.caloriesBurned} kcal)!"
                    )
                )
            )
        }
    }

    private fun updateDayInProgram(
        program: WorkoutProgram,
        weekNumber: Int,
        dayIndex: Int,
        transform: (com.yusufteker.healthtrack.core.model.PlannedWorkoutDay) -> com.yusufteker.healthtrack.core.model.PlannedWorkoutDay
    ): WorkoutProgram {
        return program.copy(
            weeks = program.weeks.map { week ->
                if (week.weekNumber != weekNumber) {
                    week
                } else {
                    week.copy(
                        days = week.days.map { day ->
                            if (day.dayIndex == dayIndex) transform(day) else day
                        }
                    )
                }
            }
        )
    }

    private fun regenerateSelectedDay() {
        val snapshot = _state.value
        val program = snapshot.activeProgram ?: return
        val weekNum = snapshot.selectedWeekNumber
        val dayIdx = snapshot.selectedDayIndex
        val regeneratedDay = WorkoutProgramGenerator.regenerateDayForFocus(
            program = program,
            weekNumber = weekNum,
            dayIndex = dayIdx,
            selectedMuscles = snapshot.selectedDayFocusMuscles,
            biometrics = snapshot.userBiometrics,
            onlyFavorites = snapshot.smartOnlyFavorites && snapshot.favoriteEquipment.isNotEmpty()
        )
        val updated = updateDayInProgram(
            program = program,
            weekNumber = weekNum,
            dayIndex = dayIdx
        ) { regeneratedDay }
        persistProgram(updated)
        _state.update {
            it.copy(
                isDayFocusSheetOpen = false,
                completedExerciseIds = emptySet()
            )
        }
        val lang = LocalizationManager.currentLanguage
        _effects.trySend(
            WorkoutPlannerEffect.ShowToast(
                trEnFmt("Gün güncellendi: {0} ({1} hareket)", "Day updated: {0} ({1} exercises)", regeneratedDay.localizedTitle(lang), regeneratedDay.exercises.size)
            )
        )
    }

    private fun confirmSaveCurrentProgram() {
        val snapshot = _state.value
        val active = snapshot.activeProgram ?: return
        val userId = currentUserId()
        val now = currentTimeMillis()
        val templateName = snapshot.saveProgramNameInput.trim().ifBlank { active.name }
        val cleanWeeks = active.weeks.map { week ->
            week.copy(days = week.days.map { it.copy(loggedDatesIso = emptySet()) })
        }
        val template = active.copy(
            id = Uuid.random().toString(),
            userId = userId,
            name = templateName,
            weeks = cleanWeeks,
            activeWeekNumber = 1,
            isSavedTemplate = true,
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            database.saveWorkoutProgram(template)
            val updatedSaved = database.getSavedWorkoutProgramsSync(userId)
            _state.update {
                it.copy(
                    savedPrograms = updatedSaved,
                    isSaveProgramDialogOpen = false,
                    saveProgramNameInput = ""
                )
            }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEnFmt("\"{0}\" kayıtlı antrenmanlarına eklendi!", "Saved \"{0}\" to your workout library!", templateName)
                )
            )
        }
    }

    private fun startSavedProgramForWeek(programId: String) {
        val snapshot = _state.value
        val template = snapshot.savedPrograms.firstOrNull { it.id == programId } ?: return
        val userId = currentUserId()
        val now = currentTimeMillis()
        val freshWeeks = template.weeks.map { week ->
            week.copy(days = week.days.map { it.copy(loggedDatesIso = emptySet()) })
        }
        val startedProgram = template.copy(
            id = Uuid.random().toString(),
            userId = userId,
            weeks = freshWeeks,
            activeWeekNumber = 1,
            isSavedTemplate = false,
            createdAt = now,
            updatedAt = now
        )
        val firstTrainingDay = startedProgram.weekFor(1)?.days?.firstOrNull { !it.isRestDay }?.dayIndex ?: 0
        val todayDayIndex = runCatching { LocalDate.parse(snapshot.todayIso).dayOfWeek.ordinal }.getOrDefault(0)
        val initialDay = if (startedProgram.dayFor(1, todayDayIndex)?.isRestDay == false) todayDayIndex else firstTrainingDay

        viewModelScope.launch {
            database.saveWorkoutProgram(startedProgram)
            _state.update {
                it.copy(
                    activeProgram = startedProgram,
                    mode = WorkoutPlannerMode.DASHBOARD,
                    wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                    isEditingEquipmentOnly = false,
                    isSavedProgramsSheetOpen = false,
                    selectedWeekNumber = 1,
                    selectedDayIndex = initialDay,
                    isWorkoutSessionActive = false,
                    completedExerciseIds = emptySet()
                )
            }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEnFmt("\"{0}\" bu hafta için başlatıldı!", "Started \"{0}\" for this week!", startedProgram.name)
                )
            )
        }
    }

    private fun deleteSavedProgram(programId: String) {
        val userId = currentUserId()
        viewModelScope.launch {
            database.deleteWorkoutProgram(programId)
            val updatedSaved = database.getSavedWorkoutProgramsSync(userId)
            _state.update { it.copy(savedPrograms = updatedSaved) }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn("Kayıtlı program silindi.", "Saved program deleted.")
                )
            )
        }
    }

    private fun persistProgram(
        program: WorkoutProgram,
        updatedLastWeights: Map<String, Double>? = null
    ) {
        _state.update { it.copy(activeProgram = program) }
        viewModelScope.launch {
            database.saveWorkoutProgram(program)
            if (updatedLastWeights != null) {
                val userId = currentUserId()
                database.getWorkoutPlannerPreferencesSync(userId)?.let { prefs ->
                    database.saveWorkoutPlannerPreferences(
                        prefs.copy(
                            exerciseLastWeightsKg = updatedLastWeights,
                            equipmentWeightsKg = program.inventory.equipmentWeightsKg,
                            favoriteEquipment = program.inventory.favoriteEquipment
                        )
                    )
                }
            }
        }
    }

    // ── In-App Weekly Workout Program Sharing & Inbox ────────────────────────

    private fun openShareProgramSheet(program: WorkoutProgram) {
        if (tokenStorage.isGuest() || currentUserId() <= 0) {
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn(
                        "Arkadaşlarınla program paylaşmak için hesabına giriş yapmalısın.",
                        "Sign in to your account to share workout programs with friends."
                    )
                )
            )
            return
        }
        _state.update {
            it.copy(
                isSavedProgramsSheetOpen = false,
                isShareProgramSheetOpen = true,
                programBeingShared = program,
                selectedShareFriendIds = emptySet(),
                shareFriendSearchQuery = "",
                shareNoteInput = "",
                shareErrorMessage = null
            )
        }
        loadShareFriends()
    }

    private fun loadShareFriends() {
        val currentUser = currentUserId()
        viewModelScope.launch {
            _state.update { it.copy(isLoadingShareFriends = true, shareErrorMessage = null) }
            val following = apiClient.getFollowing().getOrNull().orEmpty()
            val followers = apiClient.getFollowers().getOrNull().orEmpty()
            val merged = (following + followers)
                .filter { it.id != currentUser && it.id > 0 }
                .distinctBy { it.id }
                .sortedBy { it.name.lowercase() }
            _state.update {
                it.copy(
                    shareFriends = merged,
                    isLoadingShareFriends = false
                )
            }
        }
    }

    private fun confirmShareProgram() {
        val snapshot = _state.value
        val program = snapshot.programBeingShared ?: snapshot.activeProgram ?: return
        val recipientIds = snapshot.selectedShareFriendIds.toList()
        if (recipientIds.isEmpty()) {
            _state.update {
                it.copy(
                    shareErrorMessage = trEn(
                        "Paylaşmak için en az 1 arkadaş seç.",
                        "Select at least 1 friend to share with."
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSharingProgram = true, shareErrorMessage = null) }
            val req = program.toShareRequest(
                recipientUserIds = recipientIds,
                note = snapshot.shareNoteInput
            )
            val result = apiClient.shareWorkoutProgram(req)
            result.onSuccess { response ->
                val count = response.sharedCount.coerceAtLeast(recipientIds.size)
                _state.update {
                    it.copy(
                        isSharingProgram = false,
                        isShareProgramSheetOpen = false,
                        programBeingShared = null,
                        selectedShareFriendIds = emptySet(),
                        shareFriendSearchQuery = "",
                        shareNoteInput = "",
                        shareErrorMessage = null,
                        sentSharedPrograms = (response.shares + it.sentSharedPrograms).distinctBy { s -> s.id }
                    )
                }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        trEnFmt("\"{0}\" {1} arkadaşınla paylaşıldı!", "Shared \"{0}\" with {1} friend(s)!", program.name, count)
                    )
                )
            }.onFailure { err ->
                val msg = formatActionableApiError(
                    error = err,
                    operationTr = "Program paylaşımı",
                    operationEn = "Sharing program"
                )
                _state.update {
                    it.copy(
                        isSharingProgram = false,
                        shareErrorMessage = msg
                    )
                }
            }
        }
    }

    private fun refreshSharedPrograms(silent: Boolean) {
        if (tokenStorage.isGuest() || currentUserId() <= 0) return
        viewModelScope.launch {
            if (!silent) {
                _state.update { it.copy(isLoadingSharedPrograms = true) }
            }
            val result = apiClient.getSharedWorkoutPrograms()
            result.onSuccess { overview ->
                _state.update {
                    it.copy(
                        incomingSharedPrograms = overview.incoming,
                        sentSharedPrograms = overview.sent,
                        pendingSharedCount = overview.pendingCount,
                        isLoadingSharedPrograms = false
                    )
                }
            }.onFailure { err ->
                _state.update { it.copy(isLoadingSharedPrograms = false) }
                if (!silent) {
                    _effects.trySend(
                        WorkoutPlannerEffect.ShowToast(
                            formatActionableApiError(
                                error = err,
                                operationTr = "Paylaşılan programlar",
                                operationEn = "Loading shared programs"
                            )
                        )
                    )
                }
            }
        }
    }

    private fun acceptSharedProgram(
        share: SharedWorkoutProgramDto,
        startImmediately: Boolean
    ) {
        val userId = currentUserId()
        val now = currentTimeMillis()
        val prepared = share.prepareForRecipient(
            recipientUserId = userId,
            newProgramId = Uuid.random().toString(),
            asSavedTemplate = !startImmediately,
            nowMs = now
        )
        if (prepared == null) {
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn(
                        "Program verisi okunamadı.",
                        "Could not read shared program data."
                    )
                )
            )
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(respondingShareId = share.id) }
            database.saveWorkoutProgram(prepared)
            val updatedSaved = database.getSavedWorkoutProgramsSync(userId)

            val apiAction = if (startImmediately) "ACCEPT" else "SAVE"
            val remoteUpdated = apiClient.respondToSharedWorkoutProgram(share.id, apiAction).getOrNull()
            val nextStatus = remoteUpdated?.status ?: if (startImmediately) "ACCEPTED" else "SAVED"

            val todayDayIndex = runCatching { LocalDate.parse(_state.value.todayIso).dayOfWeek.ordinal }.getOrDefault(0)
            val firstTrainingDay = prepared.weekFor(1)?.days?.firstOrNull { !it.isRestDay }?.dayIndex ?: 0
            val initialDay = if (prepared.dayFor(1, todayDayIndex)?.isRestDay == false) todayDayIndex else firstTrainingDay

            _state.update { current ->
                val updatedIncoming = current.incomingSharedPrograms.map { item ->
                    if (item.id == share.id) item.copy(status = nextStatus, respondedAt = now) else item
                }
                val nextPending = updatedIncoming.count { it.status.equals("PENDING", ignoreCase = true) }
                if (startImmediately) {
                    current.copy(
                        activeProgram = prepared,
                        savedPrograms = updatedSaved,
                        mode = WorkoutPlannerMode.DASHBOARD,
                        wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                        isEditingEquipmentOnly = false,
                        selectedWeekNumber = 1,
                        selectedDayIndex = initialDay,
                        isWorkoutSessionActive = false,
                        completedExerciseIds = emptySet(),
                        incomingSharedPrograms = updatedIncoming,
                        pendingSharedCount = nextPending,
                        isSharedInboxSheetOpen = false,
                        previewingSharedProgram = null,
                        respondingShareId = null
                    )
                } else {
                    current.copy(
                        savedPrograms = updatedSaved,
                        incomingSharedPrograms = updatedIncoming,
                        pendingSharedCount = nextPending,
                        previewingSharedProgram = null,
                        respondingShareId = null
                    )
                }
            }

            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    if (startImmediately) {
                        trEnFmt("\"{0}\" bu hafta için aktif programın olarak başlatıldı!", "Started \"{0}\" as your active weekly program!", prepared.name)
                    } else {
                        trEnFmt("\"{0}\" kayıtlı programlarına eklendi!", "Saved \"{0}\" to your workout library!", prepared.name)
                    }
                )
            )
        }
    }

    private fun declineSharedProgram(shareId: String) {
        viewModelScope.launch {
            _state.update { it.copy(respondingShareId = shareId) }
            val result = apiClient.respondToSharedWorkoutProgram(shareId, "DECLINE")
            result.onSuccess { updated ->
                _state.update { current ->
                    val nextIncoming = current.incomingSharedPrograms.map { item ->
                        if (item.id == shareId) updated else item
                    }
                    current.copy(
                        incomingSharedPrograms = nextIncoming,
                        pendingSharedCount = nextIncoming.count { it.status.equals("PENDING", ignoreCase = true) },
                        previewingSharedProgram = if (current.previewingSharedProgram?.id == shareId) null else current.previewingSharedProgram,
                        respondingShareId = null
                    )
                }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        trEn("Paylaşım reddedildi.", "Shared program declined.")
                    )
                )
            }.onFailure { err ->
                _state.update { it.copy(respondingShareId = null) }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        formatActionableApiError(
                            error = err,
                            operationTr = "Paylaşım reddetme",
                            operationEn = "Declining share"
                        )
                    )
                )
            }
        }
    }

    private fun deleteSharedProgram(shareId: String) {
        viewModelScope.launch {
            _state.update { it.copy(respondingShareId = shareId) }
            val result = apiClient.deleteSharedWorkoutProgram(shareId)
            result.onSuccess {
                _state.update { current ->
                    val nextIncoming = current.incomingSharedPrograms.filterNot { it.id == shareId }
                    val nextSent = current.sentSharedPrograms.filterNot { it.id == shareId }
                    current.copy(
                        incomingSharedPrograms = nextIncoming,
                        sentSharedPrograms = nextSent,
                        pendingSharedCount = nextIncoming.count { it.status.equals("PENDING", ignoreCase = true) },
                        previewingSharedProgram = if (current.previewingSharedProgram?.id == shareId) null else current.previewingSharedProgram,
                        respondingShareId = null
                    )
                }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        trEn("Paylaşım listeden kaldırıldı.", "Removed from shared list.")
                    )
                )
            }.onFailure { err ->
                _state.update { it.copy(respondingShareId = null) }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        formatActionableApiError(
                            error = err,
                            operationTr = "Paylaşım kaldırma",
                            operationEn = "Removing share"
                        )
                    )
                )
            }
        }
    }

    // ── Ready-Made Programs, Quick Manual Builder & Live Session Helpers ─────

    private fun startReadyTemplate(
        templateId: String,
        duration: WorkoutProgramDuration,
        asSavedOnly: Boolean
    ) {
        val template = ReadyWorkoutCatalog.byId(templateId) ?: return
        val snapshot = _state.value
        val userId = currentUserId()
        val lang = LocalizationManager.currentLanguage
        val built = WorkoutProgramGenerator.buildFromReadyTemplate(
            userId = userId,
            template = template,
            duration = duration,
            userInventory = snapshot.inventory,
            lastWeightsKg = snapshot.lastWeightsKg,
            biometrics = snapshot.userBiometrics,
            language = lang,
            asSavedTemplate = asSavedOnly
        )

        viewModelScope.launch {
            database.saveWorkoutProgram(built)
            if (asSavedOnly) {
                val updatedSaved = database.getSavedWorkoutProgramsSync(userId)
                _state.update {
                    it.copy(
                        savedPrograms = updatedSaved,
                        previewingReadyTemplateId = null
                    )
                }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        trEnFmt("\"{0}\" kayıtlı programlarına eklendi!", "Saved \"{0}\" to your workout library!", built.name)
                    )
                )
            } else {
                stopRestTimer()
                val firstTrainingDay = built.weekFor(1)?.days?.firstOrNull { !it.isRestDay }?.dayIndex ?: 0
                val todayDayIndex = runCatching { LocalDate.parse(snapshot.todayIso).dayOfWeek.ordinal }.getOrDefault(0)
                val initialDay = if (built.dayFor(1, todayDayIndex)?.isRestDay == false) todayDayIndex else firstTrainingDay
                _state.update {
                    it.copy(
                        activeProgram = built,
                        inventory = built.inventory,
                        mode = WorkoutPlannerMode.DASHBOARD,
                        wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                        isEditingEquipmentOnly = false,
                        previewingReadyTemplateId = null,
                        selectedWeekNumber = 1,
                        selectedDayIndex = initialDay,
                        isWorkoutSessionActive = false,
                        sessionStartEpochMs = null,
                        completedSetsByExercise = emptyMap(),
                        completedExerciseIds = emptySet()
                    )
                }
                _effects.trySend(
                    WorkoutPlannerEffect.ShowToast(
                        trEnFmt("\"{0}\" aktif programın olarak başlatıldı! 💪", "Started \"{0}\" as your active program! 💪", built.name)
                    )
                )
            }
        }
    }

    private fun createQuickManualAndOpenPicker() {
        val snapshot = _state.value
        val userId = currentUserId()
        viewModelScope.launch {
            val enrichedInventory = snapshot.inventory.copy(
                favoriteEquipment = snapshot.favoriteEquipment,
                equipmentWeightsKg = snapshot.equipmentWeightsKg
            )
            val program = WorkoutProgramGenerator.createBlankManualProgram(
                userId = userId,
                duration = snapshot.duration,
                daysPerWeek = snapshot.daysPerWeek,
                sessionMinutes = snapshot.sessionMinutes,
                inventory = enrichedInventory,
                goal = snapshot.fitnessGoal,
                level = snapshot.experienceLevel,
                lastWeightsKg = snapshot.lastWeightsKg,
                programName = snapshot.customProgramName,
                dayMuscleFocus = enrichedInventory.dayMuscleFocus
            )
            database.saveWorkoutProgram(program)
            val firstTrainingDay = program.weekFor(1)?.days?.firstOrNull { !it.isRestDay }?.dayIndex ?: 0
            stopRestTimer()
            _state.update {
                it.copy(
                    activeProgram = program,
                    mode = WorkoutPlannerMode.DASHBOARD,
                    wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                    isEditingEquipmentOnly = false,
                    selectedWeekNumber = 1,
                    selectedDayIndex = firstTrainingDay,
                    isWorkoutSessionActive = false,
                    isFullScreenWorkoutPlayerOpen = false,
                    activeWorkoutExerciseIndex = 0,
                    sessionStartEpochMs = null,
                    completedSetsByExercise = emptyMap(),
                    completedExerciseIds = emptySet(),
                    isAddExerciseSheetOpen = true,
                    addedInCurrentPickerIds = emptySet()
                )
            }
            _effects.trySend(
                WorkoutPlannerEffect.ShowToast(
                    trEn("Programın hazır! Şimdi hareketleri dokunarak ekle.", "Your plan is ready! Tap exercises to add them.")
                )
            )
        }
    }

    private fun completeExerciseAndAdvance(plannedExerciseId: String) {
        val snapshot = _state.value
        val day = snapshot.currentDay ?: return
        val exercises = day.exercises
        if (exercises.isEmpty()) return
        val currentIdx = exercises.indexOfFirst { it.id == plannedExerciseId }.takeIf { it >= 0 }
            ?: snapshot.activeWorkoutExerciseIndex.coerceIn(0, exercises.lastIndex)
        val planned = exercises[currentIdx]

        val nextDone = snapshot.completedExerciseIds + plannedExerciseId
        val nextSetsMap = snapshot.completedSetsByExercise.toMutableMap().apply {
            put(plannedExerciseId, (1..planned.sets).toSet())
        }

        // Find next incomplete exercise after currentIdx, or wrap to first incomplete, or stay at next/last
        val nextIncompleteIdx = ((currentIdx + 1)..exercises.lastIndex)
            .firstOrNull { exercises[it].id !in nextDone }
            ?: (0 until currentIdx).firstOrNull { exercises[it].id !in nextDone }
            ?: (currentIdx + 1).coerceAtMost(exercises.lastIndex)

        _state.update { current ->
            current.copy(
                isWorkoutSessionActive = true,
                sessionStartEpochMs = current.sessionStartEpochMs ?: currentTimeMillis(),
                completedExerciseIds = nextDone,
                completedSetsByExercise = nextSetsMap,
                activeWorkoutExerciseIndex = nextIncompleteIdx
            )
        }
        if (nextDone.size >= exercises.size) {
            stopRestTimer()
        }
    }

    private fun toggleExerciseCompleted(plannedExerciseId: String) {
        val day = _state.value.currentDay ?: return
        val planned = day.exercises.firstOrNull { it.id == plannedExerciseId } ?: return
        _state.update { current ->
            val wasDone = plannedExerciseId in current.completedExerciseIds
            val nextDone = if (wasDone) {
                current.completedExerciseIds - plannedExerciseId
            } else {
                current.completedExerciseIds + plannedExerciseId
            }
            val nextSetsMap = current.completedSetsByExercise.toMutableMap()
            if (wasDone) {
                nextSetsMap.remove(plannedExerciseId)
            } else {
                nextSetsMap[plannedExerciseId] = (1..planned.sets).toSet()
            }
            current.copy(
                completedExerciseIds = nextDone,
                completedSetsByExercise = nextSetsMap
            )
        }
    }

    private fun toggleSetCompleted(plannedExerciseId: String, setIndex: Int) {
        val snapshot = _state.value
        val day = snapshot.currentDay ?: return
        val planned = day.exercises.firstOrNull { it.id == plannedExerciseId } ?: return
        val existingSets = snapshot.completedSetsByExercise[plannedExerciseId].orEmpty()
        val isAdding = setIndex !in existingSets

        val nextSetsForEx = if (isAdding) existingSets + setIndex else existingSets - setIndex
        val nextSetsMap = snapshot.completedSetsByExercise.toMutableMap().apply {
            if (nextSetsForEx.isEmpty()) remove(plannedExerciseId) else put(plannedExerciseId, nextSetsForEx)
        }
        val allSetsDone = nextSetsForEx.size >= planned.sets
        val nextCompletedExercises = if (allSetsDone) {
            snapshot.completedExerciseIds + plannedExerciseId
        } else {
            snapshot.completedExerciseIds - plannedExerciseId
        }

        _state.update { current ->
            current.copy(
                isWorkoutSessionActive = true,
                sessionStartEpochMs = current.sessionStartEpochMs ?: currentTimeMillis(),
                completedSetsByExercise = nextSetsMap,
                completedExerciseIds = nextCompletedExercises
            )
        }

        if (isAdding && planned.restSeconds > 0) {
            val def = ExerciseCatalog.byId(planned.exerciseId)
            val lang = LocalizationManager.currentLanguage
            startRestTimer(
                seconds = planned.restSeconds,
                exerciseName = def?.localizedName(lang)
            )
        }
    }

    private fun startRestTimer(seconds: Int, exerciseName: String?) {
        restTimerJob?.cancel()
        val total = seconds.coerceIn(15, 300)
        _state.update {
            it.copy(
                restTimerTotalSec = total,
                restTimerRemainingSec = total,
                restTimerExerciseName = exerciseName,
                isRestTimerRunning = true
            )
        }
        restTimerJob = viewModelScope.launch {
            while (_state.value.restTimerRemainingSec > 0 && _state.value.isRestTimerRunning) {
                delay(1000L)
                _state.update { current ->
                    val next = (current.restTimerRemainingSec - 1).coerceAtLeast(0)
                    current.copy(
                        restTimerRemainingSec = next,
                        isRestTimerRunning = next > 0
                    )
                }
            }
        }
    }

    private fun adjustRestTimer(deltaSeconds: Int) {
        _state.update { current ->
            val next = (current.restTimerRemainingSec + deltaSeconds).coerceIn(0, 300)
            val nextTotal = maxOf(current.restTimerTotalSec, next)
            current.copy(
                restTimerRemainingSec = next,
                restTimerTotalSec = nextTotal,
                isRestTimerRunning = next > 0
            )
        }
        if (_state.value.restTimerRemainingSec <= 0) {
            stopRestTimer()
        }
    }

    private fun stopRestTimer() {
        restTimerJob?.cancel()
        restTimerJob = null
        _state.update {
            it.copy(
                restTimerRemainingSec = 0,
                restTimerTotalSec = 0,
                restTimerExerciseName = null,
                isRestTimerRunning = false
            )
        }
    }

    private fun quickAdjustExerciseWeight(plannedExerciseId: String, deltaKg: Double) {
        val program = _state.value.activeProgram ?: return
        val weekNum = _state.value.selectedWeekNumber
        val dayIdx = _state.value.selectedDayIndex
        var updatedExerciseId: String? = null
        var updatedWeight: Double? = null

        val updatedProgram = updateDayInProgram(program, weekNum, dayIdx) { day ->
            day.copy(
                exercises = day.exercises.map { ex ->
                    if (ex.id == plannedExerciseId) {
                        val cur = ex.weightKg ?: ExerciseCatalog.byId(ex.exerciseId)?.defaultStartingWeightKg ?: 10.0
                        val next = (round((cur + deltaKg).coerceIn(1.0, 500.0) * 2.0) / 2.0)
                        updatedExerciseId = ex.exerciseId
                        updatedWeight = next
                        ex.copy(weightKg = next)
                    } else {
                        ex
                    }
                }
            )
        }

        val nextLastWeights = _state.value.lastWeightsKg.toMutableMap()
        val nextEquipWeights = _state.value.equipmentWeightsKg.toMutableMap()
        val exId = updatedExerciseId
        val newW = updatedWeight
        if (exId != null && newW != null) {
            nextLastWeights[exId] = newW
            ExerciseCatalog.byId(exId)?.requiredEquipment
                ?.firstOrNull { it.supportsWeightKg }
                ?.let { eq -> nextEquipWeights[eq.id] = newW }
        }
        val finalProgram = updatedProgram.copy(
            exerciseLastWeightsKg = nextLastWeights,
            inventory = updatedProgram.inventory.copy(equipmentWeightsKg = nextEquipWeights)
        )
        _state.update {
            it.copy(
                lastWeightsKg = nextLastWeights,
                equipmentWeightsKg = nextEquipWeights,
                inventory = it.inventory.copy(equipmentWeightsKg = nextEquipWeights)
            )
        }
        persistProgram(finalProgram, nextLastWeights)
    }

    private fun moveExerciseOrder(plannedExerciseId: String, moveUp: Boolean) {
        val program = _state.value.activeProgram ?: return
        val weekNum = _state.value.selectedWeekNumber
        val dayIdx = _state.value.selectedDayIndex
        val updatedProgram = updateDayInProgram(program, weekNum, dayIdx) { day ->
            val list = day.exercises.toMutableList()
            val idx = list.indexOfFirst { it.id == plannedExerciseId }
            if (idx < 0) return@updateDayInProgram day
            val targetIdx = if (moveUp) idx - 1 else idx + 1
            if (targetIdx !in list.indices) return@updateDayInProgram day
            val item = list.removeAt(idx)
            list.add(targetIdx, item)
            day.copy(exercises = list)
        }
        persistProgram(updatedProgram)
    }

    private fun copySelectedDayTo(targetDayIndices: Set<Int>) {
        val snapshot = _state.value
        val program = snapshot.activeProgram ?: return
        val sourceDay = snapshot.currentDay ?: return
        val targets = targetDayIndices.filter { it in 0..6 && it != sourceDay.dayIndex }.toSet()
        if (targets.isEmpty()) {
            _state.update { it.copy(isCopyDaySheetOpen = false) }
            return
        }
        val weekNum = snapshot.selectedWeekNumber
        val updatedProgram = program.copy(
            weeks = program.weeks.map { week ->
                if (week.weekNumber != weekNum) {
                    week
                } else {
                    week.copy(
                        days = week.days.map { day ->
                            if (day.dayIndex in targets) {
                                day.copy(
                                    titleTr = sourceDay.titleTr,
                                    titleEn = sourceDay.titleEn,
                                    isRestDay = sourceDay.isRestDay,
                                    environment = sourceDay.environment,
                                    exercises = sourceDay.exercises.map { ex ->
                                        ex.copy(id = Uuid.random().toString())
                                    }
                                )
                            } else {
                                day
                            }
                        }
                    )
                }
            }
        )
        _state.update { it.copy(isCopyDaySheetOpen = false) }
        persistProgram(updatedProgram)
        _effects.trySend(
            WorkoutPlannerEffect.ShowToast(
                trEnFmt("Günün antrenmanı {0} güne kopyalandı!", "Copied workout to {0} day(s)!", targets.size)
            )
        )
    }
}
