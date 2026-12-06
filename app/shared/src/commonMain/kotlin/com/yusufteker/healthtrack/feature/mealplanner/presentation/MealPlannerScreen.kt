package com.yusufteker.healthtrack.feature.mealplanner.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.PlanGeneratingStep
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.RecipeDetailView
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.WeeklyGroceryView
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.WeeklyPlanDashboard
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.WizardAllergensStep
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.WizardAppliancesStep
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.WizardServingsMealsStep
import com.yusufteker.healthtrack.feature.mealplanner.presentation.components.WizardSwipeDeckStep
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlannerScreen(
    state: MealPlannerState,
    onIntent: (MealPlannerIntent) -> Unit,
    onSendGroceryToPlanora: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val topBarTitle = when (state.mode) {
        MealPlannerMode.WIZARD -> str(
            "Ne Yesem? • Adım ${state.wizardStep.stepNumber}/4",
            "Meal Planner • Step ${state.wizardStep.stepNumber}/4"
        )
        MealPlannerMode.GENERATING -> str("Planın Hazırlanıyor", "Building Your Plan")
        MealPlannerMode.WEEKLY_PLAN -> str("Haftalık Yemek Planın 🥗", "Your Weekly Meal Plan 🥗")
        MealPlannerMode.RECIPE_DETAIL -> str("Tarif Detayı", "Recipe Details")
        MealPlannerMode.GROCERY_LIST -> str("Haftalık Alışveriş Listesi 🛒", "Weekly Grocery List 🛒")
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { onIntent(MealPlannerIntent.OnBackPressed) },
                            modifier = Modifier.bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = str("Geri", "Back")
                            )
                        }
                    },
                    actions = {
                        if (state.mode == MealPlannerMode.WEEKLY_PLAN) {
                            IconButton(
                                onClick = { onIntent(MealPlannerIntent.OnOpenGroceryList) },
                                modifier = Modifier.bounceClick()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = str("Alışveriş Listesi", "Grocery List"),
                                    tint = HealthColors.Primary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )

                if (state.mode == MealPlannerMode.WIZARD) {
                    LinearProgressIndicator(
                        progress = { state.wizardStep.stepNumber / 4f },
                        color = HealthColors.Primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                    )
                }
            }
        },
        bottomBar = {
            if (state.mode == MealPlannerMode.WIZARD) {
                WizardBottomContinueBar(
                    step = state.wizardStep,
                    isSwipeFinished = state.isSwipeDeckFinished,
                    onContinue = { onIntent(MealPlannerIntent.OnNextWizardStep) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .clearFocusOnTap()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    color = HealthColors.Primary,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                AnimatedContent(
                    targetState = state.mode to state.wizardStep,
                    transitionSpec = {
                        fadeIn(tween(220)).togetherWith(fadeOut(tween(180)))
                    },
                    label = "mealPlannerBody"
                ) { (mode, step) ->
                    when (mode) {
                        MealPlannerMode.WIZARD -> when (step) {
                            MealWizardStep.SERVINGS_AND_MEALS -> WizardServingsMealsStep(
                                servingsCount = state.servingsCount,
                                selectedSlots = state.selectedSlots,
                                onSetServings = { onIntent(MealPlannerIntent.OnSetServingsCount(it)) },
                                onToggleSlot = { onIntent(MealPlannerIntent.OnToggleMealSlot(it)) }
                            )
                            MealWizardStep.STYLE_AND_SWIPE -> WizardSwipeDeckStep(
                                selectedStyles = state.selectedStyles,
                                categories = state.swipeCategories,
                                currentIndex = state.swipeIndex,
                                canUndo = state.swipeHistory.isNotEmpty(),
                                likedCount = state.likedCategoryIds.size,
                                dislikedCount = state.dislikedCategoryIds.size,
                                hasSavedSwipePreferences = state.hasSavedSwipePreferences,
                                onToggleStyle = { onIntent(MealPlannerIntent.OnToggleStyleTag(it)) },
                                onSwipe = { id, liked -> onIntent(MealPlannerIntent.OnSwipeCategory(id, liked)) },
                                onUndo = { onIntent(MealPlannerIntent.OnUndoLastSwipe) },
                                onResetDeck = { onIntent(MealPlannerIntent.OnResetSwipeDeck) },
                                onSkipKeepingSaved = { onIntent(MealPlannerIntent.OnSkipSwipeKeepingSaved) }
                            )
                            MealWizardStep.ALLERGENS_AND_DISLIKES -> WizardAllergensStep(
                                excludedIngredients = state.excludedIngredients,
                                onToggleExcluded = { onIntent(MealPlannerIntent.OnToggleExcludedIngredient(it)) },
                                onAddCustomExcluded = { onIntent(MealPlannerIntent.OnAddCustomExcludedIngredient(it)) }
                            )
                            MealWizardStep.KITCHEN_APPLIANCES -> WizardAppliancesStep(
                                selectedAppliances = state.selectedAppliances,
                                onToggleAppliance = { onIntent(MealPlannerIntent.OnToggleAppliance(it)) }
                            )
                        }

                        MealPlannerMode.GENERATING -> PlanGeneratingStep(
                            completedSteps = state.generationCompletedSteps,
                            fitnessGoal = state.fitnessGoal,
                            dailyProteinTargetG = state.dailyProteinTargetG,
                            dailyCalorieTarget = state.dailyCalorieTarget,
                            totalWeeklyMeals = state.totalWeeklyMeals,
                            servingsCount = state.servingsCount,
                            selectedAppliances = state.selectedAppliances
                        )

                        MealPlannerMode.WEEKLY_PLAN -> {
                            val plan = state.activePlan
                            if (plan != null) {
                                WeeklyPlanDashboard(
                                    plan = plan,
                                    selectedDayIndex = state.selectedDayIndex,
                                    recipesById = state.recipesById,
                                    groceryCount = state.groceryItems.size,
                                    onSelectDay = { onIntent(MealPlannerIntent.OnSelectDay(it)) },
                                    onOpenRecipe = { dayIdx, slot, recipeId ->
                                        onIntent(MealPlannerIntent.OnOpenRecipeDetail(dayIdx, slot, recipeId))
                                    },
                                    onSwapMeal = { dayIdx, slot, recipeId ->
                                        onIntent(MealPlannerIntent.OnSwapMeal(dayIdx, slot, recipeId))
                                    },
                                    onLogMeal = { dayIdx, slot, recipeId ->
                                        onIntent(MealPlannerIntent.OnLogMealToDiary(dayIdx, slot, recipeId))
                                    },
                                    onOpenGroceryList = { onIntent(MealPlannerIntent.OnOpenGroceryList) },
                                    onStartNewWizard = { onIntent(MealPlannerIntent.OnStartNewPlanWizard) }
                                )
                            }
                        }

                        MealPlannerMode.RECIPE_DETAIL -> {
                            val recipe = state.detailRecipe
                            val dayIdx = state.detailDayIndex ?: state.selectedDayIndex
                            val slot = state.detailSlot ?: recipe?.allowedSlots?.firstOrNull()
                            val isLogged = state.activePlan?.days
                                ?.getOrNull(dayIdx)
                                ?.meals
                                ?.any { it.slot == slot && it.recipeId == recipe?.id && it.isLoggedToDiary } == true

                            if (recipe != null && slot != null) {
                                RecipeDetailView(
                                    recipe = recipe,
                                    servings = state.detailServingsOverride,
                                    isLoggedToDiary = isLogged,
                                    onChangeServings = { onIntent(MealPlannerIntent.OnChangeDetailServings(it)) },
                                    onLogToDiary = {
                                        onIntent(MealPlannerIntent.OnLogMealToDiary(dayIdx, slot, recipe.id))
                                    }
                                )
                            }
                        }

                        MealPlannerMode.GROCERY_LIST -> {
                            val plan = state.activePlan
                            if (plan != null) {
                                WeeklyGroceryView(
                                    plan = plan,
                                    items = state.groceryItems,
                                    hidePantryStaples = state.hidePantryStaples,
                                    onToggleItem = { onIntent(MealPlannerIntent.OnToggleGroceryItem(it)) },
                                    onAddCustomItem = { onIntent(MealPlannerIntent.OnAddCustomGroceryItem(it)) },
                                    onRemoveCustomItem = { onIntent(MealPlannerIntent.OnRemoveCustomGroceryItem(it)) },
                                    onToggleHidePantry = { onIntent(MealPlannerIntent.OnToggleHidePantryStaples) },
                                    onSendToPlanora = onSendGroceryToPlanora,
                                    onCopiedFeedback = onShowToast
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardBottomContinueBar(
    step: MealWizardStep,
    isSwipeFinished: Boolean,
    onContinue: () -> Unit
) {
    val buttonLabel = when (step) {
        MealWizardStep.SERVINGS_AND_MEALS -> str("Devam Et", "Continue")
        MealWizardStep.STYLE_AND_SWIPE -> if (isSwipeFinished) {
            str("Alerjenlere Geç", "Next: Allergens")
        } else {
            str("Sonraki Adıma Geç", "Continue to Next Step")
        }
        MealWizardStep.ALLERGENS_AND_DISLIKES -> str("Mutfak Aletlerini Seç", "Next: Kitchen Gear")
        MealWizardStep.KITCHEN_APPLIANCES -> str("Haftalık Planımı Oluştur ✨", "Generate My Weekly Plan ✨")
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onContinue,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = HealthColors.Primary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .height(52.dp)
                .bounceClick()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (step == MealWizardStep.KITCHEN_APPLIANCES) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                if (step != MealWizardStep.KITCHEN_APPLIANCES) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
