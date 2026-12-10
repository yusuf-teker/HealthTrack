package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
 * Commercial Converging Seated Chest Press (`chest_press_machine`).
 * Side-profile view with 9-plate selectorized weight stack, overhead cam hub, dual converging
 * press lever arms, chrome adjustable seat post, and constant-length 2-bone IK arms.
 */
object ChestPressAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(178f, 128f)
        )

        val stackLiftPx = p * 30f

        // 1. Rear Commercial Selectorized Weight Stack Tower
        val stackCableAnchor = drawCommercialWeightStack(
            leftX = 44f,
            topY = 30f,
            bottomY = floorY,
            width = 62f,
            totalPlates = 9,
            movingPlates = 5,
            liftPx = stackLiftPx,
            accent = accent
        )

        // 2. Machine Structural Steel Frame
        val baseLeft = Offset(98f, floorY - 5f)
        val baseRight = Offset(250f, floorY - 5f)
        val rearBottom = Offset(112f, floorY - 5f)
        val rearTop = Offset(120f, 38f)
        val overheadPivot = Offset(194f, 44f)

        drawRubberMachineFoot(128f, floorY, 18f)
        drawRubberMachineFoot(246f, floorY, 20f)

        drawSteelBeam(baseLeft, baseRight, thickness = 7.5f)
        drawSteelBeam(rearBottom, rearTop, thickness = 8.0f)
        drawSteelBeam(Offset(102f, 154f), Offset(164f, 174f), thickness = 6.0f)
        drawSteelBeam(rearTop, overheadPivot, thickness = 8.5f)
        drawSteelBeam(Offset(119f, 70f), Offset(152f, 40f), thickness = 5.5f)

        val seatColBase = Offset(168f, floorY - 6f)
        val seatColSleeveTop = Offset(164f, 182f)
        val seatPostTop = Offset(162f, 164f)
        drawSteelBeam(seatColBase, seatColSleeveTop, thickness = 9.0f)
        drawChromeBar(Offset(164f, 184f), seatPostTop, thickness = 5.5f)
        for (hIdx in 0..2) {
            drawCircle(
                color = Color(0xFF1E293B),
                radius = 1.1f,
                center = Offset(163.2f, 169f + hIdx * 4.5f)
            )
        }
        drawCircle(color = accent, radius = 3.2f, center = Offset(172f, 192f))

        drawSteelBeam(Offset(135f, 166f), Offset(124f, 68f), thickness = 6.0f)
        drawSteelBeam(Offset(116f, 108f), Offset(131f, 108f), thickness = 5.0f)

        // 3. Pulley System & Braided Cable Routing (bottom wrap on overhead cam resists forward press)
        val topTowerPulley = Offset(75f, 40f)
        val rearCornerPulley = Offset(120f, 40f)
        drawBraidedCable(
            listOf(
                stackCableAnchor,
                topTowerPulley,
                rearCornerPulley,
                Offset(overheadPivot.x, overheadPivot.y + 8f)
            )
        )
        drawPulleyWheel(topTowerPulley, radius = 6.2f)
        drawPulleyWheel(rearCornerPulley, radius = 5.5f)

        // 4. Press Lever Geometry (elbows stay clearly forward of backrest at start)
        val thetaDeg = lerp(-6f, 24f, p)
        val thetaRad = thetaDeg * PI.toFloat() / 180f
        val bendRad = (thetaDeg - 16f) * PI.toFloat() / 180f
        val bendDist = 48f
        val handleDist = 84f

        val nearBend = Offset(
            overheadPivot.x + sin(bendRad) * bendDist,
            overheadPivot.y + cos(bendRad) * bendDist
        )
        val nearHandle = Offset(
            overheadPivot.x + sin(thetaRad) * handleDist,
            overheadPivot.y + cos(thetaRad) * handleDist
        )

        val farOffset = Offset(8f, -3.5f)
        val farPivot = overheadPivot + Offset(4f, -2f)
        val farBend = nearBend + farOffset
        val farHandle = nearHandle + farOffset

        drawSteelBeam(
            farPivot, farBend, thickness = 5.5f,
            lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E)
        )
        drawSteelBeam(
            farBend, Offset(farHandle.x, farHandle.y - 6f), thickness = 5.0f,
            lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E)
        )
        drawErgonomicHandle(farHandle, gripLength = 13f, angleDeg = thetaDeg * 0.35f, accent = accent.copy(alpha = 0.5f))

        // 5. Ergonomic Contoured Leather Upholstery Pads
        drawLeatherPad(center = Offset(168f, 162f), width = 68f, height = 14f, angleDeg = -3f, cornerRadius = 6f)
        drawLeatherPad(center = Offset(137f, 118f), width = 16f, height = 74f, angleDeg = -7.5f, cornerRadius = 6.5f)
        drawLeatherPad(center = Offset(132f, 66f), width = 14f, height = 24f, angleDeg = -6f, cornerRadius = 5.5f)

        // 6. Realistic Seated Athlete (Constant Bone Lengths, Neck Locked to Shoulder)
        val hip = Offset(156f, 152f)
        val shoulder = Offset(147f + p * 2.5f, 102f - p * 0.4f)
        val neckBase = Offset(shoulder.x + 1f, shoulder.y - 10f)
        val upperArmLen = 43f
        val forearmLen = 43f

        // Far arm
        val farShoulder = shoulder + Offset(5f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHandle, upperArmLen, forearmLen, bendDir = 1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.6f, r2 = 5.6f,
            muscleBulgeFront = 0.14f, muscleBulgeBack = 0.10f,
            lightColor = GymStudioPalette.SkinFarLight,
            midColor = GymStudioPalette.SkinFarDark,
            shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farHandle, r1 = 5.4f, r2 = 4.0f,
            muscleBulgeFront = 0.12f, muscleBulgeBack = 0.06f,
            lightColor = GymStudioPalette.SkinFarLight,
            midColor = GymStudioPalette.SkinFarDark,
            shadowColor = Color(0xFF4F3427)
        )
        drawGrippingHand(farHandle, isFar = true)

        // Far leg
        val farHip = Offset(161f, 151f)
        val farKnee = Offset(214f, 155f)
        val farAnkle = Offset(219f, floorY - 9f)
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.0f, r2 = 8.4f,
            muscleBulgeFront = 0.16f, muscleBulgeBack = 0.10f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            muscleBulgeFront = 0.06f, muscleBulgeBack = 0.22f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        val nearKnee = Offset(209f, 157f)
        val nearAnkle = Offset(213f, floorY - 8.5f)
        drawSculptedLimb(
            hip, nearKnee, r1 = 12.8f, r2 = 8.8f,
            muscleBulgeFront = 0.18f, muscleBulgeBack = 0.12f, bulgePos = 0.45f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.64f), lerp(hip.y, nearKnee.y, 0.64f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 14.0f, r2 = 11.2f,
            muscleBulgeFront = 0.14f, muscleBulgeBack = 0.10f,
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
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.6f)

        // Pectoralis Major glow
        drawMuscleActivationGlow(
            center = Offset(shoulder.x + 12.5f, shoulder.y + 10.5f),
            rx = 9.5f, ry = 12.0f, angleDeg = -10f, intensity = p, accent = accent
        )

        // Near press lever & hub
        drawSteelBeam(overheadPivot, nearBend, thickness = 6.5f)
        drawSteelBeam(nearBend, Offset(nearHandle.x, nearHandle.y - 6f), thickness = 5.8f)
        drawPivotCamHub(center = overheadPivot, radius = 9.5f, rotationDeg = -p * 36f, accent = accent)
        drawErgonomicHandle(nearHandle, gripLength = 15f, angleDeg = thetaDeg * 0.35f, accent = accent)

        // Near arm
        val nearElbow = solveTwoBoneIk(shoulder, nearHandle, upperArmLen, forearmLen, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.8f, r2 = 6.4f,
            muscleBulgeFront = 0.18f, muscleBulgeBack = 0.15f, bulgePos = 0.48f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.8f, r2 = 8.4f,
            muscleBulgeFront = 0.10f, muscleBulgeBack = 0.08f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.6f, isClothed = true)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.12f + p * 0.24f), Color.Transparent),
                center = Offset(shoulder.x + 3f, shoulder.y + 1f),
                radius = 10f
            ),
            radius = 10f,
            center = Offset(shoulder.x + 3f, shoulder.y + 1f)
        )
        drawSculptedLimb(
            nearElbow, nearHandle, r1 = 6.2f, r2 = 4.5f,
            muscleBulgeFront = 0.18f, muscleBulgeBack = 0.08f, bulgePos = 0.32f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearHandle, isFar = false)
    }
}
