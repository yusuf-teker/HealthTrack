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

/**
 * Commercial Seated Ab Crunch Machine (`ab_machine_crunch`).
 * Side-profile view facing right:
 *  - Rear 9-plate selectorized weight stack rising `p * 28f`
 *  - Contoured seat, lumbar pivot pad, lower shin-lock foam roller
 *  - Overhead pivoted crunch lever arm with upper chest/shoulder pad & ear-level grip handles
 *  - `p = 0`: upright torso; `p = 1`: controlled 28° forward abdominal crunch with rectus abdominis glow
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
        val crunchPivot = Offset(148f, 152f)
        drawRubberMachineFoot(122f, floorY, 18f)
        drawRubberMachineFoot(226f, floorY, 20f)
        drawSteelBeam(Offset(96f, floorY - 5f), Offset(232f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(154f, floorY - 5f), Offset(154f, 168f), thickness = 8.0f)
        drawSteelBeam(Offset(118f, floorY - 5f), Offset(118f, 64f), thickness = 7.5f)
        drawSteelBeam(Offset(100f, 160f), Offset(156f, 168f), thickness = 6.0f)

        // Cable routing
        val pTopTower = Offset(72f, 44f)
        val pRearCam = Offset(118f, 44f)
        drawBraidedCable(listOf(stackAnchor, pTopTower, pRearCam, Offset(crunchPivot.x - 10f, crunchPivot.y)))
        drawPulleyWheel(pTopTower, radius = 6.0f)
        drawPulleyWheel(pRearCam, radius = 5.2f)

        // Contoured Seat & Lumbar Support Pad
        drawLeatherPad(center = Offset(164f, 162f), width = 66f, height = 14f, angleDeg = -2f, cornerRadius = 6f)
        drawLeatherPad(center = Offset(132f, 140f), width = 16f, height = 34f, angleDeg = -8f, cornerRadius = 6f)

        // 3. Athlete Crunch Kinematics (Upright -> 28° Forward Flexion)
        val hip = Offset(154f, 150f)
        val shoulder = Offset(lerp(148f, 174f, p), lerp(100f, 108f, p))
        val neckBase = Offset(shoulder.x + lerp(1f, 6f, p), shoulder.y - 10f)

        // Far leg & near leg anchored under shin roller
        val farHip = hip + Offset(4f, -2f)
        val farKnee = Offset(208f, 154f)
        val farAnkle = Offset(212f, floorY - 9f)
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.0f, r2 = 8.4f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        val nearKnee = Offset(203f, 156f)
        val nearAnkle = Offset(207f, floorY - 8.5f)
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

        // Shin lock roller pad
        val shinLockPos = Offset(215f, 198f)
        drawSteelBeam(Offset(204f, floorY - 6f), shinLockPos, thickness = 4.8f)
        drawFoamRollerPad(center = shinLockPos, radius = 8.2f, accent = accent)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 24f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        // Rectus Abdominis Bio-Telemetry Glow
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, shoulder.x, 0.42f) + 10f, lerp(hip.y, shoulder.y, 0.42f)),
            rx = 7.2f, ry = 13.5f, angleDeg = lerp(-4f, 24f, p), intensity = p, accent = accent
        )

        // 4. Pivoted Overhead Crunch Lever Arm, Chest Pad & Ear-Level Handles
        val chestPadCenter = Offset(shoulder.x + 12f, shoulder.y + 8f)
        val nearHandle = Offset(shoulder.x + 8f, shoulder.y - 16f)
        val farHandle = nearHandle + Offset(5f, -2f)

        // Far handle
        drawErgonomicHandle(farHandle, gripLength = 12f, angleDeg = 12f, accent = accent.copy(alpha = 0.5f))

        // Main crunch lever arm from crunchPivot up to chest pad & handle
        drawSteelBeam(crunchPivot, Offset(crunchPivot.x - 10f, shoulder.y + 12f), thickness = 6.0f)
        drawChromeBar(Offset(crunchPivot.x - 10f, shoulder.y + 12f), chestPadCenter, thickness = 4.6f)
        drawChromeBar(chestPadCenter, nearHandle, thickness = 4.4f)
        drawPivotCamHub(center = crunchPivot, radius = 9.0f, rotationDeg = p * 28f, accent = accent)
        drawLeatherPad(center = chestPadCenter, width = 14f, height = 22f, angleDeg = lerp(8f, 34f, p), cornerRadius = 5.5f)
        drawErgonomicHandle(nearHandle, gripLength = 13f, angleDeg = 12f, accent = accent)

        // Near arm gripping ear-level handle
        val nearElbow = solveTwoBoneIk(shoulder, nearHandle, 22f, 22f, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.4f, r2 = 6.0f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.45f), lerp(shoulder.y, nearElbow.y, 0.45f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.4f, r2 = 8.0f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawSculptedLimb(
            nearElbow, nearHandle, r1 = 5.8f, r2 = 4.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearHandle, isFar = false)
    }
}
