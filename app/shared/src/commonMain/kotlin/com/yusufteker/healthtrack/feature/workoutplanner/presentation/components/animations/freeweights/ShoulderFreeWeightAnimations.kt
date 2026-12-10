package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDumbbell
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawResistanceBand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

/**
 * Standing Dumbbell Shoulder Press (`overhead_dumbbell_press`).
 */
object OverheadDumbbellPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawOverheadFreeWeightPress(p = p, accent = accent, isBarbell = false, isArnold = false)
    }
}

/**
 * Standing Barbell Overhead Press (`barbell_overhead_press`).
 */
object BarbellOverheadPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawOverheadFreeWeightPress(p = p, accent = accent, isBarbell = true, isArnold = false)
    }
}

/**
 * Arnold Dumbbell Press (`arnold_press`: palms-in front rack -> wide external rotation -> overhead press).
 */
object ArnoldPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawOverheadFreeWeightPress(p = p, accent = accent, isBarbell = false, isArnold = true)
    }
}

private fun DrawScope.drawOverheadFreeWeightPress(
    p: Float,
    accent: Color,
    isBarbell: Boolean,
    isArnold: Boolean
) {
    val floorY = 236f
    val cx = 180f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 120f))

    val shoulderY = 100f
    val hipY = 154f
    drawStandingLegsFront(cx, hipY, floorY, accent)
    drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
    drawMuscleActivationGlow(center = Offset(cx - 22f, shoulderY + 4f), rx = 7.5f, ry = 8f, angleDeg = 0f, intensity = p, accent = accent)
    drawMuscleActivationGlow(center = Offset(cx + 22f, shoulderY + 4f), rx = 7.5f, ry = 8f, angleDeg = 0f, intensity = p, accent = accent)
    drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

    val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
    val rightShoulder = Offset(cx + 24f, shoulderY + 3f)

    val leftHand: Offset
    val rightHand: Offset
    val leftElbow: Offset
    val rightElbow: Offset

    if (isArnold) {
        // Authentic 3D-projected Arnold Press rotation: front-rack palms-in -> wide sweep -> overhead lockout
        val handSpread = lerp(15f, 26f, p) + sin(p * PI.toFloat()) * 18f
        val handY = lerp(96f, 36f, p)
        leftHand = Offset(cx - handSpread, handY)
        rightHand = Offset(cx + handSpread, handY)

        val arcDeg = lerp(96f, 244f, p)
        val rUpper = lerp(30f, 35f, p)
        leftElbow = arcPoint(leftShoulder, rUpper, arcDeg * PI.toFloat() / 180f)
        rightElbow = arcPoint(rightShoulder, rUpper, (180f - arcDeg) * PI.toFloat() / 180f)
    } else {
        val spreadStart = 36f
        val spreadEnd = if (isBarbell) 32f else 28f
        val handX = lerp(spreadStart, spreadEnd, p)
        val handY = lerp(86f, 36f, p)
        leftHand = Offset(cx - handX, handY)
        rightHand = Offset(cx + handX, handY)
        // 36 + 36 = 72px reach > max dist 67.2px -> soft overhead lockout, ZERO stretch!
        leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 36f, 36f, bendDir = -1f)
        rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 36f, 36f, bendDir = 1f)
    }

    drawSculptedLimb(leftShoulder, leftElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.40f), lerp(leftShoulder.y, leftElbow.y, 0.40f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(leftShoulder, radius = 8.2f, isClothed = true)
    drawSculptedLimb(leftElbow, leftHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.40f), lerp(rightShoulder.y, rightElbow.y, 0.40f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(rightShoulder, radius = 8.2f, isClothed = true)
    drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (isBarbell) {
        val barY = leftHand.y
        drawChromeBar(Offset(cx - 66f, barY), Offset(cx + 66f, barY), thickness = 4.4f)
        // Edge-on front-view Olympic bumper plates (cylindrical profile rather than side-profile discs!)
        drawEdgeOnBumperPlate(cx - 54f, barY, height = 28f, accent = accent)
        drawEdgeOnBumperPlate(cx - 61f, barY, height = 22f, accent = accent.copy(alpha = 0.7f))
        drawEdgeOnBumperPlate(cx + 54f, barY, height = 28f, accent = accent)
        drawEdgeOnBumperPlate(cx + 61f, barY, height = 22f, accent = accent.copy(alpha = 0.7f))
    } else {
        drawDumbbell(center = leftHand, angleDeg = 0f, accent = accent, scale = 0.9f)
        drawDumbbell(center = rightHand, angleDeg = 0f, accent = accent, scale = 0.9f)
    }
    drawGrippingHand(leftHand, isFar = false)
    drawGrippingHand(rightHand, isFar = false)
}

private fun DrawScope.drawEdgeOnBumperPlate(centerX: Float, centerY: Float, height: Float, accent: Color) {
    val w = 6.2f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF0E1420), Color(0xFF334155), Color(0xFF0B111C)),
            startX = centerX - w / 2f,
            endX = centerX + w / 2f
        ),
        topLeft = Offset(centerX - w / 2f, centerY - height / 2f),
        size = Size(w, height),
        cornerRadius = CornerRadius(2.2f, 2.2f)
    )
    drawLine(
        color = accent.copy(alpha = 0.75f),
        start = Offset(centerX, centerY - height * 0.35f),
        end = Offset(centerX, centerY + height * 0.35f),
        strokeWidth = 1.2f
    )
}

