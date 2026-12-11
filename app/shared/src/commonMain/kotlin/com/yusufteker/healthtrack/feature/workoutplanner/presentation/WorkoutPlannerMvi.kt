package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.ExerciseDefinition
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
import com.yusufteker.healthtrack.core.model.ReadyProgramCategory
import com.yusufteker.healthtrack.core.model.ReadyWorkoutCatalog
import com.yusufteker.healthtrack.core.model.ReadyWorkoutTemplate
import com.yusufteker.healthtrack.core.model.SharedWorkoutProgramDto
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.UserBiometrics
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutPlannerPreferences
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.core.model.WorkoutSplitType
import com.yusufteker.healthtrack.core.utils.getTodayIso

enum class WorkoutPlannerMode {
    WIZARD,
    GENERATING,
    DASHBOARD
}

enum class WorkoutStudioTab {
    READY_PROGRAMS,
    SMART_EXPRESS,
    MANUAL_CUSTOM
}

enum class WorkoutWizardStep(val stepNumber: Int) {
    MODE_AND_GOAL(1),
    ENVIRONMENT_AND_DAYS(2),
    DAY_MUSCLE_FOCUS(3),
    EQUIPMENT_AND_WEIGHTS(4)
}

data class WorkoutPlannerState(
    val isLoading: Boolean = true,
    val mode: WorkoutPlannerMode = WorkoutPlannerMode.WIZARD,
    val studioTab: WorkoutStudioTab = WorkoutStudioTab.READY_PROGRAMS,
    val wizardStep: WorkoutWizardStep = WorkoutWizardStep.MODE_AND_GOAL,
    val isEditingEquipmentOnly: Boolean = false,

    // Ready-Made Curated Templates
    val readyProgramCategory: ReadyProgramCategory = ReadyProgramCategory.ALL,
    val readyProgramSearchQuery: String = "",
    val previewingReadyTemplateId: String? = null,
    val previewReadyDuration: WorkoutProgramDuration = WorkoutProgramDuration.WEEKLY,

    // User telemetry from HealthDatabase
    val userWeightKg: Double = 75.0,
    val userBiometrics: UserBiometrics = UserBiometrics(),
    val generatingCompletedSteps: Int = 0,
    val todayIso: String = getTodayIso(),

    // Wizard Step 1: Program Format & Goal
    val creationMode: ProgramCreationMode = ProgramCreationMode.AI_SMART,
    val duration: WorkoutProgramDuration = WorkoutProgramDuration.WEEKLY,
    val fitnessGoal: FitnessGoal = FitnessGoal.BUILD_MUSCLE,
    val experienceLevel: WorkoutExperienceLevel = WorkoutExperienceLevel.INTERMEDIATE,
    val preferredSplit: WorkoutSplitType? = null,
    val daysPerWeek: Int = 4,
    val sessionMinutes: Int = 45,
    val customProgramName: String = "",
    val smartOnlyFavorites: Boolean = false,

    // Wizard Step 2, 3 & 4: Environment, Day Focus & Equipment Inventory + Muscle Filter
    val inventory: EquipmentInventory = EquipmentInventory(),
    val wizardFocusedDayIndex: Int = 0,
    val activeEquipmentTab: TrainingEnvironment = TrainingEnvironment.HOME,
    val equipmentMuscleFilter: MuscleCategory? = null,
    val showOnlyFavoriteEquipment: Boolean = false,
    val equipmentGridColumns: Int = 3,
    val newHomeWeightInput: String = "",

    // Active Program & Saved Templates
    val activeProgram: WorkoutProgram? = null,
    val savedPrograms: List<WorkoutProgram> = emptyList(),
    val selectedWeekNumber: Int = 1,
    val selectedDayIndex: Int = 0,
    val lastWeightsKg: Map<String, Double> = emptyMap(),
    val favoriteEquipment: Set<WorkoutEquipment> = emptySet(),
    val equipmentWeightsKg: Map<String, Double> = emptyMap(),

    // Live Workout Session ("Antrenmana Başla") & Per-Set Tracking + Rest Timer
    val isWorkoutSessionActive: Boolean = false,
    val isFullScreenWorkoutPlayerOpen: Boolean = false,
    val activeWorkoutExerciseIndex: Int = 0,
    val sessionStartEpochMs: Long? = null,
    val completedSetsByExercise: Map<String, Set<Int>> = emptyMap(),
    val completedExerciseIds: Set<String> = emptySet(),
    val loggedExerciseIdsToday: Set<String> = emptySet(),
    val restTimerRemainingSec: Int = 0,
    val restTimerTotalSec: Int = 0,
    val restTimerExerciseName: String? = null,
    val isRestTimerRunning: Boolean = false,

    // Interactive Sheets / Modals on Dashboard
    val detailExerciseId: String? = null,
    val editingPlannedExerciseId: String? = null,
    val swappingPlannedExerciseId: String? = null,
    val isAddExerciseSheetOpen: Boolean = false,
    val addedInCurrentPickerIds: Set<String> = emptySet(),
    val isCopyDaySheetOpen: Boolean = false,
    val isSaveProgramDialogOpen: Boolean = false,
    val saveProgramNameInput: String = "",
    val isSavedProgramsSheetOpen: Boolean = false,
    val isDayFocusSheetOpen: Boolean = false,
    val selectedDayFocusMuscles: Set<MuscleCategory> = emptySet(),
    val catalogMuscleFilter: MuscleCategory? = null,
    val catalogSearchQuery: String = "",
    val catalogOnlyCompatible: Boolean = true,
    val catalogOnlyFavorites: Boolean = false,

    // In-App Weekly Program Sharing & Inbox
    val isGuest: Boolean = false,
    val isShareProgramSheetOpen: Boolean = false,
    val programBeingShared: WorkoutProgram? = null,
    val shareFriends: List<FriendUserDto> = emptyList(),
    val isLoadingShareFriends: Boolean = false,
    val selectedShareFriendIds: Set<Int> = emptySet(),
    val shareFriendSearchQuery: String = "",
    val shareNoteInput: String = "",
    val isSharingProgram: Boolean = false,
    val shareErrorMessage: String? = null,
    val isSharedInboxSheetOpen: Boolean = false,
    val incomingSharedPrograms: List<SharedWorkoutProgramDto> = emptyList(),
    val sentSharedPrograms: List<SharedWorkoutProgramDto> = emptyList(),
    val pendingSharedCount: Int = 0,
    val isLoadingSharedPrograms: Boolean = false,
    val previewingSharedProgram: SharedWorkoutProgramDto? = null,
    val respondingShareId: String? = null
) {
    val currentWeek
        get() = activeProgram?.weekFor(selectedWeekNumber)

    val currentDay
        get() = activeProgram?.dayFor(selectedWeekNumber, selectedDayIndex)

    val isTodayLoggedInSelectedDay: Boolean
        get() = currentDay?.loggedDatesIso?.contains(todayIso) == true

    val filteredReadyTemplates: List<ReadyWorkoutTemplate>
        get() {
            val base = ReadyWorkoutCatalog.filterBy(readyProgramCategory)
            val q = readyProgramSearchQuery.trim().lowercase()
            if (q.isEmpty()) return base
            return base.filter { tpl ->
                tpl.titleTr.lowercase().contains(q) ||
                    tpl.titleEn.lowercase().contains(q) ||
                    tpl.taglineTr.lowercase().contains(q) ||
                    tpl.taglineEn.lowercase().contains(q) ||
                    tpl.badgeTr.lowercase().contains(q) ||
                    tpl.badgeEn.lowercase().contains(q)
            }
        }

    val previewingReadyTemplate: ReadyWorkoutTemplate?
        get() = previewingReadyTemplateId?.let { ReadyWorkoutCatalog.byId(it) }

    val totalPlannedSetsInDay: Int
        get() = currentDay?.exercises?.sumOf { it.sets } ?: 0

    val totalCompletedSetsInDay: Int
        get() = currentDay?.exercises?.sumOf { ex ->
            completedSetsByExercise[ex.id]?.size ?: if (ex.id in completedExerciseIds) ex.sets else 0
        } ?: 0

    val weeklyCompletedDaysCount: Int
        get() = currentWeek?.days?.count { !it.isRestDay && it.loggedDatesIso.isNotEmpty() } ?: 0

    val weeklyTotalTrainingDaysCount: Int
        get() = currentWeek?.days?.count { !it.isRestDay } ?: 0

    val filteredCatalogExercises: List<ExerciseDefinition>
        get() {
            val day = currentDay
            val (dayEnv, dayGear) = if (day != null) {
                activeProgram?.inventory?.equipmentForDay(day.dayIndex)
                    ?: (day.environment to inventory.combinedEquipment())
            } else {
                inventory.environment to inventory.combinedEquipment()
            }
            val baseList = if (catalogOnlyCompatible) {
                ExerciseCatalog.compatibleWith(
                    availableEquipment = dayGear,
                    environment = dayEnv,
                    muscleFilter = catalogMuscleFilter,
                    query = catalogSearchQuery
                )
            } else {
                val q = catalogSearchQuery.trim().lowercase()
                ExerciseCatalog.all.filter { def ->
                    (catalogMuscleFilter == null || def.primaryMuscle == catalogMuscleFilter ||
                        catalogMuscleFilter in def.secondaryMuscles) &&
                        (q.isEmpty() || def.nameTr.lowercase().contains(q) ||
                            def.nameEn.lowercase().contains(q))
                }
            }
            return if (catalogOnlyFavorites) {
                if (favoriteEquipment.isEmpty()) emptyList()
                else baseList.filter { def -> def.requiredEquipment.any { it in favoriteEquipment } }
            } else {
                baseList
            }
        }
}

