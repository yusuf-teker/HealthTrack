package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFloorShadow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPivotCamHub
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight

/**
 * Commercial Seated Hip Adductor Machine (`hip_adductor_machine`).
 */
object HipAdductorAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawHipMachine(p = p, accent = accent, isAbductor = false)
    }
}

/**
 * Commercial Seated Hip Abductor Machine (`hip_abductor_machine`).
 */
object HipAbductorAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawHipMachine(p = p, accent = accent, isAbductor = true)
    }
}

private fun DrawScope.drawHipMachine(
    p: Float,
    accent: Color,
    isAbductor: Boolean
) {
    val floorY = 236f
    val cx = 180f
    drawStudioFloorAndSpotlight(
        floorY = floorY,
        accent = accent,
        spotlightCenter = Offset(cx, 134f)
    )

    val stackLiftPx = p * 26f

    // 1. Rear Centered Commercial Weight Stack Tower
    val stackAnchor = drawCommercialWeightStack(
        leftX = cx - 32f,
        topY = 30f,
        bottomY = floorY,
        width = 64f,
        totalPlates = 9,
        movingPlates = 5,
        liftPx = stackLiftPx,
        accent = accent
    )

    // 2. Base Frame, Seat Pedestal, Backrest & Side Stabilization Handles
    drawRubberMachineFoot(cx - 50f, floorY, 18f)
    drawRubberMachineFoot(cx + 50f, floorY, 18f)
    drawSteelBeam(Offset(cx - 54f, floorY - 5f), Offset(cx + 54f, floorY - 5f), thickness = 7.5f)
    drawSteelBeam(Offset(cx, floorY - 5f), Offset(cx, 114f), thickness = 8.5f)

    // Cable routing from weight stack down to hip cam assembly
    val leftCamHub = Offset(cx - 14f, 176f)
    val rightCamHub = Offset(cx + 14f, 176f)
    drawBraidedCable(listOf(stackAnchor, Offset(cx, 44f), Offset(cx, 176f), leftCamHub))
    drawBraidedCable(listOf(Offset(cx, 176f), rightCamHub))

    // Backrest & Side stabilization handles
    drawLeatherPad(center = Offset(cx, 136f), width = 32f, height = 52f, angleDeg = 0f, cornerRadius = 7f)
    val leftGrip = Offset(cx - 38f, 166f)
    val rightGrip = Offset(cx + 38f, 166f)
    drawSteelBeam(Offset(cx - 24f, 174f), leftGrip, thickness = 4.5f)
    drawSteelBeam(Offset(cx + 24f, 174f), rightGrip, thickness = 4.5f)
    drawErgonomicHandle(leftGrip, gripLength = 12f, angleDeg = 90f, accent = accent)
    drawErgonomicHandle(rightGrip, gripLength = 12f, angleDeg = 90f, accent = accent)

    // Seat Pad
    drawLeatherPad(center = Offset(cx, 172f), width = 60f, height = 13f, angleDeg = 0f, cornerRadius = 6f)

    // 3. Torso, Head & Stabilizing Arms (drawn BEFORE legs so shorts never cover thighs/adductor glow!)
    val shoulderY = 106f
    val hipY = 162f
    drawFloorShadow(cx, floorY, 44f, 4f, 0.3f)
    drawFrontAthleticTorso(
        cx = cx,
        shoulderY = shoulderY,
        hipY = hipY,
        shoulderHalfW = 24f,
        waistHalfW = 16.5f,
        accent = accent
    )
    drawFrontHead(neckBase = Offset(cx, shoulderY - 5f), tiltDeg = 0f)

    val leftShoulder = Offset(cx - 23f, shoulderY + 3f)
    val rightShoulder = Offset(cx + 23f, shoulderY + 3f)
    val leftElbow = solveTwoBoneIk(leftShoulder, leftGrip, 34f, 34f, bendDir = 1f)
    val rightElbow = solveTwoBoneIk(rightShoulder, rightGrip, 34f, 34f, bendDir = -1f)

    drawSculptedLimb(
        leftShoulder, leftElbow, r1 = 8.2f, r2 = 6.0f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        leftShoulder,
        Offset(lerp(leftShoulder.x, leftElbow.x, 0.42f), lerp(leftShoulder.y, leftElbow.y, 0.42f)),
        r1 = 9.2f, r2 = 7.8f,
        lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
    )
    drawDeltoidCap(leftShoulder, radius = 8.0f, isClothed = true)
    drawSculptedLimb(
        leftElbow, leftGrip, r1 = 5.8f, r2 = 4.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )

    drawSculptedLimb(
        rightShoulder, rightElbow, r1 = 8.2f, r2 = 6.0f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        rightShoulder,
        Offset(lerp(rightShoulder.x, rightElbow.x, 0.42f), lerp(rightShoulder.y, rightElbow.y, 0.42f)),
        r1 = 9.2f, r2 = 7.8f,
        lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
    )
    drawDeltoidCap(rightShoulder, radius = 8.0f, isClothed = true)
    drawSculptedLimb(
        rightElbow, rightGrip, r1 = 5.8f, r2 = 4.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawGrippingHand(leftGrip, isFar = false)
    drawGrippingHand(rightGrip, isFar = false)

    // 4. Leg Swing Arm Kinematics & Elevated Footrest Pedals
    val kneeOffsetX = if (isAbductor) lerp(18f, 54f, p) else lerp(52f, 18f, p)
    val kneeY = 176f
    val pedalY = floorY - 12f
    val ankleY = pedalY - 8f

    val leftHipPivot = Offset(cx - 14f, 168f)
    val rightHipPivot = Offset(cx + 14f, 168f)
    val leftKnee = Offset(cx - kneeOffsetX, kneeY)
    val rightKnee = Offset(cx + kneeOffsetX, kneeY)
    val leftAnkle = Offset(cx - kneeOffsetX * 1.03f, ankleY)
    val rightAnkle = Offset(cx + kneeOffsetX * 1.03f, ankleY)

    // Pivoting chrome leg swing arms + footrest pedal bars
    drawChromeBar(leftCamHub, leftKnee + Offset(0f, 8f), thickness = 4.8f)
    drawChromeBar(rightCamHub, rightKnee + Offset(0f, 8f), thickness = 4.8f)
    drawChromeBar(leftKnee + Offset(0f, 8f), Offset(leftAnkle.x - 8f, pedalY), thickness = 4.4f)
    drawChromeBar(rightKnee + Offset(0f, 8f), Offset(rightAnkle.x + 8f, pedalY), thickness = 4.4f)
    // Footrest pedal platforms under sneakers
    drawSteelBeam(Offset(leftAnkle.x - 10f, pedalY), Offset(leftAnkle.x + 10f, pedalY), thickness = 5.0f)
    drawSteelBeam(Offset(rightAnkle.x - 10f, pedalY), Offset(rightAnkle.x + 10f, pedalY), thickness = 5.0f)

    val camRot = if (isAbductor) p * 45f else -p * 45f
    drawPivotCamHub(center = leftCamHub, radius = 6.5f, rotationDeg = camRot, accent = accent)
    drawPivotCamHub(center = rightCamHub, radius = 6.5f, rotationDeg = -camRot, accent = accent)

    // 5. Athlete Seated Legs & Knee Pads (foreground over torso/shorts)
    drawSculptedLimb(
        leftHipPivot, leftKnee, r1 = 12.0f, r2 = 8.8f,
        lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
    )
    drawSculptedLimb(
        rightHipPivot, rightKnee, r1 = 12.0f, r2 = 8.8f,
        lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
    )
    drawSculptedLimb(
        leftKnee, leftAnkle, r1 = 8.4f, r2 = 5.2f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        rightKnee, rightAnkle, r1 = 8.4f, r2 = 5.2f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawFrontTrainingSneaker(leftAnkle.x, pedalY, accent)
    drawFrontTrainingSneaker(rightAnkle.x, pedalY, accent)

    // Bio-Telemetry Muscle Glow: Inner Thigh (Adductor) vs Outer Glute/Hip (Abductor)
    if (isAbductor) {
        drawMuscleActivationGlow(
            center = Offset(cx - kneeOffsetX * 0.52f - 6f, 170f),
            rx = 11.0f, ry = 6.5f, angleDeg = -8f, intensity = p, accent = accent
        )
        drawMuscleActivationGlow(
            center = Offset(cx + kneeOffsetX * 0.52f + 6f, 170f),
            rx = 11.0f, ry = 6.5f, angleDeg = 8f, intensity = p, accent = accent
        )
    } else {
        drawMuscleActivationGlow(
            center = Offset(cx - kneeOffsetX * 0.45f + 4f, 174f),
            rx = 10.5f, ry = 6.2f, angleDeg = 6f, intensity = p, accent = accent
        )
        drawMuscleActivationGlow(
            center = Offset(cx + kneeOffsetX * 0.45f - 4f, 174f),
            rx = 10.5f, ry = 6.2f, angleDeg = -6f, intensity = p, accent = accent
        )
    }

    // Thigh Pad Placement + Mounting Brackets: Inner pads for Adductor, Outer pads for Abductor
    val padOffsetX = if (isAbductor) 10f else -10f
    val leftPadCenter = leftKnee + Offset(-padOffsetX, 0f)
    val rightPadCenter = rightKnee + Offset(padOffsetX, 0f)
    drawChromeBar(leftKnee + Offset(0f, 8f), leftPadCenter, thickness = 3.5f)
    drawChromeBar(rightKnee + Offset(0f, 8f), rightPadCenter, thickness = 3.5f)
    drawLeatherPad(center = leftPadCenter, width = 10f, height = 22f, angleDeg = 0f, cornerRadius = 4.5f)
    drawLeatherPad(center = rightPadCenter, width = 10f, height = 22f, angleDeg = 0f, cornerRadius = 4.5f)
}
