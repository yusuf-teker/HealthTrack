package com.yusufteker.healthtrack.feature.onboarding.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsScreen
import com.yusufteker.healthtrack.feature.food.presentation.FoodScreen
import com.yusufteker.healthtrack.feature.weight.presentation.WeightScreen
import com.yusufteker.healthtrack.feature.workout.presentation.WorkoutScreen
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.GradientText
import com.yusufteker.healthtrack.ui.components.HealthBrandLogo
import com.yusufteker.healthtrack.ui.components.LanguageSelectorPill
import com.yusufteker.healthtrack.ui.components.LocalSpotlightController
import com.yusufteker.healthtrack.ui.components.SpotlightBubbleSpec
import com.yusufteker.healthtrack.ui.components.SpotlightOverlay
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.rememberSpotlightController

@Composable
fun OnboardingScreen(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val spotlightController = rememberSpotlightController()

    LaunchedEffect(state.microStep) {
        spotlightController.activeTargetId = state.microStep.targetId
    }

    if (state.currentStep == OnboardingStep.READY_TO_START) {
        OnboardingReadyView(
            state = state,
            lang = lang,
            onLanguageSelected = onLanguageSelected,
            onIntent = onIntent,
            modifier = modifier
        )
        return
    }

    val isPopupActive = state.foodState.isCalculatingAi ||
        state.foodState.isAiReviewSheetOpen ||
        state.weightState.isAddDialogOpen

    CompositionLocalProvider(LocalSpotlightController provides spotlightController) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                OnboardingTopBar(
                    currentStep = state.currentStep,
                    lang = lang,
                    onGoToStep = { onIntent(OnboardingIntent.OnGoToStep(it)) },
                    onLanguageSelected = onLanguageSelected,
                    onSkip = { onIntent(OnboardingIntent.OnSkip) }
                )
            },
            bottomBar = {
                val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
                AnimatedVisibility(
                    visible = imeBottom == 0 && !state.foodState.isAiReviewSheetOpen,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    OnboardingBottomNavBar(
                        currentStep = state.currentStep,
                        lang = lang,
                        onSelectStep = { onIntent(OnboardingIntent.OnGoToStep(it)) }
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
                // Full-size Real Feature Screens
                AnimatedContent(
                    targetState = state.currentStep,
                    transitionSpec = {
                        if (targetState.ordinal >= initialState.ordinal) {
                            (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 4 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 4 } + fadeOut())
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { step ->
                    when (step) {
                        OnboardingStep.FOOD_AI_DEMO -> FoodScreen(
                            state = state.foodState,
                            onIntent = { onIntent(OnboardingIntent.OnFoodIntent(it)) },
                            onNavigateToWeight = {
                                onIntent(OnboardingIntent.OnGoToStep(OnboardingStep.WEIGHT_TREND_DEMO))
                            }
                        )
                        OnboardingStep.WORKOUT_SYNC_DEMO -> WorkoutScreen(
                            state = state.workoutState,
                            onIntent = { onIntent(OnboardingIntent.OnWorkoutIntent(it)) }
                        )
                        OnboardingStep.WEIGHT_TREND_DEMO -> WeightScreen(
                            state = state.weightState,
                            onIntent = { onIntent(OnboardingIntent.OnWeightIntent(it)) }
                        )
                        OnboardingStep.ANALYTICS_AI_DEMO -> AnalyticsScreen(
                            state = state.analyticsState,
                            onIntent = { onIntent(OnboardingIntent.OnAnalyticsIntent(it)) }
                        )
                        OnboardingStep.READY_TO_START -> Unit
                    }
                }

                // Floating Spotlight Cutout + Coachmark Bubble Overlay
                if (!isPopupActive) {
                    val bubbleSpec = buildBubbleSpec(state = state, lang = lang)
                    SpotlightOverlay(
                        controller = spotlightController,
                        targetId = state.microStep.targetId,
                        preferTopScroll = state.microStep.preferTopScroll,
                        bubbleSpec = bubbleSpec,
                        allowCutoutInteraction = false,
                        onPrimaryAction = { onIntent(OnboardingIntent.OnPrimaryBubbleAction) },
                        onSecondarySkip = { onIntent(OnboardingIntent.OnNextStep) },
                        onBack = { onIntent(OnboardingIntent.OnPreviousStep) }
                    )
                } else if (state.foodState.isCalculatingAi) {
                    // Keep underlying screen locked while demo AI calculation animation runs
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    currentStep: OnboardingStep,
    lang: AppLanguage,
    onGoToStep: (OnboardingStep) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSkip: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HealthBrandLogo(size = 30.dp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OnboardingStep.entries.forEach { step ->
                            val isCurrent = step == currentStep
                            val isPast = step.ordinal < currentStep.ordinal
                            val pillWidth by animateDpAsState(targetValue = if (isCurrent) 18.dp else 6.dp)
                            val pillColor by animateColorAsState(
                                targetValue = when {
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    isPast -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                }
                            )
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(pillWidth)
                                    .clip(CircleShape)
                                    .background(pillColor)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    LanguageSelectorPill(
                        selectedLanguage = lang,
                        onLanguageSelected = onLanguageSelected,
                        showNativeNames = false
                    )
                    if (currentStep != OnboardingStep.READY_TO_START) {
                        TextButton(
                            onClick = onSkip,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = str("Atla", "Skip"),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                thickness = 0.5.dp
            )
        }
    }
}

@Composable
private fun OnboardingBottomNavBar(
    currentStep: OnboardingStep,
    lang: AppLanguage,
    onSelectStep: (OnboardingStep) -> Unit
) {
    Column(
        modifier = Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { it.consume() }
                }
            }
        }
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
            thickness = 0.5.dp
        )
        val bottomInsetPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            windowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
            modifier = Modifier.height(56.dp + bottomInsetPadding)
        ) {
            val navColors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary
            )
            NavigationBarItem(
                selected = currentStep == OnboardingStep.FOOD_AI_DEMO,
                onClick = { onSelectStep(OnboardingStep.FOOD_AI_DEMO) },
                icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
                label = { Text(trEn("Beslenme", "Nutrition", lang)) },
                colors = navColors
            )
            NavigationBarItem(
                selected = currentStep == OnboardingStep.WORKOUT_SYNC_DEMO,
                onClick = { onSelectStep(OnboardingStep.WORKOUT_SYNC_DEMO) },
                icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) },
                label = { Text(trEn("Egzersiz", "Workouts", lang)) },
                colors = navColors
            )
            NavigationBarItem(
                selected = currentStep == OnboardingStep.WEIGHT_TREND_DEMO,
                onClick = { onSelectStep(OnboardingStep.WEIGHT_TREND_DEMO) },
                icon = { Icon(Icons.Default.MonitorWeight, contentDescription = null) },
                label = { Text(trEn("Kilo", "Weight", lang)) },
                colors = navColors
            )
            NavigationBarItem(
                selected = currentStep == OnboardingStep.ANALYTICS_AI_DEMO,
                onClick = { onSelectStep(OnboardingStep.ANALYTICS_AI_DEMO) },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                label = { Text(trEn("AI Analiz", "AI Coach", lang)) },
                colors = navColors
            )
        }
    }
}

