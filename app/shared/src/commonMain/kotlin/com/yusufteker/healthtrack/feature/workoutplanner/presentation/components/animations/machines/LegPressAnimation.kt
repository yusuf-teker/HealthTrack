package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI
import kotlin.math.atan2

/**
 * Commercial 45° Plate-Loaded Leg Press (`leg_press`).
 * Side-profile view facing right (`INHALE_TO_PEAK_EXHALE_RETURN`):
 *  - `p = 0`: Sled high, legs extended with safe soft knee bend
 *  - `p = 1`: Sled lowered along 45° chrome guide rails, knees bent deep toward chest
 */
object LegPressAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(175f, 138f)
        )

        // 1. Heavy Commercial 45° A-Frame Base
        drawRubberMachineFoot(54f, floorY, 18f)
        drawRubberMachineFoot(124f, floorY, 18f)
        drawRubberMachineFoot(266f, floorY, 20f)

        drawSteelBeam(Offset(50f, floorY - 5f), Offset(272f, floorY - 5f), thickness = 8.0f)
        // Rear reclined backrest support post & seat column
        drawSteelBeam(Offset(68f, floorY - 5f), Offset(86f, 146f), thickness = 7.5f)
        drawSteelBeam(Offset(122f, floorY - 5f), Offset(124f, 182f), thickness = 7.5f)
        // Front 45° rail tower support
        drawSteelBeam(Offset(262f, floorY - 5f), Offset(288f, 64f), thickness = 8.5f)
        drawSteelBeam(Offset(146f, floorY - 5f), Offset(164f, 198f), thickness = 7.5f)

        // Dual 45° parallel chrome guide rails
        val railStart = Offset(146f, 212f)
        val railEnd = Offset(292f, 66f)
        drawChromeBar(railStart + Offset(-5f, -5f), railEnd + Offset(-5f, -5f), thickness = 4.2f)
        drawChromeBar(railStart + Offset(5f, 5f), railEnd + Offset(5f, 5f), thickness = 4.2f)

        // 2. Reclined Contoured Backrest, Seat & Bilateral Side Handles
        val nearGrip = Offset(126f, 168f)
        val farGrip = nearGrip + Offset(4f, -3f)
        drawErgonomicHandle(farGrip, gripLength = 11f, angleDeg = 22f, accent = accent.copy(alpha = 0.5f))

        drawLeatherPad(center = Offset(86f, 148f), width = 16f, height = 74f, angleDeg = -46f, cornerRadius = 6.5f)
        drawLeatherPad(center = Offset(55f, 118f), width = 14f, height = 22f, angleDeg = -44f, cornerRadius = 5.5f)
        drawLeatherPad(center = Offset(124f, 180f), width = 46f, height = 14f, angleDeg = -14f, cornerRadius = 6f)

        // Near side safety handle
        drawSteelBeam(Offset(112f, 182f), nearGrip, thickness = 4.5f)
        drawErgonomicHandle(nearGrip, gripLength = 12f, angleDeg = 22f, accent = accent)

        // 3. Sliding 45° Sled & Loaded Olympic Bumper Plates
        val sledTravel = lerp(0f, -38f, p)
        val sledBase = Offset(234f + sledTravel * 0.707f, 124f - sledTravel * 0.707f)

        // Sled carriage sleeve on rails
        drawSteelBeam(sledBase + Offset(-12f, 12f), sledBase + Offset(18f, -18f), thickness = 11.0f)
        // Chrome weight horn + Olympic bumper plate disc
        val plateCenter = sledBase + Offset(16f, -10f)
        drawChromeBar(sledBase + Offset(4f, 0f), plateCenter + Offset(12f, -10f), thickness = 4.8f)
        drawWeightPlateDisc(center = plateCenter, radius = 21f, accent = accent)

        // Angled diamond-plate footplate (sloped ~52° down-right)
        val plateTop = sledBase + Offset(-26f, -24f)
        val plateBottom = sledBase + Offset(4f, 14f)
        drawSteelBeam(
            plateTop, plateBottom, thickness = 8.5f,
            lightColor = Color(0xFF475569), midColor = Color(0xFF1F2937), darkColor = Color(0xFF0B111C)
        )

        // 4. Reclined Athlete + Exact 2-Bone Leg IK (sneakers flat against footplate at -128°)
        val hip = Offset(118f, 170f)
        val shoulder = Offset(78f, 128f)
        val neckBase = Offset(72f, 120f)

        // Place ankles cleanly along the outward normal of the footplate so soles press flush without stabbing through
        val plateMid = Offset((plateTop.x + plateBottom.x) * 0.5f, (plateTop.y + plateBottom.y) * 0.5f)
        val nearAnkle = plateMid + Offset(-10.5f, 8.2f)
        val farAnkle = nearAnkle + Offset(-3.5f, -4.5f)
        val footAngleDeg = -128f
        val thighLen = 62f
        val shinLen = 60f

        val farHip = hip + Offset(4f, -3f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, thighLen, shinLen, bendDir = -1f)
        val nearKnee = solveTwoBoneIk(hip, nearAnkle, thighLen, shinLen, bendDir = -1f)

        // Far arm gripping far handle
        val farShoulder = shoulder + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farGrip, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.2f, r2 = 5.2f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farGrip, r1 = 5.0f, r2 = 3.8f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawGrippingHand(farGrip, isFar = true)

        // Far leg
        drawSculptedLimb(
            farHip, farKnee, r1 = 12.2f, r2 = 8.4f,
            lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
        )
        drawSculptedLimb(
            farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = true)

        // Near leg (Quads & Glutes)
        drawSculptedLimb(
            hip, nearKnee, r1 = 13.4f, r2 = 9.0f,
            muscleBulgeFront = lerp(0.16f, 0.26f, p), muscleBulgeBack = 0.14f, bulgePos = 0.46f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.54f), lerp(hip.y, nearKnee.y, 0.54f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 14.4f, r2 = 11.8f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        // Bio-Telemetry Target Muscle Glow: Quadriceps (aligned dynamically along thigh)
        val thighAngleDeg = atan2(nearKnee.y - hip.y, nearKnee.x - hip.x) * 180f / PI.toFloat()
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, nearKnee.x, 0.58f) - 4f, lerp(hip.y, nearKnee.y, 0.58f) - 5f),
            rx = 19.0f, ry = 7.0f, angleDeg = thighAngleDeg, intensity = 0.35f + p * 0.65f, accent = accent
        )
        drawSculptedLimb(
            nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.25f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = footAngleDeg, accent = accent, isFar = false)

        // Head resting back on headrest pad (-38°) & Reclined Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -38f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.4f)

        // Near arm gripping side stabilization handle
        val nearElbow = solveTwoBoneIk(shoulder, nearGrip, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.4f, r2 = 6.0f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.4f, r2 = 8.0f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(
            nearElbow, nearGrip, r1 = 5.8f, r2 = 4.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearGrip, isFar = false)
    }
}
