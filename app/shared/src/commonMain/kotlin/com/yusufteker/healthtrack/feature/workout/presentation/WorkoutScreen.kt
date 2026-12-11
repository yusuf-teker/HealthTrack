@file:OptIn(ExperimentalLayoutApi::class)

package com.yusufteker.healthtrack.feature.workout.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.DailyStepTelemetry
import com.yusufteker.healthtrack.core.model.HealthPlatformStatus
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.model.displayTitle
import kotlinx.datetime.LocalDate
import com.yusufteker.healthtrack.core.sync.BioTelemetryScoreEngine
import com.yusufteker.healthtrack.core.utils.formatDayMonthYear
import com.yusufteker.healthtrack.core.utils.formatDisplayDateTr
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.rememberDeviceHealthBridge
import com.yusufteker.healthtrack.core.utils.VoiceListeningBanner
import com.yusufteker.healthtrack.core.utils.rememberSpeechToTextLauncher
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import com.yusufteker.healthtrack.feature.workout.presentation.components.CustomizeQuickWorkoutsBottomSheet
import com.yusufteker.healthtrack.feature.workout.presentation.components.WorkoutActivityHistorySection
import com.yusufteker.healthtrack.feature.workout.presentation.components.WorkoutAutocompleteDropdown
import com.yusufteker.healthtrack.feature.workout.presentation.components.WorkoutQuickShortcutsStrip
import com.yusufteker.healthtrack.feature.workout.presentation.components.applyWorkoutAutocompleteSelection
import com.yusufteker.healthtrack.feature.workout.presentation.components.buildWorkoutAutocompleteSuggestions
import com.yusufteker.healthtrack.app.WorkoutDashboardSection
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.CrossedBarbellPlusIcon
import com.yusufteker.healthtrack.ui.components.DaysStripSelector
import com.yusufteker.healthtrack.ui.components.DeviceConnectHintCard
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.HealthToastHost
import com.yusufteker.healthtrack.ui.components.ShimmeringAiButton
import com.yusufteker.healthtrack.ui.components.SportIcons
import com.yusufteker.healthtrack.ui.components.SpotlightTargetId
import com.yusufteker.healthtrack.ui.components.StrainDetailSheet
import com.yusufteker.healthtrack.ui.components.ToastType
import com.yusufteker.healthtrack.ui.components.accentColor
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.keepVisibleAboveIme
import com.yusufteker.healthtrack.ui.components.rememberKeyboardDismisser
import com.yusufteker.healthtrack.ui.components.iconVector
import com.yusufteker.healthtrack.ui.components.spotlightTarget
import com.yusufteker.healthtrack.ui.components.strainAccentColor
import kotlinx.coroutines.launch

