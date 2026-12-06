package com.yusufteker.healthtrack.feature.mealplanner.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.KitchenAppliance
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

private val previewGrocery = WeeklyGroceryAggregator.aggregate(previewWeeklyPlan)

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
                activePlan = previewWeeklyPlan,
                recipesById = previewRecipesMap,
                groceryItems = previewGrocery
            ),
            onIntent = {},
            onSendGroceryToPlanora = {},
            onShowToast = {}
        )
    }
}
