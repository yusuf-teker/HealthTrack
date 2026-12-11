package com.yusufteker.healthtrack.feature.food.presentation

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.core.network.AiQuotaExceededException
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.network.formatActionableApiError
import com.yusufteker.healthtrack.core.sync.BioTelemetryScoreEngine
import com.yusufteker.healthtrack.core.sync.DailyMealPlanEngine
import com.yusufteker.healthtrack.core.sync.MealRoutineEngine
import com.yusufteker.healthtrack.core.sync.MealRoutineSuggestion
import com.yusufteker.healthtrack.core.sync.QuickShortcutsResolver
import com.yusufteker.healthtrack.core.sync.SmartMealEngine
import com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.utils.ExternalAppLauncher
import com.yusufteker.healthtrack.core.utils.FoodPortionScaler
import com.yusufteker.healthtrack.core.utils.MealSlotResolver
import com.yusufteker.healthtrack.core.utils.getCurrentLocalHourAndMinute
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class FoodViewModel(
    private val database: HealthDatabase,
    private val apiClient: HealthApiClient,
    private val tokenStorage: TokenStorage,
    private val syncEngine: SyncEngine,
    private val dailyMealPlanEngine: DailyMealPlanEngine
) : ViewModel() {

    private val profilePrefs = tokenStorage.profile
    private val popupPrefs = tokenStorage.popups
    private val deviceSyncPrefs = tokenStorage.deviceSync
    private val nutritionPrefs = tokenStorage.nutrition

    private val _state = MutableStateFlow(
        FoodState(
            fitnessGoal = profilePrefs.getFitnessGoal(),
            isDailyMealSuggestionBannerVisible = popupPrefs.getDailyMealPlanDismissedDate() != getTodayIso(),
            restModeConfig = nutritionPrefs.getRestModeConfig()
        )
    )
    val state: StateFlow<FoodState> = _state.asStateFlow()

    private val _effects = Channel<FoodEffect>(Channel.BUFFERED)
    val effects: Flow<FoodEffect> = _effects.receiveAsFlow()

    private var foodObservationJob: Job? = null
    private var goalObservationJob: Job? = null
    private var weightObservationJob: Job? = null
    private var customFoodsObservationJob: Job? = null
    private var favoriteFoodsObservationJob: Job? = null
    private var allFoodsObservationJob: Job? = null
    private var waterObservationJob: Job? = null
    private var workoutObservationJob: Job? = null
    private var dailyMealPlanObservationJob: Job? = null
    private var aiCalculationJob: Job? = null
    private var undoExpiryJob: Job? = null

    private var cachedWeights: List<WeightEntry> = emptyList()
    private var cachedAllFoodLogs: List<FoodLog> = emptyList()
    private var cachedRecent3DaysFoodNames: Set<String> = emptySet()
    private var cachedSleepRecords: List<DeviceSleepRecord> = deviceSyncPrefs.getSleepRecords()
    private var cachedYesterdayBurnedCalories: Int = 0

    private fun recomputeBioTelemetry(current: FoodState): FoodState {
        val pro = current.items.sumOf { it.proteinG }
        val carbs = current.items.sumOf { it.carbsG }
        val fat = current.items.sumOf { it.fatG }
        val fiber = current.items.sumOf { it.fiberG }
        val waterMl = current.waterEntry?.amountMl ?: 0

        val nutritionScore = BioTelemetryScoreEngine.calculateNutritionScore(
            consumedCalories = current.totalCalories,
            targetCalories = current.nutritionGoal.calories,
            proteinG = pro,
            proteinTargetG = current.effectiveProteinTarget,
            carbsG = carbs,
            carbsTargetG = current.nutritionGoal.carbsG,
            fatG = fat,
            fatTargetG = current.nutritionGoal.fatG,
            fiberG = fiber,
            fiberTargetG = current.nutritionGoal.fiberG,
            waterMl = waterMl,
            waterTargetMl = current.dynamicWaterTargetMl
        )

        val sleepRecord = cachedSleepRecords.firstOrNull { it.date == current.selectedDate }
        val sleepScore = sleepRecord?.let { BioTelemetryScoreEngine.calculateSleepScore(it) }

        val (nowHour, nowMinute) = getCurrentLocalHourAndMinute()
        val energyBank = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = sleepScore,
            burnedCalories = current.burnedCalories,
            workoutDurationMinutes = current.workoutDurationMinutes,
            yesterdayBurnedCalories = cachedYesterdayBurnedCalories,
            nutritionScore = nutritionScore,
            waterMl = waterMl,
            waterTargetMl = current.dynamicWaterTargetMl,
            currentHour = nowHour,
            currentMinute = nowMinute,
            isToday = current.selectedDate == getTodayIso()
        )

        return current.copy(
            nutritionScore = nutritionScore,
            sleepScore = sleepScore,
            energyBank = energyBank
        )
    }

    private fun recomputeRecent3DaysFoodNames(selectedDate: String) {
        val cutoffDate = shiftDateIso(selectedDate, -3)
        cachedRecent3DaysFoodNames = cachedAllFoodLogs
            .filter { it.date in cutoffDate..<selectedDate }
            .flatMap { it.items }
            .map { it.name.trim().lowercase() }
            .toSet()
    }

    private fun resolveYesterdayItemsFor(selectedDate: String): List<FoodItem> {
        val yesterdayIso = shiftDateIso(selectedDate, -1)
        val raw = cachedAllFoodLogs
            .filter { !it.isDeleted && it.date == yesterdayIso }
            .flatMap { it.items }
            .filter { it.name.isNotBlank() }
        return mergeDuplicateFoodItems(raw)
    }

    private fun computeYesterdayItemsBySlot(yesterdayItems: List<FoodItem>): Map<MealSlotType, List<FoodItem>> {
        if (yesterdayItems.isEmpty()) return emptyMap()
        return yesterdayItems.groupBy { MealSlotResolver.resolveItemSlot(it) }
    }

    private fun computeRoutineSuggestion(
        selectedDate: String,
        activeSlot: MealSlotType,
        currentItems: List<FoodItem>,
        dismissedSlotKey: String?
    ): MealRoutineSuggestion? {
        val slotKey = "$selectedDate|${activeSlot.name}"
        if (dismissedSlotKey == slotKey) return null
        val todaySlotItems = currentItems.filter { MealSlotResolver.resolveItemSlot(it) == activeSlot }
        return MealRoutineEngine.buildSuggestion(
            allFoodLogs = cachedAllFoodLogs,
            selectedDate = selectedDate,
            activeSlot = activeSlot,
            todayItemsInSlot = todaySlotItems
        )
    }

    private data class DayWeightInfo(
        val weightKg: Double?,
        val isExactForDate: Boolean,
        val recordDate: String?,
        val targetProtein: Double
    )

    private fun resolveDayWeightAndProtein(date: String): DayWeightInfo {
        val fitnessGoal = profilePrefs.getFitnessGoal()
        val fallbackBodyFat = cachedWeights
            .filter { it.date <= date && it.bodyFatPercent != null }
            .maxByOrNull { it.date }
            ?.bodyFatPercent
            ?: cachedWeights.filter { it.bodyFatPercent != null }.maxByOrNull { it.date }?.bodyFatPercent
        val exactEntry = cachedWeights.firstOrNull { it.date == date }
        if (exactEntry != null) {
            val targetProtein = calculateProteinTarget(exactEntry.weightKg, fitnessGoal, exactEntry.bodyFatPercent ?: fallbackBodyFat)
            return DayWeightInfo(
                weightKg = exactEntry.weightKg,
                isExactForDate = true,
                recordDate = exactEntry.date,
                targetProtein = targetProtein
            )
        }

        val pastEntry = cachedWeights.filter { it.date <= date }.maxByOrNull { it.date }
        if (pastEntry != null) {
            val targetProtein = calculateProteinTarget(pastEntry.weightKg, fitnessGoal, pastEntry.bodyFatPercent ?: fallbackBodyFat)
            return DayWeightInfo(
                weightKg = pastEntry.weightKg,
                isExactForDate = false,
                recordDate = pastEntry.date,
                targetProtein = targetProtein
            )
        }

        val anyEntry = cachedWeights.minByOrNull { it.date } ?: cachedWeights.maxByOrNull { it.date }
        if (anyEntry != null) {
            val targetProtein = calculateProteinTarget(anyEntry.weightKg, fitnessGoal, anyEntry.bodyFatPercent ?: fallbackBodyFat)
            return DayWeightInfo(
                weightKg = anyEntry.weightKg,
                isExactForDate = false,
                recordDate = anyEntry.date,
                targetProtein = targetProtein
            )
        }

        val profileWeight = profilePrefs.getWeight().takeIf { it > 0.0 }
        val effectiveWeight = profileWeight ?: 70.0
        val targetProtein = calculateProteinTarget(effectiveWeight, fitnessGoal, fallbackBodyFat)
        return DayWeightInfo(
            weightKg = profileWeight,
            isExactForDate = false,
            recordDate = null,
            targetProtein = targetProtein
        )
    }

    init {
        viewModelScope.launch {
            LocalizationManager.languageFlow
                .drop(1)
                .collect {
                    _state.update { current ->
                        current.copy(
                            nutrientBars = calculateBars(
                                current.items,
                                current.nutritionGoal,
                                current.effectiveProteinTarget
                            )
                        )
                    }
                    cachedAiRecipe = null
                    updateSmartMealsAndSynergy()
                }
        }
        viewModelScope.launch {
            tokenStorage.sessionFlow
                .distinctUntilChangedBy { it.hasActiveSession to it.userId }
                .collect { session ->
                    if (session.hasActiveSession && session.userId != 0) {
                        _state.update {
                            it.copy(
                                isGuest = session.isGuest,
                                aiQuota = if (session.isGuest) null else it.aiQuota,
                                excludedIngredients = nutritionPrefs.getExcludedFoodIngredients(session.userId),
                                favoriteIngredients = nutritionPrefs.getFavoriteFoodIngredients(session.userId)
                            )
                        }
                        cachedWeights = database.getWeights(session.userId)
                        observeDataForCurrentDate(session.userId, _state.value.selectedDate)
                        observeGoal(session.userId)
                        observeWeights(session.userId)
                        observeCustomFoods(session.userId)
                        observeFavoriteFoods(session.userId)
                        observeAllFoods(session.userId)
                        observeWaterAndWorkouts(session.userId, _state.value.selectedDate)
                        observeDailyMealPlan(session.userId, _state.value.selectedDate)
                        refreshAiQuota()
                    }
                }
        }
        viewModelScope.launch {
            deviceSyncPrefs.sleepRecordsFlow.collect { records ->
                cachedSleepRecords = records
                _state.update { recomputeBioTelemetry(it) }
            }
        }
        viewModelScope.launch {
            combine(
                nutritionPrefs.foodQuickShortcutsFlow,
                LocalizationManager.languageFlow
            ) { config, lang -> config to lang }.collect { (config, lang) ->
                _state.update { current ->
                    current.copy(
                        foodShortcutsConfig = config,
                        quickFoodShortcuts = QuickShortcutsResolver.resolveQuickFoods(
                            allFoods = cachedAllFoodLogs,
                            customFoods = current.customFoods,
                            config = config,
                            language = lang
                        ),
                        quickFoodCandidates = QuickShortcutsResolver.collectFoodCandidates(
                            allFoods = cachedAllFoodLogs,
                            customFoods = current.customFoods,
                            language = lang
                        )
                    )
                }
            }
        }
        viewModelScope.launch {
            nutritionPrefs.restModeFlow.collect { restConfig ->
                _state.update { it.copy(restModeConfig = restConfig) }
            }
        }
        viewModelScope.launch {
            nutritionPrefs.excludedFoodIngredientsFlow.collect { excluded ->
                if (_state.value.excludedIngredients != excluded) {
                    _state.update { it.copy(excludedIngredients = excluded) }
                    updateSmartMealsAndSynergy()
                }
            }
        }
        viewModelScope.launch {
            nutritionPrefs.favoriteFoodIngredientsFlow.collect { favorites ->
                if (_state.value.favoriteIngredients != favorites) {
                    _state.update { it.copy(favoriteIngredients = favorites) }
                    updateSmartMealsAndSynergy()
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                _state.update { current ->
                    if (current.selectedDate == getTodayIso()) {
                        recomputeBioTelemetry(current)
                    } else {
                        current
                    }
                }
            }
        }
    }

    private fun guestAiRequiredMessage(): String = trEn(
        "AI analizini kullanmak için ücretsiz hesap oluşturun veya giriş yapın (günlük 3 ücretsiz AI hakkı).",
        "Create a free account or sign in to use AI analysis (includes 3 free daily AI analyses)."
    )

    private fun refreshAiQuota() {
        val hasCustomKey = !profilePrefs.getCustomGeminiApiKey().isNullOrBlank()
        val isGuest = tokenStorage.isGuest()
        _state.update {
            it.copy(
                hasCustomGeminiKey = hasCustomKey,
                isGuest = isGuest,
                aiQuota = if (isGuest) null else it.aiQuota
            )
        }
        if (hasCustomKey || !tokenStorage.isAuthenticated()) return
        viewModelScope.launch {
            apiClient.getAiQuota().onSuccess { quota ->
                _state.update { it.copy(aiQuota = quota) }
            }
        }
    }

    fun onIntent(intent: FoodIntent) {
        when (intent) {
            is FoodIntent.OnDateChanged -> {
                val dayWeightInfo = resolveDayWeightAndProtein(intent.newDate)
                val fitnessGoal = profilePrefs.getFitnessGoal()
                val today = getTodayIso()
                val isToday = intent.newDate == today
                val isBannerVisible = isToday && popupPrefs.getDailyMealPlanDismissedDate() != today
                recomputeRecent3DaysFoodNames(intent.newDate)
                val yesterdayItems = resolveYesterdayItemsFor(intent.newDate)
                val yesterdayBySlot = computeYesterdayItemsBySlot(yesterdayItems)
                _state.update { current ->
                    val routine = computeRoutineSuggestion(
                        selectedDate = intent.newDate,
                        activeSlot = current.selectedMealSlot,
                        currentItems = emptyList(),
                        dismissedSlotKey = current.dismissedRoutineSlotKey
                    )
                    recomputeBioTelemetry(
                        current.copy(
                            selectedDate = intent.newDate,
                            rawText = "",
                            fitnessGoal = fitnessGoal,
                            selectedDateWeightKg = dayWeightInfo.weightKg,
                            isWeightExactForDate = dayWeightInfo.isExactForDate,
                            weightRecordDate = dayWeightInfo.recordDate,
                            effectiveProteinTarget = dayWeightInfo.targetProtein,
                            currentFoodLog = null,
                            items = emptyList(),
                            totalCalories = 0,
                            burnedCalories = 0,
                            workoutDurationMinutes = 0,
                            addedMealSlotTypes = emptySet(),
                            summary = null,
                            nutrientBars = calculateBars(emptyList(), current.nutritionGoal, dayWeightInfo.targetProtein),
                            isDailyMealSuggestionBannerVisible = isBannerVisible,
                            yesterdayItems = yesterdayItems,
                            yesterdayTotalCalories = yesterdayItems.sumOf { it.calories },
                            yesterdayItemsBySlot = yesterdayBySlot,
                            routineSuggestion = routine
                        )
                    )
                }
                val userId = tokenStorage.getUserId()
                if (userId != 0) {
                    observeDataForCurrentDate(userId, intent.newDate)
                    observeWaterAndWorkouts(userId, intent.newDate)
                    observeDailyMealPlan(userId, intent.newDate)
                }
            }
            is FoodIntent.OnRawTextChanged -> _state.update { it.copy(rawText = intent.text) }
            is FoodIntent.OnCalculateAiClicked -> calculateWithAi()
            is FoodIntent.OnCancelAiCalculation -> cancelAiCalculation()
            is FoodIntent.OnSaveManualClicked -> saveManualLog()
            is FoodIntent.OnRemoveItem -> removeItem(intent.itemId)
            is FoodIntent.OnUndoRemoveItem -> undoRemoveItem()
            is FoodIntent.OnDismissUndoRemove -> dismissUndoRemove()
            is FoodIntent.OnUpdateFoodItem -> updateFoodItem(intent.itemId, intent.updatedItem)
            is FoodIntent.OnScaleFoodItem -> scaleFoodItem(intent.itemId, intent.multiplier)
            is FoodIntent.OnSelectMealSlot -> selectMealSlot(intent.slot)
            is FoodIntent.OnApplyRoutineSuggestion -> applyRoutineSuggestion()
            is FoodIntent.OnDismissRoutineSuggestion -> dismissRoutineSuggestion()
            is FoodIntent.OnRepeatYesterdayMealSlot -> repeatYesterdayMealSlot(intent.slot)
            is FoodIntent.OnClearFoodLog -> clearCurrentLog()
            is FoodIntent.OnAddItem -> addItem(
                intent.name,
                intent.portion,
                intent.calories,
                intent.proteinG,
                intent.carbsG,
                intent.fatG,
                intent.fiberG,
                intent.micronutrients,
                intent.iconKey,
                intent.mealSlot
            )
            is FoodIntent.OnAddMultipleItems -> addMultipleItems(intent.items, intent.summaryNote)
            is FoodIntent.OnQuickRepeatFoodItem -> quickRepeatFoodItem(intent.item)
            is FoodIntent.OnRepeatYesterdayAllMeals -> repeatYesterdayAllMeals()
            is FoodIntent.OnOpenEditGoalsDialog -> {
                val goal = _state.value.nutritionGoal
                val currentFitnessGoal = if (goal.updatedAt > 0L && goal.fitnessGoal.isNotBlank()) {
                    goal.parsedFitnessGoal
                } else if (goal.fitnessGoal.isNotBlank() && goal.fitnessGoal != FitnessGoal.MAINTAIN.id) {
                    goal.parsedFitnessGoal
                } else {
                    profilePrefs.getFitnessGoal()
                }
                _state.update {
                    it.copy(
                        isEditGoalsDialogOpen = true,
                        fitnessGoal = currentFitnessGoal,
                        nutritionGoal = goal.copy(
                            heightCm = goal.heightCm ?: profilePrefs.getHeight().takeIf { h -> h > 0.0 },
                            age = goal.age ?: profilePrefs.getAge().takeIf { a -> a > 0 },
                            gender = goal.gender ?: profilePrefs.getGender().takeIf { g -> g.isNotBlank() }
                        )
                    )
                }
            }
            is FoodIntent.OnCloseEditGoalsDialog -> _state.update { it.copy(isEditGoalsDialogOpen = false) }
            is FoodIntent.OnSaveGoals -> saveGoals(intent.goal, intent.fitnessGoal)
            is FoodIntent.OnDismissInfoMessage -> _state.update { it.copy(infoMessage = null) }
            is FoodIntent.OnDismissErrorMessage -> _state.update { it.copy(errorMessage = null) }
            is FoodIntent.OnDismissAiReview -> _state.update {
                it.copy(
                    isAiReviewSheetOpen = false,
                    pendingAiResult = null,
                    lastScannedPhotoBitmap = null
                )
            }
            is FoodIntent.OnConfirmAiReview -> confirmAiReview(intent.items)
            is FoodIntent.OnToggleFavoriteFood -> toggleFavorite(intent.foodId)
            is FoodIntent.OnHideFrequentFood -> hideFrequentFood(intent.foodName)
            is FoodIntent.OnOpenAddCustomFoodDialog -> _state.update {
                it.copy(
                    isAddCustomFoodDialogOpen = true,
                    customFoodAiResult = null,
                    customFoodAiError = null,
                    isAnalyzingCustomFoodAi = false
                )
            }
            is FoodIntent.OnCloseAddCustomFoodDialog -> _state.update {
                it.copy(
                    isAddCustomFoodDialogOpen = false,
                    customFoodAiResult = null,
                    customFoodAiError = null,
                    isAnalyzingCustomFoodAi = false
                )
            }
            is FoodIntent.OnSaveCustomFood -> saveCustomFood(intent)
            is FoodIntent.OnDeleteCustomFood -> deleteCustomFood(intent.id)
            is FoodIntent.OnUpdateCustomFoodMeta -> updateCustomFoodMeta(intent.id, intent.name, intent.iconKey)
            is FoodIntent.OnAnalyzeCustomFoodAi -> analyzeCustomFoodWithAi(intent.prompt, intent.isMixMode)
            is FoodIntent.OnConsumeCustomFoodAiResult -> _state.update { it.copy(customFoodAiResult = null) }
            is FoodIntent.OnDismissCustomFoodAiError -> _state.update { it.copy(customFoodAiError = null) }

            // ── 2.A: Su & Hidrasyon ──
            is FoodIntent.OnAddWater -> addWater(intent.deltaMl)
            is FoodIntent.OnResetWater -> resetWater()

            // ── 1: Akıllı Öğün & "Ne Yesem?" ──
            is FoodIntent.OnOpenSmartMealSheet -> {
                _state.update { it.copy(isSmartMealSheetOpen = true) }
                updateSmartMealsAndSynergy()
            }
            is FoodIntent.OnCloseSmartMealSheet -> _state.update { it.copy(isSmartMealSheetOpen = false) }
            is FoodIntent.OnToggleSmartMealFilter -> {
                _state.update { current ->
                    when (intent.filterType) {
                        SmartMealFilterType.FROM_USER_DB -> current.copy(isSmartMealFromUserDb = !current.isSmartMealFromUserDb)
                        SmartMealFilterType.QUICK -> current.copy(isSmartMealOnlyQuick = !current.isSmartMealOnlyQuick)
                        SmartMealFilterType.FEW_INGREDIENTS -> current.copy(isSmartMealOnlyFewIngredients = !current.isSmartMealOnlyFewIngredients)
                        SmartMealFilterType.EXCLUDE_RECENT_3_DAYS -> current.copy(isSmartMealExcludeRecent3Days = !current.isSmartMealExcludeRecent3Days)
                        SmartMealFilterType.HIGH_PROTEIN -> current.copy(isSmartMealHighProtein = !current.isSmartMealHighProtein)
                    }
                }
                updateSmartMealsAndSynergy()
            }
            is FoodIntent.OnAddSuggestedMeal -> addSuggestedMeal(intent.meal)
            is FoodIntent.OnRequestCustomAiMealSuggestion -> requestCustomAiMealSuggestion()
            is FoodIntent.OnDismissAiRecipe -> {
                cachedAiRecipe = null
                _state.update { it.copy(latestAiRecipe = null) }
            }
            is FoodIntent.OnToggleExcludedIngredient -> updateExcludedIngredient(intent.ingredient, toggle = true)
            is FoodIntent.OnAddCustomExcludedIngredient -> updateExcludedIngredient(intent.ingredient, toggle = false)
            is FoodIntent.OnToggleFavoriteIngredient -> updateFavoriteIngredient(intent.ingredient, toggle = true)
            is FoodIntent.OnAddCustomFavoriteIngredient -> updateFavoriteIngredient(intent.ingredient, toggle = false)

            // ── 2.B: Besin Sinerjisi & Emilim ──
            is FoodIntent.OnDismissSynergyTip -> {
                _state.update { current ->
                    val updatedDismissed = current.dismissedTipIds + intent.tipId
                    current.copy(
                        dismissedTipIds = updatedDismissed,
                        synergyTips = current.synergyTips.filterNot { it.id == intent.tipId }
                    )
                }
            }

            // ── 2.D: Fotoğraf / Etiket Tarama ──
            is FoodIntent.OnOpenPhotoScanSheet -> _state.update {
                it.copy(
                    isPhotoScanSheetOpen = true,
                    photoScanTarget = intent.initialTarget
                )
            }
            is FoodIntent.OnClosePhotoScanSheet -> _state.update {
                it.copy(
                    isPhotoScanSheetOpen = false,
                    isPhotoScanAnalyzing = false
                )
            }
            is FoodIntent.OnSetPhotoScanTarget -> _state.update { it.copy(photoScanTarget = intent.target) }
            is FoodIntent.OnAnalyzePhotoOrLabel -> analyzePhotoOrLabel(
                textOrPrompt = intent.textOrPrompt,
                imageBase64 = intent.imageBase64,
                target = intent.target,
                customName = intent.customName,
                photoBitmap = intent.photoBitmap
            )
            is FoodIntent.OnLookupBarcode -> lookupBarcodeProduct(intent.barcode, intent.target, intent.customName)
            is FoodIntent.OnSaveAiItemsToInventory -> saveAiItemsToInventory(intent.items)
            is FoodIntent.OnSaveSingleAiItemToInventory -> saveSingleAiItemToInventory(intent.item)
            is FoodIntent.OnSwitchToMenuPicker -> _state.update {
                it.copy(photoScanTarget = FoodScanTarget.MENU)
            }

            // ── Market Listesi & Planora ──
            is FoodIntent.OnOpenGroceryListSheet -> {
                val formattedTitle = if (intent.title.isBlank()) {
                    trEn("Market Alışveriş Listesi", "Grocery Shopping List")
                } else {
                    trEnFmt("Market: {0}", "Grocery: {0}", intent.title)
                }
                _state.update {
                    it.copy(
                        isGroceryListSheetOpen = true,
                        groceryListTitle = formattedTitle,
                        groceryItems = intent.items,
                        selectedGroceryItems = intent.items.toSet()
                    )
                }
            }
            is FoodIntent.OnCloseGroceryListSheet -> _state.update { it.copy(isGroceryListSheetOpen = false) }
            is FoodIntent.OnGroceryTitleChanged -> _state.update { it.copy(groceryListTitle = intent.title) }
            is FoodIntent.OnAddCustomGroceryItem -> {
                val clean = intent.item.trim()
                if (clean.isNotEmpty()) {
                    _state.update { current ->
                        val updatedItems = if (current.groceryItems.contains(clean)) {
                            current.groceryItems
                        } else {
                            current.groceryItems + clean
                        }
                        current.copy(
                            groceryItems = updatedItems,
                            selectedGroceryItems = current.selectedGroceryItems + clean
                        )
                    }
                }
            }
            is FoodIntent.OnToggleGroceryItem -> {
                _state.update { current ->
                    val updated = current.selectedGroceryItems.toMutableSet()
                    if (updated.contains(intent.item)) updated.remove(intent.item) else updated.add(intent.item)
                    current.copy(selectedGroceryItems = updated)
                }
            }
            is FoodIntent.OnSendGroceryToPlanora -> sendGroceryToPlanora(intent.appLauncher)

            // ── Günün Öğün Önerisi (Daily AI Meal Plan) ──
            is FoodIntent.OnOpenDailyMealPlan -> {
                val today = getTodayIso()
                popupPrefs.setDailyMealPlanDismissedDate(today)
                _state.update { it.copy(isDailyMealSuggestionBannerVisible = false, isDailyMealPlanSheetOpen = true) }
                if (_state.value.dailyMealPlan == null || _state.value.dailyMealPlan?.dateIso != _state.value.selectedDate) {
                    generateDailyMealPlan(force = false)
                }
            }
            is FoodIntent.OnCloseDailyMealPlanSheet -> _state.update { it.copy(isDailyMealPlanSheetOpen = false) }
            is FoodIntent.OnDismissDailyMealPlanBanner -> {
                val today = getTodayIso()
                popupPrefs.setDailyMealPlanDismissedDate(today)
                _state.update { it.copy(isDailyMealSuggestionBannerVisible = false) }
            }
            is FoodIntent.OnRegenerateDailyMealPlan -> generateDailyMealPlan(force = true)
            is FoodIntent.OnAddSuggestedMealSlot -> addSuggestedMealSlot(intent.slot)
            is FoodIntent.OnAddEntireDailyMealPlan -> addEntireDailyMealPlan()
            is FoodIntent.OnDismissCalorieLimitWarning -> _state.update { it.copy(calorieLimitWarning = null) }
            is FoodIntent.OnRefreshBioTelemetry -> _state.update { recomputeBioTelemetry(it) }
            is FoodIntent.OnOpenRestModeSheet -> _state.update { it.copy(isRestModeSheetOpen = true) }
            is FoodIntent.OnCloseRestModeSheet -> _state.update { it.copy(isRestModeSheetOpen = false) }
            is FoodIntent.OnActivateRestMode -> {
                val today = getTodayIso()
                val current = nutritionPrefs.getRestModeConfig(today)
                val endIso = intent.durationDays?.let { days ->
                    shiftDateIso(today, (days - 1).coerceAtLeast(0))
                }
                val newConfig = RestModeConfig(
                    isEnabled = true,
                    reason = intent.reason,
                    startDateIso = if (current.isActiveOn(today) && current.startDateIso.isNotBlank()) current.startDateIso else today,
                    endDateIso = endIso,
                    muteReminders = intent.muteReminders,
                    historicalProtectedDates = current.historicalProtectedDates
                )
                nutritionPrefs.saveRestModeConfig(newConfig)
                _state.update { it.copy(restModeConfig = newConfig, isRestModeSheetOpen = false) }
            }
            is FoodIntent.OnDisableRestMode -> {
                val disabled = nutritionPrefs.disableRestMode()
                _state.update {
                    it.copy(
                        restModeConfig = disabled,
                        isRestModeSheetOpen = false,
                        infoMessage = trEn(
                            "Dinlenme modu kapatıldı. Kaldığın yerden devam! 💪",
                            "Rest mode turned off. Right back on track! 💪"
                        )
                    )
                }
            }
            is FoodIntent.OnQuickAddFoodShortcut -> {
                val s = intent.shortcut
                addItem(
                    name = s.name,
                    portion = s.portion,
                    calories = s.calories,
                    proteinG = s.proteinG,
                    carbsG = s.carbsG,
                    fatG = s.fatG,
                    fiberG = s.fiberG,
                    mealSlot = _state.value.selectedMealSlot
                )
            }
            is FoodIntent.OnSaveFoodShortcutsConfig -> {
                val userId = tokenStorage.getUserId()
                if (userId != 0) {
                    nutritionPrefs.saveFoodQuickShortcutsConfig(intent.config, userId)
                    val lang = LocalizationManager.currentLanguage
                    _state.update { current ->
                        current.copy(
                            foodShortcutsConfig = intent.config,
                            quickFoodShortcuts = QuickShortcutsResolver.resolveQuickFoods(
                                allFoods = cachedAllFoodLogs,
                                customFoods = current.customFoods,
                                config = intent.config,
                                language = lang
                            ),
                            infoMessage = trEn(
                                "Favori yemeklerin güncellendi ve widget ile senkronize edildi.",
                                "Favorite foods updated and synced to your widget."
                            )
                        )
                    }
                }
            }
        }
    }

    private fun observeDailyMealPlan(userId: Int, date: String) {
        dailyMealPlanObservationJob?.cancel()
        dailyMealPlanObservationJob = viewModelScope.launch {
            database.observeDailyMealPlan(userId, date).collect { plan ->
                _state.update { it.copy(dailyMealPlan = plan) }
            }
        }
    }

    private fun generateDailyMealPlan(force: Boolean = false) {
        val userId = tokenStorage.getUserId()
        if (userId == 0) return
        val currentDate = _state.value.selectedDate

        if (!force) {
            val existing = database.getDailyMealPlan(userId, currentDate)
            if (existing != null) {
                _state.update { it.copy(dailyMealPlan = existing, isGeneratingDailyMealPlan = false) }
                return
            }
        }

        _state.update { it.copy(isGeneratingDailyMealPlan = true) }

        viewModelScope.launch {
            try {
                val allPastLogs = database.getAllFoodsForSync(userId)
                val dayWeightInfo = resolveDayWeightAndProtein(currentDate)
                val effectiveWeight = dayWeightInfo.weightKg ?: 70.0
                val goal = _state.value.nutritionGoal
                val fitnessGoal = profilePrefs.getFitnessGoal()

                val lang = LocalizationManager.currentLanguage
                val plan = dailyMealPlanEngine.generateDailyPlan(
                    userId = userId,
                    dateIso = currentDate,
                    recentDaysFoodLogs = allPastLogs,
                    goal = goal,
                    fitnessGoal = fitnessGoal,
                    userWeightKg = effectiveWeight,
                    excludedIngredients = _state.value.excludedIngredients,
                    favoriteIngredients = _state.value.favoriteIngredients,
                    language = lang
                )

                database.upsertDailyMealPlan(plan)
                _state.update { it.copy(dailyMealPlan = plan, isGeneratingDailyMealPlan = false) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isGeneratingDailyMealPlan = false,
                        errorMessage = trEnFmt("Günün öğün önerisi oluşturulurken bir hata oluştu: {0}", "Error generating daily meal plan: {0}", e.message)
                    )
                }
            }
        }
    }

    private fun addSuggestedMealSlot(slot: MealSlotSuggestion) {
        if (slot.itemsToAdd.isEmpty()) return
        val now = currentTime()
        val taggedItems = slot.itemsToAdd.map { it.copy(mealSlot = slot.slot, loggedAt = now) }
        val slotLabel = slot.slot.localizedLabel(LocalizationManager.currentLanguage)
        addMultipleItems(
            taggedItems,
            trEnFmt("{0} eklendi: {1}", "{0} added: {1}", slotLabel, slot.title)
        )
        _state.update { it.copy(addedMealSlotTypes = it.addedMealSlotTypes + slot.slot) }
        viewModelScope.launch {
            _effects.send(
                FoodEffect.ShowToast(
                    trEnFmt("{0} başarıyla günlüğe eklendi!", "{0} added to your log!", slotLabel)
                )
            )
        }
    }

    private fun addEntireDailyMealPlan() {
        val plan = _state.value.dailyMealPlan ?: return
        val now = currentTime()
        val allItems = plan.allSlots.flatMap { slot ->
            slot.itemsToAdd.map { it.copy(mealSlot = slot.slot, loggedAt = now) }
        }
        if (allItems.isEmpty()) return
        addMultipleItems(
            allItems,
            trEn("Günün 4 öğünlük planı günlüğe eklendi!", "Daily 4-meal plan added to your log!")
        )
        _state.update { it.copy(addedMealSlotTypes = MealSlotType.entries.toSet()) }
        viewModelScope.launch {
            _effects.send(
                FoodEffect.ShowToast(
                    trEn("Günün 4 öğünü günlüğe eklendi!", "All 4 daily meals added to your log!")
                )
            )
        }
    }

    private fun observeCustomFoods(userId: Int) {
        customFoodsObservationJob?.cancel()
        customFoodsObservationJob = viewModelScope.launch {
            database.observeCustomFoods(userId).collect { list ->
                val lang = LocalizationManager.currentLanguage
                val config = nutritionPrefs.getFoodQuickShortcutsConfig(userId)
                _state.update {
                    it.copy(
                        customFoods = list,
                        foodShortcutsConfig = config,
                        quickFoodShortcuts = QuickShortcutsResolver.resolveQuickFoods(
                            allFoods = cachedAllFoodLogs,
                            customFoods = list,
                            config = config,
                            language = lang
                        ),
                        quickFoodCandidates = QuickShortcutsResolver.collectFoodCandidates(
                            allFoods = cachedAllFoodLogs,
                            customFoods = list,
                            language = lang
                        )
                    )
                }
            }
        }
    }

    private fun observeFavoriteFoods(userId: Int) {
        favoriteFoodsObservationJob?.cancel()
        favoriteFoodsObservationJob = viewModelScope.launch {
            database.observeFavoriteFoodIds(userId).collect { set ->
                _state.update { it.copy(favoriteFoodIds = set) }
            }
        }
    }

    private fun observeAllFoods(userId: Int) {
        allFoodsObservationJob?.cancel()
        allFoodsObservationJob = viewModelScope.launch {
            database.observeAllFoods(userId).collect { allLogs ->
                val hiddenNames = nutritionPrefs.getHiddenFrequentFoodNames(userId)
                // Order logs most-recently-logged first so repeated/recent foods always bubble to index 0
                val sortedLogs = allLogs.sortedWith(
                    compareByDescending<FoodLog> { it.date }
                        .thenByDescending { it.updatedAt }
                )
                val frequencyCounts = mutableMapOf<String, Int>()
                sortedLogs.forEach { log ->
                    log.items.forEach { item ->
                        val norm = item.name.trim().lowercase()
                        if (norm.isNotBlank()) {
                            frequencyCounts[norm] = (frequencyCounts[norm] ?: 0) + 1
                        }
                    }
                }
                val frequent = sortedLogs
                    .flatMap { it.items }
                    .filter { item ->
                        val norm = item.name.trim().lowercase()
                        norm.isNotBlank() && !hiddenNames.contains(norm)
                    }
                    .distinctBy { it.name.trim().lowercase() }
                    .sortedWith(
                        compareByDescending<FoodItem> { (frequencyCounts[it.name.trim().lowercase()] ?: 0) >= 2 }
                            .thenByDescending { frequencyCounts[it.name.trim().lowercase()] ?: 0 }
                    )
                    .take(25)

                cachedAllFoodLogs = sortedLogs
                val selectedDate = _state.value.selectedDate
                recomputeRecent3DaysFoodNames(selectedDate)
                val yesterdayItems = resolveYesterdayItemsFor(selectedDate)
                val yesterdayBySlot = computeYesterdayItemsBySlot(yesterdayItems)

                val lang = LocalizationManager.currentLanguage
                val shortcutsConfig = nutritionPrefs.getFoodQuickShortcutsConfig(userId)
                _state.update { current ->
                    val routine = computeRoutineSuggestion(
                        selectedDate = selectedDate,
                        activeSlot = current.selectedMealSlot,
                        currentItems = current.items,
                        dismissedSlotKey = current.dismissedRoutineSlotKey
                    )
                    current.copy(
                        frequentFoods = frequent,
                        yesterdayItems = yesterdayItems,
                        yesterdayTotalCalories = yesterdayItems.sumOf { y -> y.calories },
                        yesterdayItemsBySlot = yesterdayBySlot,
                        routineSuggestion = routine,
                        foodShortcutsConfig = shortcutsConfig,
                        quickFoodShortcuts = QuickShortcutsResolver.resolveQuickFoods(
                            allFoods = sortedLogs,
                            customFoods = current.customFoods,
                            config = shortcutsConfig,
                            language = lang
                        ),
                        quickFoodCandidates = QuickShortcutsResolver.collectFoodCandidates(
                            allFoods = sortedLogs,
                            customFoods = current.customFoods,
                            language = lang
                        )
                    )
                }
                updateSmartMealsAndSynergy()
            }
        }
    }

    private fun hideFrequentFood(foodName: String) {
        val userId = tokenStorage.getUserId()
        if (userId == 0) return
        val normalized = foodName.trim().lowercase()
        nutritionPrefs.hideFrequentFoodName(userId, normalized)
        _state.update { current ->
            current.copy(
                frequentFoods = current.frequentFoods.filterNot {
                    it.name.trim().lowercase() == normalized
                }
            )
        }
    }

    private fun toggleFavorite(foodId: String) {
        val userId = tokenStorage.getUserId()
        viewModelScope.launch {
            val isNowFavorite = database.toggleFavoriteFood(userId, foodId)
            val msg = if (isNowFavorite) {
                trEn("Favorilere eklendi.", "Added to favorites.")
            } else {
                trEn("Favorilerden çıkarıldı.", "Removed from favorites.")
            }
            _effects.send(FoodEffect.ShowToast(msg))
        }
    }

    private fun saveCustomFood(intent: FoodIntent.OnSaveCustomFood) {
        val userId = tokenStorage.getUserId()
        val now = currentTime()
        val customId = "custom_" + Uuid.random().toString().take(12)
        val newItem = CustomFoodItem(
            id = customId,
            userId = userId,
            name = intent.name.trim(),
            brand = intent.brand?.trim()?.ifBlank { null },
            portionUnit = intent.portionUnit.trim(),
            unitStep = 1,
            calories = intent.calories,
            proteinG = intent.proteinG,
            carbsG = intent.carbsG,
            fatG = intent.fatG,
            fiberG = intent.fiberG,
            categoryName = intent.categoryName,
            iconKey = intent.iconKey,
            micronutrients = intent.micronutrients,
            ingredients = intent.ingredients,
            baseAmount = intent.baseAmount,
            baseUnitLabel = intent.baseUnitLabel,
            presetLevels = intent.presetLevels,
            createdAt = now,
            updatedAt = now
        )

        viewModelScope.launch {
            database.upsertCustomFood(newItem)
            if (intent.makeFavorite) {
                database.toggleFavoriteFood(userId, customId)
            }
            if (intent.addToTodayMeal) {
                addItem(
                    name = newItem.name,
                    portion = newItem.portionUnit,
                    calories = newItem.calories,
                    proteinG = newItem.proteinG,
                    carbsG = newItem.carbsG,
                    fatG = newItem.fatG,
                    fiberG = newItem.fiberG,
                    micronutrients = newItem.micronutrients,
                    iconKey = newItem.iconKey
                )
            }
            _state.update { it.copy(isAddCustomFoodDialogOpen = false) }
            val label = when {
                intent.addToTodayMeal && newItem.isMix -> trEnFmt("{0} envantere ve öğünlerine eklendi.", "{0} saved to inventory and added to meals.", newItem.name)
                intent.addToTodayMeal -> trEnFmt("{0} envantere ve öğünlerine eklendi.", "{0} saved to inventory and added to meals.", newItem.name)
                newItem.isMix -> trEnFmt("{0} karışımı envanterinize eklendi.", "{0} mix added to your inventory.", newItem.name)
                else -> trEnFmt("{0} envanterinize eklendi.", "{0} added to your inventory.", newItem.name)
            }
            _effects.send(FoodEffect.ShowToast(label))
        }
    }

    private fun deleteCustomFood(id: String) {
        viewModelScope.launch {
            database.deleteCustomFood(id)
            _effects.send(FoodEffect.ShowToast(trEn("Özel ürün silindi.", "Custom item deleted.")))
        }
    }

    private fun updateCustomFoodMeta(id: String, name: String, iconKey: String?) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val existing = _state.value.customFoods.firstOrNull { it.id == id } ?: return
        val updated = existing.copy(
            name = cleanName,
            iconKey = iconKey,
            updatedAt = currentTime()
        )
        viewModelScope.launch {
            database.upsertCustomFood(updated)
            _effects.send(FoodEffect.ShowToast(trEn("Ürün güncellendi.", "Item updated.")))
        }
    }

    private fun analyzeCustomFoodWithAi(prompt: String, isMixMode: Boolean) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) {
            _state.update {
                it.copy(
                    customFoodAiError = trEn(
                        "Lütfen analiz edilecek ürün veya karışım içeriğini yazınız.",
                        "Please enter the product or mix details to analyze."
                    )
                )
            }
            return
        }

        if (!tokenStorage.isAuthenticated()) {
            _state.update { it.copy(customFoodAiError = guestAiRequiredMessage()) }
            return
        }

        val date = _state.value.selectedDate
        val lang = LocalizationManager.currentLanguage
        val structuredText = if (lang == AppLanguage.EN) {
            val ocrSanityRule = "IMPORTANT RULE: Scanned or entered text may have OCR decimal misses ('3.3g' -> '33g', '6.1g' -> '61g' or '610g', '0.5g' -> '50g'). Per 100g, the sum of macros can never exceed 100g and must align with total calories (4*P + 4*C + 9*F). Fix numbers that contradict calories as decimal shifts (e.g., 3.3, 6.1)."
            if (isMixMode) {
                "$cleanPrompt ($ocrSanityRule. This is a mix/meal recipe. Separate each ingredient as a distinct item. Set each item's formattedPortion clearly using the user's amount and unit, e.g., '150 ml', '2 shot', '1 scoop', '35 g', '1 pc'. Fill calories, protein, carbs, fat, fiber, and any vitamins/minerals/caffeine/l-carnitine micronutrients.)"
            } else {
                "$cleanPrompt ($ocrSanityRule. This is a single product from a nutrition label/description. Analyze as a single item and infer the natural serving unit from the text for formattedPortion: e.g., if scoop/powder use '1 Scoop (35g)', if bottled drink/mineral water use '1 Bottle (200ml)', if portion/bar/pack use '1 Serving' or '1 Pack (45g)'. Include complete calories, protein, carbs, fat, fiber, and all vitamins, minerals, amino acids, caffeine, l-carnitine, creatine in the micronutrients list.)"
            }
        } else {
            val ocrSanityRule = "ÖNEMLİ KURAL: Taranan veya girilen metinde OCR kaynaklı nokta/virgül atlamaları olabilir ('3.3g' -> '33g', '6.1g' -> '61g' veya '610g', '0.5g' -> '50g'). 100g'da makroların toplamı 100g'ı asla geçemez ve toplam kalori (4*P + 4*K + 9*Y) ile uyumlu olmalıdır. Kaloriyle çelişen sayıları nokta kayması olarak düzeltip doğru ondalıklı değer yaz (örn: 3.3, 6.1)."
            if (isMixMode) {
                "$cleanPrompt ($ocrSanityRule. Bu bir karışım/öğün tarifidir. Lütfen içindeki her bileşeni ayrı bir kalem olarak ayır. Her kalemin formattedPortion alanına kullanıcının belirttiği miktarı ve birimini net yaz: örn '150 ml', '2 shot', '1 ölçek', '35 g', '1 adet'. Kalori, protein, karbonhidrat, yağ, lif ve varsa vitamin/mineral/kafein/l-karnitin gibi mikro besinlerini doldur.)"
            } else {
                "$cleanPrompt ($ocrSanityRule. Bu tek bir üründür (etiket OCR metni veya ürün açıklaması). Lütfen tek bir kalem olarak analiz et ve formattedPortion alanına ürünün türüne uygun doğal tüketim birimini yaz: örn ölçekli toz/takviye ise '1 Ölçek (35g)', şişe içecek/maden suyu ise '1 Şişe (200ml)', porsiyonluk yemek/ürün ise '1 Porsiyon', paketli ürün ise '1 Paket (45g)'. Kalori, protein, karbonhidrat, yağ, lif ve içindeki tüm vitamin, mineral, aminoasit, kafein, l-karnitin, kreatin gibi mikro besin/içerik değerlerini micronutrients listesine eksiksiz ekle.)"
            }
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    isAnalyzingCustomFoodAi = true,
                    customFoodAiError = null,
                    customFoodAiResult = null
                )
            }

            val result = apiClient.analyzeFood(structuredText, date)
            result.onSuccess { aiResult ->
                _state.update {
                    it.copy(
                        isAnalyzingCustomFoodAi = false,
                        customFoodAiResult = aiResult,
                        customFoodAiPromptUsed = cleanPrompt,
                        customFoodAiError = null
                    )
                }
                refreshAiQuota()
            }.onFailure { err ->
                if (err is AiQuotaExceededException) {
                    _state.update {
                        it.copy(
                            isAnalyzingCustomFoodAi = false,
                            customFoodAiError = err.message,
                            aiQuota = err.quota ?: it.aiQuota
                        )
                    }
                    return@onFailure
                }
                val displayMsg = formatActionableApiError(
                    error = err,
                    operationTr = "Özel besin AI analizi",
                    operationEn = "Custom food AI analysis"
                )
                _state.update {
                    it.copy(
                        isAnalyzingCustomFoodAi = false,
                        customFoodAiError = displayMsg
                    )
                }
            }
        }
    }

    private fun observeDataForCurrentDate(userId: Int, date: String) {
        foodObservationJob?.cancel()
        foodObservationJob = viewModelScope.launch {
            database.observeFoods(userId, date).collect { logs ->
                val primaryLog = logs.firstOrNull()
                _state.update { current ->
                    val rawItems = primaryLog?.items ?: emptyList()
                    val items = mergeDuplicateFoodItems(rawItems)
                    val totalCals = items.sumOf { it.calories }
                    val dayWeightInfo = resolveDayWeightAndProtein(date)
                    val fitnessGoal = profilePrefs.getFitnessGoal()
                    val routine = computeRoutineSuggestion(
                        selectedDate = date,
                        activeSlot = current.selectedMealSlot,
                        currentItems = items,
                        dismissedSlotKey = current.dismissedRoutineSlotKey
                    )
                    recomputeBioTelemetry(
                        current.copy(
                            currentFoodLog = primaryLog,
                            items = items,
                            totalCalories = totalCals,
                            summary = primaryLog?.summary,
                            fitnessGoal = fitnessGoal,
                            selectedDateWeightKg = dayWeightInfo.weightKg,
                            isWeightExactForDate = dayWeightInfo.isExactForDate,
                            weightRecordDate = dayWeightInfo.recordDate,
                            effectiveProteinTarget = dayWeightInfo.targetProtein,
                            nutrientBars = calculateBars(items, current.nutritionGoal, dayWeightInfo.targetProtein),
                            routineSuggestion = routine
                        )
                    )
                }
                updateSmartMealsAndSynergy()
            }
        }
    }

    private fun observeGoal(userId: Int) {
        goalObservationJob?.cancel()
        goalObservationJob = viewModelScope.launch {
            database.observeNutritionGoal(userId).collect { goal ->
                val fitnessGoal = if (goal.updatedAt > 0L && goal.fitnessGoal.isNotBlank()) {
                    goal.parsedFitnessGoal
                } else if (goal.fitnessGoal.isNotBlank() && goal.fitnessGoal != FitnessGoal.MAINTAIN.id) {
                    goal.parsedFitnessGoal
                } else {
                    profilePrefs.getFitnessGoal()
                }
                if (profilePrefs.getFitnessGoal() != fitnessGoal) {
                    profilePrefs.setFitnessGoal(fitnessGoal)
                }
                _state.update { current ->
                    val dayWeightInfo = resolveDayWeightAndProtein(current.selectedDate)
                    recomputeBioTelemetry(
                        current.copy(
                            nutritionGoal = goal,
                            fitnessGoal = fitnessGoal,
                            selectedDateWeightKg = dayWeightInfo.weightKg,
                            isWeightExactForDate = dayWeightInfo.isExactForDate,
                            weightRecordDate = dayWeightInfo.recordDate,
                            effectiveProteinTarget = dayWeightInfo.targetProtein,
                            nutrientBars = calculateBars(current.items, goal, dayWeightInfo.targetProtein)
                        )
                    )
                }
            }
        }
    }

    private fun observeWeights(userId: Int) {
        weightObservationJob?.cancel()
        weightObservationJob = viewModelScope.launch {
            database.observeWeights(userId).collect { entries ->
                cachedWeights = entries
                val sorted = entries.sortedBy { it.date }
                val profileWeight = profilePrefs.getWeight().takeIf { it > 0.0 }
                val latest = sorted.lastOrNull()?.weightKg ?: profileWeight
                val latestBodyFat = sorted.lastOrNull { it.bodyFatPercent != null }?.bodyFatPercent
                val recentEntries = sorted.takeLast(7)
                val diff = if (recentEntries.size >= 2) {
                    val first = recentEntries.first().weightKg
                    latest?.minus(first)
                } else null

                val recentWeights = when {
                    recentEntries.isNotEmpty() -> recentEntries.map { it.weightKg }
                    latest != null -> listOf(latest, latest)
                    else -> emptyList()
                }

                _state.update { current ->
                    val dayWeightInfo = resolveDayWeightAndProtein(current.selectedDate)
                    val fitnessGoal = profilePrefs.getFitnessGoal()
                    recomputeBioTelemetry(
                        current.copy(
                            latestWeightKg = latest,
                            latestBodyFatPercent = latestBodyFat,
                            weightDifferenceKg = diff,
                            recentWeights = recentWeights,
                            fitnessGoal = fitnessGoal,
                            selectedDateWeightKg = dayWeightInfo.weightKg,
                            isWeightExactForDate = dayWeightInfo.isExactForDate,
                            weightRecordDate = dayWeightInfo.recordDate,
                            effectiveProteinTarget = dayWeightInfo.targetProtein,
                            nutrientBars = calculateBars(current.items, current.nutritionGoal, dayWeightInfo.targetProtein)
                        )
                    )
                }
            }
        }
    }

    private fun calculateWithAi() {
        val rawText = _state.value.rawText.trim()
        val date = _state.value.selectedDate
        val targetSlot = _state.value.selectedMealSlot

        if (!tokenStorage.isAuthenticated()) {
            _state.update { it.copy(errorMessage = guestAiRequiredMessage()) }
            return
        }

        if (rawText.isBlank()) {
            _state.update {
                it.copy(
                    errorMessage = trEn(
                        "Lütfen önce yediklerinizi serbest metin olarak yazınız.",
                        "Please describe what you ate first."
                    )
                )
            }
            return
        }

        aiCalculationJob?.cancel()
        aiCalculationJob = viewModelScope.launch {
            _state.update {
                it.copy(
                    isCalculatingAi = true,
                    pendingAiQueryText = rawText,
                    rawText = "",
                    errorMessage = null,
                    infoMessage = null
                )
            }

            val result = apiClient.analyzeFood(rawText, date)
            result.onSuccess { aiResult ->
                val taggedAt = currentTime()
                val taggedItems = aiResult.items.map { item ->
                    item.copy(
                        mealSlot = item.mealSlot ?: targetSlot,
                        loggedAt = item.loggedAt ?: taggedAt
                    )
                }
                _state.update {
                    it.copy(
                        isCalculatingAi = false,
                        pendingAiQueryText = null,
                        pendingAiResult = aiResult.copy(items = taggedItems),
                        isAiReviewSheetOpen = true,
                        photoScanTarget = FoodScanTarget.DAILY_MEAL
                    )
                }
                refreshAiQuota()
            }.onFailure { err ->
                if (err is kotlinx.coroutines.CancellationException) return@onFailure
                if (err is AiQuotaExceededException) {
                    _state.update {
                        it.copy(
                            isCalculatingAi = false,
                            pendingAiQueryText = null,
                            errorMessage = err.message,
                            aiQuota = err.quota ?: it.aiQuota
                        )
                    }
                    return@onFailure
                }
                Napier.w("analyzeFood failure: ${err.message ?: "Bilinmeyen hata"}", tag = "FoodViewModel")
                val displayMsg = formatActionableApiError(
                    error = err,
                    operationTr = "AI besin analizi",
                    operationEn = "AI food analysis"
                )

                _state.update {
                    it.copy(
                        isCalculatingAi = false,
                        pendingAiQueryText = null,
                        errorMessage = displayMsg
                    )
                }
            }
        }
    }

    private fun cancelAiCalculation() {
        aiCalculationJob?.cancel()
        aiCalculationJob = null
        _state.update {
            it.copy(
                isCalculatingAi = false,
                pendingAiQueryText = null
            )
        }
    }

    private fun confirmAiReview(editedItems: List<FoodItem>? = null) {
        val aiResult = _state.value.pendingAiResult ?: return
        val date = _state.value.selectedDate
        val userId = tokenStorage.getUserId()
        val existingLog = _state.value.currentFoodLog?.takeIf { it.date == date }
        val now = currentTime()
        val logId = existingLog?.id ?: "food_${userId}_${date}"

        viewModelScope.launch {
            try {
                val previousCalories = _state.value.totalCalories
                val baseItems = existingLog?.items?.takeIf { it.isNotEmpty() } ?: _state.value.items
                val sourceItems = editedItems?.takeIf { it.isNotEmpty() } ?: aiResult.items
                val activeSlot = _state.value.selectedMealSlot
                val incomingItems = sourceItems.map { item ->
                    item.copy(
                        id = if (item.id.isBlank()) Uuid.random().toString() else item.id,
                        mealSlot = item.mealSlot ?: activeSlot,
                        loggedAt = item.loggedAt ?: now
                    )
                }
                // Place newly logged / repeated AI items first so recent items appear at top of log
                val combinedItems = mergeDuplicateFoodItems(incomingItems + baseItems)
                val totalCals = combinedItems.sumOf { it.calories }
                val newLog = FoodLog(
                    id = logId,
                    userId = userId,
                    date = date,
                    rawText = combinedItems.joinToString(", ") { "${it.name} (${it.formattedPortion})" },
                    summary = aiResult.summary,
                    totalCalories = totalCals,
                    items = combinedItems,
                    createdAt = existingLog?.createdAt ?: now,
                    updatedAt = now,
                    syncStatus = SyncStatus.PENDING
                )

                database.upsertFood(newLog)
                SmartNotificationAntiSpamPolicy.markDomainEngaged(
                    tokenStorage = tokenStorage,
                    type = HealthReminderType.FOOD,
                    nowMs = now
                )

                val dayWeightInfo = resolveDayWeightAndProtein(date)
                _state.update {
                    val routine = computeRoutineSuggestion(
                        selectedDate = date,
                        activeSlot = it.selectedMealSlot,
                        currentItems = combinedItems,
                        dismissedSlotKey = it.dismissedRoutineSlotKey
                    )
                    recomputeBioTelemetry(
                        it.copy(
                            currentFoodLog = newLog,
                            items = combinedItems,
                            totalCalories = totalCals,
                            summary = aiResult.summary,
                            nutrientBars = calculateBars(combinedItems, it.nutritionGoal, dayWeightInfo.targetProtein),
                            isAiReviewSheetOpen = false,
                            pendingAiResult = null,
                            lastScannedPhotoBitmap = null,
                            rawText = "",
                            routineSuggestion = routine,
                            infoMessage = trEn(
                                "AI ile besin analizi onaylandı ve kaydedildi.",
                                "AI nutrition analysis approved and saved."
                            )
                        )
                    )
                }
                checkCalorieLimitExceeded(previousCalories = previousCalories, newCalories = totalCals)
                updateSmartMealsAndSynergy()
                launch { syncEngine.sync() }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isAiReviewSheetOpen = false,
                        pendingAiResult = null,
                        errorMessage = trEnFmt("Besin kaydedilirken bir sorun oluştu: {0}", "Error saving food: {0}", e.message)
                    )
                }
            }
        }
    }

    private fun saveManualLog() {
        val rawText = _state.value.rawText.trim()
        val date = _state.value.selectedDate
        val userId = tokenStorage.getUserId()
        val existingLog = _state.value.currentFoodLog?.takeIf { it.date == date }
        val now = currentTime()

        val logId = existingLog?.id ?: "food_${userId}_${date}"
        val items = _state.value.items
        val totalCals = items.sumOf { it.calories }

        viewModelScope.launch {
            val updatedLog = FoodLog(
                id = logId,
                userId = userId,
                date = date,
                rawText = rawText,
                summary = existingLog?.summary ?: trEn("Kullanıcı girişi", "Manual entry"),
                totalCalories = totalCals,
                items = items,
                createdAt = existingLog?.createdAt ?: now,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
            database.upsertFood(updatedLog)
            _state.update { it.copy(rawText = "") }
            _effects.send(FoodEffect.ShowToast(trEn("Kayıt güncellendi.", "Log updated.")))
            launch { syncEngine.sync() }
        }
    }

    private fun addItem(
        name: String,
        portion: String,
        calories: Int,
        proteinG: Double = 0.0,
        carbsG: Double = 0.0,
        fatG: Double = 0.0,
        fiberG: Double = 0.0,
        micronutrients: List<Micronutrient> = emptyList(),
        iconKey: String? = null,
        mealSlot: MealSlotType? = null
    ) {
        val previousCalories = _state.value.totalCalories
        val resolvedSlot = mealSlot ?: _state.value.selectedMealSlot
        val now = currentTime()
        val newItem = FoodItem(
            id = Uuid.random().toString(),
            name = name.trim(),
            formattedPortion = portion.trim(),
            calories = calories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            fiberG = fiberG,
            micronutrients = micronutrients,
            iconKey = iconKey,
            mealSlot = resolvedSlot,
            loggedAt = now
        )
        val currentItems = mergeDuplicateFoodItems(listOf(newItem) + _state.value.items)
        updateItemsInDb(currentItems)
        checkCalorieLimitExceeded(previousCalories = previousCalories, newCalories = currentItems.sumOf { it.calories })
    }

    private fun quickRepeatFoodItem(item: FoodItem) {
        val previousCalories = _state.value.totalCalories
        val now = currentTime()
        val resolvedSlot = item.mealSlot ?: _state.value.selectedMealSlot
        val cloned = item.copy(
            id = Uuid.random().toString(),
            mealSlot = resolvedSlot,
            loggedAt = now
        )
        val currentItems = mergeDuplicateFoodItems(listOf(cloned) + _state.value.items)
        updateItemsInDb(currentItems)
        checkCalorieLimitExceeded(previousCalories = previousCalories, newCalories = currentItems.sumOf { it.calories })
        val msg = trEnFmt("✓ {0} ({1} kcal) • AI kotasız eklendi", "✓ {0} ({1} kcal) • Added without AI quota", item.name, item.calories)
        _state.update { it.copy(infoMessage = msg) }
        viewModelScope.launch {
            _effects.send(FoodEffect.ShowToast(msg))
        }
    }

    private fun repeatYesterdayAllMeals() {
        val yesterdayItems = _state.value.yesterdayItems
        if (yesterdayItems.isEmpty()) return
        val now = currentTime()
        val clonedItems = yesterdayItems.map {
            it.copy(
                id = Uuid.random().toString(),
                mealSlot = MealSlotResolver.resolveItemSlot(it),
                loggedAt = now
            )
        }
        val totalKcal = clonedItems.sumOf { it.calories }
        val msg = trEnFmt("✓ Dünkü {0} öğün ({1} kcal) AI kotasız eklendi", "✓ Repeated {0} meals from yesterday ({1} kcal, 0 AI quota)", clonedItems.size, totalKcal)
        addMultipleItems(clonedItems, msg)
        viewModelScope.launch {
            _effects.send(FoodEffect.ShowToast(msg))
        }
    }

    private fun addMultipleItems(itemsToAdd: List<FoodItem>, summaryNote: String? = null) {
        if (itemsToAdd.isEmpty()) return
        val previousCalories = _state.value.totalCalories
        val now = currentTime()
        val activeSlot = _state.value.selectedMealSlot
        val normalized = itemsToAdd.map { item ->
            item.copy(
                id = if (item.id.isBlank()) Uuid.random().toString() else item.id,
                mealSlot = item.mealSlot ?: activeSlot,
                loggedAt = item.loggedAt ?: now
            )
        }
        val currentItems = mergeDuplicateFoodItems(normalized + _state.value.items)
        updateItemsInDb(currentItems)
        if (!summaryNote.isNullOrBlank()) {
            _state.update { it.copy(infoMessage = summaryNote) }
        }
        checkCalorieLimitExceeded(previousCalories = previousCalories, newCalories = currentItems.sumOf { it.calories })
    }

    private fun checkCalorieLimitExceeded(previousCalories: Int, newCalories: Int) {
        val current = _state.value
        if (current.restModeConfig.isActiveOn(current.selectedDate)) return
        val target = current.nutritionGoal.calories
        if (target > 0 && newCalories > target && newCalories > previousCalories) {
            _state.update {
                it.copy(
                    calorieLimitWarning = CalorieLimitWarning(
                        consumedCalories = newCalories,
                        targetCalories = target,
                        exceededByCalories = newCalories - target,
                        isToday = current.selectedDate == getTodayIso()
                    )
                )
            }
        }
    }

    /**
     * Merges duplicate FoodItems with the same name in a daily log into a single row with `xN` multiplier
     * (e.g., 4x Süt (50ml) -> 1 row "200ml (4x)"; 2x Espresso (30ml) -> 1 row "60ml (Shot x2)").
     */
    private fun mergeDuplicateFoodItems(items: List<FoodItem>): List<FoodItem> {
        if (items.size <= 1) return items
        return items
            .groupBy { "${it.name.trim().lowercase()}|${MealSlotResolver.resolveItemSlot(it).name}" }
            .map { (_, group) ->
                if (group.size == 1) {
                    group.first()
                } else {
                    val first = group.first()
                    val resolvedSlot = MealSlotResolver.resolveItemSlot(first)
                    val latestLoggedAt = group.mapNotNull { it.loggedAt }.maxOrNull()
                    val totalCount = group.sumOf { extractPortionMultiplier(it.formattedPortion) }
                    val mergedPortion = buildMergedPortionLabel(first.name, group.map { it.formattedPortion }, totalCount)
                    val mergedMicros = group
                        .flatMap { it.micronutrients }
                        .groupBy { "${it.name}|${it.unit}" }
                        .map { (_, mList) ->
                            val mFirst = mList.first()
                            mFirst.copy(amount = kotlin.math.round(mList.sumOf { it.amount } * 10.0) / 10.0)
                        }
                    first.copy(
                        formattedPortion = mergedPortion,
                        calories = group.sumOf { it.calories },
                        proteinG = kotlin.math.round(group.sumOf { it.proteinG } * 10.0) / 10.0,
                        carbsG = kotlin.math.round(group.sumOf { it.carbsG } * 10.0) / 10.0,
                        fatG = kotlin.math.round(group.sumOf { it.fatG } * 10.0) / 10.0,
                        fiberG = kotlin.math.round(group.sumOf { it.fiberG } * 10.0) / 10.0,
                        micronutrients = mergedMicros,
                        iconKey = group.firstNotNullOfOrNull { it.iconKey },
                        mealSlot = resolvedSlot,
                        loggedAt = latestLoggedAt
                    )
                }
            }
    }

    private fun extractPortionMultiplier(portion: String): Int {
        val p = portion.trim()
        // Match "(4x)", "(x4)", "x4", "4x"
        Regex("""\(\s*(?:x\s*(\d+)|(\d+)\s*x)\s*\)""", RegexOption.IGNORE_CASE).find(p)?.let { m ->
            val n = (m.groupValues[1].ifBlank { m.groupValues[2] }).toIntOrNull()
            if (n != null && n > 0) return n
        }
        Regex("""\b(?:shot\s*x\s*(\d+)|x\s*(\d+)|(\d+)\s*x)\b""", RegexOption.IGNORE_CASE).find(p)?.let { m ->
            val n = (m.groupValues[1].ifBlank { m.groupValues[2] }.ifBlank { m.groupValues[3] }).toIntOrNull()
            if (n != null && n > 0) return n
        }
        return 1
    }

    private fun buildMergedPortionLabel(itemName: String, portions: List<String>, totalCount: Int): String {
        val firstRaw = portions.firstOrNull()?.trim().orEmpty()
        if (firstRaw.lowercase().contains("shot") && !firstRaw.lowercase().contains("ml")) {
            return "Shot x$totalCount"
        }
        // Check if all portions have a leading ml or g amount (e.g. "50ml", "50 ml", "200ml (4x)")
        val mlOrG = portions.mapNotNull { p ->
            Regex("""^(\d+(?:[.,]\d+)?)\s*(ml|g|gr|gram)\b""", RegexOption.IGNORE_CASE).find(p.trim())?.let { m ->
                val amt = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: 0.0
                val unit = if (m.groupValues[2].lowercase().startsWith("m")) "ml" else "g"
                amt to unit
            }
        }
        if (mlOrG.size == portions.size && mlOrG.map { it.second }.distinct().size == 1) {
            val totalAmt = kotlin.math.round(mlOrG.sumOf { it.first }).toInt()
            val unit = mlOrG.first().second
            return if (itemName.contains("espresso", ignoreCase = true)) {
                "$totalAmt$unit (Shot x$totalCount)"
            } else {
                "$totalAmt$unit (${totalCount}x)"
            }
        }
        val cleanBase = firstRaw
            .replace(Regex("""\(\s*(?:shot\s*)?(?:x\s*\d+|\d+\s*x)\s*\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\b(?:x\s*\d+|\d+\s*x)\b""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""^1\s+"""), "")
            .trim()
        return if (cleanBase.isNotBlank()) "$cleanBase (${totalCount}x)" else "${totalCount}x"
    }

    private fun removeItem(itemId: String) {
        val currentState = _state.value
        val removedItem = currentState.items.firstOrNull { it.id == itemId || it.name == itemId }
        val currentItems = currentState.items.filter { it.id != itemId && it.name != itemId }
        val date = currentState.selectedDate
        val deletedRecord = removedItem?.let {
            RecentlyDeletedFoodItem(item = it, date = date, deletedAtMs = currentTime())
        }

        if (deletedRecord != null) {
            undoExpiryJob?.cancel()
            undoExpiryJob = viewModelScope.launch {
                delay(5500L)
                _state.update { st ->
                    if (st.recentlyDeletedItem == deletedRecord) {
                        st.copy(recentlyDeletedItem = null)
                    } else {
                        st
                    }
                }
            }
        }

        if (currentItems.isEmpty()) {
            val existingLog = currentState.currentFoodLog?.takeIf { it.date == date }
            if (existingLog != null) {
                viewModelScope.launch {
                    database.deleteFood(existingLog.id)
                    _state.update {
                        val routine = computeRoutineSuggestion(
                            selectedDate = date,
                            activeSlot = it.selectedMealSlot,
                            currentItems = emptyList(),
                            dismissedSlotKey = it.dismissedRoutineSlotKey
                        )
                        recomputeBioTelemetry(
                            it.copy(
                                currentFoodLog = null,
                                rawText = "",
                                summary = null,
                                items = emptyList(),
                                totalCalories = 0,
                                nutrientBars = calculateBars(emptyList(), it.nutritionGoal, it.effectiveProteinTarget),
                                recentlyDeletedItem = deletedRecord,
                                routineSuggestion = routine
                            )
                        )
                    }
                    launch { syncEngine.sync() }
                }
                return
            } else {
                _state.update {
                    val routine = computeRoutineSuggestion(
                        selectedDate = date,
                        activeSlot = it.selectedMealSlot,
                        currentItems = emptyList(),
                        dismissedSlotKey = it.dismissedRoutineSlotKey
                    )
                    recomputeBioTelemetry(
                        it.copy(
                            items = emptyList(),
                            totalCalories = 0,
                            rawText = "",
                            summary = null,
                            nutrientBars = calculateBars(emptyList(), it.nutritionGoal, it.effectiveProteinTarget),
                            recentlyDeletedItem = deletedRecord,
                            routineSuggestion = routine
                        )
                    )
                }
                return
            }
        }
        _state.update { it.copy(recentlyDeletedItem = deletedRecord) }
        updateItemsInDb(currentItems)
    }

    private fun undoRemoveItem() {
        val deleted = _state.value.recentlyDeletedItem ?: return
        undoExpiryJob?.cancel()
        undoExpiryJob = null
        _state.update { it.copy(recentlyDeletedItem = null) }

        val restoredItem = deleted.item.copy(
            id = deleted.item.id.ifBlank { Uuid.random().toString() }
        )
        val msg = trEnFmt("✓ {0} geri alındı", "✓ Restored {0}", restoredItem.name)

        if (_state.value.selectedDate == deleted.date) {
            val restoredList = mergeDuplicateFoodItems(listOf(restoredItem) + _state.value.items)
            updateItemsInDb(restoredList)
            _state.update { it.copy(infoMessage = msg) }
        } else {
            val userId = tokenStorage.getUserId()
            if (userId != 0) {
                viewModelScope.launch {
                    val existing = database.getFoods(userId, deleted.date).firstOrNull()
                    val now = currentTime()
                    val updatedItems = mergeDuplicateFoodItems(listOf(restoredItem) + existing?.items.orEmpty())
                    val totalCals = updatedItems.sumOf { it.calories }
                    val updatedLog = if (existing != null) {
                        existing.copy(
                            items = updatedItems,
                            totalCalories = totalCals,
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                    } else {
                        FoodLog(
                            id = "food_${userId}_${deleted.date}",
                            userId = userId,
                            date = deleted.date,
                            rawText = updatedItems.joinToString(", ") { "${it.name} (${it.formattedPortion})" },
                            summary = trEn("Günlük Öğün Kaydı", "Daily Meal Log"),
                            totalCalories = totalCals,
                            items = updatedItems,
                            createdAt = now,
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                    }
                    database.upsertFood(updatedLog)
                    _state.update { it.copy(infoMessage = msg) }
                    launch { syncEngine.sync() }
                }
            }
        }
    }

    private fun dismissUndoRemove() {
        undoExpiryJob?.cancel()
        undoExpiryJob = null
        _state.update { it.copy(recentlyDeletedItem = null) }
    }

    private fun updateFoodItem(itemId: String, updatedItem: FoodItem) {
        val currentItems = _state.value.items
        val index = currentItems.indexOfFirst { it.id == itemId || it.name == itemId }
        if (index < 0) return

        val mutable = currentItems.toMutableList()
        mutable[index] = updatedItem.copy(
            id = currentItems[index].id.ifBlank { Uuid.random().toString() },
            loggedAt = updatedItem.loggedAt ?: currentItems[index].loggedAt ?: currentTime()
        )
        val merged = mergeDuplicateFoodItems(mutable)
        updateItemsInDb(merged)
        _state.update { current ->
            val routine = computeRoutineSuggestion(
                selectedDate = current.selectedDate,
                activeSlot = current.selectedMealSlot,
                currentItems = merged,
                dismissedSlotKey = current.dismissedRoutineSlotKey
            )
            recomputeBioTelemetry(
                current.copy(
                    items = merged,
                    totalCalories = merged.sumOf { it.calories },
                    nutrientBars = calculateBars(merged, current.nutritionGoal, current.effectiveProteinTarget),
                    routineSuggestion = routine,
                    infoMessage = trEnFmt("✓ {0} güncellendi ({1} kcal)", "✓ Updated {0} ({1} kcal)", updatedItem.name, updatedItem.calories)
                )
            )
        }
    }

    private fun scaleFoodItem(itemId: String, multiplier: Double) {
        val existing = _state.value.items.firstOrNull { it.id == itemId || it.name == itemId } ?: return
        val scaled = FoodPortionScaler.scaleItem(existing, multiplier)
        updateFoodItem(itemId, scaled)
    }

    private fun selectMealSlot(slot: MealSlotType) {
        _state.update { current ->
            val routine = computeRoutineSuggestion(
                selectedDate = current.selectedDate,
                activeSlot = slot,
                currentItems = current.items,
                dismissedSlotKey = current.dismissedRoutineSlotKey
            )
            current.copy(
                selectedMealSlot = slot,
                routineSuggestion = routine
            )
        }
    }

    private fun applyRoutineSuggestion() {
        val routine = _state.value.routineSuggestion ?: return
        if (routine.items.isEmpty()) return
        val now = currentTime()
        val itemsToAdd = routine.items.map {
            it.copy(
                id = Uuid.random().toString(),
                mealSlot = routine.slot,
                loggedAt = now
            )
        }
        val slotLabel = routine.slot.localizedLabel(LocalizationManager.currentLanguage)
        val msg = trEnFmt("✓ {0} rutini ({1} kcal) eklendi", "✓ Added {0} routine ({1} kcal)", slotLabel, routine.totalCalories)
        _state.update { it.copy(routineSuggestion = null) }
        addMultipleItems(itemsToAdd, msg)
    }

    private fun dismissRoutineSuggestion() {
        _state.update { current ->
            current.copy(
                routineSuggestion = null,
                dismissedRoutineSlotKey = "${current.selectedDate}|${current.selectedMealSlot.name}"
            )
        }
    }

    private fun repeatYesterdayMealSlot(slot: MealSlotType) {
        val slotItems = _state.value.yesterdayItemsBySlot[slot].orEmpty()
        if (slotItems.isEmpty()) return
        val now = currentTime()
        val cloned = slotItems.map {
            it.copy(
                id = Uuid.random().toString(),
                mealSlot = slot,
                loggedAt = now
            )
        }
        val slotLabel = slot.localizedLabel(LocalizationManager.currentLanguage)
        val totalKcal = cloned.sumOf { it.calories }
        val msg = trEnFmt("✓ Dünkü {0} ({1} kcal) eklendi", "✓ Repeated yesterday's {0} ({1} kcal)", slotLabel, totalKcal)
        addMultipleItems(cloned, msg)
    }

    private fun clearCurrentLog() {
        val date = _state.value.selectedDate
        val existingLog = _state.value.currentFoodLog?.takeIf { it.date == date }
        if (existingLog != null) {
            viewModelScope.launch {
                database.deleteFood(existingLog.id)
                _state.update {
                    it.copy(
                        currentFoodLog = null,
                        rawText = "",
                        summary = null,
                        items = emptyList(),
                        totalCalories = 0,
                        nutrientBars = calculateBars(emptyList(), it.nutritionGoal),
                        infoMessage = trEn("Günün tüm yemek kayıtları silindi.", "All food logs for the day were deleted.")
                    )
                }
                launch { syncEngine.sync() }
            }
        } else {
            _state.update {
                it.copy(
                    items = emptyList(),
                    totalCalories = 0,
                    rawText = "",
                    summary = null,
                    nutrientBars = calculateBars(emptyList(), it.nutritionGoal),
                    infoMessage = trEn("Kayıtlar temizlendi.", "Logs cleared.")
                )
            }
        }
    }

    private fun updateItemsInDb(items: List<FoodItem>) {
        val now = currentTime()
        val totalCals = items.sumOf { it.calories }
        val userId = tokenStorage.getUserId()
        val date = _state.value.selectedDate

        val existingLog = _state.value.currentFoodLog?.takeIf { it.date == date }
        val updated = if (existingLog != null) {
            existingLog.copy(
                date = date,
                items = items,
                totalCalories = totalCals,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
        } else {
            FoodLog(
                id = "food_${userId}_${date}",
                userId = userId,
                date = date,
                rawText = items.joinToString(", ") { "${it.name} (${it.formattedPortion})" },
                summary = trEn("Günlük Öğün Kaydı", "Daily Meal Log"),
                totalCalories = totalCals,
                items = items,
                createdAt = now,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
        }

        viewModelScope.launch {
            database.upsertFood(updated)
            SmartNotificationAntiSpamPolicy.markDomainEngaged(
                tokenStorage = tokenStorage,
                type = HealthReminderType.FOOD,
                nowMs = now
            )
            launch { syncEngine.sync() }
        }
    }

    private fun saveGoals(goal: NutritionGoal, fitnessGoal: FitnessGoal) {
        val userId = tokenStorage.getUserId()
        viewModelScope.launch {
            val now = currentTime()
            val updated = goal.copy(
                userId = userId,
                fitnessGoal = fitnessGoal.id,
                heightCm = goal.heightCm ?: profilePrefs.getHeight().takeIf { it > 0.0 },
                age = goal.age ?: profilePrefs.getAge().takeIf { it > 0 },
                gender = goal.gender ?: profilePrefs.getGender().takeIf { it.isNotBlank() },
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
            profilePrefs.setFitnessGoal(fitnessGoal)
            database.upsertNutritionGoal(updated)

            val dayWeightInfo = resolveDayWeightAndProtein(_state.value.selectedDate)
            val lang = LocalizationManager.currentLanguage
            val goalLabel = fitnessGoal.localizedTitle(lang)
            _state.update { current ->
                current.copy(
                    nutritionGoal = updated,
                    fitnessGoal = fitnessGoal,
                    selectedDateWeightKg = dayWeightInfo.weightKg,
                    isWeightExactForDate = dayWeightInfo.isExactForDate,
                    weightRecordDate = dayWeightInfo.recordDate,
                    effectiveProteinTarget = dayWeightInfo.targetProtein,
                    nutrientBars = calculateBars(current.items, updated, dayWeightInfo.targetProtein),
                    isEditGoalsDialogOpen = false,
                    infoMessage = trEnFmt("Besin hedefleri ve {0} hedefiniz güncellendi.", "Nutrition targets and your {0} goal have been updated.", goalLabel)
                )
            }
            _effects.send(
                FoodEffect.ShowToast(
                    trEnFmt("{0} hedefine göre besin hedefleri güncellendi.", "Nutrition targets updated for {0} goal.", goalLabel)
                )
            )
            launch { syncEngine.sync() }
        }
    }

    private fun calculateBars(
        items: List<FoodItem>,
        goal: NutritionGoal,
        proteinTargetG: Double = _state.value.effectiveProteinTarget
    ): List<NutrientProgress> {
        val totalCalories = items.sumOf { it.calories }.toDouble()
        val totalProtein = items.sumOf { it.proteinG }
        val totalCarbs = items.sumOf { it.carbsG }
        val totalFat = items.sumOf { it.fatG }
        val totalFiber = items.sumOf { it.fiberG }

        // Micronutrient sums (match both Turkish and English names)
        fun sumMicronutrient(vararg keys: String): Double {
            return items.sumOf { item ->
                item.micronutrients
                    .filter { micro -> keys.any { key -> micro.name.contains(key, ignoreCase = true) } }
                    .sumOf { it.amount }
            }
        }

        val vitC = sumMicronutrient("C")
        val vitD = sumMicronutrient("D")
        val vitB12 = sumMicronutrient("B12")
        val iron = sumMicronutrient("Demir", "Iron")
        val calcium = sumMicronutrient("Kalsiyum", "Calcium")
        val magnesium = sumMicronutrient("Magnezyum", "Magnesium")

        val lang = LocalizationManager.currentLanguage
        return listOf(
            NutrientProgress("calories", trEn("Kalori", "Calories", lang), totalCalories, goal.calories.toDouble(), "kcal", "#FF5722"),
            NutrientProgress("protein", "Protein", totalProtein, proteinTargetG, "g", "#8E24AA"),
            NutrientProgress("carbs", trEn("Karbonhidrat", "Carbs", lang), totalCarbs, goal.carbsG, "g", "#FFA000"),
            NutrientProgress("fat", trEn("Yağ", "Fat", lang), totalFat, goal.fatG, "g", "#E53935"),
            NutrientProgress("fiber", trEn("Lif", "Fiber", lang), totalFiber, goal.fiberG, "g", "#43A047"),
            NutrientProgress("vit_c", "Vit C", vitC, goal.vitaminCMg, "mg", "#FB8C00"),
            NutrientProgress("vit_d", "Vit D", vitD, goal.vitaminDUg, "µg", "#00897B"),
            NutrientProgress("vit_b12", "Vit B12", vitB12, goal.vitaminB12Ug, "µg", "#3949AB"),
            NutrientProgress("iron", trEn("Demir", "Iron", lang), iron, goal.ironMg, "mg", "#D84315"),
            NutrientProgress("calcium", trEn("Kalsiyum", "Calcium", lang), calcium, goal.calciumMg, "mg", "#00ACC1"),
            NutrientProgress("magnesium", trEn("Magnezyum", "Magnesium", lang), magnesium, goal.magnesiumMg, "mg", "#7CB342")
        )
    }

    private fun currentTime(): Long = com.yusufteker.healthtrack.core.utils.currentTimeMillis()

    // ─────────────────────────────────────────────────────────────
    // 2.A: WATER HYDRATION & WORKOUT-RESPONSIVE TARGET
    // ─────────────────────────────────────────────────────────────

    private fun observeWaterAndWorkouts(userId: Int, date: String) {
        val yesterdayIso = shiftDateIso(date, -1)
        val yWorkouts = database.getWorkouts(userId, yesterdayIso).filter { !it.isDeleted }
        cachedYesterdayBurnedCalories = WorkoutTelemetryHelper.calculateEffectiveDailyBurn(
            yWorkouts.filter { !it.isDailySteps },
            yWorkouts.firstOrNull { it.isDailySteps }
        )

        waterObservationJob?.cancel()
        waterObservationJob = viewModelScope.launch {
            database.observeWater(userId, date).collect { entry ->
                _state.update { current ->
                    recomputeBioTelemetry(current.copy(waterEntry = entry))
                }
                updateSmartMealsAndSynergy()
            }
        }

        workoutObservationJob?.cancel()
        workoutObservationJob = viewModelScope.launch {
            database.observeWorkouts(userId, date).collect { workouts ->
                val activeWorkouts = workouts.filter { !it.isDeleted }
                val explicitWorkouts = activeWorkouts.filter { !it.isDailySteps }
                val stepLog = activeWorkouts.firstOrNull { it.isDailySteps }
                val totalBurned = WorkoutTelemetryHelper.calculateEffectiveDailyBurn(explicitWorkouts, stepLog)
                val totalMinutes = explicitWorkouts.sumOf { it.durationMinutes }
                val extraWater = (totalBurned / 200) * 350
                val dynamicTarget = (2500 + extraWater).coerceIn(2000, 4500)
                _state.update { current ->
                    recomputeBioTelemetry(
                        current.copy(
                            burnedCalories = totalBurned,
                            workoutDurationMinutes = totalMinutes,
                            dynamicWaterTargetMl = dynamicTarget
                        )
                    )
                }
            }
        }
    }

    private fun addWater(deltaMl: Int) {
        val userId = tokenStorage.getUserId()
        if (userId == 0) return
        val date = _state.value.selectedDate
        val target = _state.value.dynamicWaterTargetMl
        viewModelScope.launch {
            val updated = database.addWater(userId, date, deltaMl, target)
            _state.update { recomputeBioTelemetry(it.copy(waterEntry = updated)) }
            updateSmartMealsAndSynergy()
            if (deltaMl > 0 && date != getTodayIso()) {
                _effects.send(
                    FoodEffect.ShowToast(
                        trEnFmt("+{0}ml su eklendi ({1}/{2}ml)", "+{0}ml water added ({1}/{2}ml)", deltaMl, updated.amountMl, target)
                    )
                )
            }
        }
    }

    private fun resetWater() {
        val userId = tokenStorage.getUserId()
        if (userId == 0) return
        val date = _state.value.selectedDate
        viewModelScope.launch {
            database.resetWater(userId, date)
            _state.update { recomputeBioTelemetry(it.copy(waterEntry = it.waterEntry?.copy(amountMl = 0))) }
            updateSmartMealsAndSynergy()
            _effects.send(FoodEffect.ShowToast(trEn("Günlük su kaydı sıfırlandı.", "Daily water log reset.")))
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 1 & 2.B: SMART MEAL MATCHER & SYNERGY TIPS ENGINE
    // ─────────────────────────────────────────────────────────────

    private var cachedAiRecipe: SmartMealSuggestion? = null

    private fun updateExcludedIngredient(raw: String, toggle: Boolean) {
        val key = MealPreferencesCatalog.normalizeKey(raw, MealPreferencesCatalog.allergyPresets)
        if (key.isBlank()) return
        val userId = tokenStorage.getUserId()

        _state.update { current ->
            val wasPresent = key in current.excludedIngredients
            val newExcluded = if (toggle && wasPresent) {
                current.excludedIngredients - key
            } else {
                current.excludedIngredients + key
            }
            val addedNow = key in newExcluded && !wasPresent
            val newFavorites = if (addedNow) {
                current.favoriteIngredients - MealPreferencesCatalog.conflictingFavoritesForExcluded(key)
            } else {
                current.favoriteIngredients
            }

            if (addedNow && cachedAiRecipe != null) {
                val aiText = listOfNotNull(cachedAiRecipe?.title, cachedAiRecipe?.subtitle, cachedAiRecipe?.instructions)
                    .plus(cachedAiRecipe?.ingredients.orEmpty())
                    .joinToString(" ")
                if (MealPreferencesCatalog.matchesText(aiText, key)) {
                    cachedAiRecipe = null
                }
            }

            if (userId != 0) {
                nutritionPrefs.setExcludedFoodIngredients(newExcluded, userId)
                nutritionPrefs.setFavoriteFoodIngredients(newFavorites, userId)
            }

            current.copy(
                excludedIngredients = newExcluded,
                favoriteIngredients = newFavorites,
                latestAiRecipe = cachedAiRecipe
            )
        }
        updateSmartMealsAndSynergy()
    }

    private fun updateFavoriteIngredient(raw: String, toggle: Boolean) {
        val key = MealPreferencesCatalog.normalizeKey(raw, MealPreferencesCatalog.favoritePresets)
        if (key.isBlank()) return
        val userId = tokenStorage.getUserId()

        _state.update { current ->
            val wasPresent = key in current.favoriteIngredients
            val newFavorites = if (toggle && wasPresent) {
                current.favoriteIngredients - key
            } else {
                current.favoriteIngredients + key
            }
            val addedNow = key in newFavorites && !wasPresent
            val newExcluded = if (addedNow) {
                current.excludedIngredients - MealPreferencesCatalog.conflictingExcludesForFavorite(key)
            } else {
                current.excludedIngredients
            }

            if (userId != 0) {
                nutritionPrefs.setFavoriteFoodIngredients(newFavorites, userId)
                nutritionPrefs.setExcludedFoodIngredients(newExcluded, userId)
            }

            current.copy(
                excludedIngredients = newExcluded,
                favoriteIngredients = newFavorites
            )
        }
        updateSmartMealsAndSynergy()
    }

    private fun updateSmartMealsAndSynergy() {
        val current = _state.value
        val lang = LocalizationManager.currentLanguage
        val remainingCals = (current.nutritionGoal.calories - current.totalCalories).coerceAtLeast(0)
        val missingProtein = (current.effectiveProteinTarget - (current.nutrientBars.firstOrNull { it.key == "protein" }?.current ?: 0.0)).coerceAtLeast(0.0)

        val suggestions = SmartMealEngine.matchSmartMeals(
            remainingCalories = remainingCals,
            missingProteinG = missingProtein,
            nutrientBars = current.nutrientBars,
            recent3DaysFoodNames = cachedRecent3DaysFoodNames,
            customFoods = current.customFoods,
            frequentFoods = current.frequentFoods,
            onlyQuick = current.isSmartMealOnlyQuick,
            onlyFewIngredients = current.isSmartMealOnlyFewIngredients,
            excludeRecent3Days = current.isSmartMealExcludeRecent3Days,
            highProteinOnly = current.isSmartMealHighProtein,
            fromUserDbOnly = current.isSmartMealFromUserDb,
            excludedIngredients = current.excludedIngredients,
            favoriteIngredients = current.favoriteIngredients,
            language = lang
        )

        val tips = SmartMealEngine.detectSynergyTips(
            todayItems = current.items,
            nutrientBars = current.nutrientBars,
            waterCurrentMl = current.waterEntry?.amountMl ?: 0,
            language = lang
        ).filterNot { current.dismissedTipIds.contains(it.id) }

        _state.update {
            it.copy(
                smartMealSuggestions = suggestions,
                latestAiRecipe = cachedAiRecipe,
                synergyTips = tips
            )
        }
    }

    private fun addSuggestedMeal(meal: SmartMealSuggestion) {
        val foodItem = FoodItem(
            id = Uuid.random().toString(),
            name = meal.title,
            formattedPortion = trEn(
                "1 porsiyon (${meal.ingredients.joinToString(", ")})",
                "1 serving (${meal.ingredients.joinToString(", ")})"
            ),
            calories = meal.calories,
            proteinG = meal.proteinG,
            carbsG = meal.carbsG,
            fatG = meal.fatG,
            fiberG = meal.fiberG,
            micronutrients = meal.keyMicros,
            iconKey = "meal"
        )
        addItem(
            name = foodItem.name,
            portion = foodItem.formattedPortion,
            calories = foodItem.calories,
            proteinG = foodItem.proteinG,
            carbsG = foodItem.carbsG,
            fatG = foodItem.fatG,
            fiberG = foodItem.fiberG,
            micronutrients = foodItem.micronutrients,
            iconKey = foodItem.iconKey
        )
        _state.update { it.copy(isSmartMealSheetOpen = false) }
        viewModelScope.launch {
            _effects.send(
                FoodEffect.ShowToast(
                    trEnFmt("\"{0}\" günlüğe eklendi.", "\"{0}\" added to your log.", meal.title)
                )
            )
        }
    }

    private fun requestCustomAiMealSuggestion() {
        if (!tokenStorage.isAuthenticated()) {
            _state.update { it.copy(errorMessage = guestAiRequiredMessage()) }
            return
        }

        val current = _state.value
        val date = current.selectedDate
        val lang = LocalizationManager.currentLanguage
        val remainingCals = (current.nutritionGoal.calories - current.totalCalories).coerceAtLeast(0)
        val missingProtein = (current.effectiveProteinTarget - (current.nutrientBars.firstOrNull { it.key == "protein" }?.current ?: 0.0)).coerceAtLeast(0.0)

        val userDbItems = (current.customFoods.map { "${it.name} (${it.portionUnit})" } +
            current.frequentFoods.map { "${it.name} (${it.formattedPortion})" }).distinct().take(10)

        val excludedLabels = current.excludedIngredients.map { MealPreferencesCatalog.localizedLabel(it, lang) }
        val favoriteLabels = current.favoriteIngredients.map { MealPreferencesCatalog.localizedLabel(it, lang) }

        val prompt = buildString {
            if (lang == AppLanguage.EN) {
                append("For my remaining calories ($remainingCals kcal) and missing protein (${missingProtein.toInt()}g), ")
                if (current.isSmartMealOnlyQuick) append("taking under 10 minutes to prepare, ")
                if (current.isSmartMealOnlyFewIngredients) append("with at most 4 ingredients, ")
                if (excludedLabels.isNotEmpty()) {
                    append("STRICTLY EXCLUDING any of these allergens/disliked ingredients: [${excludedLabels.joinToString(", ")}], ")
                }
                if (favoriteLabels.isNotEmpty()) {
                    append("strongly prioritizing these favorite ingredients: [${favoriteLabels.joinToString(", ")}], ")
                }
                if (current.isSmartMealExcludeRecent3Days && cachedRecent3DaysFoodNames.isNotEmpty()) {
                    append("excluding ingredients I ate in the last 3 days (${cachedRecent3DaysFoodNames.take(4).joinToString(", ")}), ")
                }
                if (userDbItems.isNotEmpty()) {
                    if (current.isSmartMealFromUserDb) {
                        append("especially using these items saved in the user's own pantry/inventory: [${userDbItems.joinToString(", ")}], ")
                    } else {
                        append("also considering these saved items from the user's inventory: [${userDbItems.joinToString(", ")}], ")
                    }
                }
                append("suggest a practical healthy meal rich in fiber and magnesium and calculate full serving nutrition values (calories, protein, carbs, fat, fiber, vitamins/minerals).")
            } else {
                append("Bana kalan kalori ($remainingCals kcal) ve eksik protein (${missingProtein.toInt()}g) için ")
                if (current.isSmartMealOnlyQuick) append("10 dakikadan kısa sürede hazırlanan, ")
                if (current.isSmartMealOnlyFewIngredients) append("en fazla 4 malzemeli, ")
                if (excludedLabels.isNotEmpty()) {
                    append("KESİNLİKLE şu alerjen veya tüketmediğim malzemeleri İÇERMEYEN: [${excludedLabels.joinToString(", ")}], ")
                }
                if (favoriteLabels.isNotEmpty()) {
                    append("öncelikli olarak şu favori malzemeleri içeren: [${favoriteLabels.joinToString(", ")}], ")
                }
                if (current.isSmartMealExcludeRecent3Days && cachedRecent3DaysFoodNames.isNotEmpty()) {
                    append("son 3 günde yediğim (${cachedRecent3DaysFoodNames.take(4).joinToString(", ")}) dışındaki malzemelerle ")
                }
                if (userDbItems.isNotEmpty()) {
                    if (current.isSmartMealFromUserDb) {
                        append("özellikle kullanıcının kendi kütüphanesinde/envanterinde kayıtlı şu ürünlerden yararlanarak: [${userDbItems.joinToString(", ")}], ")
                    } else {
                        append("kullanıcının envanterindeki şu kayıtlı ürünleri de göz önünde bulundurarak: [${userDbItems.joinToString(", ")}], ")
                    }
                }
                append("lif ve magnezyum zengini pratik bir sağlıklı öğün öner ve tam porsiyon besin değerlerini (kalori, protein, karbonhidrat, yağ, lif, vitamin/mineral) hesapla.")
            }
        }

        viewModelScope.launch {
            _state.update { it.copy(isGeneratingAiCustomRecipe = true) }
            val result = apiClient.analyzeFood(prompt, date)
            result.onSuccess { aiResult ->
                val recipeTitle = run {
                    val firstLine = aiResult.summary.lineSequence().firstOrNull()?.trim() ?: ""
                    val candidate = when {
                        firstLine.contains(":") -> firstLine.substringBefore(":").trim()
                        firstLine.contains("\"") -> firstLine.substringAfter("\"").substringBefore("\"").trim()
                        firstLine.length in 4..35 && !firstLine.startsWith("Kalan", ignoreCase = true) && !firstLine.startsWith("Remaining", ignoreCase = true) -> firstLine
                        else -> null
                    }
                    if (!candidate.isNullOrBlank() && candidate.length <= 35) {
                        candidate
                    } else if (aiResult.items.size >= 2) {
                        val topTwo = aiResult.items.take(2).joinToString(" & ") { it.name.trim() }
                        if (lang == AppLanguage.EN) "$topTwo Bowl" else "$topTwo Kasesi"
                    } else if (aiResult.items.isNotEmpty()) {
                        if (lang == AppLanguage.EN) "${aiResult.items.first().name} Plate" else "${aiResult.items.first().name} Tabağı"
                    } else {
                        trEn("Yapay Zeka Özel Öğünü", "AI Custom Meal", lang)
                    }
                }

                val ingredientList = if (aiResult.items.isNotEmpty()) {
                    aiResult.items.map { "${it.name} (${it.formattedPortion})" }
                } else {
                    listOf(aiResult.summary.take(80))
                }

                val customSuggestion = SmartMealSuggestion(
                    id = "ai_${Uuid.random()}",
                    title = recipeTitle,
                    subtitle = trEn("✨ Gemini AI Tarafından Size Özel Üretildi", "✨ Custom Generated for You by Gemini AI", lang),
                    tags = listOf(
                        trEn("AI Özel Tarif", "AI Custom Recipe", lang),
                        trEn("Kişiselleştirilmiş", "Personalized", lang)
                    ) + if (aiResult.items.sumOf { it.proteinG } >= 20.0) listOf(trEn("Yüksek Protein", "High Protein", lang)) else emptyList(),
                    prepTimeMinutes = if (current.isSmartMealOnlyQuick) 8 else 15,
                    ingredients = ingredientList,
                    calories = aiResult.totalCalories,
                    proteinG = aiResult.items.sumOf { it.proteinG },
                    carbsG = aiResult.items.sumOf { it.carbsG },
                    fatG = aiResult.items.sumOf { it.fatG },
                    fiberG = aiResult.items.sumOf { it.fiberG },
                    keyMicros = aiResult.items.flatMap { it.micronutrients },
                    instructions = aiResult.summary
                )

                cachedAiRecipe = customSuggestion

                _state.update { st ->
                    st.copy(
                        isGeneratingAiCustomRecipe = false,
                        latestAiRecipe = customSuggestion,
                        infoMessage = trEnFmt("✨ \"{0}\" tarifi başarıyla hazırlandı!", "✨ \"{0}\" recipe is ready!", recipeTitle)
                    )
                }
                refreshAiQuota()
            }.onFailure { err ->
                val displayMsg = if (err is AiQuotaExceededException) {
                    err.message
                } else {
                    trEnFmt("AI önerisi oluşturulamadı: {0}", "Could not generate AI suggestion: {0}", err.message)
                }
                _state.update {
                    it.copy(
                        isGeneratingAiCustomRecipe = false,
                        errorMessage = displayMsg,
                        aiQuota = (err as? AiQuotaExceededException)?.quota ?: it.aiQuota
                    )
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 2.D: PHOTO / LABEL SCANNER
    // ─────────────────────────────────────────────────────────────

    private fun analyzePhotoOrLabel(
        textOrPrompt: String,
        imageBase64: String? = null,
        target: FoodScanTarget = FoodScanTarget.MEAL_PHOTO,
        customName: String? = null,
        photoBitmap: ImageBitmap? = null
    ) {
        if (!tokenStorage.isAuthenticated()) {
            _state.update {
                it.copy(
                    isPhotoScanSheetOpen = false,
                    errorMessage = guestAiRequiredMessage()
                )
            }
            return
        }

        val cleanCustomName = customName?.trim()?.takeIf { it.isNotBlank() }
        val promptInput = if (cleanCustomName != null) {
            trEnFmt("{0} (Ürün adı: {1})", "{0} (Product name: {1})", textOrPrompt, cleanCustomName)
        } else {
            textOrPrompt
        }

        val date = _state.value.selectedDate
        val lang = LocalizationManager.currentLanguage
        val structuredPrompt = if (lang == AppLanguage.EN) {
            val ocrDecimalFixInstruction =
                "ATTENTION - OCR DECIMAL & MATH SANITY CHECK:\n" +
                "1. On packaged food labels, OCR sometimes misses small decimal dots/commas ('3.3 g' -> '33' or '3 3'; '6.1 g' -> '61' or '610'; '0.5 g' -> '50'; '1.5 g' -> '15').\n" +
                "2. Physical Rule: Per 100g, protein + carbs + fat + fiber can NEVER exceed 100g.\n" +
                "3. Calorie Check: Total calories must roughly match (Protein*4 + Carbs*4 + Fat*9). Fix contradictory numbers back to their decimal value (e.g., 3.3, 6.1, 0.5)."

            when (target) {
                FoodScanTarget.MEAL_PHOTO -> {
                    "Visual meal photo calorie & ingredient breakdown: $promptInput.\n\n" +
                    "1. Put the main dish name in dishName (e.g., 'Creamy Mushroom Chicken').\n" +
                    "2. Break down EVERY visible food and cooking/sauce ingredient separately in items with estimated gram/ml portions (e.g., '50g', '100g', '75g') and individual calories/macros.\n" +
                    "3. Set totalCalories to the exact sum of all ingredients."
                }
                FoodScanTarget.INVENTORY -> {
                    if (!imageBase64.isNullOrBlank()) {
                        "Inventory analysis of product/nutrition label or grocery receipt in the image: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. OUTPUT FORMAT: Extract each detected product with a clear name, standard serving/package unit (e.g., '100g' or '1 Pack (45g)'), calories, and complete macros/micronutrients for the user's inventory."
                    } else {
                        "Nutrition Label or Grocery Receipt Inventory Text Analysis: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. OUTPUT FORMAT: Extract each detected product with a clear name, standard serving/package unit (e.g., '100g' or '1 Pack (45g)'), calories, and complete macros/micronutrients for the user's inventory."
                    }
                }
                FoodScanTarget.DAILY_MEAL -> {
                    if (!imageBase64.isNullOrBlank()) {
                        "Meal/plate or nutrition label analysis from the image: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. OUTPUT FORMAT: Extract exact serving size, calories, protein, carbs, fat, fiber, and vitamin/mineral values."
                    } else {
                        "Nutrition Facts Label or Meal Text Analysis: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. OUTPUT FORMAT: Extract exact serving size, calories, protein, carbs, fat, fiber, and any vitamins/minerals on the label."
                    }
                }
                FoodScanTarget.MENU -> {
                    "Restaurant menu scan: $promptInput.\n\n" +
                    "Extract each distinct dish or drink visible on the menu as a separate item (max 15 items) with short clear names, standard 1-serving portions, and realistic calorie/macro estimates."
                }
            }
        } else {
            val ocrDecimalFixInstruction =
                "DİKKAT - OCR NOKTA/VİRGÜL VE MATEMATİKSEL SAĞLAMA KONTROLÜ:\n" +
                "1. Paketli gıda tablolarında OCR bazen küçük nokta ve virgülleri kaçırarak boşluk veya sıfır gibi okuyabilir (örneğin: '3.3 g' veya '3,3 g' metinde '33' veya '3 3' olarak görünebilir; '6.1 g' metinde '61' veya '610' olarak görünebilir; '0.5 g' metinde '50' olarak görünebilir; '1.5 g' metinde '15' olarak görünebilir).\n" +
                "2. Fiziksel ve Biyolojik Gerçeklik Kuralı: 100 gramlık bir ürünün içindeki protein, karbonhidrat, yağ ve lif toplamı ASLA 100 gramı geçemez!\n" +
                "3. Kalori Sağlaması: Toplam kalori yaklaşık olarak (Protein*4 + Karbonhidrat*4 + Yağ*9) formülüyle tutarlı olmalıdır.\n" +
                "   - Örneğin: 45-60 kcal olan bir süt/yoğurt ürününde '33g protein' okunmuşsa o KESİNLİKLE '3.3g'dır.\n" +
                "   - '610g' veya '61g' karbonhidrat okunmuşsa o KESİNLİKLE '6.1g'dır.\n" +
                "   - '15g' yağ okunmuşsa o KESİNLİKLE '1.5g'dır.\n" +
                "Bu tür kalori veya porsiyonla çelişen sayıları kesinlikle doğru ondalıklı değere (örn: 3.3, 6.1, 0.5) dönüştür."

            when (target) {
                FoodScanTarget.MEAL_PHOTO -> {
                    "Görselden yemek kalori ve malzeme ayrıştırma: $promptInput.\n\n" +
                    "1. dishName alanına fotoğraftaki ana yemeğin kısa ve net Türkçe adını yaz (Örn: 'Kremalı Mantarlı Tavuk').\n" +
                    "2. items listesinde yemeği oluşturan her bir malzemeyi (et/tavuk, sebze, krema/sos, yağ, pilav/ekmek vb.) ayrı ayrı çıkar; her birinin tahmini gramajını ('50g', '100g', '75g' gibi) ve kendi kalori/makrosunu belirt.\n" +
                    "3. totalCalories alanını tüm malzemelerin kesin kalori toplamı olarak hesapla."
                }
                FoodScanTarget.INVENTORY -> {
                    if (!imageBase64.isNullOrBlank()) {
                        "Görseldeki ürün/besin etiketi veya market fişinin envanter analizi: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. ÇIKTI FORMATI: Lütfen tespit edilen her bir ürünü kullanıcının kendi kütüphanesine/envanterine ekleyebileceği net ürün ismi, standart porsiyon/paket birimi (örn '100g' veya '1 Paket (45g)'), kalori ve makro/mikro besinleriyle tam olarak çıkar."
                    } else {
                        "Besin Değerleri Etiketi veya Market Fişi Envanter Metni Analizi: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. ÇIKTI FORMATI: Lütfen tespit edilen her bir ürünü kullanıcının kendi kütüphanesine/envanterine ekleyebileceği net ürün ismi, standart porsiyon/paket birimi (örn '100g' veya '1 Paket (45g)'), kalori ve makro/mikro besinleriyle tam olarak çıkar."
                    }
                }
                FoodScanTarget.DAILY_MEAL -> {
                    if (!imageBase64.isNullOrBlank()) {
                        "Görseldeki yemek/tabak veya besin etiketi analizi: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. ÇIKTI FORMATI: Lütfen yemeğin/ürünün porsiyonunu, kalori, protein, karbonhidrat, yağ, lif ve vitamin/mineral değerlerini tam olarak çıkar."
                    } else {
                        "Besin Değerleri Etiketi veya Tabak Metni Analizi: $promptInput.\n\n" +
                        "$ocrDecimalFixInstruction\n\n" +
                        "4. ÇIKTI FORMATI: Lütfen ürünün veya tabağın porsiyonunu, kalori, protein, karbonhidrat, yağ, lif ve varsa etiket üzerindeki vitamin ve mineral değerlerini tam olarak çıkar."
                    }
                }
                FoodScanTarget.MENU -> {
                    "Restoran menüsü taraması: $promptInput.\n\n" +
                    "Menüdeki her bir yemeği/içeceği (en fazla 15 seçenek) kısa ve net isimle, 1 porsiyon standart ölçüyle ve tahmini kalori/makro değerleriyle ayrı ayrı çıkar."
                }
            }
        }

        val activeSlot = _state.value.selectedMealSlot
        val apiMode = when (target) {
            FoodScanTarget.MEAL_PHOTO -> "PHOTO_MEAL"
            FoodScanTarget.MENU -> "MENU"
            else -> null
        }
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isPhotoScanSheetOpen = false,
                    isPhotoScanAnalyzing = true,
                    photoScanTarget = target,
                    lastScannedPhotoBitmap = photoBitmap
                )
            }
            val result = apiClient.analyzeFood(
                text = structuredPrompt,
                date = date,
                imageBase64 = imageBase64,
                mode = apiMode
            )
            result.onSuccess { aiResult ->
                val now = currentTime()
                val namedItems = if (cleanCustomName != null && aiResult.items.size == 1) {
                    listOf(aiResult.items.first().copy(name = cleanCustomName))
                } else {
                    aiResult.items
                }
                val resolvedResult = aiResult.copy(
                    items = namedItems.map { item ->
                        item.copy(
                            mealSlot = item.mealSlot ?: activeSlot,
                            loggedAt = item.loggedAt ?: now
                        )
                    }
                )
                _state.update {
                    it.copy(
                        isCalculatingAi = false,
                        isPhotoScanAnalyzing = false,
                        isPhotoScanSheetOpen = false,
                        pendingAiResult = resolvedResult,
                        isAiReviewSheetOpen = true
                    )
                }
                refreshAiQuota()
            }.onFailure { err ->
                val displayMsg = formatActionableApiError(
                    error = err,
                    operationTr = "Fotoğraf/etiket analizi",
                    operationEn = "Photo/label analysis"
                )
                _state.update {
                    it.copy(
                        isCalculatingAi = false,
                        isPhotoScanAnalyzing = false,
                        errorMessage = displayMsg,
                        aiQuota = (err as? AiQuotaExceededException)?.quota ?: it.aiQuota
                    )
                }
            }
        }
    }

    private fun lookupBarcodeProduct(
        barcode: String,
        target: FoodScanTarget,
        customName: String? = null
    ) {
        val activeSlot = _state.value.selectedMealSlot
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isPhotoScanSheetOpen = false,
                    isPhotoScanAnalyzing = true,
                    photoScanTarget = target
                )
            }
            val cleanCustomName = customName?.trim()?.takeIf { it.isNotBlank() }
            val result = apiClient.lookupProductByBarcode(barcode)
            result.onSuccess { productResult ->
                val now = currentTime()
                val namedItems = if (cleanCustomName != null && productResult.items.size == 1) {
                    listOf(productResult.items.first().copy(name = cleanCustomName))
                } else {
                    productResult.items
                }
                val resolvedResult = productResult.copy(
                    items = namedItems.map { item ->
                        item.copy(
                            mealSlot = item.mealSlot ?: activeSlot,
                            loggedAt = item.loggedAt ?: now
                        )
                    }
                )
                _state.update {
                    it.copy(
                        isPhotoScanAnalyzing = false,
                        isPhotoScanSheetOpen = false,
                        pendingAiResult = resolvedResult,
                        isAiReviewSheetOpen = true
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isPhotoScanAnalyzing = false,
                        errorMessage = err.message ?: trEn(
                            "Barkod bilgisi alınamadı. Besin etiketini taramayı deneyebilirsin.",
                            "Could not look up barcode. Try scanning the nutrition label."
                        )
                    )
                }
            }
        }
    }

    private fun saveAiItemsToInventory(items: List<FoodItem>) {
        val userId = tokenStorage.getUserId()
        val now = currentTime()
        viewModelScope.launch {
            try {
                items.forEach { item ->
                    val customId = "custom_" + Uuid.random().toString().take(12)
                    val customItem = CustomFoodItem(
                        id = customId,
                        userId = userId,
                        name = item.name.trim(),
                        brand = null,
                        portionUnit = item.formattedPortion.ifBlank { trEn("1 Porsiyon", "1 Serving") },
                        unitStep = 1,
                        calories = item.calories,
                        proteinG = item.proteinG,
                        carbsG = item.carbsG,
                        fatG = item.fatG,
                        fiberG = item.fiberG,
                        iconKey = item.iconKey,
                        micronutrients = item.micronutrients,
                        createdAt = now,
                        updatedAt = now
                    )
                    database.upsertCustomFood(customItem)
                }
                _state.update {
                    it.copy(
                        isAiReviewSheetOpen = false,
                        pendingAiResult = null,
                        infoMessage = trEnFmt("{0} ürün envanterinize kaydedildi! 🏷️", "{0} items saved to your inventory! 🏷️", items.size)
                    )
                }
                _effects.send(
                    FoodEffect.ShowToast(
                        trEnFmt("{0} ürün envanterinize başarıyla eklendi!", "{0} items successfully added to your inventory!", items.size)
                    )
                )
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isAiReviewSheetOpen = false,
                        pendingAiResult = null,
                        errorMessage = trEnFmt("Ürünler envantere kaydedilirken hata oluştu: {0}", "Error saving items to inventory: {0}", e.message)
                    )
                }
            }
        }
    }

    private fun saveSingleAiItemToInventory(item: FoodItem) {
        val userId = tokenStorage.getUserId()
        val now = currentTime()
        viewModelScope.launch {
            try {
                val customId = "custom_" + Uuid.random().toString().take(12)
                val customItem = CustomFoodItem(
                    id = customId,
                    userId = userId,
                    name = item.name.trim(),
                    brand = null,
                    portionUnit = item.formattedPortion.ifBlank { trEn("1 Porsiyon", "1 Serving") },
                    unitStep = 1,
                    calories = item.calories,
                    proteinG = item.proteinG,
                    carbsG = item.carbsG,
                    fatG = item.fatG,
                    fiberG = item.fiberG,
                    iconKey = item.iconKey,
                    micronutrients = item.micronutrients,
                    createdAt = now,
                    updatedAt = now
                )
                database.upsertCustomFood(customItem)
                _effects.send(
                    FoodEffect.ShowToast(
                        trEnFmt("{0} envanterinize eklendi! 🏷️", "{0} added to your inventory! 🏷️", item.name)
                    )
                )
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        errorMessage = trEnFmt("Ürün eklenirken hata: {0}", "Error adding item: {0}", e.message)
                    )
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // GROCERY LIST -> PLANORA TO-DO INTEGRATION
    // ─────────────────────────────────────────────────────────────

    private fun sendGroceryToPlanora(appLauncher: ExternalAppLauncher) {
        val itemsToSend = _state.value.selectedGroceryItems.toList()
        if (itemsToSend.isEmpty()) {
            viewModelScope.launch {
                _effects.send(
                    FoodEffect.ShowToast(
                        trEn(
                            "Lütfen göndermek için en az bir malzeme seçin.",
                            "Please select at least one ingredient to send."
                        )
                    )
                )
            }
            return
        }
        val title = _state.value.groceryListTitle.ifBlank {
            trEn("Market Alışveriş Listesi", "Grocery Shopping List")
        }
        val success = appLauncher.sendToPlanoraTodo(title, itemsToSend)
        _state.update {
            it.copy(
                isGroceryListSheetOpen = false,
                isSmartMealSheetOpen = false
            )
        }
        viewModelScope.launch {
            if (success) {
                _effects.send(
                    FoodEffect.ShowToast(
                        trEnFmt("{0} malzeme Planora görev listesine aktarıldı.", "{0} ingredients sent to Planora to-do list.", itemsToSend.size)
                    )
                )
            } else {
                _effects.send(
                    FoodEffect.ShowToast(
                        trEn(
                            "Planora cihazınızda yüklü değil. Liste panoya kopyalandı.",
                            "Planora is not installed on your device. List copied to clipboard."
                        )
                    )
                )
            }
        }
    }
}
