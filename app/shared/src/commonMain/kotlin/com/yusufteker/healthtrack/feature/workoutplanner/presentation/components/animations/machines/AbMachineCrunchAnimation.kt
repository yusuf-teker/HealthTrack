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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFoamRollerPad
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
import kotlin.math.cos
import kotlin.math.sin

/**
 * Commercial Seated Ab Crunch Machine (`ab_machine_crunch`).
 * Side-profile view facing right:
 *  - Rear 9-plate selectorized weight stack rising `p * 28f`
 *  - Contoured seat, lumbar pivot pad, front-mounted shin-lock foam roller clear of shins
 *  - Rigid rear-pivoted crunch lever arm rotating behind torso up to shoulder pad & bilateral handles
 *  - `p = 0`: slight -8° upright lean; `p = 1`: controlled 32° forward abdominal crunch
 */
object AbMachineCrunchAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(178f, 134f)
        )

        val stackLiftPx = p * 28f

        // 1. Rear Commercial Weight Stack Tower
        val stackAnchor = drawCommercialWeightStack(
            leftX = 42f,
            topY = 34f,
            bottomY = floorY,
            width = 60f,
            totalPlates = 9,
            movingPlates = 5,
            liftPx = stackLiftPx,
            accent = accent
        )

        // 2. Machine Structural Frame
        val crunchPivot = Offset(132f, 148f)
        drawRubberMachineFoot(122f, floorY, 18f)
        drawRubberMachineFoot(228f, floorY, 20f)
        drawSteelBeam(Offset(96f, floorY - 5f), Offset(234f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(162f, floorY - 5f), Offset(162f, 168f), thickness = 8.0f)
        drawSteelBeam(Offset(118f, floorY - 5f), Offset(118f, 44f), thickness = 7.5f)
        drawSteelBeam(Offset(118f, 152f), Offset(162f, 168f), thickness = 6.0f)
        drawSteelBeam(Offset(118f, 148f), crunchPivot, thickness = 6.5f)

        // Cable routing
        val pTopTower = Offset(72f, 44f)
        val pRearCam = Offset(118f, 44f)
        drawBraidedCable(listOf(stackAnchor, pTopTower, pRearCam, crunchPivot))
        drawPulleyWheel(pTopTower, radius = 6.0f)
        drawPulleyWheel(pRearCam, radius = 5.2f)

        // Contoured Seat & Lumbar Support Pad
        drawLeatherPad(center = Offset(168f, 164f), width = 66f, height = 14f, angleDeg = -2f, cornerRadius = 6f)
        drawLeatherPad(center = Offset(138f, 142f), width = 16f, height = 34f, angleDeg = -8f, cornerRadius = 6f)

        // 3. Rigid Torso & Lever Kinematics (-8° upright -> 32° forward flexion)
        val hip = Offset(158f, 152f)
        val torsoLen = 52f
        val torsoAngleDeg = lerp(-8f, 32f, p)
        val torsoRad = torsoAngleDeg * PI.toFloat() / 180f

        val shoulder = Offset(
            x = hip.x + sin(torsoRad) * torsoLen,
            y = hip.y - cos(torsoRad) * torsoLen
        )
        val neckBase = Offset(
            x = shoulder.x + sin(torsoRad) * 9f + 2f,
            y = shoulder.y - cos(torsoRad) * 9f
        )

        val leverAngleDeg = torsoAngleDeg - 14f
        val leverRad = leverAngleDeg * PI.toFloat() / 180f
        val leverElbow = Offset(
            x = crunchPivot.x + sin(leverRad) * 56f,
            y = crunchPivot.y - cos(leverRad) * 56f
        )

        val shoulderPadPos = Offset(
            x = shoulder.x + cos(torsoRad) * 8f,
            y = shoulder.y + sin(torsoRad) * 8f
        )
        val nearHandle = Offset(
            x = shoulder.x + cos(torsoRad) * 29f + sin(torsoRad) * 4f,
            y = shoulder.y + sin(torsoRad) * 29f - cos(torsoRad) * 4f
        )
        val farHandle = nearHandle + Offset(5f, -3f)
        val handleAngleDeg = 14f + torsoAngleDeg

        // Far handle strut & far arm gripping far handle
        drawChromeBar(shoulderPadPos + Offset(4f, -2f), farHandle, thickness = 4.0f)
        drawErgonomicHandle(farHandle, gripLength = 12f, angleDeg = handleAngleDeg, accent = accent.copy(alpha = 0.5f))
        val farShoulder = shoulder + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHandle, 28f, 27f, bendDir = 1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.6f, r2 = 5.4f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farHandle, r1 = 5.2f, r2 = 4.0f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawGrippingHand(farHandle, isFar = true)

        // Far leg & near leg anchored behind shin roller
        val farHip = hip + Offset(4f, -2f)
        val farKnee = Offset(212f, 156f)
        val farAnkle = Offset(210f, floorY - 9f)
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.0f, r2 = 8.4f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        val nearKnee = Offset(207f, 158f)
        val nearAnkle = Offset(205f, floorY - 8.5f)
        drawSculptedLimb(
            hip, nearKnee, r1 = 12.8f, r2 = 8.8f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.62f), lerp(hip.y, nearKnee.y, 0.62f))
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

        // Front-mounted Shin Lock Roller Pad resting cleanly in front of shins
        val shinLockPos = Offset(220f, 202f)
        drawSteelBeam(Offset(228f, floorY - 5f), shinLockPos, thickness = 4.8f)
        drawFoamRollerPad(center = shinLockPos, radius = 8.2f, accent = accent)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(0f, 30f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        // Rectus Abdominis Bio-Telemetry Glow (aligned along rotated torso forward normal)
        val abMid = Offset(lerp(hip.x, shoulder.x, 0.46f), lerp(hip.y, shoulder.y, 0.46f))
        drawMuscleActivationGlow(
            center = Offset(abMid.x + cos(torsoRad) * 9.5f, abMid.y + sin(torsoRad) * 9.5f),
            rx = 7.2f, ry = 13.5f, angleDeg = torsoAngleDeg, intensity = p, accent = accent
        )

        // 4. Rigid Rear-Pivoted Crunch Lever Arm, Shoulder Pad & Forward Handles
        drawSteelBeam(crunchPivot, leverElbow, thickness = 6.0f)
        drawChromeBar(leverElbow, shoulderPadPos, thickness = 4.6f)
        drawChromeBar(shoulderPadPos, nearHandle, thickness = 4.4f)
        drawPivotCamHub(center = crunchPivot, radius = 9.0f, rotationDeg = p * 36f, accent = accent)
        drawLeatherPad(
            center = shoulderPadPos,
            width = 14f,
            height = 20f,
            angleDeg = torsoAngleDeg,
            cornerRadius = 5.5f
        )
        drawErgonomicHandle(nearHandle, gripLength = 13f, angleDeg = handleAngleDeg, accent = accent)

        // Near arm gripping forward handle (realistic upperArm/forearm lengths)
        val nearElbow = solveTwoBoneIk(shoulder, nearHandle, 28f, 27f, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.4f, r2 = 6.0f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.45f), lerp(shoulder.y, nearElbow.y, 0.45f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.4f, r2 = 8.0f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(
            nearElbow, nearHandle, r1 = 5.8f, r2 = 4.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearHandle, isFar = false)
    }
}
