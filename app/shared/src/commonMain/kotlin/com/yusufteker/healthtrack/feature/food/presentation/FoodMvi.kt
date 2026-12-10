package com.yusufteker.healthtrack.feature.food.presentation

import androidx.compose.ui.graphics.ImageBitmap
import com.yusufteker.healthtrack.core.model.CustomFoodIngredient
import com.yusufteker.healthtrack.core.model.CustomFoodItem
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.DailyMealPlan
import com.yusufteker.healthtrack.core.model.MealSlotSuggestion
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.FoodQuickShortcutsConfig
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.model.NutrientProgress
import com.yusufteker.healthtrack.core.model.NutrientSynergyTip
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.QuickFoodShortcut
import com.yusufteker.healthtrack.core.model.RestModeConfig
import com.yusufteker.healthtrack.core.model.RestModeReason
import com.yusufteker.healthtrack.core.model.SmartMealSuggestion
import com.yusufteker.healthtrack.core.model.WaterEntry
import com.yusufteker.healthtrack.core.network.FoodAiResultDto
import com.yusufteker.healthtrack.core.network.HealthAiQuotaDto
import com.yusufteker.healthtrack.core.sync.EnergyBankSnapshot
import com.yusufteker.healthtrack.core.sync.MealRoutineSuggestion
import com.yusufteker.healthtrack.core.sync.NutritionScoreBreakdown
import com.yusufteker.healthtrack.core.sync.SleepScoreResult
import com.yusufteker.healthtrack.core.utils.ExternalAppLauncher
import com.yusufteker.healthtrack.core.utils.MealSlotResolver
import com.yusufteker.healthtrack.core.utils.getCurrentLocalHour
import com.yusufteker.healthtrack.core.utils.getTodayIso

enum class SmartMealFilterType {
    FROM_USER_DB,
    QUICK,
    FEW_INGREDIENTS,
    EXCLUDE_RECENT_3_DAYS,
    HIGH_PROTEIN
}

data class CalorieLimitWarning(
    val consumedCalories: Int,
    val targetCalories: Int,
    val exceededByCalories: Int,
    val isToday: Boolean
)

data class RecentlyDeletedFoodItem(
    val item: FoodItem,
    val date: String,
    val deletedAtMs: Long
)

