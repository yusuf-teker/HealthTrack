package com.yusufteker.healthtrack

import com.russhwolf.settings.MapSettings
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.DailyRecapBuilder
import com.yusufteker.healthtrack.core.sync.DailyRecapTone
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DailyRecapBuilderTest {

    @Test
    fun tokenStorage_dailyRecapShownOncePerDay() {
        val tokenStorage = TokenStorage(MapSettings())
        val userId = 42
        tokenStorage.saveSession(
            userId = userId,
            name = "Test",
            username = "test",
            accessToken = "tok",
            refreshToken = "ref"
        )

        assertTrue(tokenStorage.popups.shouldShowDailyRecapPopup(userId, "2026-11-29"))
        tokenStorage.popups.markDailyRecapSeen("2026-11-29", userId)

        assertFalse(tokenStorage.popups.shouldShowDailyRecapPopup(userId, "2026-11-29"))
        assertTrue(tokenStorage.popups.shouldShowDailyRecapPopup(userId, "2026-11-30"))
    }

    @Test
    fun buildForToday_marksWarningWhenCaloriesOverAndWorkoutInactiveIgnoringSteps() = runTest {
        val settings = MapSettings()
        val database = HealthDatabase(settings)
        val tokenStorage = TokenStorage(settings)
        val userId = 10

        database.upsertNutritionGoal(NutritionGoal(id = "g10", userId = userId, calories = 2000))
        database.upsertFood(
            FoodLog(
                id = "f_yday",
                userId = userId,
                date = "2026-11-28",
                rawText = "Pizza ve tatlı",
                totalCalories = 2450
            )
        )
        // Explicit workout 4 days ago (2026-11-25)
        database.upsertWorkout(
            WorkoutLog(
                id = "w_old",
                userId = userId,
                date = "2026-11-25",
                rawText = "45 dk Fitness",
                caloriesBurned = 320,
                durationMinutes = 45
            )
        )
        // Daily step summary yesterday should NOT reset workout inactivity
        database.upsertWorkout(
            WorkoutLog(
                id = "2026-11-28_steps",
                userId = userId,
                date = "2026-11-28",
                rawText = "Adım • Günlük Hareket (9.100 adım)",
                caloriesBurned = 310,
                durationMinutes = 60
            )
        )

        val snapshot = DailyRecapBuilder(database, tokenStorage).buildDailyRecap(
            userId = userId,
            todayIso = "2026-11-29"
        )!!

        assertTrue(snapshot.nutrition.tone == DailyRecapTone.WARNING)
        assertTrue(snapshot.nutrition.messageTr.contains("450"))
        assertTrue(snapshot.workout.tone == DailyRecapTone.WARNING)
        assertTrue(snapshot.workout.headlineTr.contains("4"))
    }

    @Test
    fun buildForToday_marksPositiveWhenNutritionBalancedAndActiveLast3Days() = runTest {
        val settings = MapSettings()
        val database = HealthDatabase(settings)
        val tokenStorage = TokenStorage(settings)
        val userId = 11

        database.upsertNutritionGoal(NutritionGoal(id = "g11", userId = userId, calories = 2000))
        database.upsertFood(
            FoodLog(
                id = "f_yday",
                userId = userId,
                date = "2026-11-28",
                rawText = "Izgara tavuk salata",
                totalCalories = 1980
            )
        )
        database.upsertWorkout(
            WorkoutLog(
                id = "w_1",
                userId = userId,
                date = "2026-11-28",
                rawText = "40 dk Koşu",
                caloriesBurned = 420,
                durationMinutes = 40
            )
        )
        database.upsertWorkout(
            WorkoutLog(
                id = "w_2",
                userId = userId,
                date = "2026-11-26",
                rawText = "50 dk Fitness",
                caloriesBurned = 360,
                durationMinutes = 50
            )
        )

        val snapshot = DailyRecapBuilder(database, tokenStorage).buildDailyRecap(
            userId = userId,
            todayIso = "2026-11-29"
        )!!

        assertTrue(snapshot.nutrition.tone == DailyRecapTone.POSITIVE)
        assertTrue(snapshot.workout.tone == DailyRecapTone.POSITIVE)
        assertTrue(snapshot.workout.messageTr.contains("2"))
    }

    @Test
    fun tokenStorage_dailyRecapPopupToggleAndTipFlowsWorkReactively() {
        val tokenStorage = TokenStorage(MapSettings())
        val userId = 42
        tokenStorage.saveSession(
            userId = userId,
            name = "Test",
            username = "test",
            accessToken = "tok",
            refreshToken = "ref"
        )

        // Disable Daily Recap popup -> suppressed even on a brand new calendar day
        tokenStorage.popups.setDailyRecapPopupEnabled(false)
        assertFalse(tokenStorage.popups.isDailyRecapPopupEnabled())
        assertFalse(tokenStorage.popups.shouldShowDailyRecapPopup(userId, "2026-12-01"))

        // Re-enable -> shown again
        tokenStorage.popups.setDailyRecapPopupEnabled(true)
        assertTrue(tokenStorage.popups.isDailyRecapPopupEnabled())
        assertTrue(tokenStorage.popups.shouldShowDailyRecapPopup(userId, "2026-12-01"))

        // Reactive tip dismissal flows update immediately
        assertFalse(tokenStorage.popups.workoutDeviceTipDismissedFlow.value)
        assertFalse(tokenStorage.popups.weightScaleTipDismissedFlow.value)
        tokenStorage.popups.setWorkoutDeviceTipDismissed(true)
        tokenStorage.popups.setWeightScaleTipDismissed(true)
        assertTrue(tokenStorage.popups.workoutDeviceTipDismissedFlow.value)
        assertTrue(tokenStorage.popups.weightScaleTipDismissedFlow.value)
        tokenStorage.popups.setWorkoutDeviceTipDismissed(false)
        tokenStorage.popups.setWeightScaleTipDismissed(false)
        assertFalse(tokenStorage.popups.workoutDeviceTipDismissedFlow.value)
        assertFalse(tokenStorage.popups.weightScaleTipDismissedFlow.value)
    }
}
