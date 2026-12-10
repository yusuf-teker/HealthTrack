package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCableTower
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTricepRopeAttachment

/**
 * Commercial Straight-Arm Cable Pulldown (`straight_arm_pulldown`).
 * Side-profile facing high cable pulley on right with athletic hip-hinge:
 * arms sweep smoothly on a strict rigid 62px arc from high stretch (`p=0`) down to thighs (`p=1`),
 * activating latissimus dorsi with continuous weight-stack cable routing.
 */
object StraightArmPulldownAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 128f))

        val hip = Offset(118f, 136f)
        val shoulder = Offset(138f, 92f)
        val neckBase = Offset(143f, 83f)
        val knee = Offset(128f, 183f)
        val ankle = Offset(124f, floorY - 8.5f)

        // Rigid-length sweeping arc with slight soft elbow bend
        val armAngle = lerp(-0.34f, 1.32f, p)
        val hand = arcPoint(shoulder, 62f, armAngle)
        val elbow = solveTwoBoneIk(shoulder, hand, 33f, 33f, bendDir = 1f)
        val farOffset = Offset(7f, -4f)
        val farShoulder = shoulder + farOffset
        val farElbow = elbow + farOffset
        val farHand = hand + farOffset
        val barCenter = Offset((hand.x + farHand.x) * 0.5f, (hand.y + farHand.y) * 0.5f)

        val highPulley = drawCableTower(
            stackLeftX = 272f,
            topY = 26f,
            floorY = floorY,
            stackWidth = 54f,
            pulleyOnLeftSide = true,
            pulleyY = 38f,
            boomReachPx = 30f,
            movingPlates = 5,
            liftPx = p * 28f,
            cableTarget = barCenter,
            accent = accent,
            drawCableToTarget = false
        )

        drawStandingLegsSide(hip, knee, ankle, floorY, accent)

        // Far arm
        drawSculptedLimb(farShoulder, farElbow, 7.8f, 5.6f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.4f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 14f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(126f, 114f), rx = 7.5f, ry = 14.5f, angleDeg = 22f, intensity = p, accent = accent)

        // Cable & straight pulldown bar
        drawBraidedCable(listOf(highPulley, barCenter))
        drawChromeBar(farHand + Offset(3f, -2f), hand + Offset(-3f, 2f), thickness = 3.8f)

        // Near arm
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 9.2f, isFar = false)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.40f), lerp(shoulder.y, elbow.y, 0.40f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, hand, 6.0f, 4.5f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = 20f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Cable Face Pull (`cable_face_pull`).
 * Side-profile facing face-height pulley on right:
 * arms start extended forward toward the pulley (`p=0`), then elbows flare HIGH & BACK behind
 * the shoulders while forearms externally rotate upward beside the temples (`p=1`), pulling a V-rope.
 */
object CableFacePullAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 128f))

        val hip = Offset(128f, 134f)
        val shoulder = Offset(lerp(136f, 126f, p), 86f)
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)
        val knee = Offset(134f, 182f)
        val ankle = Offset(130f, floorY - 8.5f)

        // True high-elbow face-pull kinematics (3D transverse abduction of upper arm + external forearm rotation)
        val elbow = Offset(
            x = lerp(shoulder.x + 33f, shoulder.x - 16f, p),
            y = lerp(shoulder.y - 1f, shoulder.y - 7f, p)
        )
        val forearmLen = 33f
        val forearmAngle = lerp(-0.08f, -0.58f, p)
        val hand = arcPoint(elbow, forearmLen, forearmAngle)
        val farOffset = Offset(6f, -5f)
        val farShoulder = shoulder + farOffset
        val farElbow = elbow + farOffset
        val farHand = hand + farOffset
        val ropeAnchor = Offset(
            x = maxOf(hand.x, farHand.x) + lerp(10f, 18f, p),
            y = (hand.y + farHand.y) * 0.5f + 4f
        )

        val pulley = drawCableTower(
            stackLeftX = 272f,
            topY = 26f,
            floorY = floorY,
            stackWidth = 54f,
            pulleyOnLeftSide = true,
            pulleyY = 74f,
            movingPlates = 4,
            liftPx = p * 26f,
            cableTarget = ropeAnchor,
            accent = accent,
            drawCableToTarget = false
        )

        drawStandingLegsSide(hip, knee, ankle, floorY, accent)

        // Far arm
        drawSculptedLimb(farShoulder, farElbow, 7.8f, 5.6f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.4f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(shoulder.x - 5f, shoulder.y + 4f), rx = 9.0f, ry = 9.0f, angleDeg = 0f, intensity = p, accent = accent)

        // Cable + V-rope flaring to both hands
        drawBraidedCable(listOf(pulley, ropeAnchor))
        drawTricepRopeAttachment(cableAnchor = ropeAnchor, gripPoint = hand, farGripPoint = farHand, accent = accent)
        drawGrippingHand(farHand, isFar = true)

        // Near arm pulling high & back
        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 9.2f, isFar = false)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, hand, 6.0f, 4.5f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Single-Arm Cable Lateral Raise (`cable_lateral_raise`).
 * Front view standing beside low cable tower on left:
 * left hand braces the vertical cable column while the working right arm sweeps on a rigid
 * 58px arc from front-hip (`p=0`) up to shoulder height (`p=1`), with cable passing cleanly
 * IN FRONT OF the athlete's thighs.
 */
object CableLateralRaiseAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 192f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

        val shoulderY = 92f
        val hipY = 152f
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val armSweepAngle = lerp(1.38f, -0.04f, p)
        val rightHand = arcPoint(rightShoulder, 57f, armSweepAngle)
        // BendDir = -1f bends elbow gently outward/high (proper lateral-raise elbow lead, never into ribs!)
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 30f, 30f, bendDir = -1f)

        // Draw cable tower first (cable to hand is drawn AFTER legs/torso so it passes in front of thighs)
        val lowPulley = drawCableTower(
            stackLeftX = 28f,
            topY = 28f,
            floorY = floorY,
            stackWidth = 54f,
            pulleyOnLeftSide = false,
            pulleyY = 200f,
            movingPlates = 3,
            liftPx = p * 24f,
            cableTarget = rightHand,
            accent = accent,
            drawCableToTarget = false
        )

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
        drawMuscleActivationGlow(center = Offset(rightShoulder.x - 1f, rightShoulder.y + 1f), rx = 8.0f, ry = 8.5f, angleDeg = 0f, intensity = p, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        // Left stabilizing arm holding the cable tower column cleanly
        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val leftHand = Offset(114f, 120f)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 30f, 30f, bendDir = -1f)
        drawSculptedLimb(leftShoulder, leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(leftShoulder, radius = 8.6f, isFar = false)
        drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.42f), lerp(leftShoulder.y, leftElbow.y, 0.42f)), 9.0f, 7.6f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(leftElbow, leftHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(leftHand, isFar = false)

        // Cable passing cleanly in front of thighs to working right hand
        drawBraidedCable(listOf(lowPulley, rightHand))

        // Working right arm sweeping outward
        drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(rightShoulder, radius = 9.0f, isFar = false)
        drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.42f), lerp(rightShoulder.y, rightElbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(rightHand, gripLength = 12f, angleDeg = 90f, accent = accent)
        drawGrippingHand(rightHand, isFar = false)
    }
}
