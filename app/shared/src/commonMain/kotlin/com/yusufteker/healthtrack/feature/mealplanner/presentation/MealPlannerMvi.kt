package com.yusufteker.healthtrack.feature.mealplanner.presentation

import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealPlannerQuotaAction
import com.yusufteker.healthtrack.core.model.MealPlannerWeeklyQuota
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.SwipeFoodCategory
import com.yusufteker.healthtrack.core.model.SwipeFoodCategoryCatalog
import com.yusufteker.healthtrack.core.model.WeeklyGroceryItem
import com.yusufteker.healthtrack.core.model.WeeklyMealPlan
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag
import com.yusufteker.healthtrack.core.utils.ExternalAppLauncher

enum class MealPlannerMode {
    WIZARD,
    GENERATING,
    WEEKLY_PLAN,
    RECIPE_DETAIL,
    GROCERY_LIST,
    FAVORITES,
    SEASONAL_PRODUCE
}

enum class MealWizardStep(val stepNumber: Int) {
    SERVINGS_AND_MEALS(1),
    STYLE_AND_SWIPE(2),
    ALLERGENS_AND_DISLIKES(3),
    KITCHEN_APPLIANCES(4)
}

data class SwipeDecision(
    val categoryId: String,
    val liked: Boolean
)

data class MealPlannerState(
    val isLoading: Boolean = true,
    val mode: MealPlannerMode = MealPlannerMode.WIZARD,
    val wizardStep: MealWizardStep = MealWizardStep.SERVINGS_AND_MEALS,

    // User telemetry goals (auto-populated from HealthDatabase)
    val fitnessGoal: FitnessGoal = FitnessGoal.MAINTAIN,
    val dailyCalorieTarget: Int = 2000,
    val dailyProteinTargetG: Double = 100.0,

    // Step 1: Servings & Meal Slots & Seasonal Produce
    val servingsCount: Int = 1,
    val selectedSlots: Set<MealSlotType> = setOf(
        MealSlotType.BREAKFAST,
        MealSlotType.LUNCH,
        MealSlotType.DINNER,
        MealSlotType.SNACK
    ),
    val preferSeasonalProduce: Boolean = false,

    // Step 2: Weekly Styles & Swipe Deck
    val selectedStyles: Set<WeeklyStyleTag> = setOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
    val swipeCategories: List<SwipeFoodCategory> = SwipeFoodCategoryCatalog.all,
    val swipeIndex: Int = 0,
    val swipeHistory: List<SwipeDecision> = emptyList(),
    val likedCategoryIds: Set<String> = emptySet(),
    val dislikedCategoryIds: Set<String> = emptySet(),
    val hasSavedSwipePreferences: Boolean = false,

    // Step 3: Allergens & Dislikes (pre-filled from TokenStorage)
    val excludedIngredients: Set<String> = emptySet(),

    // Step 4: Kitchen Appliances (3-column square grid)
    val selectedAppliances: Set<KitchenAppliance> = KitchenAppliance.defaultSelection,

    // Step 5: Generating Checklist Animation (0..6 rows completed)
    val generationCompletedSteps: Int = 0,

    // Weekly Plan View
    val activePlan: WeeklyMealPlan? = null,
    val selectedDayIndex: Int = 0,
    val recipesById: Map<String, MealRecipe> = emptyMap(),

    // Recipe Detail View
    val detailRecipeId: String? = null,
    val detailDayIndex: Int? = null,
    val detailSlot: MealSlotType? = null,
    val detailServingsOverride: Int = 1,
    val detailReturnMode: MealPlannerMode = MealPlannerMode.WEEKLY_PLAN,

    // Favorites & Seasonal Produce
    val favoriteRecipeIds: Set<String> = emptySet(),
    val currentCalendarMonth: Int = 12,
    val selectedSeasonalMonth: Int = 12,
    val seasonalReturnMode: MealPlannerMode = MealPlannerMode.WEEKLY_PLAN,

    // Weekly Grocery List View
    val groceryItems: List<WeeklyGroceryItem> = emptyList(),

    // Weekly Free Quota & Pro Prompt
    val weeklyQuota: MealPlannerWeeklyQuota = MealPlannerWeeklyQuota(),
    val proQuotaPromptAction: MealPlannerQuotaAction? = null
) {
    val totalWeeklyMeals: Int get() = selectedSlots.size * 7
    val isSwipeDeckFinished: Boolean get() = swipeIndex >= swipeCategories.size
    val detailRecipe: MealRecipe? get() = detailRecipeId?.let { recipesById[it] }
}

