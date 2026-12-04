package com.yusufteker.healthtrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.yusufteker.healthtrack.core.sync.EnergyBankSnapshot
import com.yusufteker.healthtrack.core.sync.EnergyTimelinePoint
import com.yusufteker.healthtrack.core.sync.NutritionScoreBreakdown
import com.yusufteker.healthtrack.core.sync.NutritionScoreFactor
import com.yusufteker.healthtrack.core.sync.SleepScoreResult
import com.yusufteker.healthtrack.core.sync.TelemetryTone
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str

enum class BioTelemetrySheetType {
    NUTRITION,
    ENERGY_BANK,
    SLEEP,
    STRAIN
}

private fun TelemetryTone.accentColor(): Color = when (this) {
    TelemetryTone.OPTIMAL -> Color(0xFF2EB082)
    TelemetryTone.GOOD -> Color(0xFF38A9DB)
    TelemetryTone.ATTENTION -> Color(0xFFE09F3E)
    TelemetryTone.NEUTRAL -> Color(0xFF94A3B8)
}

private fun TelemetryTone.localizedBadge(isTr: Boolean): String = when (this) {
    TelemetryTone.OPTIMAL -> if (isTr) "Optimal" else "Optimal"
    TelemetryTone.GOOD -> if (isTr) "İyi" else "Good"
    TelemetryTone.ATTENTION -> if (isTr) "Dikkat" else "Needs Focus"
    TelemetryTone.NEUTRAL -> if (isTr) "Bekleniyor" else "Pending"
}

private fun batteryReadoutColor(batteryPercent: Int): Color = when {
    batteryPercent >= 65 -> Color(0xFF2EB082)
    batteryPercent >= 35 -> Color(0xFFE09F3E)
    else -> Color(0xFFDC5A5A)
}

internal fun strainAccentColor(strainScore: Int): Color = when {
    strainScore >= 85 -> Color(0xFF2EB082)
    strainScore >= 70 -> Color(0xFF38A9DB)
    strainScore >= 35 -> Color(0xFFE09F3E)
    else -> Color(0xFFDC5A5A)
}

/**
 * Game-HUD segmented horizontal energy battery bar:
 * left segments are red/orange (low reserve), middle are amber/lime, right are vibrant emerald green.
 */
@Composable
fun SegmentedEnergyBatteryBar(
    batteryPercent: Int,
    segmentCount: Int = 10,
    barHeight: Dp = 13.dp,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val safePercent = batteryPercent.coerceIn(0, 100)
    val litSegments = ((safePercent / 100f) * segmentCount)
        .roundToInt()
        .coerceIn(if (safePercent > 0) 1 else 0, segmentCount)
    val unlitBg = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until segmentCount) {
                val fraction = if (segmentCount <= 1) 1f else i.toFloat() / (segmentCount - 1)
                val segColor = when {
                    fraction <= 0.22f -> Color(0xFFDC5A5A)
                    fraction <= 0.44f -> Color(0xFFE07A47)
                    fraction <= 0.66f -> Color(0xFFE09F3E)
                    fraction <= 0.82f -> Color(0xFF7CB854)
                    else -> Color(0xFF2EB082)
                }
                val isLit = i < litSegments
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isLit) segColor else unlitBg)
                ) {
                    if (isLit) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((barHeight * 0.28f).coerceAtLeast(2.dp))
                                .background(Color.White.copy(alpha = 0.22f))
                        )
                    }
                }
            }
        }
        // Subtle battery terminal nub
        Box(
            modifier = Modifier
                .width(3.dp)
                .height((barHeight * 0.55f).coerceAtLeast(6.dp))
                .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                .background(if (litSegments == segmentCount) Color(0xFF2EB082) else unlitBg)
        )
    }
}

