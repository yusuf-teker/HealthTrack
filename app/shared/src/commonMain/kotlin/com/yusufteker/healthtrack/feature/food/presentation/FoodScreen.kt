package com.yusufteker.healthtrack.feature.food.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yusufteker.healthtrack.app.FoodDashboardSection
import com.yusufteker.healthtrack.core.model.CustomFoodItem
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.Micronutrient
import com.yusufteker.healthtrack.core.utils.WidgetDeepLinkBus
import com.yusufteker.healthtrack.core.utils.rememberSpeechToTextLauncher
import com.yusufteker.healthtrack.core.utils.rememberExternalAppLauncher
import com.yusufteker.healthtrack.feature.food.presentation.components.DailyMealPlanBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.DailyMealSuggestionBanner
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodAutocompleteDropdown
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodHydrationAndSmartMealRow
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodPhotoScanBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.GroceryListBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.SmartMealMatcherBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.buildFoodAutocompleteSuggestions
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import com.yusufteker.healthtrack.core.utils.toLocaleDoubleOrNull
import com.yusufteker.healthtrack.feature.food.presentation.components.AddCustomFoodDialog
import com.yusufteker.healthtrack.feature.food.presentation.components.EditGoalsDialog
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodAiReviewBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodMenuPickerBottomSheet
import com.yusufteker.healthtrack.feature.profile.presentation.components.RestModeBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodBentoRow
import com.yusufteker.healthtrack.feature.food.presentation.components.FoodTableCard
import com.yusufteker.healthtrack.feature.food.presentation.components.GeneralMicronutrientsBottomSheet
import com.yusufteker.healthtrack.feature.food.presentation.components.InventoryMixStudioDialog
import com.yusufteker.healthtrack.feature.food.presentation.components.QuickFoodPresetsView
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalBottomBarVisibility
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.BioTelemetrySheetType
import com.yusufteker.healthtrack.ui.components.CalorieProgressGauge
import com.yusufteker.healthtrack.ui.components.CalorieTelemetryColors
import com.yusufteker.healthtrack.ui.components.DailyBioTelemetryStrip
import com.yusufteker.healthtrack.ui.components.EnergyBankDetailSheet
import com.yusufteker.healthtrack.ui.components.NutritionScoreDetailSheet
import com.yusufteker.healthtrack.ui.components.ShimmeringAiButton
import com.yusufteker.healthtrack.ui.components.SleepScoreDetailSheet
import com.yusufteker.healthtrack.ui.components.DaysStripSelector
import com.yusufteker.healthtrack.ui.components.ForkSpoonPlusIcon
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.HealthToastHost
import com.yusufteker.healthtrack.ui.components.SpotlightTargetId
import com.yusufteker.healthtrack.ui.components.ToastType
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.keepVisibleAboveIme
import com.yusufteker.healthtrack.ui.components.rememberKeyboardDismisser
import com.yusufteker.healthtrack.ui.components.spotlightTarget
import io.github.aakira.napier.Napier

