package com.yusufteker.healthtrack.feature.mealplanner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yusufteker.healthtrack.core.data.CuratedRecipeCatalog
import com.yusufteker.healthtrack.core.data.SeasonalProduceCatalog
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealPlannerPreferences
import com.yusufteker.healthtrack.core.model.MealPlannerQuotaAction
import com.yusufteker.healthtrack.core.model.MealPlannerWeeklyQuota
import com.yusufteker.healthtrack.core.model.MealPreferencesCatalog
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.SwipeFoodCategoryCatalog
import com.yusufteker.healthtrack.core.model.SyncStatus
import com.yusufteker.healthtrack.core.model.WeeklyMealPlan
import com.yusufteker.healthtrack.core.model.calculateProteinTarget
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.WeeklyGroceryAggregator
import com.yusufteker.healthtrack.core.sync.WeeklyMealPlanGenerator
import com.yusufteker.healthtrack.core.sync.WeeklyPlanRequest
import com.yusufteker.healthtrack.core.utils.ExternalAppLauncher
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MealPlannerViewModel(
    private val database: HealthDatabase,
    private val tokenStorage: TokenStorage
) : ViewModel() {

    private val _state = MutableStateFlow(
        MealPlannerState(
            recipesById = CuratedRecipeCatalog.allRecipes.associateBy { it.id }
        )
    )
    val state: StateFlow<MealPlannerState> = _state.asStateFlow()

    private val _effects = Channel<MealPlannerEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var generationJob: Job? = null
    private var generationSeed = 0
    private val rejectedSwapIdsBySlot = mutableMapOf<Pair<Int, MealSlotType>, MutableSet<String>>()

    init {
        loadInitialData()
        viewModelScope.launch {
            tokenStorage.isPremiumFlow.collect { isPrem ->
                _state.update { current ->
                    val updatedQuota = resolveCurrentQuota(
                        existingPlanWeekStartIso = current.activePlan?.weekStartIso
                    )
                    current.copy(
                        weeklyQuota = updatedQuota,
                        proQuotaPromptAction = if (isPrem) null else current.proQuotaPromptAction
                    )
                }
            }
        }
    }

    private fun currentUserId(): Int = tokenStorage.getUserId().takeIf { it != 0 } ?: -1

    private fun resolveCurrentQuota(
        userId: Int = currentUserId(),
        todayIso: String = getTodayIso(),
        existingPlanWeekStartIso: String? = _state.value.activePlan?.weekStartIso
    ): MealPlannerWeeklyQuota {
        return tokenStorage.nutrition.getMealPlannerWeeklyQuota(
            userId = userId,
            todayIso = todayIso,
            existingPlanWeekStartIso = existingPlanWeekStartIso
        )
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val userId = currentUserId()
            val goal = database.observeNutritionGoal(userId).firstOrNull()
            val weights = database.observeWeights(userId).firstOrNull().orEmpty()
            val latestWeight = weights.filterNot { it.isDeleted }.maxByOrNull { it.date }?.weightKg ?: 72.0

            val fitnessGoal = goal?.parsedFitnessGoal ?: FitnessGoal.MAINTAIN
            val calorieTarget = goal?.calories?.takeIf { it > 0 } ?: 2000
            val calculatedProtein = calculateProteinTarget(latestWeight, fitnessGoal)
            val effectiveProtein = goal?.proteinG?.takeIf { it > 0.0 }?.let { maxOf(it, calculatedProtein) }
                ?: calculatedProtein

            val savedExcluded = tokenStorage.nutrition.getExcludedFoodIngredients(userId)
            val savedPrefs = database.getMealPlannerPreferencesSync(userId)
            val existingPlan = database.getLatestWeeklyMealPlanSync(userId)

            val todayIso = getTodayIso()
            val currentMonth = SeasonalProduceCatalog.currentMonthFromIso(todayIso)
            val todayDayIndex = existingPlan?.days?.indexOfFirst { it.dateIso == todayIso }
                ?.takeIf { it >= 0 } ?: 0

            val initialGrocery = existingPlan?.let {
                WeeklyGroceryAggregator.aggregate(it, language = LocalizationManager.currentLanguage)
            }.orEmpty()
            val weeklyQuota = resolveCurrentQuota(
                userId = userId,
                todayIso = todayIso,
                existingPlanWeekStartIso = existingPlan?.weekStartIso
            )

            _state.update { current ->
                current.copy(
                    isLoading = false,
                    mode = if (existingPlan != null) MealPlannerMode.WEEKLY_PLAN else MealPlannerMode.WIZARD,
                    wizardStep = MealWizardStep.SERVINGS_AND_MEALS,
                    fitnessGoal = fitnessGoal,
                    dailyCalorieTarget = calorieTarget,
                    dailyProteinTargetG = effectiveProtein,
                    servingsCount = savedPrefs?.servingsCount ?: existingPlan?.servingsCount ?: 1,
                    selectedSlots = savedPrefs?.selectedSlots?.toSet()?.takeIf { it.isNotEmpty() }
                        ?: current.selectedSlots,
                    preferSeasonalProduce = savedPrefs?.preferSeasonalProduce
                        ?: existingPlan?.preferSeasonalProduce
                        ?: false,
                    selectedStyles = savedPrefs?.selectedStyles?.toSet() ?: current.selectedStyles,
                    likedCategoryIds = savedPrefs?.likedCategoryIds?.toSet().orEmpty(),
                    dislikedCategoryIds = savedPrefs?.dislikedCategoryIds?.toSet().orEmpty(),
                    hasSavedSwipePreferences = savedPrefs?.hasCompletedSwipe == true,
                    excludedIngredients = savedExcluded,
                    selectedAppliances = savedPrefs?.selectedAppliances?.toSet()?.takeIf { it.isNotEmpty() }
                        ?: KitchenAppliance.defaultSelection,
                    activePlan = existingPlan,
                    selectedDayIndex = todayDayIndex,
                    favoriteRecipeIds = savedPrefs?.favoriteRecipeIds?.toSet().orEmpty(),
                    currentCalendarMonth = currentMonth,
                    selectedSeasonalMonth = currentMonth,
                    groceryItems = initialGrocery,
                    weeklyQuota = weeklyQuota
                )
            }
        }
    }

    fun onIntent(intent: MealPlannerIntent) {
        when (intent) {
            MealPlannerIntent.OnBackPressed -> handleBackPress()
            MealPlannerIntent.OnStartNewPlanWizard -> startNewWizard()
            MealPlannerIntent.OnNextWizardStep -> advanceWizardStep()
            MealPlannerIntent.OnPreviousWizardStep -> previousWizardStep()

            is MealPlannerIntent.OnSetServingsCount -> _state.update {
                it.copy(servingsCount = intent.count.coerceIn(1, 8))
            }
            is MealPlannerIntent.OnToggleMealSlot -> toggleMealSlot(intent.slot)
            MealPlannerIntent.OnTogglePreferSeasonalProduce -> _state.update {
                it.copy(preferSeasonalProduce = !it.preferSeasonalProduce)
            }

            is MealPlannerIntent.OnToggleStyleTag -> toggleStyleTag(intent.tag)
            is MealPlannerIntent.OnSwipeCategory -> handleSwipeCategory(intent.categoryId, intent.liked)
            MealPlannerIntent.OnUndoLastSwipe -> undoLastSwipe()
            MealPlannerIntent.OnResetSwipeDeck -> resetSwipeDeck()
            MealPlannerIntent.OnSkipSwipeKeepingSaved -> _state.update {
                it.copy(wizardStep = MealWizardStep.ALLERGENS_AND_DISLIKES)
            }

            is MealPlannerIntent.OnToggleExcludedIngredient -> toggleExcludedIngredient(intent.key)
            is MealPlannerIntent.OnAddCustomExcludedIngredient -> addCustomExcludedIngredient(intent.raw)

            is MealPlannerIntent.OnToggleAppliance -> toggleAppliance(intent.appliance)
            MealPlannerIntent.OnGenerateWeeklyPlan -> startPlanGeneration()

            is MealPlannerIntent.OnSelectDay -> _state.update {
                it.copy(selectedDayIndex = intent.dayIndex.coerceIn(0, 6))
            }
            is MealPlannerIntent.OnOpenRecipeDetail -> _state.update { current ->
                current.copy(
                    mode = MealPlannerMode.RECIPE_DETAIL,
                    detailRecipeId = intent.recipeId,
                    detailDayIndex = intent.dayIndex,
                    detailSlot = intent.slot,
                    detailServingsOverride = current.activePlan?.servingsCount ?: current.servingsCount,
                    detailReturnMode = if (current.mode == MealPlannerMode.FAVORITES) {
                        MealPlannerMode.FAVORITES
                    } else {
                        MealPlannerMode.WEEKLY_PLAN
                    }
                )
            }
            is MealPlannerIntent.OnSwapMeal -> swapMeal(intent.dayIndex, intent.slot, intent.currentRecipeId)
            is MealPlannerIntent.OnLogMealToDiary -> logMealToDiary(intent.dayIndex, intent.slot, intent.recipeId)
            MealPlannerIntent.OnOpenGroceryList -> _state.update {
                it.copy(mode = MealPlannerMode.GROCERY_LIST)
            }
            MealPlannerIntent.OnOpenFavorites -> _state.update {
                it.copy(mode = MealPlannerMode.FAVORITES)
            }
            is MealPlannerIntent.OnToggleFavoriteRecipe -> toggleFavoriteRecipe(intent.recipeId)
            MealPlannerIntent.OnOpenSeasonalProduce -> _state.update { current ->
                current.copy(
                    mode = MealPlannerMode.SEASONAL_PRODUCE,
                    selectedSeasonalMonth = current.currentCalendarMonth,
                    seasonalReturnMode = if (current.mode == MealPlannerMode.WIZARD) {
                        MealPlannerMode.WIZARD
                    } else {
                        MealPlannerMode.WEEKLY_PLAN
                    }
                )
            }
            is MealPlannerIntent.OnSelectSeasonalMonth -> _state.update {
                it.copy(selectedSeasonalMonth = intent.month.coerceIn(1, 12))
            }
            is MealPlannerIntent.OnAddSeasonalProduceToGrocery -> addSeasonalProduceToGrocery(intent.itemName)

            is MealPlannerIntent.OnChangeDetailServings -> _state.update {
                it.copy(detailServingsOverride = intent.servings.coerceIn(1, 10))
            }

            is MealPlannerIntent.OnToggleGroceryItem -> toggleGroceryItem(intent.key)
            is MealPlannerIntent.OnSetGroceryOwnedAmount -> setGroceryOwnedAmount(intent.key, intent.ownedAmount)
            is MealPlannerIntent.OnAddCustomGroceryItem -> addCustomGroceryItem(intent.item)
            is MealPlannerIntent.OnRemoveCustomGroceryItem -> removeCustomGroceryItem(intent.item)
            is MealPlannerIntent.OnSendGroceryToPlanora -> sendGroceryToPlanora(intent.launcher)

            MealPlannerIntent.OnOpenQuotaInfo -> {
                val quota = resolveCurrentQuota()
                _state.update {
                    it.copy(
                        weeklyQuota = quota,
                        proQuotaPromptAction = MealPlannerQuotaAction.INFO
                    )
                }
            }
            MealPlannerIntent.OnDismissProQuotaPrompt -> _state.update {
                it.copy(proQuotaPromptAction = null)
            }
            MealPlannerIntent.OnUpgradeToProFromQuotaPrompt -> {
                _state.update { it.copy(proQuotaPromptAction = null) }
                viewModelScope.launch {
                    _effects.send(MealPlannerEffect.OpenPremium("meal_planner_quota"))
                }
            }
        }
    }

    private fun handleBackPress() {
        val current = _state.value
        when (current.mode) {
            MealPlannerMode.RECIPE_DETAIL -> _state.update { it.copy(mode = current.detailReturnMode) }
            MealPlannerMode.SEASONAL_PRODUCE -> _state.update { it.copy(mode = current.seasonalReturnMode) }
            MealPlannerMode.GROCERY_LIST,
            MealPlannerMode.FAVORITES -> _state.update { it.copy(mode = MealPlannerMode.WEEKLY_PLAN) }
            MealPlannerMode.GENERATING -> {
                generationJob?.cancel()
                _state.update {
                    it.copy(mode = MealPlannerMode.WIZARD, wizardStep = MealWizardStep.KITCHEN_APPLIANCES)
                }
            }
            MealPlannerMode.WIZARD -> {
                if (current.wizardStep != MealWizardStep.SERVINGS_AND_MEALS) {
                    previousWizardStep()
                } else if (current.activePlan != null) {
                    _state.update { it.copy(mode = MealPlannerMode.WEEKLY_PLAN) }
                } else {
                    viewModelScope.launch { _effects.send(MealPlannerEffect.ClosePlanner) }
                }
            }
            MealPlannerMode.WEEKLY_PLAN -> {
                viewModelScope.launch { _effects.send(MealPlannerEffect.ClosePlanner) }
            }
        }
    }

    private fun startNewWizard() {
        val quota = resolveCurrentQuota()
        if (!quota.canCreateNewPlan) {
            _state.update {
                it.copy(
                    weeklyQuota = quota,
                    proQuotaPromptAction = MealPlannerQuotaAction.NEW_PLAN
                )
            }
            return
        }
        val currentMonth = SeasonalProduceCatalog.currentMonthFromIso(getTodayIso())
        _state.update { current ->
            current.copy(
                mode = MealPlannerMode.WIZARD,
                wizardStep = MealWizardStep.SERVINGS_AND_MEALS,
                currentCalendarMonth = currentMonth,
                selectedSeasonalMonth = currentMonth,
                swipeIndex = 0,
                swipeHistory = emptyList(),
                swipeCategories = SwipeFoodCategoryCatalog.all,
                weeklyQuota = quota
            )
        }
    }

    private fun advanceWizardStep() {
        val current = _state.value
        when (current.wizardStep) {
            MealWizardStep.SERVINGS_AND_MEALS -> {
                if (current.selectedSlots.isEmpty()) {
                    emitToast(trEn("Lütfen en az 1 öğün seçin.", "Please select at least 1 meal slot."))
                    return
                }
                _state.update {
                    it.copy(
                        wizardStep = MealWizardStep.STYLE_AND_SWIPE,
                        swipeIndex = 0,
                        swipeHistory = emptyList()
                    )
                }
            }
            MealWizardStep.STYLE_AND_SWIPE -> {
                _state.update { it.copy(wizardStep = MealWizardStep.ALLERGENS_AND_DISLIKES) }
            }
            MealWizardStep.ALLERGENS_AND_DISLIKES -> {
                _state.update { it.copy(wizardStep = MealWizardStep.KITCHEN_APPLIANCES) }
            }
            MealWizardStep.KITCHEN_APPLIANCES -> {
                startPlanGeneration()
            }
        }
    }

    private fun previousWizardStep() {
        val current = _state.value
        val prev = when (current.wizardStep) {
            MealWizardStep.SERVINGS_AND_MEALS -> MealWizardStep.SERVINGS_AND_MEALS
            MealWizardStep.STYLE_AND_SWIPE -> MealWizardStep.SERVINGS_AND_MEALS
            MealWizardStep.ALLERGENS_AND_DISLIKES -> MealWizardStep.STYLE_AND_SWIPE
            MealWizardStep.KITCHEN_APPLIANCES -> MealWizardStep.ALLERGENS_AND_DISLIKES
        }
        _state.update { it.copy(wizardStep = prev) }
    }

    private fun toggleMealSlot(slot: MealSlotType) {
        _state.update { current ->
            val updated = current.selectedSlots.toMutableSet()
            if (slot in updated) {
                if (updated.size > 1) updated.remove(slot)
            } else {
                updated.add(slot)
            }
            current.copy(selectedSlots = updated)
        }
    }

    private fun toggleStyleTag(tag: com.yusufteker.healthtrack.core.model.WeeklyStyleTag) {
        _state.update { current ->
            val updated = current.selectedStyles.toMutableSet()
            if (tag in updated) updated.remove(tag) else updated.add(tag)
            current.copy(selectedStyles = updated)
        }
    }

    private fun handleSwipeCategory(categoryId: String, liked: Boolean) {
        _state.update { current ->
            val newLiked = if (liked) current.likedCategoryIds + categoryId else current.likedCategoryIds - categoryId
            val newDisliked = if (!liked) current.dislikedCategoryIds + categoryId else current.dislikedCategoryIds - categoryId
            val nextIndex = (current.swipeIndex + 1).coerceAtMost(current.swipeCategories.size)
            current.copy(
                swipeIndex = nextIndex,
                swipeHistory = current.swipeHistory + SwipeDecision(categoryId, liked),
                likedCategoryIds = newLiked,
                dislikedCategoryIds = newDisliked,
                hasSavedSwipePreferences = current.hasSavedSwipePreferences || nextIndex >= current.swipeCategories.size
            )
        }
    }

    private fun undoLastSwipe() {
        _state.update { current ->
            val last = current.swipeHistory.lastOrNull() ?: return@update current
            val trimmedHistory = current.swipeHistory.dropLast(1)
            current.copy(
                swipeIndex = (current.swipeIndex - 1).coerceAtLeast(0),
                swipeHistory = trimmedHistory,
                likedCategoryIds = current.likedCategoryIds - last.categoryId,
                dislikedCategoryIds = current.dislikedCategoryIds - last.categoryId
            )
        }
    }

    private fun resetSwipeDeck() {
        _state.update {
            it.copy(
                swipeIndex = 0,
                swipeHistory = emptyList(),
                likedCategoryIds = emptySet(),
                dislikedCategoryIds = emptySet()
            )
        }
    }

    private fun toggleExcludedIngredient(key: String) {
        val normalized = MealPreferencesCatalog.normalizeKey(key, MealPreferencesCatalog.allergyPresets)
        if (normalized.isBlank()) return
        val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: -1
        _state.update { current ->
            val updated = if (normalized in current.excludedIngredients) {
                current.excludedIngredients - normalized
            } else {
                current.excludedIngredients + normalized
            }
            tokenStorage.nutrition.setExcludedFoodIngredients(updated, userId)
            current.copy(excludedIngredients = updated)
        }
    }

    private fun addCustomExcludedIngredient(raw: String) {
        val normalized = MealPreferencesCatalog.normalizeKey(raw, MealPreferencesCatalog.allergyPresets)
        if (normalized.isBlank()) return
        val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: -1
        _state.update { current ->
            val updated = current.excludedIngredients + normalized
            tokenStorage.nutrition.setExcludedFoodIngredients(updated, userId)
            current.copy(excludedIngredients = updated)
        }
    }

    private fun toggleAppliance(appliance: KitchenAppliance) {
        _state.update { current ->
            val updated = current.selectedAppliances.toMutableSet()
            if (appliance in updated) updated.remove(appliance) else updated.add(appliance)
            current.copy(selectedAppliances = updated)
        }
    }

    private fun startPlanGeneration() {
        val preCheckQuota = resolveCurrentQuota()
        if (!preCheckQuota.canCreateNewPlan) {
            _state.update {
                it.copy(
                    weeklyQuota = preCheckQuota,
                    proQuotaPromptAction = MealPlannerQuotaAction.NEW_PLAN
                )
            }
            return
        }

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            val snapshot = _state.value
            val userId = currentUserId()

            _state.update {
                it.copy(
                    mode = MealPlannerMode.GENERATING,
                    generationCompletedSteps = 0
                )
            }

            // Save preferences immediately (local-first)
            val prefs = MealPlannerPreferences(
                userId = userId,
                servingsCount = snapshot.servingsCount,
                selectedSlots = snapshot.selectedSlots.toList(),
                selectedStyles = snapshot.selectedStyles.toList(),
                likedCategoryIds = snapshot.likedCategoryIds.toList(),
                dislikedCategoryIds = snapshot.dislikedCategoryIds.toList(),
                selectedAppliances = snapshot.selectedAppliances.toList(),
                hasCompletedSwipe = true,
                favoriteRecipeIds = snapshot.favoriteRecipeIds.toList(),
                preferSeasonalProduce = snapshot.preferSeasonalProduce,
                updatedAt = currentTimeMillis()
            )
            database.saveMealPlannerPreferences(prefs)

            // Generate 7-day plan dynamically in background while avoiding stale repeats
            generationSeed += 1
            val previousIds = snapshot.activePlan?.days
                ?.flatMap { it.meals }
                ?.map { it.recipeId }
                ?.toSet()
                .orEmpty()
            val freshSeed = ((currentTimeMillis() xor (generationSeed.toLong() * 0x9E3779B9L)) and 0x7FFFFFFFL).toInt()
            rejectedSwapIdsBySlot.clear()

            val generatedPlan = WeeklyMealPlanGenerator.generate(
                WeeklyPlanRequest(
                    userId = userId,
                    weekAnchorDateIso = getTodayIso(),
                    servingsCount = snapshot.servingsCount,
                    selectedSlots = snapshot.selectedSlots.toList(),
                    fitnessGoal = snapshot.fitnessGoal,
                    dailyCalorieTarget = snapshot.dailyCalorieTarget,
                    dailyProteinTargetG = snapshot.dailyProteinTargetG,
                    selectedStyles = snapshot.selectedStyles,
                    likedCategoryIds = snapshot.likedCategoryIds,
                    dislikedCategoryIds = snapshot.dislikedCategoryIds,
                    excludedIngredients = snapshot.excludedIngredients,
                    selectedAppliances = snapshot.selectedAppliances,
                    seedOffset = freshSeed,
                    previousPlanRecipeIds = previousIds,
                    preferSeasonalProduce = snapshot.preferSeasonalProduce
                )
            )
            database.saveWeeklyMealPlan(generatedPlan)
            val updatedQuota = tokenStorage.nutrition.recordMealPlannerPlanGeneration(
                userId = userId,
                todayIso = getTodayIso()
            )

            // Staggered ~500ms checklist reveal animation (6 rows: Goal, Protein, Calories, Meals, Servings, Kitchen)
            for (step in 1..6) {
                delay(520L)
                _state.update { it.copy(generationCompletedSteps = step) }
            }
            delay(420L)

            val todayIso = getTodayIso()
            val todayDayIndex = generatedPlan.days.indexOfFirst { it.dateIso == todayIso }
                .takeIf { it >= 0 } ?: 0
            val grocery = WeeklyGroceryAggregator.aggregate(
                plan = generatedPlan,
                language = LocalizationManager.currentLanguage
            )

            _state.update {
                it.copy(
                    mode = MealPlannerMode.WEEKLY_PLAN,
                    activePlan = generatedPlan,
                    selectedDayIndex = todayDayIndex,
                    groceryItems = grocery,
                    hasSavedSwipePreferences = true,
                    weeklyQuota = updatedQuota
                )
            }
        }
    }

    private fun swapMeal(dayIndex: Int, slot: MealSlotType, currentRecipeId: String) {
        val current = _state.value
        val plan = current.activePlan ?: return
        val quota = resolveCurrentQuota(existingPlanWeekStartIso = plan.weekStartIso)
        if (!quota.canSwapMeal) {
            _state.update {
                it.copy(
                    weeklyQuota = quota,
                    proQuotaPromptAction = MealPlannerQuotaAction.SWAP_MEAL
                )
            }
            return
        }
        val rejectedForSlot = rejectedSwapIdsBySlot.getOrPut(dayIndex to slot) { mutableSetOf() }
        rejectedForSlot.add(currentRecipeId)
        generationSeed += 1
        val swapSeed = ((currentTimeMillis() xor (generationSeed.toLong() * 31L)) and 0x7FFFFFFFL).toInt()
        val replacement = WeeklyMealPlanGenerator.suggestSwapRecipe(
            plan = plan,
            dayIndex = dayIndex,
            slot = slot,
            currentRecipeId = currentRecipeId,
            excludedIngredients = current.excludedIngredients,
            likedCategoryIds = current.likedCategoryIds,
            dislikedCategoryIds = current.dislikedCategoryIds,
            selectedStyles = current.selectedStyles,
            recentlyRejectedIds = rejectedForSlot,
            seed = swapSeed
        )
        if (replacement == null) {
            emitToast(trEn("Bu filtrelerle alternatif tarif bulunamadı.", "No alternative recipe matched your filters."))
            return
        }

        val newMultiplier = WeeklyMealPlanGenerator.computeSlotPortionMultiplier(
            plan = plan,
            slot = slot,
            recipeCalories = replacement.caloriesPerServing
        )
        val updatedDays = plan.days.map { day ->
            if (day.dayIndex != dayIndex) day
            else day.copy(
                meals = day.meals.map { meal ->
                    if (meal.slot == slot && meal.recipeId == currentRecipeId) {
                        meal.copy(
                            recipeId = replacement.id,
                            portionMultiplier = newMultiplier,
                            isLoggedToDiary = false
                        )
                    } else meal
                }
            )
        }
        val updatedPlan = plan.copy(days = updatedDays, updatedAt = currentTimeMillis())
        persistUpdatedPlan(updatedPlan)
        val updatedQuota = tokenStorage.nutrition.recordMealPlannerSwap(
            userId = currentUserId(),
            todayIso = getTodayIso()
        )
        _state.update { it.copy(weeklyQuota = updatedQuota) }
        emitToast(
            trEn(
                "Öğün değiştirildi: ${replacement.titleTr}",
                "Swapped to: ${replacement.titleEn}"
            )
        )
    }

    private fun logMealToDiary(dayIndex: Int?, slot: MealSlotType, recipeId: String) {
        val current = _state.value
        val recipe = current.recipesById[recipeId] ?: return
        val plannedMeal = dayIndex?.let { idx ->
            current.activePlan?.days
                ?.firstOrNull { it.dayIndex == idx }
                ?.meals
                ?.firstOrNull { it.slot == slot && it.recipeId == recipeId }
        }

        viewModelScope.launch {
            val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: -1
            val now = currentTimeMillis()
            val targetDate = getTodayIso()
            val lang = LocalizationManager.currentLanguage
            val newItem = recipe.toFoodItem(
                slot = slot,
                portionMultiplier = plannedMeal?.portionMultiplier ?: 1.0,
                language = lang,
                loggedAt = now
            ).copy(id = "mp_${recipe.id}_$now")

            val existingLog = database.observeFoods(userId, targetDate)
                .firstOrNull()
                ?.firstOrNull { !it.isDeleted }
            val updatedItems = (existingLog?.items.orEmpty()) + newItem
            val updatedTotalCalories = updatedItems.sumOf { it.calories }
            val updatedRawText = listOfNotNull(
                existingLog?.rawText?.takeIf { it.isNotBlank() },
                newItem.name
            ).joinToString(", ")

            val foodLog = existingLog?.copy(
                rawText = updatedRawText,
                items = updatedItems,
                totalCalories = updatedTotalCalories,
                updatedAt = now,
                isDeleted = false,
                syncStatus = SyncStatus.PENDING
            ) ?: FoodLog(
                id = "food_${userId}_${targetDate}_$now",
                userId = userId,
                date = targetDate,
                rawText = newItem.name,
                summary = newItem.name,
                totalCalories = updatedTotalCalories,
                items = updatedItems,
                createdAt = now,
                updatedAt = now,
                isDeleted = false,
                syncStatus = SyncStatus.PENDING
            )

            database.upsertFood(foodLog)

            emitToast(
                trEn(
                    "✓ \"${recipe.titleTr}\" bugünkü günlüğe eklendi!",
                    "✓ Added \"${recipe.titleEn}\" to today's diary!"
                )
            )
        }
    }

    private fun toggleFavoriteRecipe(recipeId: String) {
        val current = _state.value
        val recipe = current.recipesById[recipeId] ?: return
        val wasFavorite = recipeId in current.favoriteRecipeIds
        val updatedFavorites = if (wasFavorite) {
            current.favoriteRecipeIds - recipeId
        } else {
            current.favoriteRecipeIds + recipeId
        }
        _state.update { it.copy(favoriteRecipeIds = updatedFavorites) }

        val userId = tokenStorage.getUserId().takeIf { it != 0 } ?: -1
        viewModelScope.launch {
            val existingPrefs = database.getMealPlannerPreferencesSync(userId)
            val snapshot = _state.value
            val prefsToSave = (existingPrefs ?: MealPlannerPreferences(
                userId = userId,
                servingsCount = snapshot.servingsCount,
                selectedSlots = snapshot.selectedSlots.toList(),
                selectedStyles = snapshot.selectedStyles.toList(),
                likedCategoryIds = snapshot.likedCategoryIds.toList(),
                dislikedCategoryIds = snapshot.dislikedCategoryIds.toList(),
                selectedAppliances = snapshot.selectedAppliances.toList(),
                hasCompletedSwipe = snapshot.hasSavedSwipePreferences,
                preferSeasonalProduce = snapshot.preferSeasonalProduce
            )).copy(
                favoriteRecipeIds = updatedFavorites.toList(),
                updatedAt = currentTimeMillis()
            )
            database.saveMealPlannerPreferences(prefsToSave)
        }

        emitToast(
            if (wasFavorite) {
                trEn(
                    "\"${recipe.titleTr}\" favorilerden çıkarıldı.",
                    "Removed \"${recipe.titleEn}\" from favorites."
                )
            } else {
                trEn(
                    "❤️ \"${recipe.titleTr}\" favorilere eklendi!",
                    "❤️ Added \"${recipe.titleEn}\" to favorites!"
                )
            }
        )
    }

    private fun addSeasonalProduceToGrocery(itemName: String) {
        val clean = itemName.trim()
        if (clean.isEmpty()) return
        val plan = _state.value.activePlan
        if (plan == null) {
            emitToast(trEn("Önce bir haftalık plan oluşturun.", "Create a weekly plan first."))
            return
        }
        if (plan.customGroceryItems.any { it.equals(clean, ignoreCase = true) }) {
            emitToast(
                trEn(
                    "\"$clean\" zaten alışveriş listende.",
                    "\"$clean\" is already on your grocery list."
                )
            )
            return
        }
        persistUpdatedPlan(
            plan.copy(
                customGroceryItems = plan.customGroceryItems + clean,
                updatedAt = currentTimeMillis()
            )
        )
        emitToast(
            trEn(
                "\"$clean\" alışveriş listesine eklendi!",
                "Added \"$clean\" to grocery list!"
            )
        )
    }

    private fun toggleGroceryItem(key: String) {
        val current = _state.value
        val plan = current.activePlan ?: return
        val item = current.groceryItems.firstOrNull { it.key == key }
        val updatedChecked = plan.checkedGroceryKeys.toMutableSet()
        val updatedOwned = plan.ownedGroceryAmounts.toMutableMap()

        if (item != null && (item.isChecked || item.isFullyOwned)) {
            updatedChecked.remove(key)
            updatedOwned.remove(key)
        } else {
            updatedChecked.add(key)
        }
        persistUpdatedPlan(
            plan.copy(
                checkedGroceryKeys = updatedChecked,
                ownedGroceryAmounts = updatedOwned,
                updatedAt = currentTimeMillis()
            )
        )
    }

    private fun setGroceryOwnedAmount(key: String, ownedAmount: Double) {
        val current = _state.value
        val plan = current.activePlan ?: return
        val item = current.groceryItems.firstOrNull { it.key == key } ?: return
        val snapped = WeeklyGroceryAggregator.snapOwnedAmount(
            rawAmount = ownedAmount,
            totalAmount = item.totalAmount,
            unit = item.unit
        )
        val updatedOwned = plan.ownedGroceryAmounts.toMutableMap()
        if (snapped <= 0.001) {
            updatedOwned.remove(key)
        } else {
            updatedOwned[key] = snapped
        }
        val updatedChecked = if (snapped < item.totalAmount - 0.001) {
            plan.checkedGroceryKeys - key
        } else {
            plan.checkedGroceryKeys
        }
        persistUpdatedPlan(
            plan.copy(
                checkedGroceryKeys = updatedChecked,
                ownedGroceryAmounts = updatedOwned,
                updatedAt = currentTimeMillis()
            )
        )
    }

    private fun addCustomGroceryItem(raw: String) {
        val clean = raw.trim()
        if (clean.isEmpty()) return
        val plan = _state.value.activePlan ?: return
        if (plan.customGroceryItems.any { it.equals(clean, ignoreCase = true) }) return
        persistUpdatedPlan(
            plan.copy(
                customGroceryItems = plan.customGroceryItems + clean,
                updatedAt = currentTimeMillis()
            )
        )
    }

    private fun removeCustomGroceryItem(item: String) {
        val plan = _state.value.activePlan ?: return
        persistUpdatedPlan(
            plan.copy(
                customGroceryItems = plan.customGroceryItems - item,
                updatedAt = currentTimeMillis()
            )
        )
    }

    private fun sendGroceryToPlanora(launcher: ExternalAppLauncher) {
        val current = _state.value
        val plan = current.activePlan ?: return
        val remaining = current.groceryItems
            .filterNot { it.isReady }
            .map { "${it.displayName} (${it.formattedRemainingAmount})" } + plan.customGroceryItems

        if (remaining.isEmpty()) {
            emitToast(trEn("Gönderilecek açık market ürünü kalmadı.", "No unchecked grocery items to send."))
            return
        }

        val title = trEn(
            "Haftalık Market Listesi (${plan.servingsCount} Kişilik)",
            "Weekly Grocery List (${plan.servingsCount} Servings)"
        )
        val success = launcher.sendToPlanoraTodo(title, remaining)
        emitToast(
            if (success) {
                trEn("Haftalık liste Planora'ya gönderildi!", "Weekly grocery list sent to Planora!")
            } else {
                trEn("Planora uygulaması bulunamadı.", "Planora app not found on device.")
            }
        )
    }

    private fun persistUpdatedPlan(updatedPlan: WeeklyMealPlan) {
        val grocery = WeeklyGroceryAggregator.aggregate(
            plan = updatedPlan,
            language = LocalizationManager.currentLanguage
        )
        _state.update {
            it.copy(
                activePlan = updatedPlan,
                groceryItems = grocery
            )
        }
        viewModelScope.launch {
            database.saveWeeklyMealPlan(updatedPlan)
        }
    }

    private fun emitToast(message: String) {
        viewModelScope.launch {
            _effects.send(MealPlannerEffect.ShowToast(message))
        }
    }
}
