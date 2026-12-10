package com.yusufteker.healthtrack.feature.food.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.CustomFoodIngredient
import com.yusufteker.healthtrack.core.model.CustomFoodItem
import com.yusufteker.healthtrack.core.model.DailyMealPlan
import com.yusufteker.healthtrack.core.model.DeviceSleepRecord
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.MealSlotSuggestion
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.model.NutrientProgress
import com.yusufteker.healthtrack.core.model.NutrientSynergyTip
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.RestModeConfig
import com.yusufteker.healthtrack.core.model.RestModeReason
import com.yusufteker.healthtrack.core.model.SmartMealSuggestion
import com.yusufteker.healthtrack.core.model.WaterEntry
import com.yusufteker.healthtrack.core.network.FoodAiResultDto
import com.yusufteker.healthtrack.core.network.HealthAiQuotaDto
import com.yusufteker.healthtrack.core.sync.BioTelemetryScoreEngine
import com.yusufteker.healthtrack.core.sync.MealRoutineSuggestion
import com.yusufteker.healthtrack.feature.food.presentation.components.AddCustomFoodDialog
import com.yusufteker.healthtrack.feature.food.presentation.components.DailyMealPlanBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.DailyMealSuggestionBanner
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodAiReviewBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodMenuPickerSheetContent
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodBentoRow
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodHydrationAndSmartMealRow
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodIconSelector
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodPhotoScanBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodTableCard
import com.yusufteker.healthtrack.feature.food.presentation.components.InventoryMixStudioDialog
import com.yusufteker.healthtrack.feature.food.presentation.components.NutrientBarsView
import com.yusufteker.healthtrack.feature.food.presentation.components.QuickFoodPresetsView
import com.yusufteker.healthtrack.feature.food.presentation.components.SmartMealMatcherContent
import com.yusufteker.healthtrack.feature.food.presentation.components.SmartMealTab
import com.yusufteker.healthtrack.theme.HealthTrackTheme
import com.yusufteker.healthtrack.core.i18n.AppLanguage

private val sampleFoodItems = listOf(
    FoodItem(
        id = "1",
        name = "Yulaf Ezmesi & Muz",
        formattedPortion = "1 Kase (80g)",
        calories = 380,
        proteinG = 12.5,
        carbsG = 68.0,
        fatG = 6.0,
        fiberG = 9.4,
        mealSlot = MealSlotType.BREAKFAST
    ),
    FoodItem(
        id = "2",
        name = "Izgara Tavuk Göğsü",
        formattedPortion = "200g",
        calories = 330,
        proteinG = 62.0,
        carbsG = 0.0,
        fatG = 7.2,
        fiberG = 0.0,
        mealSlot = MealSlotType.LUNCH
    ),
    FoodItem(
        id = "3",
        name = "Zeytinyağlı Akdeniz Salata",
        formattedPortion = "1 Porsiyon",
        calories = 190,
        proteinG = 4.2,
        carbsG = 11.0,
        fatG = 14.5,
        fiberG = 4.8,
        mealSlot = MealSlotType.DINNER
    )
)

private val sampleNutrientBars = listOf(
    NutrientProgress(key = "protein", label = "Protein", current = 78.7, target = 140.0, unit = "g", colorHex = "#0df2a6"),
    NutrientProgress(key = "carbs", label = "Karbonhidrat", current = 79.0, target = 220.0, unit = "g", colorHex = "#06b6d4"),
    NutrientProgress(key = "fat", label = "Yağ", current = 27.7, target = 65.0, unit = "g", colorHex = "#f59e0b"),
    NutrientProgress(key = "fiber", label = "Lif", current = 14.2, target = 30.0, unit = "g", colorHex = "#10b981"),
    NutrientProgress(key = "magnesium", label = "Magnezyum", current = 280.0, target = 400.0, unit = "mg", colorHex = "#8b5cf6"),
    NutrientProgress(key = "iron", label = "Demir", current = 11.5, target = 18.0, unit = "mg", colorHex = "#ec4899")
)

private val samplePreviewSleep = BioTelemetryScoreEngine.calculateSleepScore(
    DeviceSleepRecord(
        date = "2026-11-06",
        totalSleepMinutes = 462,
        deepMinutes = 86,
        remMinutes = 104,
        coreMinutes = 272,
        awakeMinutes = 18,
        restingHeartRateBpm = 56,
        hrvMs = 64.0,
        sourceName = "Apple Watch"
    )
)