@Composable
fun FoodScreen(
    state: FoodState,
    onIntent: (FoodIntent) -> Unit,
    onNavigateToWeight: (() -> Unit)? = null,
    onOpenMealPlanner: (() -> Unit)? = null,
    onOpenPremiumOffer: (() -> Unit)? = null,
    onOpenGuestAuth: (() -> Unit)? = null,
    sectionOrder: List<FoodDashboardSection> = FoodDashboardSection.entries,
    hiddenSections: Set<FoodDashboardSection> = emptySet(),
    modifier: Modifier = Modifier
) {
    val speechLauncher = rememberSpeechToTextLauncher()
    val appLauncher = rememberExternalAppLauncher()
    var showManualAddSheet by remember { mutableStateOf(false) }
    var showGeneralMicrosSheet by remember { mutableStateOf(false) }
    var showInventoryStudio by remember { mutableStateOf(false) }
    var initialStudioItem by remember { mutableStateOf<CustomFoodItem?>(null) }
    var activeBioSheet by remember { mutableStateOf<BioTelemetrySheetType?>(null) }
    var isEditingFoodItemSheetOpen by remember { mutableStateOf(false) }
    var rawTextInput by remember { mutableStateOf(state.rawText) }
    var lastInputFromVoice by remember { mutableStateOf(false) }
    val dismissKeyboard = rememberKeyboardDismisser()
    LaunchedEffect(state.rawText) {
        if (rawTextInput != state.rawText) {
            // Öğün eklendi / metin sıfırlandı -> klavyeyi otomatik kapat
            if (state.rawText.isBlank() && rawTextInput.isNotBlank()) dismissKeyboard()
            rawTextInput = state.rawText
            if (state.rawText.isBlank()) lastInputFromVoice = false
        }
    }
    LaunchedEffect(state.isAiReviewSheetOpen) {
        if (state.isAiReviewSheetOpen) dismissKeyboard()
    }

    val aiInputFocusRequester = remember { FocusRequester() }
    val pendingDeepLink by WidgetDeepLinkBus.pendingTarget.collectAsState()
    LaunchedEffect(pendingDeepLink?.eventId) {
        if (WidgetDeepLinkBus.consumeAction("add_food")) {
            showManualAddSheet = true
        }
    }

    LaunchedEffect(showManualAddSheet) {
        if (showManualAddSheet) Napier.d("SCREEN: ManualFoodEntryDialog açıldı")
    }
    LaunchedEffect(showGeneralMicrosSheet) {
        if (showGeneralMicrosSheet) Napier.d("SCREEN: GeneralMicronutrientsBottomSheet açıldı")
    }
    LaunchedEffect(state.isAiReviewSheetOpen) {
        if (state.isAiReviewSheetOpen) Napier.d("SCREEN: FoodAiReviewBottomSheet açıldı")
    }
    LaunchedEffect(state.isEditGoalsDialogOpen) {
        if (state.isEditGoalsDialogOpen) Napier.d("SCREEN: EditGoalsDialog açıldı")
    }

    val bottomBarVisibility = LocalBottomBarVisibility.current
    val isAnySheetOpen = state.isSmartMealSheetOpen ||
        state.isPhotoScanSheetOpen ||
        state.isGroceryListSheetOpen ||
        state.isAiReviewSheetOpen ||
        state.isDailyMealPlanSheetOpen ||
        state.isRestModeSheetOpen ||
        showManualAddSheet ||
        showGeneralMicrosSheet ||
        isEditingFoodItemSheetOpen ||
        activeBioSheet != null

    LaunchedEffect(isAnySheetOpen) {
        bottomBarVisibility.value = !isAnySheetOpen
    }

    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clearFocusOnTap()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Rest Mode Sleek Active Pill (Rendered ONLY when active — 0dp overhead otherwise) ──
            if (state.restModeConfig.isActiveOn(state.selectedDate)) {
                val lang = appLang()
                val restEmerald = Color(0xFF10B981)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = restEmerald.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, restEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onIntent(FoodIntent.OnOpenRestModeSheet) }
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${state.restModeConfig.localizedStatusSummary(state.selectedDate, lang)} · ${str("Serin korunuyor", "Streak protected")}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = restEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            text = str("Yönet", "Manage"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = restEmerald
                        )
                    }
                }
            }

            // ── Stitch Horizontal Days Strip with Week Badges ──
            DaysStripSelector(
                selectedDate = state.selectedDate, onDateSelected = { newDate ->
                    onIntent(FoodIntent.OnDateChanged(newDate))
                })

            val proteinProgress = state.nutrientBars.firstOrNull { it.key == "protein" }
            val carbsProgress = state.nutrientBars.firstOrNull { it.key == "carbs" }
            val fatProgress = state.nutrientBars.firstOrNull { it.key == "fat" }

            sectionOrder.filterNot { it in hiddenSections }.forEach { section ->
                when (section) {
                    FoodDashboardSection.BIO_TELEMETRY -> {
                        // ── Bevel 3-Tile Daily Bio-Telemetry Strip (Beslenme · Vücut Pili · Uyku/Efor) ──
                        DailyBioTelemetryStrip(
                            nutritionScore = state.nutritionScore,
                            energyBank = state.energyBank,
                            sleepScore = state.sleepScore,
                            onNutritionScoreClick = { activeBioSheet = BioTelemetrySheetType.NUTRITION },
                            onEnergyBankClick = {
                                onIntent(FoodIntent.OnRefreshBioTelemetry)
                                activeBioSheet = BioTelemetrySheetType.ENERGY_BANK
                            },
                            onSleepOrStrainClick = {
                                if (state.sleepScore != null) {
                                    activeBioSheet = BioTelemetrySheetType.SLEEP
                                }
                            }
                        )
                    }

                    FoodDashboardSection.CALORIE_GAUGE -> {
                        // ── Stitch Concentric Calorie Telemetry Hero Gauge with Nutrition Score Pill ──
                        CalorieProgressGauge(
                            consumedCalories = state.totalCalories,
                            targetCalories = state.nutritionGoal.calories,
                            burnedCalories = state.burnedCalories,
                            proteinCurrent = proteinProgress?.current ?: 0.0,
                            proteinTarget = state.effectiveProteinTarget,
                            carbsCurrent = carbsProgress?.current ?: 0.0,
                            carbsTarget = state.nutritionGoal.carbsG,
                            fatCurrent = fatProgress?.current ?: 0.0,
                            fatTarget = state.nutritionGoal.fatG,
                            nutritionScore = state.nutritionScore,
                            onNutritionScoreClick = { activeBioSheet = BioTelemetrySheetType.NUTRITION },
                            modifier = Modifier.spotlightTarget(SpotlightTargetId.FOOD_CALORIE_GAUGE)
                        )
                    }

                    FoodDashboardSection.MEAL_INPUT -> {
                        // ── Compact Unified Meal Input Card ──
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Klavye açıldığında input + "AI ile Hesapla" butonu birlikte görünür kalsın
                        .keepVisibleAboveIme()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val lang = appLang()
                    val hasText = rawTextInput.isNotBlank()
                    val showCamera = !hasText
                    val showClear = hasText
                    val showMic = speechLauncher.isAvailable && (!hasText || lastInputFromVoice)
                    val autocompleteSuggestions = remember(rawTextInput, state.customFoods, state.frequentFoods, lang) {
                        buildFoodAutocompleteSuggestions(
                            query = rawTextInput,
                            customFoods = state.customFoods,
                            frequentFoods = state.frequentFoods,
                            language = lang
                        )
                    }

                    // Compact 4-Chip Meal Slot Selector (Kahvaltı / Öğle / Akşam / Ara Öğün)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MealSlotType.entries.forEach { slot ->
                            val isSelected = state.selectedMealSlot == slot
                            val slotEmoji = when (slot) {
                                MealSlotType.BREAKFAST -> "☀️"
                                MealSlotType.LUNCH -> "🍽️"
                                MealSlotType.DINNER -> "🌙"
                                MealSlotType.SNACK -> "🥜"
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) {
                                    HealthColors.Primary.copy(alpha = 0.18f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) HealthColors.Primary.copy(alpha = 0.6f) else Color.Transparent
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onIntent(FoodIntent.OnSelectMealSlot(slot)) }
                                    .bounceClick()
                            ) {
                                Text(
                                    text = "$slotEmoji ${slot.localizedLabel(lang)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Compact Expandable Text Input Well
                    OutlinedTextField(
                        value = rawTextInput,
                        onValueChange = {
                            rawTextInput = it
                            lastInputFromVoice = false
                            onIntent(FoodIntent.OnRawTextChanged(it))
                        },
                        placeholder = {
                            Text(
                                text = str("Ne yedin? (2 yumurta, 100ml süt...)", "What did you eat? (2 eggs, 100ml milk...)"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                if (showClear) {
                                    IconButton(
                                        onClick = {
                                            rawTextInput = ""
                                            lastInputFromVoice = false
                                            onIntent(FoodIntent.OnRawTextChanged(""))
                                        },
                                        modifier = Modifier.size(30.dp).bounceClick()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = str("Temizle", "Clear"),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                if (showCamera) {
                                    IconButton(
                                        onClick = {
                                            dismissKeyboard()
                                            onIntent(FoodIntent.OnOpenPhotoScanSheet(FoodScanTarget.MEAL_PHOTO))
                                        },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(HealthColors.Primary.copy(alpha = 0.14f))
                                            .bounceClick()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = str("Fotoğraftan Kalori Hesapla", "Calculate Calories from Photo"),
                                            tint = HealthColors.Primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (showMic) {
                                    val voicePrompt = str("Ne yediniz? Sesinizle söyleyin...", "What did you eat? Speak now...")
                                    IconButton(
                                        onClick = {
                                            speechLauncher.launch(voicePrompt) { spokenText ->
                                                val current = rawTextInput.trim()
                                                val updated =
                                                    if (current.isBlank()) spokenText else "$current, $spokenText"
                                                rawTextInput = updated
                                                lastInputFromVoice = updated.isNotBlank()
                                                onIntent(FoodIntent.OnRawTextChanged(updated))
                                            }
                                        },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                            .bounceClick()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Mic,
                                            contentDescription = str("Sesle Söyle", "Voice Input"),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(aiInputFocusRequester)
                            .spotlightTarget(SpotlightTargetId.FOOD_INPUT_FIELD),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HealthColors.Primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f)
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(onSend = {
                            dismissKeyboard()
                            if (!state.isCalculatingAi && rawTextInput.isNotBlank()) {
                                onIntent(FoodIntent.OnCalculateAiClicked)
                            }
                        }),
                        minLines = 1,
                        maxLines = 3
                    )

                    // Instant Zero-Quota Autocomplete Suggestions
                    AnimatedVisibility(
                        visible = autocompleteSuggestions.isNotEmpty(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        FoodAutocompleteDropdown(
                            suggestions = autocompleteSuggestions,
                            language = lang,
                            onSelectSuggestion = { candidate ->
                                dismissKeyboard()
                                rawTextInput = ""
                                lastInputFromVoice = false
                                onIntent(FoodIntent.OnRawTextChanged(""))
                                onIntent(
                                    FoodIntent.OnAddItem(
                                        name = candidate.name,
                                        portion = candidate.portion,
                                        calories = candidate.calories,
                                        proteinG = candidate.proteinG,
                                        carbsG = candidate.carbsG,
                                        fatG = candidate.fatG,
                                        fiberG = candidate.fiberG,
                                        micronutrients = candidate.micronutrients,
                                        iconKey = candidate.iconKey,
                                        mealSlot = state.selectedMealSlot
                                    )
                                )
                            }
                        )
                    }

                    val foodAiQuota = state.aiQuota?.takeIf { !state.hasCustomGeminiKey }
                    val isFoodQuotaExhausted = foodAiQuota != null && foodAiQuota.dailyRemaining <= 0
                    val foodQuotaBadge = foodAiQuota?.let { "${it.dailyRemaining}/${it.dailyLimit}" }

                    // Expand AI Calculate button only while user has entered text or AI is running
                    AnimatedVisibility(
                        visible = hasText || state.isCalculatingAi,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        ShimmeringAiButton(
                            text = str("AI ile Hesapla", "Calculate with AI"),
                            badgeText = foodQuotaBadge,
                            isBadgeAlert = isFoodQuotaExhausted,
                            isLoading = state.isCalculatingAi,
                            enabled = !state.isCalculatingAi && hasText,
                            onClick = {
                                dismissKeyboard()
                                onIntent(FoodIntent.OnCalculateAiClicked)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .spotlightTarget(SpotlightTargetId.FOOD_CALCULATE_BUTTON),
                            height = 42.dp
                        )
                    }

                    // Compact 3-chip quick actions row (Fotoğraftan Kalori · Envanter · Hazır/Manuel)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = HealthColors.Primary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .weight(1.1f)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    dismissKeyboard()
                                    onIntent(FoodIntent.OnOpenPhotoScanSheet(FoodScanTarget.MEAL_PHOTO))
                                }
                                .bounceClick()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = HealthColors.Primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = str("Fotoğraftan", "From Photo"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.Primary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .weight(0.95f)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    initialStudioItem = null
                                    showInventoryStudio = true
                                }
                                .bounceClick()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Kitchen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = str("Envanter", "Inventory"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showManualAddSheet = true }
                                .bounceClick()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestaurantMenu,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = str("Hazır · Manuel", "Presets"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // 1-Tap Learned Routine / Yesterday Slot Suggestion Pill
                    val routine = state.routineSuggestion
                    AnimatedVisibility(
                        visible = !hasText && routine != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        if (routine != null) {
                            val itemPreview = routine.items.joinToString(", ") { it.name }
                            val headerLabel = if (routine.isFromYesterdayFallback) {
                                str(
                                    "🕒 Dünkü ${routine.slot.localizedLabel(lang)}",
                                    "🕒 Yesterday's ${routine.slot.localizedLabel(lang)}"
                                )
                            } else {
                                str(
                                    "✨ ${routine.slot.localizedLabel(lang)} Rutinin",
                                    "✨ Your ${routine.slot.localizedLabel(lang)} Routine"
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = HealthColors.Primary.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.28f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onIntent(FoodIntent.OnApplyRoutineSuggestion) }
                                    ) {
                                        Text(
                                            text = "$headerLabel (${routine.totalCalories} kcal)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = HealthColors.Primary
                                        )
                                        Text(
                                            text = itemPreview,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = HealthColors.Primary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable { onIntent(FoodIntent.OnApplyRoutineSuggestion) }
                                                .bounceClick()
                                        ) {
                                            Text(
                                                text = str("Ekle", "Add"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onIntent(FoodIntent.OnDismissRoutineSuggestion) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = str("Gizle", "Dismiss"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (state.isGuest) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = HealthColors.Primary.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenGuestAuth?.invoke() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = str("✨ AI Analizi İçin Ücretsiz Hesap Aç", "✨ Create a Free Account for AI"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthColors.Primary
                                    )
                                    Text(
                                        text = str(
                                            "Günde 3 ücretsiz AI analizi + bulut yedekleme (mevcut kayıtların korunur)",
                                            "3 free daily AI analyses + cloud backup (keeps your current logs)"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = str("Giriş >", "Sign In >"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.Primary
                                )
                            }
                        }
                    } else if (isFoodQuotaExhausted) {
                        val hasPurchaseFlow = onOpenPremiumOffer != null
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFD97706).copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (hasPurchaseFlow) {
                                        Modifier.clickable { onOpenPremiumOffer?.invoke() }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = str("🔥 Günlük Ücretsiz AI Kotan Doldu", "🔥 Daily Free AI Quota Reached"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706)
                                    )
                                    Text(
                                        text = if (hasPurchaseFlow) {
                                            str("Sana özel fırsatla sınırsıza geç", "Upgrade with your exclusive offer")
                                        } else {
                                            str("Yarın yenilenir • Manuel girişle devam edebilirsin", "Resets tomorrow • You can continue logging manually")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (hasPurchaseFlow) {
                                    Text(
                                        text = str("249.99 ₺ >", "249.99 ₺ >"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706)
                                    )
                                }
                            }
                        }
                    }
                }
            }
                    }

                    FoodDashboardSection.HYDRATION_SMART_MEAL -> {
                        // ── Hidrasyon (2.A) & "Ne Yesem?" Akıllı Öğün (1) & Besin Sinerjisi (2.B) ──
                        FoodHydrationAndSmartMealRow(
                            waterEntry = state.waterEntry,
                            dynamicWaterTargetMl = state.dynamicWaterTargetMl,
                            nutrientBars = state.nutrientBars,
                            remainingCalories = (state.nutritionGoal.calories - state.totalCalories).coerceAtLeast(0),
                            onAddWater = { onIntent(FoodIntent.OnAddWater(it)) },
                            onResetWater = { onIntent(FoodIntent.OnResetWater) },
                            onOpenSmartMeal = {
                                if (onOpenMealPlanner != null) {
                                    onOpenMealPlanner()
                                } else {
                                    onIntent(FoodIntent.OnOpenSmartMealSheet)
                                }
                            },
                            synergyTips = state.synergyTips,
                            onDismissSynergyTip = { onIntent(FoodIntent.OnDismissSynergyTip(it)) }
                        )
                    }

                    FoodDashboardSection.BENTO_MICROS_WEIGHT -> {
                        // ── Bento Split Row: [ Micros (Top 3 Vital) ] + [ Weight Scale Sparkline ] ──
                        FoodBentoRow(
                            nutrientBars = state.nutrientBars,
                            latestWeightKg = state.selectedDateWeightKg ?: state.latestWeightKg,
                            weightDifferenceKg = state.weightDifferenceKg,
                            recentWeights = state.recentWeights,
                            selectedDate = state.selectedDate,
                            isWeightExactForDate = state.isWeightExactForDate,
                            weightRecordDate = state.weightRecordDate,
                            onMicrosClick = { showGeneralMicrosSheet = true },
                            onWeightClick = onNavigateToWeight
                        )
                    }

                    FoodDashboardSection.FOOD_TABLE -> {
                        // ── Daily Fuel Manifest Table ──
                        FoodTableCard(
                            items = state.items,
                            totalCalories = state.totalCalories,
                            targetCalories = state.nutritionGoal.calories,
                            onRemoveItem = { onIntent(FoodIntent.OnRemoveItem(it)) },
                            onClearAll = { onIntent(FoodIntent.OnClearFoodLog) },
                            onAddClick = { showManualAddSheet = true },
                            pendingAiQueryText = state.pendingAiQueryText,
                            onCancelAi = { onIntent(FoodIntent.OnCancelAiCalculation) },
                            onUpdateItem = { itemId, updated ->
                                onIntent(FoodIntent.OnUpdateFoodItem(itemId, updated))
                            },
                            onDuplicateItem = { item ->
                                onIntent(FoodIntent.OnQuickRepeatFoodItem(item))
                            },
                            onSaveToInventory = { item ->
                                onIntent(FoodIntent.OnSaveSingleAiItemToInventory(item))
                            },
                            onSelectMealSlotForAdd = { slot ->
                                onIntent(FoodIntent.OnSelectMealSlot(slot))
                                aiInputFocusRequester.requestFocus()
                            },
                            yesterdayItemsBySlot = state.yesterdayItemsBySlot,
                            onRepeatYesterdaySlot = { slot ->
                                onIntent(FoodIntent.OnRepeatYesterdayMealSlot(slot))
                            },
                            onEditingSheetVisibilityChanged = { isOpen ->
                                isEditingFoodItemSheetOpen = isOpen
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // ── Floating Toast Notifications (Auto-dismissing) ──
        HealthToastHost(
            message = state.errorMessage,
            type = ToastType.ERROR,
            onDismiss = { onIntent(FoodIntent.OnDismissErrorMessage) })
        HealthToastHost(
            message = state.infoMessage,
            type = ToastType.SUCCESS,
            onDismiss = { onIntent(FoodIntent.OnDismissInfoMessage) })

        // ── Floating Undo Delete Pill ──
        AnimatedVisibility(
            visible = state.recentlyDeletedItem != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            state.recentlyDeletedItem?.let { deleted ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF161E2E),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.45f)),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = str(
                                "\"${deleted.item.name}\" silindi",
                                "Removed \"${deleted.item.name}\""
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = HealthColors.Primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onIntent(FoodIntent.OnUndoRemoveItem) }
                                .bounceClick()
                        ) {
                            Text(
                                text = str("Geri Al", "Undo"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        IconButton(
                            onClick = { onIntent(FoodIntent.OnDismissUndoRemove) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = str("Kapat", "Dismiss"),
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // ── AI Food Review or Restaurant Menu Picker Bottom Sheet ──
        if (state.isAiReviewSheetOpen && state.pendingAiResult != null) {
            if (state.photoScanTarget == FoodScanTarget.MENU) {
                val remainingCal = (state.nutritionGoal.calories + state.burnedCalories - state.totalCalories).coerceAtLeast(0)
                val consumedProt = state.nutrientBars.firstOrNull { it.key == "protein" }?.current ?: 0.0
                val remainingProt = (state.effectiveProteinTarget - consumedProt).coerceAtLeast(0.0)
                FoodMenuPickerBottomSheet(
                    aiResult = state.pendingAiResult,
                    remainingCalories = remainingCal,
                    remainingProteinG = remainingProt,
                    excludedIngredients = state.excludedIngredients,
                    onDismiss = { onIntent(FoodIntent.OnDismissAiReview) },
                    onConfirmSelected = { selectedItems -> onIntent(FoodIntent.OnConfirmAiReview(selectedItems)) }
                )
            } else {
                FoodAiReviewBottomSheet(
                    aiResult = state.pendingAiResult,
                    target = state.photoScanTarget,
                    photoBitmap = state.lastScannedPhotoBitmap,
                    selectedMealSlot = state.selectedMealSlot,
                    onMealSlotChange = { slot -> onIntent(FoodIntent.OnSelectMealSlot(slot)) },
                    onDismiss = { onIntent(FoodIntent.OnDismissAiReview) },
                    onConfirm = { editedItems -> onIntent(FoodIntent.OnConfirmAiReview(editedItems)) },
                    onSaveToInventory = { editedItems ->
                        onIntent(FoodIntent.OnSaveAiItemsToInventory(editedItems))
                    },
                    onSaveSingleItemToInventory = { item ->
                        onIntent(FoodIntent.OnSaveSingleAiItemToInventory(item))
                    },
                    onSwitchToMenuPicker = {
                        onIntent(FoodIntent.OnSwitchToMenuPicker)
                    }
                )
            }
        }

        // ── Edit Goals Dialog ──
        if (state.isEditGoalsDialogOpen) {
            EditGoalsDialog(
                currentGoal = state.nutritionGoal,
                currentWeight = state.selectedDateWeightKg ?: state.latestWeightKg ?: 70.0,
                fitnessGoal = state.fitnessGoal,
                bodyFatPercent = state.latestBodyFatPercent,
                onDismiss = { onIntent(FoodIntent.OnCloseEditGoalsDialog) },
                onSave = { updatedGoal, updatedFitnessGoal ->
                    onIntent(FoodIntent.OnSaveGoals(updatedGoal, updatedFitnessGoal))
                })
        }

        // ── General Micronutrients Bottom Sheet ──
        if (showGeneralMicrosSheet) {
            GeneralMicronutrientsBottomSheet(
                nutrientBars = state.nutrientBars,
                onDismiss = { showGeneralMicrosSheet = false },
                onEditGoalsClick = { onIntent(FoodIntent.OnOpenEditGoalsDialog) })
        }

        // ── Bio-Telemetry Detail Bottom Sheets (Nutrition Score / Energy Bank / Sleep) ──
        when (activeBioSheet) {
            BioTelemetrySheetType.NUTRITION -> {
                NutritionScoreDetailSheet(
                    breakdown = state.nutritionScore,
                    onDismiss = { activeBioSheet = null }
                )
            }
            BioTelemetrySheetType.ENERGY_BANK -> {
                EnergyBankDetailSheet(
                    snapshot = state.energyBank,
                    onDismiss = { activeBioSheet = null }
                )
            }
            BioTelemetrySheetType.SLEEP -> {
                state.sleepScore?.let { score ->
                    SleepScoreDetailSheet(
                        sleepScore = score,
                        onDismiss = { activeBioSheet = null }
                    )
                }
            }
            BioTelemetrySheetType.STRAIN -> Unit
            null -> Unit
        }

        // ── Manual Add Item Bottom Sheet ──
        if (showManualAddSheet) {
            ManualAddBottomSheet(
                customFoods = state.customFoods,
                favoriteFoodIds = state.favoriteFoodIds,
                frequentFoods = state.frequentFoods,
                currentDailyCalories = state.totalCalories,
                dailyTargetCalories = state.nutritionGoal.calories,
                onToggleFavorite = { onIntent(FoodIntent.OnToggleFavoriteFood(it)) },
                onHideFrequentFood = { onIntent(FoodIntent.OnHideFrequentFood(it)) },
                onOpenAddCustomFood = { onIntent(FoodIntent.OnOpenAddCustomFoodDialog) },
                onDeleteCustomFood = { onIntent(FoodIntent.OnDeleteCustomFood(it)) },
                onOpenInventoryStudio = { customItem ->
                    initialStudioItem = customItem
                    showManualAddSheet = false
                    showInventoryStudio = true
                },
                onDismiss = { showManualAddSheet = false },
                onAdd = { name, portion, cal, p, c, f, fib ->
                    onIntent(FoodIntent.OnAddItem(name, portion, cal, p, c, f, fib))
                    showManualAddSheet = false
                },
                onAddWithDetails = { name, portion, cal, p, c, f, fib, micros, iconKey ->
                    onIntent(
                        FoodIntent.OnAddItem(
                            name, portion, cal, p, c, f, fib, micros, iconKey
                        )
                    )
                    showManualAddSheet = false
                })
        }

        // ── Full-Screen Inventory & Mix Level Studio Dialog ──
        if (showInventoryStudio) {
            InventoryMixStudioDialog(
                customFoods = state.customFoods,
                initialSelectedItem = initialStudioItem,
                onDismiss = { showInventoryStudio = false },
                onOpenCreateCustomFood = {
                    showInventoryStudio = false
                    onIntent(FoodIntent.OnOpenAddCustomFoodDialog)
                },
                onDeleteCustomFood = { id ->
                    onIntent(FoodIntent.OnDeleteCustomFood(id))
                },
                onUpdateCustomFoodMeta = { id, name, iconKey ->
                    onIntent(FoodIntent.OnUpdateCustomFoodMeta(id, name, iconKey))
                },
                onAddItemsToMeal = { items, summaryNote ->
                    onIntent(FoodIntent.OnAddMultipleItems(items, summaryNote))
                    showInventoryStudio = false
                }
            )
        }

        // ── Add Custom / Brand Food Dialog ──
        if (state.isAddCustomFoodDialogOpen) {
            AddCustomFoodDialog(
                existingCustomFoods = state.customFoods,
                isAnalyzingAi = state.isAnalyzingCustomFoodAi,
                aiResult = state.customFoodAiResult,
                aiPromptUsed = state.customFoodAiPromptUsed,
                aiError = state.customFoodAiError,
                onAnalyzeWithAi = { prompt, isMixMode ->
                    onIntent(FoodIntent.OnAnalyzeCustomFoodAi(prompt, isMixMode))
                },
                onConsumeAiResult = {
                    onIntent(FoodIntent.OnConsumeCustomFoodAiResult)
                },
                onDismissAiError = {
                    onIntent(FoodIntent.OnDismissCustomFoodAiError)
                },
                onDismiss = { onIntent(FoodIntent.OnCloseAddCustomFoodDialog) },
                onSave = { name, brand, portionUnit, cal, prot, carb, fat, fib, cat, makeFav, iconKey, micros, ingredients, addToTodayMeal ->
                    onIntent(
                        FoodIntent.OnSaveCustomFood(
                            name = name,
                            brand = brand,
                            portionUnit = portionUnit,
                            calories = cal,
                            proteinG = prot,
                            carbsG = carb,
                            fatG = fat,
                            fiberG = fib,
                            categoryName = cat,
                            makeFavorite = makeFav,
                            iconKey = iconKey,
                            micronutrients = micros,
                            ingredients = ingredients,
                            addToTodayMeal = addToTodayMeal
                        )
                    )
                })
        }

        // ── Günün 4 Öğünlük AI Planı Bottom Sheet ──
        if (state.isDailyMealPlanSheetOpen && !state.isGroceryListSheetOpen) {
            DailyMealPlanBottomSheet(
                plan = state.dailyMealPlan,
                isLoading = state.isGeneratingDailyMealPlan,
                addedMealSlotTypes = state.addedMealSlotTypes,
                onAddSlot = { onIntent(FoodIntent.OnAddSuggestedMealSlot(it)) },
                onAddEntirePlan = { onIntent(FoodIntent.OnAddEntireDailyMealPlan) },
                onRegenerate = { onIntent(FoodIntent.OnRegenerateDailyMealPlan) },
                onOpenGroceryForMeal = { title, ingredients ->
                    onIntent(FoodIntent.OnOpenGroceryListSheet(title, ingredients))
                },
                onDismiss = { onIntent(FoodIntent.OnCloseDailyMealPlanSheet) }
            )
        }

        // ── "Ne Yesem?" Smart Meal Matcher Bottom Sheet (1) ──
        if (state.isSmartMealSheetOpen && !state.isGroceryListSheetOpen) {
            SmartMealMatcherBottomSheet(
                suggestions = state.smartMealSuggestions,
                latestAiRecipe = state.latestAiRecipe,
                isFromUserDb = state.isSmartMealFromUserDb,
                isOnlyQuick = state.isSmartMealOnlyQuick,
                isOnlyFewIngredients = state.isSmartMealOnlyFewIngredients,
                isExcludeRecent3Days = state.isSmartMealExcludeRecent3Days,
                isHighProtein = state.isSmartMealHighProtein,
                isGeneratingAi = state.isGeneratingAiCustomRecipe,
                excludedIngredients = state.excludedIngredients,
                favoriteIngredients = state.favoriteIngredients,
                onToggleFilter = { onIntent(FoodIntent.OnToggleSmartMealFilter(it)) },
                onToggleExcludedIngredient = { onIntent(FoodIntent.OnToggleExcludedIngredient(it)) },
                onAddCustomExcludedIngredient = { onIntent(FoodIntent.OnAddCustomExcludedIngredient(it)) },
                onToggleFavoriteIngredient = { onIntent(FoodIntent.OnToggleFavoriteIngredient(it)) },
                onAddCustomFavoriteIngredient = { onIntent(FoodIntent.OnAddCustomFavoriteIngredient(it)) },
                onAddMeal = { onIntent(FoodIntent.OnAddSuggestedMeal(it)) },
                onOpenGroceryForMeal = { title, ingredients ->
                    onIntent(FoodIntent.OnOpenGroceryListSheet(title, ingredients))
                },
                onRequestAiRecipe = { onIntent(FoodIntent.OnRequestCustomAiMealSuggestion) },
                onDismissAiRecipe = { onIntent(FoodIntent.OnDismissAiRecipe) },
                onOpenDailyMealPlan = {
                    onIntent(FoodIntent.OnCloseSmartMealSheet)
                    onIntent(FoodIntent.OnOpenDailyMealPlan)
                },
                onDismiss = { onIntent(FoodIntent.OnCloseSmartMealSheet) }
            )
        }

        // ── Grocery / Market List -> Planora To-Do Bottom Sheet ──
        if (state.isGroceryListSheetOpen) {
            GroceryListBottomSheet(
                title = state.groceryListTitle.ifBlank { str("Market Alışveriş Listesi", "Grocery Shopping List") },
                items = state.groceryItems,
                selectedItems = state.selectedGroceryItems,
                onToggleItem = { onIntent(FoodIntent.OnToggleGroceryItem(it)) },
                onTitleChange = { onIntent(FoodIntent.OnGroceryTitleChanged(it)) },
                onAddCustomItem = { onIntent(FoodIntent.OnAddCustomGroceryItem(it)) },
                onSendToPlanora = { onIntent(FoodIntent.OnSendGroceryToPlanora(appLauncher)) },
                onDismiss = { onIntent(FoodIntent.OnCloseGroceryListSheet) }
            )
        }

        // ── Food Photo & Nutrition Label Scan Bottom Sheet (2.D) ──
        if (state.isPhotoScanSheetOpen) {
            FoodPhotoScanBottomSheet(
                isAnalyzing = state.isPhotoScanAnalyzing,
                initialTarget = state.photoScanTarget,
                onAnalyze = { prompt, base64, target, customName, bitmap ->
                    onIntent(FoodIntent.OnAnalyzePhotoOrLabel(prompt, base64, target, customName, bitmap))
                },
                onLookupBarcode = { barcode, target, customName ->
                    onIntent(FoodIntent.OnLookupBarcode(barcode, target, customName))
                },
                onDismiss = { onIntent(FoodIntent.OnClosePhotoScanSheet) }
            )
        }

        // ── Rest Mode Bottom Sheet (opened from active pill) ──
        if (state.isRestModeSheetOpen) {
            RestModeBottomSheet(
                config = state.restModeConfig,
                onActivate = { reason, durationDays, muteReminders ->
                    onIntent(FoodIntent.OnActivateRestMode(reason, durationDays, muteReminders))
                },
                onDisable = { onIntent(FoodIntent.OnDisableRestMode) },
                onDismiss = { onIntent(FoodIntent.OnCloseRestModeSheet) }
            )
        }

        // ── Calorie Limit Exceeded Warning Dialog ──
        state.calorieLimitWarning?.let { warning ->
            val warningRed = Color(0xFFEF4444)
            val warningAmber = Color(0xFFF59E0B)
            AlertDialog(
                onDismissRequest = { onIntent(FoodIntent.OnDismissCalorieLimitWarning) },
                modifier = Modifier.imePadding(),
                icon = {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(warningRed.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = warningRed,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = if (warning.isToday) {
                            str("Bugünlük Kalori Sınırını Aştın!", "Daily Calorie Limit Exceeded!")
                        } else {
                            str("Günlük Kalori Sınırını Aştın!", "Daily Calorie Limit Exceeded!")
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = warningAmber.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, warningRed.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "${warning.consumedCalories} / ${warning.targetCalories} kcal (+${warning.exceededByCalories} kcal)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = warningRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = if (warning.isToday) {
                                str(
                                    "Bugünlük kalori sınırını ${warning.exceededByCalories} kcal aştın. Hedefini korumak için bugün daha fazla bir şey yememeye çalış, bol su içmeyi unutma.",
                                    "You've exceeded today's calorie limit by ${warning.exceededByCalories} kcal. Try not to eat anything else today to stay on track, and stay hydrated."
                                )
                            } else {
                                str(
                                    "Bu günün kalori sınırını ${warning.exceededByCalories} kcal aştın. Porsiyonları dengelemek için kayıtlarını gözden geçirebilirsin.",
                                    "You exceeded this day's calorie limit by ${warning.exceededByCalories} kcal."
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onIntent(FoodIntent.OnDismissCalorieLimitWarning) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = warningRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().bounceClick()
                    ) {
                        Text(
                            text = str("Anladım", "Got It"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}

private enum class AddFoodTab(
    val titleTr: String,
    val titleEn: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    PRESETS("Hazır Besinler", "Presets", Icons.Default.RestaurantMenu),
    MANUAL("Manuel Giriş", "Manual Entry", Icons.Default.Edit)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManualAddBottomSheet(
    onDismiss: () -> Unit,
    onAdd: (name: String, portion: String, calories: Int, protein: Double, carbs: Double, fat: Double, fiber: Double) -> Unit,
    onAddWithDetails: ((name: String, portion: String, calories: Int, protein: Double, carbs: Double, fat: Double, fiber: Double, micronutrients: List<Micronutrient>, iconKey: String?) -> Unit)? = null,
    customFoods: List<com.yusufteker.healthtrack.core.model.CustomFoodItem> = emptyList(),
    favoriteFoodIds: Set<String> = emptySet(),
    frequentFoods: List<com.yusufteker.healthtrack.core.model.FoodItem> = emptyList(),
    currentDailyCalories: Int = 0,
    dailyTargetCalories: Int = 2000,
    onToggleFavorite: ((String) -> Unit)? = null,
    onOpenAddCustomFood: (() -> Unit)? = null,
    onDeleteCustomFood: ((String) -> Unit)? = null,
    onOpenInventoryStudio: ((com.yusufteker.healthtrack.core.model.CustomFoodItem?) -> Unit)? = null,
    onHideFrequentFood: ((String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = LocalIsDarkTheme.current
    val scrollState = rememberScrollState()
    val placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.34f)
    val calmFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = HealthColors.Primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.16f)
    )

    val lang = appLang()
    var activeTab by remember { mutableStateOf(AddFoodTab.PRESETS) }

    var name by remember { mutableStateOf("") }
    var portion by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }
    val dismissManualKeyboard = rememberKeyboardDismisser()
    val nextImeOptions = KeyboardOptions(imeAction = ImeAction.Next)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                )
            }
        },
        modifier = Modifier.navigationBarsPadding().imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .verticalScroll(scrollState)
                .clearFocusOnTap()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ── Segmented Tab Selector & Close Button on the Same Horizontal Line ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) HealthColors.SurfaceContainerLowest else HealthColors.SurfaceVariantLight)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AddFoodTab.entries.forEach { tab ->
                        val isSelected = activeTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (isSelected) {
                                        if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surface
                                    } else Color.Transparent
                                )
                                .clickable { activeTab = tab }
                                .padding(vertical = 8.dp, horizontal = 6.dp)
                                .bounceClick(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = str(tab.titleTr, tab.titleEn),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isDark) HealthColors.SurfaceContainerLowest else HealthColors.SurfaceVariantLight)
                        .bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = str("Kapat", "Close"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // ── Tab Content ──
            if (activeTab == AddFoodTab.PRESETS) {
                QuickFoodPresetsView(
                    customFoods = customFoods,
                    favoriteFoodIds = favoriteFoodIds,
                    frequentFoods = frequentFoods,
                    onToggleFavorite = onToggleFavorite,
                    onOpenAddCustomFood = onOpenAddCustomFood,
                    onDeleteCustomFood = onDeleteCustomFood,
                    onOpenInventoryStudio = onOpenInventoryStudio,
                    onHideFrequentFood = onHideFrequentFood,
                    onAddFood = { pName, pPortion, pCal, pProt, pCarb, pFat, pFib ->
                        onAdd(pName, pPortion, pCal, pProt, pCarb, pFat, pFib)
                    },
                    onAddFoodWithDetails = onAddWithDetails,
                    onSelectFood = { preset, qty ->
                        name = preset.localizedName(lang)
                        val totalAmount = preset.unitStep * qty
                        val cleanUnit = preset.localizedUnitLabel(lang).replace(Regex("^1\\s+"), "")
                        portion =
                            if (preset.unitStep == 1) "$qty $cleanUnit" else "$totalAmount $cleanUnit"
                        calories = (preset.baseCalories * qty).toString()
                        proteinText =
                            if (preset.baseProteinG > 0) ((preset.baseProteinG * qty * 10).toInt() / 10.0).toString() else ""
                        carbsText =
                            if (preset.baseCarbsG > 0) ((preset.baseCarbsG * qty * 10).toInt() / 10.0).toString() else ""
                        fatText =
                            if (preset.baseFatG > 0) ((preset.baseFatG * qty * 10).toInt() / 10.0).toString() else ""
                        activeTab = AddFoodTab.MANUAL
                    })

                // ── "Envanterim" Card (Right above "Aradığınızı bulamadınız mı?") ──
                if (onOpenInventoryStudio != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = HealthColors.Secondary.copy(alpha = 0.12f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenInventoryStudio(null) }
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(HealthColors.Secondary.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Inventory2,
                                        contentDescription = null,
                                        tint = HealthColors.Secondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = str("Envanter", "Inventory"),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = str(
                                            "Kendi eklediğiniz ürünlerin ve öğünlerin seviyelerini ayarlayın",
                                            "Adjust serving levels for your custom foods and meals"
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (onOpenAddCustomFood != null) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = HealthColors.Secondary.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onOpenAddCustomFood() }
                                        .bounceClick()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = HealthColors.Secondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = str("Yeni", "New"),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = HealthColors.Secondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = HealthColors.Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Quick Shortcut Card to Manual Entry
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        .clickable { activeTab = AddFoodTab.MANUAL }.bounceClick()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(17.dp)
                            )
                            Column {
                                Text(
                                    text = str("Aradığınızı bulamadınız mı?", "Didn't find what you're looking for?"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = str("Kendi besininizi gramaj ve kalorisiyle elle girin", "Enter your own food manually with portion and calories"),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {

                // 1. Food Name Input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = str("Yiyecek Adı *", "Food Name *"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = {
                            Text(
                                str("Örn: Izgara Somon, Yulaf Kasesi...", "e.g., Grilled Salmon, Oatmeal Bowl..."),
                                color = placeholderColor
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        keyboardOptions = nextImeOptions.copy(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = calmFieldColors,
                        singleLine = true
                    )
                }

                // 2. Portion Input & Quick Chips
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = str("Porsiyon / Miktar", "Portion / Amount"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = portion,
                        onValueChange = { portion = it },
                        placeholder = {
                            Text(
                                str("Örn: 1 Porsiyon / 150g / 1 Kase", "e.g., 1 Serving / 150g / 1 Bowl"),
                                color = placeholderColor
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Straighten,
                                contentDescription = null,
                                tint = HealthColors.Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        keyboardOptions = nextImeOptions,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = calmFieldColors,
                        singleLine = true
                    )

                    // Quick portion suggestion chips
                    val portionChips = if (appLang().code == "en") {
                        listOf("1 Serving", "100g", "1 Piece", "1 Bowl", "1 Slice", "200ml")
                    } else {
                        listOf("1 Porsiyon", "100g", "1 Adet", "1 Kase", "1 Dilim", "200ml")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        portionChips.forEach { chip ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (portion == chip) HealthColors.Primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = 0.5f
                                ),
                                modifier = Modifier.clickable { portion = chip }.bounceClick()
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (portion == chip) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Calorie Input with Dynamic Telemetry Feedback (Blue -> Yellow -> Orange -> Red)
                val enteredCal = calories.toIntOrNull() ?: 0
                val projectedTotal = if (enteredCal > 0) currentDailyCalories + enteredCal else currentDailyCalories
                val projectedRatio = if (dailyTargetCalories > 0) projectedTotal.toFloat() / dailyTargetCalories else 0f
                val calorieFeedbackColor = if (enteredCal > 0) {
                    CalorieTelemetryColors.getColorForRatio(projectedRatio)
                } else {
                    HealthColors.Tertiary
                }
                val calorieFeedbackBg = if (enteredCal > 0) {
                    CalorieTelemetryColors.getBgForRatio(projectedRatio)
                } else {
                    Color.Transparent
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str("Kalori (kcal) *", "Calories (kcal) *"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (enteredCal > 0) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = calorieFeedbackBg
                            ) {
                                Text(
                                    text = when {
                                        projectedRatio > 1.0f -> str("+${projectedTotal - dailyTargetCalories} kcal aşılacak", "+${projectedTotal - dailyTargetCalories} kcal over")
                                        projectedRatio >= 0.75f -> str("Sınıra Yakın (%${(projectedRatio * 100).toInt()})", "Near Limit (${(projectedRatio * 100).toInt()}%)")
                                        projectedRatio >= 0.50f -> str("Dengeli (%${(projectedRatio * 100).toInt()})", "Balanced (${(projectedRatio * 100).toInt()}%)")
                                        else -> str("Başlangıç (%${(projectedRatio * 100).toInt()})", "Light (${(projectedRatio * 100).toInt()}%)")
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = calorieFeedbackColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        placeholder = {
                            Text(
                                str("Örn: 250", "e.g., 250"),
                                color = placeholderColor
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = calorieFeedbackColor,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            Text(
                                "kcal",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = calorieFeedbackColor,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = calmFieldColors,
                        singleLine = true
                    )

                    if (enteredCal > 0) {
                        Text(
                            text = if (projectedRatio > 1.0f) {
                                str(
                                    "⚠️ Bu öğünle birlikte günlük limit ${projectedTotal - dailyTargetCalories} kcal aşılacak ($projectedTotal / $dailyTargetCalories kcal)",
                                    "⚠️ This meal exceeds your daily limit by ${projectedTotal - dailyTargetCalories} kcal ($projectedTotal / $dailyTargetCalories kcal)"
                                )
                            } else {
                                str(
                                    "Günlük toplam: $projectedTotal / $dailyTargetCalories kcal • Kalan: ${(dailyTargetCalories - projectedTotal).coerceAtLeast(0)} kcal",
                                    "Daily total: $projectedTotal / $dailyTargetCalories kcal • Remaining: ${(dailyTargetCalories - projectedTotal).coerceAtLeast(0)} kcal"
                                )
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.Medium,
                            color = calorieFeedbackColor,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                }

                // 4. Optional Macros (Protein, Carbs, Fat) + Action Buttons
                // Makro alanlarına yazarken "Öğünü Ekle" butonu klavyenin üstünde görünür kalsın
                Column(
                    modifier = Modifier.fillMaxWidth().keepVisibleAboveIme(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = str("Makro Değerleri (İsteğe Bağlı)", "Macro Values (Optional)"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = proteinText,
                            onValueChange = { proteinText = it },
                            placeholder = {
                                Text("0", color = placeholderColor)
                            },
                            label = { Text("Protein (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = calmFieldColors,
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = carbsText,
                            onValueChange = { carbsText = it },
                            placeholder = {
                                Text("0", color = placeholderColor)
                            },
                            label = { Text(str("Karb (g)", "Carbs (g)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = calmFieldColors,
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = fatText,
                            onValueChange = { fatText = it },
                            placeholder = {
                                Text("0", color = placeholderColor)
                            },
                            label = { Text(str("Yağ (g)", "Fat (g)")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { dismissManualKeyboard() }),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = calmFieldColors,
                            singleLine = true
                        )
                    }
                }

                // Action Buttons
                val defaultServingLabel = str("1 Porsiyon", "1 Serving")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(50.dp).bounceClick(),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(str("İptal", "Cancel"))
                    }

                    Button(
                        onClick = {
                            dismissManualKeyboard()
                            val calInt = calories.toIntOrNull() ?: 0
                            if (name.isNotBlank()) {
                                val prot = proteinText.toLocaleDoubleOrNull() ?: 0.0
                                val carb = carbsText.toLocaleDoubleOrNull() ?: 0.0
                                val fat = fatText.toLocaleDoubleOrNull() ?: 0.0
                                onAdd(
                                    name,
                                    portion.ifBlank { defaultServingLabel },
                                    calInt,
                                    prot,
                                    carb,
                                    fat,
                                    0.0
                                )
                            }
                        },
                        enabled = name.isNotBlank() && calories.isNotBlank(),
                        modifier = Modifier.weight(1.5f).height(50.dp).bounceClick(),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthColors.Primary,
                            contentColor = HealthColors.OnPrimary
                        )
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str("Öğünü Ekle", "Add Meal"), fontWeight = FontWeight.Bold)
                    }
                }
                }

                // Return to Presets Tab Link
                TextButton(
                    onClick = { activeTab = AddFoodTab.PRESETS },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = HealthColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str("Hazır Besin Listesine Dön", "Back to Food Presets"),
                        fontWeight = FontWeight.SemiBold,
                        color = HealthColors.Primary
                    )
                }
            }
        }
    }
}
