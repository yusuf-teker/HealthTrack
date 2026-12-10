package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBackHead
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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPulleyWheel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import kotlin.math.PI
import kotlin.math.sin

/**
 * Commercial Pec Deck Fly (`pec_deck_fly`).
 */
object PecDeckFlyAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawPecDeckMachine(p = p, accent = accent, isReverse = false)
    }
}

/**
 * Commercial Reverse Pec Deck Rear Delt Fly (`reverse_pec_deck`).
 */
object ReversePecDeckAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawPecDeckMachine(p = p, accent = accent, isReverse = true)
    }
}

private fun DrawScope.drawPecDeckMachine(
    p: Float,
    accent: Color,
    isReverse: Boolean
) {
    val floorY = 236f
    val cx = 180f
    drawStudioFloorAndSpotlight(
        floorY = floorY,
        accent = accent,
        spotlightCenter = Offset(cx, 126f)
    )

    val stackLiftPx = p * 28f

    // 1. Rear Centered Commercial Weight Stack Tower
    val stackAnchor = drawCommercialWeightStack(
        leftX = cx - 32f,
        topY = 26f,
        bottomY = floorY,
        width = 64f,
        totalPlates = 9,
        movingPlates = 5,
        liftPx = stackLiftPx,
        accent = accent
    )

    // 2. Overhead Cam Crossbar, Cables & Dual Pivot Hubs
    drawRubberMachineFoot(cx - 46f, floorY, 18f)
    drawRubberMachineFoot(cx + 46f, floorY, 18f)
    drawSteelBeam(Offset(cx - 50f, floorY - 5f), Offset(cx + 50f, floorY - 5f), thickness = 7.0f)

    val centerTopPulley = Offset(cx, 34f)
    val leftCam = Offset(cx - 50f, 34f)
    val rightCam = Offset(cx + 50f, 34f)
    drawSteelBeam(leftCam, rightCam, thickness = 7.5f)
    drawBraidedCable(listOf(stackAnchor, centerTopPulley, leftCam))
    drawBraidedCable(listOf(centerTopPulley, rightCam))
    drawPulleyWheel(centerTopPulley, radius = 5.4f, accent = accent)

    // Seat & backrest/chest support column
    drawSteelBeam(Offset(cx, floorY - 5f), Offset(cx, 108f), thickness = 8.5f)
    drawLeatherPad(center = Offset(cx, 134f), width = 30f, height = 56f, angleDeg = 0f, cornerRadius = 7f)
    drawLeatherPad(center = Offset(cx, 178f), width = 64f, height = 13f, angleDeg = 0f, cornerRadius = 6f)

    // 3. Circular 3D-Projected Swing Arm Kinematics (zero arm collapse)
    // Fly: open (80°) -> squeezed center (14°); Reverse: front narrow (16°) -> wide rear squeeze (82°)
    val flyDeg = if (isReverse) lerp(16f, 82f, p) else lerp(80f, 14f, p)
    val flyRad = flyDeg * PI.toFloat() / 180f
    val sinFly = sin(flyRad)

    val handOffsetX = 14f + sinFly * 64f
    val handY = 114f + (1f - sinFly) * 4f
    val leftHand = Offset(cx - handOffsetX, handY)
    val rightHand = Offset(cx + handOffsetX, handY)

    // Overhead swing arms descending to vertical chrome grip bars
    val leftElbowBar = Offset(leftHand.x, 54f)
    val rightElbowBar = Offset(rightHand.x, 54f)
    drawSteelBeam(leftCam, leftElbowBar, thickness = 5.5f)
    drawSteelBeam(rightCam, rightElbowBar, thickness = 5.5f)
    drawChromeBar(leftElbowBar, Offset(leftHand.x, handY + 14f), thickness = 4.6f)
    drawChromeBar(rightElbowBar, Offset(rightHand.x, handY + 14f), thickness = 4.6f)

    drawPivotCamHub(center = leftCam, radius = 8.0f, rotationDeg = if (isReverse) -p * 55f else p * 55f, accent = accent)
    drawPivotCamHub(center = rightCam, radius = 8.0f, rotationDeg = if (isReverse) p * 55f else -p * 55f, accent = accent)

    // 4. Seated Athlete Legs & Shoes
    val leftKnee = Offset(cx - 21f, 176f)
    val rightKnee = Offset(cx + 21f, 176f)
    val leftAnkle = Offset(cx - 23f, floorY - 10f)
    val rightAnkle = Offset(cx + 23f, floorY - 10f)
    drawFloorShadow(cx, floorY, 32f, 4f, 0.3f)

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
    drawCircle(color = GymStudioPalette.ShortsLight, radius = 10.5f, center = leftKnee)
    drawCircle(color = GymStudioPalette.ShortsLight, radius = 10.5f, center = rightKnee)

    // 5. Torso & Head (proper rear-view head for Reverse Pec Deck!)
    val shoulderY = 108f
    val hipY = 166f
    drawFrontAthleticTorso(
        cx = cx,
        shoulderY = shoulderY,
        hipY = hipY,
        shoulderHalfW = 24.5f,
        waistHalfW = 16.5f,
        accent = accent,
        isBackView = isReverse
    )

    if (isReverse) {
        // Rear Deltoids & Rhomboids Bio-Telemetry Glow
        drawMuscleActivationGlow(
            center = Offset(cx - 19f, shoulderY + 6f),
            rx = 7.5f, ry = 8.5f, angleDeg = 12f, intensity = p, accent = accent
        )
        drawMuscleActivationGlow(
            center = Offset(cx + 19f, shoulderY + 6f),
            rx = 7.5f, ry = 8.5f, angleDeg = -12f, intensity = p, accent = accent
        )
        drawBackHead(neckBase = Offset(cx, shoulderY - 5f), tiltDeg = 0f)
    } else {
        // Pectoralis Major Bio-Telemetry Glow
        drawMuscleActivationGlow(
            center = Offset(cx - 11f, shoulderY + 14f),
            rx = 9.0f, ry = 8.5f, angleDeg = 0f, intensity = p, accent = accent
        )
        drawMuscleActivationGlow(
            center = Offset(cx + 11f, shoulderY + 14f),
            rx = 9.0f, ry = 8.5f, angleDeg = 0f, intensity = p, accent = accent
        )
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f), tiltDeg = 0f)
    }

    // 6. Symmetric Sweeping Arms (maintains realistic 3D foreshortened segment proportions)
    val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
    val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
    val elbowOffsetX = 32f + sinFly * 24f
    val elbowY = shoulderY + 15f + (1f - sinFly) * 11f
    val leftElbow = Offset(cx - elbowOffsetX, elbowY)
    val rightElbow = Offset(cx + elbowOffsetX, elbowY)

    // Left arm
    drawSculptedLimb(
        leftShoulder, leftElbow, r1 = 8.4f, r2 = 6.2f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        leftShoulder,
        Offset(lerp(leftShoulder.x, leftElbow.x, 0.42f), lerp(leftShoulder.y, leftElbow.y, 0.42f)),
        r1 = 9.4f, r2 = 8.0f,
        lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
    )
    drawDeltoidCap(leftShoulder, radius = 8.2f, isClothed = true)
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
        Offset(lerp(rightShoulder.x, rightElbow.x, 0.42f), lerp(rightShoulder.y, rightElbow.y, 0.42f)),
        r1 = 9.4f, r2 = 8.0f,
        lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
    )
    drawDeltoidCap(rightShoulder, radius = 8.2f, isClothed = true)
    drawSculptedLimb(
        rightElbow, rightHand, r1 = 6.0f, r2 = 4.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )

    // Forearm pads for Pec Deck Fly; ergonomic vertical handles for Reverse Pec Deck
    if (isReverse) {
        drawErgonomicHandle(leftHand, gripLength = 16f, angleDeg = 0f, accent = accent)
        drawErgonomicHandle(rightHand, gripLength = 16f, angleDeg = 0f, accent = accent)
    } else {
        drawLeatherPad(center = leftHand, width = 10f, height = 22f, angleDeg = 0f, cornerRadius = 4f)
        drawLeatherPad(center = rightHand, width = 10f, height = 22f, angleDeg = 0f, cornerRadius = 4f)
    }
    drawGrippingHand(leftHand, isFar = false)
    drawGrippingHand(rightHand, isFar = false)
}
