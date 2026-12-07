package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.data.SeasonalProduceCatalog
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealPreferencesCatalog
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.PlannedDay
import com.yusufteker.healthtrack.core.model.PlannedMealSlot
import com.yusufteker.healthtrack.core.model.WeeklyMealPlan
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.random.Random

data class WeeklyPlanRequest(
    val userId: Int,
    val weekAnchorDateIso: String = getTodayIso(),
    val servingsCount: Int = 1,
    val selectedSlots: List<MealSlotType> = listOf(
        MealSlotType.BREAKFAST,
        MealSlotType.LUNCH,
        MealSlotType.DINNER,
        MealSlotType.SNACK
    ),
    val fitnessGoal: FitnessGoal = FitnessGoal.MAINTAIN,
    val dailyCalorieTarget: Int = 2000,
    val dailyProteinTargetG: Double = 100.0,
    val selectedStyles: Set<WeeklyStyleTag> = emptySet(),
    val likedCategoryIds: Set<String> = emptySet(),
    val dislikedCategoryIds: Set<String> = emptySet(),
    val excludedIngredients: Set<String> = emptySet(),
    val selectedAppliances: Set<KitchenAppliance> = KitchenAppliance.defaultSelection,
    val catalog: List<MealRecipe> = CuratedRecipeCatalog.allRecipes,
    val seedOffset: Int = 0,
    val previousPlanRecipeIds: Set<String> = emptySet(),
    val preferSeasonalProduce: Boolean = false
)

/**
 * Rule-strict, offline-first 7-day meal plan generator.
 * Enforces allergen exclusion, kitchen appliance compatibility, dietary/swipe preferences,
 * dynamic daily calorie budgeting, 7-day variety, and weighted top-K selection to avoid stale repeats.
 */
object WeeklyMealPlanGenerator {

    private val practicalPortionSteps = listOf(0.5, 0.75, 1.0, 1.25, 1.5, 1.75, 2.0)

    private val defaultSlotCalorieShare = mapOf(
        MealSlotType.BREAKFAST to 0.25,
        MealSlotType.LUNCH to 0.33,
        MealSlotType.DINNER to 0.30,
        MealSlotType.SNACK to 0.12
    )

    private val slotOrder = listOf(
        MealSlotType.BREAKFAST,
        MealSlotType.LUNCH,
        MealSlotType.DINNER,
        MealSlotType.SNACK
    )

    fun generate(request: WeeklyPlanRequest): WeeklyMealPlan {
        val orderedSlots = slotOrder.filter { it in request.selectedSlots }
            .ifEmpty { listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH, MealSlotType.DINNER) }

        val weekStartIso = request.weekAnchorDateIso
        val planMonth = SeasonalProduceCatalog.currentMonthFromIso(weekStartIso)
        val weekDates = List(7) { dayOffset -> shiftDateIso(weekStartIso, dayOffset) }

        val totalShare = orderedSlots.sumOf { defaultSlotCalorieShare[it] ?: 0.25 }.coerceAtLeast(0.01)
        val slotProteinTargets = orderedSlots.associateWith { slot ->
            val ratio = (defaultSlotCalorieShare[slot] ?: 0.25) / totalShare
            (request.dailyProteinTargetG * ratio).coerceAtLeast(8.0)
        }

        val effectiveSeed = (request.seedOffset.toLong() * 0x9E3779B9L) xor
            (request.userId.toLong() * 31L) xor
            request.weekAnchorDateIso.hashCode().toLong()
        val rng = Random(effectiveSeed)

        val usedRecipeCounts = mutableMapOf<String, Int>()
        val usedProduceIds = mutableSetOf<String>()
        val plannedDays = mutableListOf<PlannedDay>()

