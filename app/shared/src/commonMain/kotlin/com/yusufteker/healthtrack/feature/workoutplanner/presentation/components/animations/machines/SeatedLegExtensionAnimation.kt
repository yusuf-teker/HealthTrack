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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Commercial Seated Leg Extension (`leg_extension`).
 * Side-profile view with 4-pulley cable routing into knee-coaxial eccentric cam, sliding chrome
 * backrest rail, bilateral side stabilization handles, rigid ankle roller arm, and dynamic quad flex.
 */
object SeatedLegExtensionAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(188f, 134f)
        )

        val stackLiftPx = p * 30f

        val stackCableAnchor = drawCommercialWeightStack(
            leftX = 36f,
            topY = 36f,
            bottomY = floorY,
            width = 60f,
            totalPlates = 9,
            movingPlates = 5,
            liftPx = stackLiftPx,
            accent = accent
        )

        val camPivot = Offset(202f, 148f)
        drawRubberMachineFoot(120f, floorY, 18f)
        drawRubberMachineFoot(222f, floorY, 20f)

        drawSteelBeam(Offset(88f, floorY - 5f), Offset(228f, floorY - 5f), thickness = 7.5f)
        // Rear pulley upright + top bracket
        drawSteelBeam(Offset(104f, 166f), Offset(104f, 46f), thickness = 6.0f)
        drawSteelBeam(Offset(96f, 46f), Offset(104f, 46f), thickness = 5.5f)
        drawSteelBeam(Offset(132f, floorY - 5f), Offset(132f, 166f), thickness = 8.0f)
        drawSteelBeam(Offset(204f, floorY - 5f), camPivot, thickness = 8.5f)
        drawSteelBeam(Offset(92f, 166f), Offset(204f, 166f), thickness = 7.5f)
        drawSteelBeam(Offset(172f, floorY - 6f), Offset(204f, 190f), thickness = 5.5f)

        drawChromeBar(Offset(108f, 152f), Offset(136f, 152f), thickness = 4.8f)
        drawCircle(color = accent, radius = 3.0f, center = Offset(122f, 159f))
        drawSteelBeam(Offset(131f, 160f), Offset(112f, 82f), thickness = 6.0f)

        val pTopTower = Offset(66f, 46f)
        val pRearTop = Offset(104f, 46f)
        val pRearLow = Offset(104f, 166f)
        val pCamEntry = Offset(174f, 162f)
        drawBraidedCable(
            listOf(
                stackCableAnchor,
                pTopTower,
                pRearTop,
                pRearLow,
                pCamEntry,
                Offset(camPivot.x, camPivot.y + 11f)
            )
        )
        drawPulleyWheel(pTopTower, radius = 6.0f)
        drawPulleyWheel(pRearTop, radius = 5.2f)
        drawPulleyWheel(pRearLow, radius = 5.4f)
        drawPulleyWheel(pCamEntry, radius = 5.4f)

        val farGrip = Offset(177f, 160f)
        drawSteelBeam(
            Offset(154f, 164f), Offset(180f, 162f), thickness = 4.2f,
            lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E)
        )
        drawErgonomicHandle(farGrip, gripLength = 11f, angleDeg = 86f, accent = accent.copy(alpha = 0.5f))

        drawLeatherPad(center = Offset(126f, 114f), width = 16f, height = 74f, angleDeg = -14f, cornerRadius = 6.5f)
        drawLeatherPad(center = Offset(164f, 158f), width = 76f, height = 14f, angleDeg = -3.5f, cornerRadius = 6f)

        val phiDeg = lerp(4f, 84f, p)
        val phiRad = phiDeg * PI.toFloat() / 180f
        val shinUx = sin(phiRad)
        val shinUy = cos(phiRad)
        val frontNx = cos(phiRad)
        val frontNy = -sin(phiRad)

        val hip = Offset(148f, 146f)
        val shoulder = Offset(133f, 95f)
        val neckBase = Offset(shoulder.x - 2f, shoulder.y - 10f)

        val nearKnee = camPivot
        val farKnee = Offset(207f, 146f)
        val shinLen = 62f

        val nearAnkle = Offset(nearKnee.x + shinUx * shinLen, nearKnee.y + shinUy * shinLen)
        val farAnkle = Offset(farKnee.x + shinUx * shinLen, farKnee.y + shinUy * shinLen)
        val footAngleDeg = -phiDeg - p * 6f

        val rollerDist = 50f
        val rollerCenter = Offset(
            nearKnee.x + shinUx * rollerDist + frontNx * 12.6f,
            nearKnee.y + shinUy * rollerDist + frontNy * 12.6f
        )
        drawFoamRollerPad(center = rollerCenter + Offset(5f, -2.5f), radius = 8.4f, accent = accent.copy(alpha = 0.45f))

        // Far arm
        val farShoulder = shoulder + Offset(5f, -1.5f)
        val farElbow = solveTwoBoneIk(farShoulder, farGrip, 38f, 38f, bendDir = 1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.4f, r2 = 5.4f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farGrip, r1 = 5.2f, r2 = 4.0f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawGrippingHand(farGrip, isFar = true)

        // Far leg
        val farHip = Offset(153f, 144f)
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.0f, r2 = 8.4f,
            muscleBulgeFront = lerp(0.16f, 0.24f, p), muscleBulgeBack = 0.10f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.24f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(
            hip, nearKnee, r1 = 13.0f, r2 = 9.0f,
            muscleBulgeFront = lerp(0.18f, 0.28f, p), muscleBulgeBack = 0.10f, bulgePos = 0.46f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.52f), lerp(hip.y, nearKnee.y, 0.52f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 14.2f, r2 = 11.8f,
            muscleBulgeFront = 0.12f, muscleBulgeBack = 0.10f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f) - 5.5f),
            rx = 21.0f, ry = 7.2f, angleDeg = 3f, intensity = p, accent = accent
        )
        drawSculptedLimb(
            nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.26f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = false)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.4f)

        // Side handle & anchored near arm
        val nearGrip = Offset(172f, 162f)
        drawSteelBeam(Offset(146f, 164f), Offset(176f, 162f), thickness = 4.6f)
        drawErgonomicHandle(nearGrip, gripLength = 12f, angleDeg = 86f, accent = accent)

        val nearElbow = solveTwoBoneIk(shoulder, nearGrip, 38f, 38f, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.6f, r2 = 6.2f,
            muscleBulgeFront = 0.16f, muscleBulgeBack = 0.12f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.6f, r2 = 8.2f,
            muscleBulgeFront = 0.10f, muscleBulgeBack = 0.08f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(
            nearElbow, nearGrip, r1 = 6.0f, r2 = 4.4f,
            muscleBulgeFront = 0.15f, muscleBulgeBack = 0.08f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearGrip, isFar = false)

        // Foreground lever arm (coaxial with knee -> constant length), eccentric cam & ankle roller
        val leverMid = Offset(
            camPivot.x + shinUx * (rollerDist * 0.56f) + frontNx * 6.5f,
            camPivot.y + shinUy * (rollerDist * 0.56f) + frontNy * 6.5f
        )
        drawSteelBeam(camPivot, leverMid, thickness = 6.5f)
        drawChromeBar(leverMid, rollerCenter, thickness = 4.6f)
        drawPivotCamHub(center = camPivot, radius = 11.5f, rotationDeg = -p * 82f, accent = accent)
        drawFoamRollerPad(center = rollerCenter, radius = 8.8f, accent = accent)
    }
}
