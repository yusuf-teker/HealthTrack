package com.yusufteker.healthtrack.feature.weight.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.yusufteker.healthtrack.core.model.HealthPlatformStatus
import com.yusufteker.healthtrack.core.model.WeightChartMetric
import com.yusufteker.healthtrack.core.model.WeightEntry
import androidx.compose.runtime.collectAsState
import com.yusufteker.healthtrack.core.utils.BodyCompositionCalculator
import com.yusufteker.healthtrack.core.utils.formatDisplayDateTr
import com.yusufteker.healthtrack.core.utils.rememberBleScaleBridge
import com.yusufteker.healthtrack.core.utils.rememberDeviceHealthBridge
import com.yusufteker.healthtrack.core.utils.toLocaleDoubleOrNull
import kotlin.math.abs
import kotlin.math.roundToInt
import com.yusufteker.healthtrack.feature.weight.presentation.components.BleScaleMeasureSheet
import com.yusufteker.healthtrack.feature.weight.presentation.components.BodyCompositionDetailsCard
import com.yusufteker.healthtrack.feature.weight.presentation.components.EditTargetWeightDialog
import com.yusufteker.healthtrack.feature.weight.presentation.components.WeightLineChart
import com.yusufteker.healthtrack.app.WeightDashboardSection
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.DeviceConnectHintCard
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.HealthToastHost
import com.yusufteker.healthtrack.ui.components.LocalSpotlightController
import com.yusufteker.healthtrack.ui.components.SpotlightInlineGuideBubble
import com.yusufteker.healthtrack.ui.components.SpotlightTargetId
import com.yusufteker.healthtrack.ui.components.ToastType
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.rememberKeyboardDismisser
import com.yusufteker.healthtrack.ui.components.spotlightTarget
import io.github.aakira.napier.Napier

