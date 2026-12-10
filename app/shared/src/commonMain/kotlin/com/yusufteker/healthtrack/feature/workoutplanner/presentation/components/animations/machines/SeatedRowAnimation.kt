package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPulleyWheel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Commercial Seated Cable Row (`seated_cable_row`).
 * Side-profile view facing right:
 *  - Right-side 9-plate selectorized weight stack tower, bracket-mounted low pulley, horizontal cable
 *  - Long contoured bench seat, angled diamond-plate foot braces where sneakers press flush
 *  - Rigid neutral spine with gentle forward reach at start, zero arm IK overflow, elbows driving
 *    cleanly behind torso at peak contraction with mid-back / latissimus dorsi activation glow
 */
object SeatedRowAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(180f, 140f)
        )

        val stackLiftPx = p * 30f

        // 1. Front/Right Commercial Weight Stack Tower
        val stackAnchor = drawCommercialWeightStack(
            leftX = 258f,
            topY = 36f,
            bottomY = floorY,
            width = 60f,
            totalPlates = 9,
            movingPlates = 5,
            liftPx = stackLiftPx,
            accent = accent
        )

        // 2. Long Commercial Seated Row Frame, Pulley Upright & Angled Footplates
        drawRubberMachineFoot(82f, floorY, 18f)
        drawRubberMachineFoot(244f, floorY, 18f)

        // Main low horizontal rail
        drawSteelBeam(Offset(76f, floorY - 5f), Offset(264f, floorY - 5f), thickness = 7.5f)
        // Seat support pedestals
        drawSteelBeam(Offset(96f, floorY - 5f), Offset(96f, 174f), thickness = 7.5f)
        drawSteelBeam(Offset(172f, floorY - 5f), Offset(172f, 174f), thickness = 7.5f)
        // Front pulley stanchion column connecting tower to low pulley housing
        drawSteelBeam(Offset(256f, floorY - 5f), Offset(256f, 44f), thickness = 6.5f)
        drawSteelBeam(Offset(256f, 134f), Offset(246f, 134f), thickness = 6.0f)
        // Angled footplate support strut
        drawSteelBeam(Offset(216f, floorY - 5f), Offset(244f, 152f), thickness = 7.5f)
        // Textured angled foot brace pad
        drawSteelBeam(
            Offset(226f, 188f), Offset(242f, 154f), thickness = 8.5f,
            lightColor = Color(0xFF475569), midColor = Color(0xFF1E293B), darkColor = Color(0xFF0B111C)
        )

        // Bench seat pad
        drawLeatherPad(center = Offset(134f, 168f), width = 92f, height = 14f, angleDeg = 0f, cornerRadius = 6f)

        // 3. Low Pulley & Horizontal Cable Routing
        val topTowerPulley = Offset(288f, 46f)
        val midTowerPulley = Offset(256f, 46f)
        val lowRowPulley = Offset(248f, 134f)
        val nearGrip = Offset(lerp(202f, 148f, p), lerp(132f, 136f, p))
        val farGrip = nearGrip + Offset(4f, -3f)

        drawBraidedCable(
            listOf(
                stackAnchor,
                topTowerPulley,
                midTowerPulley,
                lowRowPulley,
                nearGrip
            )
        )
        drawPulleyWheel(topTowerPulley, radius = 5.8f)
        drawPulleyWheel(midTowerPulley, radius = 5.0f)
        drawPulleyWheel(lowRowPulley, radius = 6.2f, accent = accent)

        // 4. Realistic Seated Athlete (Rigid Torso + Bounded Arm Reach)
        val hip = Offset(124f, 156f)
        val torsoLen = 54f
        val leanRad = lerp(12f, -4f, p) * PI.toFloat() / 180f
        val shoulder = Offset(
            x = hip.x + sin(leanRad) * torsoLen,
            y = hip.y - cos(leanRad) * torsoLen
        )
        val neckBase = Offset(shoulder.x + sin(leanRad) * 9f + 1f, shoulder.y - cos(leanRad) * 9f)
        val upperArmLen = 38f
        val forearmLen = 37f

        // Far arm
        val farShoulder = shoulder + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farGrip, upperArmLen, forearmLen, bendDir = 1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.4f, r2 = 5.4f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farGrip, r1 = 5.2f, r2 = 4.0f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawGrippingHand(farGrip, isFar = true)

        // Far leg braced cleanly against footplate face
        val farHip = Offset(129f, 154f)
        val farAnkle = Offset(223f, 163f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 52f, 49f, bendDir = -1f)
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.0f, r2 = 8.4f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = -64f, accent = accent, isFar = true)

        // Near leg braced cleanly against footplate face
        val nearAnkle = Offset(219f, 165f)
        val nearKnee = solveTwoBoneIk(hip, nearAnkle, 52f, 49f, bendDir = -1f)
        drawSculptedLimb(
            hip, nearKnee, r1 = 12.8f, r2 = 8.8f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.56f), lerp(hip.y, nearKnee.y, 0.56f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 14.0f, r2 = 11.4f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        drawSculptedLimb(
            nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.25f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = -64f, accent = accent, isFar = false)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(6f, 0f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.4f)

        // Mid-Back / Latissimus Dorsi Bio-Telemetry Glow
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, shoulder.x, 0.56f) - 5.5f, lerp(hip.y, shoulder.y, 0.56f)),
            rx = 7.5f, ry = 14.5f, angleDeg = 6f, intensity = p, accent = accent
        )

        // V-Grip Handle
        drawErgonomicHandle(nearGrip, gripLength = 14f, angleDeg = 6f, accent = accent)

        // Near arm pulling elbow behind torso
        val nearElbow = solveTwoBoneIk(shoulder, nearGrip, upperArmLen, forearmLen, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.8f, r2 = 6.4f,
            muscleBulgeFront = 0.18f, muscleBulgeBack = 0.14f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.8f, r2 = 8.4f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.5f, isClothed = true)
        drawSculptedLimb(
            nearElbow, nearGrip, r1 = 6.2f, r2 = 4.5f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearGrip, isFar = false)
    }
}
