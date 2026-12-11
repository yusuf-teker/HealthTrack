package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.IngredientIconCatalog
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.network.FoodAiResultDto
import com.yusufteker.healthtrack.feature.food.presentation.components.DEFAULT_PORTION_SCALE_PRESETS
import com.yusufteker.healthtrack.feature.food.presentation.components.deriveDefaultDishName
import com.yusufteker.healthtrack.feature.food.presentation.components.deriveDishTitle
import com.yusufteker.healthtrack.feature.food.presentation.components.mergeFoodItemsIntoSingleDish
import com.yusufteker.healthtrack.feature.food.presentation.components.parsePortionSpec
import com.yusufteker.healthtrack.feature.food.presentation.components.scaleFoodItemByAmount
import com.yusufteker.healthtrack.feature.food.presentation.components.scalePortionAmountText
import com.yusufteker.healthtrack.feature.food.presentation.components.smartPortionStep
import com.yusufteker.healthtrack.feature.food.presentation.components.stepPortionAmount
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

    @Test
    fun mealPhotoIngredientStepperScalesIndividualAndTotalCaloriesAccurately() {
        val cream = FoodItem(
            name = "Krema",
            formattedPortion = "50g",
            calories = 170,
            proteinG = 1.2,
            carbsG = 1.8,
            fatG = 17.5
        )
        val mushroom = FoodItem(
            name = "Mantar",
            formattedPortion = "100g",
            calories = 22,
            proteinG = 3.1,
            carbsG = 3.3,
            fatG = 0.3
        )
        val chicken = FoodItem(
            name = "Tavuk Göğsü",
            formattedPortion = "75g",
            calories = 124,
            proteinG = 23.2,
            carbsG = 0.0,
            fatG = 2.7
        )
        val aiResult = FoodAiResultDto(
            dishName = "Kremalı Mantarlı Tavuk",
            summary = "Protein ve sağlıklı yağ dengesi yüksek bir öğün.",
            totalCalories = 316,
            items = listOf(cream, mushroom, chicken)
        )

        assertEquals(
            "Kremalı Mantarlı Tavuk",
            deriveDishTitle(aiResult, aiResult.items, AppLanguage.TR)
        )

        // Step cream down from 50g -> 40g (-10g step)
        val creamSpec = parsePortionSpec(cream.formattedPortion)
        assertEquals(10.0, smartPortionStep(50.0, creamSpec))
        val reducedCreamText = stepPortionAmount("50", creamSpec, direction = -1)
        assertEquals("40", reducedCreamText)
        val scaledCream = scaleFoodItemByAmount(cream, creamSpec, 40.0)
        assertEquals("40g", scaledCream.formattedPortion)
        assertEquals(136, scaledCream.calories)
        assertEquals(14.0, scaledCream.fatG, 0.05)

        // Step chicken up from 75g -> 85g (+10g step)
        val chickenSpec = parsePortionSpec(chicken.formattedPortion)
        val increasedChickenText = stepPortionAmount("75", chickenSpec, direction = +1)
        assertEquals("85", increasedChickenText)
        val scaledChicken = scaleFoodItemByAmount(chicken, chickenSpec, 85.0)
        assertEquals("85g", scaledChicken.formattedPortion)
        assertEquals(141, scaledChicken.calories)

        // Total dish calories reflect live ingredient edits (136 + 22 + 141 = 299)
        val merged = mergeFoodItemsIntoSingleDish(
            dishName = deriveDishTitle(aiResult, aiResult.items, AppLanguage.TR),
            items = listOf(scaledCream, mushroom, scaledChicken),
            language = AppLanguage.TR
        )
        assertEquals("Kremalı Mantarlı Tavuk", merged.name)
        assertEquals(299, merged.calories)
        assertTrue(merged.formattedPortion.startsWith("225g"))
    }

    @Test
    fun ingredientCatalogResolvesPhotoIngredientsToExpectedVisuals() {
        val bun = IngredientIconCatalog.resolveByName("Hamburger Ekmeği")
        assertEquals("ing_burger_bun", bun.iconKey)
        assertEquals("ingredients/ing_burger_bun.webp", bun.r2RelativePath)

        val patty = IngredientIconCatalog.resolveByName("Dana Burger Köftesi")
        assertEquals("ing_patty", patty.iconKey)
        assertEquals("ingredients/ing_patty.webp", patty.r2RelativePath)

        val bacon = IngredientIconCatalog.resolveByName("Çıtır Bacon")
        assertEquals("ing_bacon", bacon.iconKey)
        assertEquals("🥓", bacon.emoji)
        assertEquals("ingredients/ing_bacon.webp", bacon.r2RelativePath)

        val cheddar = IngredientIconCatalog.resolveByName("Cheddar Peyniri")
        assertEquals("ing_cheese", cheddar.iconKey)

        val fries = IngredientIconCatalog.resolveByName("Patates Kızartması")
        assertEquals("ing_fries", fries.iconKey)
        assertEquals("🍟", fries.emoji)
        assertEquals("ingredients/ing_fries.webp", fries.r2RelativePath)

        val oliveOil = IngredientIconCatalog.resolveByName("Zeytinyağı")
        assertEquals("ing_olive_oil", oliveOil.iconKey)

        val blackPepper = IngredientIconCatalog.resolveByName("Karabiber")
        assertEquals("ing_spice", blackPepper.iconKey)

        // Turkish dishes, mezzes, and adjectival modifier precedence
        assertEquals("ing_cacik", IngredientIconCatalog.resolveByName("Cacık").iconKey)
        assertEquals("ing_tarator", IngredientIconCatalog.resolveByName("Havuç Tarator").iconKey)
        assertEquals("ing_tarator", IngredientIconCatalog.resolveByName("Yoğurtlu Havuç").iconKey)
        assertEquals("ing_carrot", IngredientIconCatalog.resolveByName("Havuç").iconKey)
        assertEquals("ing_carrot", IngredientIconCatalog.resolveByName("Rendelenmiş Havuç Salatası").iconKey)
        assertEquals("ing_green_bean", IngredientIconCatalog.resolveByName("Zeytinyağlı Taze Fasulye").iconKey)
        assertEquals("ing_sarma", IngredientIconCatalog.resolveByName("Zeytinyağlı Yaprak Sarma").iconKey)
        assertEquals("ing_rice", IngredientIconCatalog.resolveByName("Tereyağlı Pirinç Pilavı").iconKey)
        assertEquals("ing_pasta", IngredientIconCatalog.resolveByName("Salçalı Makarna").iconKey)
        assertEquals("ing_yogurt", IngredientIconCatalog.resolveByName("Sarımsaklı Yoğurt").iconKey)
        assertEquals("ing_ayran", IngredientIconCatalog.resolveByName("Ayran").iconKey)
        assertEquals("ing_hummus", IngredientIconCatalog.resolveByName("Humus").iconKey)
        assertEquals("ing_salad", IngredientIconCatalog.resolveByName("Çoban Salata").iconKey)
        assertEquals("ing_grilled_chicken", IngredientIconCatalog.resolveByName("Izgara Tavuk Göğsü").iconKey)
        assertEquals("ing_kebab", IngredientIconCatalog.resolveByName("Et Döner").iconKey)
        assertEquals("ing_feta", IngredientIconCatalog.resolveByName("Beyaz Peynir").iconKey)
        assertEquals("ing_borek", IngredientIconCatalog.resolveByName("Su Böreği").iconKey)
        assertEquals("ing_pide", IngredientIconCatalog.resolveByName("Kaşarlı Pide").iconKey)
        assertEquals("ing_simit", IngredientIconCatalog.resolveByName("Simit").iconKey)
        assertEquals("ing_manti", IngredientIconCatalog.resolveByName("Kayseri Mantısı").iconKey)
        assertEquals("ing_artichoke", IngredientIconCatalog.resolveByName("Zeytinyağlı Enginar").iconKey)
        assertEquals("ing_pomegranate", IngredientIconCatalog.resolveByName("Nar").iconKey)
        assertEquals("ing_vinegar", IngredientIconCatalog.resolveByName("Nar Ekşisi").iconKey)
        assertEquals("ing_ketchup", IngredientIconCatalog.resolveByName("Ketçap").iconKey)
        assertEquals("ing_mayo", IngredientIconCatalog.resolveByName("Mayonez").iconKey)
        assertEquals("ing_pizza", IngredientIconCatalog.resolveByName("Margherita Pizza").iconKey)
        assertEquals("ing_burger", IngredientIconCatalog.resolveByName("Cheeseburger").iconKey)
        assertEquals("ing_ice_cream", IngredientIconCatalog.resolveByName("Dondurma").iconKey)

        // Every catalog entry must point to a real R2 WebP asset path
        assertTrue(IngredientIconCatalog.items.size >= 125)
        assertTrue(IngredientIconCatalog.items.values.all { it.r2RelativePath.startsWith("ingredients/") && it.r2RelativePath.endsWith(".webp") })
    }

    @Test
    fun portionScalePresetsScaleWeightsAndResetLosslessly() {
        val doughSpec = parsePortionSpec("200g")
        val cheeseSpec = parsePortionSpec("100g")
        val oliveOilSpec = parsePortionSpec("6g")
        val sliceSpec = parsePortionSpec("2 Dilim")

        val large = DEFAULT_PORTION_SCALE_PRESETS.first { it.id == "large" }
        val xl = DEFAULT_PORTION_SCALE_PRESETS.first { it.id == "xl" }
        val half = DEFAULT_PORTION_SCALE_PRESETS.first { it.id == "half" }
        val normal = DEFAULT_PORTION_SCALE_PRESETS.first { it.id == "normal" }

        assertEquals("270", scalePortionAmountText(doughSpec, large.factor))
        assertEquals("135", scalePortionAmountText(cheeseSpec, large.factor))
        assertEquals("8.1", scalePortionAmountText(oliveOilSpec, large.factor))
        assertEquals("2.7", scalePortionAmountText(sliceSpec, large.factor))

        assertEquals("350", scalePortionAmountText(doughSpec, xl.factor))
        assertEquals("100", scalePortionAmountText(doughSpec, half.factor))
        assertEquals("200", scalePortionAmountText(doughSpec, normal.factor))

        // Verify unparseable portion returns null safely
        val unknownSpec = parsePortionSpec("Bir tutam")
        assertEquals(null, scalePortionAmountText(unknownSpec, large.factor))
    }
}
