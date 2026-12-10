package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCableTower
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight

/**
 * Commercial Twin-Tower Cable Chest Fly (`cable_fly`).
 * Front symmetric view: dual cable towers on left and right with continuous stack-to-pulley
 * routing, sweeping from wide stretch (`p = 0`) smoothly to center chest squeeze (`p = 1`)
 * with proper foreground cable layering.
 */
object CableFlyAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 128f))

        val stackLift = p * 26f
        val handSpreadX = lerp(80f, 13f, p)
        val handY = lerp(104f, 120f, p)
        val leftHand = Offset(cx - handSpreadX, handY)
        val rightHand = Offset(cx + handSpreadX, handY)

        val leftPulley = drawCableTower(
            stackLeftX = 12f,
            topY = 28f,
            floorY = floorY,
            stackWidth = 42f,
            pulleyOnLeftSide = false,
            pulleyY = 96f,
            totalPlates = 8,
            movingPlates = 4,
            liftPx = stackLift,
            cableTarget = leftHand,
            accent = accent,
            drawCableToTarget = false
        )
        val rightPulley = drawCableTower(
            stackLeftX = 306f,
            topY = 28f,
            floorY = floorY,
            stackWidth = 42f,
            pulleyOnLeftSide = true,
            pulleyY = 96f,
            totalPlates = 8,
            movingPlates = 4,
            liftPx = stackLift,
            cableTarget = rightHand,
            accent = accent,
            drawCableToTarget = false
        )

        // Standing staggered-stance athlete
        val shoulderY = 92f
        val hipY = 152f
        val leftAnkle = Offset(cx - 18f, floorY - 10f)
        val rightAnkle = Offset(cx + 20f, floorY - 10f)
        val leftKnee = Offset(cx - 16f, 192f)
        val rightKnee = Offset(cx + 18f, 192f)

        drawSculptedLimb(
            Offset(cx - 12f, hipY + 8f), leftKnee, r1 = 11.5f, r2 = 8.4f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        drawSculptedLimb(
            Offset(cx + 12f, hipY + 8f), rightKnee, r1 = 11.5f, r2 = 8.4f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        drawSculptedLimb(
            leftKnee, leftAnkle, r1 = 8.0f, r2 = 5.0f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawSculptedLimb(
            rightKnee, rightAnkle, r1 = 8.0f, r2 = 5.0f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
        drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(
            center = Offset(cx - 11f, shoulderY + 14f),
            rx = 9.0f, ry = 8.5f, angleDeg = 0f, intensity = p, accent = accent
        )
        drawMuscleActivationGlow(
            center = Offset(cx + 11f, shoulderY + 14f),
            rx = 9.0f, ry = 8.5f, angleDeg = 0f, intensity = p, accent = accent
        )
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        // Active cables passing cleanly in front of torso to handles
        drawBraidedCable(listOf(leftPulley, leftHand))
        drawBraidedCable(listOf(rightPulley, rightHand))

        // Arms sweeping with natural soft elbows (3D-projected horizontal adduction arc)
        val leftShoulder = Offset(cx - 23f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 23f, shoulderY + 3f)
        val elbowSpreadX = lerp(55f, 36f, p)
        val elbowY = lerp(104f, 118f, p)
        val leftElbow = Offset(cx - elbowSpreadX, elbowY)
        val rightElbow = Offset(cx + elbowSpreadX, elbowY)

        drawSculptedLimb(leftShoulder, leftElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(leftShoulder, radius = 8.8f, isFar = false)
        drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.42f), lerp(leftShoulder.y, leftElbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(leftElbow, leftHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawSculptedLimb(rightShoulder, rightElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(rightShoulder, radius = 8.8f, isFar = false)
        drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.42f), lerp(rightShoulder.y, rightElbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(rightElbow, rightHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawErgonomicHandle(leftHand, gripLength = 12f, angleDeg = 10f, accent = accent)
        drawErgonomicHandle(rightHand, gripLength = 12f, angleDeg = -10f, accent = accent)
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}
