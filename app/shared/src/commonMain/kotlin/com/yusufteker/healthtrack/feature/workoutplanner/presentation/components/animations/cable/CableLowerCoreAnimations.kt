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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker

/**
 * Commercial Cable Glute Kickback (`cable_glute_kickback`).
 * Side-profile facing low pulley on right: ankle cuff kicks straight back (`p=0 -> 1`)
 * squeezing glutes while bracing frame with hands.
 */
object CableGluteKickbackAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 134f))

        drawCommercialWeightStack(
            leftX = 258f, topY = 28f, bottomY = floorY, width = 58f,
            totalPlates = 9, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val lowPulley = Offset(256f, 206f)

        val hip = Offset(164f, 134f)
        val shoulder = Offset(190f, 92f)
        val neckBase = Offset(194f, 83f)

        // Supporting standing leg
        val standKnee = Offset(168f, 182f)
        val standAnkle = Offset(166f, floorY - 8.5f)

        // Kicking working leg (sweeps backward to the left)
        val kickAnkle = Offset(lerp(164f, 92f, p), lerp(214f, 168f, p))
        val kickKnee = Offset(lerp(164f, 128f, p), lerp(176f, 152f, p))

        drawBraidedCable(listOf(lowPulley, kickAnkle))
        drawPulleyWheel(lowPulley, radius = 5.8f, accent = accent)

        // Supporting leg (far)
        drawSculptedLimb(hip + Offset(4f, -2f), standKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(standKnee, standAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(standAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Kicking leg (near)
        drawSculptedLimb(hip, kickKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, kickKnee.x, 0.56f), lerp(hip.y, kickKnee.y, 0.56f)), 14.0f, 11.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(kickKnee, kickAnkle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(kickAnkle, footAngleDeg = lerp(5f, 34f, p), accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 12f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(hip.x - 5f, hip.y - 2f), rx = 9.0f, ry = 10.0f, angleDeg = 10f, intensity = p, accent = accent)

        // Bracing arm holding cable tower frame
        val frameGrip = Offset(250f, 112f)
        val elbow = solveTwoBoneIk(shoulder, frameGrip, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, frameGrip, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(frameGrip, isFar = false)
    }
}

/**
 * Commercial Cable Woodchop (`cable_woodchop`).
 * Front view beside high pulley on left: hands sweep diagonally from high-left (`p=0`)
 * down across opposite right hip (`p=1`), activating obliques.
 */
object CableWoodchopAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 196f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

        drawCommercialWeightStack(
            leftX = 36f, topY = 26f, bottomY = floorY, width = 56f,
            totalPlates = 8, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val highPulley = Offset(94f, 52f)
        val twistX = lerp(-8f, 10f, p)
        val hand = Offset(lerp(cx - 32f, cx + 32f, p), lerp(76f, 146f, p))
        drawBraidedCable(listOf(highPulley, hand))
        drawPulleyWheel(highPulley, radius = 5.8f, accent = accent)

        val shoulderY = 92f
        val hipY = 152f
        val leftKnee = Offset(cx - 16f, 192f)
        val rightKnee = Offset(cx + 16f, 192f)
        val leftAnkle = Offset(cx - 18f, floorY - 10f)
        val rightAnkle = Offset(cx + 18f, floorY - 10f)

        drawSculptedLimb(Offset(cx - 12f, hipY + 8f), leftKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 12f, hipY + 8f), rightKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
        drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)

        drawFrontAthleticTorso(cx = cx + twistX * 0.25f, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 12f, 132f), rx = 6.5f, ry = 13f, angleDeg = 12f, intensity = p, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 12f, 132f), rx = 6.5f, ry = 13f, angleDeg = -12f, intensity = p, accent = accent)
        drawFrontHead(neckBase = Offset(cx + twistX * 0.25f, shoulderY - 5f), tiltDeg = lerp(-8f, 10f, p))

        val leftShoulder = Offset(cx - 20f + twistX * 0.6f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 20f + twistX * 0.6f, shoulderY + 3f)
        val leftElbow = solveTwoBoneIk(leftShoulder, hand, 32f, 32f, bendDir = if (hand.x < leftShoulder.x) -1f else 1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, hand, 32f, 32f, bendDir = if (hand.x > rightShoulder.x) 1f else -1f)

        drawSculptedLimb(leftShoulder, leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.38f), lerp(leftShoulder.y, leftElbow.y, 0.38f)), 9.0f, 7.6f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(leftElbow, hand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawSculptedLimb(rightShoulder, rightElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.38f), lerp(rightShoulder.y, rightElbow.y, 0.38f)), 9.0f, 7.6f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(rightElbow, hand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = 35f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}
