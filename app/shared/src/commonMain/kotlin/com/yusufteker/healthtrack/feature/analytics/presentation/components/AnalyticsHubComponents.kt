package com.yusufteker.healthtrack.feature.analytics.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.AnalysisPeriodType
import com.yusufteker.healthtrack.core.model.HealthAiReport
import com.yusufteker.healthtrack.core.sync.AdaptiveTdeeResult
import com.yusufteker.healthtrack.core.utils.formatWeekRangeTr
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.getWeekBoundsIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsCategory
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsState
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.DaysStripSelector
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.ShimmeringAiButton
import com.yusufteker.healthtrack.ui.components.SpotlightTargetId
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.spotlightTarget
import kotlin.math.abs

internal val WhatsAppGreen = Color(0xFF25D366)

@Composable
internal fun PendingAutoWeeklyStrip(
    report: HealthAiReport,
    onOpenReport: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenReport,
        color = WhatsAppGreen.copy(alpha = 0.10f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .bounceClick()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(WhatsAppGreen.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = WhatsAppGreen,
                    modifier = Modifier.size(15.dp)
                )
            }

            Text(
                text = str(
                    "Geçen haftanın raporu hazır · ${report.score}/100",
                    "Last week's report is ready · ${report.score}/100"
                ),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = str("Aç", "Open"),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = WhatsAppGreen
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = str("Kapat", "Close"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
internal fun CompactPeriodHeader(
    state: AnalyticsState,
    onPeriodChanged: (AnalysisPeriodType) -> Unit,
    onDateSelected: (String) -> Unit,
    onShiftDay: (Int) -> Unit,
    onShiftWeek: (Int) -> Unit,
    onSelectWeekMonday: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isDaily = state.periodType == AnalysisPeriodType.DAILY
    var isDatePickerExpanded by remember { mutableStateOf(false) }

    val today = remember { getTodayIso() }
    val (thisWeekMonday, _) = remember(today) { getWeekBoundsIso(today) }
    val recentWeeks = remember(thisWeekMonday, lang) {
        (0..3).map { offset ->
            val mon = shiftDateIso(thisWeekMonday, -offset * 7)
            val sun = shiftDateIso(mon, 6)
            val label = when (offset) {
                0 -> if (lang.code == "en") "This Week" else "Bu Hafta"
                1 -> if (lang.code == "en") "Last Week" else "Geçen Hafta"
                else -> formatWeekRangeTr(mon, sun, lang)
            }
            mon to label
        }
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Segmented 1-line toggle: Günlük | Haftalık
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PeriodSegmentPill(
                        label = str("Günlük", "Daily"),
                        isSelected = isDaily,
                        onClick = {
                            if (!isDaily) {
                                onPeriodChanged(AnalysisPeriodType.DAILY)
                                isDatePickerExpanded = false
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PeriodSegmentPill(
                        label = str("Haftalık", "Weekly"),
                        isSelected = !isDaily,
                        onClick = {
                            if (isDaily) {
                                onPeriodChanged(AnalysisPeriodType.WEEKLY)
                                isDatePickerExpanded = false
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Compact 1-row date / week stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (isDaily) onShiftDay(-1) else onShiftWeek(-1)
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = str("Önceki", "Previous"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    onClick = { isDatePickerExpanded = !isDatePickerExpanded },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDatePickerExpanded) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    } else {
                        Color.Transparent
                    },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isDaily) {
                                state.localizedSelectedDayLabel(lang)
                            } else {
                                state.localizedSelectedWeekLabel(lang)
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isDatePickerExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        if (isDaily) onShiftDay(1) else onShiftWeek(1)
                    },
                    modifier = Modifier
                        .size(34.dp)
                        .bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = str("Sonraki", "Next"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Progressive disclosure calendar / quick week picker
            AnimatedVisibility(
                visible = isDatePickerExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                    if (isDaily) {
                        DaysStripSelector(
                            selectedDate = state.selectedDate,
                            onDateSelected = { picked ->
                                onDateSelected(picked)
                                isDatePickerExpanded = false
                            }
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentWeeks.forEach { (mon, chipTitle) ->
                                val isSelected = mon == state.selectedWeekMonday
                                Surface(
                                    onClick = {
                                        onSelectWeekMonday(mon)
                                        isDatePickerExpanded = false
                                    },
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
                                        text = chipTitle,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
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
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodSegmentPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .height(36.dp)
            .bounceClick()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun AiAnalysisHeroCard(
    state: AnalyticsState,
    onGenerateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val isDaily = state.periodType == AnalysisPeriodType.DAILY
    val periodTitle = if (isDaily) state.localizedSelectedDayLabel(lang) else state.localizedSelectedWeekLabel(lang)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isDaily) str("GÜNLÜK ÖZET", "DAILY SUMMARY") else str("HAFTALIK ÖZET", "WEEKLY SUMMARY"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = periodTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val hasData = state.previewLoggedDays > 0
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (hasData) {
                        HealthColors.Primary.copy(alpha = 0.12f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    }
                ) {
                    Text(
                        text = if (isDaily) {
                            if (hasData) str("Veri Mevcut", "Data Ready") else str("Veri Bekleniyor", "No Logs")
                        } else {
                            str("${state.previewLoggedDays}/7 Gün", "${state.previewLoggedDays}/7 Days")
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (hasData) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quiet 3-column typographic telemetry row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuietTelemetryColumn(
                    label = if (isDaily) str("Kalori", "Calories") else str("Ort. Kalori", "Avg. Cal"),
                    value = "${state.previewCaloriesIntake}",
                    sub = "/ ${state.previewTargetCalories} kcal",
                    accent = HealthColors.Primary,
                    modifier = Modifier.weight(1f)
                )

                VerticalDivider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                )

                QuietTelemetryColumn(
                    label = if (isDaily) "Protein" else str("Ort. Protein", "Avg. Protein"),
                    value = "${state.previewProteinG}g",
                    sub = "/ ${state.previewTargetProteinG}g",
                    accent = HealthColors.NutrientProtein,
                    modifier = Modifier.weight(1f)
                )

                VerticalDivider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                )

                QuietTelemetryColumn(
                    label = str("Spor", "Workout"),
                    value = "${state.previewCaloriesBurned}",
                    sub = str("${state.previewWorkoutMinutes} dk", "${state.previewWorkoutMinutes} min"),
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            ShimmeringAiButton(
                text = if (state.currentReport != null) {
                    str("Analizi Yenile", "Refresh Analysis")
                } else {
                    str("AI Analizi Oluştur", "Generate AI Analysis")
                },
                isLoading = state.isGenerating,
                enabled = !state.isGenerating,
                onClick = onGenerateClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(SpotlightTargetId.ANALYTICS_GENERATE_BUTTON),
                height = 48.dp
            )
        }
    }
}

@Composable
private fun QuietTelemetryColumn(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp
            ),
            color = accent,
            maxLines = 1
        )
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun ActiveReportSummaryCard(
    report: HealthAiReport,
    onOpenReportDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val scoreProgress = (report.score / 100f).coerceIn(0f, 1f)
    val animatedScore by animateFloatAsState(
        targetValue = scoreProgress,
        animationSpec = tween(durationMillis = 650)
    )
    val scoreColor = when {
        report.score >= 80 -> HealthColors.Primary
        report.score >= 60 -> HealthColors.NutrientCarbs
        else -> MaterialTheme.colorScheme.tertiary
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick()
            .clickable { onOpenReportDetail() },
        shape = RoundedCornerShape(22.dp),
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = if (isDark) {
                        HealthColors.SurfaceContainerHighest
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 6.dp.toPx()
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
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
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

                    Text(
                        text = report.headline,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = report.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.16f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = str(
                        "${report.highlights.size} güçlü yön · ${report.recommendations.size} öneri",
                        "${report.highlights.size} strengths · ${report.recommendations.size} tips"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = str("Raporu İncele", "View Report"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun AnalyticsCategoriesGrid(
    state: AnalyticsState,
    onOpenCategory: (AnalyticsCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = str("Kategoriler", "Categories"),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        val metabolismStatus = when (val tdee = state.adaptiveTdee) {
            is AdaptiveTdeeResult.Calibrated -> "~${tdee.estimatedTrueTdee} kcal/gün"
            is AdaptiveTdeeResult.InsufficientData -> str(
                "Veri toplanıyor (${tdee.loggedFoodDays}/${tdee.minFoodDays})",
                "Collecting (${tdee.loggedFoodDays}/${tdee.minFoodDays})"
            )
            null -> str("Gerçek TDEE analizi", "True TDEE analysis")
        }
        val metabolismBadge = (state.adaptiveTdee as? AdaptiveTdeeResult.Calibrated)
            ?.takeIf { abs(it.deltaFromCurrentTarget) >= 50 }
            ?.let { str("Öneri", "Tip") }

        val discoveriesStatus = when {
            state.crossDomainCorrelations.isNotEmpty() -> str(
                "${state.crossDomainCorrelations.size} çapraz örüntü",
                "${state.crossDomainCorrelations.size} cross-patterns"
            )
            state.deterministicInsights.isNotEmpty() -> str(
                "${state.deterministicInsights.size} anlık içgörü",
                "${state.deterministicInsights.size} live insights"
            )
            else -> str("Uyku, spor & beslenme", "Sleep, workout & food")
        }
        val discoveriesBadge = state.crossDomainCorrelations
            .takeIf { it.isNotEmpty() }
            ?.size
            ?.toString()

        val archiveStatus = if (state.recentReports.isNotEmpty()) {
            str(
                "Son skor: ${state.recentReports.first().score}/100",
                "Latest: ${state.recentReports.first().score}/100"
            )
        } else {
            str("Kayıtlı rapor yok", "No saved reports")
        }
        val archiveBadge = state.recentReports
            .takeIf { it.isNotEmpty() }
            ?.size
            ?.toString()

        val whatsAppStatus = if (state.autoWeeklyWhatsApp) {
            str("Pazar 21:00 · Aktif", "Sunday 21:00 · Active")
        } else {
            str("Otomatik gönderim kapalı", "Auto-send disabled")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsCategoryCard(
                title = str("Metabolizma", "Metabolism"),
                status = metabolismStatus,
                icon = Icons.Rounded.AutoGraph,
                accent = HealthColors.Primary,
                badgeText = metabolismBadge,
                onClick = { onOpenCategory(AnalyticsCategory.METABOLISM_TDEE) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            AnalyticsCategoryCard(
                title = str("Veri Keşifleri", "Discoveries"),
                status = discoveriesStatus,
                icon = Icons.Rounded.Hub,
                accent = Color(0xFF8B5CF6),
                badgeText = discoveriesBadge,
                onClick = { onOpenCategory(AnalyticsCategory.DISCOVERIES) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsCategoryCard(
                title = str("Rapor Arşivi", "Archive"),
                status = archiveStatus,
                icon = Icons.Rounded.History,
                accent = Color(0xFF38BDF8),
                badgeText = archiveBadge,
                onClick = { onOpenCategory(AnalyticsCategory.REPORT_ARCHIVE) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            AnalyticsCategoryCard(
                title = "WhatsApp",
                status = whatsAppStatus,
                icon = Icons.AutoMirrored.Rounded.Chat,
                accent = WhatsAppGreen,
                showActiveDot = state.autoWeeklyWhatsApp,
                onClick = { onOpenCategory(AnalyticsCategory.WHATSAPP_AUTOMATION) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun AnalyticsCategoryCard(
    title: String,
    status: String,
    icon: ImageVector,
    accent: Color,
    badgeText: String? = null,
    showActiveDot: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier
            .bounceClick()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                } else if (showActiveDot) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(WhatsAppGreen)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}
