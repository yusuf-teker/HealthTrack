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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPullUpBarFrame
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawResistanceBand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc

/**
 * Barbell Bent-Over Row (`barbell_row`: `p=0` bar hang -> `p=1` torso pull).
 */
object BarbellRowAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))

        val hip = Offset(146f, 138f)
        val shoulder = Offset(194f, 108f)
        val neckBase = Offset(202f, 102f)
        val knee = Offset(156f, 184f)
        val ankle = Offset(152f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 32f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.55f) - 4f, lerp(hip.y, shoulder.y, 0.55f) - 6f), rx = 12f, ry = 7f, angleDeg = -32f, intensity = p, accent = accent)

        val hand = Offset(lerp(196f, 168f, p), lerp(168f, 134f, p))
        val elbow = solveTwoBoneIk(shoulder, hand, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 18f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * One-Arm Dumbbell Row (`one_arm_dumbbell_row`: hand & knee supported on bench, `p=0` hang -> `p=1` hip row).
 */
object OneArmDumbbellRowAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 182f, backrestAngleDeg = 0f)

        val hip = Offset(146f, 140f)
        val shoulder = Offset(202f, 136f)
        val neckBase = Offset(212f, 134f)
        val benchKnee = Offset(152f, 170f)
        val benchAnkle = Offset(118f, 172f)
        val floorKnee = Offset(138f, 186f)
        val floorAnkle = Offset(134f, floorY - 8.5f)

        // Floor leg (far)
        drawSculptedLimb(hip, floorKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(floorKnee, floorAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(floorAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Bench knee leg (near)
        drawSculptedLimb(hip, benchKnee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(benchKnee, benchAnkle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(benchAnkle, footAngleDeg = 85f, accent = accent, isFar = false)

        // Far arm braced on bench
        val braceHand = Offset(214f, 170f)
        drawSculptedLimb(shoulder + Offset(4f, -2f), braceHand, 6.8f, 4.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 55f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.55f), lerp(hip.y, shoulder.y, 0.55f) - 5f), rx = 13f, ry = 6.5f, angleDeg = -4f, intensity = p, accent = accent)

        val hand = Offset(lerp(196f, 168f, p), lerp(196f, 152f, p))
        val elbow = solveTwoBoneIk(shoulder, hand, 32f, 32f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Bodyweight Pull-Up (`pull_up`: front symmetric view on pull-up rig, `p=0` dead hang -> `p=1` top pull).
 */
object PullUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 120f))

        val barY = 34f
        drawPullUpBarFrame(floorY = floorY, barY = barY, cx = cx)

        val liftY = lerp(0f, -44f, p)
        val shoulderY = 104f + liftY
        val hipY = 160f + liftY
        val kneeY = 192f + liftY
        val ankleY = 222f + liftY

        drawSculptedLimb(Offset(cx - 11f, hipY + 8f), Offset(cx - 12f, kneeY), 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 11f, hipY + 8f), Offset(cx + 12f, kneeY), 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx - 12f, kneeY), Offset(cx - 10f, ankleY), 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(Offset(cx + 12f, kneeY), Offset(cx + 10f, ankleY), 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 18f, shoulderY + 24f), rx = 6.5f, ry = 16f, angleDeg = 10f, intensity = p, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 18f, shoulderY + 24f), rx = 6.5f, ry = 16f, angleDeg = -10f, intensity = p, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val leftHand = Offset(cx - 46f, barY)
        val rightHand = Offset(cx + 46f, barY)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 38f, 38f, bendDir = -1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 38f, 38f, bendDir = 1f)

        drawSculptedLimb(leftShoulder, leftElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftElbow, leftHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}

/**
 * Hanging Leg Raise (`hanging_leg_raise`: side view on pull-up bar, `p=0` dead hang -> `p=1` legs raised 90°).
 */
object HangingLegRaiseAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 128f))

        val barPos = Offset(152f, 32f)
        drawPullUpBarFrame(floorY = floorY, barY = barPos.y, cx = 152f)

        val shoulder = Offset(152f, 84f)
        val hip = Offset(150f, 138f)
        val neckBase = Offset(153f, 74f)

        val legAngle = lerp(88f, 4f, p) * kotlin.math.PI.toFloat() / 180f
        val knee = Offset(hip.x + kotlin.math.cos(legAngle) * 44f, hip.y + kotlin.math.sin(legAngle) * 44f)
        val ankle = Offset(knee.x + kotlin.math.cos(legAngle) * 42f, knee.y + kotlin.math.sin(legAngle) * 42f)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = lerp(12f, -68f, p), accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(156f, 122f), rx = 7.0f, ry = 13.5f, angleDeg = 0f, intensity = p, accent = accent)

        val elbow = Offset(152f, 58f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, barPos, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(barPos, isFar = false)
    }
}

/**
 * Resistance Band Pull-Apart (`band_pull_apart`: front view, `p=0` arms front -> `p=1` wide squeeze).
 */
object BandPullApartAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 128f))

        val shoulderY = 92f
        val hipY = 152f
        val leftKnee = Offset(cx - 14f, 192f)
        val rightKnee = Offset(cx + 14f, 192f)
        val leftAnkle = Offset(cx - 16f, floorY - 10f)
        val rightAnkle = Offset(cx + 16f, floorY - 10f)

        drawSculptedLimb(Offset(cx - 11f, hipY + 8f), leftKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 11f, hipY + 8f), rightKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
        drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 14f, shoulderY + 12f), rx = 7.5f, ry = 10f, angleDeg = 12f, intensity = p, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 14f, shoulderY + 12f), rx = 7.5f, ry = 10f, angleDeg = -12f, intensity = p, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val spread = lerp(18f, 76f, p)
        val leftHand = Offset(cx - spread, 102f)
        val rightHand = Offset(cx + spread, 102f)
        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)

        drawResistanceBand(leftHand, rightHand, accent = accent, thickness = 4.0f)

        val elbowSpread = lerp(34f, 54f, p)
        val leftElbow = Offset(cx - elbowSpread, lerp(110f, 106f, p))
        val rightElbow = Offset(cx + elbowSpread, lerp(110f, 106f, p))
        drawSculptedLimb(leftShoulder, leftElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftElbow, leftHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, rightElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightElbow, rightHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}