data class FoodState(
    val selectedDate: String = getTodayIso(),
    val rawText: String = "",
    val currentFoodLog: FoodLog? = null,
    val items: List<FoodItem> = emptyList(),
    val totalCalories: Int = 0,
    val summary: String? = null,
    val isCalculatingAi: Boolean = false,
    val isSaving: Boolean = false,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
    val nutritionGoal: NutritionGoal = NutritionGoal(id = "default", userId = 0),
    val fitnessGoal: FitnessGoal = FitnessGoal.MAINTAIN,
    val selectedDateWeightKg: Double? = null,
    val isWeightExactForDate: Boolean = false,
    val weightRecordDate: String? = null,
    val effectiveProteinTarget: Double = 80.0,
    val nutrientBars: List<NutrientProgress> = emptyList(),
    val isEditGoalsDialogOpen: Boolean = false,
    val latestWeightKg: Double? = null,
    val latestBodyFatPercent: Double? = null,
    val weightDifferenceKg: Double? = null,
    val recentWeights: List<Double> = emptyList(),
    val pendingAiResult: FoodAiResultDto? = null,
    val isAiReviewSheetOpen: Boolean = false,
    val customFoods: List<CustomFoodItem> = emptyList(),
    val favoriteFoodIds: Set<String> = emptySet(),
    val frequentFoods: List<FoodItem> = emptyList(),
    val yesterdayItems: List<FoodItem> = emptyList(),
    val yesterdayTotalCalories: Int = 0,
    val isAddCustomFoodDialogOpen: Boolean = false,
    val isAnalyzingCustomFoodAi: Boolean = false,
    val customFoodAiResult: FoodAiResultDto? = null,
    val customFoodAiPromptUsed: String = "",
    val customFoodAiError: String? = null,

    // ── 2.A: Su & Hidrasyon + Bio-Telemetri (Bevel Paket 1) ──
    val burnedCalories: Int = 0,
    val workoutDurationMinutes: Int = 0,
    val waterEntry: WaterEntry? = null,
    val dynamicWaterTargetMl: Int = 2500,
    val nutritionScore: NutritionScoreBreakdown = NutritionScoreBreakdown.empty(),
    val energyBank: EnergyBankSnapshot = EnergyBankSnapshot.empty(),
    val sleepScore: SleepScoreResult? = null,

    // ── 1: Akıllı Öğün & "Ne Yesem?" Önerisi ──
    val isSmartMealSheetOpen: Boolean = false,
    val smartMealSuggestions: List<SmartMealSuggestion> = emptyList(),
    val latestAiRecipe: SmartMealSuggestion? = null,
    val isSmartMealFromUserDb: Boolean = false,
    val isSmartMealOnlyQuick: Boolean = false,
    val isSmartMealOnlyFewIngredients: Boolean = false,
    val isSmartMealExcludeRecent3Days: Boolean = true,
    val isSmartMealHighProtein: Boolean = false,
    val isGeneratingAiCustomRecipe: Boolean = false,
    val excludedIngredients: Set<String> = emptySet(),
    val favoriteIngredients: Set<String> = emptySet(),

    // ── 2.B: Besin Sinerjisi & Emilim İpuçları ──
    val synergyTips: List<NutrientSynergyTip> = emptyList(),
    val dismissedTipIds: Set<String> = emptySet(),

    // ── 2.D: Fotoğraftan / Barkoddan / Besin Etiketinden Ekleme ──
    val isPhotoScanSheetOpen: Boolean = false,
    val isPhotoScanAnalyzing: Boolean = false,
    val photoScanTarget: FoodScanTarget = FoodScanTarget.MEAL_PHOTO,
    val lastScannedPhotoBitmap: ImageBitmap? = null,

    // ── Market Listesi & Planora Entegrasyonu ──
    val isGroceryListSheetOpen: Boolean = false,
    val groceryListTitle: String = "",
    val groceryItems: List<String> = emptyList(),
    val selectedGroceryItems: Set<String> = emptySet(),

    // ── Günün Öğün Önerisi (Daily AI Meal Plan) ──
    val isDailyMealSuggestionBannerVisible: Boolean = false,
    val isDailyMealPlanSheetOpen: Boolean = false,
    val isGeneratingDailyMealPlan: Boolean = false,
    val dailyMealPlan: DailyMealPlan? = null,
    val addedMealSlotTypes: Set<MealSlotType> = emptySet(),

    // ── AI Kota & Oturum ──
    val aiQuota: HealthAiQuotaDto? = null,
    val hasCustomGeminiKey: Boolean = false,
    val isGuest: Boolean = false,
    val calorieLimitWarning: CalorieLimitWarning? = null,

    // ── Akıllı UX: Non-blocking AI, Geri Al, Öğün Slotları & Rutin ──
    val pendingAiQueryText: String? = null,
    val recentlyDeletedItem: RecentlyDeletedFoodItem? = null,
    val selectedMealSlot: MealSlotType = MealSlotResolver.inferMealSlotFromHour(getCurrentLocalHour()),
    val routineSuggestion: MealRoutineSuggestion? = null,
    val dismissedRoutineSlotKey: String? = null,
    val yesterdayItemsBySlot: Map<MealSlotType, List<FoodItem>> = emptyMap(),

    // ── Dinlenme Modu (yalnızca aktifken ince kapsül gösterilir) ──
    val restModeConfig: RestModeConfig = RestModeConfig(),
    val isRestModeSheetOpen: Boolean = false,

    // ── Hızlı Favori / En Çok Tüketilen Yemek Kısayolları (Uygulama + Widget) ──
    val quickFoodShortcuts: List<QuickFoodShortcut> = emptyList(),
    val quickFoodCandidates: List<QuickFoodShortcut> = emptyList(),
    val foodShortcutsConfig: FoodQuickShortcutsConfig = FoodQuickShortcutsConfig()
)

enum class FoodScanTarget {
    MEAL_PHOTO,    // Görselden Kalori & Malzeme Ayrıştırma (Tabak / Yemek Fotoğrafı)
    DAILY_MEAL,    // Günlük Öğünüme Ekle (Etiket / Barkod)
    INVENTORY,     // Envanterime (Özel Ürünlerime) Ekle
    MENU           // Restoran Menüsünden Kutu Kutu Seç
}

