package com.yusufteker.healthtrack.feature.analytics.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.AnalysisPeriodType
import com.yusufteker.healthtrack.core.model.HealthAiReport
import com.yusufteker.healthtrack.core.sync.AdaptiveTdeeResult
import com.yusufteker.healthtrack.core.sync.CalibrationConfidence
import com.yusufteker.healthtrack.core.sync.CorrelationCategory
import com.yusufteker.healthtrack.core.sync.CorrelationTone
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsCategory
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsIntent
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsState
import com.yusufteker.healthtrack.feature.analytics.presentation.InsightTone
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
private fun InlineCategoryHeader(
    category: AnalyticsCategory,
    onBack: () -> Unit
) {
    val lang = appLang()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(36.dp)
                .bounceClick()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = str("Geri", "Back"),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = category.localizedTitle(lang),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ── 1. Report Detail Category View ──

@Composable
internal fun ReportDetailCategoryView(
    state: AnalyticsState,
    showInlineCategoryHeader: Boolean,
    onBack: () -> Unit,
    onShareWhatsApp: (HealthAiReport) -> Unit
) {
    val scrollState = rememberScrollState()
    val isDark = LocalIsDarkTheme.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showInlineCategoryHeader) {
            InlineCategoryHeader(
                category = AnalyticsCategory.REPORT_DETAIL,
                onBack = onBack
            )
        }

        val report = state.currentReport
        if (report == null) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = str("Görüntülenecek Rapor Yok", "No Report Selected"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = str(
                            "Ana ekrandan seçili dönem için AI analizi oluşturabilir veya arşivden bir rapor seçebilirsiniz.",
                            "Generate an AI analysis from the hub or choose a saved report from the archive."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.bounceClick()
                    ) {
                        Text(str("Ana Ekrana Dön", "Back to Hub"))
                    }
                }
            }
            return@Column
        }

        val scoreProgress = (report.score / 100f).coerceIn(0f, 1f)
        val animatedScore by animateFloatAsState(
            targetValue = scoreProgress,
            animationSpec = tween(durationMillis = 700)
        )
        val scoreColor = when {
            report.score >= 80 -> HealthColors.Primary
            report.score >= 60 -> HealthColors.NutrientCarbs
            else -> MaterialTheme.colorScheme.tertiary
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            elevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier.size(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = if (isDark) {
                            HealthColors.SurfaceContainerHighest
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 8.dp.toPx()
                            val d = size.minDimension - stroke
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(stroke / 2, stroke / 2),
                                size = Size(d, d),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = scoreColor,
                                startAngle = -90f,
                                sweepAngle = animatedScore * 360f,
                                useCenter = false,
                                topLeft = Offset(stroke / 2, stroke / 2),
                                size = Size(d, d),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${report.score}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "/100",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (report.periodType == AnalysisPeriodType.DAILY) {
                                        str("GÜNLÜK RAPOR", "DAILY REPORT")
                                    } else {
                                        str("HAFTALIK RAPOR", "WEEKLY REPORT")
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (report.isAutoGenerated) {
                                Surface(
                                    color = WhatsAppGreen.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = str("OTOMATİK", "AUTO"),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = WhatsAppGreen
                                    )
                                }
                            }
                        }

                        Text(
                            text = report.headline,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = report.periodLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = report.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f))

                // Clean inline report telemetry snapshot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReportSnapshotItem(
                        label = str("Kalori", "Calories"),
                        value = "${report.avgCaloriesIntake}",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 2.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                    )
                    ReportSnapshotItem(
                        label = "Protein",
                        value = "${report.avgProteinG.roundToInt()}g",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 2.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                    )
                    ReportSnapshotItem(
                        label = str("Yakım", "Burned"),
                        value = "${report.totalCaloriesBurned}",
                        modifier = Modifier.weight(1f)
                    )
                    if (report.endWeightKg != null) {
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 2.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                        )
                        ReportSnapshotItem(
                            label = str("Kilo", "Weight"),
                            value = "${report.endWeightKg}kg",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (report.highlights.isNotEmpty()) {
            CalmEditorialSection(
                title = str("Güçlü Yönler & Başarılar", "Strengths & Achievements"),
                items = report.highlights,
                accentColor = HealthColors.Primary
            )
        }

        if (report.warnings.isNotEmpty()) {
            CalmEditorialSection(
                title = str("Dikkat Edilmesi Gerekenler", "Things to Watch"),
                items = report.warnings,
                accentColor = MaterialTheme.colorScheme.tertiary
            )
        }

        if (report.recommendations.isNotEmpty()) {
            CalmEditorialSection(
                title = str("AI Koç Eylem Planı", "AI Coach Action Plan"),
                items = report.recommendations,
                accentColor = HealthColors.NutrientProtein
            )
        }

        Button(
            onClick = { onShareWhatsApp(report) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .bounceClick(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = WhatsAppGreen,
                contentColor = Color.White
            )
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = str("Raporu WhatsApp ile Gönder", "Send Report via WhatsApp"),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ReportSnapshotItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun CalmEditorialSection(
    title: String,
    items: List<String>,
    accentColor: Color
) {
    Surface(
        color = accentColor.copy(alpha = 0.06f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }

            items.forEach { line ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = accentColor.copy(alpha = 0.85f)
                    )
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

// ── 2. Metabolism (TDEE) Category View ──

@Composable
internal fun MetabolismTdeeCategoryView(
    result: AdaptiveTdeeResult?,
    showInlineCategoryHeader: Boolean,
    onBack: () -> Unit,
    onApplyTarget: (Int) -> Unit
) {
    val lang = appLang()
    val scrollState = rememberScrollState()
    val accent = HealthColors.Primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showInlineCategoryHeader) {
            InlineCategoryHeader(
                category = AnalyticsCategory.METABOLISM_TDEE,
                onBack = onBack
            )
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            elevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoGraph,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = str("ADAPTİF METABOLİZMA", "ADAPTIVE METABOLISM"),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Text(
                                text = str("Gerçek Kalori Harcaması", "True Energy Expenditure"),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (result is AdaptiveTdeeResult.Calibrated) {
                        val isHigh = result.confidence == CalibrationConfidence.HIGH
                        val badgeColor = if (isHigh) Color(0xFF10B981) else Color(0xFFF59E0B)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = badgeColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (isHigh) {
                                    str("Yüksek Güven", "High Confidence")
                                } else {
                                    str("Orta Güven", "Medium Confidence")
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                when (result) {
                    null -> {
                        Text(
                            text = str(
                                "Beslenme ve tartı kayıtların oluştukça gerçek günlük enerji harcaman (TDEE) burada hesaplanır.",
                                "As your food and weight logs accumulate, your true daily energy expenditure (TDEE) will be calculated here."
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    is AdaptiveTdeeResult.InsufficientData -> {
                        Text(
                            text = str(
                                "Son 3 haftadaki kalori alımın ile kilo değişimini eşleştirerek gerçek metabolizma hızını hesaplamak için biraz daha veri gerekiyor:",
                                "A bit more data is needed to match your calorie intake against scale trend and calibrate your true TDEE:"
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        TdeeProgressRow(
                            title = str("Yemek Kayıtlı Gün", "Logged Food Days"),
                            valueLabel = "${result.loggedFoodDays} / ${result.minFoodDays}",
                            progress = (result.loggedFoodDays.toFloat() / result.minFoodDays.coerceAtLeast(1)).coerceIn(0f, 1f),
                            accent = accent
                        )

                        TdeeProgressRow(
                            title = str("Tartı & Zaman Aralığı", "Weigh-ins & Time Span"),
                            valueLabel = "${result.weighInCount} / 2 · ${result.weightSpanDays}/${result.minWeightSpanDays}g",
                            progress = (result.weightSpanDays.toFloat() / result.minWeightSpanDays.coerceAtLeast(1)).coerceIn(0f, 1f),
                            accent = Color(0xFF38BDF8)
                        )
                    }

                    is AdaptiveTdeeResult.Calibrated -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CalmMetricColumn(
                                label = str("Gerçek TDEE", "True TDEE"),
                                value = "~${result.estimatedTrueTdee}",
                                unit = "kcal/gün",
                                accent = accent,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                            )
                            CalmMetricColumn(
                                label = str("Kilo Trendi", "Scale Trend"),
                                value = "${if (result.weeklyWeightChangeKg > 0) "+" else ""}${result.weeklyWeightChangeKg}",
                                unit = str("kg / hafta", "kg / week"),
                                accent = Color(0xFF38BDF8),
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                            )
                            CalmMetricColumn(
                                label = str("Önerilen", "Recommended"),
                                value = "${result.recommendedTargetCalories}",
                                unit = str("Mevcut: ${result.currentTargetCalories}", "Now: ${result.currentTargetCalories}"),
                                accent = Color(0xFF10B981),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f))

                        Text(
                            text = result.localizedExplanation(lang),
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (abs(result.deltaFromCurrentTarget) >= 50) {
                            Button(
                                onClick = { onApplyTarget(result.recommendedTargetCalories) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .bounceClick()
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = str(
                                        "Hedefi ${result.recommendedTargetCalories} kcal Olarak Güncelle",
                                        "Calibrate Target to ${result.recommendedTargetCalories} kcal"
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF10B981).copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = str(
                                            "Hedefin gerçek metabolizmanla tam uyumlu",
                                            "Your target is already aligned with your true metabolism"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF10B981)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TdeeProgressRow(
    title: String,
    valueLabel: String,
    progress: Float,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = accent.copy(alpha = 0.16f)
            )
        }
    }
}

@Composable
private fun CalmMetricColumn(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            ),
            color = accent,
            maxLines = 1
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ── 3. Discoveries Category View ──

@Composable
internal fun DiscoveriesCategoryView(
    state: AnalyticsState,
    showInlineCategoryHeader: Boolean,
    onBack: () -> Unit
) {
    val lang = appLang()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showInlineCategoryHeader) {
            InlineCategoryHeader(
                category = AnalyticsCategory.DISCOVERIES,
                onBack = onBack
            )
        }

        // Section 1: Instant Period Insights
        if (state.deterministicInsights.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = str("Anlık Dönem İçgörüleri", "Instant Period Insights"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                state.deterministicInsights.forEach { insight ->
                    val toneColor = when (insight.tone) {
                        InsightTone.POSITIVE -> Color(0xFF10B981)
                        InsightTone.INFO -> Color(0xFF38BDF8)
                        InsightTone.ATTENTION -> Color(0xFFF59E0B)
                    }
                    val toneIcon = when (insight.tone) {
                        InsightTone.POSITIVE -> Icons.Rounded.CheckCircle
                        InsightTone.INFO -> Icons.Rounded.Info
                        InsightTone.ATTENTION -> Icons.Rounded.WarningAmber
                    }

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        elevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(toneColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = toneIcon,
                                    contentDescription = null,
                                    tint = toneColor,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = insight.localizedTitle(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = insight.localizedDetail(lang),
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Cross-Domain Correlations
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Hub,
                    contentDescription = null,
                    tint = Color(0xFF8B5CF6),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = str("Çapraz Veri Korelasyonları", "Cross-Domain Correlations"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (state.crossDomainCorrelations.isEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = 3.dp
                ) {
                    Text(
                        text = str(
                            "Uyku, spor, su ve beslenme kayıtların biriktikçe aralarındaki gizli örüntüler (ör. az uykuda artan kalori veya spor günlerinde protein disiplini) burada otomatik keşfedilir.",
                            "As your sleep, workout, water, and meal logs grow, hidden cross-domain patterns (e.g. short-sleep calorie surges or workout-day protein shifts) unlock automatically here."
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                state.crossDomainCorrelations.forEach { corr ->
                    val toneColor = when (corr.tone) {
                        CorrelationTone.POSITIVE -> Color(0xFF10B981)
                        CorrelationTone.INFO -> Color(0xFF38BDF8)
                        CorrelationTone.ATTENTION -> Color(0xFFF59E0B)
                    }
                    val catIcon = when (corr.category) {
                        CorrelationCategory.SLEEP_NUTRITION -> Icons.Rounded.Bedtime
                        CorrelationCategory.WORKOUT_PROTEIN -> Icons.Rounded.FitnessCenter
                        CorrelationCategory.HYDRATION_ADHERENCE -> Icons.Rounded.WaterDrop
                        CorrelationCategory.CARB_SCALE_SHIFT -> Icons.Rounded.MonitorWeight
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = toneColor.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, toneColor.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(toneColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = catIcon,
                                    contentDescription = null,
                                    tint = toneColor,
                                    modifier = Modifier.size(17.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = corr.localizedTitle(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = toneColor.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = corr.badgeMetric,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = toneColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = corr.localizedDetail(lang),
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ── 4. Report Archive Category View ──

private enum class ArchiveFilter { ALL, WEEKLY, DAILY }

@Composable
internal fun ReportArchiveCategoryView(
    state: AnalyticsState,
    showInlineCategoryHeader: Boolean,
    onBack: () -> Unit,
    onSelectReport: (HealthAiReport) -> Unit,
    onShareWhatsApp: (HealthAiReport) -> Unit,
    onDeleteReport: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    var filter by remember { mutableStateOf(ArchiveFilter.ALL) }
    var reportPendingDelete by remember { mutableStateOf<HealthAiReport?>(null) }

    reportPendingDelete?.let { report ->
        AlertDialog(
            onDismissRequest = { reportPendingDelete = null },
            title = {
                Text(
                    text = str("Raporu Sil?", "Delete Report?"),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = str(
                        "Bu ${if (report.periodType == AnalysisPeriodType.WEEKLY) "haftalık" else "günlük"} AI sağlık raporunu arşivden silmek istediğinize emin misiniz?",
                        "Are you sure you want to delete this ${if (report.periodType == AnalysisPeriodType.WEEKLY) "weekly" else "daily"} AI health report?"
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteReport(report.id)
                        reportPendingDelete = null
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
                TextButton(onClick = { reportPendingDelete = null }) {
                    Text(str("İptal", "Cancel"))
                }
            }
        )
    }

    val hasWeekly = state.recentReports.any { it.periodType == AnalysisPeriodType.WEEKLY }
    val hasDaily = state.recentReports.any { it.periodType == AnalysisPeriodType.DAILY }
    val filteredReports = remember(state.recentReports, filter) {
        when (filter) {
            ArchiveFilter.ALL -> state.recentReports
            ArchiveFilter.WEEKLY -> state.recentReports.filter { it.periodType == AnalysisPeriodType.WEEKLY }
            ArchiveFilter.DAILY -> state.recentReports.filter { it.periodType == AnalysisPeriodType.DAILY }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showInlineCategoryHeader) {
            InlineCategoryHeader(
                category = AnalyticsCategory.REPORT_ARCHIVE,
                onBack = onBack
            )
        }

        if (state.recentReports.isEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF38BDF8).copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = str("Kayıtlı Rapor Bulunamadı", "No Saved Reports Yet"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = str(
                            "Ana ekrandan günlük veya haftalık AI analizi oluşturduğunuzda tüm raporlarınız burada arşivlenir.",
                            "Once you generate a daily or weekly AI analysis from the hub, your reports will appear here."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.bounceClick()
                    ) {
                        Text(str("Analiz Ekranına Dön", "Back to Hub"))
                    }
                }
            }
            return@Column
        }

        if (hasWeekly && hasDaily) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArchiveFilterChip(
                    label = str("Tümü (${state.recentReports.size})", "All (${state.recentReports.size})"),
                    isSelected = filter == ArchiveFilter.ALL,
                    onClick = { filter = ArchiveFilter.ALL }
                )
                ArchiveFilterChip(
                    label = str("Haftalık", "Weekly"),
                    isSelected = filter == ArchiveFilter.WEEKLY,
                    onClick = { filter = ArchiveFilter.WEEKLY }
                )
                ArchiveFilterChip(
                    label = str("Günlük", "Daily"),
                    isSelected = filter == ArchiveFilter.DAILY,
                    onClick = { filter = ArchiveFilter.DAILY }
                )
            }
        }

        filteredReports.forEach { item ->
            val isSelected = state.currentReport?.id == item.id
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick()
                    .clickable { onSelectReport(item) },
                shape = RoundedCornerShape(16.dp),
                elevation = 3.dp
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${item.score}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.periodLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = if (item.periodType == AnalysisPeriodType.WEEKLY) {
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                    } else {
                                        HealthColors.Primary.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (item.periodType == AnalysisPeriodType.WEEKLY) {
                                            str("Haftalık", "Weekly")
                                        } else {
                                            str("Günlük", "Daily")
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (item.periodType == AnalysisPeriodType.WEEKLY) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            HealthColors.Primary
                                        }
                                    )
                                }
                            }

                            Text(
                                text = item.headline,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onShareWhatsApp(item) },
                            modifier = Modifier
                                .size(34.dp)
                                .bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = str("WhatsApp ile Gönder", "Send via WhatsApp"),
                                tint = WhatsAppGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { reportPendingDelete = item },
                            modifier = Modifier
                                .size(34.dp)
                                .bounceClick()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = str("Sil", "Delete"),
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.75f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ArchiveFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f)
        },
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
        ),
        modifier = Modifier.bounceClick()
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

// ── 5. WhatsApp & Alerts Category View ──

@Composable
internal fun WhatsAppAutomationCategoryView(
    state: AnalyticsState,
    showInlineCategoryHeader: Boolean,
    hasNotificationPermission: Boolean,
    onBack: () -> Unit,
    onIntent: (AnalyticsIntent) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSendTestNotification: () -> Unit,
    onSendLatestWeeklyNow: () -> Unit
) {
    val scrollState = rememberScrollState()
    var phoneInput by remember { mutableStateOf(state.whatsAppPhone) }
    LaunchedEffect(state.whatsAppPhone) {
        if (phoneInput != state.whatsAppPhone) phoneInput = state.whatsAppPhone
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showInlineCategoryHeader) {
            InlineCategoryHeader(
                category = AnalyticsCategory.WHATSAPP_AUTOMATION,
                onBack = onBack
            )
        }

        // Card 1: Automatic weekly schedule switch
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = 4.dp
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str("Haftalık Otomatik Rapor", "Automatic Weekly Report"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = str("Her Pazar 21:00'de hazırlanır", "Prepared every Sunday at 21:00"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Switch(
                        checked = state.autoWeeklyWhatsApp,
                        onCheckedChange = { onIntent(AnalyticsIntent.OnAutoWeeklyWhatsAppToggled(it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = WhatsAppGreen
                        )
                    )
                }

                Text(
                    text = str(
                        "Aktif olduğunda hafta sonu özetin otomatik oluşturulur ve bildirim üzerinden tek dokunuşla WhatsApp'ta paylaşmaya hazır hale gelir.",
                        "When enabled, your weekend summary is generated automatically and ready to share to WhatsApp in one tap from your notification."
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!hasNotificationPermission) {
            Surface(
                onClick = onRequestNotificationPermission,
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str("Bildirim İznini Etkinleştir", "Enable Notification Permission"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = str(
                                "Rapor hazır olunca kilit ekranından tek dokunuşla WhatsApp açılsın.",
                                "Open WhatsApp with a single tap from your lock screen when the report is ready."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Card 2: Target phone number + test / send actions
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = str("Paylaşım Hedefi & Test", "Share Target & Actions"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = {
                        phoneInput = it
                        onIntent(AnalyticsIntent.OnWhatsAppPhoneChanged(it))
                    },
                    label = { Text(str("Hedef WhatsApp Numarası (Opsiyonel)", "Target WhatsApp Number (Optional)")) },
                    placeholder = { Text(str("Örn: 05551234567", "e.g., +905551234567")) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        TextButton(
                            onClick = { onIntent(AnalyticsIntent.OnSaveWhatsAppSettingsClicked) }
                        ) {
                            Text(str("Kaydet", "Save"), fontWeight = FontWeight.Bold)
                        }
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendTestNotification,
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = str("Bildirim Testi", "Test Notification"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onSendLatestWeeklyNow,
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = str("Şimdi Gönder", "Send Now"),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