sealed interface MealPlannerIntent {
    // Navigation & Wizard Controls
    data object OnBackPressed : MealPlannerIntent
    data object OnStartNewPlanWizard : MealPlannerIntent
    data object OnNextWizardStep : MealPlannerIntent
    data object OnPreviousWizardStep : MealPlannerIntent

    // Step 1
    data class OnSetServingsCount(val count: Int) : MealPlannerIntent
    data class OnToggleMealSlot(val slot: MealSlotType) : MealPlannerIntent
    data object OnTogglePreferSeasonalProduce : MealPlannerIntent

    // Step 2
    data class OnToggleStyleTag(val tag: WeeklyStyleTag) : MealPlannerIntent
    data class OnSwipeCategory(val categoryId: String, val liked: Boolean) : MealPlannerIntent
    data object OnUndoLastSwipe : MealPlannerIntent
    data object OnResetSwipeDeck : MealPlannerIntent
    data object OnSkipSwipeKeepingSaved : MealPlannerIntent

    // Step 3
    data class OnToggleExcludedIngredient(val key: String) : MealPlannerIntent
    data class OnAddCustomExcludedIngredient(val raw: String) : MealPlannerIntent

    // Step 4
    data class OnToggleAppliance(val appliance: KitchenAppliance) : MealPlannerIntent
    data object OnGenerateWeeklyPlan : MealPlannerIntent

    // Weekly Plan Dashboard & Favorites & Seasonal Produce
    data class OnSelectDay(val dayIndex: Int) : MealPlannerIntent
    data class OnOpenRecipeDetail(
        val dayIndex: Int? = null,
        val slot: MealSlotType? = null,
        val recipeId: String
    ) : MealPlannerIntent
    data class OnSwapMeal(val dayIndex: Int, val slot: MealSlotType, val currentRecipeId: String) : MealPlannerIntent
    data class OnLogMealToDiary(
        val dayIndex: Int? = null,
        val slot: MealSlotType,
        val recipeId: String
    ) : MealPlannerIntent
    data object OnOpenGroceryList : MealPlannerIntent
    data object OnOpenFavorites : MealPlannerIntent
    data class OnToggleFavoriteRecipe(val recipeId: String) : MealPlannerIntent
    data object OnOpenSeasonalProduce : MealPlannerIntent
    data class OnSelectSeasonalMonth(val month: Int) : MealPlannerIntent
    data class OnAddSeasonalProduceToGrocery(val itemName: String) : MealPlannerIntent

    // Recipe Detail
    data class OnChangeDetailServings(val servings: Int) : MealPlannerIntent

    // Grocery List
    data class OnToggleGroceryItem(val key: String) : MealPlannerIntent
    data class OnSetGroceryOwnedAmount(val key: String, val ownedAmount: Double) : MealPlannerIntent
    data class OnAddCustomGroceryItem(val item: String) : MealPlannerIntent
    data class OnRemoveCustomGroceryItem(val item: String) : MealPlannerIntent
    data class OnSendGroceryToPlanora(val launcher: ExternalAppLauncher) : MealPlannerIntent

    // Weekly Quota & Pro Prompt
    data object OnOpenQuotaInfo : MealPlannerIntent
    data object OnDismissProQuotaPrompt : MealPlannerIntent
    data object OnUpgradeToProFromQuotaPrompt : MealPlannerIntent
}

sealed interface MealPlannerEffect {
    data object ClosePlanner : MealPlannerEffect
    data class ShowToast(val message: String) : MealPlannerEffect
    data class OpenPremium(val offerType: String? = "meal_planner_quota") : MealPlannerEffect
}
