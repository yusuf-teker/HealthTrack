package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.IngredientIconCatalog
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.SwipeFoodCategoryCatalog
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag
import kotlin.math.abs
import kotlin.math.roundToInt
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
        val validSwipeCategories = SwipeFoodCategoryCatalog.all.map { it.id }.toSet()
        assertEquals(151, recipes.size, "Expected 151 curated recipes, found ${recipes.size}")
        assertEquals(recipes.size, recipes.map { it.id }.distinct().size, "Recipe IDs must be unique")

        recipes.forEach { recipe ->
            assertTrue(recipe.ingredients.isNotEmpty(), "Recipe ${recipe.id} must have ingredients")
            assertTrue(recipe.stepsTr.isNotEmpty(), "Recipe ${recipe.id} must have TR steps")
            assertTrue(recipe.stepsEn.isNotEmpty(), "Recipe ${recipe.id} must have EN steps")
            assertEquals(
                "recipes/${recipe.id}.webp",
                recipe.imagePath,
                "Recipe ${recipe.id} imagePath mismatch"
            )
            assertTrue(
                recipe.swipeCategoryId in validSwipeCategories,
                "Recipe ${recipe.id} has unknown swipeCategoryId=${recipe.swipeCategoryId}"
            )
            recipe.ingredients.forEach { ing ->
                assertTrue(
                    ing.iconKey in IngredientIconCatalog.items,
                    "Recipe ${recipe.id} ingredient ${ing.canonicalId} has invalid iconKey=${ing.iconKey}"
                )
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

    @Test
    fun consecutivePlansWithSamePreferencesProduceDifferentMenusAndStayCompliant() {
        val baseRequest = WeeklyPlanRequest(
            userId = 77,
            weekAnchorDateIso = "2026-12-07",
            servingsCount = 1,
            selectedSlots = listOf(
                MealSlotType.BREAKFAST,
                MealSlotType.LUNCH,
                MealSlotType.DINNER,
                MealSlotType.SNACK
            ),
            fitnessGoal = FitnessGoal.LOSE_WEIGHT,
            dailyCalorieTarget = 1900,
            dailyProteinTargetG = 110.0,
            selectedStyles = setOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            likedCategoryIds = setOf("chicken", "salads_bowls", "eggs_breakfast"),
            dislikedCategoryIds = setOf("red_meat"),
            excludedIngredients = setOf("fish", "nuts"),
            selectedAppliances = setOf(KitchenAppliance.STOVETOP, KitchenAppliance.OVEN, KitchenAppliance.AIRFRYER),
            seedOffset = 101
        )

        val plan1 = WeeklyMealPlanGenerator.generate(baseRequest)
        val plan1Ids = plan1.days.flatMap { it.meals }.map { it.recipeId }.toSet()

        val plan2 = WeeklyMealPlanGenerator.generate(
            baseRequest.copy(
                seedOffset = 202,
                previousPlanRecipeIds = plan1Ids
            )
        )
        val plan1Slots = plan1.days.flatMap { d -> d.meals.map { d.dayIndex to (it.slot to it.recipeId) } }
        val plan2Slots = plan2.days.flatMap { d -> d.meals.map { d.dayIndex to (it.slot to it.recipeId) } }
        val differingMeals = plan1Slots.zip(plan2Slots).count { (a, b) -> a.second.second != b.second.second }

        assertTrue(
            differingMeals >= 12,
            "Expected at least 12 of 28 meals to differ between consecutive plans, got $differingMeals"
        )

        listOf(plan1, plan2).forEach { plan ->
            plan.days.forEach { day ->
                val dayCalories = day.meals.sumOf { slot ->
                    val r = CuratedRecipeCatalog.getById(slot.recipeId)!!
                    assertTrue(
                        WeeklyMealPlanGenerator.isRecipeAllergenSafe(r, baseRequest.excludedIngredients),
                        "Recipe ${r.id} violated allergen exclusion"
                    )
                    assertTrue(
                        r.requiredAppliances.all { it in baseRequest.selectedAppliances },
                        "Recipe ${r.id} requires unavailable appliance"
                    )
                    assertFalse(
                        r.swipeCategoryId in baseRequest.dislikedCategoryIds,
                        "Recipe ${r.id} violated disliked swipe category"
                    )
                    (r.caloriesPerServing * slot.portionMultiplier).roundToInt()
                }
                val diffRatio = abs(dayCalories - baseRequest.dailyCalorieTarget).toDouble() / baseRequest.dailyCalorieTarget
                assertTrue(
                    diffRatio <= 0.12,
                    "Day ${day.dayIndex} calories $dayCalories deviated >12% from ${baseRequest.dailyCalorieTarget}"
                )
            }
        }
    }

    @Test
    fun vegetarianFilterEnforcedAndCalorieBudgetHeld() {
        val request = WeeklyPlanRequest(
            userId = 88,
            weekAnchorDateIso = "2026-12-07",
            servingsCount = 1,
            selectedSlots = listOf(
                MealSlotType.BREAKFAST,
                MealSlotType.LUNCH,
                MealSlotType.DINNER,
                MealSlotType.SNACK
            ),
            fitnessGoal = FitnessGoal.MAINTAIN,
            dailyCalorieTarget = 1800,
            dailyProteinTargetG = 85.0,
            selectedStyles = setOf(WeeklyStyleTag.VEGETARIAN),
            excludedIngredients = setOf("mushroom"),
            selectedAppliances = setOf(KitchenAppliance.STOVETOP, KitchenAppliance.OVEN, KitchenAppliance.TOASTER),
            seedOffset = 303
        )

        val plan = WeeklyMealPlanGenerator.generate(request)
        plan.days.forEach { day ->
            val dayCalories = day.meals.sumOf { slot ->
                val r = CuratedRecipeCatalog.getById(slot.recipeId)!!
                assertTrue(WeeklyStyleTag.VEGETARIAN in r.styleTags, "Non-vegetarian recipe ${r.id} picked!")
                assertTrue(WeeklyMealPlanGenerator.isRecipeAllergenSafe(r, request.excludedIngredients))
                assertTrue(r.requiredAppliances.all { it in request.selectedAppliances })
                (r.caloriesPerServing * slot.portionMultiplier).roundToInt()
            }
            val diffRatio = abs(dayCalories - request.dailyCalorieTarget).toDouble() / request.dailyCalorieTarget
            assertTrue(
                diffRatio <= 0.12,
                "Vegetarian day ${day.dayIndex} calories $dayCalories deviated >12% from ${request.dailyCalorieTarget}"
            )
        }
    }

    @Test
    fun consecutiveSwapsAvoidRecentlyRejectedAndRescalePortions() {
        val request = WeeklyPlanRequest(
            userId = 19,
            weekAnchorDateIso = "2026-12-07",
            servingsCount = 1,
            selectedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH, MealSlotType.DINNER, MealSlotType.SNACK),
            dailyCalorieTarget = 2200,
            dailyProteinTargetG = 130.0,
            excludedIngredients = setOf("fish"),
            selectedAppliances = setOf(KitchenAppliance.STOVETOP, KitchenAppliance.OVEN, KitchenAppliance.AIRFRYER),
            seedOffset = 11
        )
        val plan = WeeklyMealPlanGenerator.generate(request)
        val initialDinner = plan.days.first().meals.first { it.slot == MealSlotType.DINNER }

        val rejected = mutableSetOf(initialDinner.recipeId)
        val pickedIds = mutableListOf(initialDinner.recipeId)
        var currentId = initialDinner.recipeId

        repeat(3) { step ->
            val swap = WeeklyMealPlanGenerator.suggestSwapRecipe(
                plan = plan,
                dayIndex = 0,
                slot = MealSlotType.DINNER,
                currentRecipeId = currentId,
                excludedIngredients = request.excludedIngredients,
                likedCategoryIds = emptySet(),
                dislikedCategoryIds = emptySet(),
                selectedStyles = emptySet(),
                recentlyRejectedIds = rejected,
                seed = 500 + step
            )
            assertNotNull(swap)
            assertFalse(swap.id in rejected, "Swap bounced back to rejected recipe ${swap.id}")
            assertTrue(WeeklyMealPlanGenerator.isRecipeAllergenSafe(swap, request.excludedIngredients))
            val scaledMultiplier = WeeklyMealPlanGenerator.computeSlotPortionMultiplier(
                plan = plan,
                slot = MealSlotType.DINNER,
                recipeCalories = swap.caloriesPerServing
            )
            assertTrue(scaledMultiplier in listOf(0.5, 0.75, 1.0, 1.25, 1.5, 1.75, 2.0))
            rejected.add(swap.id)
            pickedIds.add(swap.id)
            currentId = swap.id
        }
        assertEquals(4, pickedIds.distinct().size)
    }
}