private val samplePreviewNutritionScore = BioTelemetryScoreEngine.calculateNutritionScore(
    consumedCalories = 1860,
    targetCalories = 2100,
    proteinG = 136.0,
    proteinTargetG = 140.0,
    carbsG = 195.0,
    carbsTargetG = 220.0,
    fatG = 58.0,
    fatTargetG = 65.0,
    fiberG = 24.0,
    fiberTargetG = 30.0,
    waterMl = 2100,
    waterTargetMl = 2500
)

private val populatedFoodState = FoodState(
    selectedDate = "2026-11-06",
    rawText = "",
    items = sampleFoodItems,
    totalCalories = 900,
    yesterdayItems = sampleFoodItems.take(2),
    yesterdayTotalCalories = 710,
    summary = "Günün ilk 3 öğünü kaydedildi. Protein alımı hedefin %56'sına ulaştı.",
    nutritionGoal = NutritionGoal(
        id = "goal_1",
        userId = 1,
        calories = 2100,
        proteinG = 140.0,
        carbsG = 220.0,
        fatG = 65.0,
        fiberG = 30.0
    ),
    fitnessGoal = FitnessGoal.BUILD_MUSCLE,
    selectedDateWeightKg = 73.4,
    isWeightExactForDate = true,
    effectiveProteinTarget = 140.0,
    nutrientBars = sampleNutrientBars,
    latestWeightKg = 73.4,
    weightDifferenceKg = -0.3,
    recentWeights = listOf(74.0, 73.8, 73.7, 73.5, 73.4),
    waterEntry = WaterEntry(date = "2026-11-06", userId = 1, amountMl = 1750, targetMl = 2500),
    dynamicWaterTargetMl = 2500,
    nutritionScore = samplePreviewNutritionScore,
    sleepScore = samplePreviewSleep,
    energyBank = BioTelemetryScoreEngine.calculateEnergyBank(
        sleepScore = samplePreviewSleep,
        burnedCalories = 320,
        workoutDurationMinutes = 35,
        yesterdayBurnedCalories = 280,
        nutritionScore = samplePreviewNutritionScore,
        waterMl = 1750,
        waterTargetMl = 2500,
        currentHour = 16,
        isToday = true
    ),
    synergyTips = listOf(
        NutrientSynergyTip(
            id = "tip_sample",
            title = "🌱 Demir Emilimini 3 Kat Artırın",
            description = "Öğününüzdeki bitkisel demiri en iyi şekilde emmek için limon ekleyin.",
            highlightNutrient = "Demir + C Vitamini"
        )
    ),
    selectedMealSlot = MealSlotType.SNACK,
    routineSuggestion = MealRoutineSuggestion(
        slot = MealSlotType.SNACK,
        items = listOf(
            FoodItem(
                id = "routine_1",
                name = "Süzme Yoğurt & Ceviz",
                formattedPortion = "150g",
                calories = 210,
                proteinG = 14.0,
                carbsG = 6.0,
                fatG = 14.0,
                mealSlot = MealSlotType.SNACK
            )
        ),
        totalCalories = 210,
        matchDaysCount = 4
    ),
    yesterdayItemsBySlot = mapOf(
        MealSlotType.SNACK to listOf(
            FoodItem(
                id = "y_snack",
                name = "Yeşil Elma & Badem",
                formattedPortion = "1 Porsiyon",
                calories = 175,
                proteinG = 4.0,
                carbsG = 22.0,
                fatG = 8.0,
                mealSlot = MealSlotType.SNACK
            )
        )
    )
)