@Composable
fun WeightScreen(
    state: WeightState,
    onIntent: (WeightIntent) -> Unit,
    onOpenDeviceSettings: () -> Unit = {},
    onOpenBody: () -> Unit = {},
    sectionOrder: List<WeightDashboardSection> = WeightDashboardSection.entries,
    hiddenSections: Set<WeightDashboardSection> = emptySet(),
    modifier: Modifier = Modifier
) {
    val deviceHealthBridge = rememberDeviceHealthBridge()
    val bleScaleBridge = rememberBleScaleBridge()
    var entryPendingDelete by remember { mutableStateOf<WeightEntry?>(null) }

    // Auto-sync smart scale & weight silently on screen entry if permissions are already authorized
    LaunchedEffect(Unit) {
        deviceHealthBridge.syncSilentlyIfAuthorized(days = 30) { result ->
            onIntent(WeightIntent.OnScaleSnapshotReceived(result = result, isSilent = true))
        }
    }

    if (state.isBleScaleSheetOpen) {
        BleScaleMeasureSheet(
            bleScaleBridge = bleScaleBridge,
            userHeightCm = state.userHeightCm,
            userAge = state.userAge,
            userIsMale = state.userIsMale,
            onSaveReading = { reading -> onIntent(WeightIntent.OnSaveBleScaleReading(reading)) },
            onDismiss = { onIntent(WeightIntent.OnSetBleScaleSheetOpen(false)) }
        )
    }

    LaunchedEffect(state.isEditingTarget) {
        if (state.isEditingTarget) Napier.d("SCREEN: EditTargetWeightDialog açıldı")
    }

    if (state.isEditingTarget) {
        EditTargetWeightDialog(
            currentTargetWeight = state.targetWeightKg,
            onDismiss = { onIntent(WeightIntent.OnSetEditingTarget(false)) },
            onSaveTargetWeight = { newTarget ->
                onIntent(WeightIntent.OnSaveTargetWeight(newTarget))
            }
        )
    }

    if (state.isAddDialogOpen) {
        AddWeightDialog(
            state = state,
            onIntent = onIntent,
            onDismiss = { onIntent(WeightIntent.OnSetAddDialogOpen(false)) }
        )
    }

    if (state.isReminderDialogOpen) {
        com.yusufteker.healthtrack.feature.weight.presentation.components.WeightReminderDialog(
            currentFrequency = state.reminderFrequency,
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            onDismiss = { onIntent(WeightIntent.OnSetReminderDialogOpen(false)) },
            onSave = { freq, hour, minute ->
                onIntent(WeightIntent.OnReminderSettingsChanged(freq, hour, minute))
            }
        )
    }

    entryPendingDelete?.let { entry ->
        val formattedDate = formatDisplayDateTr(entry.date, appLang())
        AlertDialog(
            onDismissRequest = { entryPendingDelete = null },
            title = {
                Text(
                    text = str("Kilo Kaydını Sil?", "Delete Weight Entry?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strFmt("{0} tarihli {1} kg kaydını silmek istediğinize emin misiniz?", "Are you sure you want to delete the {1} kg entry from {0}?", formattedDate, entry.weightKg)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onIntent(WeightIntent.OnDeleteWeight(entry.id))
                        entryPendingDelete = null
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
                TextButton(onClick = { entryPendingDelete = null }) {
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            var isHistoryExpanded by remember { mutableStateOf(false) }

            // ── "Vücudum" Live Biometry Entry Card ──
            GlassCard(
                onClick = onOpenBody,
                shape = RoundedCornerShape(18.dp),
                borderGradient = listOf(
                    HealthColors.PrimaryGlow.copy(alpha = 0.45f),
                    HealthColors.Primary.copy(alpha = 0.12f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(HealthColors.Primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessibilityNew,
                                contentDescription = null,
                                tint = HealthColors.PrimaryGlow,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = str("Vücudum • Canlı Simülasyon", "My Body • Live Simulation"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = str(
                                    "Kilo, yağ & kas oranına göre vücut hatları ve su ihtiyacı",
                                    "Body contours & hydration needs by weight, fat & muscle"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = str("Aç", "Open"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.PrimaryGlow,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = state.showScaleConnectTip,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                DeviceConnectHintCard(
                    icon = if (bleScaleBridge.isSupported) Icons.Default.Bluetooth else Icons.Default.MonitorWeight,
                    accentColor = HealthColors.Primary,
                    title = str("Otomatik Tartıl & Eşitle", "Auto Weigh-In & Sync"),
                    description = str(
                        "Bluetooth izni vererek Xiaomi tartında tartılırken kilonu otomatik çekebilir veya Profil → Cihazlar'dan akıllı tartını bağlayabilirsin.",
                        "Grant Bluetooth permission to auto-read your weight on Mi Scale, or connect your smart scale in Profile → Devices."
                    ),
                    actionLabel = if (bleScaleBridge.isSupported) {
                        str("Bluetooth ile Tartıl", "Weigh via Bluetooth")
                    } else {
                        str("Tartı Bağla", "Connect Scale")
                    },
                    onActionClick = {
                        if (bleScaleBridge.isSupported) {
                            onIntent(WeightIntent.OnSetBleScaleSheetOpen(true))
                        } else {
                            onOpenDeviceSettings()
                        }
                    },
                    onDismissForever = { onIntent(WeightIntent.OnDismissScaleConnectTip) }
                )
            }

            sectionOrder.filterNot { it in hiddenSections }.forEach { section ->
                when (section) {
                    WeightDashboardSection.BIOMASS_HERO -> {
                        // ── Current Bio-Mass Hero Card with Quick Actions ──
                        CurrentBioMassHeroCard(
                            state = state,
                            showBleScale = bleScaleBridge.isSupported,
                            onEditTarget = { onIntent(WeightIntent.OnSetEditingTarget(true)) },
                            onOpenAddWeight = { onIntent(WeightIntent.OnSetAddDialogOpen(true)) },
                            onOpenBleScale = { onIntent(WeightIntent.OnSetBleScaleSheetOpen(true)) },
                            onSelectMetric = { onIntent(WeightIntent.OnMetricSelected(it)) },
                            onOpenReminder = { onIntent(WeightIntent.OnSetReminderDialogOpen(true)) }
                        )
                    }

                    WeightDashboardSection.BODY_COMPOSITION -> {
                        // ── Full Body Composition Analytics Card (BMI, Body Score, Body Age, Water, Visceral Fat, BMR, Bone, Protein) ──
                        state.bodyCompositionReport?.let { report ->
                            BodyCompositionDetailsCard(report = report)
                        }
                    }

                    WeightDashboardSection.WEIGHT_CHART -> {
                        // ── Interactive Telemetry Line Chart ──
                        WeightLineChart(
                            entries = state.filteredEntries,
                            targetWeightKg = state.targetWeightKg,
                            selectedPeriod = state.selectedPeriod,
                            onPeriodSelect = { onIntent(WeightIntent.OnPeriodSelected(it)) },
                            selectedMetric = state.selectedMetric,
                            onMetricSelect = { onIntent(WeightIntent.OnMetricSelected(it)) },
                            modifier = Modifier.spotlightTarget(SpotlightTargetId.WEIGHT_CHART_CARD)
                        )
                    }

                    WeightDashboardSection.WEIGHT_HISTORY -> {
                        // ── Collapsible History Section ──

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isHistoryExpanded = !isHistoryExpanded }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = str("Kilo Geçmişi", "Weight History"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = strFmt("{0} Kayıt", "{0} Entries", state.entries.size),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (!isHistoryExpanded && state.entries.isNotEmpty()) {
                                val latest = state.entries.last()
                                Text(
                                    text = strFmt("Son ölçüm: {0} kg • {1}", "Latest: {0} kg • {1}", latest.weightKg, formatDisplayDateTr(latest.date, appLang())),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isHistoryExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isHistoryExpanded) str("Daralt", "Collapse") else str("Genişlet", "Expand"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(
                        visible = isHistoryExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f))
                            if (state.entries.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 20.dp, horizontal = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = str("Henüz tartım kaydı bulunmuyor.", "No weigh-in entries yet."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(
                                        onClick = { onIntent(WeightIntent.OnSetAddDialogOpen(true)) },
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.bounceClick()
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(str("İlk Kilonuzu Ekleyin", "Add Your First Weigh-in"), fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            } else {
                                state.entries.reversed().forEach { item ->
                                    LuxuryWeightHistoryItem(
                                        entry = item,
                                        onDelete = { entryPendingDelete = item }
                                    )
                                }
                            }
                        }
                    }
                }
            }
                    }
                }
            }

            Spacer(modifier = Modifier.height(104.dp))
        }

        // ── Floating Toast Notifications (Auto-dismissing) ──
        HealthToastHost(
            message = state.errorMessage,
            type = ToastType.ERROR,
            onDismiss = { onIntent(WeightIntent.OnDismissErrorMessage) }
        )
        HealthToastHost(
            message = state.infoMessage,
            type = ToastType.SUCCESS,
            onDismiss = { onIntent(WeightIntent.OnDismissInfoMessage) }
        )
    }
}

@Composable
private fun AddWeightDialog(
    state: WeightState,
    onIntent: (WeightIntent) -> Unit,
    onDismiss: () -> Unit
) {
    var showExtraFields by remember { mutableStateOf(false) }
    var weightInput by remember { mutableStateOf(state.inputWeight) }
    var bodyFatInput by remember { mutableStateOf(state.inputBodyFat) }
    var muscleInput by remember { mutableStateOf(state.inputMuscleValue) }
    var dateInput by remember { mutableStateOf(state.inputDate) }
    var noteInput by remember { mutableStateOf(state.inputNote) }
    LaunchedEffect(state.inputWeight) {
        if (weightInput != state.inputWeight) weightInput = state.inputWeight
    }
    LaunchedEffect(state.inputBodyFat) {
        if (bodyFatInput != state.inputBodyFat) bodyFatInput = state.inputBodyFat
    }
    LaunchedEffect(state.inputMuscleValue) {
        if (muscleInput != state.inputMuscleValue) muscleInput = state.inputMuscleValue
    }
    LaunchedEffect(state.inputDate) {
        if (dateInput != state.inputDate) dateInput = state.inputDate
    }
    LaunchedEffect(state.inputNote) {
        if (noteInput != state.inputNote) noteInput = state.inputNote
    }
    val isDark = LocalIsDarkTheme.current
    val scrollState = rememberScrollState()
    val dismissKeyboard = rememberKeyboardDismisser()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp)
                .imePadding()
                .clearFocusOnTap(),
            shape = RoundedCornerShape(26.dp),
            color = if (isDark) HealthColors.SurfaceContainer else Color.White,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
            tonalElevation = 8.dp,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(HealthColors.Primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonitorWeight,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = str("Kilo Kaydet", "Log Weight"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = str("Günlük tartım verinizi girin", "Enter your daily weigh-in"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp).bounceClick()
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = str("Kapat", "Close"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                // Input Field
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = {
                        weightInput = it
                        onIntent(WeightIntent.OnInputWeightChanged(it))
                    },
                    label = { Text(str("Kilo (kg)", "Weight (kg)")) },
                    placeholder = { Text(str("Örn: 74.5", "e.g. 74.5")) },
                    isError = state.errorMessage != null,
                    supportingText = state.errorMessage?.let { err -> { Text(err) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        // Klavyeden "Bitti" -> geçerli kilo girildiyse direkt kaydet
                        dismissKeyboard()
                        if (weightInput.toLocaleDoubleOrNull() != null) {
                            onIntent(WeightIntent.OnSaveWeightClicked)
                        }
                    }),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                val parsedInputWeight = remember(weightInput) {
                    weightInput.toLocaleDoubleOrNull()
                }
                val decimalTypoFix = remember(parsedInputWeight) {
                    parsedInputWeight?.takeIf { it in 250.0..1500.0 }?.let { raw ->
                        val tenths = raw.roundToInt()
                        val corrected = tenths / 10.0
                        if (corrected in 25.0..150.0) {
                            "${tenths / 10}.${tenths % 10}"
                        } else {
                            null
                        }
                    }
                }
                val jumpDeltaTenths = remember(parsedInputWeight, state.currentWeightKg) {
                    val current = state.currentWeightKg
                    if (parsedInputWeight != null && current != null && parsedInputWeight in 25.0..250.0) {
                        val delta = abs(parsedInputWeight - current)
                        if (delta >= 15.0) (delta * 10.0).roundToInt() else null
                    } else {
                        null
                    }
                }

                AnimatedVisibility(
                    visible = decimalTypoFix != null,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    decimalTypoFix?.let { suggestedText ->
                        Surface(
                            color = HealthColors.Primary.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    weightInput = suggestedText
                                    onIntent(WeightIntent.OnInputWeightChanged(suggestedText))
                                }
                        ) {
                            Text(
                                text = strFmt("💡 {0} kg mı demek istediniz? Düzeltmek için dokunun", "💡 Did you mean {0} kg? Tap to fix", suggestedText),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = HealthColors.Primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = decimalTypoFix == null && jumpDeltaTenths != null,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    jumpDeltaTenths?.let { deltaTenths ->
                        val formattedDelta = "${deltaTenths / 10}.${deltaTenths % 10}"
                        val warningColor = MaterialTheme.colorScheme.tertiary
                        Surface(
                            color = warningColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, warningColor.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strFmt("⚠️ Son ölçümünüzden {0} kg farklı görünüyor, doğru mu?", "⚠️ Differs by {0} kg from your last entry — is this correct?", formattedDelta),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = warningColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Optional Body Composition Inputs (Body Fat % & Muscle % / kg)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = bodyFatInput,
                        onValueChange = {
                            bodyFatInput = it
                            onIntent(WeightIntent.OnInputBodyFatChanged(it))
                        },
                        label = { Text(str("Yağ (%)", "Body Fat (%)"), fontSize = 12.sp) },
                        placeholder = { Text("16.5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = muscleInput,
                        onValueChange = {
                            muscleInput = it
                            onIntent(WeightIntent.OnInputMuscleValueChanged(it))
                        },
                        label = {
                            Text(
                                if (state.inputMuscleIsPercent) str("Kas (%)", "Muscle (%)") else str("Kas (kg)", "Muscle (kg)"),
                                fontSize = 12.sp
                            )
                        },
                        placeholder = { Text(if (state.inputMuscleIsPercent) "77.0" else "57.5") },
                        trailingIcon = {
                            Surface(
                                onClick = { onIntent(WeightIntent.OnToggleInputMuscleUnit) },
                                shape = RoundedCornerShape(8.dp),
                                color = HealthColors.NutrientProtein.copy(alpha = 0.16f),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = if (state.inputMuscleIsPercent) "%" else "kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.NutrientProtein,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                        modifier = Modifier.weight(1.25f),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                }

                // Optional Date and Note toggle
                Surface(
                    onClick = { showExtraFields = !showExtraFields },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth().bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strFmt("📅 Tarih: {0}", "📅 Date: {0}", dateInput),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (showExtraFields) str("Gizle", "Hide") else str("Tarih / Not Değiştir", "Edit Date / Note"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = HealthColors.Primary
                        )
                    }
                }

                AnimatedVisibility(visible = showExtraFields) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = dateInput,
                            onValueChange = {
                                dateInput = it
                                onIntent(WeightIntent.OnInputDateChanged(it))
                            },
                            label = { Text(str("Tarih (GG.AA.YYYY)", "Date (DD.MM.YYYY)")) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = {
                                noteInput = it
                                onIntent(WeightIntent.OnInputNoteChanged(it))
                            },
                            label = { Text(str("Not (Opsiyonel)", "Note (Optional)")) },
                            placeholder = { Text(str("Aç karna, antrenman sonrası...", "Fasted morning, post-workout...")) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { dismissKeyboard() }),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                if (LocalSpotlightController.current?.activeTargetId == SpotlightTargetId.WEIGHT_ADD_BUTTON) {
                    SpotlightInlineGuideBubble(
                        badge = str("TARTI KAYDI", "WEIGH-IN"),
                        title = str("Kiloyu Kaydet", "Save Weight"),
                        description = str(
                            "Şimdi 'Kaydet'e dokun ve kilo grafiğinin güncellenişini izle!",
                            "Tap 'Save' below to see your weight trend chart update!"
                        ),
                        pointingDown = true
                    )
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(str("Vazgeç", "Cancel"))
                    }

                    Button(
                        onClick = {
                            dismissKeyboard()
                            onIntent(WeightIntent.OnSaveWeightClicked)
                        },
                        modifier = Modifier.weight(1.3f).height(48.dp).bounceClick(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthColors.Primary,
                            contentColor = HealthColors.OnPrimary
                        )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(str("Kaydet", "Save"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Stitch Current Bio-Mass Hero Card with Goal Progress Track & Quick Actions.
 */
@Composable
private fun CurrentBioMassHeroCard(
    state: WeightState,
    showBleScale: Boolean,
    onEditTarget: () -> Unit,
    onOpenAddWeight: () -> Unit,
    onOpenBleScale: () -> Unit,
    onSelectMetric: (WeightChartMetric) -> Unit,
    onOpenReminder: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val current = state.currentWeightKg
    val initial = state.initialWeightKg
    val target = state.targetWeightKg

    // Calculate goal progress percentage
    val progress = if (initial != null && current != null && initial != target) {
        val totalDelta = initial - target
        val currentDelta = initial - current
        (currentDelta / totalDelta).coerceIn(0.0, 1.0).toFloat()
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800)
    )
    val percentage = (progress * 100).toInt()

    val change = state.weightChangeKg
    val changeRounded = if (change != null) ((change * 10).toInt() / 10.0) else null

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Title & Trend Badge & Reminder Pill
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
                        imageVector = Icons.Default.MonitorWeight,
                        contentDescription = null,
                        tint = HealthColors.Primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = str("Vücut Ağırlığı", "Body Weight"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Reminder Pill
                    val isReminderOff = state.reminderFrequency == com.yusufteker.healthtrack.core.model.WeightReminderFrequency.OFF

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isReminderOff) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else HealthColors.Primary.copy(alpha = 0.15f),
                        border = BorderStroke(
                            1.dp,
                            if (isReminderOff) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f) else HealthColors.Primary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onOpenReminder() }
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = str("Tartı Hatırlatıcısı", "Weigh-in Reminder"),
                                tint = if (isReminderOff) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                } else {
                                    HealthColors.Primary
                                },
                                modifier = Modifier.size(13.dp)
                            )
                            if (!isReminderOff) {
                                val timeFormatted = "${state.reminderHour.toString().padStart(2, '0')}:${state.reminderMinute.toString().padStart(2, '0')}"
                                Text(
                                    text = timeFormatted,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.Primary
                                )
                            }

                        }
                    }

                    if (changeRounded != null) {
                        val isLoss = changeRounded <= 0
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (isLoss) Color(0xFF4CAF50).copy(alpha = 0.15f) else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isLoss) Icons.Default.TrendingDown else Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = if (isLoss) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${if (changeRounded > 0) "+" else ""}$changeRounded kg",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLoss) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Big Metric Hero Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (current != null) "$current" else "–",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "kg",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Text(
                        text = str("Güncel Kilo", "Current Weight"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        onClick = onEditTarget,
                        shape = RoundedCornerShape(12.dp),
                        color = HealthColors.Primary.copy(alpha = 0.12f),
                        modifier = Modifier.bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strFmt("Hedef: {0} kg", "Goal: {0} kg", target),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = str("Hedefi Düzenle", "Edit Goal"),
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (percentage > 0) strFmt("%{0} tamamlandı", "{0}% completed", percentage) else str("Hedef belirlendi", "Goal set"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Segmented Goal Progress Track
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isDark) HealthColors.SurfaceContainerHighest.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(HealthColors.Primary, HealthColors.PrimaryContainer)
                                )
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = strFmt("Başlangıç: {0} kg", "Start: {0} kg", initial ?: "–"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Compact Body Composition Strip (shown when body fat or muscle readings exist)
            if (state.currentBodyFatPercent != null || state.currentMusclePercent != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isFatSelected = state.selectedMetric == WeightChartMetric.BODY_FAT
                    Surface(
                        onClick = { onSelectMetric(WeightChartMetric.BODY_FAT) },
                        shape = RoundedCornerShape(14.dp),
                        color = HealthColors.NutrientCarbs.copy(alpha = if (isFatSelected) 0.16f else 0.08f),
                        border = BorderStroke(
                            1.dp,
                            HealthColors.NutrientCarbs.copy(alpha = if (isFatSelected) 0.55f else 0.2f)
                        ),
                        modifier = Modifier.weight(1f).bounceClick()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = str("Vücut Yağ", "Body Fat"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.NutrientCarbs
                                )
                                state.bodyFatChangePercent?.let { fatDelta ->
                                    val isLoss = fatDelta <= 0.0
                                    val sign = if (fatDelta > 0) "+" else ""
                                    Text(
                                        text = "$sign$fatDelta%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLoss) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = state.currentBodyFatPercent?.let { "%$it" } ?: "–",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (current != null && state.currentBodyFatPercent != null) {
                                    val fatKg = BodyCompositionCalculator.round1(current * state.currentBodyFatPercent / 100.0)
                                    Text(
                                        text = "$fatKg kg",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 1.dp)
                                    )
                                }
                            }
                        }
                    }

                    val isMuscleSelected = state.selectedMetric == WeightChartMetric.MUSCLE
                    Surface(
                        onClick = { onSelectMetric(WeightChartMetric.MUSCLE) },
                        shape = RoundedCornerShape(14.dp),
                        color = HealthColors.NutrientProtein.copy(alpha = if (isMuscleSelected) 0.16f else 0.08f),
                        border = BorderStroke(
                            1.dp,
                            HealthColors.NutrientProtein.copy(alpha = if (isMuscleSelected) 0.55f else 0.2f)
                        ),
                        modifier = Modifier.weight(1f).bounceClick()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = str("Kas Oranı", "Muscle"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.NutrientProtein
                                )
                                state.musclePercentChange?.let { muscleDelta ->
                                    val isGain = muscleDelta >= 0.0
                                    val sign = if (muscleDelta > 0) "+" else ""
                                    Text(
                                        text = "$sign$muscleDelta%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isGain) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = state.currentMusclePercent?.let { "%$it" } ?: "–",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                state.currentMuscleMassKg?.let { muscleKg ->
                                    Text(
                                        text = "$muscleKg kg",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Compact Action Bar: [+ Kilo Ekle], [Tartıl (BLE)]
            Row(
                modifier = if (!showBleScale) {
                    Modifier.fillMaxWidth().spotlightTarget(SpotlightTargetId.WEIGHT_BLE_SCALE_BUTTON)
                } else {
                    Modifier.fillMaxWidth()
                },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenAddWeight,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .spotlightTarget(SpotlightTargetId.WEIGHT_ADD_BUTTON)
                        .bounceClick(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthColors.Primary,
                        contentColor = HealthColors.OnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(str("Kilo Ekle", "Add Weight"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                if (showBleScale) {
                    FilledTonalButton(
                        onClick = onOpenBleScale,
                        modifier = Modifier
                            .height(42.dp)
                            .spotlightTarget(SpotlightTargetId.WEIGHT_BLE_SCALE_BUTTON)
                            .bounceClick(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = HealthColors.Primary.copy(alpha = 0.14f),
                            contentColor = HealthColors.Primary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Default.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(str("Tartıl", "Scale"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LuxuryWeightHistoryItem(
    entry: WeightEntry,
    onDelete: () -> Unit
) {
    val cleanNote = remember(entry.note) {
        BodyCompositionCalculator.stripLegacyBodyCompFromNote(entry.note)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(HealthColors.Primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MonitorWeight,
                        contentDescription = null,
                        tint = HealthColors.Primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                val lang = appLang()
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = formatDisplayDateTr(entry.date, lang),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (entry.bodyFatPercent != null || entry.musclePercent != null || entry.muscleMassKg != null) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            entry.bodyFatPercent?.let { fat ->
                                Surface(
                                    color = HealthColors.NutrientCarbs.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${str("Yağ", "Fat")} %$fat",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.SemiBold,
                                        color = HealthColors.NutrientCarbs,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (entry.musclePercent != null || entry.muscleMassKg != null) {
                                val muscleText = when {
                                    entry.musclePercent != null && entry.muscleMassKg != null ->
                                        "${str("Kas", "Muscle")} %${entry.musclePercent} · ${entry.muscleMassKg} kg"
                                    entry.musclePercent != null ->
                                        "${str("Kas", "Muscle")} %${entry.musclePercent}"
                                    else ->
                                        "${str("Kas", "Muscle")} ${entry.muscleMassKg} kg"
                                }
                                Surface(
                                    color = HealthColors.NutrientProtein.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = muscleText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.SemiBold,
                                        color = HealthColors.NutrientProtein,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                    cleanNote?.let { n ->
                        Text(
                            text = n,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${entry.weightKg} kg",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp).bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = str("Sil", "Delete"),
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
