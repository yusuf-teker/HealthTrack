package com.yusufteker.healthtrack.feature.body.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.feature.body.presentation.BodyState
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Precision circular bio-telemetry gauge pod with animated dual-layer liquid fill
 * and sweeping outer progress ring.
 */
@Composable
fun BioNeedGaugeOrb(
    icon: ImageVector,
    contentDescription: String,
    fillFraction: Float,
    primaryColor: Color,
    secondaryColor: Color,
    orbSize: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val animFill by animateFloatAsState(
        targetValue = fillFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320),
        label = "orbFill"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "orbAmbient")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val chamberBg = if (isDark) Color(0xFF0E1420) else Color(0xFFF1F5FA)
    val trackColor = if (isDark) Color.White.copy(alpha = 0.09f) else Color(0xFF0F172A).copy(alpha = 0.09f)
    val iconTint = if (isDark) {
        if (animFill > 0.45f) Color.White else primaryColor
    } else {
        if (animFill > 0.58f) Color.White else secondaryColor
    }

    Box(
        modifier = modifier.size(orbSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val strokeW = (w * 0.072f).coerceIn(2.2f, 3.8f)
            val outerRadius = (minOf(w, h) * 0.5f) - strokeW * 0.6f
            val innerRadius = outerRadius - strokeW * 1.15f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = if (isDark) 0.22f else 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = outerRadius * 1.25f
                ),
                radius = outerRadius * 1.25f,
                center = Offset(cx, cy)
            )

            drawCircle(
                color = chamberBg,
                radius = innerRadius,
                center = Offset(cx, cy)
            )

            val innerCirclePath = Path().apply {
                addOval(
                    Rect(
                        left = cx - innerRadius,
                        top = cy - innerRadius,
                        right = cx + innerRadius,
                        bottom = cy + innerRadius
                    )
                )
            }
            if (animFill > 0.015f) {
                clipPath(path = innerCirclePath, clipOp = ClipOp.Intersect) {
                    val topEdge = cy - innerRadius
                    val botEdge = cy + innerRadius
                    val diameter = innerRadius * 2f
                    val liquidTopY = botEdge - diameter * animFill
                    val waveAmp = if (animFill in 0.06f..0.94f) diameter * 0.055f else 0f

                    val backWave = Path().apply {
                        moveTo(cx - innerRadius, botEdge)
                        lineTo(cx - innerRadius, liquidTopY)
                        val steps = 16
                        for (i in 0..steps) {
                            val frac = i / steps.toFloat()
                            val x = (cx - innerRadius) + diameter * frac
                            val y = liquidTopY + sin(wavePhase + frac * 2.1f * PI.toFloat() + 1.4f) * waveAmp
                            lineTo(x, y)
                        }
                        lineTo(cx + innerRadius, botEdge)
                        close()
                    }
                    drawPath(
                        path = backWave,
                        color = secondaryColor.copy(alpha = if (isDark) 0.36f else 0.26f)
                    )

                    val frontWave = Path().apply {
                        moveTo(cx - innerRadius, botEdge)
                        lineTo(cx - innerRadius, liquidTopY)
                        val steps = 16
                        for (i in 0..steps) {
                            val frac = i / steps.toFloat()
                            val x = (cx - innerRadius) + diameter * frac
                            val y = liquidTopY + sin(wavePhase + frac * 2.0f * PI.toFloat()) * waveAmp
                            lineTo(x, y)
                        }
                        lineTo(cx + innerRadius, botEdge)
                        close()
                    }
                    drawPath(
                        path = frontWave,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = if (isDark) 0.72f else 0.62f),
                                secondaryColor.copy(alpha = if (isDark) 0.88f else 0.78f)
                            ),
                            startY = liquidTopY.coerceAtLeast(topEdge),
                            endY = botEdge
                        )
                    )
                }
            }

            val arcTopLeft = Offset(cx - outerRadius, cy - outerRadius)
            val arcSize = Size(outerRadius * 2f, outerRadius * 2f)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            val sweep = 360f * animFill
            if (sweep > 1f) {
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(primaryColor, secondaryColor, primaryColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                val tipAngleRad = ((-90f + sweep) * PI / 180.0)
                val tipX = cx + (outerRadius * cos(tipAngleRad)).toFloat()
                val tipY = cy + (outerRadius * sin(tipAngleRad)).toFloat()
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f),
                    radius = strokeW * 0.42f,
                    center = Offset(tipX, tipY)
                )
            }
        }

        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(orbSize * 0.46f)
        )
    }
}

