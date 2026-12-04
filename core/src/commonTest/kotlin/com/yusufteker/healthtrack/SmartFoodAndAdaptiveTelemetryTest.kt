package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.model.DeviceSleepRecord
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.WaterEntry
import com.yusufteker.healthtrack.core.model.WeightEntry
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.sync.AdaptiveTdeeResult
import com.yusufteker.healthtrack.core.sync.AdaptiveTelemetryEngine
import com.yusufteker.healthtrack.core.sync.CalibrationConfidence
import com.yusufteker.healthtrack.core.sync.CorrelationCategory
import com.yusufteker.healthtrack.core.sync.MealRoutineEngine
import com.yusufteker.healthtrack.core.utils.FoodPortionScaler
import com.yusufteker.healthtrack.core.utils.MealSlotResolver
import com.yusufteker.healthtrack.core.utils.normalizeSearchText
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SmartFoodAndAdaptiveTelemetryTest {

    @Test
    fun `portion scaler scales numeric grams, pieces, macros, and micros cleanly`() {
        val chicken = FoodItem(
            id = "c1",
            name = "Tavuk Göğsü",
            formattedPortion = "200g",
            calories = 330,
            proteinG = 62.0,
            carbsG = 0.0,
            fatG = 7.2,
            fiberG = 0.0,
            micronutrients = listOf(Micronutrient("Potasyum", 510.0, "mg"))
        )
        val scaled = FoodPortionScaler.scaleItem(chicken, 1.5)
        assertEquals("300g", scaled.formattedPortion)
        assertEquals(495, scaled.calories)
        assertEquals(93.0, scaled.proteinG)
        assertEquals(10.8, scaled.fatG)
        assertEquals(765.0, scaled.micronutrients.first().amount)

        val eggs = FoodItem(
            id = "e1",
            name = "Haşlanmış Yumurta",
            formattedPortion = "2 Adet",
            calories = 156,
            proteinG = 12.6,
            fatG = 10.6
        )
        val halfEggs = FoodPortionScaler.scaleItem(eggs, 0.5)
        assertEquals("1 Adet", halfEggs.formattedPortion)
        assertEquals(78, halfEggs.calories)
        assertEquals(6.3, halfEggs.proteinG)

        val plate = FoodItem(
            id = "p1",
            name = "Akdeniz Salata",
            formattedPortion = "Orta Tabak",
            calories = 200
        )
        val doublePlate = FoodPortionScaler.scaleItem(plate, 1.5)
        assertEquals("1.5x (Orta Tabak)", doublePlate.formattedPortion)
        assertEquals(300, doublePlate.calories)
    }

    @Test
    fun `meal slot resolver respects hour boundaries, explicit slot, and legacy keywords`() {
        assertEquals(MealSlotType.BREAKFAST, MealSlotResolver.inferMealSlotFromHour(8))
        assertEquals(MealSlotType.LUNCH, MealSlotResolver.inferMealSlotFromHour(13))
        assertEquals(MealSlotType.SNACK, MealSlotResolver.inferMealSlotFromHour(16))
        assertEquals(MealSlotType.DINNER, MealSlotResolver.inferMealSlotFromHour(20))
        assertEquals(MealSlotType.SNACK, MealSlotResolver.inferMealSlotFromHour(23))

        val explicit = FoodItem(name = "Yumurta", formattedPortion = "2 Adet", calories = 150, mealSlot = MealSlotType.DINNER)
        assertEquals(MealSlotType.DINNER, MealSlotResolver.resolveItemSlot(explicit))

        val legacyBreakfast = FoodItem(name = "Yulaf Ezmesi", formattedPortion = "50g", calories = 190)
        assertEquals(MealSlotType.BREAKFAST, MealSlotResolver.resolveItemSlot(legacyBreakfast))

        val legacySnack = FoodItem(name = "Filtre Kahve & Badem", formattedPortion = "1 Kupa", calories = 90)
        assertEquals(MealSlotType.SNACK, MealSlotResolver.resolveItemSlot(legacySnack))
    }

    @Test
    fun `normalizeSearchText handles Turkish characters consistently`() {
        assertEquals("soguk sutlu kahve", normalizeSearchText("Soğuk Sütlü Kahve"))
        assertEquals("izgara tavuk gogsu", normalizeSearchText("İzGARA Tavuk Göğsü"))
    }

    @Test
    fun `meal routine engine detects recurring 2+ day slot habits and hides when slot logged`() {
        val refDate = "2026-12-04"
        val d1 = shiftDateIso(refDate, -1)
        val d2 = shiftDateIso(refDate, -2)
        val logs = listOf(
            FoodLog(
                id = "f1",
                userId = 1,
                date = d1,
                rawText = "",
                totalCalories = 450,
                items = listOf(
                    FoodItem(id = "1", name = "Haşlanmış Yumurta", formattedPortion = "2 Adet", calories = 156, mealSlot = MealSlotType.BREAKFAST),
                    FoodItem(id = "2", name = "Yulaf Ezmesi", formattedPortion = "50g", calories = 190, mealSlot = MealSlotType.BREAKFAST),
                    FoodItem(id = "3", name = "Izgara Tavuk", formattedPortion = "200g", calories = 330, mealSlot = MealSlotType.LUNCH)
                )
            ),
            FoodLog(
                id = "f2",
                userId = 1,
                date = d2,
                rawText = "",
                totalCalories = 400,
                items = listOf(
                    FoodItem(id = "4", name = "Haşlanmış Yumurta", formattedPortion = "2 Adet", calories = 156, mealSlot = MealSlotType.BREAKFAST)
                )
            )
        )

        val suggestion = MealRoutineEngine.buildSuggestion(
            allFoodLogs = logs,
            selectedDate = refDate,
            activeSlot = MealSlotType.BREAKFAST,
            todayItemsInSlot = emptyList()
        )
        assertNotNull(suggestion)
        assertFalse(suggestion.isFromYesterdayFallback)
        assertEquals(2, suggestion.matchDaysCount)
        assertEquals("Haşlanmış Yumurta", suggestion.items.first().name)

        // Hidden once user logs breakfast today
        val alreadyLogged = MealRoutineEngine.buildSuggestion(
            allFoodLogs = logs,
            selectedDate = refDate,
            activeSlot = MealSlotType.BREAKFAST,
            todayItemsInSlot = listOf(FoodItem(name = "Omlet", formattedPortion = "1", calories = 250))
        )
        assertNull(alreadyLogged)

        // Yesterday fallback when only 1 prior day exists in LUNCH
        val lunchFallback = MealRoutineEngine.buildSuggestion(
            allFoodLogs = logs,
            selectedDate = refDate,
            activeSlot = MealSlotType.LUNCH,
            todayItemsInSlot = emptyList()
        )
        assertNotNull(lunchFallback)
        assertTrue(lunchFallback.isFromYesterdayFallback)
        assertEquals("Izgara Tavuk", lunchFallback.items.first().name)
    }

    @Test
    fun `adaptive TDEE calibration computes true expenditure and handles insufficient data`() {
        val refDate = "2026-12-04"
        val goal = NutritionGoal(id = "g1", userId = 1, calories = 2000)

        // Insufficient data case
        val insufficient = AdaptiveTelemetryEngine.calculateAdaptiveTdee(
            foodLogs = listOf(
                FoodLog(id = "1", userId = 1, date = refDate, rawText = "", totalCalories = 1800)
            ),
            weights = listOf(
                WeightEntry(id = "w1", userId = 1, date = refDate, weightKg = 80.0)
            ),
            currentGoal = goal,
            fitnessGoal = FitnessGoal.LOSE_WEIGHT,
            referenceDateIso = refDate
        )
        assertIs<AdaptiveTdeeResult.InsufficientData>(insufficient)

        // 15 days at 2200 kcal/day, losing 0.7 kg over 14 days -> daily deficit ~ 385 kcal -> true TDEE ~ 2585 kcal
        val startDate = shiftDateIso(refDate, -14)
        val foodLogs = (0..14).map { offset ->
            val d = shiftDateIso(startDate, offset)
            FoodLog(id = "f_$offset", userId = 1, date = d, rawText = "", totalCalories = 2200)
        }
        val weights = listOf(
            WeightEntry(id = "w_start", userId = 1, date = startDate, weightKg = 80.0),
            WeightEntry(id = "w_mid1", userId = 1, date = shiftDateIso(startDate, 5), weightKg = 79.7),
            WeightEntry(id = "w_mid2", userId = 1, date = shiftDateIso(startDate, 10), weightKg = 79.5),
            WeightEntry(id = "w_end", userId = 1, date = refDate, weightKg = 79.3)
        )

        val calibrated = AdaptiveTelemetryEngine.calculateAdaptiveTdee(
            foodLogs = foodLogs,
            weights = weights,
            currentGoal = goal,
            fitnessGoal = FitnessGoal.LOSE_WEIGHT,
            referenceDateIso = refDate
        )
        assertIs<AdaptiveTdeeResult.Calibrated>(calibrated)
        assertEquals(CalibrationConfidence.HIGH, calibrated.confidence)
        assertTrue(calibrated.estimatedTrueTdee in 2500..2700, "Expected ~2585 TDEE, got ${calibrated.estimatedTrueTdee}")
        // For LOSE_WEIGHT (TDEE - 400 = ~2185 -> rounded 2200)
        assertTrue(calibrated.recommendedTargetCalories >= 2100)
    }

    @Test
    fun `cross domain correlation engine discovers sleep, workout, and carb scale patterns`() {
        val refDate = "2026-12-04"
        val startDate = shiftDateIso(refDate, -11)

        val foodLogs = mutableListOf<FoodLog>()
        val workouts = mutableListOf<WorkoutLog>()
        val sleepRecords = mutableListOf<DeviceSleepRecord>()
        val waters = mutableListOf<WaterEntry>()
        val weights = mutableListOf<WeightEntry>()

        for (i in 0..7) {
            val d = shiftDateIso(startDate, i)
            val isShortSleep = i % 2 == 0
            val calories = if (isShortSleep) 2450 else 1950
            val protein = if (!isShortSleep) 135.0 else 90.0
            val carbs = if (isShortSleep) 310.0 else 180.0

            foodLogs.add(
                FoodLog(
                    id = "f_$i",
                    userId = 1,
                    date = d,
                    rawText = "",
                    totalCalories = calories,
                    items = listOf(
                        FoodItem(
                            id = "item_$i",
                            name = "Meal",
                            formattedPortion = "1",
                            calories = calories,
                            proteinG = protein,
                            carbsG = carbs
                        )
                    )
                )
            )
            sleepRecords.add(
                DeviceSleepRecord(
                    date = d,
                    totalSleepMinutes = if (isShortSleep) 340 else 460
                )
            )
            if (!isShortSleep) {
                workouts.add(
                    WorkoutLog(
                        id = "wk_$i",
                        userId = 1,
                        date = d,
                        rawText = "Koşu",
                        caloriesBurned = 350,
                        durationMinutes = 40
                    )
                )
            }
            waters.add(
                WaterEntry(
                    date = d,
                    userId = 1,
                    amountMl = if (!isShortSleep) 2400 else 1000,
                    targetMl = 2500
                )
            )
            // Next morning after high-carb day shows +0.4 kg jump, after normal day -0.1 kg
            val baseWeight = 75.0
            val w = if (i % 2 == 1) baseWeight + 0.4 else baseWeight
            weights.add(WeightEntry(id = "wt_$i", userId = 1, date = d, weightKg = w))
        }

        val correlations = AdaptiveTelemetryEngine.discoverCorrelations(
            foodLogs = foodLogs,
            workouts = workouts,
            weights = weights,
            waters = waters,
            sleepRecords = sleepRecords,
            goal = NutritionGoal(id = "g1", userId = 1, calories = 2100, carbsG = 220.0),
            fitnessGoal = FitnessGoal.LOSE_WEIGHT,
            userWeightKg = 75.0,
            referenceDateIso = refDate
        )

        assertTrue(correlations.any { it.category == CorrelationCategory.SLEEP_NUTRITION })
        assertTrue(correlations.any { it.category == CorrelationCategory.WORKOUT_PROTEIN })
        assertTrue(correlations.any { it.category == CorrelationCategory.HYDRATION_ADHERENCE })
        assertTrue(correlations.any { it.category == CorrelationCategory.CARB_SCALE_SHIFT })
    }
}
