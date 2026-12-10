package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFloorShadow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFoamRollerPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPulleyWheel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import kotlin.math.PI
import kotlin.math.sin

/**
 * Commercial Wide-Grip Lat Pulldown (`lat_pulldown`).
 */
object WideGripLatPulldownAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawLatPulldownMachine(p = p, accent = accent, isCloseGrip = false)
    }
}

/**
 * Commercial Close-Grip V-Bar Lat Pulldown (`close_grip_lat_pulldown`).
 */
object CloseGripLatPulldownAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawLatPulldownMachine(p = p, accent = accent, isCloseGrip = true)
    }
}

private fun DrawScope.drawLatPulldownMachine(
    p: Float,
    accent: Color,
    isCloseGrip: Boolean
) {
    val floorY = 236f
    val cx = 180f
    drawStudioFloorAndSpotlight(
        floorY = floorY,
        accent = accent,
        spotlightCenter = Offset(cx, 124f)
    )

    val stackLiftPx = p * 28f

    // 1. Rear Centered Commercial Weight Stack Tower
    val stackAnchor = drawCommercialWeightStack(
        leftX = cx - 32f,
        topY = 22f,
        bottomY = floorY,
        width = 64f,
        totalPlates = 9,
        movingPlates = 5,
        liftPx = stackLiftPx,
        accent = accent
    )

    // 2. Overhead Pulldown Boom & Frame
    drawRubberMachineFoot(cx - 46f, floorY, 18f)
    drawRubberMachineFoot(cx + 46f, floorY, 18f)
    drawSteelBeam(Offset(cx - 50f, floorY - 5f), Offset(cx + 50f, floorY - 5f), thickness = 7.0f)
    drawSteelBeam(Offset(cx - 44f, 18f), Offset(cx + 44f, 18f), thickness = 8.0f)

    // Seat column & thigh-lock support upright
    drawSteelBeam(Offset(cx, floorY - 5f), Offset(cx, 180f), thickness = 8.5f)
    drawChromeBar(Offset(cx, 158f), Offset(cx, 186f), thickness = 5.0f)

    // Rear stack cable segment feeding overhead pulley
    val barY = if (isCloseGrip) lerp(48f, 110f, p) else lerp(46f, 106f, p)
    val pulleyCenter = Offset(cx, 24f)
    drawBraidedCable(listOf(stackAnchor, pulleyCenter))
    drawPulleyWheel(pulleyCenter, radius = 6.2f, accent = accent)

    // 3. Seat Pad & Seated Legs (Symmetric Front View)
    drawLeatherPad(center = Offset(cx, 178f), width = 68f, height = 13f, angleDeg = 0f, cornerRadius = 6f)

    val leftKnee = Offset(cx - 21f, 176f)
    val rightKnee = Offset(cx + 21f, 176f)
    val leftAnkle = Offset(cx - 23f, floorY - 10f)
    val rightAnkle = Offset(cx + 23f, floorY - 10f)

    drawSculptedLimb(
        leftKnee, leftAnkle, r1 = 8.8f, r2 = 5.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        rightKnee, rightAnkle, r1 = 8.8f, r2 = 5.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
    drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)

    // Knees / Thigh caps
    drawCircle(color = GymStudioPalette.ShortsLight, radius = 10.5f, center = leftKnee)
    drawCircle(color = GymStudioPalette.ShortsLight, radius = 10.5f, center = rightKnee)

    // 4. Sculpted Front-View Athlete Torso & Head
    val shoulderY = 110f
    val hipY = 166f
    drawFloorShadow(cx, floorY, 32f, 4f, 0.3f)
    drawFrontAthleticTorso(
        cx = cx,
        shoulderY = shoulderY,
        hipY = hipY,
        shoulderHalfW = 24.5f,
        waistHalfW = 16.5f,
        accent = accent
    )

    // Dual Horizontal Thigh-Lock Foam Rollers + Center Crossbar (drawn in front of shorts/thighs)
    drawSteelBeam(Offset(cx - 36f, 162f), Offset(cx + 36f, 162f), thickness = 4.6f)
    drawLeatherPad(center = Offset(cx - 23f, 162f), width = 26f, height = 11f, angleDeg = 0f, cornerRadius = 5.5f)
    drawLeatherPad(center = Offset(cx + 23f, 162f), width = 26f, height = 11f, angleDeg = 0f, cornerRadius = 5.5f)
    drawFoamRollerPad(center = Offset(cx - 36f, 162f), radius = 5.6f, accent = accent)
    drawFoamRollerPad(center = Offset(cx + 36f, 162f), radius = 5.6f, accent = accent)

    // Bilateral Latissimus Dorsi Bio-Telemetry Glow
    drawMuscleActivationGlow(
        center = Offset(cx - 18f, 136f),
        rx = 6.8f, ry = 16.5f, angleDeg = 10f, intensity = p, accent = accent
    )
    drawMuscleActivationGlow(
        center = Offset(cx + 18f, 136f),
        rx = 6.8f, ry = 16.5f, angleDeg = -10f, intensity = p, accent = accent
    )

    drawFrontHead(neckBase = Offset(cx, shoulderY - 5f), tiltDeg = 0f)

    // 5. Front Cable Drop (descends cleanly in front of head/chest to bar center)
    drawBraidedCable(listOf(pulleyCenter, Offset(cx, barY)))

    // 6. Symmetric Non-Collapsing Arms & Attachment Bar
    val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
    val rightShoulder = Offset(cx + 24f, shoulderY + 3f)

    val gripHalfW = if (isCloseGrip) 15f else 56f
    val leftHand = Offset(cx - gripHalfW, barY + (if (isCloseGrip) 8f else 5f))
    val rightHand = Offset(cx + gripHalfW, barY + (if (isCloseGrip) 8f else 5f))

    val leftElbow: Offset
    val rightElbow: Offset
    if (isCloseGrip) {
        // 3D-projected sagittal pull arc: upper arms swing smoothly downward & forward without collapsing
        val arcDeg = lerp(-102f, -242f, p)
        val armRad = arcDeg * PI.toFloat() / 180f
        val foreshortenedR = 30f - sin(p * PI.toFloat()) * 4f
        leftElbow = arcPoint(leftShoulder, foreshortenedR, armRad)
        val rightArcRad = (180f - arcDeg) * PI.toFloat() / 180f
        rightElbow = arcPoint(rightShoulder, foreshortenedR, rightArcRad)
    } else {
        leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 38f, 38f, bendDir = -1f)
        rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 38f, 38f, bendDir = 1f)
    }

    // Left arm
    drawSculptedLimb(
        leftShoulder, leftElbow, r1 = 8.4f, r2 = 6.2f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        leftShoulder,
        Offset(lerp(leftShoulder.x, leftElbow.x, 0.40f), lerp(leftShoulder.y, leftElbow.y, 0.40f)),
        r1 = 9.4f, r2 = 8.0f,
        lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
    )
    drawDeltoidCap(leftShoulder, radius = 8.0f, isClothed = true)
    drawSculptedLimb(
        leftElbow, leftHand, r1 = 6.0f, r2 = 4.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )

    // Right arm
    drawSculptedLimb(
        rightShoulder, rightElbow, r1 = 8.4f, r2 = 6.2f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        rightShoulder,
        Offset(lerp(rightShoulder.x, rightElbow.x, 0.40f), lerp(rightShoulder.y, rightElbow.y, 0.40f)),
        r1 = 9.4f, r2 = 8.0f,
        lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
    )
    drawDeltoidCap(rightShoulder, radius = 8.0f, isClothed = true)
    drawSculptedLimb(
        rightElbow, rightHand, r1 = 6.0f, r2 = 4.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )

    // 7. Chrome Lat Bar or V-Bar Attachment
    if (isCloseGrip) {
        val vPath = Path().apply {
            moveTo(leftHand.x - 2f, leftHand.y + 4f)
            lineTo(cx, barY)
            lineTo(rightHand.x + 2f, rightHand.y + 4f)
        }
        drawPath(
            path = vPath,
            color = GymStudioPalette.ChromeMid,
            style = Stroke(width = 4.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(color = accent, radius = 3.2f, center = Offset(cx, barY))
    } else {
        val barPath = Path().apply {
            moveTo(leftHand.x - 10f, leftHand.y + 5f)
            lineTo(leftHand.x + 12f, barY)
            lineTo(rightHand.x - 12f, barY)
            lineTo(rightHand.x + 10f, rightHand.y + 5f)
        }
        drawPath(
            path = barPath,
            color = GymStudioPalette.ChromeMid,
            style = Stroke(width = 4.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(color = accent, radius = 3.2f, center = Offset(cx, barY))
    }

    drawGrippingHand(leftHand, isFar = false)
    drawGrippingHand(rightHand, isFar = false)
}
