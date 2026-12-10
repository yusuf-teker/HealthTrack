package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPivotCamHub
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPulleyWheel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import kotlin.math.PI

/**
 * Commercial Seated Shoulder Press Machine (`shoulder_press_machine`).
 * Side-profile view facing right:
 *  - Rear 9-plate selectorized weight stack, upright backrest + headrest, chrome seat post
 *  - Rigid C-curved overhead-clearing press lever rotating smoothly around rear cam pivot
 *  - Constant-length 2-bone IK arms + dynamic deltoid activation glow
 */
object ShoulderPressMachineAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(178f, 122f)
        )

        val stackLiftPx = p * 30f

        // 1. Rear Commercial Weight Stack Tower
        val stackAnchor = drawCommercialWeightStack(
            leftX = 44f,
            topY = 36f,
            bottomY = floorY,
            width = 60f,
            totalPlates = 9,
            movingPlates = 5,
            liftPx = stackLiftPx,
            accent = accent
        )

        // 2. Machine Frame (Rear upright mounts both pulley & overhead cam pivot cleanly)
        val leverPivot = Offset(112f, 54f)
        val pTopTower = Offset(74f, 46f)
        val pRearMid = Offset(112f, 40f)

        drawRubberMachineFoot(122f, floorY, 18f)
        drawRubberMachineFoot(244f, floorY, 20f)

        drawSteelBeam(Offset(96f, floorY - 5f), Offset(248f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(112f, floorY - 5f), pRearMid, thickness = 8.0f)
        drawSteelBeam(pTopTower, pRearMid, thickness = 5.5f)
        drawSteelBeam(Offset(102f, 162f), Offset(164f, 174f), thickness = 6.0f)

        // Seat column + chrome post
        drawSteelBeam(Offset(168f, floorY - 6f), Offset(164f, 184f), thickness = 9.0f)
        drawChromeBar(Offset(164f, 186f), Offset(162f, 166f), thickness = 5.5f)
        drawCircle(color = accent, radius = 3.2f, center = Offset(172f, 194f))

        // Backrest support
        drawSteelBeam(Offset(135f, 168f), Offset(128f, 74f), thickness = 6.0f)

        // 3. Cable & Pulleys
        drawBraidedCable(
            listOf(
                stackAnchor,
                pTopTower,
                pRearMid,
                Offset(leverPivot.x - 2f, leverPivot.y - 6f)
            )
        )
        drawPulleyWheel(pTopTower, radius = 6.0f)
        drawPulleyWheel(pRearMid, radius = 5.2f)

        // 4. Rigid Overhead-Clearing Press Lever (Constant Radii, Zero Head Clipping)
        val sweepDeg = lerp(24f, -15f, p)
        val sweepRad = sweepDeg * PI.toFloat() / 180f
        val bendRad = (sweepDeg - 38f) * PI.toFloat() / 180f

        val nearArmElbowJoint = arcPoint(leverPivot, 46f, bendRad)
        val nearHandle = arcPoint(leverPivot, 72f, sweepRad)
        val farHandle = nearHandle + Offset(7f, -3f)
        val farArmElbowJoint = nearArmElbowJoint + Offset(6f, -3f)

        // Far lever arm
        drawSteelBeam(
            leverPivot + Offset(4f, -2f), farArmElbowJoint, thickness = 5.5f,
            lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E)
        )
        drawSteelBeam(
            farArmElbowJoint, farHandle, thickness = 5.0f,
            lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E)
        )
        drawErgonomicHandle(farHandle, gripLength = 13f, angleDeg = 90f, accent = accent.copy(alpha = 0.5f))

        // 5. Leather Upholstery Pads
        drawLeatherPad(center = Offset(168f, 164f), width = 68f, height = 14f, angleDeg = -2f, cornerRadius = 6f)
        drawLeatherPad(center = Offset(137f, 122f), width = 16f, height = 74f, angleDeg = -5f, cornerRadius = 6.5f)
        drawLeatherPad(center = Offset(133f, 72f), width = 14f, height = 22f, angleDeg = -4f, cornerRadius = 5.5f)

        // 6. Realistic Seated Athlete (Constant Bone Lengths, Soft Lockout)
        val hip = Offset(156f, 154f)
        val shoulder = Offset(149f, 104f)
        val neckBase = Offset(150f, 94f)
        val upperArmLen = 38f
        val forearmLen = 38f

        // Far arm
        val farShoulder = shoulder + Offset(5f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHandle, upperArmLen, forearmLen, bendDir = 1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.6f, r2 = 5.6f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farHandle, r1 = 5.4f, r2 = 4.0f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawGrippingHand(farHandle, isFar = true)

        // Far leg
        val farHip = Offset(161f, 153f)
        val farKnee = Offset(214f, 157f)
        val farAnkle = Offset(219f, floorY - 9f)
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.0f, r2 = 8.4f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        val nearKnee = Offset(209f, 159f)
        val nearAnkle = Offset(213f, floorY - 8.5f)
        drawSculptedLimb(
            hip, nearKnee, r1 = 12.8f, r2 = 8.8f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.64f), lerp(hip.y, nearKnee.y, 0.64f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 14.0f, r2 = 11.2f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        drawSculptedLimb(
            nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.26f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawTrainingSneaker(nearAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 2f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.4f)

        // Near press lever arm & cam hub
        drawSteelBeam(leverPivot, nearArmElbowJoint, thickness = 6.2f)
        drawSteelBeam(nearArmElbowJoint, nearHandle, thickness = 5.6f)
        drawPivotCamHub(center = leverPivot, radius = 9.0f, rotationDeg = sweepDeg - 24f, accent = accent)
        drawErgonomicHandle(nearHandle, gripLength = 14f, angleDeg = 90f, accent = accent)

        // Near arm
        val nearElbow = solveTwoBoneIk(shoulder, nearHandle, upperArmLen, forearmLen, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.8f, r2 = 6.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.8f, r2 = 8.4f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.6f, isClothed = true)
        // Deltoid Bio-Telemetry Glow
        drawMuscleActivationGlow(
            center = Offset(shoulder.x + 1.5f, shoulder.y + 1.5f),
            rx = 9.0f, ry = 8.0f, angleDeg = 0f, intensity = p, accent = accent
        )
        drawSculptedLimb(
            nearElbow, nearHandle, r1 = 6.2f, r2 = 4.5f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearHandle, isFar = false)
    }
}
