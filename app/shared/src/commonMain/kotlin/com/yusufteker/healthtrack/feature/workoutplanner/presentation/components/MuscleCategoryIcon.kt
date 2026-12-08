package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.MuscleCategory

/**
 * Compact anatomical body-region icon for muscle category chips.
 * Draws a neutral body-part silhouette with the target muscle zone highlighted in [tint].
 */
@Composable
fun MuscleCategoryIcon(
    muscle: MuscleCategory,
    tint: Color,
    modifier: Modifier = Modifier.size(18.dp)
) {
    Canvas(modifier = modifier) {
        val baseTint = tint.copy(alpha = 0.32f)
        when (muscle) {
            MuscleCategory.CHEST -> drawChestIcon(tint, baseTint)
            MuscleCategory.BACK -> drawBackIcon(tint, baseTint)
            MuscleCategory.SHOULDERS -> drawShouldersIcon(tint, baseTint)
            MuscleCategory.BICEPS -> drawBicepsIcon(tint, baseTint)
            MuscleCategory.TRICEPS -> drawTricepsIcon(tint, baseTint)
            MuscleCategory.LEGS -> drawLegsIcon(tint, baseTint)
            MuscleCategory.GLUTES -> drawGlutesIcon(tint, baseTint)
            MuscleCategory.CORE -> drawCoreIcon(tint, baseTint)
            MuscleCategory.FULL_BODY -> drawFullBodyIcon(tint)
            MuscleCategory.CARDIO -> drawCardioIcon(tint)
        }
    }
}

private fun DrawScope.drawChestIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    val torso = Path().apply {
        moveTo(w * 0.36f, h * 0.14f)
        lineTo(w * 0.64f, h * 0.14f)
        lineTo(w * 0.88f, h * 0.30f)
        lineTo(w * 0.74f, h * 0.88f)
        lineTo(w * 0.26f, h * 0.88f)
        lineTo(w * 0.12f, h * 0.30f)
        close()
    }
    drawPath(torso, color = baseTint, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))

    // Left & right pectoral plates
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.23f, h * 0.27f),
        size = Size(w * 0.23f, h * 0.20f),
        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
    )
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.54f, h * 0.27f),
        size = Size(w * 0.23f, h * 0.20f),
        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
    )
}

private fun DrawScope.drawBackIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    val torso = Path().apply {
        moveTo(w * 0.36f, h * 0.12f)
        lineTo(w * 0.64f, h * 0.12f)
        lineTo(w * 0.90f, h * 0.28f)
        lineTo(w * 0.68f, h * 0.88f)
        lineTo(w * 0.32f, h * 0.88f)
        lineTo(w * 0.10f, h * 0.28f)
        close()
    }
    drawPath(torso, color = baseTint, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))

    // V-taper lats wings
    val leftLat = Path().apply {
        moveTo(w * 0.20f, h * 0.30f)
        lineTo(w * 0.46f, h * 0.36f)
        lineTo(w * 0.44f, h * 0.68f)
        lineTo(w * 0.30f, h * 0.58f)
        close()
    }
    val rightLat = Path().apply {
        moveTo(w * 0.80f, h * 0.30f)
        lineTo(w * 0.54f, h * 0.36f)
        lineTo(w * 0.56f, h * 0.68f)
        lineTo(w * 0.70f, h * 0.58f)
        close()
    }
    drawPath(leftLat, color = tint)
    drawPath(rightLat, color = tint)
}

private fun DrawScope.drawShouldersIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    // Head/neck & upper torso outline
    drawCircle(
        color = baseTint,
        radius = w * 0.11f,
        center = Offset(w * 0.5f, h * 0.20f),
        style = Stroke(width = w * 0.07f)
    )
    val torso = Path().apply {
        moveTo(w * 0.26f, h * 0.42f)
        lineTo(w * 0.74f, h * 0.42f)
        lineTo(w * 0.66f, h * 0.88f)
        lineTo(w * 0.34f, h * 0.88f)
        close()
    }
    drawPath(torso, color = baseTint, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))

    // Left & right deltoid caps
    drawOval(
        color = tint,
        topLeft = Offset(w * 0.10f, h * 0.34f),
        size = Size(w * 0.22f, h * 0.24f)
    )
    drawOval(
        color = tint,
        topLeft = Offset(w * 0.68f, h * 0.34f),
        size = Size(w * 0.22f, h * 0.24f)
    )
}

private fun DrawScope.drawBicepsIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    // Flexed arm silhouette
    val arm = Path().apply {
        moveTo(w * 0.20f, h * 0.78f)
        lineTo(w * 0.64f, h * 0.78f)
        lineTo(w * 0.78f, h * 0.52f)
        lineTo(w * 0.66f, h * 0.24f)
        lineTo(w * 0.50f, h * 0.26f)
        lineTo(w * 0.58f, h * 0.50f)
        lineTo(w * 0.26f, h * 0.56f)
        close()
    }
    drawPath(arm, color = baseTint, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))

    // Bicep peak highlight
    drawOval(
        color = tint,
        topLeft = Offset(w * 0.27f, h * 0.44f),
        size = Size(w * 0.30f, h * 0.22f)
    )
}

