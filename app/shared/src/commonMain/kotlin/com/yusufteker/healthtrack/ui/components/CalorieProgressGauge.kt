package com.yusufteker.healthtrack.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.sync.NutritionScoreBreakdown
import com.yusufteker.healthtrack.core.sync.TelemetryTone
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str

/**
 * Dynamic metabolic telemetry color palette for daily calorie tracking:
 * - Blue (Mavi): Initial baseline intake (< 50% of target)
 * - Yellow (Sarı): Balanced intake approaching target (50% - 75%)
 * - Orange (Turuncu): Near upper limit (75% - 100%)
 * - Red (Kırmızı): Target exceeded (> 100%)
 */
object CalorieTelemetryColors {
    val Blue = Color(0xFF2B8CC4)         // Calm Ocean Blue
    val BlueGlow = Color(0xFF56B4E9)
    val BlueBg = Color(0xFF2B8CC4).copy(alpha = 0.14f)

    val Yellow = Color(0xFFD4A024)       // Warm Honey Amber
    val YellowGlow = Color(0xFFE8BA55)
    val YellowBg = Color(0xFFD4A024).copy(alpha = 0.16f)

    val Orange = Color(0xFFE07A47)       // Soft Terracotta Orange
    val OrangeGlow = Color(0xFFF09D6E)
    val OrangeBg = Color(0xFFE07A47).copy(alpha = 0.16f)

    val Red = Color(0xFFDC5555)          // Calm Alert Red
    val RedGlow = Color(0xFFE87A7A)
    val RedBg = Color(0xFFDC5555).copy(alpha = 0.18f)

    fun getColorForRatio(ratio: Float): Color = when {
        ratio > 1.0f -> Red
        ratio >= 0.75f -> Orange
        ratio >= 0.50f -> Yellow
        else -> Blue
    }

    fun getGlowForRatio(ratio: Float): Color = when {
        ratio > 1.0f -> RedGlow
        ratio >= 0.75f -> OrangeGlow
        ratio >= 0.50f -> YellowGlow
        else -> BlueGlow
    }

    fun getBgForRatio(ratio: Float): Color = when {
        ratio > 1.0f -> RedBg
        ratio >= 0.75f -> OrangeBg
        ratio >= 0.50f -> YellowBg
        else -> BlueBg
    }
}

/**
 * Concentric Circular Calorie Telemetry Hero Card.
 * Compact height optimization:
 * - Centered main ring gauge.
 * - Protein, Karb, Yağ placed directly under the main ring without any card wrapper.
 * - Format: "Protein 0/126g" with dynamic target adapting to user's daily weight & fitness goal.
 */