@Composable
fun WorkoutScreen(
    state: WorkoutState,
    onIntent: (WorkoutIntent) -> Unit,
    onOpenPremiumOffer: (() -> Unit)? = null,
    onOpenGuestAuth: (() -> Unit)? = null,
    onOpenDeviceSettings: () -> Unit = {},
    onOpenWorkoutPlanner: () -> Unit = {},
    sectionOrder: List<WorkoutDashboardSection> = WorkoutDashboardSection.entries,
    hiddenSections: Set<WorkoutDashboardSection> = emptySet(),
    modifier: Modifier = Modifier
) {
    val speechLauncher = rememberSpeechToTextLauncher()
    val deviceHealthBridge = rememberDeviceHealthBridge()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var showManualFields by remember { mutableStateOf(false) }
    var showCustomizeQuickWorkouts by remember { mutableStateOf(false) }
    var showStrainSheet by remember { mutableStateOf(false) }
    var workoutPendingDelete by remember { mutableStateOf<WorkoutLog?>(null) }
    var rawTextInput by remember { mutableStateOf(state.rawText) }
    var manualCaloriesInput by remember { mutableStateOf(state.manualCalories) }
    var manualDurationInput by remember { mutableStateOf(state.manualDuration) }
    val dismissKeyboard = rememberKeyboardDismisser()
    LaunchedEffect(state.rawText) {
        if (rawTextInput != state.rawText) {
            // Antrenman kaydedildi / metin sıfırlandı -> klavyeyi otomatik kapat
            if (state.rawText.isBlank() && rawTextInput.isNotBlank()) dismissKeyboard()
            rawTextInput = state.rawText
        }
    }
    LaunchedEffect(state.isCalculatingAi) {
        if (state.isCalculatingAi) dismissKeyboard()
    }
    LaunchedEffect(state.manualCalories) {
        if (manualCaloriesInput != state.manualCalories) manualCaloriesInput = state.manualCalories
    }
    LaunchedEffect(state.manualDuration) {
        if (manualDurationInput != state.manualDuration) manualDurationInput = state.manualDuration
    }

    val todayIso = remember { getTodayIso() }
    val isSelectedToday = state.selectedDate == todayIso
    val lang = appLang()
    val markedWorkoutDates = remember(state.allWorkouts) {
        state.allWorkouts
            .filter { !it.isDailySteps && !it.isDeleted }
            .map { it.date }
            .toSet()
    }
    var pendingManualSaveCollapse by remember { mutableStateOf(false) }
    LaunchedEffect(state.workouts.size, state.errorMessage, state.manualCalories, state.manualDuration) {
        if (pendingManualSaveCollapse && state.errorMessage == null &&
            state.manualCalories.isBlank() && state.manualDuration.isBlank()
        ) {
            showManualFields = false
            pendingManualSaveCollapse = false
        } else if (pendingManualSaveCollapse && state.errorMessage != null) {
            pendingManualSaveCollapse = false
        }
    }

    val workoutAiFocusRequester = remember { FocusRequester() }

    // Auto-sync watch & workouts silently on screen entry if permissions are already authorized
    LaunchedEffect(Unit) {
        deviceHealthBridge.syncSilentlyIfAuthorized(days = 30) { result ->
            onIntent(WorkoutIntent.OnWatchSnapshotReceived(result = result, isSilent = true))
        }
    }

    if (state.isReminderDialogOpen) {
        com.yusufteker.healthtrack.feature.workout.presentation.components.WorkoutReminderDialog(
            currentFrequency = state.reminderFrequency,
            onDismiss = { onIntent(WorkoutIntent.OnSetReminderDialogOpen(false)) },
            onSave = { onIntent(WorkoutIntent.OnReminderFrequencyChanged(it)) }
        )
    }

    workoutPendingDelete?.let { workout ->
        AlertDialog(
            onDismissRequest = { workoutPendingDelete = null },
            title = {
                Text(
                    text = str("Antrenmanı Sil?", "Delete Workout?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val displayTitle = workout.displayTitle(lang)
                Text(
                    text = strFmt("\"{0}\" ({1} kcal) kaydını silmek istediğinize emin misiniz?", "Are you sure you want to delete \"{0}\" ({1} kcal)?", displayTitle, workout.caloriesBurned)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onIntent(WorkoutIntent.OnDeleteWorkout(workout.id))
                        workoutPendingDelete = null
                    }
                ) {
                    Text(
                        str("Sil", "Delete"),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { workoutPendingDelete = null }) {
                    Text(str("İptal", "Cancel"))
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clearFocusOnTap()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Stitch Horizontal Days Strip with Week Badges ──
            DaysStripSelector(
                selectedDate = state.selectedDate,
                onDateSelected = { newDate ->
                    onIntent(WorkoutIntent.OnDateChanged(newDate))
                },
                markedDates = markedWorkoutDates
            )

            val strainScore = remember(state.totalCaloriesBurned, state.totalDurationMinutes) {
                BioTelemetryScoreEngine.calculateStrainScore(
                    burnedCalories = state.totalCaloriesBurned,
                    workoutDurationMinutes = state.totalDurationMinutes
                )
            }

            AnimatedVisibility(
                visible = state.showWatchConnectTip,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                DeviceConnectHintCard(
                    icon = Icons.Rounded.Watch,
                    accentColor = MaterialTheme.colorScheme.primary,
                    title = str("Akıllı Saatini Bağla", "Connect Your Smartwatch"),
                    description = str(
                        "Huawei, Apple, Samsung veya Xiaomi saatini bağlayarak adım ve antrenmanlarını otomatik aktarabilirsin.",
                        "Connect your Huawei, Apple, Samsung, or Xiaomi watch to auto-sync steps and workouts."
                    ),
                    actionLabel = str("Saat Bağla", "Connect Watch"),
                    onActionClick = onOpenDeviceSettings,
                    onDismissForever = { onIntent(WorkoutIntent.OnDismissWatchConnectTip) }
                )
            }

            sectionOrder.filterNot { it in hiddenSections }.forEach { section ->
                when (section) {
                    WorkoutDashboardSection.STRAIN_HERO -> {
                        // ── Radial Strain & Calorie Burn Gauge (Hero Card) ──
                        WorkoutStrainHeroCard(
                            state = state,
                            strainScore = strainScore,
                            onStrainClick = { showStrainSheet = true },
                            onOpenReminderSettings = { onIntent(WorkoutIntent.OnSetReminderDialogOpen(true)) },
                            modifier = Modifier.spotlightTarget(SpotlightTargetId.WORKOUT_HERO_GAUGE)
                        )
                    }

                    WorkoutDashboardSection.WORKOUT_PROGRAM -> {
                        // ── Smart Weekly/Monthly Workout Program Card ──
                        WorkoutProgramBannerCard(
                            program = state.activeWorkoutProgram,
                            selectedDate = state.selectedDate,
                            userWeightKg = state.userWeightKg,
                            pendingSharedProgramsCount = state.pendingSharedProgramsCount,
                            onOpenPlanner = onOpenWorkoutPlanner
                        )
                    }

                    WorkoutDashboardSection.WORKOUT_INPUT -> {
                        // ── AI & Manual Workout Telemetry Logger Card (Minimal & Clean) ──
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Minimalist Sport Category Icon Selector
                val detectedSports = remember(rawTextInput) {
                    if (rawTextInput.isBlank()) emptySet() else SportType.detectAll(rawTextInput)
                }
                val selectedSports = remember(detectedSports, state.selectedSport) {
                    val selected = state.selectedSport
                    if (selected != null && selected != SportType.OTHER) {
                        detectedSports + selected
                    } else {
                        detectedSports
                    }
                }
                val durationUnit = str("dk", "min")
                SportCategorySelectorRow(
                    selectedSports = selectedSports,
                    onSportClick = { sport ->
                        val template = sport.localizedTemplate(lang)
                        val trimmed = rawTextInput.trim()
                        val isExactTemplate = trimmed.equals(template, ignoreCase = true)
                        if (sport == state.selectedSport && (trimmed.isEmpty() || isExactTemplate)) {
                            rawTextInput = ""
                            onIntent(WorkoutIntent.OnRawTextChanged(""))
                            onIntent(WorkoutIntent.OnSportSelected(null))
                        } else {
                            val isAnyTemplate = SportIcons.SELECTABLE_SPORTS.any {
                                trimmed.equals(it.localizedTemplate(lang), ignoreCase = true)
                            }
                            val durationOnlyMatch = Regex("""^(\d+)\s*(?:dk|dakika|min|m)?$""", RegexOption.IGNORE_CASE)
                                .matchEntire(trimmed)
                            val durationPrefixMatch = Regex("""^(\d+)\s*(?:dk|dakika|min)\s+.+$""", RegexOption.IGNORE_CASE)
                                .matchEntire(trimmed)

                            val updated = when {
                                durationOnlyMatch != null -> {
                                    val dur = durationOnlyMatch.groupValues[1]
                                    "$dur $durationUnit ${sport.localizedTitle(lang)}"
                                }
                                trimmed.isEmpty() || isAnyTemplate -> template
                                sport in detectedSports -> trimmed
                                durationPrefixMatch != null && detectedSports.size <= 1 -> {
                                    val dur = durationPrefixMatch.groupValues[1]
                                    "$dur $durationUnit ${sport.localizedTitle(lang)}"
                                }
                                else -> "$trimmed, $template"
                            }
                            rawTextInput = updated
                            onIntent(WorkoutIntent.OnRawTextChanged(updated))
                            onIntent(WorkoutIntent.OnSportSelected(sport))
                        }
                    }
                )

                val workoutAiQuota = state.aiQuota?.takeIf { !state.hasCustomGeminiKey }
                val isWorkoutQuotaExhausted = workoutAiQuota != null && workoutAiQuota.dailyRemaining <= 0
                val workoutQuotaBadge = workoutAiQuota?.let { "${it.dailyRemaining}/${it.dailyLimit}" }

                // Input + autocomplete + action row stay visible above IME
                Column(
                    modifier = Modifier.fillMaxWidth().keepVisibleAboveIme(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                // Compact Expandable Text Input Well
                OutlinedTextField(
                    value = rawTextInput,
                    onValueChange = {
                        rawTextInput = it
                        onIntent(WorkoutIntent.OnRawTextChanged(it))
                    },
                    placeholder = {
                        Text(
                            str(
                                "Ne yaptın? Örn: 45 dk koşu, ağırlık...",
                                "What did you do? e.g. 45 min run, weights..."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            if (rawTextInput.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        rawTextInput = ""
                                        onIntent(WorkoutIntent.OnRawTextChanged(""))
                                    },
                                    modifier = Modifier.size(28.dp).bounceClick()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = str("Temizle", "Clear"),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (speechLauncher.isAvailable) {
                                val voicePrompt = str(
                                    "Hangi antrenmanı yaptınız? Sesinizle söyleyin...",
                                    "What workout did you do? Speak now..."
                                )
                                val isVoiceListening = speechLauncher.isListening
                                IconButton(
                                    onClick = {
                                        dismissKeyboard()
                                        speechLauncher.launch(voicePrompt) { spokenText ->
                                            val current = rawTextInput.trim()
                                            val updated = if (current.isBlank()) spokenText else "$current, $spokenText"
                                            rawTextInput = updated
                                            onIntent(WorkoutIntent.OnRawTextChanged(updated))
                                        }
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isVoiceListening) Color(0xFFEF4444)
                                            else HealthColors.Primary.copy(alpha = 0.15f)
                                        )
                                        .bounceClick()
                                ) {
                                    Icon(
                                        imageVector = if (isVoiceListening) Icons.Default.Stop else Icons.Default.Mic,
                                        contentDescription = if (isVoiceListening) {
                                            str("Dinlemeyi Durdur", "Stop Listening")
                                        } else {
                                            str("Sesle Söyle", "Voice Input")
                                        },
                                        tint = if (isVoiceListening) Color.White else HealthColors.Primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(workoutAiFocusRequester)
                        .spotlightTarget(SpotlightTargetId.WORKOUT_INPUT_FIELD),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.36f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.16f)
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(onSend = {
                        dismissKeyboard()
                        val canCalculate = !state.isCalculatingAi && (
                            rawTextInput.isNotBlank() ||
                                (state.selectedSport != null && state.selectedSport != SportType.OTHER)
                            )
                        if (canCalculate) onIntent(WorkoutIntent.OnCalculateAiClicked)
                    }),
                    minLines = 1,
                    maxLines = 3
                )

                VoiceListeningBanner(speechLauncher = speechLauncher)

                // Instant Past-Workout & Preset Autocomplete Dropdown
                val workoutAutocompleteSuggestions = remember(rawTextInput, state.allWorkouts, lang) {
                    buildWorkoutAutocompleteSuggestions(
                        query = rawTextInput,
                        allWorkouts = state.allWorkouts,
                        language = lang
                    )
                }
                WorkoutAutocompleteDropdown(
                    suggestions = workoutAutocompleteSuggestions,
                    language = lang,
                    onSelect = { candidate ->
                        val updated = applyWorkoutAutocompleteSelection(
                            currentQuery = rawTextInput,
                            selectedActivityName = candidate.activityName,
                            language = lang
                        )
                        rawTextInput = updated
                        onIntent(WorkoutIntent.OnRawTextChanged(updated))
                    }
                )

                // Action Row: Primary AI Calculate + Compact Manual Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmeringAiButton(
                        text = str("AI ile Hesapla", "Calculate with AI"),
                        badgeText = workoutQuotaBadge,
                        isBadgeAlert = isWorkoutQuotaExhausted,
                        isLoading = state.isCalculatingAi,
                        enabled = !state.isCalculatingAi && (
                            rawTextInput.isNotBlank() ||
                                (state.selectedSport != null && state.selectedSport != SportType.OTHER)
                            ),
                        onClick = {
                            dismissKeyboard()
                            onIntent(WorkoutIntent.OnCalculateAiClicked)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .spotlightTarget(SpotlightTargetId.WORKOUT_CALCULATE_BUTTON),
                        height = 42.dp
                    )

                    Surface(
                        onClick = { showManualFields = !showManualFields },
                        shape = RoundedCornerShape(14.dp),
                        color = if (showManualFields) {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (showManualFields) {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                            }
                        ),
                        modifier = Modifier
                            .height(42.dp)
                            .bounceClick()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = if (showManualFields) Icons.Default.Close else Icons.Default.Edit,
                                contentDescription = str("Manuel Giriş", "Manual Entry"),
                                tint = if (showManualFields) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = str("Manuel", "Manual"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (showManualFields) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                }

                // Customizable Frequent / Recent / Favorite Quick-Log Strip (synced 1:1 with Home Screen Widget)
                WorkoutQuickShortcutsStrip(
                    shortcuts = state.quickWorkouts,
                    mode = state.workoutShortcutsConfig.mode,
                    onQuickLog = { shortcut ->
                        dismissKeyboard()
                        onIntent(WorkoutIntent.OnQuickLogWorkoutShortcut(shortcut))
                    },
                    onCustomizeClick = {
                        dismissKeyboard()
                        showCustomizeQuickWorkouts = true
                    }
                )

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
                                    text = str("✨ AI Spor Hesabı İçin Ücretsiz Hesap Aç", "✨ Create a Free Account for AI"),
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
                } else if (isWorkoutQuotaExhausted) {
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

                // Manual Fields Section (Expanded via Header Pill)
                if (showManualFields) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .keepVisibleAboveIme()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = manualCaloriesInput,
                                onValueChange = {
                                    manualCaloriesInput = it
                                    onIntent(WorkoutIntent.OnManualCaloriesChanged(it))
                                },
                                label = { Text(str("Kalori (kcal)", "Calories (kcal)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = manualDurationInput,
                                onValueChange = {
                                    manualDurationInput = it
                                    onIntent(WorkoutIntent.OnManualDurationChanged(it))
                                },
                                label = { Text(str("Süre (dk)", "Duration (min)")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }

                        Button(
                            onClick = {
                                dismissKeyboard()
                                pendingManualSaveCollapse = true
                                onIntent(WorkoutIntent.OnSaveManualClicked)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .bounceClick(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(str("Elle Kaydet", "Save Manually"), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
                    }

                    WorkoutDashboardSection.ACTIVITY_HISTORY -> {
                        // ── Selected Day's Logged Workouts & History Analytics Feed ──
                        WorkoutActivityHistorySection(
                            state = state,
                            todayIso = todayIso,
                            isSelectedToday = isSelectedToday,
                            onIntent = onIntent,
                            onDeleteWorkout = { workoutPendingDelete = it },
                            onRepeatWorkout = { onIntent(WorkoutIntent.OnRepeatWorkout(it)) },
                            onSelectDate = { dateIso ->
                                onIntent(WorkoutIntent.OnDateChanged(dateIso))
                            }
                        )
                    }
                }
            }

        Spacer(modifier = Modifier.height(104.dp))
    }

    // ── Floating Toast Notifications (Auto-dismissing) ──
    HealthToastHost(
        message = state.errorMessage,
        type = ToastType.ERROR,
        onDismiss = { onIntent(WorkoutIntent.OnDismissErrorMessage) }
    )
    HealthToastHost(
        message = state.infoMessage,
        type = ToastType.SUCCESS,
        onDismiss = { onIntent(WorkoutIntent.OnDismissInfoMessage) }
    )

    if (showStrainSheet) {
        val currentStrainScore = BioTelemetryScoreEngine.calculateStrainScore(
            burnedCalories = state.totalCaloriesBurned,
            workoutDurationMinutes = state.totalDurationMinutes
        )
        StrainDetailSheet(
            strainScore = currentStrainScore,
            burnedCalories = state.totalCaloriesBurned,
            workoutDurationMinutes = state.totalDurationMinutes,
            onDismiss = { showStrainSheet = false }
        )
    }

    if (showCustomizeQuickWorkouts) {
        CustomizeQuickWorkoutsBottomSheet(
            currentConfig = state.workoutShortcutsConfig,
            candidates = state.quickWorkoutCandidates,
            onSave = { updatedConfig ->
                onIntent(WorkoutIntent.OnSaveWorkoutShortcutsConfig(updatedConfig))
                showCustomizeQuickWorkouts = false
            },
            onDismiss = { showCustomizeQuickWorkouts = false }
        )
    }
}
}

/**
 * Concentric Circular Radial Strain & Burn Gauge with Quick Metrics Ribbon matching Stitch.
 */
@Composable
private fun WorkoutStrainHeroCard(
    state: WorkoutState,
    strainScore: Int,
    onStrainClick: () -> Unit,
    onOpenReminderSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val progress = state.calorieProgress
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800)
    )
    val percentage = (progress * 100).toInt()

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = str("Egzersiz & Efor", "Exercise & Effort"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Reminder Frequency Pill Button
                    val isReminderOff = state.reminderFrequency == com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.OFF
                    val reminderLabel = when (state.reminderFrequency) {
                        com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.OFF -> str("Kapalı", "Off")
                        com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.SMART_CADENCE -> str("Akıllı", "Smart")
                        com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.EVERY_2_DAYS -> str("2 Günde 1", "Every 2 Days")
                        com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.THREE_DAYS_WEEK -> str("Haftada 3", "3x / Week")
                        com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency.EVERY_DAY -> str("Her Gün", "Daily")
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isReminderOff) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else HealthColors.Primary.copy(alpha = 0.15f),
                        border = BorderStroke(
                            1.dp,
                            if (isReminderOff) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f) else HealthColors.Primary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onOpenReminderSettings() }
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = str("Hatırlatıcı Ayarları", "Reminder Settings"),
                                tint = if (isReminderOff) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                } else {
                                    HealthColors.Primary
                                },
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = reminderLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isReminderOff) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                } else {
                                    HealthColors.Primary
                                }
                            )
                        }
                    }

                    val isGoalReached = state.targetCalories > 0 && state.totalCaloriesBurned >= state.targetCalories
                    val pillAccentColor = when {
                        isGoalReached || progress >= 1.0f -> if (isDark) Color(0xFF34B88A) else Color(0xFF16A374)
                        progress >= 0.70f -> if (isDark) Color(0xFF38A9DB) else Color(0xFF0284C7)
                        progress >= 0.35f -> if (isDark) Color(0xFFE5A43B) else Color(0xFFD97706)
                        else -> if (isDark) Color(0xFFE06262) else Color(0xFFDC2626)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(pillAccentColor.copy(alpha = 0.18f))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        if (isGoalReached) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = pillAccentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = str("Hedef", "Goal"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = pillAccentColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        } else {
                            Text(
                                text = strFmt("%{0}", "{0}%", percentage),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = pillAccentColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Progress-driven semantic ring palette: low = red/coral, mid = amber, near = teal, goal = vibrant emerald
            val isGoalReached = state.targetCalories > 0 && state.totalCaloriesBurned >= state.targetCalories
            val tierAccentColor = when {
                isGoalReached || progress >= 1.0f -> if (isDark) Color(0xFF34B88A) else Color(0xFF16A374)
                progress >= 0.70f -> if (isDark) Color(0xFF38A9DB) else Color(0xFF0284C7)
                progress >= 0.35f -> if (isDark) Color(0xFFE5A43B) else Color(0xFFD97706)
                else -> if (isDark) Color(0xFFE06262) else Color(0xFFDC2626)
            }
            val tierSecondaryColor = when {
                isGoalReached || progress >= 1.0f -> Color(0xFF1E9E75)
                progress >= 0.70f -> Color(0xFF5ABBE8)
                progress >= 0.35f -> Color(0xFFE8BA55)
                else -> Color(0xFFE8844A)
            }
            val goalPulse = if (isGoalReached) {
                val transition = rememberInfiniteTransition(label = "workout_goal_ring")
                val scale by transition.animateFloat(
                    initialValue = 0.97f,
                    targetValue = 1.03f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "ring_halo_pulse"
                )
                scale
            } else {
                1f
            }

            // ── Compact Side-by-Side Hero: Burned Ring (Left) + Stacked Metrics (Right) ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(128.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isGoalReached) {
                        Box(
                            modifier = Modifier
                                .size(124.dp)
                                .graphicsLayer {
                                    scaleX = goalPulse
                                    scaleY = goalPulse
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF10B981).copy(alpha = 0.24f),
                                            Color(0xFF34D399).copy(alpha = 0.08f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    val ringBackground = if (isDark) HealthColors.SurfaceContainerHighest.copy(alpha = 0.4f) else HealthColors.SurfaceVariantLight
                    val progressBrush = Brush.linearGradient(
                        colors = listOf(tierSecondaryColor, tierAccentColor)
                    )

                    Canvas(modifier = Modifier.size(122.dp)) {
                        val strokeWidth = 9.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                        val arcSize = Size(diameter, diameter)

                        drawArc(
                            color = ringBackground,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        if (animatedProgress > 0f) {
                            drawArc(
                                brush = progressBrush,
                                startAngle = -90f,
                                sweepAngle = animatedProgress * 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isGoalReached) str("HEDEF TAMAM", "GOAL HIT") else str("YAKILAN", "BURNED"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = FontWeight.Bold,
                            color = tierAccentColor,
                            letterSpacing = 0.6.sp
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "${state.totalCaloriesBurned}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "kcal",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Text(
                            text = "/ ${state.targetCalories} kcal",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Right Column: Unified Active Time · Efor Skoru tiles
                val durationProgress = if (state.targetDurationMinutes > 0) {
                    (state.totalDurationMinutes.toFloat() / state.targetDurationMinutes).coerceIn(0f, 1f)
                } else 0f
                val strainColor = strainAccentColor(strainScore)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    WorkoutTelemetryMetricTile(
                        label = str("Aktif Süre", "Active Time"),
                        valueText = strFmt("{0}/{1} dk", "{0}/{1}m", state.totalDurationMinutes, state.targetDurationMinutes),
                        progress = durationProgress,
                        accentColor = HealthColors.Primary,
                        isDark = isDark
                    )

                    WorkoutTelemetryMetricTile(
                        label = str("Efor Skoru", "Strain Score"),
                        valueText = "$strainScore/100 ›",
                        progress = (strainScore / 100f).coerceIn(0f, 1f),
                        accentColor = strainColor,
                        isDark = isDark,
                        onClick = onStrainClick
                    )

                    state.dailySteps?.takeIf { it.stepCount > 0 }?.let { steps ->
                        val stepColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
                        WorkoutTelemetryMetricTile(
                            label = str("Adım", "Steps"),
                            valueText = "${steps.stepCount}/${steps.stepTarget}",
                            progress = steps.progress,
                            accentColor = stepColor,
                            isDark = isDark,
                            modifier = Modifier.spotlightTarget(SpotlightTargetId.WORKOUT_WATCH_CARD)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutTelemetryMetricTile(
    label: String,
    valueText: String,
    progress: Float,
    accentColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val trackBg = if (isDark) Color.White.copy(alpha = 0.08f) else HealthColors.SurfaceVariantLight
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600)
    )

    val tileModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(8.dp))
        .let { base ->
            if (onClick != null) base.clickable(onClick = onClick).bounceClick() else base
        }
        .padding(vertical = 3.dp)

    Column(
        modifier = tileModifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                softWrap = false
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(trackBg)
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(accentColor)
                )
            }
        }
    }
}

private data class WorkoutVisual(
    val icon: ImageVector,
    val color: Color
)

private fun resolveWorkoutVisual(workout: WorkoutLog): WorkoutVisual {
    if (workout.isDailySteps) {
        return WorkoutVisual(
            icon = SportIcons.WalkingIcon,
            color = HealthColors.NutrientFiber
        )
    }

    val sport = SportType.fromWorkout(workout)
    return WorkoutVisual(
        icon = sport.iconVector(),
        color = sport.accentColor()
    )
}

/**
 * Luxury Workout Activity Item Card with glowing circular icon container and burned kcal badge.
 */
@Composable
internal fun LuxuryWorkoutItem(
    workout: WorkoutLog,
    onDelete: () -> Unit,
    onRepeat: () -> Unit = {}
) {
    val visual = resolveWorkoutVisual(workout)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Colored Icon Pod
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(visual.color.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.color,
                        modifier = Modifier.size(22.dp)
                    )
                }

                val lang = appLang()
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workout.displayTitle(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    WorkoutTelemetrySection(
                        analysis = workout.aiAnalysis,
                        durationMinutes = workout.durationMinutes
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Calorie pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "-${workout.caloriesBurned} kcal",
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(32.dp)
                            .bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = str("Sil", "Delete"),
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onRepeat,
                        modifier = Modifier
                            .size(32.dp)
                            .bounceClick()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = str("Tekrar Ekle", "Log Again"),
                            tint = HealthColors.PrimaryGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SportCategorySelectorRow(
    selectedSports: Set<SportType>,
    onSportClick: (SportType) -> Unit
) {
    val lang = appLang()
    val isDark = LocalIsDarkTheme.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SportIcons.SELECTABLE_SPORTS.forEach { sport ->
            val isSelected = sport in selectedSports
            val accent = sport.accentColor()
            val containerColor = when {
                isSelected -> accent.copy(alpha = 0.20f)
                isDark -> HealthColors.SurfaceContainerHigh.copy(alpha = 0.72f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = containerColor,
                border = if (isSelected) {
                    BorderStroke(1.25.dp, accent.copy(alpha = 0.7f))
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSportClick(sport) }
                    .bounceClick()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = if (isSelected) 0.24f else 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = sport.iconVector(),
                            contentDescription = sport.localizedTitle(lang),
                            tint = if (isSelected) accent else accent.copy(alpha = 0.88f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = sport.localizedTitle(lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutQuickChip(
    label: String,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .bounceClick()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Stitch Luxury Ambient Daily Steps & Movement Telemetry Card (Option 1).
 * Displays ambient watch steps cleanly without crowding the workout list or double-counting active sport calories.
 */
@Composable
private fun DailyStepsTelemetryCard(
    dailySteps: DailyStepTelemetry,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val progress = dailySteps.progress
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600)
    )
    val percentage = (progress * 100).toInt()

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(HealthColors.Primary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = SportIcons.WalkingIcon,
                        contentDescription = null,
                        tint = HealthColors.Primary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${dailySteps.stepCount}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = str("adım", "steps"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${dailySteps.distanceKm} km",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HealthColors.Primary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Text(
                            text = strFmt("~{0} dk hareket", "~{0} min active", dailySteps.durationMinutes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (dailySteps.netCaloriesBurned > 0) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "${dailySteps.netCaloriesBurned} kcal",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Target Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strFmt("Hedef {0} adım", "Goal {0} steps", dailySteps.stepTarget),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Text(
                        text = strFmt("%{0}", "{0}%", percentage),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.Primary
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = HealthColors.Primary,
                    trackColor = if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WorkoutTelemetrySection(
    analysis: String?,
    durationMinutes: Int
) {
    val trimmedAnalysis = analysis?.trim().orEmpty()
    val isStructuredTelemetry = trimmedAnalysis.isNotEmpty() && (
        trimmedAnalysis.contains("•") || trimmedAnalysis.startsWith("⌚")
    )
    val telemetryTokens = if (isStructuredTelemetry) {
        trimmedAnalysis.split("•").map { it.trim() }.filter { it.isNotEmpty() }
    } else {
        emptyList()
    }

    if (trimmedAnalysis.isNotEmpty() && !isStructuredTelemetry) {
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = trimmedAnalysis,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
    }

    if (telemetryTokens.isNotEmpty() || durationMinutes > 0) {
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (durationMinutes > 0) {
                WorkoutTelemetryBadge(
                    text = strFmt("⏱️ {0} dk", "⏱️ {0} min", durationMinutes),
                    tint = Color(0xFFF59E0B)
                )
            }
            val fallbackTint = MaterialTheme.colorScheme.onSurfaceVariant
            telemetryTokens.forEach { token ->
                val (badgeText, badgeTint) = classifyTelemetryBadge(token, fallbackTint)
                WorkoutTelemetryBadge(text = badgeText, tint = badgeTint)
            }
        }
    }
}

private fun classifyTelemetryBadge(token: String, defaultColor: Color): Pair<String, Color> {
    val lower = token.lowercase()
    return when {
        lower.contains("bpm") || lower.contains("❤️") || lower.contains("ort.") || lower.contains("avg") || lower.contains("kalp") || lower.contains("heart") -> {
            val label = if (token.startsWith("❤️")) token else "❤️ $token"
            label to Color(0xFFEF4444)
        }
        lower.contains("km") || lower.endsWith(" m") || lower.contains("metre") || lower.contains("meter") || lower.contains("📍") -> {
            val label = if (token.startsWith("📍")) token else "📍 $token"
            label to Color(0xFF3B82F6)
        }
        lower.contains("adım") || lower.contains("adim") || lower.contains("step") || lower.contains("👟") -> {
            val label = if (token.startsWith("👟")) token else "👟 $token"
            label to HealthColors.Primary
        }
        token.startsWith("⌚") || lower.contains("watch") || lower.contains("health") || lower.contains("garmin") || lower.contains("huawei") || lower.contains("fitbit") || lower.contains("samsung") -> {
            val label = if (token.startsWith("⌚")) token else "⌚ $token"
            label to Color(0xFF8B5CF6)
        }
        else -> token to defaultColor
    }
}

@Composable
private fun WorkoutTelemetryBadge(
    text: String,
    tint: Color
) {
    Surface(
        color = tint.copy(alpha = 0.12f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.30f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            fontWeight = FontWeight.SemiBold,
            color = tint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun WorkoutProgramBannerCard(
    program: WorkoutProgram?,
    selectedDate: String,
    userWeightKg: Double,
    pendingSharedProgramsCount: Int = 0,
    onOpenPlanner: () -> Unit
) {
    val language = appLang()
    val isDark = LocalIsDarkTheme.current
    val dayIndex = remember(selectedDate) {
        runCatching { LocalDate.parse(selectedDate).dayOfWeek.ordinal }.getOrDefault(0)
    }
    val currentWeek = program?.weekFor(program.activeWeekNumber)
    val scheduledDay = program?.dayFor(program.activeWeekNumber, dayIndex)
    val estCalories = scheduledDay?.estimatedCalories(userWeightKg) ?: 0
    val estMinutes = scheduledDay?.estimatedDurationMinutes() ?: 0
    val alreadyLogged = scheduledDay?.loggedDatesIso?.contains(selectedDate) == true
    val completedDays = currentWeek?.days?.count { !it.isRestDay && it.loggedDatesIso.isNotEmpty() } ?: 0
    val totalActiveDays = currentWeek?.days?.count { !it.isRestDay } ?: 0
    val emerald = Color(0xFF10B981)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenPlanner),
        shape = RoundedCornerShape(22.dp),
        borderGradient = listOf(
            (if (alreadyLogged) emerald else HealthColors.Primary).copy(alpha = if (isDark) 0.45f else 0.35f),
            Color.White.copy(alpha = if (isDark) 0.06f else 0.25f)
        ),
        borderWidth = 1.dp,
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            (if (alreadyLogged) emerald else HealthColors.Primary).copy(alpha = if (isDark) 0.14f else 0.07f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.linearGradient(
                                    if (alreadyLogged) listOf(emerald, Color(0xFF34D399))
                                    else HealthColors.currentAccent.gradient
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (alreadyLogged) Icons.Default.Check else Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (program == null) {
                                    str("Spor Programı Stüdyosu", "Workout Program Studio")
                                } else {
                                    scheduledDay?.displayTitle(
                                        dayMuscleFocus = program.inventory.dayMuscleFocus[dayIndex],
                                        language = language
                                    ) ?: program.name
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (program == null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = HealthColors.Primary.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = str("10 Hazır", "10 Ready"),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = HealthColors.Primary,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (totalActiveDays > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = (if (completedDays >= totalActiveDays) emerald else HealthColors.Primary).copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "$completedDays/$totalActiveDays",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (completedDays >= totalActiveDays) emerald else HealthColors.Primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = when {
                                program == null -> str(
                                    "Hazır program seç (PPL, Evde, Dambıl) veya 1 tıkla kendi planını kur",
                                    "Pick a ready-made plan (PPL, Home, Dumbbell) or build your own in 1 tap"
                                )
                                scheduledDay == null || scheduledDay.isRestDay -> str(
                                    "Bugün aktif dinlenme günü • Programını incele",
                                    "Active recovery day • View your weekly plan"
                                )
                                alreadyLogged -> str(
                                    "Bugünkü antrenman tamamlandı ve kaydedildi ✓",
                                    "Today's workout completed & logged ✓"
                                )
                                else -> strFmt("{0} hareket • ~{1} dk • ~{2} kcal", "{0} exercises • ~{1} min • ~{2} kcal", scheduledDay.exercises.size, estMinutes, estCalories)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (alreadyLogged) emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (alreadyLogged) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .background(Brush.horizontalGradient(HealthColors.currentAccent.gradient))
                        .bounceClick()
                        .clickable(onClick = onOpenPlanner)
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (program == null) str("Keşfet", "Explore") else str("Programı Aç", "Open Plan"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            if (pendingSharedProgramsCount > 0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = emerald.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, emerald.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strFmt("📩 {0} arkadaşın sana haftalık program paylaştı!", "📩 {0} friend(s) shared a weekly program with you!", pendingSharedProgramsCount),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = emerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = str("İncele →", "View →"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald
                        )
                    }
                }
            }
        }
    }
}
