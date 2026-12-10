package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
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
import kotlin.math.PI
import kotlin.math.sin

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
 * Flat Dumbbell Chest Fly (`dumbbell_flat_fly`, `INHALE_TO_PEAK_EXHALE_RETURN`: `p=0` top squeeze -> `p=1` wide open-arm arc stretch).
 * Dedicated wide-arc biomechanical fly distinct from bench press.
 */
object DumbbellFlatFlyAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 144f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 158f, backrestAngleDeg = 0f)

        val hip = Offset(188f, 158f)
        val shoulder = Offset(138f, 158f)
        val neckBase = Offset(130f, 158f)
        val knee = Offset(224f, 166f)
        val ankle = Offset(228f, floorY - 8.5f)

        // Far leg
        val farHip = hip + Offset(4f, -2f)
        val farKnee = knee + Offset(5f, -2f)
        val farAnkle = ankle + Offset(5f, -1f)
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Far arm sweeping wide-upward (opposite perspective side of chest fly!)
        val farShoulder = shoulder + Offset(4f, -3f)
        val flyArc = p // 0 = top together over chest, 1 = wide open stretch
        val farElbow = Offset(
            x = farShoulder.x - lerp(2f, 14f, flyArc),
            y = farShoulder.y - lerp(30f, 14f, flyArc)
        )
        val farHand = Offset(
            x = farElbow.x + lerp(4f, -12f, flyArc),
            y = farElbow.y - lerp(28f, 16f, flyArc)
        )
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = lerp(0f, -22f, flyArc), accent = accent.copy(alpha = 0.7f), scale = 0.85f)
        drawGrippingHand(farHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        // Head & Torso resting cleanly on top of bench pad
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -84f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.4f)

        // Pectoralis Major glow intensifies during both stretch & squeeze
        drawMuscleActivationGlow(
            center = Offset(shoulder.x + 12f, shoulder.y - 8f),
            rx = 11f, ry = 8.5f, angleDeg = 0f,
            intensity = 0.30f + (1f - flyArc) * 0.65f, accent = accent
        )

        // Near arm executing a sweeping soft-elbow circular arc out & down beside bench (distinct from vertical press!)
        val armSweepRad = lerp(-PI.toFloat() * 0.48f, 0.12f, flyArc)
        val upperLen = 32f
        val foreLen = 30f
        val elbow = arcPoint(shoulder, upperLen, armSweepRad + 0.14f)
        val hand = arcPoint(elbow, foreLen, armSweepRad - 0.14f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = lerp(0f, 24f, flyArc), accent = accent, scale = 0.92f)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Dumbbell Floor Press (`dumbbell_floor_press`, `EXHALE_TO_PEAK_INHALE_RETURN`: `p=0` elbows on mat -> `p=1` top lockout).
 */
object DumbbellFloorPressAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawExerciseMat(floorY = floorY, leftX = 56f, rightX = 296f, accent = accent)

        val hip = Offset(164f, 217f)
        val shoulder = Offset(114f, 217f)
        val neckBase = Offset(105f, 216f)
        val knee = Offset(212f, 184f)
        val ankle = Offset(232f, floorY - 8.5f)

        // Far leg
        val farHip = hip + Offset(4f, -2f)
        val farKnee = knee + Offset(5f, -2f)
        val farAnkle = ankle + Offset(5f, -1f)
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Far arm & far dumbbell
        val farShoulder = shoulder + Offset(5f, -3f)
        val hand = Offset(shoulder.x + 8f, lerp(186f, 155f, p))
        val farHand = hand + Offset(6f, -4f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.85f)
        drawGrippingHand(farHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -84f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(shoulder.x + 12f, shoulder.y - 10f), rx = 10f, ry = 8f, angleDeg = 0f, intensity = 0.25f + p * 0.72f, accent = accent)

        // Near arm (34+34=68px reach > max dist 62.5px -> zero stretch, elbow touches mat cleanly at p=0)
        val elbow = solveTwoBoneIk(shoulder, hand, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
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
    val benchX = if (isIncline) 162f else 158f
    drawAdjustableBench(floorY = floorY, seatCenterX = benchX, backrestAngleDeg = if (isIncline) -32f else 0f)

    // Back & head positioned cleanly ON TOP of the bench pad (zero floating, zero hanging off edge)
    val hip = if (isIncline) Offset(176f, 160f) else Offset(188f, 158f)
    val shoulder = if (isIncline) Offset(132f, 132f) else Offset(138f, 158f)
    val neckBase = if (isIncline) Offset(125f, 126f) else Offset(130f, 158f)

    val knee = if (isIncline) Offset(216f, 166f) else Offset(224f, 166f)
    val ankle = if (isIncline) Offset(220f, floorY - 8.5f) else Offset(228f, floorY - 8.5f)

    // Far leg
    val farHip = hip + Offset(4f, -2f)
    val farKnee = knee + Offset(5f, -2f)
    val farAnkle = ankle + Offset(5f, -1f)
    drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

    val liftFactor = if (isLoweredStart) p else (1f - p)
    val handHigh = Offset(shoulder.x + (if (isIncline) 14f else 6f), shoulder.y - 58f)
    val handLow = Offset(shoulder.x + (if (isIncline) 8f else 6f), shoulder.y - 20f)
    val hand = Offset(lerp(handLow.x, handHigh.x, liftFactor), lerp(handLow.y, handHigh.y, liftFactor))

    // Far arm (33+33=66px reach > max dist 59.7px -> zero lockout overflow!)
    val farShoulder = shoulder + Offset(5f, -3f)
    val farHand = hand + Offset(6f, -4f)
    val farElbow = solveTwoBoneIk(farShoulder, farHand, 33f, 33f, bendDir = 1f)
    drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    if (useBarbell) {
        drawChromeBar(farHand, hand, thickness = 4.2f)
    } else {
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.86f)
    }
    drawGrippingHand(farHand, isFar = true)

    // Near leg
    drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    // Head & Torso
    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = if (isIncline) -52f else -84f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.3f)

    // Pectoralis Major glow peaks at concentric lockout
    drawMuscleActivationGlow(
        center = Offset(shoulder.x + 12f, shoulder.y - 8f),
        rx = 10.5f, ry = 8.0f, angleDeg = if (isIncline) -30f else 0f,
        intensity = 0.24f + liftFactor * 0.72f, accent = accent
    )

    // Near arm
    val elbow = solveTwoBoneIk(shoulder, hand, 33f, 33f, bendDir = 1f)
    drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
    drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (useBarbell) {
        drawWeightPlateDisc(center = hand, radius = 19f, accent = accent)
    } else {
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
    }
    drawGrippingHand(hand, isFar = false)
}
