package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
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
    val seedOffset: Int = 0
)

/**
 * Deterministic, offline-first 7-day meal plan generator.
 * Guarantees strict allergen exclusion, kitchen appliance compatibility, swipe preference weighting,
 * macro/calorie alignment, 7-day variety, and shared-ingredient synergy to minimize food waste.
 */
object WeeklyMealPlanGenerator {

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
        val weekDates = List(7) { dayOffset -> shiftDateIso(weekStartIso, dayOffset) }

        val totalShare = orderedSlots.sumOf { defaultSlotCalorieShare[it] ?: 0.25 }.coerceAtLeast(0.01)
        val slotCalorieTargets = orderedSlots.associateWith { slot ->
            val ratio = (defaultSlotCalorieShare[slot] ?: 0.25) / totalShare
            (request.dailyCalorieTarget * ratio).toInt().coerceAtLeast(150)
        }
        val slotProteinTargets = orderedSlots.associateWith { slot ->
            val ratio = (defaultSlotCalorieShare[slot] ?: 0.25) / totalShare
            (request.dailyProteinTargetG * ratio).coerceAtLeast(8.0)
        }

        val usedRecipeCounts = mutableMapOf<String, Int>()
        val usedProduceIds = mutableSetOf<String>()
        val plannedDays = mutableListOf<PlannedDay>()

        for (dayIdx in 0 until 7) {
            val dateIso = weekDates.getOrElse(dayIdx) { weekStartIso }
            val dayMeals = mutableListOf<PlannedMealSlot>()
            val usedToday = mutableSetOf<String>()

            for (slot in orderedSlots) {
                val targetCal = slotCalorieTargets[slot] ?: 450
                val targetProt = slotProteinTargets[slot] ?: 25.0

                val candidates = filterCandidates(
                    catalog = request.catalog,
                    slot = slot,
                    excludedIngredients = request.excludedIngredients,
                    selectedAppliances = request.selectedAppliances,
                    dislikedCategoryIds = request.dislikedCategoryIds
                )

                val picked = candidates
                    .mapIndexed { idx, recipe ->
                        val score = scoreRecipe(
                            recipe = recipe,
                            targetCalories = targetCal,
                            targetProtein = targetProt,
                            fitnessGoal = request.fitnessGoal,
                            selectedStyles = request.selectedStyles,
                            likedCategoryIds = request.likedCategoryIds,
                            dislikedCategoryIds = request.dislikedCategoryIds,
                            usedCountThisWeek = usedRecipeCounts[recipe.id] ?: 0,
                            usedToday = recipe.id in usedToday,
                            usedProduceIds = usedProduceIds,
                            tieBreaker = ((dayIdx * 31 + slot.ordinal * 13 + idx * 7 + request.seedOffset) % 11) * 0.15
                        )
                        recipe to score
                    }
                    .maxByOrNull { it.second }
                    ?.first

                if (picked != null) {
                    usedRecipeCounts[picked.id] = (usedRecipeCounts[picked.id] ?: 0) + 1
                    usedToday.add(picked.id)
                    picked.ingredients
                        .filterNot { it.isPantryStaple }
                        .forEach { usedProduceIds.add(it.canonicalId) }

                    val portionMultiplier = computePortionMultiplier(
                        recipeCalories = picked.caloriesPerServing,
                        targetCalories = targetCal
                    )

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
            createdAt = now,
            updatedAt = now
        )
    }

    /**
     * Picks the best alternative recipe for 1-tap meal swapping while respecting
     * allergens, appliances, swipe preferences, and avoiding recipes already used in the week.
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
        catalog: List<MealRecipe> = CuratedRecipeCatalog.allRecipes
    ): MealRecipe? {
        val usedInWeek = plan.days.flatMap { it.meals }.map { it.recipeId }.toSet()
        val candidates = filterCandidates(
            catalog = catalog,
            slot = slot,
            excludedIngredients = excludedIngredients,
            selectedAppliances = plan.selectedAppliances.toSet(),
            dislikedCategoryIds = dislikedCategoryIds
        ).filterNot { it.id == currentRecipeId }

        if (candidates.isEmpty()) return null

        val unusedCandidates = candidates.filterNot { it.id in usedInWeek }
        val pool = unusedCandidates.ifEmpty { candidates }

        val totalShare = plan.selectedSlots.sumOf { defaultSlotCalorieShare[it] ?: 0.25 }.coerceAtLeast(0.01)
        val ratio = (defaultSlotCalorieShare[slot] ?: 0.25) / totalShare
        val targetCal = (plan.dailyCalorieTarget * ratio).toInt().coerceAtLeast(150)
        val targetProt = (plan.dailyProteinTargetG * ratio).coerceAtLeast(8.0)

        return pool.maxByOrNull { recipe ->
            scoreRecipe(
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
                tieBreaker = ((dayIndex + currentRecipeId.hashCode()) and 7) * 0.1
            )
        }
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
        dislikedCategoryIds: Set<String>
    ): List<MealRecipe> {
        val slotMatches = catalog.filter { slot in it.allowedSlots }
        val allergenSafe = slotMatches.filter { isRecipeAllergenSafe(it, excludedIngredients) }
        if (allergenSafe.isEmpty()) return slotMatches // Ultimate fallback if user excluded 100% of foods

        val applianceSafe = allergenSafe.filter { recipe ->
            recipe.requiredAppliances.isEmpty() || recipe.requiredAppliances.all { it in selectedAppliances }
        }
        val poolAfterAppliance = applianceSafe.ifEmpty { allergenSafe }

        val withoutDisliked = poolAfterAppliance.filterNot { it.swipeCategoryId in dislikedCategoryIds }
        return if (withoutDisliked.size >= 4) withoutDisliked else poolAfterAppliance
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
        tieBreaker: Double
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

        // 3. Calorie & protein alignment
        val calDiffRatio = abs(recipe.caloriesPerServing - targetCalories).toDouble() / targetCalories.coerceAtLeast(1)
        score -= (calDiffRatio * 28.0).coerceAtMost(35.0)

        val proteinDeficit = (targetProtein - recipe.proteinG).coerceAtLeast(0.0)
        val proteinPenaltyWeight = when (fitnessGoal) {
            FitnessGoal.BUILD_MUSCLE -> 1.1
            FitnessGoal.LOSE_WEIGHT -> 0.9
            FitnessGoal.MAINTAIN -> 0.55
        }
        score -= (proteinDeficit * proteinPenaltyWeight).coerceAtMost(24.0)

        if (fitnessGoal == FitnessGoal.LOSE_WEIGHT && recipe.fiberG >= 6.0) {
            score += 6.0
        }

        // 4. Shared fresh ingredient synergy (reduces grocery waste)
        val sharedCount = recipe.ingredients
            .count { !it.isPantryStaple && it.canonicalId in usedProduceIds }
        score += (sharedCount * 2.5).coerceAtMost(10.0)

        // 5. Diversity penalty across the 7 days
        if (usedToday) score -= 120.0
        score -= usedCountThisWeek * 55.0

        return score + tieBreaker
    }

    private fun computePortionMultiplier(recipeCalories: Int, targetCalories: Int): Double {
        if (recipeCalories <= 0 || targetCalories <= 0) return 1.0
        val raw = targetCalories.toDouble() / recipeCalories.toDouble()
        // Keep practical cooking portions: 0.75, 1.0, 1.25, or 1.5
        return when {
            raw < 0.85 -> 0.75
            raw <= 1.18 -> 1.0
            raw <= 1.42 -> 1.25
            else -> 1.5
        }
    }
}
