package com.yusufteker.healthtrack.feature.body.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.feature.body.presentation.BodyIntent
import com.yusufteker.healthtrack.feature.body.presentation.BodyMeasurementZone
import com.yusufteker.healthtrack.feature.body.presentation.BodyState
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import kotlin.math.roundToInt

/**
 * Collapsible Body Customization Accordions:
 * 1. Regional Body Measurements (cm) — with "Reset to Recommended" & "Save" actions.
 * 2. Daily Water & Protein Average — lets users who don't log every meal pick their own daily average.
 */
@Composable
fun BodyCustomizationAccordions(
    state: BodyState,
    onIntent: (BodyIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    var measurementsExpanded by remember { mutableStateOf(false) }
    var nutritionExpanded by remember { mutableStateOf(false) }
    var editingZone by remember { mutableStateOf<BodyMeasurementZone?>(null) }

    editingZone?.let { zone ->
        MeasurementInputDialog(
            zone = zone,
            currentCm = state.measurementValue(zone),
            onDismiss = { editingZone = null },
            onConfirm = { newCm ->
                onIntent(BodyIntent.OnMeasurementChanged(zone, newCm))
                editingZone = null
            }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ── Accordion 1: Regional Body Tape Measurements (cm) ────────────────
        GlassCard(
            shape = RoundedCornerShape(20.dp),
            borderGradient = listOf(
                HealthColors.PrimaryGlow.copy(alpha = if (isDark) 0.28f else 0.22f),
                HealthColors.NutrientFiber.copy(alpha = 0.08f)
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AccordionHeaderRow(
                    icon = Icons.Rounded.Straighten,
                    iconTint = HealthColors.PrimaryGlow,
                    title = str("Bölgesel Ölçümler (cm)", "Regional Measurements (cm)"),
                    subtitle = if (state.hasCustomMeasurements) {
                        str("Özel ölçüler aktif • açıp düzenleyebilirsin", "Custom measurements active • tap to edit")
                    } else {
                        str("Önerilen değerler kullanılıyor • isteğe bağlı", "Using recommended values • optional")
                    },
                    badgeText = if (state.hasCustomMeasurements) {
                        str("Özel", "Custom")
                    } else {
                        str("Önerilen", "Auto")
                    },
                    badgeColor = if (state.hasCustomMeasurements) HealthColors.NutrientFiber else HealthColors.PrimaryGlow,
                    expanded = measurementsExpanded,
                    onToggle = { measurementsExpanded = !measurementsExpanded }
                )

                AnimatedVisibility(
                    visible = measurementsExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f),
                            thickness = 0.7.dp
                        )

                        // Action Row: Reset to Recommended + Save
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AccordionActionPill(
                                icon = Icons.Rounded.RestartAlt,
                                label = str("Önerilene Sıfırla", "Reset to Recommended"),
                                color = HealthColors.NutrientCarbs,
                                enabled = state.hasCustomMeasurements || !state.isMeasurementsAtRecommended,
                                onClick = { onIntent(BodyIntent.OnResetMeasurementsToRecommended) }
                            )

                            if (state.hasUnsavedMeasurements) {
                                AccordionActionPill(
                                    icon = Icons.Rounded.Check,
                                    label = str("Kaydet", "Save"),
                                    color = HealthColors.NutrientFiber,
                                    enabled = true,
                                    onClick = { onIntent(BodyIntent.OnSaveMeasurements) }
                                )
                            }
                        }

                        val zoneColors = mapOf(
                            BodyMeasurementZone.CHEST to HealthColors.PrimaryGlow,
                            BodyMeasurementZone.WAIST to HealthColors.NutrientCarbs,
                            BodyMeasurementZone.HIP to HealthColors.NutrientProtein,
                            BodyMeasurementZone.ARM to Color(0xFF38BDF8),
                            BodyMeasurementZone.THIGH to HealthColors.NutrientFiber,
                            BodyMeasurementZone.CALF to Color(0xFFFB7185)
                        )

                        BodyMeasurementZone.entries.forEach { zone ->
                            val accent = zoneColors[zone] ?: HealthColors.PrimaryGlow
                            val currentVal = state.measurementValue(zone)
                            PrecisionMetricSlider(
                                label = str(zone.labelTr, zone.labelEn),
                                valueText = "${formatOneDecimal(currentVal)} cm",
                                value = currentVal,
                                valueRange = zone.minCm..zone.maxCm,
                                step = 0.5f,
                                accentColor = accent,
                                isHighlighted = state.activeMeasurementZone == zone,
                                editable = true,
                                onValueClick = {
                                    onIntent(BodyIntent.OnActiveZoneChanged(zone))
                                    editingZone = zone
                                },
                                onValueChange = { onIntent(BodyIntent.OnMeasurementChanged(zone, it)) }
                            )
                        }
                    }
                }
            }
        }

        // ── Accordion 2: Daily Water & Protein Average Override ──────────────
        GlassCard(
            shape = RoundedCornerShape(20.dp),
            borderGradient = listOf(
                Color(0xFF38BDF8).copy(alpha = if (isDark) 0.26f else 0.20f),
                HealthColors.NutrientProtein.copy(alpha = 0.08f)
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AccordionHeaderRow(
                    icon = Icons.Rounded.WaterDrop,
                    iconTint = Color(0xFF38BDF8),
                    title = str("Günlük Su & Protein Ortalaması", "Daily Water & Protein Average"),
                    subtitle = if (state.isUsingCustomNutritionAvg) {
                        str(
                            "Özel ortalama: ${formatOneDecimal(state.waterIntakeLiters)} L • ${state.proteinIntakeGrams.roundToInt()} g",
                            "Custom avg: ${formatOneDecimal(state.waterIntakeLiters)} L • ${state.proteinIntakeGrams.roundToInt()} g"
                        )
                    } else {
                        str(
                            "Uygulama kayıtlarından otomatik hesaplanır",
                            "Automatically calculated from app logs"
                        )
                    },
                    badgeText = if (state.isUsingCustomNutritionAvg) {
                        str("Ortalama", "Custom")
                    } else {
                        str("Otomatik", "Auto")
                    },
                    badgeColor = if (state.isUsingCustomNutritionAvg) Color(0xFF38BDF8) else HealthColors.NutrientFiber,
                    expanded = nutritionExpanded,
                    onToggle = { nutritionExpanded = !nutritionExpanded }
                )

                AnimatedVisibility(
                    visible = nutritionExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f),
                            thickness = 0.7.dp
                        )

                        Text(
                            text = str(
                                "Her öğününü veya su tüketimini uygulamaya girmiyorsan kendi günlük ortalama su ve protein değerlerini buradan seçebilirsin.",
                                "If you don't log every meal or water intake in the app, you can set your own daily average water and protein values here."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        PrecisionMetricSlider(
                            label = str("Günlük Ortalama Su", "Daily Average Water"),
                            valueText = "${formatOneDecimal(state.waterIntakeLiters)} / ${formatOneDecimal(state.targetWaterLiters)} L",
                            value = state.waterIntakeLiters,
                            valueRange = 0f..5.0f,
                            step = 0.1f,
                            accentColor = Color(0xFF38BDF8),
                            onValueChange = { onIntent(BodyIntent.OnWaterIntakeChanged(it)) }
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                            thickness = 0.7.dp
                        )

                        PrecisionMetricSlider(
                            label = str("Günlük Ortalama Protein", "Daily Average Protein"),
                            valueText = "${state.proteinIntakeGrams.roundToInt()} / ${state.targetProteinGrams.roundToInt()} g",
                            value = state.proteinIntakeGrams,
                            valueRange = 0f..260f,
                            step = 5f,
                            accentColor = HealthColors.NutrientProtein,
                            onValueChange = { onIntent(BodyIntent.OnProteinIntakeChanged(it)) }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AccordionActionPill(
                                icon = Icons.Rounded.RestartAlt,
                                label = str("Otomatiğe Dön", "Use Logged Data"),
                                color = HealthColors.NutrientCarbs,
                                enabled = state.isUsingCustomNutritionAvg,
                                onClick = { onIntent(BodyIntent.OnResetNutritionAvgToAuto) }
                            )

                            if (state.hasUnsavedNutritionAvg) {
                                AccordionActionPill(
                                    icon = Icons.Rounded.Check,
                                    label = str("Kaydet", "Save"),
                                    color = HealthColors.NutrientFiber,
                                    enabled = true,
                                    onClick = { onIntent(BodyIntent.OnSaveNutritionAvg) }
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
private fun AccordionHeaderRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = if (isDark) 0.16f else 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor.copy(alpha = if (isDark) 0.18f else 0.12f))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (expanded) str("Kapat", "Collapse") else str("Aç", "Expand"),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun AccordionActionPill(
    icon: ImageVector,
    label: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val effectiveColor = if (enabled) color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (enabled) color.copy(alpha = if (isDark) 0.20f else 0.13f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
            .border(
                width = 0.85.dp,
                color = if (enabled) color.copy(alpha = 0.55f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = effectiveColor,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = effectiveColor
        )
    }
}

@Composable
private fun MeasurementInputDialog(
    zone: BodyMeasurementZone,
    currentCm: Float,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit
) {
    var text by remember(zone, currentCm) { mutableStateOf(formatOneDecimal(currentCm)) }
    val parsed = text.replace(',', '.').toFloatOrNull()
    val isValid = parsed != null && parsed in zone.minCm..zone.maxCm

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        title = {
            Text(
                text = "${str(zone.labelTr, zone.labelEn)} ${str("Ölçüsü", "Measurement")}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = str(
                        "Aralık: ${zone.minCm.roundToInt()} – ${zone.maxCm.roundToInt()} cm",
                        "Range: ${zone.minCm.roundToInt()} – ${zone.maxCm.roundToInt()} cm"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { input ->
                        if (input.length <= 6 && input.all { it.isDigit() || it == '.' || it == ',' }) {
                            text = input
                        }
                    },
                    singleLine = true,
                    suffix = { Text("cm") },
                    isError = text.isNotEmpty() && !isValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = { parsed?.let(onConfirm) }
            ) {
                Text(str("Uygula", "Apply"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(str("İptal", "Cancel"))
            }
        }
    )
}

@Composable
private fun PrecisionMetricSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    accentColor: Color,
    isHighlighted: Boolean = false,
    editable: Boolean = false,
    onValueClick: (() -> Unit)? = null,
    onValueChange: (Float) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val clamped = value.coerceIn(valueRange.start, valueRange.endInclusive)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(if (isHighlighted) 8.dp else 7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isHighlighted) accentColor else MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = if (isHighlighted) 0.24f else if (isDark) 0.14f else 0.12f))
                    .then(
                        if (editable && onValueClick != null) {
                            Modifier
                                .border(0.75.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .clickable(onClick = onValueClick)
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                if (editable) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = accentColor.copy(alpha = 0.85f),
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StepMicroButton(
                icon = Icons.Rounded.Remove,
                contentDescription = str("Azalt", "Decrease"),
                accentColor = accentColor,
                onClick = { onValueChange((clamped - step).coerceIn(valueRange.start, valueRange.endInclusive)) }
            )

            Slider(
                value = clamped,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = accentColor.copy(alpha = if (isDark) 0.18f else 0.20f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
            )

            StepMicroButton(
                icon = Icons.Rounded.Add,
                contentDescription = str("Artır", "Increase"),
                accentColor = accentColor,
                onClick = { onValueChange((clamped + step).coerceIn(valueRange.start, valueRange.endInclusive)) }
            )
        }
    }
}

@Composable
private fun StepMicroButton(
    icon: ImageVector,
    contentDescription: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(
                if (isDark) Color.White.copy(alpha = 0.06f)
                else Color(0xFF0F172A).copy(alpha = 0.06f)
            )
            .border(
                width = 0.75.dp,
                color = accentColor.copy(alpha = 0.28f),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            modifier = Modifier.size(14.dp)
        )
    }
}
