package com.yusufteker.healthtrack.core.sync

import com.russhwolf.settings.MapSettings
import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.data.IngredientSeasonStatus
import com.yusufteker.healthtrack.core.data.SeasonalProduceCatalog
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.IngredientIconCatalog
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.MeasurementUnit
import com.yusufteker.healthtrack.core.model.SwipeFoodCategoryCatalog
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag
import com.yusufteker.healthtrack.core.network.TokenStorage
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

    @Test
    fun groceryOwnedAmountsDeductRemainingAndOmitFullyOwnedFromShareText() {
        val basePlan = WeeklyMealPlanGenerator.generate(
            WeeklyPlanRequest(
                userId = 5,
                weekAnchorDateIso = "2026-12-07",
                servingsCount = 2,
                selectedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH, MealSlotType.DINNER)
            )
        )
        val initialItems = WeeklyGroceryAggregator.aggregate(basePlan, language = AppLanguage.TR)
        assertTrue(initialItems.size >= 3)

        val partialItem = initialItems[0]
        val fullItem = initialItems[1]
        val clampedItem = initialItems[2]

        val partialOwned = partialItem.totalAmount / 2.0
        val updatedPlan = basePlan.copy(
            ownedGroceryAmounts = mapOf(
                partialItem.key to partialOwned,
                fullItem.key to fullItem.totalAmount,
                clampedItem.key to (clampedItem.totalAmount + 999.0)
            )
        )

        val updatedItems = WeeklyGroceryAggregator.aggregate(updatedPlan, language = AppLanguage.TR)
        val partialResult = updatedItems.first { it.key == partialItem.key }
        val fullResult = updatedItems.first { it.key == fullItem.key }
        val clampedResult = updatedItems.first { it.key == clampedItem.key }

        assertEquals(partialOwned, partialResult.ownedAmount, 0.001)
        assertEquals(partialItem.totalAmount - partialOwned, partialResult.remainingAmount, 0.001)
        assertFalse(partialResult.isFullyOwned)
        assertFalse(partialResult.isReady)

        assertTrue(fullResult.isFullyOwned)
        assertTrue(fullResult.isReady)
        assertEquals(0.0, fullResult.remainingAmount, 0.001)

        assertEquals(clampedItem.totalAmount, clampedResult.ownedAmount, 0.001)
        assertTrue(clampedResult.isFullyOwned)

        val shareText = WeeklyGroceryAggregator.formatShareableText(updatedPlan, updatedItems, AppLanguage.TR)
        assertTrue(shareText.contains(partialResult.formattedRemainingAmount))
        assertFalse(shareText.contains("• ${fullResult.displayName} —"))
        assertFalse(shareText.contains("• ${clampedResult.displayName} —"))
    }

    @Test
    fun snapOwnedAmountSnapsToCleanStepsAndEnds() {
        assertEquals(3.0, WeeklyGroceryAggregator.snapOwnedAmount(3.12, 6.0, MeasurementUnit.PIECE), 0.001)
        assertEquals(0.0, WeeklyGroceryAggregator.snapOwnedAmount(0.2, 6.0, MeasurementUnit.PIECE), 0.001)
        assertEquals(6.0, WeeklyGroceryAggregator.snapOwnedAmount(5.8, 6.0, MeasurementUnit.PIECE), 0.001)
        assertEquals(250.0, WeeklyGroceryAggregator.snapOwnedAmount(242.0, 500.0, MeasurementUnit.G), 0.001)
        assertEquals(1.5, WeeklyGroceryAggregator.snapOwnedAmount(1.4, 3.0, MeasurementUnit.TBSP), 0.001)
    }

    @Test
    fun seasonalProduceCatalogCoversAll12MonthsWithBilingualData() {
        assertEquals(12, SeasonalProduceCatalog.currentMonthFromIso("2026-12-07"))
        assertEquals(1, SeasonalProduceCatalog.currentMonthFromIso("invalid"))

        for (month in 1..12) {
            val fruits = SeasonalProduceCatalog.fruitsForMonth(month)
            val veggies = SeasonalProduceCatalog.vegetablesForMonth(month)
            assertTrue(fruits.size >= 5, "Month $month should have >=5 fruits, found ${fruits.size}")
            assertTrue(veggies.size >= 6, "Month $month should have >=6 veggies, found ${veggies.size}")
        }

        SeasonalProduceCatalog.all.forEach { item ->
            assertTrue(item.nameTr.isNotBlank() && item.nameEn.isNotBlank())
            assertTrue(item.benefitTr.isNotBlank() && item.benefitEn.isNotBlank())
            assertTrue(item.months.isNotEmpty() && item.months.all { it in 1..12 })
        }
    }

    @Test
    fun ingredientSeasonStatusDistinguishesWinterSummerAndCanned() {
        assertEquals(IngredientSeasonStatus.IN_SEASON, SeasonalProduceCatalog.ingredientSeasonStatus("broccoli", 12))
        assertEquals(IngredientSeasonStatus.OUT_OF_SEASON, SeasonalProduceCatalog.ingredientSeasonStatus("broccoli", 7))
        assertEquals(IngredientSeasonStatus.IN_SEASON, SeasonalProduceCatalog.ingredientSeasonStatus("strawberry", 7))
        assertEquals(IngredientSeasonStatus.OUT_OF_SEASON, SeasonalProduceCatalog.ingredientSeasonStatus("strawberry", 12))
        assertEquals(IngredientSeasonStatus.IN_SEASON, SeasonalProduceCatalog.ingredientSeasonStatus("eggplant", 7))
        assertEquals(IngredientSeasonStatus.OUT_OF_SEASON, SeasonalProduceCatalog.ingredientSeasonStatus("eggplant", 12))
        assertEquals(
            IngredientSeasonStatus.YEAR_ROUND,
            SeasonalProduceCatalog.ingredientSeasonStatus("tomato", 12, "Doğranmış Domates (Konserve)")
        )
    }

    @Test
    fun preferSeasonalProduceBoostsInSeasonRecipesWhileKeepingConstraints() {
        val baseRequest = WeeklyPlanRequest(
            userId = 64,
            weekAnchorDateIso = "2026-12-07",
            servingsCount = 2,
            selectedSlots = listOf(
                MealSlotType.BREAKFAST,
                MealSlotType.LUNCH,
                MealSlotType.DINNER,
                MealSlotType.SNACK
            ),
            fitnessGoal = FitnessGoal.MAINTAIN,
            dailyCalorieTarget = 1950,
            dailyProteinTargetG = 110.0,
            excludedIngredients = setOf("fish"),
            selectedAppliances = setOf(KitchenAppliance.STOVETOP, KitchenAppliance.OVEN, KitchenAppliance.AIRFRYER),
            seedOffset = 42,
            preferSeasonalProduce = false
        )

        val standardPlan = WeeklyMealPlanGenerator.generate(baseRequest)
        val seasonalPlan = WeeklyMealPlanGenerator.generate(baseRequest.copy(preferSeasonalProduce = true))

        assertFalse(standardPlan.preferSeasonalProduce)
        assertTrue(seasonalPlan.preferSeasonalProduce)

        fun totalSeasonalScore(plan: com.yusufteker.healthtrack.core.model.WeeklyMealPlan): Double =
            plan.days.flatMap { it.meals }.sumOf { slot ->
                val recipe = CuratedRecipeCatalog.getById(slot.recipeId)!!
                SeasonalProduceCatalog.scoreRecipeSeasonality(recipe, 12)
            }

        assertTrue(
            totalSeasonalScore(seasonalPlan) > totalSeasonalScore(standardPlan),
            "Expected seasonal plan score (${totalSeasonalScore(seasonalPlan)}) > standard plan score (${totalSeasonalScore(standardPlan)})"
        )

        seasonalPlan.days.forEach { day ->
            day.meals.forEach { slot ->
                val recipe = CuratedRecipeCatalog.getById(slot.recipeId)!!
                assertTrue(WeeklyMealPlanGenerator.isRecipeAllergenSafe(recipe, baseRequest.excludedIngredients))
                assertTrue(recipe.requiredAppliances.all { it in baseRequest.selectedAppliances })
            }
        }
    }

    @Test
    fun freeUserGetsOnePlanAndOneSwapPerWeekAndResetsNextMonday() {
        val storage = TokenStorage(MapSettings())
        storage.saveSession(
            userId = 101,
            name = "Test",
            username = "test",
            accessToken = "tok",
            refreshToken = "ref",
            isPremium = false
        )

        val mondayQuota = storage.nutrition.getMealPlannerWeeklyQuota(userId = 101, todayIso = "2026-12-07")
        assertFalse(mondayQuota.isPremium)
        assertEquals("2026-12-07", mondayQuota.weekStartMondayIso)
        assertEquals("2026-12-14", mondayQuota.nextResetDateIso)
        assertEquals(1, mondayQuota.plansRemaining)
        assertEquals(1, mondayQuota.swapsRemaining)
        assertTrue(mondayQuota.canCreateNewPlan)
        assertTrue(mondayQuota.canSwapMeal)

        val afterPlan = storage.nutrition.recordMealPlannerPlanGeneration(userId = 101, todayIso = "2026-12-09")
        assertEquals(0, afterPlan.plansRemaining)
        assertEquals(1, afterPlan.swapsRemaining)
        assertFalse(afterPlan.canCreateNewPlan)
        assertTrue(afterPlan.canSwapMeal)

        val afterSwap = storage.nutrition.recordMealPlannerSwap(userId = 101, todayIso = "2026-12-11")
        assertEquals(0, afterSwap.plansRemaining)
        assertEquals(0, afterSwap.swapsRemaining)
        assertFalse(afterSwap.canCreateNewPlan)
        assertFalse(afterSwap.canSwapMeal)

        val nextMondayQuota = storage.nutrition.getMealPlannerWeeklyQuota(userId = 101, todayIso = "2026-12-14")
        assertEquals("2026-12-14", nextMondayQuota.weekStartMondayIso)
        assertEquals("2026-12-21", nextMondayQuota.nextResetDateIso)
        assertEquals(1, nextMondayQuota.plansRemaining)
        assertEquals(1, nextMondayQuota.swapsRemaining)
        assertTrue(nextMondayQuota.canCreateNewPlan)
        assertTrue(nextMondayQuota.canSwapMeal)
    }

    @Test
    fun existingPlanInCurrentWeekCountsTowardPlanQuotaButPreviousWeekDoesNot() {
        val storage = TokenStorage(MapSettings())
        storage.saveSession(
            userId = 202,
            name = "Existing",
            username = "existing",
            accessToken = "tok",
            refreshToken = "ref",
            isPremium = false
        )

        val sameWeekQuota = storage.nutrition.getMealPlannerWeeklyQuota(
            userId = 202,
            todayIso = "2026-12-10",
            existingPlanWeekStartIso = "2026-12-08"
        )
        assertFalse(sameWeekQuota.canCreateNewPlan)
        assertEquals(0, sameWeekQuota.plansRemaining)
        assertTrue(sameWeekQuota.canSwapMeal)

        val prevWeekQuota = storage.nutrition.getMealPlannerWeeklyQuota(
            userId = 202,
            todayIso = "2026-12-10",
            existingPlanWeekStartIso = "2026-12-05"
        )
        assertTrue(prevWeekQuota.canCreateNewPlan)
        assertEquals(1, prevWeekQuota.plansRemaining)
        assertTrue(prevWeekQuota.canSwapMeal)
    }

    @Test
    fun premiumUserHasUnlimitedPlansAndSwaps() {
        val storage = TokenStorage(MapSettings())
        storage.saveSession(
            userId = 303,
            name = "Pro",
            username = "pro",
            accessToken = "tok",
            refreshToken = "ref",
            isPremium = true
        )

        repeat(3) {
            storage.nutrition.recordMealPlannerPlanGeneration(userId = 303, todayIso = "2026-12-07")
            storage.nutrition.recordMealPlannerSwap(userId = 303, todayIso = "2026-12-07")
        }

        val quota = storage.nutrition.getMealPlannerWeeklyQuota(userId = 303, todayIso = "2026-12-07")
        assertTrue(quota.isPremium)
        assertTrue(quota.canCreateNewPlan)
        assertTrue(quota.canSwapMeal)
    }

    @Test
    fun guestUpgradePreservesWeeklyMealPlannerQuotaUsage() {
        val storage = TokenStorage(MapSettings())
        storage.startGuestSession("Misafir")
        storage.nutrition.recordMealPlannerPlanGeneration(userId = UserSession.GUEST_USER_ID)
        storage.nutrition.recordMealPlannerSwap(userId = UserSession.GUEST_USER_ID)

        storage.saveSession(
            userId = 404,
            name = "Yusuf",
            username = "yusuf",
            accessToken = "tok",
            refreshToken = "ref",
            isPremium = false,
            preserveGuestPreferences = true
        )

        val upgradedQuota = storage.nutrition.getMealPlannerWeeklyQuota(userId = 404)
        assertFalse(upgradedQuota.canCreateNewPlan)
        assertFalse(upgradedQuota.canSwapMeal)
        assertEquals(0, upgradedQuota.plansRemaining)
        assertEquals(0, upgradedQuota.swapsRemaining)
    }

    @Test
    fun ingredientIconCatalogResolvesPhotoScanIngredientsToDedicatedR2Visuals() {
        val expectedMappings = listOf(
            "Hamburger Ekmeği" to "ing_burger_bun",
            "Brioche Burger Bun" to "ing_burger_bun",
            "Dana Burger Köftesi" to "ing_patty",
            "Izgara Köfte" to "ing_patty",
            "Bacon" to "ing_bacon",
            "Dana Pastırma" to "ing_bacon",
            "Patates Kızartması" to "ing_fries",
            "Kornişon Turşu" to "ing_pickle",
            "Krema" to "ing_cream",
            "Cheddar Peyniri" to "ing_cheese",
            "Tam Buğday Ekmeği" to "ing_bread",
            "Americano Kahve" to "ing_coffee",
            "Türk Çayı" to "ing_tea",
            "Mercimek Çorbası" to "ing_soup",
            "Çikolatalı Kek" to "ing_dessert",
            "Limonata" to "ing_drink"
        )

        expectedMappings.forEach { (name, expectedKey) ->
            val resolved = IngredientIconCatalog.resolveByName(name)
            assertEquals(expectedKey, resolved.iconKey, "Expected '$name' to resolve to $expectedKey")
            assertEquals("ingredients/$expectedKey.webp", resolved.r2RelativePath)
        }
    }
}