/**
 * Dumbbell Lateral Raise (`dumbbell_lateral_raise`).
 */
object DumbbellLateralRaiseAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawFrontLateralRaise(p = p, accent = accent, isBand = false)
    }
}

/**
 * Resistance Band Lateral Raise (`band_lateral_raise`).
 */
object BandLateralRaiseAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawFrontLateralRaise(p = p, accent = accent, isBand = true)
    }
}

private fun DrawScope.drawFrontLateralRaise(
    p: Float,
    accent: Color,
    isBand: Boolean
) {
    val floorY = 236f
    val cx = 180f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 128f))

    val shoulderY = 92f
    val hipY = 152f
    drawStandingLegsFront(cx, hipY, floorY, accent)
    drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
    drawMuscleActivationGlow(center = Offset(cx - 22f, shoulderY + 4f), rx = 7.5f, ry = 8f, angleDeg = 0f, intensity = p, accent = accent)
    drawMuscleActivationGlow(center = Offset(cx + 22f, shoulderY + 4f), rx = 7.5f, ry = 8f, angleDeg = 0f, intensity = p, accent = accent)
    drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

    val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
    val rightShoulder = Offset(cx + 24f, shoulderY + 3f)

    // True circular lateral abduction arc (`arcPoint`) maintaining authentic soft athletic elbow bend!
    val leftAngleRad = lerp(96f, 178f, p) * PI.toFloat() / 180f
    val rightAngleRad = lerp(84f, 2f, p) * PI.toFloat() / 180f
    val leftHand = arcPoint(leftShoulder, 57f, leftAngleRad)
    val rightHand = arcPoint(rightShoulder, 57f, rightAngleRad)

    if (isBand) {
        drawResistanceBand(Offset(cx - 16f, floorY - 4f), leftHand, accent = accent)
        drawResistanceBand(Offset(cx + 16f, floorY - 4f), rightHand, accent = accent)
    }

    // 31 + 30 = 61px vs 57px radius -> crisp ~15° athletic soft elbow bend throughout the entire arc!
    val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 31f, 30f, bendDir = 1f)
    val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 31f, 30f, bendDir = -1f)

    drawSculptedLimb(leftShoulder, leftElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.42f), lerp(leftShoulder.y, leftElbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(leftShoulder, radius = 8.2f, isClothed = true)
    drawSculptedLimb(leftElbow, leftHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.42f), lerp(rightShoulder.y, rightElbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(rightShoulder, radius = 8.2f, isClothed = true)
    drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (!isBand) {
        val leftForearmDeg = atan2(leftHand.y - leftElbow.y, leftHand.x - leftElbow.x) * 180f / PI.toFloat()
        val rightForearmDeg = atan2(rightHand.y - rightElbow.y, rightHand.x - rightElbow.x) * 180f / PI.toFloat()
        drawDumbbell(center = leftHand, angleDeg = leftForearmDeg - 90f, accent = accent, scale = 0.85f)
        drawDumbbell(center = rightHand, angleDeg = rightForearmDeg + 90f, accent = accent, scale = 0.85f)
    }
    drawGrippingHand(leftHand, isFar = false)
    drawGrippingHand(rightHand, isFar = false)
}

private fun DrawScope.drawStandingLegsFront(cx: Float, hipY: Float, floorY: Float, accent: Color) {
    val leftKnee = Offset(cx - 14f, hipY + 40f)
    val rightKnee = Offset(cx + 14f, hipY + 40f)
    val leftAnkle = Offset(cx - 16f, floorY - 10f)
    val rightAnkle = Offset(cx + 16f, floorY - 10f)
    drawSculptedLimb(Offset(cx - 11f, hipY + 6f), leftKnee, 11.8f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(Offset(cx + 11f, hipY + 6f), rightKnee, 11.8f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(leftKnee, leftAnkle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightKnee, rightAnkle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
    drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)
}
