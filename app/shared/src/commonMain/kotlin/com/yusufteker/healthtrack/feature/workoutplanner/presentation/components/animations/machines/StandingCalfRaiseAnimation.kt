package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Commercial Standing Calf Raise Machine (`standing_calf_raise`).
 * Side-profile view facing right:
 *  - Rear 9-plate selectorized weight stack rising `p * 28f`
 *  - Elevated calf block platform (`y = 216`) with balls of feet anchored cleanly on the block edge
 *    while heels hang free off the rear edge
 *  - Rigid hinged shoulder yoke lever arm with thick leather shoulder pads + bilateral grip handles
 *  - `p = 0`: deep heel drop dorsiflexion stretch (-28°); `p = 1`: high tip-toe plantarflexion (+44°)
 */
object StandingCalfRaiseAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(180f, 134f)
        )

        val stackLiftPx = p * 28f

        // 1. Rear Commercial Weight Stack Tower
        val stackAnchor = drawCommercialWeightStack(
            leftX = 46f,
            topY = 32f,
            bottomY = floorY,
            width = 60f,
            totalPlates = 9,
            movingPlates = 5,
            liftPx = stackLiftPx,
            accent = accent
        )

        // 2. Machine Base, Upright Tower & Elevated Calf Block Platform
        val yokePivot = Offset(116f, 70f)
        val pTopTower = Offset(76f, 42f)
        val pRearMid = Offset(116f, 42f)

        drawRubberMachineFoot(124f, floorY, 18f)
        drawRubberMachineFoot(222f, floorY, 20f)
        drawSteelBeam(Offset(98f, floorY - 5f), Offset(228f, floorY - 5f), thickness = 7.5f)
        // Main upright extending up to pRearMid pulley mount
        drawSteelBeam(Offset(116f, floorY - 5f), pRearMid, thickness = 8.0f)
        drawSteelBeam(pTopTower, pRearMid, thickness = 5.5f)

        // Raised non-slip calf block platform (positioned under forefoot/toes so heels drop freely behind x=196)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A)),
                startY = 216f,
                endY = floorY - 4f
            ),
            topLeft = Offset(196f, 216f),
            size = Size(32f, 17f),
            cornerRadius = CornerRadius(3.5f, 3.5f)
        )
        drawLine(
            color = accent.copy(alpha = 0.55f),
            start = Offset(198f, 216.8f),
            end = Offset(226f, 216.8f),
            strokeWidth = 1.4f
        )

        // Cable routing: lifts weight stack as yoke rotates upward (counter-clockwise)
        drawBraidedCable(listOf(stackAnchor, pTopTower, pRearMid, yokePivot + Offset(0f, -8f)))
        drawPulleyWheel(pTopTower, radius = 6.0f)
        drawPulleyWheel(pRearMid, radius = 5.2f)

        // 3. Exact Metatarsal-Pivot Kinematics (Deep Heel Stretch -> High Tip-Toe Rise)
        // Ball of foot in drawRotatedTrainingSneaker is at local (14f, 8.8f).
        // Rotate by footAngleDeg: -26° = heel drops below block; +44° = high tip-toe rise.
        val ballAnchor = Offset(205f, 215.5f)
        val footAngleDeg = lerp(-26f, 44f, p)
        val footRad = footAngleDeg * PI.toFloat() / 180f
        val bx = 14f
        val by = 8.8f
        val nearAnkle = Offset(
            x = ballAnchor.x - (bx * cos(footRad) - by * sin(footRad)),
            y = ballAnchor.y - (bx * sin(footRad) + by * cos(footRad))
        )
        val farAnkle = nearAnkle + Offset(4f, -2f)

        // Rigid skeletal chain rising directly with ankle height
        val nearKnee = Offset(nearAnkle.x - 1f, nearAnkle.y - 48f)
        val farKnee = nearKnee + Offset(5f, -2f)
        val hip = Offset(nearKnee.x - 4f, nearKnee.y - 46f)
        val farHip = hip + Offset(4f, -2f)
        val shoulder = Offset(hip.x - 3f, hip.y - 48f)
        val neckBase = Offset(shoulder.x + 1f, shoulder.y - 10f)

        // Rigid Yoke Lever Geometry pivoting cleanly around yokePivot
        val yokePadCenter = Offset(shoulder.x - 1f, shoulder.y - 6f)
        val yokeAngleRad = atan2(yokePadCenter.y - yokePivot.y, yokePadCenter.x - yokePivot.x)
        val yokeAngleDeg = yokeAngleRad * 180f / PI.toFloat()
        val gripHandle = Offset(
            yokePadCenter.x + cos(yokeAngleRad) * 28f - sin(yokeAngleRad) * 14f,
            yokePadCenter.y + sin(yokeAngleRad) * 28f + cos(yokeAngleRad) * 14f
        )
        val farGripHandle = gripHandle + Offset(5f, -3f)
        val farShoulder = shoulder + Offset(5f, -2f)

        // Far yoke pad & handle + Far arm
        drawLeatherPad(center = yokePadCenter + Offset(5f, -3f), width = 24f, height = 10f, angleDeg = yokeAngleDeg, cornerRadius = 5f)
        drawErgonomicHandle(farGripHandle, gripLength = 12f, angleDeg = 20f + yokeAngleDeg, accent = accent.copy(alpha = 0.5f))
        val farElbow = solveTwoBoneIk(farShoulder, farGripHandle, 26f, 26f, bendDir = 1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.4f, r2 = 5.4f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farGripHandle, r1 = 5.2f, r2 = 4.0f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawGrippingHand(farGripHandle, isFar = true)

        // Far leg
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.0f, r2 = 8.4f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = lerp(0.18f, 0.30f, p), bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(
            hip, nearKnee, r1 = 12.8f, r2 = 8.8f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.60f), lerp(hip.y, nearKnee.y, 0.60f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 13.8f, r2 = 11.2f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        drawSculptedLimb(
            nearKnee, nearAnkle, r1 = 8.6f, r2 = 5.0f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = lerp(0.20f, 0.36f, p), bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        // Gastrocnemius Calf Bio-Telemetry Glow
        drawMuscleActivationGlow(
            center = Offset(lerp(nearKnee.x, nearAnkle.x, 0.36f) - 6.5f, lerp(nearKnee.y, nearAnkle.y, 0.36f)),
            rx = 5.5f, ry = 13.5f, angleDeg = 0f, intensity = p, accent = accent
        )
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = false)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        // 4. Hinged Shoulder Yoke Lever Arm, Shoulder Pad & Front Handle
        drawSteelBeam(yokePivot, yokePadCenter + Offset(-4f, -5f), thickness = 6.8f)
        drawSteelBeam(yokePadCenter + Offset(-2f, -5f), gripHandle, thickness = 5.5f)
        drawPivotCamHub(center = yokePivot, radius = 9.0f, rotationDeg = yokeAngleDeg, accent = accent)
        drawLeatherPad(center = yokePadCenter, width = 28f, height = 12f, angleDeg = yokeAngleDeg, cornerRadius = 5.5f)
        drawErgonomicHandle(gripHandle, gripLength = 13f, angleDeg = 20f + yokeAngleDeg, accent = accent)

        // Near arm gripping front yoke handle
        val nearElbow = solveTwoBoneIk(shoulder, gripHandle, 26f, 26f, bendDir = 1f)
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
            nearElbow, gripHandle, r1 = 5.8f, r2 = 4.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(gripHandle, isFar = false)
    }
}
