package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.FoodQuickShortcutsConfig
import com.yusufteker.healthtrack.core.model.PlannedExercise
import com.yusufteker.healthtrack.core.model.PlannedWorkoutDay
import com.yusufteker.healthtrack.core.model.QuickFoodShortcut
import com.yusufteker.healthtrack.core.model.QuickShortcutMode
import com.yusufteker.healthtrack.core.model.QuickWorkoutShortcut
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutDurationEstimator
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutQuickShortcutsConfig
import com.yusufteker.healthtrack.core.sync.QuickShortcutsResolver
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkoutDurationAndQuickShortcutsTest {

    @Test
    fun singleMachineSetRepEstimateIsRealisticNot30Minutes() {
        val est10x3 = WorkoutDurationEstimator.estimateSetRepDurationMinutes("10x3 chest press makine")
        val est3x10 = WorkoutDurationEstimator.estimateSetRepDurationMinutes("3x10 leg press")
        assertEquals(4, est10x3, "3 sets of 10 reps on 1 machine should estimate ~4 minutes, not 30")
        assertEquals(4, est3x10)

        val est13Sets = WorkoutDurationEstimator.estimateSetRepDurationMinutes("13 set makine")
        assertTrue(est13Sets != null && est13Sets in 17..23, "13 sets should estimate ~20 min, got $est13Sets")

        val reconciled = WorkoutDurationEstimator.reconcileAiEstimate(
            rawText = "10x3 leg press makine",
            aiDurationMinutes = 30,
            aiCaloriesBurned = 220,
            userWeightKg = 80.0
        )
        assertTrue(reconciled.wasAdjusted, "Inflated 30 min AI result for 10x3 single machine must be adjusted")
        assertEquals(4, reconciled.durationMinutes)
        assertTrue(reconciled.caloriesBurned in 20..50, "Reconciled calories should be realistic, got ${reconciled.caloriesBurned}")
    }

    @Test
    fun explicitDurationIsPreservedByEstimator() {
        val explicit = WorkoutDurationEstimator.extractExplicitDurationMinutes("45 dk tempolu koşu")
        assertEquals(45, explicit)

        val reconciled = WorkoutDurationEstimator.reconcileAiEstimate(
            rawText = "45 dk fitness",
            aiDurationMinutes = 45,
            aiCaloriesBurned = 290,
            userWeightKg = 78.0
        )
        assertEquals(45, reconciled.durationMinutes)
        assertEquals(290, reconciled.caloriesBurned)
    }

    @Test
    fun singlePlannedExerciseDurationIsNotInflatedTo15Minutes() {
        val singleMachineDay = PlannedWorkoutDay(
            dayIndex = 0,
            titleTr = "Tek Makine",
            titleEn = "Single Machine",
            exercises = listOf(
                PlannedExercise(
                    id = "ex1",
                    exerciseId = "leg_press",
                    sets = 3,
                    reps = 10,
                    restSeconds = 60
                )
            )
        )
        val minutes = singleMachineDay.estimatedDurationMinutes()
        assertTrue(minutes in 3..6, "Single 3x10 machine exercise should take ~4-5 min, got $minutes")
    }

    @Test
    fun manualWorkoutEstimateUsesSetRepsInsteadOfDefault30Min() {
        val dur = WorkoutDurationEstimator.estimateForManualWorkout(
            rawText = "3x12 lat pulldown",
            detectedSport = SportType.FITNESS
        )
        assertTrue(dur in 4..5, "3x12 on 1 machine should estimate ~4-5 min, got $dur")
    }

    @Test
    fun quickWorkoutsResolverRespectsFrequentRecentAndCustomModes() {
        val logs = listOf(
            WorkoutLog("1", 1, "2026-12-01", "30 dk Koşu", 310, 30, createdAt = 100L, updatedAt = 100L),
            WorkoutLog("2", 1, "2026-12-02", "30 dk Koşu", 310, 30, createdAt = 200L, updatedAt = 200L),
            WorkoutLog("3", 1, "2026-12-03", "30 dk Koşu", 310, 30, createdAt = 300L, updatedAt = 300L),
            WorkoutLog("4", 1, "2026-12-04", "20 dk Yüzme", 210, 20, createdAt = 900L, updatedAt = 900L)
        )

        val frequent = QuickShortcutsResolver.resolveQuickWorkouts(
            allWorkouts = logs,
            config = WorkoutQuickShortcutsConfig(mode = QuickShortcutMode.FREQUENT),
            language = AppLanguage.TR
        )
        assertEquals("30 dk Koşu", frequent.first().title)

        val recent = QuickShortcutsResolver.resolveQuickWorkouts(
            allWorkouts = logs,
            config = WorkoutQuickShortcutsConfig(mode = QuickShortcutMode.RECENT),
            language = AppLanguage.TR
        )
        assertEquals("20 dk Yüzme", recent.first().title)

        val customPinned = listOf(
            QuickWorkoutShortcut("p1", "15 dk HIIT", 15, 190, "⚡", isPinned = true)
        )
        val custom = QuickShortcutsResolver.resolveQuickWorkouts(
            allWorkouts = logs,
            config = WorkoutQuickShortcutsConfig(mode = QuickShortcutMode.CUSTOM, pinnedItems = customPinned),
            language = AppLanguage.TR
        )
        assertEquals(1, custom.size)
        assertEquals("15 dk HIIT", custom.first().title)
    }

    @Test
    fun quickFoodsResolverPrioritizesPinnedAndMostConsumed() {
        val logs = listOf(
            FoodLog(
                id = "f1",
                userId = 1,
                date = "2026-12-01",
                rawText = "Yumurta",
                totalCalories = 144,
                items = listOf(
                    FoodItem("i1", "Haşlanmış Yumurta", "2 Adet", 144, 12.6, 0.8, 9.6, loggedAt = 100L),
                    FoodItem("i2", "Filtre Kahve", "1 Fincan", 5, 0.0, 0.0, 0.0, loggedAt = 101L)
                ),
                createdAt = 100L,
                updatedAt = 100L
            ),
            FoodLog(
                id = "f2",
                userId = 1,
                date = "2026-12-02",
                rawText = "Yumurta",
                totalCalories = 144,
                items = listOf(
                    FoodItem("i3", "Haşlanmış Yumurta", "2 Adet", 144, 12.6, 0.8, 9.6, loggedAt = 200L)
                ),
                createdAt = 200L,
                updatedAt = 200L
            )
        )

        val pinned = QuickFoodShortcut("pin1", "Protein Shake", "1 Ölçek", 120, 24.0, 2.5, 1.5, 0.0, "🥤", isPinned = true)
        val resolved = QuickShortcutsResolver.resolveQuickFoods(
            allFoods = logs,
            customFoods = emptyList(),
            config = FoodQuickShortcutsConfig(mode = QuickShortcutMode.FREQUENT, pinnedItems = listOf(pinned)),
            language = AppLanguage.TR
        )
        assertEquals("Protein Shake", resolved[0].name)
        assertEquals("Haşlanmış Yumurta", resolved[1].name)
    }

    @Test
    fun googleFitWalkVariantsCollapseIntoSingleWalkingCategory() {
        val logs = listOf(
            WorkoutLog("w1", 1, "2026-12-01", "12 dk Yürüyüş", 55, 12, createdAt = 100L, updatedAt = 100L),
            WorkoutLog("w2", 1, "2026-12-02", "13 dk Yürüyüş", 60, 13, createdAt = 200L, updatedAt = 200L),
            WorkoutLog("w3", 1, "2026-12-03", "14 dk Yürüyüş", 65, 14, createdAt = 300L, updatedAt = 300L),
            WorkoutLog("t1", 1, "2026-12-04", "20 dk Tenis", 145, 20, createdAt = 400L, updatedAt = 400L),
            WorkoutLog("t2", 1, "2026-12-05", "45 dk Tenis maçı", 320, 45, createdAt = 500L, updatedAt = 500L)
        )

        val candidates = QuickShortcutsResolver.collectWorkoutCandidates(logs, AppLanguage.TR)
        val walkingEntries = candidates.filter { it.resolvedSportType() == SportType.WALKING }
        val tennisEntries = candidates.filter { it.resolvedSportType() == SportType.TENNIS }

        assertEquals(1, walkingEntries.size, "12/13/14 dk yürüyüş should collapse into 1 Walking category")
        assertEquals(15, walkingEntries.first().durationMinutes)
        assertEquals("15 dk Yürüyüş", walkingEntries.first().title)

        assertEquals(1, tennisEntries.size, "Multiple tennis durations should collapse into 1 Tennis category")
        assertEquals(SportType.TENNIS.name, tennisEntries.first().sportType)

        // All 15 selectable sport categories should be present once each
        val categoryKeys = candidates.map { QuickShortcutsResolver.workoutCategoryKey(it) }
        assertEquals(categoryKeys.size, categoryKeys.toSet().size, "No duplicate sport categories allowed")
        assertTrue(candidates.size >= QuickShortcutsResolver.SPORT_CATEGORY_ORDER.size)

        val resolved = QuickShortcutsResolver.resolveQuickWorkouts(
            allWorkouts = logs,
            config = WorkoutQuickShortcutsConfig(mode = QuickShortcutMode.FREQUENT),
            language = AppLanguage.TR
        )
        assertEquals(1, resolved.count { it.resolvedSportType() == SportType.WALKING })
        assertEquals(1, resolved.count { it.resolvedSportType() == SportType.TENNIS })
    }

    @Test
    fun workoutDurationStepsBy5MinutesAndScalesCalories() {
        assertEquals(15, QuickShortcutsResolver.stepWorkoutDurationBy5(13, +1))
        assertEquals(10, QuickShortcutsResolver.stepWorkoutDurationBy5(13, -1))
        assertEquals(25, QuickShortcutsResolver.stepWorkoutDurationBy5(20, +1))
        assertEquals(15, QuickShortcutsResolver.stepWorkoutDurationBy5(20, -1))
        assertEquals(5, QuickShortcutsResolver.stepWorkoutDurationBy5(5, -1))

        val tennis = QuickWorkoutShortcut(
            id = "preset_sport_tennis",
            title = "45 dk Tenis",
            durationMinutes = 45,
            caloriesBurned = 320,
            emoji = SportType.TENNIS.emoji,
            sportType = SportType.TENNIS.name
        )
        val refRate = 320.0 / 45.0
        val shorter = QuickShortcutsResolver.adjustWorkoutShortcutDuration(
            shortcut = tennis,
            newDurationMinutes = 20,
            language = AppLanguage.TR,
            referenceCaloriesPerMinute = refRate
        )
        assertEquals("20 dk Tenis", shorter.title)
        assertEquals(20, shorter.durationMinutes)
        assertEquals(142, shorter.caloriesBurned)
        assertEquals(SportType.TENNIS, shorter.resolvedSportType())

        val backTo45 = QuickShortcutsResolver.adjustWorkoutShortcutDuration(
            shortcut = shorter,
            newDurationMinutes = 45,
            language = AppLanguage.TR,
            referenceCaloriesPerMinute = refRate
        )
        assertEquals("45 dk Tenis", backTo45.title)
        assertEquals(320, backTo45.caloriesBurned)
    }

    @Test
    fun pinnedCategoryDoesNotDuplicateSameSportFromHistory() {
        val logs = listOf(
            WorkoutLog("t1", 1, "2026-12-01", "45 dk Tenis", 320, 45, createdAt = 100L, updatedAt = 100L),
            WorkoutLog("r1", 1, "2026-12-02", "30 dk Koşu", 310, 30, createdAt = 200L, updatedAt = 200L)
        )
        val pinned = QuickWorkoutShortcut(
            id = "pin_tennis",
            title = "20 dk Tenis",
            durationMinutes = 20,
            caloriesBurned = 142,
            emoji = SportType.TENNIS.emoji,
            isPinned = true,
            sportType = SportType.TENNIS.name
        )
        val resolved = QuickShortcutsResolver.resolveQuickWorkouts(
            allWorkouts = logs,
            config = WorkoutQuickShortcutsConfig(mode = QuickShortcutMode.FREQUENT, pinnedItems = listOf(pinned)),
            language = AppLanguage.TR
        )
        assertEquals("20 dk Tenis", resolved.first().title)
        assertEquals(1, resolved.count { it.resolvedSportType() == SportType.TENNIS })
    }
}
