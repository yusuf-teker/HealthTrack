package com.yusufteker.healthtrack.feature.body.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.util.lerp
import com.yusufteker.healthtrack.feature.body.presentation.BodyGender
import com.yusufteker.healthtrack.feature.body.presentation.BodyVisualMode
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import kotlin.math.max

/**
 * Studio-grade 3D-shaded parametric anatomical human figure.
 *
 * Uses classical human anatomical proportions (7.5–7.9 head canon), C1-continuous mirrored Bezier
 * contours, per-limb cylindrical volumetric studio lighting, and real-time morphing across
 * [gender], [heightCm], [weightKg], [bodyFatPercent], and [musclePercent].
 *
 * Supports three interactive visual layers via [visualMode]:
 * - [BodyVisualMode.SCULPT]: Clean 3-point lit 3D studio mannequin with natural anatomical form shading.
 * - [BodyVisualMode.MUSCLE]: Translucent medical muscle-atlas overlay with fiber striations.
 * - [BodyVisualMode.SCAN]: Topographic biometric contour scan with live laser beam & hydration level.
 */
@Composable
fun AnatomicalBodyCanvas(
    gender: BodyGender,
    heightCm: Float,
    weightKg: Float,
    bodyFatPercent: Float,
    musclePercent: Float,
    waterProgress: Float,
    visualMode: BodyVisualMode = BodyVisualMode.SCULPT,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current

    val female by animateFloatAsState(
        targetValue = if (gender == BodyGender.FEMALE) 1f else 0f,
        animationSpec = tween(durationMillis = 380),
        label = "femaleBlend"
    )
    val animHeight by animateFloatAsState(
        targetValue = heightCm,
        animationSpec = tween(durationMillis = 150),
        label = "animHeight"
    )
    val animWeight by animateFloatAsState(
        targetValue = weightKg,
        animationSpec = tween(durationMillis = 150),
        label = "animWeight"
    )
    val animFat by animateFloatAsState(
        targetValue = bodyFatPercent,
        animationSpec = tween(durationMillis = 150),
        label = "animFat"
    )
    val animMuscle by animateFloatAsState(
        targetValue = musclePercent,
        animationSpec = tween(durationMillis = 150),
        label = "animMuscle"
    )
    val animWater by animateFloatAsState(
        targetValue = waterProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 280),
        label = "animWater"
    )
    val muscleOverlayAlpha by animateFloatAsState(
        targetValue = if (visualMode == BodyVisualMode.MUSCLE) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "muscleOverlay"
    )
    val scanOverlayAlpha by animateFloatAsState(
        targetValue = if (visualMode == BodyVisualMode.SCAN) 1f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "scanOverlay"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "bioScanAnim")
    val scanYFraction by infiniteTransition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.94f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanY"
    )

    val primaryAccent = HealthColors.Primary
    val primaryGlow = HealthColors.PrimaryGlow

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas
            val cx = w * 0.5f

            // ── 1. Normalize biometric parameters ────────────────────────────
            val heightM = (animHeight / 100f).coerceAtLeast(1.2f)
            val bmi = animWeight / (heightM * heightM)
            val heightNorm = ((animHeight - 145f) / (210f - 145f)).coerceIn(0f, 1f)
            val bmiF = ((bmi - 22.0f) / 11.0f).coerceIn(-0.45f, 1.35f)
            val fatF = ((animFat - 15.0f) / 22.0f).coerceIn(-0.45f, 1.35f)
            val musF = ((animMuscle - 38.0f) / 14.0f).coerceIn(-0.55f, 1.25f)

            // Vertical scale grounded on pedestal (taller stands visibly higher)
            val bodyH = h * lerp(0.76f, 0.88f, heightNorm)
            val topY = h * 0.045f + (h * 0.88f - bodyH) * 0.84f
            val botY = topY + bodyH

            // Classical anatomical head canon (7.45–7.90 heads tall)
            val headH = bodyH / lerp(7.45f, 7.90f, heightNorm)
            val u = headH * lerp(1.03f, 0.97f, heightNorm)

            // ── 2. Vertical Anatomical Landmarks ─────────────────────────────
            val yCrown = topY
            val yTemple = topY + headH * 0.36f
            val yCheek = topY + headH * 0.60f
            val yJaw = topY + headH * 0.80f
            val yChin = topY + headH * 1.00f

            val yNeckTop = yChin - headH * 0.16f
            val yNeckMid = topY + bodyH * 0.146f
            val yNeckBase = topY + bodyH * 0.167f
            val yTrapMid = topY + bodyH * lerp(0.180f, 0.189f, female)
            val yShoulder = topY + bodyH * lerp(0.205f, 0.214f, female)
            val yDeltPeak = topY + bodyH * lerp(0.234f, 0.240f, female)
            val yArmpit = topY + bodyH * 0.264f
            val yDeltIns = topY + bodyH * 0.276f
            val yChest = topY + bodyH * lerp(0.289f, 0.296f, female)
            val yRib = topY + bodyH * 0.338f
            val yWaist = topY + bodyH * lerp(0.394f, 0.378f, female)
            val yIliac = topY + bodyH * lerp(0.438f, 0.428f, female)
            val yHip = topY + bodyH * lerp(0.480f, 0.484f, female)
            val yCrotch = topY + bodyH * 0.514f

            val yBicep = topY + bodyH * 0.312f
            val yElbow = topY + bodyH * 0.362f
            val yForearmPeak = topY + bodyH * 0.398f
            val yWrist = topY + bodyH * 0.480f
            val yPalm = topY + bodyH * 0.508f
            val yThumb = topY + bodyH * 0.522f
            val yHandTip = topY + bodyH * 0.562f

            val yUpperThigh = topY + bodyH * 0.566f
            val yMidThigh = topY + bodyH * 0.640f
            val yAboveKnee = topY + bodyH * 0.696f
            val yKnee = topY + bodyH * 0.730f
            val yBelowKnee = topY + bodyH * 0.760f
            val yCalfOut = topY + bodyH * 0.800f
            val yCalfIn = topY + bodyH * 0.822f
            val yShinLow = topY + bodyH * 0.884f
            val yAnkle = topY + bodyH * 0.940f
            val yHeel = topY + bodyH * 0.968f
            val yFoot = botY

            // ── 3. Anatomical Half-Widths ────────────────────────────────────
            val posBmi = max(0f, bmiF)
            val posFat = max(0f, fatF)
            val posMus = max(0f, musF)

            val wCranium = u * lerp(0.350f, 0.324f, female) * (1f + posBmi * 0.04f)
            val wCheek = u * lerp(0.336f, 0.308f, female) * (1f + posFat * 0.06f)
            val wJaw = u * lerp(0.270f, 0.220f, female) * (1f + posFat * 0.12f)
            val wChin = u * lerp(0.110f, 0.086f, female)

            val wNeck = u * (lerp(0.222f, 0.175f, female) + musF * 0.034f + posFat * 0.038f).coerceIn(0.15f, 0.31f)
            val wTrap = u * (lerp(0.45f, 0.34f, female) + musF * 0.072f).coerceIn(0.29f, 0.57f)

            val wShoulder = u * (lerp(0.91f, 0.74f, female) + musF * 0.15f + posBmi * 0.06f).coerceIn(0.62f, 1.18f)
            val wChest = u * (lerp(0.73f, 0.59f, female) + musF * 0.11f + bmiF * 0.11f + posFat * 0.06f).coerceIn(0.50f, 1.06f)
            val wRib = u * (lerp(0.64f, 0.52f, female) + musF * 0.06f + bmiF * 0.14f + fatF * 0.10f).coerceIn(0.43f, 1.04f)
            val wWaist = u * (lerp(0.58f, 0.48f, female) + bmiF * 0.17f + fatF * 0.20f - posMus * 0.02f).coerceIn(0.40f, 1.06f)
            val wIliac = u * (lerp(0.63f, 0.64f, female) + bmiF * 0.16f + fatF * 0.18f).coerceIn(0.48f, 1.10f)
            val wHip = u * (lerp(0.69f, 0.75f, female) + bmiF * 0.14f + fatF * 0.14f + posMus * 0.04f).coerceIn(0.56f, 1.12f)

            // Smooth anatomical arm axis (zero lumps or pinching at any BMI)
            val armMass = (1f + musF * lerp(0.24f, 0.14f, female) + bmiF * 0.16f + posFat * 0.13f).coerceIn(0.74f, 1.42f)
            val rDelt = u * lerp(0.182f, 0.132f, female) * (1f + musF * lerp(0.26f, 0.14f, female) + posFat * 0.10f).coerceIn(0.78f, 1.38f)
            val rUpper = u * lerp(0.156f, 0.118f, female) * armMass
            val rElbow = u * lerp(0.126f, 0.098f, female) * (0.86f + armMass * 0.16f)
            val rFore = u * lerp(0.136f, 0.102f, female) * (1f + musF * lerp(0.20f, 0.11f, female) + posFat * 0.09f).coerceIn(0.78f, 1.30f)
            val rWrist = u * lerp(0.086f, 0.068f, female) * (0.90f + posBmi * 0.08f)

            val xShAxis = max(wShoulder - rDelt * 0.22f, wChest + rUpper * 0.92f + u * 0.04f)
            val minWristX = max(wHip, wIliac) + rWrist + u * 0.24f
            val xWrAxis = max(xShAxis + u * 0.24f, minWristX)

            fun armAxisX(y: Float): Float {
                val t = ((y - yShoulder) / (yWrist - yShoulder)).coerceIn(0f, 1.4f)
                val carry = ((y - yElbow) / (yWrist - yElbow)).coerceAtLeast(0f) * u * lerp(0.04f, 0.065f, female)
                return lerp(xShAxis, xWrAxis, t) + carry
            }

            val xDeltAx = armAxisX(yDeltPeak)
            val xInsAx = armAxisX(yDeltIns)
            val xBicepAx = armAxisX(yBicep)
            val xElbowAx = armAxisX(yElbow)
            val xForeAx = armAxisX(yForearmPeak)
            val xWristAx = armAxisX(yWrist)
            val xHandAx = xWristAx + u * 0.05f

            // Legs
            val wThighOut = u * (lerp(0.69f, 0.75f, female) + bmiF * 0.14f + fatF * 0.14f + musF * 0.07f).coerceIn(0.56f, 1.12f)
            val wMidThighOut = wThighOut * lerp(0.87f, 0.85f, female)
            val wKneeOut = u * (lerp(0.48f, 0.46f, female) + bmiF * 0.065f + posFat * 0.055f).coerceIn(0.40f, 0.67f)
            val wCalfOut = u * (lerp(0.51f, 0.47f, female) + musF * 0.07f + bmiF * 0.06f + posFat * 0.045f).coerceIn(0.40f, 0.71f)
            val wAnkleOut = u * (lerp(0.365f, 0.335f, female) + posBmi * 0.025f).coerceIn(0.30f, 0.45f)
            val wFootOut = u * lerp(0.49f, 0.43f, female)

            val crotchHalf = u * (lerp(0.072f, 0.088f, female) - posFat * 0.04f - posBmi * 0.025f).coerceIn(0.024f, 0.11f)
            val wThighIn = u * (lerp(0.115f, 0.130f, female) - fatF * 0.068f - bmiF * 0.058f - musF * 0.025f).coerceIn(0.022f, 0.19f)
            val wMidThighIn = u * (lerp(0.165f, 0.172f, female) - fatF * 0.062f - bmiF * 0.048f - musF * 0.02f).coerceIn(0.045f, 0.24f)
            val wKneeIn = u * (lerp(0.162f, 0.155f, female) - posFat * 0.04f - posBmi * 0.03f).coerceIn(0.080f, 0.21f)
            val wCalfIn = u * (lerp(0.150f, 0.160f, female) - musF * 0.04f - posFat * 0.035f).coerceIn(0.070f, 0.21f)
            val wAnkleIn = u * (lerp(0.205f, 0.195f, female) - posBmi * 0.02f).coerceIn(0.14f, 0.24f)
            val wFootIn = u * lerp(0.155f, 0.148f, female)

            // ── 4. Build Exact Mirrored C1-Continuous Body & Head Paths ──────
            val rightCubics = listOf(
                // Neck -> trapezius -> deltoid top
                CubicSeg(wNeck * 0.94f, yNeckMid, wNeck * 1.00f, yNeckBase + bodyH * 0.004f, wTrap, yTrapMid),
                CubicSeg(lerp(wTrap, wShoulder, 0.56f), lerp(yTrapMid, yShoulder, 0.46f), wShoulder * 0.92f, yShoulder - bodyH * 0.012f, wShoulder, yShoulder),
                // Deltoid cap -> insertion
                CubicSeg(xDeltAx + rDelt * 1.15f, yShoulder + bodyH * 0.012f, xDeltAx + rDelt * 1.10f, yDeltPeak + bodyH * 0.018f, xInsAx + rUpper * 0.98f, yDeltIns),
                // Upper arm -> elbow
                CubicSeg(xBicepAx + rUpper * 1.00f, yBicep, xElbowAx + rElbow * 1.02f, yElbow - bodyH * 0.020f, xElbowAx + rElbow * 0.96f, yElbow),
                // Forearm -> wrist
                CubicSeg(xForeAx + rFore * 1.10f, yForearmPeak - bodyH * 0.010f, xForeAx + rFore * 0.98f, yForearmPeak + bodyH * 0.028f, xWristAx + rWrist * 0.96f, yWrist),
                // Hand outer -> fingertips
                CubicSeg(xHandAx + rWrist * 1.10f, yPalm, xHandAx + rWrist * 1.02f, yThumb + bodyH * 0.010f, xHandAx + rWrist * 0.50f, yHandTip - bodyH * 0.006f),
                CubicSeg(xHandAx + rWrist * 0.24f, yHandTip + bodyH * 0.004f, xHandAx - rWrist * 0.16f, yHandTip + bodyH * 0.004f, xHandAx - rWrist * 0.42f, yHandTip - bodyH * 0.014f),
                // Inner fingers -> thumb -> inner wrist
                CubicSeg(xHandAx - rWrist * 0.48f, yThumb + bodyH * 0.010f, xHandAx - rWrist * 0.64f, yThumb + bodyH * 0.010f, xHandAx - rWrist * 1.04f, yThumb + bodyH * 0.002f),
                CubicSeg(xHandAx - rWrist * 1.20f, yThumb - bodyH * 0.008f, xHandAx - rWrist * 1.06f, yPalm - bodyH * 0.004f, xWristAx - rWrist * 0.92f, yWrist),
                // Inner forearm -> inner elbow
                CubicSeg(xForeAx - rFore * 0.86f, yForearmPeak + bodyH * 0.028f, xForeAx - rFore * 0.96f, yForearmPeak - bodyH * 0.010f, xElbowAx - rElbow * 0.92f, yElbow),
                // Inner bicep -> armpit
                CubicSeg(xBicepAx - rUpper * 0.94f, yBicep + bodyH * 0.008f, lerp(wChest, xBicepAx - rUpper * 0.80f, 0.35f), yArmpit + bodyH * 0.024f, wChest, yArmpit),
                // Chest/lats -> rib -> waist
                CubicSeg(wChest * 1.02f, yChest, wRib * 1.00f, yRib + bodyH * 0.014f, wWaist, yWaist),
                // Waist -> iliac -> hip (vertical tangent into hip for silky smooth silhouette)
                CubicSeg(wWaist, yWaist + bodyH * 0.032f, wHip, yIliac + bodyH * 0.012f, wHip, yHip),
                // Outer hip -> thigh -> knee
                CubicSeg(wHip, yHip + bodyH * 0.038f, wThighOut * 1.01f, yUpperThigh, wMidThighOut, yMidThigh),
                CubicSeg(wMidThighOut * 0.93f, yAboveKnee, wKneeOut * 1.02f, yKnee - bodyH * 0.018f, wKneeOut, yKnee),
                // Outer knee -> calf -> ankle
                CubicSeg(wKneeOut * 0.98f, yBelowKnee, wCalfOut * 1.04f, yCalfOut - bodyH * 0.004f, wCalfOut * 0.96f, yCalfOut + bodyH * 0.030f),
                CubicSeg(wCalfOut * 0.84f, yShinLow, wAnkleOut * 1.03f, yAnkle - bodyH * 0.020f, wAnkleOut, yAnkle),
                // Outer foot & flat grounded sole
                CubicSeg(wAnkleOut * 1.08f, yHeel, wFootOut * 1.04f, yFoot - bodyH * 0.012f, wFootOut, yFoot - bodyH * 0.003f),
                CubicSeg(wFootOut * 0.86f, yFoot + bodyH * 0.003f, wFootIn * 1.35f, yFoot + bodyH * 0.003f, wFootIn, yFoot - bodyH * 0.003f),
                // Inner foot -> inner ankle
                CubicSeg(wFootIn * 0.94f, yFoot - bodyH * 0.013f, wAnkleIn * 0.96f, yHeel, wAnkleIn, yAnkle),
                // Inner ankle -> medial gastrocnemius -> inner knee
                CubicSeg(wAnkleIn * 0.94f, yShinLow, wCalfIn * 0.90f, yCalfIn + bodyH * 0.016f, wCalfIn, yCalfIn - bodyH * 0.014f),
                CubicSeg(wCalfIn * 1.05f, yBelowKnee, wKneeIn * 0.96f, yKnee + bodyH * 0.014f, wKneeIn, yKnee),
                // Inner knee -> inner thigh -> U-arch crotch
                CubicSeg(wKneeIn * 1.03f, yAboveKnee, wMidThighIn * 0.96f, yMidThigh, wThighIn, yUpperThigh),
                CubicSeg(wThighIn * 0.86f, yCrotch + bodyH * 0.024f, crotchHalf * 1.15f, yCrotch + bodyH * 0.004f, 0f, yCrotch)
            )

            val startX = wNeck * 1.00f
            val startY = yNeckTop
            val bodyPath = Path().apply {
                moveTo(cx + startX, startY)
                for (seg in rightCubics) {
                    cubicTo(cx + seg.c1x, seg.c1y, cx + seg.c2x, seg.c2y, cx + seg.ex, seg.ey)
                }
                // Mirror left half cleanly in exact reverse order
                var prevX = startX
                var prevY = startY
                val starts = ArrayList<Pair<Float, Float>>(rightCubics.size)
                for (seg in rightCubics) {
                    starts.add(prevX to prevY)
                    prevX = seg.ex
                    prevY = seg.ey
                }
                for (i in rightCubics.lastIndex downTo 0) {
                    val seg = rightCubics[i]
                    val (p0x, p0y) = starts[i]
                    cubicTo(cx - seg.c2x, seg.c2y, cx - seg.c1x, seg.c1y, cx - p0x, p0y)
                }
                close()
            }

            val headPath = Path().apply {
                moveTo(cx, yCrown)
                cubicTo(cx + wCranium * 0.60f, yCrown, cx + wCranium, yCrown + headH * 0.14f, cx + wCranium, yTemple)
                cubicTo(cx + wCranium, yCheek - headH * 0.08f, cx + wCheek, yCheek, cx + wCheek * 0.96f, yCheek + headH * 0.10f)
                cubicTo(cx + wJaw * 1.03f, yJaw - headH * 0.05f, cx + wJaw, yJaw + headH * 0.04f, cx + wChin * 1.65f, yChin - headH * 0.06f)
                cubicTo(cx + wChin * 0.92f, yChin, cx + wChin * 0.40f, yChin + headH * 0.015f, cx, yChin + headH * 0.015f)
                cubicTo(cx - wChin * 0.40f, yChin + headH * 0.015f, cx - wChin * 0.92f, yChin, cx - wChin * 1.65f, yChin - headH * 0.06f)
                cubicTo(cx - wJaw, yJaw + headH * 0.04f, cx - wJaw * 1.03f, yJaw - headH * 0.05f, cx - wCheek * 0.96f, yCheek + headH * 0.10f)
                cubicTo(cx - wCheek, yCheek, cx - wCranium, yCheek - headH * 0.08f, cx - wCranium, yTemple)
                cubicTo(cx - wCranium, yCrown + headH * 0.14f, cx - wCranium * 0.60f, yCrown, cx, yCrown)
                close()
            }

            fun earPath(sign: Float): Path = Path().apply {
                val ex = cx + sign * wCheek * 0.94f
                val ew = sign * u * 0.044f
                val et = yCheek - headH * 0.06f
                val eb = yJaw - headH * 0.04f
                moveTo(ex, et)
                cubicTo(ex + ew * 1.1f, et - headH * 0.01f, ex + ew * 1.15f, et + headH * 0.11f, ex + ew * 0.65f, eb)
                cubicTo(ex + ew * 0.25f, eb + headH * 0.04f, ex, eb + headH * 0.01f, ex, eb - headH * 0.04f)
                close()
            }

            // ── 5. Studio Lighting Material Palette ──────────────────────────
            val baseTop = if (isDark) Color(0xFF72849C) else Color(0xFFCEDBE9)
            val baseMid = if (isDark) Color(0xFF4A5B72) else Color(0xFFA7B9CE)
            val baseBot = if (isDark) Color(0xFF2B374A) else Color(0xFF7F95B0)
            val litColor = if (isDark) Color(0xFFE8F1FC) else Color(0xFFFFFFFF)
            val aoColor = if (isDark) Color(0xFF090F1B) else Color(0xFF2E3C50)
            val rimColor = if (isDark) primaryGlow else primaryAccent
            val specColor = Color.White

            val musDef = (0.58f + musF * 0.35f - fatF * 0.55f).coerceIn(0.06f, 1.0f)
            val abDef = (0.82f + musF * 0.25f - fatF * 1.05f).coerceIn(0f, 1.0f)
            val fatSoft = ((animFat - 20f) / 20f).coerceIn(0f, 1.0f)

            // ── 6. Studio Backdrop Aura, Height Calibration & 3D Turntable ───
            drawSoftEllipseGlow(
                cx = cx,
                cy = topY + bodyH * 0.42f,
                rx = bodyH * 0.48f,
                ry = bodyH * 0.48f,
                color = primaryGlow,
                alpha = if (isDark) 0.17f else 0.11f
            )

            // Subtle side height calibration scale
            val tickColor = primaryGlow.copy(alpha = if (isDark) 0.30f else 0.28f)
            val rulerX = (cx - max(wShoulder, xHandAx) - u * 0.52f).coerceAtLeast(10f)
            for (i in 0..10) {
                val ty = lerp(topY, botY, i / 10f)
                val isMajor = i % 5 == 0
                val tLen = if (isMajor) 12f else 6f
                drawLine(
                    color = if (isMajor) tickColor.copy(alpha = 0.50f) else tickColor.copy(alpha = 0.22f),
                    start = Offset(rulerX, ty),
                    end = Offset(rulerX + tLen, ty),
                    strokeWidth = if (isMajor) 1.5f else 1f,
                    cap = StrokeCap.Round
                )
            }

            // 3D Biometric Turntable Pedestal
            val pedY = botY + 3f
            val pedRx = max(wShoulder * 1.32f, u * 1.15f)
            val pedRy = (bodyH * 0.036f).coerceIn(12f, 22f)
            drawSoftEllipseGlow(cx, pedY + 2f, pedRx * 1.15f, pedRy * 1.35f, primaryGlow, if (isDark) 0.28f else 0.18f)
            drawOval(
                color = primaryGlow.copy(alpha = if (isDark) 0.46f else 0.36f),
                topLeft = Offset(cx - pedRx, pedY - pedRy * 0.72f),
                size = Size(pedRx * 2f, pedRy * 1.44f),
                style = Stroke(width = 1.4f)
            )
            drawOval(
                color = Color(0xFF38BDF8).copy(alpha = if (isDark) 0.28f else 0.22f),
                topLeft = Offset(cx - pedRx * 0.72f, pedY - pedRy * 0.48f),
                size = Size(pedRx * 1.44f, pedRy * 0.96f),
                style = Stroke(
                    width = 1.0f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
            )

            // Grounded Foot Contact Shadows (gives physical weight on the turntable!)
            val footCxR = cx + (wFootOut + wFootIn) * 0.50f
            val footCxL = cx - (wFootOut + wFootIn) * 0.50f
            val footRx = (wFootOut - wFootIn) * 0.72f
            val shadowAlpha = if (isDark) 0.58f else 0.24f
            drawSoftEllipseGlow(footCxL, botY + 1f, footRx, 6.5f, Color.Black, shadowAlpha)
            drawSoftEllipseGlow(footCxR, botY + 1f, footRx, 6.5f, Color.Black, shadowAlpha)

            // ── 7. Render Sculpted Body Base + Local 3D Volumetric Shading ───
            val bodyBaseBrush = Brush.verticalGradient(
                colors = listOf(baseTop, baseMid, baseBot),
                startY = topY,
                endY = botY
            )
            drawPath(path = bodyPath, brush = bodyBaseBrush)

            clipPath(path = bodyPath, clipOp = ClipOp.Intersect) {
                // 7a. Torso 3D cylindrical form shading
                drawSoftEllipseGlow(cx - wChest * 0.18f, yChest + bodyH * 0.02f, wChest * 0.95f, bodyH * 0.17f, litColor, if (isDark) 0.50f else 0.68f)
                drawSoftEllipseGlow(cx - wWaist * 0.16f, yIliac, wHip * 0.88f, bodyH * 0.13f, litColor, if (isDark) 0.34f else 0.50f)
                drawSoftEllipseGlow(cx + wChest * 0.88f, yRib, wChest * 0.62f, bodyH * 0.22f, aoColor, if (isDark) 0.50f else 0.28f)
                drawSoftEllipseGlow(cx - wChest * 1.05f, yRib, wChest * 0.34f, bodyH * 0.20f, aoColor, if (isDark) 0.20f else 0.12f)

                // 7b. Under-chin cast shadow onto neck + neck key light
                drawSoftEllipseGlow(cx, yChin + headH * 0.06f, wNeck * 1.25f, headH * 0.22f, aoColor, if (isDark) 0.58f else 0.30f)
                drawSoftEllipseGlow(cx - wNeck * 0.22f, yNeckMid + bodyH * 0.008f, wNeck * 0.48f, bodyH * 0.025f, litColor, 0.30f)

                // 7c. Clavicle & suprasternal notch
                val clavVis = 1f - fatSoft * 0.6f
                drawSoftEllipseGlow(cx, yNeckBase + bodyH * 0.008f, u * 0.13f, bodyH * 0.012f, aoColor, 0.26f * clavVis)
                for (sign in listOf(-1f, 1f)) {
                    drawSoftEllipseGlow(cx + sign * wShoulder * 0.36f, yNeckBase + bodyH * 0.020f, wShoulder * 0.32f, bodyH * 0.009f, aoColor, 0.19f * clavVis, sign * 6f)
                    drawSoftEllipseGlow(cx + sign * wShoulder * 0.36f, yNeckBase + bodyH * 0.010f, wShoulder * 0.30f, bodyH * 0.006f, specColor, (if (sign < 0) 0.28f else 0.16f) * clavVis, sign * 6f)
                }

                // 7d. Chest / Pectorals (male) vs sculpted athletic bust contour (female)
                val pecBot = yChest + bodyH * lerp(0.018f, 0.030f, female)
                val maleWeight = (1f - female).coerceIn(0f, 1f)
                val femaleWeight = female.coerceIn(0f, 1f)
                for (sign in listOf(-1f, 1f)) {
                    val lightBias = if (sign < 0) 1.15f else 0.76f
                    if (maleWeight > 0.01f) {
                        drawSoftEllipseGlow(
                            cx + sign * wChest * 0.42f, lerp(yShoulder, pecBot, 0.52f),
                            wChest * 0.44f, bodyH * 0.044f, litColor,
                            (0.28f + musDef * 0.20f) * lightBias * maleWeight
                        )
                        drawSoftEllipseGlow(
                            cx + sign * wChest * 0.44f, pecBot + bodyH * 0.010f,
                            wChest * 0.42f, bodyH * 0.014f, aoColor,
                            (0.28f + musDef * 0.22f) * (1f - fatSoft * 0.25f) * maleWeight,
                            -sign * 6f
                        )
                    }
                    if (femaleWeight > 0.01f) {
                        val bx = cx + sign * wChest * 0.40f
                        val by = yChest + bodyH * 0.004f
                        val brx = wChest * 0.42f
                        val bry = bodyH * 0.044f * (1f + posFat * 0.12f)
                        drawSoftEllipseGlow(bx - u * 0.04f, by - bry * 0.22f, brx * 0.92f, bry * 0.80f, litColor, 0.34f * lightBias * femaleWeight)
                        drawSoftEllipseGlow(bx, by + bry * 0.58f, brx * 0.88f, bry * 0.32f, aoColor, (if (isDark) 0.26f else 0.16f) * femaleWeight, -sign * 7f)
                    }
                }
                val sternumAlpha = (0.11f + musDef * 0.08f) * (1f - fatSoft * 0.7f) * lerp(1f, 0.72f, female)
                drawSoftEllipseGlow(cx, lerp(yShoulder, pecBot, 0.62f), u * 0.14f, bodyH * 0.036f, aoColor, sternumAlpha)

                // 7e. Abdomen & Core (soft sculpted abs at low fat, natural rounded belly at high fat)
                val yNavel = lerp(yWaist, yIliac, 0.46f)
                drawSoftEllipseGlow(cx, yNavel, u * 0.048f, u * 0.064f, aoColor, if (isDark) 0.34f else 0.20f)
                if (abDef > 0.08f) {
                    val abW = wWaist * lerp(0.36f, 0.30f, female)
                    val abTop = pecBot + bodyH * 0.026f
                    val abBot = yNavel + bodyH * 0.020f
                    drawSoftEllipseGlow(cx, (abTop + abBot) * 0.5f, u * 0.075f, (abBot - abTop) * 0.52f, aoColor, 0.16f * abDef)
                    for (sign in listOf(-1f, 1f)) {
                        val lightBias = if (sign < 0) 1.15f else 0.72f
                        drawSoftEllipseGlow(cx + sign * abW * 1.12f, (abTop + abBot) * 0.52f, u * 0.11f, (abBot - abTop) * 0.55f, aoColor, 0.24f * abDef)
                        for (row in 0..2) {
                            val ry = lerp(abTop + bodyH * 0.014f, abBot - bodyH * 0.010f, row / 2f)
                            drawSoftEllipseGlow(cx + sign * abW * 0.50f, ry, abW * 0.42f, bodyH * 0.018f, litColor, 0.24f * abDef * lightBias)
                            drawSoftEllipseGlow(cx + sign * abW * 0.50f, ry + bodyH * 0.013f, abW * 0.36f, bodyH * 0.008f, aoColor, 0.14f * abDef)
                        }
                        drawSoftEllipseGlow(cx + sign * wIliac * 0.42f, yHip - bodyH * 0.010f, wIliac * 0.34f, bodyH * 0.011f, aoColor, 0.22f * abDef, sign * 34f)
                    }
                }
                if (fatSoft > 0.08f) {
                    drawSoftEllipseGlow(cx - wWaist * 0.10f, yWaist + bodyH * 0.022f, wWaist * 0.72f, bodyH * 0.075f, litColor, 0.22f * fatSoft)
                    drawSoftEllipseGlow(cx, yIliac + bodyH * 0.036f, wIliac * 0.76f, bodyH * 0.026f, aoColor, 0.32f * fatSoft)
                }

                // 7f. Local Cylindrical Arm Shading (each arm lit individually)
                for (sign in listOf(-1f, 1f)) {
                    drawSoftEllipseGlow(cx + sign * wChest * 0.95f, yArmpit + bodyH * 0.008f, u * 0.18f, bodyH * 0.032f, aoColor, if (isDark) 0.42f else 0.22f)
                    val dxDelt = cx + sign * (xDeltAx + rDelt * 0.10f)
                    drawSoftEllipseGlow(dxDelt - u * 0.05f, yDeltPeak - bodyH * 0.006f, rDelt * 0.95f, bodyH * 0.040f, litColor, if (sign < 0) 0.48f else 0.30f)
                    drawSoftEllipseGlow(dxDelt + u * 0.06f, yDeltIns, rDelt * 0.85f, bodyH * 0.020f, aoColor, 0.25f + musDef * 0.14f)

                    val ux = cx + sign * xBicepAx
                    drawSoftEllipseGlow(ux - rUpper * 0.24f, yBicep, rUpper * 0.78f, bodyH * 0.056f, litColor, if (sign < 0) 0.42f else 0.28f, -sign * 8f)
                    drawSoftEllipseGlow(ux + rUpper * 0.45f, yBicep, rUpper * 0.58f, bodyH * 0.055f, aoColor, if (sign < 0) 0.28f else 0.42f, -sign * 8f)

                    val fx = cx + sign * (xForeAx + xWristAx) * 0.50f
                    val fy = lerp(yElbow, yWrist, 0.45f)
                    drawSoftEllipseGlow(fx - rFore * 0.22f, fy, rFore * 0.72f, bodyH * 0.068f, litColor, if (sign < 0) 0.40f else 0.26f, -sign * 9f)
                    drawSoftEllipseGlow(fx + rFore * 0.42f, fy, rFore * 0.56f, bodyH * 0.068f, aoColor, if (sign < 0) 0.26f else 0.40f, -sign * 9f)
                    drawSoftEllipseGlow(cx + sign * xHandAx - rWrist * 0.15f, yPalm + bodyH * 0.015f, rWrist * 0.85f, bodyH * 0.036f, litColor, if (sign < 0) 0.30f else 0.20f)
                }

                // 7g. Local Cylindrical Leg Shading
                for (sign in listOf(-1f, 1f)) {
                    val thCx = cx + sign * (wThighOut + wThighIn) * 0.50f
                    val thR = (wThighOut - wThighIn) * 0.50f
                    val knCx = cx + sign * (wKneeOut + wKneeIn) * 0.50f
                    val cfCx = cx + sign * (wCalfOut + wCalfIn) * 0.50f
                    val cfR = (wCalfOut - wCalfIn) * 0.50f
                    val akCx = cx + sign * (wAnkleOut + wAnkleIn) * 0.50f

                    drawSoftEllipseGlow(thCx - thR * 0.22f, yMidThigh - bodyH * 0.015f, thR * 0.75f, bodyH * 0.115f, litColor, if (sign < 0) 0.46f else 0.34f, sign * 5f)
                    drawSoftEllipseGlow(cx + sign * wThighIn * 0.95f, yUpperThigh + bodyH * 0.02f, thR * 0.52f, bodyH * 0.105f, aoColor, if (isDark) 0.40f else 0.20f)
                    if (sign > 0f) {
                        drawSoftEllipseGlow(cx + wThighOut * 0.92f, yMidThigh, thR * 0.48f, bodyH * 0.115f, aoColor, if (isDark) 0.42f else 0.20f)
                    }

                    // Kneecap (patella)
                    drawSoftEllipseGlow(knCx - u * 0.03f, yKnee - bodyH * 0.005f, u * 0.13f, bodyH * 0.020f, litColor, 0.34f)
                    drawSoftEllipseGlow(knCx, yKnee + bodyH * 0.016f, u * 0.14f, bodyH * 0.012f, aoColor, if (isDark) 0.30f else 0.16f)

                    // Lower leg (shin specular + calf shadow)
                    drawSoftEllipseGlow(cfCx - cfR * 0.20f, lerp(yKnee, yAnkle, 0.46f), cfR * 0.64f, bodyH * 0.105f, litColor, if (sign < 0) 0.42f else 0.30f)
                    drawSoftEllipseGlow(cfCx + cfR * 0.48f, lerp(yKnee, yAnkle, 0.48f), cfR * 0.55f, bodyH * 0.105f, aoColor, if (sign < 0) 0.26f else 0.40f)
                    drawSoftEllipseGlow(akCx - u * 0.02f, yHeel + bodyH * 0.010f, u * 0.16f, bodyH * 0.022f, litColor, 0.32f)
                }

                // ── 8. Interactive Mode: MUSCLE ANATOMY Layer ────────────────
                if (muscleOverlayAlpha > 0.01f) {
                    val mCore = if (isDark) Color(0xFFFB7185) else Color(0xFFE11D48)
                    val mDeep = Color(0xFFBE123C)
                    val mFiber = if (isDark) Color(0xFFFDA4AF) else Color(0xFFFFE4E6)
                    val mStr = (0.48f + musDef * 0.35f).coerceIn(0.38f, 0.84f) * muscleOverlayAlpha

                    for (sign in listOf(-1f, 1f)) {
                        // Trapezius
                        drawSoftEllipseGlow(cx + sign * wTrap * 0.72f, yTrapMid + bodyH * 0.008f, wTrap * 0.42f, bodyH * 0.022f, mCore, mStr * 0.55f, sign * 18f)
                        // Pectorals + anatomical fan striations
                        drawSoftEllipseGlow(cx + sign * wChest * 0.46f, lerp(yShoulder, pecBot, 0.54f), wChest * 0.46f, bodyH * 0.045f, mCore, mStr * 0.78f, -sign * 8f)
                        for (f in 0..3) {
                            val fy = lerp(yShoulder + bodyH * 0.016f, pecBot + bodyH * 0.004f, f / 3f)
                            val fiberPath = Path().apply {
                                moveTo(cx + sign * u * 0.08f, fy)
                                quadraticTo(cx + sign * wChest * 0.48f, fy + bodyH * 0.008f, cx + sign * wChest * 0.86f, yArmpit - bodyH * 0.004f + f * 2.2f)
                            }
                            drawPath(fiberPath, mFiber.copy(alpha = mStr * 0.42f), style = Stroke(width = 1.0f, cap = StrokeCap.Round))
                        }
                        // Deltoids
                        drawSoftEllipseGlow(cx + sign * (xDeltAx + rDelt * 0.05f), yDeltPeak + bodyH * 0.004f, rDelt * 0.95f, bodyH * 0.044f, mCore, mStr * 0.74f, sign * 12f)
                        // Biceps & Forearms
                        drawSoftEllipseGlow(cx + sign * xBicepAx, yBicep, rUpper * 0.74f, bodyH * 0.046f, mCore, mStr * 0.62f, -sign * 8f)
                        drawSoftEllipseGlow(cx + sign * xForeAx, yForearmPeak + bodyH * 0.010f, rFore * 0.66f, bodyH * 0.044f, mCore, mStr * 0.50f, -sign * 10f)
                        // Rectus abdominis
                        val abW = wWaist * 0.34f
                        val abTop = pecBot + bodyH * 0.032f
                        val abBot = yNavel + bodyH * 0.020f
                        for (row in 0..2) {
                            val ry = lerp(abTop, abBot, row / 2f)
                            drawSoftEllipseGlow(cx + sign * abW * 0.50f, ry, abW * 0.44f, bodyH * 0.019f, mCore, mStr * 0.66f)
                        }
                        // Obliques
                        drawSoftEllipseGlow(cx + sign * wWaist * 0.78f, lerp(yRib, yIliac, 0.52f), wWaist * 0.24f, bodyH * 0.058f, mDeep, mStr * 0.52f, sign * 10f)
                        // Quadriceps + longitudinal striations
                        val thCx = cx + sign * (wThighOut + wThighIn) * 0.50f
                        val thR = (wThighOut - wThighIn) * 0.50f
                        val knCx = cx + sign * (wKneeOut + wKneeIn) * 0.50f
                        drawSoftEllipseGlow(thCx, yMidThigh - bodyH * 0.012f, thR * 0.76f, bodyH * 0.106f, mCore, mStr * 0.74f, sign * 5f)
                        for (f in -1..1) {
                            drawLine(
                                color = mFiber.copy(alpha = mStr * 0.36f),
                                start = Offset(thCx + f * thR * 0.28f, yHip + bodyH * 0.035f),
                                end = Offset(knCx + f * u * 0.06f, yAboveKnee),
                                strokeWidth = 1.0f,
                                cap = StrokeCap.Round
                            )
                        }
                        // Calves
                        val cfCx = cx + sign * (wCalfOut + wCalfIn) * 0.50f
                        val cfR = (wCalfOut - wCalfIn) * 0.50f
                        drawSoftEllipseGlow(cfCx, yCalfOut + bodyH * 0.012f, cfR * 0.68f, bodyH * 0.054f, mCore, mStr * 0.64f)
                    }
                }

                // ── 9. Interactive Mode: BIO-SCAN Layer ──────────────────────
                if (scanOverlayAlpha > 0.01f) {
                    // Internal hydration level aura rising from feet
                    val waterTopY = lerp(botY, topY + bodyH * 0.18f, animWater)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.28f * scanOverlayAlpha),
                                Color(0xFF0284C7).copy(alpha = 0.14f * scanOverlayAlpha)
                            ),
                            startY = waterTopY,
                            endY = botY
                        ),
                        topLeft = Offset(0f, waterTopY),
                        size = Size(w, (botY - waterTopY).coerceAtLeast(0f))
                    )
                    // Curved 3D topographic contour rings
                    val contourSpan = wShoulder * 1.9f
                    for (i in 0..24) {
                        val ty = lerp(yNeckBase, botY - bodyH * 0.03f, i / 24f)
                        val ringPath = Path().apply {
                            moveTo(cx - contourSpan, ty)
                            quadraticTo(cx, ty + 6.5f, cx + contourSpan, ty)
                        }
                        drawPath(
                            path = ringPath,
                            color = primaryGlow.copy(alpha = 0.28f * scanOverlayAlpha),
                            style = Stroke(width = 1.0f)
                        )
                    }
                    // Animated laser scan beam with trailing glow
                    val beamY = lerp(topY + bodyH * 0.04f, botY - bodyH * 0.02f, scanYFraction)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                primaryGlow.copy(alpha = 0.30f * scanOverlayAlpha),
                                Color.Transparent
                            ),
                            startY = beamY - 20f,
                            endY = beamY + 20f
                        ),
                        topLeft = Offset(cx - contourSpan, beamY - 20f),
                        size = Size(contourSpan * 2f, 40f)
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                primaryGlow.copy(alpha = 0.85f * scanOverlayAlpha),
                                Color.White.copy(alpha = 0.95f * scanOverlayAlpha),
                                primaryGlow.copy(alpha = 0.85f * scanOverlayAlpha),
                                Color.Transparent
                            ),
                            startX = cx - contourSpan,
                            endX = cx + contourSpan
                        ),
                        start = Offset(cx - contourSpan, beamY),
                        end = Offset(cx + contourSpan, beamY),
                        strokeWidth = 2.0f
                    )
                }
            }

            // Crisp Studio Fresnel Rim Contour on Body
            val rimStrokeBrush = Brush.linearGradient(
                colors = listOf(
                    specColor.copy(alpha = if (isDark) 0.50f else 0.78f),
                    baseMid.copy(alpha = 0.16f),
                    rimColor.copy(alpha = if (isDark) 0.78f else 0.52f)
                ),
                start = Offset(cx - xHandAx, topY),
                end = Offset(cx + xHandAx, topY + bodyH * 0.15f)
            )
            drawPath(
                path = bodyPath,
                brush = rimStrokeBrush,
                style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // ── 10. Sculpted Ears & Head with 3D Cranial Lighting ────────────
            drawPath(path = earPath(-1f), color = baseTop)
            drawPath(path = earPath(1f), color = baseMid)
            drawPath(path = headPath, brush = bodyBaseBrush)

            clipPath(path = headPath, clipOp = ClipOp.Intersect) {
                drawSoftEllipseGlow(cx - wCranium * 0.26f, yTemple - headH * 0.04f, wCranium * 0.82f, headH * 0.42f, litColor, if (isDark) 0.62f else 0.80f)
                drawSoftEllipseGlow(cx + wCranium * 0.72f, yCheek + headH * 0.04f, wCranium * 0.68f, headH * 0.54f, aoColor, if (isDark) 0.56f else 0.28f)
                drawSoftEllipseGlow(cx, yCheek - headH * 0.02f, wCheek * 0.64f, headH * 0.13f, aoColor, if (isDark) 0.22f else 0.11f)
                drawSoftEllipseGlow(cx - u * 0.02f, yCheek + headH * 0.08f, u * 0.065f, headH * 0.16f, specColor, 0.26f)
                drawSoftEllipseGlow(cx - u * 0.03f, yChin - headH * 0.06f, wChin * 1.05f, headH * 0.08f, litColor, 0.24f)
                drawSoftEllipseGlow(cx + wCranium * 0.96f, yTemple + headH * 0.12f, wCranium * 0.18f, headH * 0.38f, rimColor, if (isDark) 0.44f else 0.22f)
            }

            drawPath(
                path = headPath,
                brush = rimStrokeBrush,
                style = Stroke(width = 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

private data class CubicSeg(
    val c1x: Float,
    val c1y: Float,
    val c2x: Float,
    val c2y: Float,
    val ex: Float,
    val ey: Float
)

/**
 * Hardware-accelerated elliptical radial gradient for smooth 3D volumetric shading across all KMP targets.
 */
private fun DrawScope.drawSoftEllipseGlow(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    color: Color,
    alpha: Float,
    rotationDeg: Float = 0f
) {
    val clamped = alpha.coerceIn(0f, 1f)
    if (clamped <= 0.005f || rx <= 0.5f || ry <= 0.5f) return
    withTransform({
        translate(left = cx, top = cy)
        if (rotationDeg != 0f) rotate(degrees = rotationDeg, pivot = Offset.Zero)
        scale(scaleX = rx, scaleY = ry, pivot = Offset.Zero)
    }) {
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to color.copy(alpha = clamped),
                0.48f to color.copy(alpha = clamped * 0.50f),
                1.0f to Color.Transparent,
                center = Offset.Zero,
                radius = 1f
            ),
            radius = 1f,
            center = Offset.Zero
        )
    }
}
