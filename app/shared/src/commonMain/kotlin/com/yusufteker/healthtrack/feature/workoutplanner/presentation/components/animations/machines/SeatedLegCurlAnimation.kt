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
 * Commercial Seated Leg Curl (`leg_curl`).
 * Side-profile view facing right:
 *  - Rear 9-plate selectorized weight stack & 4-pulley cable into knee-axis eccentric cam (top wrap)
 *  - Stationary upper thigh-lock foam roller + strut-mounted bilateral stabilization handles
 *  - Rigid knee-coaxial swinging lever arm with posterior calf roller, zero brace collision
 *  - Smooth 82° extended start -> 8° curled peak with dynamic hamstring activation glow
 */
object SeatedLegCurlAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(188f, 134f)
        )

        val stackLiftPx = p * 30f

        // 1. Rear Commercial Weight Stack Tower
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

        // 2. Structural Frame (coaxial cam pivot aligned with knee; rear pulley upright mounted)
        val camPivot = Offset(202f, 148f)
        drawRubberMachineFoot(120f, floorY, 18f)
        drawRubberMachineFoot(222f, floorY, 20f)

        drawSteelBeam(Offset(88f, floorY - 5f), Offset(228f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(104f, 166f), Offset(104f, 46f), thickness = 6.0f)
        drawSteelBeam(Offset(96f, 46f), Offset(104f, 46f), thickness = 5.5f)
        drawSteelBeam(Offset(132f, floorY - 5f), Offset(132f, 166f), thickness = 8.0f)
        drawSteelBeam(Offset(204f, floorY - 5f), camPivot, thickness = 8.5f)
        drawSteelBeam(Offset(92f, 166f), Offset(204f, 166f), thickness = 7.5f)
        // Diagonal brace kept well left of swinging roller path
        drawSteelBeam(Offset(152f, floorY - 6f), Offset(180f, 166f), thickness = 5.5f)

        // Sliding backrest rail & backrest spine
        drawChromeBar(Offset(108f, 152f), Offset(136f, 152f), thickness = 4.8f)
        drawCircle(color = accent, radius = 3.0f, center = Offset(122f, 159f))
        drawSteelBeam(Offset(131f, 160f), Offset(114f, 82f), thickness = 6.0f)

        // Upper thigh-lock roller support post & handle mount rising from front frame
        val thighLockPos = Offset(188f, 130f)
        val nearGrip = Offset(175f, 136f)
        val farGrip = Offset(180f, 134f)
        drawSteelBeam(Offset(180f, 162f), Offset(186f, 132f), thickness = 5.0f)
        drawSteelBeam(thighLockPos, nearGrip, thickness = 4.2f)

        // 3. Multi-Pulley Cable Routing (wrapping TOP of cam so clockwise curl lifts stack)
        val pTopTower = Offset(66f, 46f)
        val pRearTop = Offset(104f, 46f)
        val pRearLow = Offset(104f, 166f)
        val pCamEntry = Offset(174f, 142f)
        drawBraidedCable(
            listOf(
                stackCableAnchor,
                pTopTower,
                pRearTop,
                pRearLow,
                pCamEntry,
                Offset(camPivot.x, camPivot.y - 11f)
            )
        )
        drawPulleyWheel(pTopTower, radius = 6.0f)
        drawPulleyWheel(pRearTop, radius = 5.2f)
        drawPulleyWheel(pRearLow, radius = 5.4f)
        drawPulleyWheel(pCamEntry, radius = 5.4f)

        // 4. Upholstery Pads
        drawLeatherPad(center = Offset(127f, 114f), width = 16f, height = 74f, angleDeg = -11f, cornerRadius = 6.5f)
        drawLeatherPad(center = Offset(164f, 158f), width = 76f, height = 14f, angleDeg = -3.5f, cornerRadius = 6f)

        // 5. Shin Flexion Kinematics: Start extended (82°) -> Peak curled under seat (10°)
        val phiDeg = lerp(82f, 10f, p)
        val phiRad = phiDeg * PI.toFloat() / 180f
        val shinUx = sin(phiRad)
        val shinUy = cos(phiRad)
        val backNx = -cos(phiRad)
        val backNy = sin(phiRad)

        val hip = Offset(148f, 146f)
        val shoulder = Offset(135f, 95f)
        val neckBase = Offset(shoulder.x - 1.5f, shoulder.y - 10f)

        val nearKnee = camPivot
        val farKnee = Offset(207f, 146f)
        val shinLen = 62f

        val nearAnkle = Offset(nearKnee.x + shinUx * shinLen, nearKnee.y + shinUy * shinLen)
        val farAnkle = Offset(farKnee.x + shinUx * shinLen, farKnee.y + shinUy * shinLen)
        val footAngleDeg = -phiDeg - 4f

        val rollerDist = 50f
        val rollerCenter = Offset(
            nearKnee.x + shinUx * rollerDist + backNx * 12.2f,
            nearKnee.y + shinUy * rollerDist + backNy * 12.2f
        )

        // Far-side end of both rollers & far handle
        drawFoamRollerPad(center = thighLockPos + Offset(5f, -2.5f), radius = 8.8f, accent = accent.copy(alpha = 0.45f))
        drawFoamRollerPad(center = rollerCenter + Offset(5f, -2.5f), radius = 8.4f, accent = accent.copy(alpha = 0.45f))
        drawErgonomicHandle(farGrip, gripLength = 11f, angleDeg = 82f, accent = accent.copy(alpha = 0.5f))

        // 6. Realistic Seated Athlete
        val farShoulder = shoulder + Offset(5f, -1.5f)
        val farElbow = solveTwoBoneIk(farShoulder, farGrip, 36f, 36f, bendDir = 1f)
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
            muscleBulgeFront = 0.14f, muscleBulgeBack = lerp(0.12f, 0.24f, p),
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.24f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = true)

        // Near leg (Hamstrings contracting underneath thigh)
        drawSculptedLimb(
            hip, nearKnee, r1 = 13.0f, r2 = 9.0f,
            muscleBulgeFront = 0.16f,
            muscleBulgeBack = lerp(0.12f, 0.28f, p),
            bulgePos = 0.50f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.52f), lerp(hip.y, nearKnee.y, 0.52f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 14.2f, r2 = 11.8f,
            muscleBulgeFront = 0.12f, muscleBulgeBack = 0.12f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        // Bio-Telemetry Target Muscle Glow: Hamstrings (posterior thigh)
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, nearKnee.x, 0.60f), lerp(hip.y, nearKnee.y, 0.60f) + 6.0f),
            rx = 20.5f, ry = 6.8f, angleDeg = 2f, intensity = p, accent = accent
        )
        drawSculptedLimb(
            nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.26f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = false)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 2f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.4f)

        // 7. Upper Thigh-Lock Foam Roller & Foreground Stabilizing Arm
        drawFoamRollerPad(center = thighLockPos, radius = 9.4f, accent = accent)
        drawErgonomicHandle(nearGrip, gripLength = 11f, angleDeg = 82f, accent = accent)

        val nearElbow = solveTwoBoneIk(shoulder, nearGrip, 36f, 36f, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.6f, r2 = 6.2f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.6f, r2 = 8.2f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(
            nearElbow, nearGrip, r1 = 6.0f, r2 = 4.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearGrip, isFar = false)

        // 8. Foreground Pivoting Curl Lever Arm (coaxial with knee -> constant length), Eccentric Cam & Roller
        val leverMid = Offset(
            camPivot.x + shinUx * (rollerDist * 0.54f) + backNx * 6.5f,
            camPivot.y + shinUy * (rollerDist * 0.54f) + backNy * 6.5f
        )
        drawSteelBeam(camPivot, leverMid, thickness = 6.5f)
        drawChromeBar(leverMid, rollerCenter, thickness = 4.6f)
        drawPivotCamHub(center = camPivot, radius = 11.5f, rotationDeg = p * 72f, accent = accent)
        drawFoamRollerPad(center = rollerCenter, radius = 8.8f, accent = accent)
    }
}