        for (dayIdx in 0 until 7) {
            val dateIso = weekDates.getOrElse(dayIdx) { weekStartIso }
            val dayMeals = mutableListOf<PlannedMealSlot>()
            val usedToday = mutableSetOf<String>()

            var remainingDailyCalories = request.dailyCalorieTarget
            var remainingShare = totalShare

            for (slot in orderedSlots) {
                val slotShare = defaultSlotCalorieShare[slot] ?: 0.25
                val dynamicTargetCal = (remainingDailyCalories * (slotShare / remainingShare.coerceAtLeast(0.01)))
                    .roundToInt()
                    .coerceAtLeast(150)
                val targetProt = slotProteinTargets[slot] ?: 25.0

                val candidates = filterCandidates(
                    catalog = request.catalog,
                    slot = slot,
                    excludedIngredients = request.excludedIngredients,
                    selectedAppliances = request.selectedAppliances,
                    dislikedCategoryIds = request.dislikedCategoryIds,
                    selectedStyles = request.selectedStyles
                )

                val scoredCandidates = candidates.map { recipe ->
                    val score = scoreRecipe(
                        recipe = recipe,
                        targetCalories = dynamicTargetCal,
                        targetProtein = targetProt,
                        fitnessGoal = request.fitnessGoal,
                        selectedStyles = request.selectedStyles,
                        likedCategoryIds = request.likedCategoryIds,
                        dislikedCategoryIds = request.dislikedCategoryIds,
                        usedCountThisWeek = usedRecipeCounts[recipe.id] ?: 0,
                        usedToday = recipe.id in usedToday,
                        usedProduceIds = usedProduceIds,
                        wasInPreviousPlan = recipe.id in request.previousPlanRecipeIds,
                        preferSeasonalProduce = request.preferSeasonalProduce,
                        planMonth = planMonth
                    )
                    recipe to score
                }

                val picked = pickWeightedTopK(
                    scored = scoredCandidates,
                    topK = 5,
                    maxScoreBand = 16.0,
                    temperature = 5.5,
                    rng = rng
                )

                if (picked != null) {
                    usedRecipeCounts[picked.id] = (usedRecipeCounts[picked.id] ?: 0) + 1
                    usedToday.add(picked.id)
                    picked.ingredients
                        .filterNot { it.isPantryStaple }
                        .forEach { usedProduceIds.add(it.canonicalId) }

                    val portionMultiplier = computePortionMultiplier(
                        recipeCalories = picked.caloriesPerServing,
                        targetCalories = dynamicTargetCal
                    )

                    remainingDailyCalories = (remainingDailyCalories - (picked.caloriesPerServing * portionMultiplier).roundToInt())
                        .coerceAtLeast(150)
                    remainingShare = (remainingShare - slotShare).coerceAtLeast(0.01)

                    dayMeals.add(
                        PlannedMealSlot(
                            slot = slot,
                            recipeId = picked.id,
                            portionMultiplier = portionMultiplier,
                            isLoggedToDiary = false
                        )
                    )
                }
            }

            plannedDays.add(
                PlannedDay(
                    dayIndex = dayIdx,
                    dateIso = dateIso,
                    meals = dayMeals
                )
            )
        }