@Composable
fun CalorieProgressGauge(
    consumedCalories: Int,
    targetCalories: Int = 2000,
    burnedCalories: Int = 0,
    proteinCurrent: Double = 0.0,
    proteinTarget: Double = 150.0,
    carbsCurrent: Double = 0.0,
    carbsTarget: Double = 250.0,
    fatCurrent: Double = 0.0,
    fatTarget: Double = 65.0,
    goalBadge: String? = null,
    onEditGoalsClick: (() -> Unit)? = null,
    nutritionScore: NutritionScoreBreakdown? = null,
    onNutritionScoreClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val rawRatio = if (targetCalories > 0) consumedCalories.toFloat() / targetCalories else 0f
    val isExceeded = rawRatio > 1.0f
    val progress = rawRatio.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800)
    )

    val remaining = (targetCalories - consumedCalories).coerceAtLeast(0)
    val percentage = (rawRatio * 100).toInt()

    val activeColor = CalorieTelemetryColors.getColorForRatio(rawRatio)
    val activeBg = CalorieTelemetryColors.getBgForRatio(rawRatio)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Header: Metric Label & Remaining Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (nutritionScore != null && onNutritionScoreClick != null) {
                    val scoreAccent = when (nutritionScore.tone) {
                        TelemetryTone.OPTIMAL -> Color(0xFF10B981)
                        TelemetryTone.GOOD -> Color(0xFF38BDF8)
                        TelemetryTone.ATTENTION -> Color(0xFFF59E0B)
                        TelemetryTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = scoreAccent.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, scoreAccent.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onNutritionScoreClick() }
                                .bounceClick()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = scoreAccent,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (nutritionScore.hasData) {
                                        str("Beslenme: ${nutritionScore.score}", "Score: ${nutritionScore.score}")
                                    } else {
                                        str("Beslenme Skoru", "Nutrition Score")
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = scoreAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = scoreAccent.copy(alpha = 0.8f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        if (!goalBadge.isNullOrBlank()) {
                            Text(
                                text = goalBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = HealthColors.NutrientProtein,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = activeColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = str("Metabolik Yakıt", "Metabolic Fuel"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        if (!goalBadge.isNullOrBlank()) {
                            Text(
                                text = "• $goalBadge",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.NutrientProtein,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(activeBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = when {
                            isExceeded -> str("+${consumedCalories - targetCalories} kcal aşıldı", "+${consumedCalories - targetCalories} kcal over")
                            remaining > 0 -> str("$remaining kcal kaldı", "$remaining kcal left")
                            else -> str("%$percentage tamamlandı", "$percentage% completed")
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = activeColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // ── Compact Side-by-Side Hero: Calorie Ring (Left) + Stacked Macro Bars (Right) ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(128.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = if (isDark) HealthColors.SurfaceContainerHighest.copy(alpha = 0.35f)
                    else HealthColors.SurfaceVariantLight

                    val sweepTier = when {
                        isExceeded -> 3
                        rawRatio >= 0.75f -> 2
                        rawRatio >= 0.50f -> 1
                        else -> 0
                    }
                    val sweepBrush = remember(sweepTier) {
                        when (sweepTier) {
                            3 -> Brush.sweepGradient(
                                0.0f to CalorieTelemetryColors.Orange,
                                0.5f to CalorieTelemetryColors.Red,
                                1.0f to CalorieTelemetryColors.Orange
                            )
                            2 -> Brush.sweepGradient(
                                0.0f to CalorieTelemetryColors.Blue,
                                0.4f to CalorieTelemetryColors.Yellow,
                                0.85f to CalorieTelemetryColors.Orange,
                                1.0f to CalorieTelemetryColors.Blue
                            )
                            1 -> Brush.sweepGradient(
                                0.0f to CalorieTelemetryColors.Blue,
                                0.6f to CalorieTelemetryColors.Yellow,
                                1.0f to CalorieTelemetryColors.Blue
                            )
                            else -> Brush.sweepGradient(
                                0.0f to CalorieTelemetryColors.Blue,
                                0.5f to CalorieTelemetryColors.BlueGlow,
                                1.0f to CalorieTelemetryColors.Blue
                            )
                        }
                    }

                    Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                        val strokeWidth = 8.5.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val arcSize = Size(diameter, diameter)

                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        if (isExceeded) {
                            drawArc(
                                color = CalorieTelemetryColors.Red.copy(alpha = 0.22f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth + 3.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        if (animatedProgress > 0f) {
                            rotate(degrees = -90f, pivot = center) {
                                drawArc(
                                    brush = sweepBrush,
                                    startAngle = 0f,
                                    sweepAngle = animatedProgress * 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isExceeded) str("AŞILDI", "OVER") else str("ALINAN", "INTAKE"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (isExceeded) CalorieTelemetryColors.Red else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$consumedCalories",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                                fontWeight = FontWeight.Black,
                                color = if (isExceeded) CalorieTelemetryColors.Red else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "kcal",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (isExceeded) CalorieTelemetryColors.Red.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (isExceeded) CalorieTelemetryColors.Red else HealthColors.Tertiary,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (isExceeded) {
                                    "/ $targetCalories"
                                } else if (burnedCalories > 0) {
                                    str("$burnedCalories yakıldı", "$burnedCalories burned")
                                } else {
                                    "/ $targetCalories"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = if (isExceeded) CalorieTelemetryColors.Red else HealthColors.Tertiary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Vertically Stacked Macro Bars on the Right
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onEditGoalsClick != null) Modifier.bounceClick().clickable { onEditGoalsClick() }
                            else Modifier
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactMacroProgressRow(
                        label = "Protein",
                        current = proteinCurrent,
                        target = proteinTarget,
                        color = HealthColors.NutrientProtein
                    )
                    CompactMacroProgressRow(
                        label = str("Karbonhidrat", "Carbs"),
                        current = carbsCurrent,
                        target = carbsTarget,
                        color = HealthColors.NutrientCarbs
                    )
                    CompactMacroProgressRow(
                        label = str("Yağ", "Fat"),
                        current = fatCurrent,
                        target = fatTarget,
                        color = HealthColors.NutrientLipids
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactMacroProgressRow(
    label: String,
    current: Double,
    target: Double,
    color: Color
) {
    val isDark = LocalIsDarkTheme.current
    val rawRatio = if (target > 0) (current / target).toFloat() else 0f
    val progress = rawRatio.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600)
    )
    val trackColor = if (isDark) Color.White.copy(alpha = 0.08f) else HealthColors.SurfaceVariantLight

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                        .clip(RoundedCornerShape(999.dp))
                        .background(color)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            Text(
                text = "${current.toInt()}/${target.toInt()}g · %${(rawRatio * 100).toInt()}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(trackColor)
        ) {
            if (animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(color)
                )
            }
        }
    }
}