sealed interface WorkoutPlannerIntent {
    data object OnBackPressed : WorkoutPlannerIntent
    data object OnCloseClicked : WorkoutPlannerIntent

    // Studio & Ready-Made Templates
    data class OnSelectStudioTab(val tab: WorkoutStudioTab) : WorkoutPlannerIntent
    data object OnOpenReadyTemplates : WorkoutPlannerIntent
    data class OnReadyCategorySelected(val category: ReadyProgramCategory) : WorkoutPlannerIntent
    data class OnReadySearchQueryChanged(val query: String) : WorkoutPlannerIntent
    data class OnPreviewReadyTemplate(val templateId: String?) : WorkoutPlannerIntent
    data class OnPreviewReadyDurationSelected(val duration: WorkoutProgramDuration) : WorkoutPlannerIntent
    data class OnStartReadyTemplate(
        val templateId: String,
        val duration: WorkoutProgramDuration = WorkoutProgramDuration.WEEKLY
    ) : WorkoutPlannerIntent
    data class OnSaveReadyTemplateToLibrary(
        val templateId: String,
        val duration: WorkoutProgramDuration = WorkoutProgramDuration.WEEKLY
    ) : WorkoutPlannerIntent
    data object OnQuickGenerateNow : WorkoutPlannerIntent
    data object OnQuickCreateManualNow : WorkoutPlannerIntent

