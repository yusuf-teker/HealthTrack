package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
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
    drawCommercialWeightStack(
        leftX = cx - 32f,
        topY = 26f,
        bottomY = floorY,
        width = 64f,
        totalPlates = 9,
        movingPlates = 5,
        liftPx = stackLiftPx,
        accent = accent
    )

    // 2. Overhead Cam Crossbar & Dual Pivot Hubs
    drawRubberMachineFoot(cx - 46f, floorY, 18f)
    drawRubberMachineFoot(cx + 46f, floorY, 18f)
    drawSteelBeam(Offset(cx - 50f, floorY - 5f), Offset(cx + 50f, floorY - 5f), thickness = 7.0f)

    val leftCam = Offset(cx - 50f, 34f)
    val rightCam = Offset(cx + 50f, 34f)
    drawSteelBeam(leftCam, rightCam, thickness = 7.5f)

    // Seat pedestal
    drawSteelBeam(Offset(cx, floorY - 5f), Offset(cx, 180f), thickness = 8.5f)
    drawLeatherPad(center = Offset(cx, 178f), width = 64f, height = 13f, angleDeg = 0f, cornerRadius = 6f)

    // 3. Swing Arm Kinematics
    // Pec Deck: wide open (±76) -> center squeeze (±18)
    // Reverse Pec Deck: narrow front (±20) -> wide rear squeeze (±78)
    val handOffsetX = if (isReverse) lerp(20f, 78f, p) else lerp(76f, 18f, p)
    val handY = lerp(114f, 118f, p)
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

    // 5. Torso & Head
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
        // Rear Deltoids & Upper Back Bio-Telemetry Glow
        drawMuscleActivationGlow(
            center = Offset(cx - 19f, shoulderY + 6f),
            rx = 7.5f, ry = 8.5f, angleDeg = 12f, intensity = p, accent = accent
        )
        drawMuscleActivationGlow(
            center = Offset(cx + 19f, shoulderY + 6f),
            rx = 7.5f, ry = 8.5f, angleDeg = -12f, intensity = p, accent = accent
        )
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
    }

    drawFrontHead(neckBase = Offset(cx, shoulderY - 5f), tiltDeg = 0f)

    // 6. Symmetric Sweeping Arms (3D-projected butterfly arc, elbows never cross centerline)
    val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
    val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
    val elbowOffsetX = if (isReverse) lerp(32f, 56f, p) else lerp(56f, 32f, p)
    val elbowY = handY + 10f
    val leftElbow = Offset(cx - elbowOffsetX, elbowY)
    val rightElbow = Offset(cx + elbowOffsetX, elbowY)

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
    drawSculptedLimb(
        rightElbow, rightHand, r1 = 6.0f, r2 = 4.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )

    // Contoured forearm/grip pads on bars
    drawLeatherPad(center = leftHand, width = 10f, height = 22f, angleDeg = 0f, cornerRadius = 4f)
    drawLeatherPad(center = rightHand, width = 10f, height = 22f, angleDeg = 0f, cornerRadius = 4f)
    drawGrippingHand(leftHand, isFar = false)
    drawGrippingHand(rightHand, isFar = false)
}
