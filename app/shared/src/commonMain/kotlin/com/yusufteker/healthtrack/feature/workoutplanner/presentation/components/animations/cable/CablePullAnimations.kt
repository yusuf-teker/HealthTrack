package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPulleyWheel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker

/**
 * Commercial Straight-Arm Cable Pulldown (`straight_arm_pulldown`).
 * Side-profile facing cable tower on right: arms sweep straight down from high reach (`p=0`)
 * to thigh lock (`p=1`), activating latissimus dorsi.
 */
object StraightArmPulldownAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 128f))

        drawCommercialWeightStack(
            leftX = 258f, topY = 26f, bottomY = floorY, width = 58f,
            totalPlates = 9, movingPlates = 5, liftPx = p * 28f, accent = accent
        )
        val highPulley = Offset(256f, 40f)
        val hand = Offset(lerp(208f, 162f, p), lerp(68f, 146f, p))
        drawBraidedCable(listOf(highPulley, hand))
        drawPulleyWheel(highPulley, radius = 6.0f, accent = accent)

        val hip = Offset(136f, 134f)
        val shoulder = Offset(148f, 88f)
        val neckBase = Offset(150f, 78f)
        val knee = Offset(144f, 182f)
        val ankle = Offset(140f, floorY - 8.5f)

        // Far leg & arm
        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(ankle + Offset(5f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.62f), lerp(hip.y, knee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, muscleBulgeFront = 0.05f, muscleBulgeBack = 0.25f, bulgePos = 0.34f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 8f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(138f, 110f), rx = 7.5f, ry = 14f, angleDeg = 12f, intensity = p, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, hand, 6.0f, 4.5f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = 20f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Cable Face Pull (`cable_face_pull`).
 * Side-profile facing high pulley on right: rope pulled from extended front (`p=0`)
 * toward forehead with elbows flared high (`p=1`), activating rear delts & upper back.
 */
object CableFacePullAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 128f))

        drawCommercialWeightStack(
            leftX = 258f, topY = 26f, bottomY = floorY, width = 58f,
            totalPlates = 9, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val pulley = Offset(256f, 72f)
        val hand = Offset(lerp(208f, 152f, p), lerp(82f, 66f, p))
        drawBraidedCable(listOf(pulley, hand))
        drawPulleyWheel(pulley, radius = 6.0f, accent = accent)

        val hip = Offset(132f, 134f)
        val shoulder = Offset(lerp(138f, 128f, p), 86f)
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)
        val knee = Offset(138f, 182f)
        val ankle = Offset(134f, floorY - 8.5f)

        drawSculptedLimb(hip + Offset(5f, -2f), knee + Offset(6f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(6f, -2f), ankle + Offset(6f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(ankle + Offset(6f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.62f), lerp(hip.y, knee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, muscleBulgeFront = 0.05f, muscleBulgeBack = 0.25f, bulgePos = 0.34f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(shoulder.x - 4f, shoulder.y + 4f), rx = 8.5f, ry = 8.5f, angleDeg = 0f, intensity = p, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 35f, 35f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, hand, 6.0f, 4.5f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 13f, angleDeg = -18f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Single-Arm Cable Lateral Raise (`cable_lateral_raise`).
 * Front view next to low cable tower on left: working right arm sweeps from low hip (`p=0`)
 * up to shoulder height (`p=1`), activating lateral deltoid.
 */
object CableLateralRaiseAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 200f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

        drawCommercialWeightStack(
            leftX = 36f, topY = 28f, bottomY = floorY, width = 56f,
            totalPlates = 8, movingPlates = 3, liftPx = p * 24f, accent = accent
        )
        val lowPulley = Offset(94f, 198f)
        val rightShoulder = Offset(cx + 24f, 95f)
        val rightHand = Offset(lerp(cx + 30f, cx + 82f, p), lerp(152f, 94f, p))

        drawBraidedCable(listOf(lowPulley, rightHand))
        drawPulleyWheel(lowPulley, radius = 5.8f, accent = accent)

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
        drawMuscleActivationGlow(center = Offset(rightShoulder.x - 2f, rightShoulder.y + 2f), rx = 7.5f, ry = 8.0f, angleDeg = 0f, intensity = p, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        // Left stabilizing arm resting on hip/frame
        val leftShoulder = Offset(cx - 24f, 95f)
        val leftHand = Offset(cx - 32f, 148f)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 29f, 28f, bendDir = 1f)
        drawSculptedLimb(leftShoulder, leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftElbow, leftHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        // Working right arm sweeping outward
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 31f, 30f, bendDir = 1f)
        drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.42f), lerp(rightShoulder.y, rightElbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(rightHand, gripLength = 12f, angleDeg = 90f, accent = accent)
        drawGrippingHand(rightHand, isFar = false)
    }
}