    // Wizard Navigation & Step 1
    data class OnSelectWizardStep(val step: WorkoutWizardStep) : WorkoutPlannerIntent
    data object OnNextWizardStep : WorkoutPlannerIntent
    data class OnCreationModeSelected(val mode: ProgramCreationMode) : WorkoutPlannerIntent
    data class OnDurationSelected(val duration: WorkoutProgramDuration) : WorkoutPlannerIntent
    data class OnGoalSelected(val goal: FitnessGoal) : WorkoutPlannerIntent
    data class OnLevelSelected(val level: WorkoutExperienceLevel) : WorkoutPlannerIntent
    data class OnSplitSelected(val split: WorkoutSplitType?) : WorkoutPlannerIntent
    data class OnDaysPerWeekChanged(val days: Int) : WorkoutPlannerIntent
    data class OnSessionMinutesChanged(val minutes: Int) : WorkoutPlannerIntent
    data class OnProgramNameChanged(val name: String) : WorkoutPlannerIntent
    data class OnSmartOnlyFavoritesChanged(val onlyFavorites: Boolean) : WorkoutPlannerIntent

    // Wizard Step 2: Environment & Weekly Day Assignments
    data class OnEnvironmentSelected(val environment: TrainingEnvironment) : WorkoutPlannerIntent
    data class OnToggleTrainingDay(val dayIndex: Int) : WorkoutPlannerIntent
    data class OnToggleHybridDayEnvironment(val dayIndex: Int) : WorkoutPlannerIntent