@Preview
@Composable
fun FoodScreenDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        FoodScreen(
            state = populatedFoodState,
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun FoodScreenLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        FoodScreen(
            state = populatedFoodState,
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun FoodScreenNonBlockingAiAndUndoDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        FoodScreen(
            state = populatedFoodState.copy(
                isCalculatingAi = true,
                pendingAiQueryText = "2 yumurta, 1 dilim tam buğday ekmek",
                recentlyDeletedItem = RecentlyDeletedFoodItem(
                    item = sampleFoodItems.last(),
                    date = "2026-11-06",
                    deletedAtMs = 1L
                )
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun FoodScreenNonBlockingAiAndUndoLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        FoodScreen(
            state = populatedFoodState.copy(
                isCalculatingAi = true,
                pendingAiQueryText = "2 yumurta, 1 dilim tam buğday ekmek",
                recentlyDeletedItem = RecentlyDeletedFoodItem(
                    item = sampleFoodItems.last(),
                    date = "2026-11-06",
                    deletedAtMs = 1L
                )
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun FoodScreenEmptyPreview() {
    HealthTrackTheme(darkTheme = true) {
        FoodScreen(
            state = FoodState(selectedDate = "2026-11-06"),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun FoodTableCardPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            FoodTableCard(
                items = sampleFoodItems,
                totalCalories = 900,
                onRemoveItem = {},
                onClearAll = {}
            )
        }
    }
}

@Preview
@Composable
fun FoodBentoRowPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            FoodBentoRow(
                nutrientBars = sampleNutrientBars,
                latestWeightKg = 73.4,
                weightDifferenceKg = -0.3,
                recentWeights = listOf(74.0, 73.8, 73.7, 73.5, 73.4),
                selectedDate = "2026-11-06",
                isWeightExactForDate = true
            )
        }
    }
}

@Preview
@Composable
fun NutrientBarsViewPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            NutrientBarsView(
                bars = sampleNutrientBars,
                onEditGoalsClick = {}
            )
        }
    }
}

@Preview
@Composable
fun QuickFoodPresetsViewPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            QuickFoodPresetsView(
                onAddFood = { _, _, _, _, _, _, _ -> }
            )
        }
    }
}

@Preview
@Composable
fun FoodHydrationAndSmartMealRowPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            FoodHydrationAndSmartMealRow(
                waterEntry = WaterEntry(date = "2026-11-06", userId = 1, amountMl = 1500, targetMl = 2500),
                dynamicWaterTargetMl = 2500,
                nutrientBars = sampleNutrientBars,
                remainingCalories = 1200,
                onAddWater = {},
                onResetWater = {},
                onOpenSmartMeal = {},
                synergyTips = listOf(
                    NutrientSynergyTip(
                        id = "tip_sample",
                        title = "🌱 Demir Emilimini 3 Kat Artırın",
                        description = "Öğününüzdeki bitkisel demiri en iyi şekilde emmek için limon ekleyin.",
                        highlightNutrient = "Demir + C Vitamini"
                    )
                ),
                onDismissSynergyTip = {}
            )
        }
    }
}

@Preview
@Composable
fun AddCustomFoodDialogPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        AddCustomFoodDialog(
            onDismiss = {},
            onSave = { _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> }
        )
    }
}

@Preview
@Composable
fun AddCustomFoodDialogPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        AddCustomFoodDialog(
            onDismiss = {},
            onSave = { _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> }
        )
    }
}

private val previewCustomFoods = listOf(
    CustomFoodItem(
        id = "cf_1",
        name = "Proteinli Yulaf Lapası",
        brand = "FitKahvaltı",
        portionUnit = "1 Kase",
        calories = 360,
        proteinG = 28.0,
        carbsG = 45.0,
        fatG = 6.0,
        ingredients = listOf(
            CustomFoodIngredient(
                id = "ing_1",
                name = "Yulaf Ezmesi",
                unitLabel = "g",
                defaultAmount = 50.0,
                stepAmount = 10.0,
                presetLevels = listOf(30.0, 50.0, 70.0, 100.0),
                baseCalories = 185,
                baseProteinG = 6.5,
                baseCarbsG = 33.0,
                baseFatG = 3.5
            ),
            CustomFoodIngredient(
                id = "ing_2",
                name = "Yarım Yağlı Süt",
                unitLabel = "ml",
                defaultAmount = 150.0,
                stepAmount = 50.0,
                presetLevels = listOf(100.0, 150.0, 200.0, 250.0),
                baseCalories = 75,
                baseProteinG = 5.0,
                baseCarbsG = 7.2,
                baseFatG = 2.9
            ),
            CustomFoodIngredient(
                id = "ing_3",
                name = "Whey Protein Tozu",
                unitLabel = "Ölçek",
                defaultAmount = 1.0,
                stepAmount = 0.5,
                presetLevels = listOf(0.5, 1.0, 1.5, 2.0),
                baseCalories = 100,
                baseProteinG = 20.0,
                baseCarbsG = 1.5,
                baseFatG = 1.0
            )
        )
    ),
    CustomFoodItem(
        id = "cf_2",
        name = "Filtre Kahve",
        brand = "Starbucks",
        portionUnit = "250 ml",
        calories = 4,
        proteinG = 0.3,
        carbsG = 0.0,
        fatG = 0.1
    ),
    CustomFoodItem(
        id = "cf_3",
        name = "Tavuklu Kinoa Salatası",
        brand = "Ev Yapımı",
        portionUnit = "1 Porsiyon",
        calories = 420,
        proteinG = 42.0,
        carbsG = 35.0,
        fatG = 11.0
    ),
    CustomFoodItem(
        id = "cf_4",
        name = "Fıstık Ezmesi",
        brand = "Züber",
        portionUnit = "30 g",
        calories = 175,
        proteinG = 8.0,
        carbsG = 5.0,
        fatG = 14.0
    )
)