sealed interface FoodIntent {
    data class OnDateChanged(val newDate: String) : FoodIntent
    data class OnRawTextChanged(val text: String) : FoodIntent
    data object OnCalculateAiClicked : FoodIntent
    data object OnCancelAiCalculation : FoodIntent
    data object OnDismissAiReview : FoodIntent
    data class OnConfirmAiReview(val items: List<FoodItem>? = null) : FoodIntent
    data object OnSaveManualClicked : FoodIntent
    data class OnRemoveItem(val itemId: String) : FoodIntent
    data object OnUndoRemoveItem : FoodIntent
    data object OnDismissUndoRemove : FoodIntent
    data class OnUpdateFoodItem(val itemId: String, val updatedItem: FoodItem) : FoodIntent
    data class OnScaleFoodItem(val itemId: String, val multiplier: Double) : FoodIntent
    data class OnSelectMealSlot(val slot: MealSlotType) : FoodIntent
    data object OnApplyRoutineSuggestion : FoodIntent
    data object OnDismissRoutineSuggestion : FoodIntent
    data class OnRepeatYesterdayMealSlot(val slot: MealSlotType) : FoodIntent
    data object OnClearFoodLog : FoodIntent
    data class OnAddItem(
        val name: String,
        val portion: String,
        val calories: Int,
        val proteinG: Double = 0.0,
        val carbsG: Double = 0.0,
        val fatG: Double = 0.0,
        val fiberG: Double = 0.0,
        val micronutrients: List<Micronutrient> = emptyList(),
        val iconKey: String? = null,
        val mealSlot: MealSlotType? = null
    ) : FoodIntent
    data class OnAddMultipleItems(
        val items: List<FoodItem>,
        val summaryNote: String? = null
    ) : FoodIntent
    // ── Tek Tık Tekrarla (AI Kotasız Sık / Dünkü Öğün) ──
    data class OnQuickRepeatFoodItem(val item: FoodItem) : FoodIntent
    data object OnRepeatYesterdayAllMeals : FoodIntent
    data object OnOpenEditGoalsDialog : FoodIntent
    data object OnCloseEditGoalsDialog : FoodIntent
    data class OnSaveGoals(val goal: NutritionGoal, val fitnessGoal: FitnessGoal = FitnessGoal.MAINTAIN) : FoodIntent
    data object OnDismissInfoMessage : FoodIntent
    data object OnDismissErrorMessage : FoodIntent
    data class OnToggleFavoriteFood(val foodId: String) : FoodIntent
    data class OnHideFrequentFood(val foodName: String) : FoodIntent
    data object OnOpenAddCustomFoodDialog : FoodIntent
    data object OnCloseAddCustomFoodDialog : FoodIntent
    data class OnSaveCustomFood(
        val name: String,
        val brand: String?,
        val portionUnit: String,
        val calories: Int,
        val proteinG: Double = 0.0,
        val carbsG: Double = 0.0,
        val fatG: Double = 0.0,
        val fiberG: Double = 0.0,
        val categoryName: String = "ALL",
        val makeFavorite: Boolean = false,
        val iconKey: String? = null,
        val micronutrients: List<Micronutrient> = emptyList(),
        val ingredients: List<CustomFoodIngredient> = emptyList(),
        val baseAmount: Double = 1.0,
        val baseUnitLabel: String = "",
        val presetLevels: List<Double> = emptyList(),
        val addToTodayMeal: Boolean = true
    ) : FoodIntent
    data class OnDeleteCustomFood(val id: String) : FoodIntent
    data class OnUpdateCustomFoodMeta(
        val id: String,
        val name: String,
        val iconKey: String?
    ) : FoodIntent
    data class OnAnalyzeCustomFoodAi(val prompt: String, val isMixMode: Boolean) : FoodIntent
    data object OnConsumeCustomFoodAiResult : FoodIntent
    data object OnDismissCustomFoodAiError : FoodIntent