    // Wizard Step 3: Per-Day Muscle Focus
    data class OnSelectWizardFocusDay(val dayIndex: Int) : WorkoutPlannerIntent
    data class OnToggleWizardDayMuscle(val dayIndex: Int, val muscle: MuscleCategory) : WorkoutPlannerIntent
    data class OnClearWizardDayFocus(val dayIndex: Int) : WorkoutPlannerIntent
    data object OnResetAllWizardDayFocus : WorkoutPlannerIntent
    data object OnSetAllWizardDaysFullBody : WorkoutPlannerIntent

    // Wizard Step 4: Equipment & Home Weights
    data class OnSetEquipmentGridColumns(val columns: Int) : WorkoutPlannerIntent
    data class OnSelectEquipmentTab(val tab: TrainingEnvironment) : WorkoutPlannerIntent
    data class OnEquipmentMuscleFilterSelected(val muscle: MuscleCategory?) : WorkoutPlannerIntent
    data class OnSetEquipmentFavoriteFilter(val onlyFavorites: Boolean) : WorkoutPlannerIntent
    data class OnToggleEquipment(val equipment: WorkoutEquipment) : WorkoutPlannerIntent
    data class OnToggleFavoriteEquipment(val equipment: WorkoutEquipment) : WorkoutPlannerIntent
    data class OnApplyEquipmentPreset(val preset: Set<WorkoutEquipment>) : WorkoutPlannerIntent
    data class OnToggleHomeDumbbellWeight(val weightKg: Double) : WorkoutPlannerIntent
    data class OnNewHomeWeightInputChanged(val input: String) : WorkoutPlannerIntent
    data object OnAddCustomHomeWeight : WorkoutPlannerIntent
    data object OnGenerateOrSaveWizard : WorkoutPlannerIntent

    // Dashboard Navigation & Editing
    data object OnOpenNewProgramWizard : WorkoutPlannerIntent
    data object OnOpenEditEquipment : WorkoutPlannerIntent
    data class OnSetSaveProgramDialogOpen(val isOpen: Boolean) : WorkoutPlannerIntent
    data class OnSaveProgramNameInputChanged(val name: String) : WorkoutPlannerIntent
    data object OnConfirmSaveCurrentProgram : WorkoutPlannerIntent
    data class OnSetSavedProgramsSheetOpen(val isOpen: Boolean) : WorkoutPlannerIntent
    data class OnStartSavedProgramForWeek(val programId: String) : WorkoutPlannerIntent
    data class OnDeleteSavedProgram(val programId: String) : WorkoutPlannerIntent
    data class OnSelectWeek(val weekNumber: Int) : WorkoutPlannerIntent
    data class OnSelectDay(val dayIndex: Int) : WorkoutPlannerIntent
    data class OnToggleDayRest(val dayIndex: Int) : WorkoutPlannerIntent
    data class OnSetDayFocusSheetOpen(val isOpen: Boolean) : WorkoutPlannerIntent
    data class OnToggleDayFocusMuscle(val muscle: MuscleCategory) : WorkoutPlannerIntent
    data class OnApplyDayFocusPreset(val muscles: Set<MuscleCategory>) : WorkoutPlannerIntent
    data object OnConfirmRegenerateSelectedDay : WorkoutPlannerIntent
    data object OnQuickLogSelectedDay : WorkoutPlannerIntent
    data object OnStartWorkoutSession : WorkoutPlannerIntent
    data class OnSetFullScreenWorkoutPlayerOpen(val isOpen: Boolean) : WorkoutPlannerIntent
    data class OnSelectWorkoutExerciseIndex(val index: Int) : WorkoutPlannerIntent
    data class OnCompleteExerciseAndAdvance(val plannedExerciseId: String) : WorkoutPlannerIntent
    data object OnCancelWorkoutSession : WorkoutPlannerIntent
    data class OnToggleExerciseCompleted(val plannedExerciseId: String) : WorkoutPlannerIntent
    data class OnToggleSetCompleted(val plannedExerciseId: String, val setIndex: Int) : WorkoutPlannerIntent
    data class OnAdjustRestTimer(val deltaSeconds: Int) : WorkoutPlannerIntent
    data object OnSkipRestTimer : WorkoutPlannerIntent
    data object OnFinishAndLogWorkoutSession : WorkoutPlannerIntent
    data class OnLogSingleExercise(val plannedExerciseId: String) : WorkoutPlannerIntent
    data class OnQuickAdjustExerciseWeight(val plannedExerciseId: String, val deltaKg: Double) : WorkoutPlannerIntent
    data class OnMoveExerciseOrder(val plannedExerciseId: String, val moveUp: Boolean) : WorkoutPlannerIntent
    data class OnSetCopyDaySheetOpen(val isOpen: Boolean) : WorkoutPlannerIntent
    data class OnCopySelectedDayTo(val targetDayIndices: Set<Int>) : WorkoutPlannerIntent

