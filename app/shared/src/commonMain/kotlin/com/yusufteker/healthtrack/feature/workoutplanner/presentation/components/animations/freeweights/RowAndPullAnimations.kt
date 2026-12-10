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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBackHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI
import kotlin.math.sin

/**
 * Barbell Bent-Over Row (`barbell_row`: `p=0` dead-hang bar -> `p=1` lower-ribcage pull).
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

        val hand = Offset(lerp(194f, 168f, p), lerp(172f, 134f, p))

        // Far arm & barbell shaft
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 35f, 35f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawChromeBar(farHand, hand, thickness = 4.2f)
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(ankle + Offset(5f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 32f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.55f) - 4f, lerp(hip.y, shoulder.y, 0.55f) - 6f), rx = 12f, ry = 7f, angleDeg = -32f, intensity = p, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 35f, 35f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 18f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * One-Arm Dumbbell Row (`one_arm_dumbbell_row`).
 * Authentic cross-body stance: far knee & far hand braced ON top of flat bench; near leg planted
 * solidly on the floor; near arm rowing dumbbell cleanly beside bench toward hip.
 */
object OneArmDumbbellRowAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 182f, backrestAngleDeg = 0f)

        val hip = Offset(152f, 132f)
        val shoulder = Offset(206f, 128f)
        val neckBase = Offset(216f, 126f)

        // Far knee & far shin resting cleanly ON TOP of bench pad (bench top y = 169.5)
        val farHip = hip + Offset(4f, -2f)
        val benchKnee = Offset(164f, 165f)
        val benchAnkle = Offset(124f, 165f)
        drawSculptedLimb(farHip, benchKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(benchKnee, benchAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(benchAnkle, footAngleDeg = 82f, accent = accent, isFar = true)

        // Far arm braced straight down onto bench top
        val farShoulder = shoulder + Offset(4f, -2f)
        val braceHand = Offset(216f, 168f)
        val braceElbow = Offset(213f, 147f)
        drawSculptedLimb(farShoulder, braceElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(braceElbow, braceHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(braceHand, isFar = true)

        // Near leg planted solidly on floor beside bench
        val floorKnee = Offset(146f, 182f)
        val floorAnkle = Offset(138f, floorY - 8.5f)
        drawSculptedLimb(hip, floorKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, floorKnee.x, 0.58f), lerp(hip.y, floorKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(floorKnee, floorAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(floorAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 55f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.55f), lerp(hip.y, shoulder.y, 0.55f) - 5f), rx = 13f, ry = 6.5f, angleDeg = -4f, intensity = p, accent = accent)

        // Near working arm rowing dumbbell smoothly from dead hang to hip pocket
        val hand = Offset(lerp(202f, 174f, p), lerp(192f, 148f, p))
        val elbow = solveTwoBoneIk(shoulder, hand, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Bodyweight Pull-Up (`pull_up`: front symmetric view on pull-up rig, `p=0` dead hang -> `p=1` chin over bar).
 */
object PullUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 120f))

        val barY = 34f
        drawPullUpBarFrame(floorY = floorY, barY = barY, cx = cx)

        val liftY = lerp(0f, -54f, p)
        val shoulderY = 104f + liftY
        val hipY = 158f + liftY
        val kneeY = 196f + liftY
        val ankleY = 224f + liftY

        drawSculptedLimb(Offset(cx - 11f, hipY + 8f), Offset(cx - 12f, kneeY), 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 11f, hipY + 8f), Offset(cx + 12f, kneeY), 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx - 12f, kneeY), Offset(cx - 10f, ankleY), 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(Offset(cx + 12f, kneeY), Offset(cx + 10f, ankleY), 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(Offset(cx - 10f, ankleY), footAngleDeg = 75f, accent = accent, isFar = false, facingRight = false)
        drawRotatedTrainingSneaker(Offset(cx + 10f, ankleY), footAngleDeg = 75f, accent = accent, isFar = false, facingRight = true)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 18f, shoulderY + 24f), rx = 6.5f, ry = 16f, angleDeg = 10f, intensity = p, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 18f, shoulderY + 24f), rx = 6.5f, ry = 16f, angleDeg = -10f, intensity = p, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val leftHand = Offset(cx - 46f, barY)
        val rightHand = Offset(cx + 46f, barY)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 40f, 40f, bendDir = -1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 40f, 40f, bendDir = 1f)

        drawSculptedLimb(leftShoulder, leftElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.38f), lerp(leftShoulder.y, leftElbow.y, 0.38f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(leftShoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(leftElbow, leftHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.38f), lerp(rightShoulder.y, rightElbow.y, 0.38f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(rightShoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}

/**
 * Hanging Leg Raise (`hanging_leg_raise`: side-profile cantilever pull-up rig, zero upright collision).
 */
object HangingLegRaiseAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 128f))

        // Side-profile cantilever pull-up station (upright behind athlete so raised legs never clip a post!)
        val barPos = Offset(154f, 28f)
        drawRubberMachineFoot(102f, floorY, 18f)
        drawRubberMachineFoot(164f, floorY, 16f)
        drawSteelBeam(Offset(96f, floorY - 5f), Offset(170f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(106f, floorY - 5f), Offset(106f, 26f), thickness = 8.0f)
        drawSteelBeam(Offset(106f, 28f), Offset(164f, 28f), thickness = 7.5f)
        drawSteelBeam(Offset(106f, 62f), Offset(140f, 28f), thickness = 5.0f)
        drawChromeBar(barPos + Offset(-6f, 0f), barPos + Offset(6f, 0f), thickness = 5.2f)

        val shoulder = Offset(154f, 92f)
        val hip = Offset(152f, 144f)
        val neckBase = Offset(155f, 82f)

        // Far arm gripping overhead bar
        val farShoulder = shoulder + Offset(4f, -2f)
        val farBarPos = barPos + Offset(5f, -2f)
        val farElbow = Offset(lerp(farShoulder.x, farBarPos.x, 0.5f), lerp(farShoulder.y, farBarPos.y, 0.5f))
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farBarPos, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farBarPos, isFar = true)

        val legAngle = lerp(88f, 2f, p) * PI.toFloat() / 180f
        val knee = arcPoint(hip, 44f, legAngle)
        val ankle = arcPoint(knee, 42f, legAngle)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -2f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + Offset(5f, -2f), footAngleDeg = lerp(12f, -68f, p), accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = lerp(12f, -68f, p), accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(158f, 126f), rx = 7.0f, ry = 13.5f, angleDeg = 0f, intensity = p, accent = accent)

        // Near arm (32 + 32 = 64px straight dead hang)
        val elbow = Offset(154f, 60f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.40f), lerp(shoulder.y, elbow.y, 0.40f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawSculptedLimb(elbow, barPos, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(barPos, isFar = false)
    }
}