/**
 * 2-card Bento row for Daily Water & Protein intake/targets.
 */
@Composable
fun BodyWaterProteinBentoRow(
    state: BodyState,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val waterCurrent = formatOneDecimal(state.waterIntakeLiters)
    val waterTarget = formatOneDecimal(state.targetWaterLiters)
    val proteinCurrent = state.proteinIntakeGrams.roundToInt()
    val proteinTarget = state.targetProteinGrams.roundToInt()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BodyNeedOrbCard(
            icon = Icons.Rounded.WaterDrop,
            title = str("Günlük Su", "Daily Water"),
            valueText = "$waterCurrent / ${waterTarget} L",
            badgeText = if (state.waterNeededLiters > 0.05f) {
                str("+${formatOneDecimal(state.waterNeededLiters)} L gerekli", "+${formatOneDecimal(state.waterNeededLiters)} L left")
            } else {
                str("Hedef tamamlandı", "Goal met")
            },
            fillFraction = state.waterProgress,
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFF0284C7),
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )

        BodyNeedOrbCard(
            icon = Icons.Rounded.FitnessCenter,
            title = str("Günlük Protein", "Daily Protein"),
            valueText = "$proteinCurrent / $proteinTarget g",
            badgeText = if (state.proteinNeededGrams > 0) {
                str("+${state.proteinNeededGrams} g gerekli", "+${state.proteinNeededGrams} g left")
            } else {
                str("Hedef tamamlandı", "Goal met")
            },
            fillFraction = state.proteinProgress,
            primaryColor = HealthColors.Secondary,
            secondaryColor = HealthColors.NutrientProtein,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BodyNeedOrbCard(
    icon: ImageVector,
    title: String,
    valueText: String,
    badgeText: String,
    fillFraction: Float,
    primaryColor: Color,
    secondaryColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        borderGradient = listOf(
            primaryColor.copy(alpha = if (isDark) 0.30f else 0.24f),
            primaryColor.copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                BioNeedGaugeOrb(
                    icon = icon,
                    contentDescription = title,
                    fillFraction = fillFraction,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    orbSize = 38.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(primaryColor.copy(alpha = if (isDark) 0.14f else 0.10f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = primaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 2-card Bento row showing Height & Weight (read-only from Profile / Weight logs),
 * placed where the Daily Body Needs grid previously lived.
 */
@Composable
fun BodyMetricsBentoRow(
    state: BodyState,
    modifier: Modifier = Modifier
) {
    val (bmiLabel, bmiColor) = when {
        state.bmi < 18.5f -> str("Zayıf", "Underweight") to Color(0xFF38BDF8)
        state.bmi < 25.0f -> str("İdeal BMI", "Healthy BMI") to HealthColors.NutrientFiber
        state.bmi < 30.0f -> str("Fazla Kilolu", "Elevated BMI") to HealthColors.NutrientCarbs
        else -> str("Yüksek BMI", "High BMI") to Color(0xFFFB7185)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BodyStatBentoCard(
            icon = Icons.Rounded.Height,
            title = str("Boy", "Height"),
            valueText = "${state.heightCm.roundToInt()} cm",
            badgeText = str("Profilden", "From profile"),
            accentColor = HealthColors.PrimaryGlow,
            modifier = Modifier.weight(1f)
        )

        BodyStatBentoCard(
            icon = Icons.Rounded.MonitorWeight,
            title = str("Kilo", "Weight"),
            valueText = "${formatOneDecimal(state.weightKg)} kg",
            badgeText = "BMI ${formatOneDecimal(state.bmi)} • $bmiLabel",
            accentColor = bmiColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BodyStatBentoCard(
    icon: ImageVector,
    title: String,
    valueText: String,
    badgeText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        borderGradient = listOf(
            accentColor.copy(alpha = if (isDark) 0.30f else 0.24f),
            accentColor.copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = if (isDark) 0.14f else 0.10f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

internal fun formatOneDecimal(value: Float): String {
    val tenths = (value * 10f).roundToInt()
    val whole = tenths / 10
    val frac = kotlin.math.abs(tenths % 10)
    return "$whole.$frac"
}