    // Exercise Manipulation
    data class OnOpenExerciseDetail(val exerciseId: String?) : WorkoutPlannerIntent
    data class OnOpenEditPlannedExercise(val plannedExerciseId: String?) : WorkoutPlannerIntent
    data class OnUpdatePlannedExercise(
        val plannedExerciseId: String,
        val sets: Int,
        val reps: Int,
        val weightKg: Double?,
        val restSeconds: Int
    ) : WorkoutPlannerIntent
    data class OnRemovePlannedExercise(val plannedExerciseId: String) : WorkoutPlannerIntent
    data class OnOpenSwapExercise(val plannedExerciseId: String?) : WorkoutPlannerIntent
    data class OnSwapPlannedExercise(val plannedExerciseId: String, val newExerciseId: String) : WorkoutPlannerIntent

    // Categorized Exercise Picker
    data class OnSetAddExerciseSheetOpen(val isOpen: Boolean) : WorkoutPlannerIntent
    data class OnCatalogMuscleFilterSelected(val muscle: MuscleCategory?) : WorkoutPlannerIntent
    data class OnCatalogSearchQueryChanged(val query: String) : WorkoutPlannerIntent
    data class OnCatalogOnlyCompatibleChanged(val onlyCompatible: Boolean) : WorkoutPlannerIntent
    data class OnCatalogOnlyFavoritesChanged(val onlyFavorites: Boolean) : WorkoutPlannerIntent
    data class OnAddExerciseToSelectedDay(val exerciseId: String) : WorkoutPlannerIntent

    // In-App Weekly Program Sharing & Inbox
    data class OnOpenShareProgramSheet(val program: WorkoutProgram) : WorkoutPlannerIntent
    data object OnCloseShareProgramSheet : WorkoutPlannerIntent
    data class OnToggleShareFriend(val friendId: Int) : WorkoutPlannerIntent
    data class OnShareFriendSearchQueryChanged(val query: String) : WorkoutPlannerIntent
    data class OnShareNoteChanged(val note: String) : WorkoutPlannerIntent
    data object OnConfirmShareProgram : WorkoutPlannerIntent
    data class OnSetSharedInboxSheetOpen(val isOpen: Boolean) : WorkoutPlannerIntent
    data object OnRefreshSharedPrograms : WorkoutPlannerIntent
    data class OnPreviewSharedProgram(val share: SharedWorkoutProgramDto?) : WorkoutPlannerIntent
    data class OnAcceptSharedProgram(
        val share: SharedWorkoutProgramDto,
        val startImmediately: Boolean
    ) : WorkoutPlannerIntent
    data class OnDeclineSharedProgram(val shareId: String) : WorkoutPlannerIntent
    data class OnDeleteSharedProgram(val shareId: String) : WorkoutPlannerIntent
}

sealed interface WorkoutPlannerEffect {
    data object ClosePlanner : WorkoutPlannerEffect
    data class ShowToast(val message: String) : WorkoutPlannerEffect
}
