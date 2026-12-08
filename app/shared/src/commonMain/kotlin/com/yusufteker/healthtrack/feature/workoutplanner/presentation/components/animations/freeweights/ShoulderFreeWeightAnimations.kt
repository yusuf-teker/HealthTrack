package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDumbbell
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawResistanceBand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc

/**
 * Standing / Seated Dumbbell Shoulder Press (`overhead_dumbbell_press`).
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
 * Arnold Dumbbell Press (`arnold_press`).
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

    val shoulderY = 104f
    val hipY = 162f
    drawStandingLegsFront(cx, hipY, floorY, accent)
    drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
    drawMuscleActivationGlow(center = Offset(cx - 22f, shoulderY + 4f), rx = 7.5f, ry = 8f, angleDeg = 0f, intensity = p, accent = accent)
    drawMuscleActivationGlow(center = Offset(cx + 22f, shoulderY + 4f), rx = 7.5f, ry = 8f, angleDeg = 0f, intensity = p, accent = accent)
    drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

    val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
    val rightShoulder = Offset(cx + 24f, shoulderY + 3f)

    val spreadStart = if (isArnold) 14f else 36f
    val spreadEnd = if (isBarbell) 32f else 28f
    val handX = lerp(spreadStart, spreadEnd, p)
    val handY = lerp(88f, 38f, p)
    val leftHand = Offset(cx - handX, handY)
    val rightHand = Offset(cx + handX, handY)

    val leftElbow = if (isArnold) {
        Offset(cx - lerp(28f, 34f, p), lerp(124f, 70f, p))
    } else {
        solveTwoBoneIk(leftShoulder, leftHand, 33f, 33f, bendDir = -1f)
    }
    val rightElbow = if (isArnold) {
        Offset(cx + lerp(28f, 34f, p), lerp(124f, 70f, p))
    } else {
        solveTwoBoneIk(rightShoulder, rightHand, 33f, 33f, bendDir = 1f)
    }

    drawSculptedLimb(leftShoulder, leftElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(leftElbow, leftHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (isBarbell) {
        drawLine(color = GymStudioPalette.ChromeMid, start = Offset(cx - 56f, handY), end = Offset(cx + 56f, handY), strokeWidth = 4.2f)
        drawWeightPlateDisc(center = Offset(cx - 54f, handY), radius = 14f, accent = accent)
        drawWeightPlateDisc(center = Offset(cx + 54f, handY), radius = 14f, accent = accent)
    } else {
        drawDumbbell(center = leftHand, angleDeg = 0f, accent = accent, scale = 0.9f)
        drawDumbbell(center = rightHand, angleDeg = 0f, accent = accent, scale = 0.9f)
    }
    drawGrippingHand(leftHand, isFar = false)
    drawGrippingHand(rightHand, isFar = false)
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
    val leftHand = Offset(cx - lerp(30f, 84f, p), lerp(152f, 94f, p))
    val rightHand = Offset(cx + lerp(30f, 84f, p), lerp(152f, 94f, p))

    if (isBand) {
        drawResistanceBand(Offset(cx - 16f, floorY - 4f), leftHand, accent = accent)
        drawResistanceBand(Offset(cx + 16f, floorY - 4f), rightHand, accent = accent)
    }

    val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 31f, 30f, bendDir = 1f)
    val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 31f, 30f, bendDir = -1f)
    drawSculptedLimb(leftShoulder, leftElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(leftElbow, leftHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (!isBand) {
        drawDumbbell(center = leftHand, angleDeg = lerp(85f, 0f, p), accent = accent, scale = 0.85f)
        drawDumbbell(center = rightHand, angleDeg = lerp(-85f, 0f, p), accent = accent, scale = 0.85f)
    }
    drawGrippingHand(leftHand, isFar = false)
    drawGrippingHand(rightHand, isFar = false)
}

private fun DrawScope.drawStandingLegsFront(cx: Float, hipY: Float, floorY: Float, accent: Color) {
    val leftKnee = Offset(cx - 14f, 194f)
    val rightKnee = Offset(cx + 14f, 194f)
    val leftAnkle = Offset(cx - 16f, floorY - 10f)
    val rightAnkle = Offset(cx + 16f, floorY - 10f)
    drawSculptedLimb(Offset(cx - 11f, hipY + 8f), leftKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(Offset(cx + 11f, hipY + 8f), rightKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
    drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)
}
