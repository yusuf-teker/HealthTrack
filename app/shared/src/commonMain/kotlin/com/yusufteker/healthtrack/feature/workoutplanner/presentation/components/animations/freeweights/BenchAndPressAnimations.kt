package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDumbbell
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc

/**
 * Barbell Bench Press (`bench_press`, `INHALE_TO_PEAK_EXHALE_RETURN`: `p=0` top lockout -> `p=1` chest touch).
 */
object BarbellBenchPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawSupineBenchPress(p = p, accent = accent, breathFill = breathFill, isIncline = false, useBarbell = true, isLoweredStart = false)
    }
}

/**
 * Incline Barbell Bench Press (`incline_barbell_press`, `INHALE_TO_PEAK_EXHALE_RETURN`: `p=0` top lockout -> `p=1` upper chest).
 */
object InclineBarbellPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawSupineBenchPress(p = p, accent = accent, breathFill = breathFill, isIncline = true, useBarbell = true, isLoweredStart = false)
    }
}

/**
 * Incline Dumbbell Press (`incline_dumbbell_press`, `EXHALE_TO_PEAK_INHALE_RETURN`: `p=0` lowered stretch -> `p=1` top squeeze).
 */
object InclineDumbbellPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawSupineBenchPress(p = p, accent = accent, breathFill = breathFill, isIncline = true, useBarbell = false, isLoweredStart = true)
    }
}

/**
 * Flat Dumbbell Chest Fly (`dumbbell_flat_fly`, `INHALE_TO_PEAK_EXHALE_RETURN`: `p=0` top together -> `p=1` wide stretch).
 */
object DumbbellFlatFlyAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawSupineBenchPress(p = p, accent = accent, breathFill = breathFill, isIncline = false, useBarbell = false, isLoweredStart = false)
    }
}

/**
 * Dumbbell Floor Press (`dumbbell_floor_press`, `EXHALE_TO_PEAK_INHALE_RETURN`: `p=0` elbows on floor -> `p=1` top press).
 */
object DumbbellFloorPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawExerciseMat(floorY = floorY, leftX = 56f, rightX = 296f, accent = accent)

        val hip = Offset(158f, 218f)
        val shoulder = Offset(108f, 216f)
        val neckBase = Offset(98f, 214f)
        val knee = Offset(208f, 184f)
        val ankle = Offset(228f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = false, tiltDeg = -84f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(shoulder.x + 8f, shoulder.y - 10f), rx = 10f, ry = 8f, angleDeg = 0f, intensity = 0.25f + p * 0.72f, accent = accent)

        val hand = Offset(shoulder.x + 10f, lerp(182f, 146f, p))
        val elbow = solveTwoBoneIk(shoulder, hand, 32f, 32f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

private fun DrawScope.drawSupineBenchPress(
    p: Float,
    accent: Color,
    breathFill: Float,
    isIncline: Boolean,
    useBarbell: Boolean,
    isLoweredStart: Boolean
) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 144f))
    drawAdjustableBench(floorY = floorY, seatCenterX = 166f, backrestAngleDeg = if (isIncline) -32f else 0f)

    val hip = Offset(174f, 166f)
    val shoulder = if (isIncline) Offset(128f, 134f) else Offset(118f, 162f)
    val neckBase = if (isIncline) Offset(120f, 126f) else Offset(108f, 160f)

    val knee = Offset(214f, 168f)
    val ankle = Offset(218f, floorY - 8.5f)
    drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = if (isIncline) true else false, tiltDeg = if (isIncline) 42f else -84f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.3f)

    val liftFactor = if (isLoweredStart) p else (1f - p)
    val handHigh = Offset(shoulder.x + (if (isIncline) 14f else 6f), shoulder.y - 60f)
    val handLow = Offset(shoulder.x + (if (isIncline) 6f else 4f), shoulder.y - 20f)
    val hand = Offset(lerp(handLow.x, handHigh.x, liftFactor), lerp(handLow.y, handHigh.y, liftFactor))

    drawMuscleActivationGlow(
        center = Offset(shoulder.x + 12f, shoulder.y - 6f),
        rx = 10f, ry = 8f, angleDeg = if (isIncline) -30f else 0f,
        intensity = 0.28f + (1f - liftFactor) * 0.65f, accent = accent
    )

    val elbow = solveTwoBoneIk(shoulder, hand, 28f, 28f, bendDir = 1f)
    drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (useBarbell) {
        drawWeightPlateDisc(center = hand, radius = 19f, accent = accent)
    } else {
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
    }
    drawGrippingHand(hand, isFar = false)
}
