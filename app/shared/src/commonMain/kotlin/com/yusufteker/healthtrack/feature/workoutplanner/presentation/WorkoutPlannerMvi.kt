package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.ExerciseDefinition
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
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

enum class WorkoutWizardStep(val stepNumber: Int) {
    MODE_AND_GOAL(1),
    ENVIRONMENT_AND_DAYS(2),
    DAY_MUSCLE_FOCUS(3),
    EQUIPMENT_AND_WEIGHTS(4)
}

data class WorkoutPlannerState(
    val isLoading: Boolean = true,
    val mode: WorkoutPlannerMode = WorkoutPlannerMode.WIZARD,
    val wizardStep: WorkoutWizardStep = WorkoutWizardStep.MODE_AND_GOAL,
    val isEditingEquipmentOnly: Boolean = false,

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

    // Live Workout Session ("Antrenmana Başla") & Per-Row Logging
    val isWorkoutSessionActive: Boolean = false,
    val completedExerciseIds: Set<String> = emptySet(),
    val loggedExerciseIdsToday: Set<String> = emptySet(),

    // Interactive Sheets / Modals on Dashboard
    val detailExerciseId: String? = null,
    val editingPlannedExerciseId: String? = null,
    val swappingPlannedExerciseId: String? = null,
    val isAddExerciseSheetOpen: Boolean = false,
    val isSaveProgramDialogOpen: Boolean = false,
    val saveProgramNameInput: String = "",
    val isSavedProgramsSheetOpen: Boolean = false,
    val isDayFocusSheetOpen: Boolean = false,
    val selectedDayFocusMuscles: Set<MuscleCategory> = emptySet(),
    val catalogMuscleFilter: MuscleCategory? = null,
    val catalogSearchQuery: String = "",
    val catalogOnlyCompatible: Boolean = true,
    val catalogOnlyFavorites: Boolean = false
) {
    val currentWeek
        get() = activeProgram?.weekFor(selectedWeekNumber)

    val currentDay
        get() = activeProgram?.dayFor(selectedWeekNumber, selectedDayIndex)

    val isTodayLoggedInSelectedDay: Boolean
        get() = currentDay?.loggedDatesIso?.contains(todayIso) == true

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
    data object OnCancelWorkoutSession : WorkoutPlannerIntent
    data class OnToggleExerciseCompleted(val plannedExerciseId: String) : WorkoutPlannerIntent
    data object OnFinishAndLogWorkoutSession : WorkoutPlannerIntent
    data class OnLogSingleExercise(val plannedExerciseId: String) : WorkoutPlannerIntent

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
}

sealed interface WorkoutPlannerEffect {
    data object ClosePlanner : WorkoutPlannerEffect
    data class ShowToast(val message: String) : WorkoutPlannerEffect
}