/**
 * Ultra-slim single-row Obsidian HUD bar placed above the Hero Calorie Gauge:
 * Game-style segmented horizontal Body Battery meter (Red -> Amber -> Green)
 * + optional compact Sleep badge on the right (iOS Apple Health).
 * Nutrition Score lives inside [CalorieProgressGauge] header to save vertical space.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun DailyBioTelemetryStrip(
    nutritionScore: NutritionScoreBreakdown,
    energyBank: EnergyBankSnapshot,
    sleepScore: SleepScoreResult?,
    onNutritionScoreClick: () -> Unit = {},
    onEnergyBankClick: () -> Unit,
    onSleepOrStrainClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val bgColor = if (isDark) Color(0xFF101725) else Color(0xFFF8FAFC)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
    val batteryColor = batteryReadoutColor(energyBank.currentBattery)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(0.85.dp, borderColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left/Center: Game-style Segmented Energy Bar (clickable -> EnergyBankDetailSheet)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onEnergyBankClick)
                    .padding(vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = batteryColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (sleepScore != null) {
                        str("Pil", "Energy")
                    } else {
                        str("Vücut Pili", "Energy")
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false
                )
                SegmentedEnergyBatteryBar(
                    batteryPercent = energyBank.currentBattery,
                    segmentCount = 10,
                    barHeight = 11.dp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${energyBank.currentBattery}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = batteryColor,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (sleepScore != null) {
                val sleepAccent = sleepScore.tone.accentColor()
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0))
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = sleepAccent.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, sleepAccent.copy(alpha = 0.32f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onSleepOrStrainClick)
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = sleepAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${sleepScore.score}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = sleepAccent,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScoreDetailSheet(
    breakdown: NutritionScoreBreakdown,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val isTr = lang.code.equals("tr", ignoreCase = true)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = breakdown.tone.accentColor()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) Color(0xFF0E1422) else HealthColors.SurfaceLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .clearFocusOnTap()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeaderRow(
                title = str("Beslenme Skoru", "Nutrition Score"),
                badgeText = breakdown.tone.localizedBadge(isTr),
                badgeColor = accent,
                onDismiss = onDismiss
            )

            // Big Score Hero Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) Color(0xFF131B2E) else Color(0xFFF1F5F9),
                border = BorderStroke(0.85.dp, accent.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScoreHeroRing(
                        scoreText = if (breakdown.hasData) "${breakdown.score}" else "—",
                        subLabel = "/ 100",
                        progress = if (breakdown.hasData) breakdown.score / 100f else 0f,
                        accent = accent,
                        isDark = isDark
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (breakdown.hasData) {
                                str("Bugünkü Kalite Puanın", "Today's Nutrition Quality")
                            } else {
                                str("Veri Bekleniyor", "Waiting for Meals")
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = breakdown.localizedSummary(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (breakdown.factors.isNotEmpty()) {
                Text(
                    text = str("PUAN KIRILIMI", "SCORE BREAKDOWN"),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                breakdown.factors.forEach { factor ->
                    NutritionFactorRow(
                        factor = factor,
                        title = factor.localizedTitle(lang),
                        detail = factor.localizedDetail(lang),
                        isDark = isDark
                    )
                }
            }
        }
    }
}

@Composable
private fun NutritionFactorRow(
    factor: NutritionScoreFactor,
    title: String,
    detail: String,
    isDark: Boolean
) {
    val accent = factor.tone.accentColor()
    val isPenalty = factor.deltaLabel.startsWith("-")
    val pillColor = if (isPenalty) Color(0xFFF59E0B) else accent

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF101725) else Color(0xFFF8FAFC),
        border = BorderStroke(0.85.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = pillColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, pillColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${factor.deltaLabel} (${factor.earnedPoints}/${factor.maxPoints})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = pillColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (factor.earnedPoints.toFloat() / factor.maxPoints.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnergyBankDetailSheet(
    snapshot: EnergyBankSnapshot,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = snapshot.tone.accentColor()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) Color(0xFF0E1422) else HealthColors.SurfaceLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .clearFocusOnTap()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeaderRow(
                title = str("Canlı Vücut Pili", "Energy Bank"),
                badgeText = snapshot.localizedStatus(lang),
                badgeColor = accent,
                onDismiss = onDismiss
            )

            // Hero Battery + Source Chip
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) Color(0xFF131B2E) else Color(0xFFF1F5F9),
                border = BorderStroke(0.85.dp, accent.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${snapshot.currentBattery}%",
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = str("rezerv", "reserve"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (snapshot.isSleepBacked) Color(0xFF10B981).copy(alpha = 0.16f) else Color(0xFF38BDF8).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (snapshot.isSleepBacked) {
                                    str("Uyku + Saat Verisi", "Sleep + Watch")
                                } else {
                                    str("Aktivite & Beslenme Tahmini", "Activity & Fuel Est.")
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (snapshot.isSleepBacked) Color(0xFF10B981) else Color(0xFF38BDF8),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Game-style segmented battery meter inside detail sheet
                    SegmentedEnergyBatteryBar(
                        batteryPercent = snapshot.currentBattery,
                        segmentCount = 12,
                        barHeight = 16.dp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Bevel Smooth Area Curve
                    EnergyTimelineCurve(
                        points = snapshot.timeline,
                        accentColor = accent,
                        isDark = isDark
                    )
                }
            }

            // 3 Metric Breakdown Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniCard(
                    label = str("Sabah Şarjı", "Morning Charge"),
                    value = "${snapshot.startOfDayBattery}%",
                    accent = Color(0xFF10B981),
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = str("Günlük Efor", "Daily Strain"),
                    value = "${snapshot.strainScore}/100",
                    accent = Color(0xFF38BDF8),
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = str("Yakıt & Su", "Fuel & Water"),
                    value = "+${snapshot.rechargePoints}%",
                    accent = Color(0xFF8B5CF6),
                    isDark = isDark,
                    modifier = Modifier.weight(1f)
                )
            }

            // Contextual Coach Tip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) Color(0xFF101725) else Color(0xFFF8FAFC),
                border = BorderStroke(0.85.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = snapshot.localizedTip(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EnergyTimelineCurve(
    points: List<EnergyTimelinePoint>,
    accentColor: Color,
    isDark: Boolean
) {
    if (points.size < 2) return
    val gridColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            val topPad = 10.dp.toPx()
            val bottomPad = 10.dp.toPx()
            val sidePad = 8.dp.toPx()
            val usableWidth = (size.width - sidePad * 2).coerceAtLeast(1f)
            val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Horizontal reference lines (25%, 50%, 75%)
            listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                val y = topPad + usableHeight * (1f - frac)
                drawLine(
                    color = gridColor,
                    start = Offset(sidePad, y),
                    end = Offset(size.width - sidePad, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = points.mapIndexed { idx, p ->
                val x = sidePad + (idx.toFloat() / (points.size - 1)) * usableWidth
                val normY = (p.level.coerceIn(0, 100) / 100f)
                val y = topPad + (1f - normY) * usableHeight
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.lastIndex) {
                    val p0 = coords[i]
                    val p1 = coords[i + 1]
                    val midX = (p0.x + p1.x) / 2f
                    cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, topPad + usableHeight)
                lineTo(coords.first().x, topPad + usableHeight)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.34f),
                        accentColor.copy(alpha = 0.02f)
                    ),
                    startY = topPad,
                    endY = topPad + usableHeight
                )
            )

            drawPath(
                path = linePath,
                color = accentColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val last = coords.last()
            drawCircle(
                color = accentColor.copy(alpha = 0.28f),
                radius = 8.dp.toPx(),
                center = last
            )
            drawCircle(
                color = accentColor,
                radius = 4.dp.toPx(),
                center = last
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { p ->
                Text(
                    text = p.hourLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepScoreDetailSheet(
    sleepScore: SleepScoreResult,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val isTr = lang.code.equals("tr", ignoreCase = true)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = sleepScore.tone.accentColor()
    val rec = sleepScore.record

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) Color(0xFF0E1422) else HealthColors.SurfaceLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .clearFocusOnTap()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeaderRow(
                title = str("Uyku Skoru", "Sleep Score"),
                badgeText = sleepScore.tone.localizedBadge(isTr),
                badgeColor = accent,
                onDismiss = onDismiss
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) Color(0xFF131B2E) else Color(0xFFF1F5F9),
                border = BorderStroke(0.85.dp, accent.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScoreHeroRing(
                        scoreText = "${sleepScore.score}",
                        subLabel = "/ 100",
                        progress = sleepScore.score / 100f,
                        accent = accent,
                        isDark = isDark
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = sleepScore.localizedDuration(lang),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = sleepScore.localizedHeadline(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${rec.sourceName} • ${rec.date}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
            }

            // Sleep Stages Stacked Bar
            val totalSpan = (rec.deepMinutes + rec.remMinutes + rec.coreMinutes + rec.awakeMinutes).coerceAtLeast(1)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isDark) Color(0xFF101725) else Color(0xFFF8FAFC),
                border = BorderStroke(0.85.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = str("UYKU EVRELERİ", "SLEEP STAGES"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val deepWeight = rec.deepMinutes.toFloat() / totalSpan
                        val remWeight = rec.remMinutes.toFloat() / totalSpan
                        val coreWeight = rec.coreMinutes.toFloat() / totalSpan
                        val awakeWeight = rec.awakeMinutes.toFloat() / totalSpan

                        if (deepWeight > 0f) {
                            Box(Modifier.weight(deepWeight).fillMaxHeight().background(Color(0xFF6366F1)))
                        }
                        if (remWeight > 0f) {
                            Box(Modifier.weight(remWeight).fillMaxHeight().background(Color(0xFF38BDF8)))
                        }
                        if (coreWeight > 0f) {
                            Box(Modifier.weight(coreWeight).fillMaxHeight().background(Color(0xFF10B981)))
                        }
                        if (awakeWeight > 0f) {
                            Box(Modifier.weight(awakeWeight).fillMaxHeight().background(Color(0xFFF59E0B)))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StageLegendItem(str("Derin", "Deep"), "${rec.deepMinutes}dk", Color(0xFF6366F1))
                        StageLegendItem("REM", "${rec.remMinutes}dk", Color(0xFF38BDF8))
                        StageLegendItem(str("Hafif", "Core"), "${rec.coreMinutes}dk", Color(0xFF10B981))
                        StageLegendItem(str("Uyanık", "Awake"), "${rec.awakeMinutes}dk", Color(0xFFF59E0B))
                    }
                }
            }

            if (rec.restingHeartRateBpm != null || rec.hrvMs != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rec.restingHeartRateBpm?.let { rhr ->
                        MetricMiniCard(
                            label = str("Dinlenme Nabzı", "Resting HR"),
                            value = "$rhr bpm",
                            accent = Color(0xFFF43F5E),
                            isDark = isDark,
                            icon = Icons.Rounded.Favorite,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    rec.hrvMs?.let { hrv ->
                        MetricMiniCard(
                            label = "HRV (SDNN)",
                            value = "${hrv.toInt()} ms",
                            accent = Color(0xFF10B981),
                            isDark = isDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StageLegendItem(label: String, durationText: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Column {
            Text(
                text = durationText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricMiniCard(
    label: String,
    value: String,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) Color(0xFF101725) else Color(0xFFF8FAFC),
        border = BorderStroke(0.85.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SheetHeaderRow(
    title: String,
    badgeText: String,
    badgeColor: Color,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = badgeColor.copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, badgeColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp).bounceClick()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = str("Kapat", "Close"),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScoreHeroRing(
    scoreText: String,
    subLabel: String,
    progress: Float,
    accent: Color,
    isDark: Boolean
) {
    val trackColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFE2E8F0)
    Box(
        modifier = Modifier.size(84.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(84.dp)) {
            val strokePx = 7.dp.toPx()
            val diameter = size.minDimension - strokePx
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (progress > 0f) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = progress.coerceIn(0f, 1f) * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = scoreText,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrainDetailSheet(
    strainScore: Int,
    burnedCalories: Int,
    workoutDurationMinutes: Int,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = strainAccentColor(strainScore)
    val zoneLabel = when {
        strainScore >= 85 -> str("Zirve Efor", "Peak Strain")
        strainScore >= 70 -> str("İdeal Efor", "Optimal Load")
        strainScore >= 35 -> str("Orta / Aktif", "Moderate Activity")
        strainScore > 0 -> str("Düşük Efor", "Low Strain")
        else -> str("Dinlenme", "Rest / Baseline")
    }
    val coachTip = when {
        strainScore >= 85 -> str(
            "Güçlü bir antrenman yükü! Kas onarımı için protein ve su alımını önceliklendir.",
            "Heavy training load! Prioritize protein and hydration to support recovery."
        )
        strainScore >= 70 -> str(
            "Dengeli kardiyovasküler efor — hedeflerinle tam uyumlu bir gün.",
            "Balanced cardiovascular strain — well aligned with your fitness goals."
        )
        strainScore >= 35 -> str(
            "Aktif başlangıç! Biraz daha tempo veya yürüyüşle ideal efor bandına çıkabilirsin.",
            "Good activity base! A bit more movement pushes you into the optimal strain band."
        )
        strainScore > 0 -> str(
            "Düşük efor seviyesindesin — kısa bir yürüyüş veya egzersizle skoru yükseltebilirsin.",
            "Low strain so far — a quick walk or workout will lift your daily load."
        )
        else -> str(
            "Henüz antrenman veya hareket kaydı yok; saatten eşitlediğinde efor canlı hesaplanır.",
            "No workout activity logged yet; sync your watch or log an exercise to track strain."
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) Color(0xFF0E1422) else HealthColors.SurfaceLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .clearFocusOnTap()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SheetHeaderRow(
                title = str("Günlük Efor", "Daily Strain"),
                badgeText = zoneLabel,
                badgeColor = accent,
                onDismiss = onDismiss
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) Color(0xFF131B2E) else Color(0xFFF1F5F9),
                border = BorderStroke(0.85.dp, accent.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScoreHeroRing(
                        scoreText = "$strainScore",
                        subLabel = "/ 100",
                        progress = strainScore / 100f,
                        accent = accent,
                        isDark = isDark
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = str("Bugünkü Antrenman Yükü", "Today's Training Load"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        // 4-tier horizontal zone strip
                        Row(
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val activeZone = when {
                                strainScore >= 85 -> 3
                                strainScore >= 70 -> 2
                                strainScore >= 35 -> 1
                                else -> 0
                            }
                            val zoneColors = listOf(
                                Color(0xFFEF4444),
                                Color(0xFFF59E0B),
                                Color(0xFF38BDF8),
                                Color(0xFF10B981)
                            )
                            zoneColors.forEachIndexed { idx, col ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (idx <= activeZone) col else col.copy(alpha = 0.16f))
                                )
                            }
                        }
                        Text(
                            text = coachTip,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniCard(
                    label = str("Yakılan Kalori", "Calories Burned"),
                    value = "$burnedCalories kcal",
                    accent = Color(0xFFF97316),
                    isDark = isDark,
                    icon = Icons.Rounded.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = str("Aktif Süre", "Active Time"),
                    value = "$workoutDurationMinutes dk",
                    accent = Color(0xFF38BDF8),
                    isDark = isDark,
                    icon = Icons.Rounded.Timer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
