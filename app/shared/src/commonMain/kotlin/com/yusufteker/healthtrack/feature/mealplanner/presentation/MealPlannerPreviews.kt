package com.yusufteker.healthtrack.feature.mealplanner.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealPlannerQuotaAction
import com.yusufteker.healthtrack.core.model.MealPlannerWeeklyQuota
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.sync.WeeklyGroceryAggregator
import com.yusufteker.healthtrack.core.sync.WeeklyMealPlanGenerator
import com.yusufteker.healthtrack.core.sync.WeeklyPlanRequest
import com.yusufteker.healthtrack.theme.HealthTrackTheme

private val previewRecipesMap = CuratedRecipeCatalog.allRecipes.associateBy { it.id }

private val previewWeeklyPlan = WeeklyMealPlanGenerator.generate(
    WeeklyPlanRequest(
        userId = 1,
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
        selectedAppliances = setOf(
            KitchenAppliance.STOVETOP,
            KitchenAppliance.OVEN,
            KitchenAppliance.AIRFRYER
        )
    )
)

private val previewFavoriteIds = previewWeeklyPlan.days.first().meals.take(2).map { it.recipeId }.toSet()

private val previewOwnedPlan = run {
    val firstTwo = WeeklyGroceryAggregator.aggregate(previewWeeklyPlan).take(2)
    val ownedMap = buildMap {
        firstTwo.getOrNull(0)?.let { put(it.key, it.totalAmount / 2.0) }
        firstTwo.getOrNull(1)?.let { put(it.key, it.totalAmount) }
    }
    previewWeeklyPlan.copy(ownedGroceryAmounts = ownedMap)
}

private val previewGrocery = WeeklyGroceryAggregator.aggregate(previewOwnedPlan)

@Preview
@Composable
fun MealPlannerWizardStep1DarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WIZARD,
                wizardStep = MealWizardStep.SERVINGS_AND_MEALS,
                servingsCount = 2,
                preferSeasonalProduce = true,
                selectedSeasonalMonth = 12,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerWizardStep1LightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WIZARD,
                wizardStep = MealWizardStep.SERVINGS_AND_MEALS,
                servingsCount = 2,
                preferSeasonalProduce = true,
                selectedSeasonalMonth = 12,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerSwipeDeckDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WIZARD,
                wizardStep = MealWizardStep.STYLE_AND_SWIPE,
                swipeIndex = 0,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerAppliancesGridDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WIZARD,
                wizardStep = MealWizardStep.KITCHEN_APPLIANCES,
                selectedAppliances = setOf(
                    KitchenAppliance.STOVETOP,
                    KitchenAppliance.OVEN,
                    KitchenAppliance.AIRFRYER
                ),
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerGeneratingChecklistDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.GENERATING,
                generationCompletedSteps = 4,
                fitnessGoal = FitnessGoal.LOSE_WEIGHT,
                dailyCalorieTarget = 1850,
                dailyProteinTargetG = 120.0,
                servingsCount = 2,
                selectedAppliances = setOf(
                    KitchenAppliance.STOVETOP,
                    KitchenAppliance.OVEN,
                    KitchenAppliance.AIRFRYER
                ),
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerWeeklyDashboardDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WEEKLY_PLAN,
                activePlan = previewWeeklyPlan,
                selectedDayIndex = 0,
                favoriteRecipeIds = previewFavoriteIds,
                selectedSeasonalMonth = 12,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerWeeklyDashboardLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WEEKLY_PLAN,
                activePlan = previewWeeklyPlan,
                selectedDayIndex = 0,
                favoriteRecipeIds = previewFavoriteIds,
                selectedSeasonalMonth = 12,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerRecipeDetailDarkPreview() {
    val firstMeal = previewWeeklyPlan.days.first().meals.first()
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.RECIPE_DETAIL,
                activePlan = previewWeeklyPlan,
                detailRecipeId = firstMeal.recipeId,
                detailDayIndex = 0,
                detailSlot = firstMeal.slot,
                detailServingsOverride = 2,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerGroceryListDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.GROCERY_LIST,
                activePlan = previewOwnedPlan,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerGroceryListLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.GROCERY_LIST,
                activePlan = previewOwnedPlan,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerFavoritesDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.FAVORITES,
                activePlan = previewWeeklyPlan,
                favoriteRecipeIds = previewFavoriteIds,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerFavoritesLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.FAVORITES,
                activePlan = previewWeeklyPlan,
                favoriteRecipeIds = previewFavoriteIds,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerFavoritesEmptyDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.FAVORITES,
                activePlan = previewWeeklyPlan,
                favoriteRecipeIds = emptySet(),
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerSeasonalProduceDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.SEASONAL_PRODUCE,
                activePlan = previewWeeklyPlan,
                selectedSeasonalMonth = 12,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerSeasonalProduceLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.SEASONAL_PRODUCE,
                activePlan = previewWeeklyPlan,
                selectedSeasonalMonth = 6,
                recipesById = previewRecipesMap
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

private val previewFreeExhaustedPlanQuota = MealPlannerWeeklyQuota(
    isPremium = false,
    weekStartMondayIso = "2026-12-07",
    nextResetDateIso = "2026-12-14",
    plansUsedThisWeek = 1,
    swapsUsedThisWeek = 0
)

private val previewFreeExhaustedSwapQuota = MealPlannerWeeklyQuota(
    isPremium = false,
    weekStartMondayIso = "2026-12-07",
    nextResetDateIso = "2026-12-14",
    plansUsedThisWeek = 1,
    swapsUsedThisWeek = 1
)

@Preview
@Composable
fun MealPlannerFreeDashboardQuotaDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WEEKLY_PLAN,
                activePlan = previewWeeklyPlan,
                selectedDayIndex = 0,
                favoriteRecipeIds = previewFavoriteIds,
                selectedSeasonalMonth = 12,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery,
                weeklyQuota = previewFreeExhaustedPlanQuota
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerFreeDashboardQuotaLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WEEKLY_PLAN,
                activePlan = previewWeeklyPlan,
                selectedDayIndex = 0,
                favoriteRecipeIds = previewFavoriteIds,
                selectedSeasonalMonth = 12,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery,
                weeklyQuota = previewFreeExhaustedSwapQuota
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}

@Preview
@Composable
fun MealPlannerProQuotaNewPlanDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WEEKLY_PLAN,
                activePlan = previewWeeklyPlan,
                selectedDayIndex = 0,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery,
                weeklyQuota = previewFreeExhaustedPlanQuota,
                proQuotaPromptAction = MealPlannerQuotaAction.NEW_PLAN
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {},
            hasPremiumUpgradeFlow = true
        )
    }
}

@Preview
@Composable
fun MealPlannerProQuotaNewPlanLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WEEKLY_PLAN,
                activePlan = previewWeeklyPlan,
                selectedDayIndex = 0,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery,
                weeklyQuota = previewFreeExhaustedPlanQuota,
                proQuotaPromptAction = MealPlannerQuotaAction.NEW_PLAN
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {},
            hasPremiumUpgradeFlow = true
        )
    }
}

@Preview
@Composable
fun MealPlannerProQuotaSwapDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MealPlannerScreen(
            state = MealPlannerState(
                isLoading = false,
                mode = MealPlannerMode.WEEKLY_PLAN,
                activePlan = previewWeeklyPlan,
                selectedDayIndex = 0,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery,
                weeklyQuota = previewFreeExhaustedSwapQuota,
                proQuotaPromptAction = MealPlannerQuotaAction.SWAP_MEAL
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {},
            hasPremiumUpgradeFlow = false
        )
    }
}