@Preview
@Composable
fun InventoryMixStudioDialogPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        InventoryMixStudioDialog(
            customFoods = previewCustomFoods,
            initialSelectedItem = null,
            onDismiss = {},
            onOpenCreateCustomFood = {},
            onAddItemsToMeal = { _, _ -> }
        )
    }
}

@Preview
@Composable
fun InventoryMixStudioDialogPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        InventoryMixStudioDialog(
            customFoods = previewCustomFoods,
            initialSelectedItem = null,
            onDismiss = {},
            onOpenCreateCustomFood = {},
            onAddItemsToMeal = { _, _ -> }
        )
    }
}

@Preview
@Composable
fun InventoryMixStudioDialogDetailPreview() {
    HealthTrackTheme(darkTheme = true) {
        InventoryMixStudioDialog(
            customFoods = previewCustomFoods,
            initialSelectedItem = previewCustomFoods.first(),
            onDismiss = {},
            onOpenCreateCustomFood = {},
            onAddItemsToMeal = { _, _ -> }
        )
    }
}

@Preview
@Composable
fun FoodIconSelectorPreview() {
    HealthTrackTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            FoodIconSelector(
                selectedKey = "creatine",
                onSelectKey = {}
            )
        }
    }
}

@Preview
@Composable
fun FoodPhotoScanBottomSheetPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        FoodPhotoScanBottomSheet(
            isAnalyzing = false,
            initialTarget = FoodScanTarget.MEAL_PHOTO,
            aiQuota = HealthAiQuotaDto(isPremium = false, dailyRemaining = 1, dailyLimit = 3),
            onAnalyze = { _, _, _, _, _ -> },
            onOpenPro = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun FoodPhotoScanBottomSheetPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        FoodPhotoScanBottomSheet(
            isAnalyzing = false,
            initialTarget = FoodScanTarget.MEAL_PHOTO,
            aiQuota = HealthAiQuotaDto(isPremium = false, dailyRemaining = 3, dailyLimit = 3),
            onAnalyze = { _, _, _, _, _ -> },
            onOpenPro = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun FoodPhotoScanBottomSheetExhaustedPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        FoodPhotoScanBottomSheet(
            isAnalyzing = false,
            initialTarget = FoodScanTarget.MEAL_PHOTO,
            aiQuota = HealthAiQuotaDto(isPremium = false, dailyRemaining = 0, dailyLimit = 3),
            onAnalyze = { _, _, _, _, _ -> },
            onOpenPro = {},
            onDismiss = {}
        )
    }
}

private val sampleMealPhotoAiResult = FoodAiResultDto(
    dishName = "Kremalı Mantarlı Tavuk",
    summary = "Yüksek proteinli tavuk göğsü, taze mantar ve kremalı sos ile dengeli bir ana öğün.",
    totalCalories = 316,
    items = listOf(
        FoodItem(
            id = "p1",
            name = "Tavuk Göğsü",
            formattedPortion = "75g",
            calories = 124,
            proteinG = 23.2,
            carbsG = 0.0,
            fatG = 2.7
        ),
        FoodItem(
            id = "p2",
            name = "Mantar",
            formattedPortion = "100g",
            calories = 22,
            proteinG = 3.1,
            carbsG = 3.3,
            fatG = 0.3,
            fiberG = 1.0
        ),
        FoodItem(
            id = "p3",
            name = "Krema",
            formattedPortion = "50g",
            calories = 170,
            proteinG = 1.2,
            carbsG = 1.8,
            fatG = 17.5
        )
    )
)

