package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.feature.food.presentation.components.deriveDefaultDishName
import com.yusufteker.healthtrack.feature.food.presentation.components.mergeFoodItemsIntoSingleDish
import com.yusufteker.healthtrack.feature.workout.presentation.components.WorkoutAutocompleteSource
import com.yusufteker.healthtrack.feature.workout.presentation.components.applyWorkoutAutocompleteSelection
import com.yusufteker.healthtrack.feature.workout.presentation.components.buildWorkoutAutocompleteSuggestions
import com.yusufteker.healthtrack.feature.workout.presentation.components.stripWorkoutDuration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkoutAutocompleteAndDishMergeTest {

    @Test
    fun workoutAutocompleteStripsDurationAndReturnsHistoryFirst() {
        assertEquals("Eliptik bisiklet", stripWorkoutDuration("35 dk Eliptik bisiklet"))
        assertEquals("Eliptik bisiklet", stripWorkoutDuration("Eliptik bisiklet 45 dk"))

        val past = listOf(
            WorkoutLog(
                id = "w1",
                userId = 1,
                date = "2026-12-05",
                rawText = "35 dk eliptik bisiklet",
                caloriesBurned = 310,
                durationMinutes = 35,
                updatedAt = 100L
            )
        )

        val suggestions = buildWorkoutAutocompleteSuggestions(
            query = "el",
            allWorkouts = past,
            language = AppLanguage.TR
        )

        assertTrue(suggestions.isNotEmpty())
        val top = suggestions.first()
        assertEquals(WorkoutAutocompleteSource.HISTORY, top.source)
        assertEquals(35, top.lastDurationMinutes)
        assertEquals(310, top.lastCaloriesBurned)
        assertEquals("Eliptik bisiklet ", applyWorkoutAutocompleteSelection("el", top.activityName, AppLanguage.TR))
        assertEquals("40 dk Eliptik bisiklet", applyWorkoutAutocompleteSelection("40 el", top.activityName, AppLanguage.TR))
    }

    @Test
    fun mergeFoodItemsCombinesMacrosAndMicronutrientsIntoSingleDish() {
        val items = listOf(
            FoodItem(
                name = "Tavuk Göğsü",
                formattedPortion = "150g",
                calories = 240,
                proteinG = 45.0,
                carbsG = 0.0,
                fatG = 5.0,
                fiberG = 0.0,
                micronutrients = listOf(Micronutrient("Demir", 1.2, "mg")),
                mealSlot = MealSlotType.DINNER
            ),
            FoodItem(
                name = "Kültür Mantarı",
                formattedPortion = "100g",
                calories = 25,
                proteinG = 3.0,
                carbsG = 3.5,
                fatG = 0.3,
                fiberG = 1.5,
                micronutrients = listOf(Micronutrient("Demir", 0.5, "mg"))
            ),
            FoodItem(
                name = "Krema",
                formattedPortion = "50ml",
                calories = 145,
                proteinG = 1.2,
                carbsG = 1.5,
                fatG = 15.0,
                fiberG = 0.0
            )
        )

        val dishName = deriveDefaultDishName("Mantarlı Kremalı Tavuk", items, AppLanguage.TR)
        assertEquals("Mantarlı Kremalı Tavuk", dishName)

        val merged = mergeFoodItemsIntoSingleDish(dishName, items, AppLanguage.TR)
        assertEquals("Mantarlı Kremalı Tavuk", merged.name)
        assertEquals(410, merged.calories)
        assertEquals(49.2, merged.proteinG, 0.01)
        assertEquals(5.0, merged.carbsG, 0.01)
        assertEquals(20.3, merged.fatG, 0.01)
        assertEquals(1.5, merged.fiberG, 0.01)
        assertEquals(MealSlotType.DINNER, merged.mealSlot)
        assertEquals(1, merged.micronutrients.size)
        assertEquals(1.7, merged.micronutrients.first().amount, 0.01)
        assertTrue(merged.formattedPortion.startsWith("300g"))
    }
}