    // ── 2.A: Su & Hidrasyon Intent'leri ──
    data class OnAddWater(val deltaMl: Int) : FoodIntent
    data object OnResetWater : FoodIntent

    // ── 1: Akıllı Öğün Intent'leri ──
    data object OnOpenSmartMealSheet : FoodIntent
    data object OnCloseSmartMealSheet : FoodIntent
    data class OnToggleSmartMealFilter(val filterType: SmartMealFilterType) : FoodIntent
    data class OnAddSuggestedMeal(val meal: SmartMealSuggestion) : FoodIntent
    data object OnRequestCustomAiMealSuggestion : FoodIntent
    data object OnDismissAiRecipe : FoodIntent
    data class OnToggleExcludedIngredient(val ingredient: String) : FoodIntent
    data class OnAddCustomExcludedIngredient(val ingredient: String) : FoodIntent
    data class OnToggleFavoriteIngredient(val ingredient: String) : FoodIntent
    data class OnAddCustomFavoriteIngredient(val ingredient: String) : FoodIntent

    // ── 2.B: Besin Sinerjisi Intent'i ──
    data class OnDismissSynergyTip(val tipId: String) : FoodIntent

    // ── 2.D: Fotoğraf / Etiket Tarama Intent'leri ──
    data class OnOpenPhotoScanSheet(
        val initialTarget: FoodScanTarget = FoodScanTarget.MEAL_PHOTO
    ) : FoodIntent
    data object OnClosePhotoScanSheet : FoodIntent
    data class OnSetPhotoScanTarget(val target: FoodScanTarget) : FoodIntent
    data class OnAnalyzePhotoOrLabel(
        val textOrPrompt: String,
        val imageBase64: String? = null,
        val target: FoodScanTarget = FoodScanTarget.MEAL_PHOTO,
        val customName: String? = null,
        val photoBitmap: ImageBitmap? = null
    ) : FoodIntent
    data class OnLookupBarcode(
        val barcode: String,
        val target: FoodScanTarget = FoodScanTarget.INVENTORY,
        val customName: String? = null
    ) : FoodIntent
    data class OnSaveAiItemsToInventory(val items: List<FoodItem>) : FoodIntent
    data class OnSaveSingleAiItemToInventory(val item: FoodItem) : FoodIntent
    data object OnSwitchToMenuPicker : FoodIntent

    // ── Market Listesi & Planora Intent'leri ──
    data class OnOpenGroceryListSheet(val title: String, val items: List<String>) : FoodIntent
    data object OnCloseGroceryListSheet : FoodIntent
    data class OnGroceryTitleChanged(val title: String) : FoodIntent
    data class OnAddCustomGroceryItem(val item: String) : FoodIntent
    data class OnToggleGroceryItem(val item: String) : FoodIntent
    data class OnSendGroceryToPlanora(val appLauncher: ExternalAppLauncher) : FoodIntent

    // ── Günün Öğün Önerisi Intent'leri ──
    data object OnOpenDailyMealPlan : FoodIntent
    data object OnCloseDailyMealPlanSheet : FoodIntent
    data object OnDismissDailyMealPlanBanner : FoodIntent
    data object OnRegenerateDailyMealPlan : FoodIntent
    data class OnAddSuggestedMealSlot(val slot: MealSlotSuggestion) : FoodIntent
    data object OnAddEntireDailyMealPlan : FoodIntent
    data object OnDismissCalorieLimitWarning : FoodIntent
    data object OnRefreshBioTelemetry : FoodIntent

    // ── Dinlenme Modu Intent'leri ──
    data object OnOpenRestModeSheet : FoodIntent
    data object OnCloseRestModeSheet : FoodIntent
    data class OnActivateRestMode(
        val reason: RestModeReason,
        val durationDays: Int?,
        val muteReminders: Boolean
    ) : FoodIntent
    data object OnDisableRestMode : FoodIntent

    // ── Hızlı Favori Yemek Kısayolları ──
    data class OnQuickAddFoodShortcut(val shortcut: QuickFoodShortcut) : FoodIntent
    data class OnSaveFoodShortcutsConfig(val config: FoodQuickShortcutsConfig) : FoodIntent
}

sealed interface FoodEffect {
    data class ShowToast(val message: String) : FoodEffect
}