private val sampleBurgerPhotoAiResult = FoodAiResultDto(
    dishName = "Bacon Cheeseburger",
    summary = "Yemeğin tamamı: Hamburger ekmeği, dana burger köftesi, çıtır bacon ve cheddar peyniri.",
    totalCalories = 675,
    items = listOf(
        FoodItem(
            id = "b1",
            name = "Hamburger Ekmeği",
            formattedPortion = "60g",
            calories = 165,
            proteinG = 5.5,
            carbsG = 30.0,
            fatG = 2.4
        ),
        FoodItem(
            id = "b2",
            name = "Dana Burger Köftesi",
            formattedPortion = "120g",
            calories = 290,
            proteinG = 26.0,
            carbsG = 1.0,
            fatG = 20.0
        ),
        FoodItem(
            id = "b3",
            name = "Bacon",
            formattedPortion = "25g",
            calories = 125,
            proteinG = 9.0,
            carbsG = 0.4,
            fatG = 9.8
        ),
        FoodItem(
            id = "b4",
            name = "Cheddar Peyniri",
            formattedPortion = "25g",
            calories = 95,
            proteinG = 6.0,
            carbsG = 0.5,
            fatG = 7.8
        )
    )
)

@Preview
@Composable
fun FoodAiReviewBurgerPhotoPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        FoodAiReviewBottomSheet(
            aiResult = sampleBurgerPhotoAiResult,
            target = FoodScanTarget.MEAL_PHOTO,
            selectedMealSlot = MealSlotType.LUNCH,
            onMealSlotChange = {},
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun FoodAiReviewBurgerPhotoPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        FoodAiReviewBottomSheet(
            aiResult = sampleBurgerPhotoAiResult,
            target = FoodScanTarget.MEAL_PHOTO,
            selectedMealSlot = MealSlotType.LUNCH,
            onMealSlotChange = {},
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun FoodAiReviewMealPhotoBreakdownPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        FoodAiReviewBottomSheet(
            aiResult = sampleMealPhotoAiResult,
            target = FoodScanTarget.MEAL_PHOTO,
            selectedMealSlot = MealSlotType.DINNER,
            onMealSlotChange = {},
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun FoodAiReviewMealPhotoBreakdownPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        FoodAiReviewBottomSheet(
            aiResult = sampleMealPhotoAiResult,
            target = FoodScanTarget.MEAL_PHOTO,
            selectedMealSlot = MealSlotType.DINNER,
            onMealSlotChange = {},
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun FoodAiReviewBottomSheetPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        FoodAiReviewBottomSheet(
            aiResult = FoodAiResultDto(
                summary = "1 kutu Pınar Protein Süt ve 1 paket Fellas Bar tespit edildi.",
                totalCalories = 450,
                items = sampleFoodItems
            ),
            target = FoodScanTarget.INVENTORY,
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun FoodAiReviewBottomSheetPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        FoodAiReviewBottomSheet(
            aiResult = FoodAiResultDto(
                summary = "1 kutu Pınar Protein Süt ve 1 paket Fellas Bar tespit edildi.",
                totalCalories = 450,
                items = sampleFoodItems
            ),
            target = FoodScanTarget.DAILY_MEAL,
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun FoodAiReviewHealthyMealPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        FoodAiReviewBottomSheet(
            aiResult = FoodAiResultDto(
                summary = "Izgara tavuk göğsü, yulaf ve zeytinyağlı salata dengeli ve yüksek proteinli analiz edildi.",
                totalCalories = 900,
                items = sampleFoodItems
            ),
            target = FoodScanTarget.DAILY_MEAL,
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun FoodAiReviewHealthyMealPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        FoodAiReviewBottomSheet(
            aiResult = FoodAiResultDto(
                summary = "Izgara tavuk göğsü, yulaf ve zeytinyağlı salata dengeli ve yüksek proteinli analiz edildi.",
                totalCalories = 900,
                items = sampleFoodItems
            ),
            target = FoodScanTarget.DAILY_MEAL,
            onDismiss = {},
            onConfirm = {},
            onSaveToInventory = {}
        )
    }
}

@Preview
@Composable
fun DailyMealSuggestionBannerPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            DailyMealSuggestionBanner(
                onOpenPlan = {},
                onDismiss = {}
            )
        }
    }
}

@Preview
@Composable
fun DailyMealSuggestionBannerPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            DailyMealSuggestionBanner(
                onOpenPlan = {},
                onDismiss = {}
            )
        }
    }
}

