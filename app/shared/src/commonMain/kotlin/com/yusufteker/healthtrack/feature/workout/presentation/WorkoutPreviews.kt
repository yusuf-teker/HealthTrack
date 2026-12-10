package com.yusufteker.healthtrack.feature.workout.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.DailyStepTelemetry
import com.yusufteker.healthtrack.core.model.QuickWorkoutShortcut
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.sync.QuickShortcutsResolver
import com.yusufteker.healthtrack.core.sync.WorkoutActivityRange
import com.yusufteker.healthtrack.core.sync.WorkoutChartMetric
import com.yusufteker.healthtrack.theme.HealthTrackTheme

private val sampleWorkouts = listOf(
    WorkoutLog(
        id = "wk_1",
        userId = 1,
        date = "2026-11-06",
        rawText = "45 dakika açık havada tempolu koşu (6.2 km)",
        caloriesBurned = 340,
        durationMinutes = 45,
        aiAnalysis = "Yüksek aerobik efor. Kardiyovasküler dayanıklılık ve yağ yakımı için ideal tempoda tamamlandı."
    ),
    WorkoutLog(
        id = "wk_2",
        userId = 1,
        date = "2026-11-06",
        rawText = "30 dakika üst vücut hipertrofi (Bench press, Dumbbell fly, Triceps pushdown)",
        caloriesBurned = 220,
        durationMinutes = 30,
        aiAnalysis = "Orta-yüksek yoğunluklu direnç antrenmanı. Kas glikojen depoları aktif kullanıldı."
    ),
    WorkoutLog(
        id = "wk_3",
        userId = 1,
        date = "2026-11-06",
        rawText = "45 dk Tenis maçı",
        caloriesBurned = 320,
        durationMinutes = 45,
        aiAnalysis = "Kortta yüksek çeviklik ve interval efor."
    ),
    WorkoutLog(
        id = "wk_4",
        userId = 1,
        date = "2026-11-06",
        rawText = "25 dk Kürek Makinesi",
        caloriesBurned = 240,
        durationMinutes = 25,
        aiAnalysis = "Tüm vücut aerobik ergometre çalışması."
    )
)

private val pastWorkouts = listOf(
    WorkoutLog(
        id = "wdev_1_2026-11-05_steps",
        userId = 1,
        date = "2026-11-05",
        rawText = "8420 Adım • Günlük Hareket (~84 dk)",
        caloriesBurned = 345,
        durationMinutes = 84,
        aiAnalysis = "⌚ Huawei Health • 6.3 km • 8420 adım • MET kalori hesabı"
    ),
    WorkoutLog(
        id = "wk_past_1",
        userId = 1,
        date = "2026-11-04",
        rawText = "35 dk Tempolu Koşu",
        caloriesBurned = 360,
        durationMinutes = 35
    ),
    WorkoutLog(
        id = "wk_past_2",
        userId = 1,
        date = "2026-11-03",
        rawText = "50 dk Fitness & Ağırlık",
        caloriesBurned = 290,
        durationMinutes = 50
    ),
    WorkoutLog(
        id = "wk_past_3",
        userId = 1,
        date = "2026-11-02",
        rawText = "40 dk Bisiklet",
        caloriesBurned = 310,
        durationMinutes = 40
    ),
    WorkoutLog(
        id = "wk_past_4",
        userId = 1,
        date = "2026-10-18",
        rawText = "45 dk Yüzme",
        caloriesBurned = 410,
        durationMinutes = 45
    ),
    WorkoutLog(
        id = "wk_past_5",
        userId = 1,
        date = "2026-09-22",
        rawText = "60 dk Futbol",
        caloriesBurned = 480,
        durationMinutes = 60
    )
)

private val populatedWorkoutState = WorkoutState(
    selectedDate = "2026-11-06",
    rawText = "",
    workouts = sampleWorkouts,
    dailySteps = DailyStepTelemetry(
        stepCount = 6420,
        distanceKm = 4.8,
        durationMinutes = 62,
        caloriesBurned = 210,
        netCaloriesBurned = 95,
        sourceName = "Huawei Health",
        stepTarget = 10_000
    ),
    allWorkouts = sampleWorkouts + pastWorkouts,
    quickWorkouts = listOf(
        QuickWorkoutShortcut("prev_tennis", "20 dk Tenis", 20, 142, SportType.TENNIS.emoji, isPinned = true, sportType = SportType.TENNIS.name),
        QuickWorkoutShortcut("prev_fitness", "45 dk Fitness", 45, 260, SportType.FITNESS.emoji, sportType = SportType.FITNESS.name),
        QuickWorkoutShortcut("prev_run", "30 dk Koşu", 30, 310, SportType.RUNNING.emoji, sportType = SportType.RUNNING.name),
        QuickWorkoutShortcut("prev_row", "25 dk Kürek", 25, 240, SportType.ROWING.emoji, sportType = SportType.ROWING.name)
    ),
    quickWorkoutCandidates = QuickShortcutsResolver.allSportCategoryPresets(AppLanguage.TR),
    totalCaloriesBurned = 560,
    totalDurationMinutes = 75,
    targetCalories = 500,
    targetDurationMinutes = 60,
    consumedCalories = 1800,
    netCalories = 1240,
    userWeightKg = 72.4
)

@Preview
@Composable
fun WorkoutScreenDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutScreen(
            state = populatedWorkoutState,
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutScreenLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutScreen(
            state = populatedWorkoutState,
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutScreenEmptyPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutScreen(
            state = WorkoutState(selectedDate = "2026-11-06"),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutReminderDialogPreview() {
    HealthTrackTheme(darkTheme = true) {
        com.yusufteker.healthtrack.feature.workout.presentation.components.WorkoutReminderDialog(
            currentFrequency = com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.SMART_CADENCE,
            onDismiss = {},
            onSave = {}
        )
    }
}

@Preview
@Composable
fun WorkoutScreenEnglishPreview() {
    HealthTrackTheme(darkTheme = true, language = AppLanguage.EN) {
        WorkoutScreen(
            state = populatedWorkoutState,
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutScreenWeeklyChartDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutScreen(
            state = populatedWorkoutState.copy(
                activityRange = WorkoutActivityRange.WEEK,
                activityMetric = WorkoutChartMetric.CALORIES
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutScreenYearlyChartLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutScreen(
            state = populatedWorkoutState.copy(
                activityRange = WorkoutActivityRange.YEAR,
                activityMetric = WorkoutChartMetric.DURATION
            ),
            onIntent = {}
        )
    }
}