private fun buildBubbleSpec(
    state: OnboardingState,
    lang: AppLanguage
): SpotlightBubbleSpec {
    return when (state.microStep) {
        OnboardingMicroStep.FOOD_INPUT -> {
            val isTyping = state.foodPhase == FoodDemoPhase.TYPING
            val hasText = state.foodState.rawText.isNotBlank()
            SpotlightBubbleSpec(
                badge = trEn("1/4 • BESLENME", "1/4 • NUTRITION", lang),
                title = trEn("Öğününü Yaz", "Type Your Meal", lang),
                description = trEn(
                    "Tek dokunuşla örnek öğünü doldur ve AI analizini dene.",
                    "Tap below to fill a sample meal and try AI analysis."
                ),
                primaryActionLabel = when {
                    isTyping -> trEn("Yazılıyor...", "Typing...", lang)
                    hasText -> trEn("AI ile Hesapla →", "Calculate with AI →", lang)
                    else -> trEn("Örnek Öğün Yaz", "Type Sample Meal", lang)
                },
                isPrimaryLoading = isTyping,
                isPrimaryEnabled = !isTyping,
                secondarySkipLabel = null,
                showBackButton = false,
                preferAbove = true
            )
        }

        OnboardingMicroStep.FOOD_CALCULATE -> SpotlightBubbleSpec(
            badge = trEn("1/4 • BESLENME", "1/4 • NUTRITION", lang),
            title = trEn("AI ile Analiz Et", "Analyze with AI", lang),
            description = trEn(
                "Kalori ve makroları ayırmak için butona dokun.",
                "Tap the button to break down calories and macros."
            ),
            primaryActionLabel = trEn("AI ile Hesapla", "Calculate with AI", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = true
        )

        OnboardingMicroStep.FOOD_REVIEW_SHEET -> SpotlightBubbleSpec(
            badge = trEn("1/4 • BESLENME", "1/4 • NUTRITION", lang),
            title = trEn("Öğünü Onayla", "Confirm Meal", lang),
            description = trEn(
                "Ayrıştırılan değerleri kontrol edip günlüğüne ekle.",
                "Review the breakdown and add it to your log."
            ),
            primaryActionLabel = trEn("Onayla ve Ekle", "Confirm & Add", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = true
        )

        OnboardingMicroStep.FOOD_RESULT_GAUGE -> SpotlightBubbleSpec(
            badge = trEn("1/4 • BESLENME", "1/4 • NUTRITION", lang),
            title = trEn("Hedeflerin Güncellendi", "Targets Updated", lang),
            description = trEn(
                "Alınan kalori 380 → 665 kcal'a yükseldi ve makro barların doldu.",
                "Calories rose 380 → 665 kcal and your macro bars updated."
            ),
            feedbackPill = state.demoFeedbackPill,
            primaryActionLabel = trEn("Sonraki: Ne Yesem? →", "Next: Meal Planner →", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = false
        )

        OnboardingMicroStep.FOOD_MEAL_PLANNER -> SpotlightBubbleSpec(
            badge = trEn("1/4 • BESLENME", "1/4 • NUTRITION", lang),
            title = trEn("Ne Yesem? • Haftalık Plan", "What to Eat? • Meal Plan", lang),
            description = trEn(
                "Damak tadına ve hedeflerine göre haftalık yemek planını, tariflerini ve alışveriş listeni bu karttan oluşturabilirsin.",
                "Build your weekly meal plan, recipes, and grocery list tailored to your taste and goals right from this card.",
                lang
            ),
            primaryActionLabel = trEn("Sonraki: Spor & Saat →", "Next: Workout & Watch →", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = true
        )

        OnboardingMicroStep.WORKOUT_INPUT -> {
            val isTyping = state.workoutPhase == WorkoutDemoPhase.TYPING
            val hasText = state.workoutState.rawText.isNotBlank()
            SpotlightBubbleSpec(
                badge = trEn("2/4 • SPOR & SAAT", "2/4 • WORKOUT & WATCH", lang),
                title = trEn("Antrenmanını Yaz", "Log Your Workout", lang),
                description = trEn(
                    "Yakılan kalori güncel kilona (72.4 kg) göre hesaplanır.",
                    "Calorie burn is calculated using your 72.4 kg weight."
                ),
                primaryActionLabel = when {
                    isTyping -> trEn("Yazılıyor...", "Typing...", lang)
                    hasText -> trEn("Kaloriyi Hesapla →", "Calculate Burn →", lang)
                    else -> trEn("Örnek Spor Yaz", "Fill Sample Run", lang)
                },
                isPrimaryLoading = isTyping,
                isPrimaryEnabled = !isTyping,
                secondarySkipLabel = null,
                showBackButton = false,
                preferAbove = true
            )
        }

        OnboardingMicroStep.WORKOUT_CALCULATE -> SpotlightBubbleSpec(
            badge = trEn("2/4 • SPOR & SAAT", "2/4 • WORKOUT & WATCH", lang),
            title = trEn("Yakımı Hesapla", "Calculate Burn", lang),
            description = trEn(
                "Yakılan kalori hem efor halkana hem günlük kalori hedefine eklenir.",
                "Burned calories update both your ring and daily calorie target."
            ),
            primaryActionLabel = trEn("AI ile Hesapla (-360 kcal)", "Calculate (-360 kcal)", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = true
        )

        OnboardingMicroStep.WORKOUT_RESULT_GAUGE -> SpotlightBubbleSpec(
            badge = trEn("2/4 • SPOR & SAAT", "2/4 • WORKOUT & WATCH", lang),
            title = trEn("Efor Hedefi Tamam", "Workout Goal Hit", lang),
            description = trEn(
                "Yakılan kalori 570 kcal'a çıktı ve kalan kalori hakkın arttı.",
                "Burn reached 570 kcal and your remaining calorie allowance increased."
            ),
            feedbackPill = state.demoFeedbackPill,
            primaryActionLabel = trEn("Sonraki: Saat Bağlantısı →", "Next: Watch Sync →", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = false
        )

        OnboardingMicroStep.WORKOUT_WATCH_SYNC -> SpotlightBubbleSpec(
            badge = trEn("2/4 • SPOR & SAAT", "2/4 • WORKOUT & WATCH", lang),
            title = trEn("Akıllı Saatini Bağla", "Connect Your Smartwatch"),
            description = trEn(
                "Profil → Cihazlar'dan Huawei, Apple, Samsung veya Xiaomi saatini bağla; adım ve antrenmanların otomatik aktarılsın.",
                "Connect Huawei, Apple, Samsung, or Xiaomi watches in Profile → Devices to auto-sync steps and workouts."
            ),
            primaryActionLabel = trEn("Sonraki: Kilo & Tartı →", "Next: Weight & Scale →", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = true
        )

        OnboardingMicroStep.WEIGHT_ADD -> SpotlightBubbleSpec(
            badge = trEn("3/4 • KİLO & TARTI", "3/4 • WEIGHT & SCALE", lang),
            title = trEn("Tartım Ekle", "Log Weigh-in", lang),
            description = trEn(
                "Aşağıdaki butona dokunarak 72.1 kg örnek ölçümünü ekle.",
                "Tap the button below to log a 72.1 kg sample weigh-in."
            ),
            primaryActionLabel = trEn("72.1 kg Ekle", "Log 72.1 kg", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = false
        )

        OnboardingMicroStep.WEIGHT_RESULT_CHART -> SpotlightBubbleSpec(
            badge = trEn("3/4 • KİLO & TARTI", "3/4 • WEIGHT & SCALE", lang),
            title = trEn("Trendin Güncellendi", "Trend Updated", lang),
            description = trEn(
                "Kilo eğrin (-1.5 kg) ve protein hedeflerin otomatik güncellendi.",
                "Your curve (-1.5 kg) and protein targets updated automatically."
            ),
            feedbackPill = state.demoFeedbackPill,
            primaryActionLabel = trEn("Sonraki: Akıllı Tartı →", "Next: Smart Scale →", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = true
        )

        OnboardingMicroStep.WEIGHT_SCALE_SYNC -> SpotlightBubbleSpec(
            badge = trEn("3/4 • KİLO & TARTI", "3/4 • WEIGHT & SCALE", lang),
            title = trEn("Bluetooth & Akıllı Tartı", "Bluetooth & Smart Scale"),
            description = trEn(
                "Bluetooth izni verip 'Tartıl' ile tartılırken kilonu anında çekebilir veya Profil → Cihazlar'dan tartını bağlayabilirsin.",
                "Grant Bluetooth permission and tap 'Scale' to auto-read weight, or connect your scale in Profile → Devices."
            ),
            primaryActionLabel = trEn("Sonraki: AI Koç →", "Next: AI Coach →", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = false
        )

        OnboardingMicroStep.ANALYTICS_GENERATE -> SpotlightBubbleSpec(
            badge = trEn("4/4 • AI KOÇ", "4/4 • AI COACH", lang),
            title = trEn("Haftalık AI Raporu", "Weekly AI Report", lang),
            description = trEn(
                "Beslenme, spor ve kilo verilerini tek raporda özetle.",
                "Summarize your nutrition, workout, and weight data in one report."
            ),
            primaryActionLabel = trEn("Rapor Oluştur", "Generate Report", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = false
        )

        OnboardingMicroStep.ANALYTICS_RESULT_REPORT -> SpotlightBubbleSpec(
            badge = trEn("4/4 • AI KOÇ", "4/4 • AI COACH", lang),
            title = trEn("Raporun Hazır", "Report Ready", lang),
            description = trEn(
                "88/100 skorun, öne çıkanlar ve haftalık önerilerin oluşturuldu.",
                "Your 88/100 score, highlights, and tips are ready."
            ),
            feedbackPill = state.demoFeedbackPill,
            primaryActionLabel = trEn("Turu Tamamla", "Finish Tour", lang),
            secondarySkipLabel = null,
            showBackButton = false,
            preferAbove = false
        )

        OnboardingMicroStep.READY_TO_START -> SpotlightBubbleSpec(
            badge = trEn("HAZIRSIN", "YOU'RE READY", lang),
            title = trEn("Başlamaya Hazırsın!", "You're Ready!", lang),
            description = "",
            primaryActionLabel = trEn("Hemen Başla", "Get Started", lang)
        )
    }
}

@Composable
private fun OnboardingReadyView(
    state: OnboardingState,
    lang: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onIntent: (OnboardingIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            OnboardingTopBar(
                currentStep = state.currentStep,
                lang = lang,
                onGoToStep = { onIntent(OnboardingIntent.OnGoToStep(it)) },
                onLanguageSelected = onLanguageSelected,
                onSkip = { onIntent(OnboardingIntent.OnFinish) }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                HealthBrandLogo(size = 68.dp)

                GradientText(
                    text = "HealthTrack",
                    colors = HealthColors.GradientPrimary,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                )

                Text(
                    text = str(
                        "Beslenme, antrenman, kilo ve haftalık AI analizi tek yerde.",
                        "Nutrition, workouts, weight, and weekly AI insights in one place."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReadyPillarCard(
                        icon = Icons.Default.Restaurant,
                        title = str("AI Beslenme & Su", "AI Nutrition & Water"),
                        subtitle = str(
                            "Yaz, fotoğraf çek veya barkod okut; kalori, makro ve su hedefin otomatik hesaplansın.",
                            "Type, snap, or scan barcodes; calories, macros, and water targets calculate automatically."
                        )
                    )
                    ReadyPillarCard(
                        icon = Icons.Default.RestaurantMenu,
                        title = str("Ne Yesem? & Haftalık Plan", "What to Eat? & Meal Plan"),
                        subtitle = str(
                            "Sevdiğin tarifleri seç; haftalık yemek planın ve otomatik alışveriş listen saniyeler içinde hazırlansın.",
                            "Pick recipes you love to generate your weekly meal plan and automatic grocery list in seconds."
                        )
                    )
                    ReadyPillarCard(
                        icon = Icons.Rounded.Watch,
                        title = str("Akıllı Saat & Spor", "Smartwatch & Workouts"),
                        subtitle = str(
                            "Profil → Cihazlar'dan Huawei, Apple, Samsung veya Xiaomi saatini bağlayıp sporları otomatik eşitle.",
                            "Connect Huawei, Apple, Samsung, or Xiaomi watches in Profile → Devices to auto-sync workouts."
                        )
                    )
                    ReadyPillarCard(
                        icon = Icons.Default.Bluetooth,
                        title = str("Bluetooth & Akıllı Tartı", "Bluetooth & Smart Scale"),
                        subtitle = str(
                            "Tartılırken Bluetooth ile anında kilo ve vücut kompozisyonu ölç veya akıllı tartını bağla.",
                            "Measure weight & body composition live via Bluetooth while weighing, or link your smart scale."
                        )
                    )
                    ReadyPillarCard(
                        icon = Icons.Default.AutoAwesome,
                        title = str("Challenge, Günlük Özet & AI Koç", "Challenges, Daily Recap & AI Coach"),
                        subtitle = str(
                            "Arkadaşlarınla challenge başlat, günlük özet ve haftalık AI raporuyla serini koru.",
                            "Challenge friends, review daily recaps, and keep your streak with weekly AI insights."
                        )
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onIntent(OnboardingIntent.OnFinish) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(50.dp)
                        .bounceClick(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = str("Hemen Başla", "Get Started"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadyPillarCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