private val sampleDailyMealPlan = DailyMealPlan(
    id = "sample_plan",
    userId = 1,
    dateIso = "2026-11-11",
    headline = "Günün 4 Öğünlük Beslenme Planı 🥗",
    deficiencySummary = "Son 3 gündeki beslenmeniz incelendi: Protein hedefin 24g gerisinde kaldı, lif ve demir alımı düşük. Bu eksikleri kapatacak pratik market tarifleri:",
    detectedDeficiencies = listOf("Protein Açığı: 24g", "Lif İhtiyacı: 12g", "Demir & C Vitamini"),
    breakfast = MealSlotSuggestion(
        slot = MealSlotType.BREAKFAST,
        title = "Ispanaklı Lorlu Omlet",
        subtitle = "Demir, C Vitamini & Yüksek Protein",
        prepTimeMinutes = 7,
        ingredients = listOf("2 Adet Yumurta", "50g Lor Peyniri", "1 Avuç Ispanak"),
        instructions = "Ispanağı tavada çevirip yumurta ve lorla pişirin.",
        calories = 310,
        proteinG = 26.0,
        carbsG = 4.0,
        fatG = 16.0,
        fiberG = 3.0,
        keyBenefits = "Güne yüksek protein ve demirle başlatır."
    ),
    lunch = MealSlotSuggestion(
        slot = MealSlotType.LUNCH,
        title = "Izgara Tavuk Göğsü & Brokoli",
        subtitle = "Ultra Saf Kas Proteini & C Vitamini",
        prepTimeMinutes = 12,
        ingredients = listOf("180g Tavuk Göğsü", "150g Brokoli", "Yarım Limon"),
        instructions = "Tavuğu ızgara yapın, brokoliyi buharda haşlayıp limon sıkın.",
        calories = 320,
        proteinG = 42.0,
        carbsG = 8.0,
        fatG = 7.0,
        fiberG = 4.5,
        keyBenefits = "Kas onarımı ve bağışıklık."
    ),
    dinner = MealSlotSuggestion(
        slot = MealSlotType.DINNER,
        title = "Kıymalı Yeşil Mercimek & Yoğurt",
        subtitle = "Bitkisel Lif, Çinko & Kalsiyum",
        prepTimeMinutes = 15,
        ingredients = listOf("1 Porsiyon Yeşil Mercimek", "70g Yağsız Kıyma", "4 Yk Yoğurt"),
        instructions = "Mercimeği kıymayla pişirip yoğurtla tüketin.",
        calories = 410,
        proteinG = 32.0,
        carbsG = 40.0,
        fatG = 12.0,
        fiberG = 12.0,
        keyBenefits = "Yüksek lif ve gece boyu kas doygunluğu."
    ),
    snack = MealSlotSuggestion(
        slot = MealSlotType.SNACK,
        title = "Kabak Çekirdekli Süzme Yoğurt",
        subtitle = "Magnezyum & Kazein Proteini",
        prepTimeMinutes = 0,
        ingredients = listOf("150g Süzme Yoğurt", "1 Yk Kabak Çekirdeği"),
        instructions = "Yoğurdun üzerine çekirdek serpip tüketin.",
        calories = 210,
        proteinG = 19.5,
        carbsG = 6.0,
        fatG = 10.0,
        fiberG = 4.0,
        keyBenefits = "Magnezyum ve kaliteli uyku desteği."
    ),
    totalCalories = 1250,
    totalProteinG = 119.5,
    totalCarbsG = 58.0,
    totalFatG = 45.0,
    totalFiberG = 23.5
)

