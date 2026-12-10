package com.yusufteker.healthtrack.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * HealthTrack brand loading animation.
 *
 * Plays the signature 3-pillar brand story:
 * 1. Calorie (Coral Flame), Nutrition (Emerald Leaf), and Sport (Ocean Dumbbell) pop in side-by-side.
 * 2. The 3 symbols glide into orbit and spin clockwise.
 * 3. Each symbol morphs seamlessly into its matching health ring arc.
 * 4. The heart core springs into the center.
 *
 * Ideal for AI analysis, food recognition, workout generation, and network loading states.
 *
 * @param size Diameter of the animation canvas.
 * @param loop Whether the animation repeats seamlessly (default true for loading indicators).
 * @param message Optional status text displayed cleanly beneath the animation.
 * @param staticProgress Optional fixed progress in [0f, 1f] for deterministic Compose Previews.
 */
@Composable
fun HealthBrandLoadingAnimation(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    loop: Boolean = true,
    message: String? = null,
    staticProgress: Float? = null
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val coralColor = if (isDark) Color(0xFFFF7A59) else Color(0xFFFF6B4A)
    val emeraldColor = if (isDark) Color(0xFF34D399) else Color(0xFF10B981)
    val oceanColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF2563EB)
    val leafVeinColor = if (isDark) Color(0xFF0D111A) else Color.White

    val cycleDurationMs = if (loop) 3400 else 2800

    val animatedProgress: Float = if (staticProgress != null) {
        staticProgress.coerceIn(0f, 1f)
    } else if (loop) {
        val transition = rememberInfiniteTransition(label = "HealthBrandLoadingLoop")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "HealthBrandLoadingProgress"
        )
        value
    } else {
        val anim = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = cycleDurationMs, easing = LinearEasing)
            )
        }
        anim.value
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val elapsedMs = animatedProgress * cycleDurationMs
            // Fade out cleanly at the very end of a loop cycle for seamless restart
            val loopFade = if (loop && elapsedMs > 3050f) {
                1f - easeOutCubic(((elapsedMs - 3050f) / 350f).coerceIn(0f, 1f))
            } else {
                1f
            }

            val unit = this.size.minDimension / 512f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val ringRadius = 140f * unit
            val strokeWidth = 42f * unit
            val arcFullSweepDeg = 82.67f

            val moveP = easeInOutCubic(((elapsedMs - 820f) / 560f).coerceIn(0f, 1f))
            val spinP = easeInOutCubic(((elapsedMs - 1000f) / 1150f).coerceIn(0f, 1f))
            val spinDeg = spinP * 360f
            val morphP = easeInOutCubic(((elapsedMs - 1380f) / 740f).coerceIn(0f, 1f))
            val iconFade = (1f - easeOutCubic(((elapsedMs - 1400f) / 400f).coerceIn(0f, 1f))) * loopFade
            val arcSweepDeg = arcFullSweepDeg * morphP

            // 3 Pillars definition: (rowX, targetStartAngleDeg, popDelayMs, color, type)
            val pillars = listOf(
                BrandPillar(132f, 162f, 0f, coralColor, PillarType.FLAME),
                BrandPillar(256f, -78f, 150f, emeraldColor, PillarType.LEAF),
                BrandPillar(380f, 42f, 300f, oceanColor, PillarType.DUMBBELL)
            )

            // Draw expanding arcs
            if (arcSweepDeg > 0.5f) {
                val arcTopLeft = Offset(cx - ringRadius, cy - ringRadius)
                val arcSize = Size(ringRadius * 2f, ringRadius * 2f)
                pillars.forEach { pillar ->
                    val headAngle = pillar.targetStartAngle + arcFullSweepDeg + (spinDeg - 360f)
                    val startAngle = headAngle - arcSweepDeg
                    drawArc(
                        color = pillar.color.copy(alpha = loopFade),
                        startAngle = startAngle,
                        sweepAngle = arcSweepDeg,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }

            // Draw orbiting mini pillar icons before morphing into arcs
            if (iconFade > 0.01f) {
                pillars.forEach { pillar ->
                    val popT = ((elapsedMs - pillar.popDelayMs) / 340f).coerceIn(0f, 1f)
                    val popScale = if (popT > 0f) easeOutBack(popT) else 0f
                    if (popScale > 0.001f) {
                        val orbitAngleRad = (pillar.targetStartAngle + arcFullSweepDeg + (spinDeg - 360f)) * PI / 180.0
                        val orbitX = cx + ringRadius * cos(orbitAngleRad).toFloat()
                        val orbitY = cy + ringRadius * sin(orbitAngleRad).toFloat()
                        val startX = cx + (pillar.rowX - 256f) * unit
                        val x = startX + (orbitX - startX) * moveP
                        val y = cy + (orbitY - cy) * moveP
                        val s = popScale * (1f - 0.35f * morphP)

                        translate(left = x, top = y) {
                            scale(scale = s * unit, pivot = Offset.Zero) {
                                when (pillar.type) {
                                    PillarType.FLAME -> drawFlameIcon(pillar.color.copy(alpha = iconFade))
                                    PillarType.LEAF -> drawLeafIcon(
                                        color = pillar.color.copy(alpha = iconFade),
                                        veinColor = leafVeinColor.copy(alpha = 0.85f * iconFade)
                                    )
                                    PillarType.DUMBBELL -> drawDumbbellIcon(pillar.color.copy(alpha = iconFade))
                                }
                            }
                        }
                    }
                }
            }

            // Center heart core pop-in
            val heartT = ((elapsedMs - 2080f) / 460f).coerceIn(0f, 1f)
            val heartScale = if (heartT > 0f) easeOutBack(heartT) else 0f
            if (heartScale > 0.001f && loopFade > 0.01f) {
                drawCenterHeart(
                    cx = cx,
                    cy = cy,
                    unit = unit,
                    heartScale = heartScale,
                    color = coralColor.copy(alpha = loopFade)
                )
            }
        }

        if (!message.isNullOrBlank()) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private enum class PillarType { FLAME, LEAF, DUMBBELL }

private data class BrandPillar(
    val rowX: Float,
    val targetStartAngle: Float,
    val popDelayMs: Float,
    val color: Color,
    val type: PillarType
)

private fun DrawScope.drawFlameIcon(color: Color) {
    val path = Path().apply {
        moveTo(3f, -34f)
        cubicTo(3f, -34f, 28f, -10f, 28f, 10f)
        cubicTo(28f, 26f, 15f, 36f, 0f, 36f)
        cubicTo(-15f, 36f, -28f, 26f, -28f, 10f)
        cubicTo(-28f, -2f, -20f, -12f, -13f, -19f)
        cubicTo(-13f, -12f, -9f, -9f, -6f, -10f)
        cubicTo(-4f, -19f, -1f, -27f, 3f, -34f)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawLeafIcon(color: Color, veinColor: Color) {
    val leaf = Path().apply {
        moveTo(-24f, 24f)
        cubicTo(-26f, -6f, -6f, -28f, 26f, -28f)
        cubicTo(28f, 4f, 6f, 28f, -24f, 24f)
        close()
    }
    drawPath(path = leaf, color = color)

    val vein = Path().apply {
        moveTo(-18f, 18f)
        quadraticTo(-2f, 2f, 14f, -14f)
    }
    drawPath(
        path = vein,
        color = veinColor,
        style = Stroke(width = 5.5f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawDumbbellIcon(color: Color) {
    rotate(degrees = -35f, pivot = Offset.Zero) {
        drawRoundRect(
            color = color,
            topLeft = Offset(-32f, -15f),
            size = Size(14f, 30f),
            cornerRadius = CornerRadius(7f, 7f)
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(18f, -15f),
            size = Size(14f, 30f),
            cornerRadius = CornerRadius(7f, 7f)
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(-20f, -5.5f),
            size = Size(40f, 11f),
            cornerRadius = CornerRadius(5.5f, 5.5f)
        )
    }
}

private fun DrawScope.drawCenterHeart(
    cx: Float,
    cy: Float,
    unit: Float,
    heartScale: Float,
    color: Color
) {
    val totalScale = 0.44f * heartScale * unit
    val pivotX = cx
    val pivotY = cy + (264f - 256f) * unit + (312f - 264f) * totalScale
    val capW = 136f * totalScale
    val capH = 248f * totalScale
    val capR = 68f * totalScale
    val topLeft = Offset(pivotX - capW / 2f, pivotY - (312f - 132f) * totalScale)

    rotate(degrees = -45f, pivot = Offset(pivotX, pivotY)) {
        drawRoundRect(
            color = color,
            topLeft = topLeft,
            size = Size(capW, capH),
            cornerRadius = CornerRadius(capR, capR)
        )
    }
    rotate(degrees = 45f, pivot = Offset(pivotX, pivotY)) {
        drawRoundRect(
            color = color,
            topLeft = topLeft,
            size = Size(capW, capH),
            cornerRadius = CornerRadius(capR, capR)
        )
    }
}

private fun easeOutCubic(t: Float): Float = 1f - (1f - t).pow(3)

private fun easeInOutCubic(t: Float): Float =
    if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f

private fun easeOutBack(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * (t - 1f).pow(3) + c1 * (t - 1f).pow(2)
}
