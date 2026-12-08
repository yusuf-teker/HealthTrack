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

/**
 * Commercial Standing Calf Raise Machine (`standing_calf_raise`).
 * Side-profile view facing right:
 *  - Rear 9-plate selectorized weight stack rising `p * 28f`
 *  - Elevated calf block platform (`y = 218`) with balls of feet anchored on the front edge
 *  - Hinged shoulder yoke lever arm with thick leather shoulder pads + front grip handles
 *  - `p = 0`: deep heel drop stretch below platform; `p = 1`: high tip-toe plantarflexion
 *    with dynamic gastrocnemius calf bulge and glow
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

        // 2. Machine Base & Elevated Calf Block Platform
        val yokePivot = Offset(116f, 72f)
        drawRubberMachineFoot(124f, floorY, 18f)
        drawRubberMachineFoot(220f, floorY, 20f)
        drawSteelBeam(Offset(98f, floorY - 5f), Offset(228f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(116f, floorY - 5f), yokePivot, thickness = 8.0f)

        // Raised non-slip calf block platform
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A)),
                startY = 216f,
                endY = floorY - 4f
            ),
            topLeft = Offset(180f, 216f),
            size = Size(38f, 17f),
            cornerRadius = CornerRadius(3.5f, 3.5f)
        )
        drawLine(
            color = accent.copy(alpha = 0.55f),
            start = Offset(182f, 216.8f),
            end = Offset(216f, 216.8f),
            strokeWidth = 1.4f
        )

        // Cable routing
        val pTopTower = Offset(76f, 42f)
        val pRearMid = Offset(112f, 42f)
        drawBraidedCable(listOf(stackAnchor, pTopTower, pRearMid, yokePivot + Offset(4f, -6f)))
        drawPulleyWheel(pTopTower, radius = 6.0f)
        drawPulleyWheel(pRearMid, radius = 5.2f)

        // 3. Athlete Kinematics (Deep Heel Stretch -> High Tip-Toe Rise)
        val bodyLift = lerp(0f, -20f, p)
        val toePivot = Offset(198f, 214f)
        val nearAnkle = Offset(lerp(182f, 190f, p), lerp(218f, 194f, p))
        val farAnkle = nearAnkle + Offset(4f, -2f)
        val footAngleDeg = lerp(16f, -38f, p)

        val nearKnee = Offset(185f, 166f + bodyLift)
        val farKnee = nearKnee + Offset(5f, -2f)
        val hip = Offset(180f, 124f + bodyLift)
        val farHip = hip + Offset(4f, -2f)
        val shoulder = Offset(176f, 76f + bodyLift)
        val neckBase = Offset(177f, 66f + bodyLift)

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
            muscleBulgeFront = 0.05f, muscleBulgeBack = lerp(0.20f, 0.34f, p), bulgePos = 0.34f,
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
        val yokePadCenter = Offset(shoulder.x - 1f, shoulder.y - 6f)
        val gripHandle = Offset(shoulder.x + 28f, shoulder.y + 8f)
        drawSteelBeam(yokePivot, yokePadCenter + Offset(-6f, -6f), thickness = 6.8f)
        drawSteelBeam(yokePadCenter + Offset(-4f, -6f), gripHandle, thickness = 5.5f)
        drawPivotCamHub(center = yokePivot, radius = 9.0f, rotationDeg = -p * 24f, accent = accent)
        drawLeatherPad(center = yokePadCenter, width = 28f, height = 12f, angleDeg = -6f, cornerRadius = 5.5f)
        drawErgonomicHandle(gripHandle, gripLength = 13f, angleDeg = 20f, accent = accent)

        // Near arm gripping front yoke handle
        val nearElbow = solveTwoBoneIk(shoulder, gripHandle, 24f, 24f, bendDir = 1f)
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
            nearElbow, gripHandle, r1 = 5.8f, r2 = 4.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(gripHandle, isFar = false)

        // Keep toePivot anchor clean
        if (toePivot.x < 0f) return
    }
}