@Preview
@Composable
fun DailyMealPlanBottomSheetPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        DailyMealPlanBottomSheet(
            plan = sampleDailyMealPlan,
            isLoading = false,
            addedMealSlotTypes = setOf(MealSlotType.BREAKFAST),
            onAddSlot = {},
            onAddEntirePlan = {},
            onRegenerate = {},
            onOpenGroceryForMeal = { _, _ -> },
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun DailyMealPlanBottomSheetPreviewEnglish() {
    HealthTrackTheme(darkTheme = true, language = AppLanguage.EN) {
        DailyMealPlanBottomSheet(
            plan = sampleDailyMealPlan,
            isLoading = false,
            addedMealSlotTypes = setOf(MealSlotType.BREAKFAST),
            onAddSlot = {},
            onAddEntirePlan = {},
            onRegenerate = {},
            onOpenGroceryForMeal = { _, _ -> },
            onDismiss = {}
        )
    }
}

private val sampleSmartMealSuggestions = listOf(
    SmartMealSuggestion(
        id = "preview_chicken_salad",
        title = "Izgara Tavuklu Yeşil Salata",
        subtitle = "Yüksek Protein, Taze Yeşillik & C Vitamini",
        prepTimeMinutes = 12,
        ingredients = listOf("160g Tavuk Göğsü", "1 Büyük Kase Roka & Marul", "1 Domates & 1 Salatalık", "Limon & Zeytinyağı"),
        calories = 305,
        proteinG = 38.0,
        carbsG = 9.0,
        fatG = 11.0,
        fiberG = 4.5,
        instructions = "Tavuğu ızgarada pişirip taze yeşillikler ve limonlu sosla servis edin.",
        matchedFavorites = listOf("Tavuk", "Salata")
    ),
    SmartMealSuggestion(
        id = "preview_chicken_bowl",
        title = "Tavuklu & Avokadolu Kase",
        subtitle = "Temiz Protein, Sağlıklı Yağ & Lif",
        prepTimeMinutes = 10,
        ingredients = listOf("150g Izgara Tavuk Göğsü", "Yarım Avokado", "1 Avuç Mevsim Yeşilliği"),
        calories = 365,
        proteinG = 35.0,
        carbsG = 10.0,
        fatG = 19.0,
        fiberG = 6.5,
        matchedFavorites = listOf("Tavuk")
    ),
    SmartMealSuggestion(
        id = "preview_hummus_veggies",
        title = "Humus & Çıtır Sebze Çubukları",
        subtitle = "Aç & Ye: Bitkisel Lif & Pratik Ara Öğün",
        prepTimeMinutes = 0,
        ingredients = listOf("3 Yemek Kaşığı Humus", "1 Havuç", "1 Salatalık", "1 Kapya Biber"),
        calories = 210,
        proteinG = 7.5,
        carbsG = 24.0,
        fatG = 9.0,
        fiberG = 7.2
    )
)

@Preview
@Composable
fun SmartMealMatcherSuggestionsPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            SmartMealMatcherContent(
                suggestions = sampleSmartMealSuggestions,
                isFromUserDb = false,
                isOnlyQuick = false,
                isOnlyFewIngredients = false,
                isExcludeRecent3Days = true,
                isHighProtein = true,
                isGeneratingAi = false,
                excludedIngredients = setOf("dairy", "nuts"),
                favoriteIngredients = setOf("chicken", "salad"),
                onToggleFilter = {},
                onAddMeal = {},
                onOpenGroceryForMeal = { _, _ -> },
                onRequestAiRecipe = {},
                onOpenDailyMealPlan = {},
                onDismiss = {},
                initialTab = SmartMealTab.SUGGESTIONS
            )
        }
    }
}

@Preview
@Composable
fun SmartMealMatcherSuggestionsPreviewLight() {
    HealthTrackTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            SmartMealMatcherContent(
                suggestions = sampleSmartMealSuggestions,
                isFromUserDb = false,
                isOnlyQuick = false,
                isOnlyFewIngredients = false,
                isExcludeRecent3Days = true,
                isHighProtein = false,
                isGeneratingAi = false,
                excludedIngredients = setOf("dairy"),
                favoriteIngredients = setOf("chicken", "salad"),
                onToggleFilter = {},
                onAddMeal = {},
                onOpenGroceryForMeal = { _, _ -> },
                onRequestAiRecipe = {},
                onOpenDailyMealPlan = {},
                onDismiss = {},
                initialTab = SmartMealTab.SUGGESTIONS
            )
        }
    }
}

