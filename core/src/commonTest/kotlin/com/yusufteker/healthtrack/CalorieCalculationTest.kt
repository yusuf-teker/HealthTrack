package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.calculateProteinTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.yusufteker.healthtrack.core.model.calculateCalorieTarget

class CalorieCalculationTest {

    @Test
    fun testFoodTotalCaloriesCalculation() {
        val items = listOf(
            FoodItem(id = "1", name = "Süt", formattedPortion = "50 ml", calories = 25, proteinG = 1.6, carbsG = 2.4, fatG = 0.8),
            FoodItem(id = "2", name = "Yumurta", formattedPortion = "2 Adet", calories = 140, proteinG = 12.0, carbsG = 1.0, fatG = 10.0),
            FoodItem(id = "3", name = "Ekmek", formattedPortion = "1 Dilim", calories = 70, proteinG = 2.5, carbsG = 14.0, fatG = 0.5)
        )

        val totalCalories = items.sumOf { it.calories }
        val totalProtein = items.sumOf { it.proteinG }
        val totalCarbs = items.sumOf { it.carbsG }
        val totalFat = items.sumOf { it.fatG }

        val foodLog = FoodLog(
            id = "test_food_1",
            userId = 1,
            date = "2026-11-04",
            rawText = "sabah 50ml süt, 2 yumurta, 1 dilim ekmek",
            totalCalories = totalCalories,
            items = items
        )

        assertEquals(235, foodLog.totalCalories)
        assertEquals(16.1, totalProtein, 0.01)
        assertEquals(17.4, totalCarbs, 0.01)
        assertEquals(11.3, totalFat, 0.01)
    }

    @Test
    fun testNetCalorieCalculation() {
        val consumedCalories = 1850
        val burnedWorkoutCalories = 450

        val netCalories = consumedCalories - burnedWorkoutCalories
        assertEquals(1400, netCalories)

        val dailyTarget = 2000
        val remainingToTarget = dailyTarget - netCalories
        assertEquals(600, remainingToTarget)
    }

    @Test
    fun testDynamicProteinTargetByFitnessGoalAndWeight() {
        // User is 90 kg and wants to build muscle (kaslanma: 1.4x body weight)
        val muscleProtein = calculateProteinTarget(90.0, FitnessGoal.BUILD_MUSCLE)
        assertEquals(126.0, muscleProtein, 0.01)

        // User is 80 kg and wants to maintain (sabit kalma: 1.0x body weight - at least equal to body weight)
        val maintainProtein = calculateProteinTarget(80.0, FitnessGoal.MAINTAIN)
        assertEquals(80.0, maintainProtein, 0.01)

        // User is 80 kg and wants to lose weight (kilo verme: 1.2x body weight to preserve muscle in deficit)
        val loseWeightProtein = calculateProteinTarget(80.0, FitnessGoal.LOSE_WEIGHT)
        assertEquals(96.0, loseWeightProtein, 0.01)

        // User is 80 kg and wants body recomposition (yağ yak & kas yap: 1.6x body weight)
        val recompProtein = calculateProteinTarget(80.0, FitnessGoal.BODY_RECOMP)
        assertEquals(128.0, recompProtein, 0.01)

        // Dynamic change on another day when weight is 89.5 kg
        val dynamicMuscleProtein = calculateProteinTarget(89.5, FitnessGoal.BUILD_MUSCLE)
        assertEquals(125.3, dynamicMuscleProtein, 0.01)
    }

    @Test
    fun testCalorieTargetChangesWithFitnessGoal() {
        // 80kg, 180cm, 30y male: BMR = 800 + 1125 - 150 + 5 = 1780; sedentary baseline TDEE = 1780 * 1.2 = 2136
        val maintain = calculateCalorieTarget(80.0, 180.0, 30, "MALE", FitnessGoal.MAINTAIN)
        val lose = calculateCalorieTarget(80.0, 180.0, 30, "MALE", FitnessGoal.LOSE_WEIGHT)
        val recomp = calculateCalorieTarget(80.0, 180.0, 30, "MALE", FitnessGoal.BODY_RECOMP)
        val gain = calculateCalorieTarget(80.0, 180.0, 30, "MALE", FitnessGoal.BUILD_MUSCLE)
        assertEquals(2150, maintain)
        assertEquals(1750, lose)
        assertEquals(1950, recomp)
        assertEquals(2450, gain)
        assertTrue(lose < recomp && recomp < maintain && maintain < gain)
    }

    @Test
    fun testHundredKgWithBodyFatUsesKatchMcArdleAndSedentaryBaseline() {
        // 100kg, 30% body fat -> 70kg LBM -> Katch-McArdle BMR = 370 + 21.6 * 70 = 1882
        // Sedentary baseline TDEE = 1882 * 1.2 = 2258.4 -> rounded to 2250
        val maintainWithBodyFat = calculateCalorieTarget(
            weightKg = 100.0,
            heightCm = 178.0,
            age = 30,
            gender = "MALE",
            goal = FitnessGoal.MAINTAIN,
            bodyFatPercent = 30.0
        )
        assertEquals(2250, maintainWithBodyFat)

        // Higher body fat (35% -> 65kg LBM -> BMR = 1774 -> 2128.8 -> 2150) should be lower
        val maintainHigherFat = calculateCalorieTarget(
            weightKg = 100.0,
            heightCm = 178.0,
            age = 30,
            gender = "MALE",
            goal = FitnessGoal.MAINTAIN,
            bodyFatPercent = 35.0
        )
        assertEquals(2150, maintainHigherFat)
    }

    @Test
    fun testBodyFatPersonalizesCalorieAndProteinTargetsAtSameWeight() {
        // Two 90 kg males: lean athlete (14% fat) vs higher body fat (32% fat)
        val leanCal = calculateCalorieTarget(90.0, 180.0, 30, "MALE", FitnessGoal.BODY_RECOMP, bodyFatPercent = 14.0)
        val highFatCal = calculateCalorieTarget(90.0, 180.0, 30, "MALE", FitnessGoal.BODY_RECOMP, bodyFatPercent = 32.0)
        assertTrue(leanCal > highFatCal, "Leaner 90kg user ($leanCal) should have higher target than 32% fat user ($highFatCal)")

        val leanProtein = calculateProteinTarget(90.0, FitnessGoal.BODY_RECOMP, bodyFatPercent = 14.0)
        val highFatProtein = calculateProteinTarget(90.0, FitnessGoal.BODY_RECOMP, bodyFatPercent = 32.0)
        assertTrue(leanProtein > highFatProtein, "Leaner 90kg user ($leanProtein g) should need more LBM-based protein than 32% fat user ($highFatProtein g)")
    }
}