private fun DrawScope.drawTricepsIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    val arm = Path().apply {
        moveTo(w * 0.26f, h * 0.18f)
        lineTo(w * 0.52f, h * 0.18f)
        lineTo(w * 0.60f, h * 0.54f)
        lineTo(w * 0.78f, h * 0.80f)
        lineTo(w * 0.58f, h * 0.86f)
        lineTo(w * 0.34f, h * 0.56f)
        close()
    }
    drawPath(arm, color = baseTint, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))

    // Rear tricep zone
    drawOval(
        color = tint,
        topLeft = Offset(w * 0.24f, h * 0.26f),
        size = Size(w * 0.22f, h * 0.30f)
    )
}

private fun DrawScope.drawLegsIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    // Waistline
    drawLine(
        color = baseTint,
        start = Offset(w * 0.22f, h * 0.14f),
        end = Offset(w * 0.78f, h * 0.14f),
        strokeWidth = w * 0.08f,
        cap = StrokeCap.Round
    )
    // Left & right quads + calves
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.22f, h * 0.22f),
        size = Size(w * 0.22f, h * 0.42f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.56f, h * 0.22f),
        size = Size(w * 0.22f, h * 0.42f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawRoundRect(
        color = baseTint,
        topLeft = Offset(w * 0.25f, h * 0.66f),
        size = Size(w * 0.16f, h * 0.22f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    drawRoundRect(
        color = baseTint,
        topLeft = Offset(w * 0.59f, h * 0.66f),
        size = Size(w * 0.16f, h * 0.22f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
}

private fun DrawScope.drawGlutesIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    val hips = Path().apply {
        moveTo(w * 0.28f, h * 0.18f)
        lineTo(w * 0.72f, h * 0.18f)
        lineTo(w * 0.84f, h * 0.54f)
        lineTo(w * 0.70f, h * 0.86f)
        lineTo(w * 0.54f, h * 0.86f)
        lineTo(w * 0.50f, h * 0.60f)
        lineTo(w * 0.46f, h * 0.86f)
        lineTo(w * 0.30f, h * 0.86f)
        lineTo(w * 0.16f, h * 0.54f)
        close()
    }
    drawPath(hips, color = baseTint, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))

    drawOval(
        color = tint,
        topLeft = Offset(w * 0.20f, h * 0.34f),
        size = Size(w * 0.28f, h * 0.26f)
    )
    drawOval(
        color = tint,
        topLeft = Offset(w * 0.52f, h * 0.34f),
        size = Size(w * 0.28f, h * 0.26f)
    )
}

private fun DrawScope.drawCoreIcon(tint: Color, baseTint: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = baseTint,
        topLeft = Offset(w * 0.22f, h * 0.14f),
        size = Size(w * 0.56f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
        style = Stroke(width = w * 0.08f)
    )
    // 6-pack abs grid
    val cellW = w * 0.16f
    val cellH = h * 0.14f
    for (row in 0..2) {
        val y = h * (0.25f + row * 0.19f)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.31f, y),
            size = Size(cellW, cellH),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.53f, y),
            size = Size(cellW, cellH),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

private fun DrawScope.drawFullBodyIcon(tint: Color) {
    val w = size.width
    val h = size.height
    drawCircle(
        color = tint,
        radius = w * 0.11f,
        center = Offset(w * 0.5f, h * 0.16f)
    )
    // Shoulders & arms
    drawLine(
        color = tint,
        start = Offset(w * 0.16f, h * 0.36f),
        end = Offset(w * 0.84f, h * 0.36f),
        strokeWidth = w * 0.11f,
        cap = StrokeCap.Round
    )
    // Torso
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.37f, h * 0.31f),
        size = Size(w * 0.26f, h * 0.30f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    // Legs
    drawLine(
        color = tint,
        start = Offset(w * 0.42f, h * 0.58f),
        end = Offset(w * 0.35f, h * 0.88f),
        strokeWidth = w * 0.10f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = tint,
        start = Offset(w * 0.58f, h * 0.58f),
        end = Offset(w * 0.65f, h * 0.88f),
        strokeWidth = w * 0.10f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawCardioIcon(tint: Color) {
    val w = size.width
    val h = size.height
    val heart = Path().apply {
        moveTo(w * 0.50f, h * 0.84f)
        cubicTo(w * 0.12f, h * 0.60f, w * 0.12f, h * 0.22f, w * 0.34f, h * 0.20f)
        cubicTo(w * 0.44f, h * 0.19f, w * 0.50f, h * 0.28f, w * 0.50f, h * 0.34f)
        cubicTo(w * 0.50f, h * 0.28f, w * 0.56f, h * 0.19f, w * 0.66f, h * 0.20f)
        cubicTo(w * 0.88f, h * 0.22f, w * 0.88f, h * 0.60f, w * 0.50f, h * 0.84f)
        close()
    }
    drawPath(heart, color = tint.copy(alpha = 0.22f))
    drawPath(heart, color = tint, style = Stroke(width = w * 0.08f, join = StrokeJoin.Round))

    // ECG pulse line
    val pulse = Path().apply {
        moveTo(w * 0.22f, h * 0.50f)
        lineTo(w * 0.36f, h * 0.50f)
        lineTo(w * 0.44f, h * 0.36f)
        lineTo(w * 0.54f, h * 0.64f)
        lineTo(w * 0.62f, h * 0.50f)
        lineTo(w * 0.78f, h * 0.50f)
    }
    drawPath(pulse, color = tint, style = Stroke(width = w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