@Preview
@Composable
fun SmartMealMatcherPreferencesPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            SmartMealMatcherContent(
                suggestions = sampleSmartMealSuggestions,
                isOnlyQuick = false,
                isOnlyFewIngredients = false,
                isExcludeRecent3Days = true,
                isHighProtein = false,
                isGeneratingAi = false,
                excludedIngredients = setOf("dairy", "nuts", "mantar"),
                favoriteIngredients = setOf("chicken", "salad"),
                onToggleFilter = {},
                onAddMeal = {},
                onOpenGroceryForMeal = { _, _ -> },
                onRequestAiRecipe = {},
                onDismiss = {},
                initialTab = SmartMealTab.PREFERENCES
            )
        }
    }
}

@Preview
@Composable
fun SmartMealMatcherEmptyPreviewDark() {
    HealthTrackTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            SmartMealMatcherContent(
                suggestions = emptyList(),
                isOnlyQuick = true,
                isOnlyFewIngredients = true,
                isExcludeRecent3Days = true,
                isHighProtein = true,
                isGeneratingAi = false,
                excludedIngredients = setOf("dairy", "egg", "chicken"),
                favoriteIngredients = emptySet(),
                onToggleFilter = {},
                onAddMeal = {},
                onOpenGroceryForMeal = { _, _ -> },
                onRequestAiRecipe = {},
                onDismiss = {},
                initialTab = SmartMealTab.SUGGESTIONS
            )
        }
    }
}

private val sampleMenuAiResult = FoodAiResultDto(
    summary = "Yüksek protein ve hedef uyumu için Izgara Tavuk veya Somon Izgara öne çıkıyor.",
    totalCalories = 2520,
    items = listOf(
        FoodItem(
            id = "m1",
            name = "Izgara Tavuk",
            formattedPortion = "1 Porsiyon",
            calories = 420,
            proteinG = 44.0,
            carbsG = 14.0,
            fatG = 12.0,
            fiberG = 3.0
        ),
        FoodItem(
            id = "m2",
            name = "Kremalı Makarna",
            formattedPortion = "1 Porsiyon",
            calories = 740,
            proteinG = 18.0,
            carbsG = 86.0,
            fatG = 34.0,
            fiberG = 4.0
        ),
        FoodItem(
            id = "m3",
            name = "Mercimek Çorbası",
            formattedPortion = "1 Kase",
            calories = 180,
            proteinG = 9.0,
            carbsG = 24.0,
            fatG = 5.0,
            fiberG = 5.0
        ),
        FoodItem(
            id = "m4",
            name = "Klasik Hamburger",
            formattedPortion = "1 Adet",
            calories = 890,
            proteinG = 34.0,
            carbsG = 72.0,
            fatG = 48.0,
            fiberG = 3.0
        ),
        FoodItem(
            id = "m5",
            name = "Sezar Salata",
            formattedPortion = "1 Porsiyon",
            calories = 340,
            proteinG = 22.0,
            carbsG = 12.0,
            fatG = 21.0,
            fiberG = 4.0
        ),
        FoodItem(
            id = "m6",
            name = "Somon Izgara",
            formattedPortion = "1 Porsiyon",
            calories = 490,
            proteinG = 38.0,
            carbsG = 8.0,
            fatG = 31.0,
            fiberG = 2.0
        )
    )
)

@Preview
@Composable
fun FoodScreenRestModeActiveDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        FoodScreen(
            state = populatedFoodState.copy(
                restModeConfig = RestModeConfig(
                    isEnabled = true,
                    reason = RestModeReason.VACATION,
                    startDateIso = "2026-11-04",
                    endDateIso = "2026-11-10",
                    muteReminders = true
                )
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun FoodMenuPickerDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FoodMenuPickerSheetContent(
                aiResult = sampleMenuAiResult,
                remainingCalories = 680,
                remainingProteinG = 45.0,
                excludedIngredients = setOf("dairy", "gluten"),
                onDismiss = {},
                onConfirmSelected = {}
            )
        }
    }
}

@Preview
@Composable
fun FoodMenuPickerLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            FoodMenuPickerSheetContent(
                aiResult = sampleMenuAiResult,
                remainingCalories = 680,
                remainingProteinG = 45.0,
                excludedIngredients = emptySet(),
                onDismiss = {},
                onConfirmSelected = {}
            )
        }
    }
}