        val now = currentTimeMillis()
        return WeeklyMealPlan(
            id = "wplan_${request.userId}_${weekStartIso}_$now",
            userId = request.userId,
            weekStartIso = weekStartIso,
            servingsCount = request.servingsCount.coerceIn(1, 8),
            selectedSlots = orderedSlots,
            fitnessGoal = request.fitnessGoal,
            dailyCalorieTarget = request.dailyCalorieTarget,
            dailyProteinTargetG = request.dailyProteinTargetG,
            selectedAppliances = request.selectedAppliances.toList(),
            days = plannedDays,
            preferSeasonalProduce = request.preferSeasonalProduce,
            createdAt = now,
            updatedAt = now
        )
    }

    /**
     * Picks a fresh alternative recipe for 1-tap meal swapping while respecting
     * allergens, appliances, diet/swipe preferences, and avoiding recipes already used or recently rejected.
     */
    fun suggestSwapRecipe(
        plan: WeeklyMealPlan,
        dayIndex: Int,
        slot: MealSlotType,
        currentRecipeId: String,
        excludedIngredients: Set<String>,
        likedCategoryIds: Set<String>,
        dislikedCategoryIds: Set<String>,
        selectedStyles: Set<WeeklyStyleTag>,
        catalog: List<MealRecipe> = CuratedRecipeCatalog.allRecipes,
        recentlyRejectedIds: Set<String> = emptySet(),
        seed: Int = 0
    ): MealRecipe? {
        val usedInWeek = plan.days.flatMap { it.meals }.map { it.recipeId }.toSet()
        val candidates = filterCandidates(
            catalog = catalog,
            slot = slot,
            excludedIngredients = excludedIngredients,
            selectedAppliances = plan.selectedAppliances.toSet(),
            dislikedCategoryIds = dislikedCategoryIds,
            selectedStyles = selectedStyles
        ).filterNot { it.id == currentRecipeId }

        if (candidates.isEmpty()) return null

        val unusedAndUnrejected = candidates.filterNot { it.id in usedInWeek || it.id in recentlyRejectedIds }
        val unused = candidates.filterNot { it.id in usedInWeek }
        val unrejected = candidates.filterNot { it.id in recentlyRejectedIds }
        val pool = unusedAndUnrejected.ifEmpty { unused.ifEmpty { unrejected.ifEmpty { candidates } } }

        val totalShare = plan.selectedSlots.sumOf { defaultSlotCalorieShare[it] ?: 0.25 }.coerceAtLeast(0.01)
        val ratio = (defaultSlotCalorieShare[slot] ?: 0.25) / totalShare
        val targetCal = (plan.dailyCalorieTarget * ratio).toInt().coerceAtLeast(150)
        val targetProt = (plan.dailyProteinTargetG * ratio).coerceAtLeast(8.0)

        val planMonth = SeasonalProduceCatalog.currentMonthFromIso(plan.weekStartIso)
        val scored = pool.map { recipe ->
            val score = scoreRecipe(
                recipe = recipe,
                targetCalories = targetCal,
                targetProtein = targetProt,
                fitnessGoal = plan.fitnessGoal,
                selectedStyles = selectedStyles,
                likedCategoryIds = likedCategoryIds,
                dislikedCategoryIds = dislikedCategoryIds,
                usedCountThisWeek = if (recipe.id in usedInWeek) 1 else 0,
                usedToday = false,
                usedProduceIds = emptySet(),
                wasInPreviousPlan = recipe.id in recentlyRejectedIds,
                preferSeasonalProduce = plan.preferSeasonalProduce,
                planMonth = planMonth
            )
            recipe to score
        }

        val swapRng = Random(
            seed.toLong() * 31L +
                dayIndex * 17L +
                slot.ordinal * 13L +
                currentRecipeId.hashCode().toLong()
        )
        return pickWeightedTopK(
            scored = scored,
            topK = 3,
            maxScoreBand = 12.0,
            temperature = 4.5,
            rng = swapRng
        )
    }

    fun computeSlotPortionMultiplier(
        plan: WeeklyMealPlan,
        slot: MealSlotType,
        recipeCalories: Int
    ): Double {
        val totalShare = plan.selectedSlots.sumOf { defaultSlotCalorieShare[it] ?: 0.25 }.coerceAtLeast(0.01)
        val ratio = (defaultSlotCalorieShare[slot] ?: 0.25) / totalShare
        val targetCal = (plan.dailyCalorieTarget * ratio).toInt().coerceAtLeast(150)
        return computePortionMultiplier(recipeCalories, targetCal)
    }

    fun isRecipeAllergenSafe(recipe: MealRecipe, excludedIngredients: Set<String>): Boolean {
        if (excludedIngredients.isEmpty()) return true
        val normalizedExcluded = excludedIngredients.map { MealPreferencesCatalog.normalizeKey(it) }.filter { it.isNotBlank() }
        if (normalizedExcluded.isEmpty()) return true

        val recipeAllergenSet = recipe.allergenKeys.map { MealPreferencesCatalog.normalizeKey(it) }.toSet()
        for (excluded in normalizedExcluded) {
            if (excluded in recipeAllergenSet) return false
            if (MealPreferencesCatalog.matchesText(recipe.titleTr, excluded)) return false
            if (MealPreferencesCatalog.matchesText(recipe.titleEn, excluded)) return false
            if (recipe.ingredients.any {
                    MealPreferencesCatalog.matchesText(it.displayNameTr, excluded) ||
                        MealPreferencesCatalog.matchesText(it.displayNameEn, excluded) ||
                        MealPreferencesCatalog.matchesText(it.canonicalId, excluded)
                }
            ) {
                return false
            }
        }
        return true
    }

    private fun filterCandidates(
        catalog: List<MealRecipe>,
        slot: MealSlotType,
        excludedIngredients: Set<String>,
        selectedAppliances: Set<KitchenAppliance>,
        dislikedCategoryIds: Set<String>,
        selectedStyles: Set<WeeklyStyleTag> = emptySet()
    ): List<MealRecipe> {
        val slotMatches = catalog.filter { slot in it.allowedSlots }
        val allergenSafe = slotMatches.filter { isRecipeAllergenSafe(it, excludedIngredients) }
        if (allergenSafe.isEmpty()) return slotMatches // Ultimate fallback if user excluded 100% of foods

        val applianceSafe = allergenSafe.filter { recipe ->
            recipe.requiredAppliances.isEmpty() || recipe.requiredAppliances.all { it in selectedAppliances }
        }
        val poolAfterAppliance = applianceSafe.ifEmpty { allergenSafe }

        val poolAfterDiet = if (WeeklyStyleTag.VEGETARIAN in selectedStyles) {
            poolAfterAppliance.filter { WeeklyStyleTag.VEGETARIAN in it.styleTags }
                .ifEmpty { poolAfterAppliance }
        } else {
            poolAfterAppliance
        }

        val withoutDisliked = poolAfterDiet.filterNot { it.swipeCategoryId in dislikedCategoryIds }
        return withoutDisliked.ifEmpty { poolAfterDiet }
    }

    private fun scoreRecipe(
        recipe: MealRecipe,
        targetCalories: Int,
        targetProtein: Double,
        fitnessGoal: FitnessGoal,
        selectedStyles: Set<WeeklyStyleTag>,
        likedCategoryIds: Set<String>,
        dislikedCategoryIds: Set<String>,
        usedCountThisWeek: Int,
        usedToday: Boolean,
        usedProduceIds: Set<String>,
        wasInPreviousPlan: Boolean = false,
        preferSeasonalProduce: Boolean = false,
        planMonth: Int = 1
    ): Double {
        var score = 100.0

        // 1. Swipe preferences
        if (recipe.swipeCategoryId in likedCategoryIds) score += 35.0
        if (recipe.swipeCategoryId in dislikedCategoryIds) score -= 45.0

        // 2. Weekly style tags
        val matchingStyles = recipe.styleTags.count { it in selectedStyles }
        score += matchingStyles * 14.0

        // Vegetarian strict boost if chosen
        if (WeeklyStyleTag.VEGETARIAN in selectedStyles && WeeklyStyleTag.VEGETARIAN !in recipe.styleTags) {
            score -= 65.0
        }

        // 3. Portion-aware calorie & protein alignment
        val bestMult = computePortionMultiplier(recipe.caloriesPerServing, targetCalories)
        val scaledCal = recipe.caloriesPerServing * bestMult
        val calDiffRatio = abs(scaledCal - targetCalories) / targetCalories.coerceAtLeast(1).toDouble()
        score -= (calDiffRatio * 42.0).coerceAtMost(35.0)
        // Mild preference for natural ~1.0x portions
        score -= abs(bestMult - 1.0) * 10.0

        val scaledProtein = recipe.proteinG * bestMult
        val proteinDeficit = (targetProtein - scaledProtein).coerceAtLeast(0.0)
        val proteinPenaltyWeight = when (fitnessGoal) {
            FitnessGoal.BODY_RECOMP -> 1.15
            FitnessGoal.BUILD_MUSCLE -> 1.1
            FitnessGoal.LOSE_WEIGHT -> 0.9
            FitnessGoal.MAINTAIN -> 0.55
        }
        score -= (proteinDeficit * proteinPenaltyWeight).coerceAtMost(24.0)

        if ((fitnessGoal == FitnessGoal.LOSE_WEIGHT || fitnessGoal == FitnessGoal.BODY_RECOMP) && recipe.fiberG >= 6.0) {
            score += 6.0
        }

        // 4. Shared fresh ingredient synergy (reduces grocery waste)
        val sharedCount = recipe.ingredients
            .count { !it.isPantryStaple && it.canonicalId in usedProduceIds }
        score += (sharedCount * 2.5).coerceAtMost(10.0)

        // 5. Diversity penalty across the 7 days and against previous week's plan
        if (usedToday) score -= 120.0
        score -= usedCountThisWeek * 55.0
        if (wasInPreviousPlan) score -= 26.0

        // 6. Seasonal produce preference boost/penalty
        if (preferSeasonalProduce) {
            score += SeasonalProduceCatalog.scoreRecipeSeasonality(recipe, planMonth)
        }

        return score
    }

    private fun pickWeightedTopK(
        scored: List<Pair<MealRecipe, Double>>,
        topK: Int,
        maxScoreBand: Double,
        temperature: Double,
        rng: Random
    ): MealRecipe? {
        if (scored.isEmpty()) return null
        val sorted = scored.sortedWith(
            compareByDescending<Pair<MealRecipe, Double>> { it.second }
                .thenBy { it.first.id }
        )
        val bestScore = sorted.first().second
        val topPool = sorted.filter { bestScore - it.second <= maxScoreBand }.take(topK)
        if (topPool.size == 1) return topPool.first().first

        val weights = topPool.map { (_, s) ->
            exp((s - bestScore) / temperature).coerceAtLeast(1e-6)
        }
        val totalWeight = weights.sum()
        var roll = rng.nextDouble() * totalWeight
        for (i in topPool.indices) {
            roll -= weights[i]
            if (roll <= 0.0) return topPool[i].first
        }
        return topPool.last().first
    }

    fun computePortionMultiplier(recipeCalories: Int, targetCalories: Int): Double {
        if (recipeCalories <= 0 || targetCalories <= 0) return 1.0
        // Slight preference toward 1.0x on near-ties
        return practicalPortionSteps.minByOrNull { step ->
            abs(recipeCalories * step - targetCalories) + abs(step - 1.0) * 8.0
        } ?: 1.0
    }
}
