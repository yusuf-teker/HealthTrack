package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.IngredientIconCatalog
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WeeklyMealPlannerEngineTest {

    @Test
    fun catalogHasValidRecipesAndUniqueIds() {
        val recipes = CuratedRecipeCatalog.allRecipes
        assertTrue(recipes.size >= 50, "Expected at least 50 curated recipes, found ${recipes.size}")
        assertEquals(recipes.size, recipes.map { it.id }.distinct().size, "Recipe IDs must be unique")

        recipes.forEach { recipe ->
            assertTrue(recipe.ingredients.isNotEmpty(), "Recipe ${recipe.id} must have ingredients")
            assertTrue(recipe.stepsTr.isNotEmpty(), "Recipe ${recipe.id} must have TR steps")
            assertTrue(recipe.stepsEn.isNotEmpty(), "Recipe ${recipe.id} must have EN steps")
            recipe.ingredients.forEach { ing ->
                val visual = IngredientIconCatalog.resolve(ing.iconKey, ing.aisle)
                assertTrue(visual.emoji.isNotBlank(), "Ingredient ${ing.canonicalId} must resolve a visual")
            }
        }
    }

    @Test
    fun generates28MealsForFourSlotsAndRespectsAllergensAndAppliances() {
        val request = WeeklyPlanRequest(
            userId = 42,
            weekAnchorDateIso = "2026-12-07",
            servingsCount = 2,
            selectedSlots = listOf(
                MealSlotType.BREAKFAST,
                MealSlotType.LUNCH,
                MealSlotType.DINNER,
                MealSlotType.SNACK
            ),
            fitnessGoal = FitnessGoal.LOSE_WEIGHT,
            dailyCalorieTarget = 1850,
            dailyProteinTargetG = 120.0,
            selectedStyles = setOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
            likedCategoryIds = setOf("chicken", "airfryer_crispy"),
            dislikedCategoryIds = setOf("red_meat"),
            excludedIngredients = setOf("fish", "mushroom"),
            selectedAppliances = setOf(KitchenAppliance.STOVETOP, KitchenAppliance.AIRFRYER)
        )

        val plan = WeeklyMealPlanGenerator.generate(request)

        assertEquals(7, plan.days.size)
        assertEquals(28, plan.totalPlannedMeals)
        assertEquals(2, plan.servingsCount)

        plan.days.forEach { day ->
            assertEquals(4, day.meals.size)
            day.meals.forEach { plannedMeal ->
                val recipe = CuratedRecipeCatalog.getById(plannedMeal.recipeId)
                assertNotNull(recipe)
                assertTrue(
                    WeeklyMealPlanGenerator.isRecipeAllergenSafe(recipe, request.excludedIngredients),
                    "Recipe ${recipe.id} violated allergen exclusion!"
                )
                assertTrue(
                    recipe.requiredAppliances.all { it in request.selectedAppliances },
                    "Recipe ${recipe.id} requires unavailable appliance: ${recipe.requiredAppliances}"
                )
            }
        }
    }

    @Test
    fun groceryAggregatorCombinesIngredientsAndScalesByServings() {
        val singlePlan = WeeklyMealPlanGenerator.generate(
            WeeklyPlanRequest(
                userId = 1,
                weekAnchorDateIso = "2026-12-07",
                servingsCount = 1,
                selectedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH, MealSlotType.DINNER)
            )
        )
        val triplePlan = singlePlan.copy(servingsCount = 3)

        val singleItems = WeeklyGroceryAggregator.aggregate(singlePlan, language = AppLanguage.TR)
        val tripleItems = WeeklyGroceryAggregator.aggregate(triplePlan, language = AppLanguage.TR)

        assertTrue(singleItems.isNotEmpty())
        val firstSingle = singleItems.first()
        val matchingTriple = tripleItems.firstOrNull { it.key == firstSingle.key }
        if (matchingTriple != null) {
            assertEquals(firstSingle.totalAmount * 3.0, matchingTriple.totalAmount, 0.01)
        }
        assertTrue(singleItems.all { it.usedOnDays.isNotEmpty() })
    }

    @Test
    fun swapSuggestsDifferentAllergenSafeRecipe() {
        val request = WeeklyPlanRequest(
            userId = 7,
            weekAnchorDateIso = "2026-12-07",
            servingsCount = 1,
            selectedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH, MealSlotType.DINNER),
            excludedIngredients = setOf("fish"),
            selectedAppliances = setOf(KitchenAppliance.STOVETOP, KitchenAppliance.OVEN, KitchenAppliance.AIRFRYER)
        )
        val plan = WeeklyMealPlanGenerator.generate(request)
        val lunchSlot = plan.days.first().meals.first { it.slot == MealSlotType.LUNCH }

        val swap = WeeklyMealPlanGenerator.suggestSwapRecipe(
            plan = plan,
            dayIndex = 0,
            slot = MealSlotType.LUNCH,
            currentRecipeId = lunchSlot.recipeId,
            excludedIngredients = request.excludedIngredients,
            likedCategoryIds = emptySet(),
            dislikedCategoryIds = emptySet(),
            selectedStyles = emptySet()
        )

        assertNotNull(swap)
        assertNotEquals(lunchSlot.recipeId, swap.id)
        assertTrue(WeeklyMealPlanGenerator.isRecipeAllergenSafe(swap, request.excludedIngredients))
        assertFalse("fish" in swap.allergenKeys)
    }

    @Test
    fun sundayPlanStartsTodayAndCoversNextSevenDaysForward() {
        // 2026-12-06 is a Sunday
        val plan = WeeklyMealPlanGenerator.generate(
            WeeklyPlanRequest(
                userId = 9,
                weekAnchorDateIso = "2026-12-06",
                servingsCount = 2,
                selectedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH, MealSlotType.DINNER)
            )
        )

        assertEquals("2026-12-06", plan.weekStartIso)
        assertEquals(
            listOf(
                "2026-12-06",
                "2026-12-07",
                "2026-12-08",
                "2026-12-09",
                "2026-12-10",
                "2026-12-11",
                "2026-12-12"
            ),
            plan.days.map { it.dateIso }
        )

        val grocery = WeeklyGroceryAggregator.aggregate(plan, language = AppLanguage.TR)
        // Verify day labels start with Sunday ("Paz"), never last Monday
        assertTrue(grocery.any { "Paz" in it.usedOnDays })
        // Verify olive_oil (used in both tsp and tbsp across recipes) merges into at most 1 row
        assertTrue(grocery.count { it.canonicalId == "olive_oil" } <= 1)
    }
}