/**
 * Resistance Band Pull-Apart (`band_pull_apart`: rear view highlighting rhomboids & rear delts,
 * with non-collapsing 3D-projected wide pull arc).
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

        // Band held in front of chest (drawn behind back-view torso in mid-span, visible stretching out to hands)
        val flyRad = lerp(16f, 84f, p) * PI.toFloat() / 180f
        val sinFly = sin(flyRad)
        val handSpread = 16f + sinFly * 64f
        val handY = 100f + (1f - sinFly) * 4f
        val leftHand = Offset(cx - handSpread, handY)
        val rightHand = Offset(cx + handSpread, handY)
        drawResistanceBand(leftHand, rightHand, accent = accent, thickness = 4.0f)

        // Posterior upper-back view with rhomboid & rear-delt bio-telemetry glow
        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent, isBackView = true)
        drawMuscleActivationGlow(center = Offset(cx - 14f, shoulderY + 11f), rx = 8.5f, ry = 9.5f, angleDeg = 12f, intensity = p, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 14f, shoulderY + 11f), rx = 8.5f, ry = 9.5f, angleDeg = -12f, intensity = p, accent = accent)
        drawBackHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val elbowSpread = 31f + sinFly * 25f
        val elbowY = shoulderY + 12f + (1f - sinFly) * 8f
        val leftElbow = Offset(cx - elbowSpread, elbowY)
        val rightElbow = Offset(cx + elbowSpread, elbowY)

        drawSculptedLimb(leftShoulder, leftElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.42f), lerp(leftShoulder.y, leftElbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(leftShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(leftElbow, leftHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawSculptedLimb(rightShoulder, rightElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.42f), lerp(rightShoulder.y, rightElbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(rightShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(rightElbow, rightHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}
