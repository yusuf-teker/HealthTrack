package com.yusufteker.healthtrack.feature.workout.presentation

import com.yusufteker.healthtrack.core.model.DailyStepTelemetry
import com.yusufteker.healthtrack.core.model.DeviceHealthSnapshot
import com.yusufteker.healthtrack.core.model.QuickWorkoutShortcut
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.model.WorkoutQuickShortcutsConfig
import com.yusufteker.healthtrack.core.network.HealthAiQuotaDto
import com.yusufteker.healthtrack.core.sync.WorkoutActivityRange
import com.yusufteker.healthtrack.core.sync.WorkoutChartMetric
import com.yusufteker.healthtrack.core.utils.getTodayIso

data class WorkoutState(
    val selectedDate: String = getTodayIso(),
    val rawText: String = "",
    val selectedSport: SportType? = null,
    val manualCalories: String = "",
    val manualDuration: String = "",
    val workouts: List<WorkoutLog> = emptyList(),
    val dailySteps: DailyStepTelemetry? = null,
    val allWorkouts: List<WorkoutLog> = emptyList(),
    val totalCaloriesBurned: Int = 0,
    val totalDurationMinutes: Int = 0,
    val targetCalories: Int = 300,
    val targetDurationMinutes: Int = 45,
    val consumedCalories: Int = 0, // From Food
    val netCalories: Int = 0, // consumed - burned
    val isCalculatingAi: Boolean = false,
    val isSyncingWatch: Boolean = false,
    val userWeightKg: Double = 75.0,
    val reminderFrequency: com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency = com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.SMART_CADENCE,
    val isReminderDialogOpen: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val aiQuota: HealthAiQuotaDto? = null,
    val hasCustomGeminiKey: Boolean = false,
    val isGuest: Boolean = false,
    val showWatchConnectTip: Boolean = false,
    val activeWorkoutProgram: WorkoutProgram? = null,
    val pendingSharedProgramsCount: Int = 0,
    val activityRange: WorkoutActivityRange = WorkoutActivityRange.DAY,
    val activityMetric: WorkoutChartMetric = WorkoutChartMetric.CALORIES,
    val activityPeriodOffset: Int = 0,
    val activitySportFilter: SportType? = null,
    val quickWorkouts: List<QuickWorkoutShortcut> = emptyList(),
    val quickWorkoutCandidates: List<QuickWorkoutShortcut> = emptyList(),
    val workoutShortcutsConfig: WorkoutQuickShortcutsConfig = WorkoutQuickShortcutsConfig()
) {
    val calorieProgress: Float
        get() = if (targetCalories > 0) (totalCaloriesBurned.toFloat() / targetCalories).coerceIn(0f, 1f) else 0f

    val durationProgress: Float
        get() = if (targetDurationMinutes > 0) (totalDurationMinutes.toFloat() / targetDurationMinutes).coerceIn(0f, 1f) else 0f
}

sealed interface WorkoutIntent {
    data class OnDateChanged(val newDate: String) : WorkoutIntent
    data class OnRawTextChanged(val text: String) : WorkoutIntent
    data class OnSportSelected(val sport: SportType?) : WorkoutIntent
    data class OnManualCaloriesChanged(val value: String) : WorkoutIntent
    data class OnManualDurationChanged(val value: String) : WorkoutIntent
    data class OnTargetCaloriesChanged(val value: Int) : WorkoutIntent
    data object OnCalculateAiClicked : WorkoutIntent
    data object OnSaveManualClicked : WorkoutIntent
    data object OnWatchSyncStarted : WorkoutIntent
    data class OnWatchSnapshotReceived(
        val result: Result<DeviceHealthSnapshot>,
        val isSilent: Boolean = false
    ) : WorkoutIntent
    data class OnDeleteWorkout(val id: String) : WorkoutIntent
    data class OnRepeatWorkout(val workout: WorkoutLog) : WorkoutIntent
    data class OnReminderFrequencyChanged(val frequency: com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency) : WorkoutIntent
    data class OnSetReminderDialogOpen(val isOpen: Boolean) : WorkoutIntent
    data object OnDismissWatchConnectTip : WorkoutIntent
    data object OnQuickLogProgramDayClicked : WorkoutIntent
    data object OnDismissErrorMessage : WorkoutIntent
    data object OnDismissInfoMessage : WorkoutIntent
    data class OnActivityRangeChanged(val range: WorkoutActivityRange) : WorkoutIntent
    data class OnActivityMetricChanged(val metric: WorkoutChartMetric) : WorkoutIntent
    data class OnActivityPeriodShifted(val delta: Int) : WorkoutIntent
    data class OnActivitySportFilterToggled(val sport: SportType?) : WorkoutIntent
    data class OnQuickLogWorkoutShortcut(val shortcut: QuickWorkoutShortcut) : WorkoutIntent
    data class OnSaveWorkoutShortcutsConfig(val config: WorkoutQuickShortcutsConfig) : WorkoutIntent
}

sealed interface WorkoutEffect {
    data class ShowToast(val message: String) : WorkoutEffect
}
