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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Commercial Guided Smith Machine Squat (`smith_squat`).
 * Side-profile view facing right (`INHALE_TO_PEAK_EXHALE_RETURN`):
 *  - `p = 0`: Standing tall under guided bar with feet slightly forward
 *  - `p = 1`: Deep controlled parallel squat with rigid torso & bar sliding vertically along chrome guide rod
 */
object SmithSquatAnimation : ExerciseAnimationRenderer {

    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(
            floorY = floorY,
            accent = accent,
            spotlightCenter = Offset(180f, 134f)
        )

        // 1. Commercial Smith Machine Frame & Chrome Guide Rod
        val railX = 180f
        drawRubberMachineFoot(122f, floorY, 18f)
        drawRubberMachineFoot(238f, floorY, 18f)

        // Base & top crossbeams
        drawSteelBeam(Offset(118f, floorY - 5f), Offset(242f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(124f, 24f), Offset(236f, 24f), thickness = 7.5f)
        // Rear & front structural uprights
        drawSteelBeam(Offset(132f, floorY - 5f), Offset(132f, 24f), thickness = 7.5f)
        drawSteelBeam(Offset(230f, floorY - 5f), Offset(230f, 24f), thickness = 6.5f)
        // Vertical chrome guide rod
        drawChromeBar(Offset(railX, floorY - 8f), Offset(railX, 26f), thickness = 4.6f)
        // Safety catch stop collar near bottom
        drawSteelBeam(Offset(railX - 8f, 162f), Offset(railX + 8f, 162f), thickness = 5.5f)

        // 2. Athlete Kinematics (Rigid Torso & Legs: Standing -> Deep Parallel Squat)
        val barPos = Offset(railX, lerp(78f, 128f, p))
        val shoulder = Offset(railX + 3f, barPos.y + 4f)
        val torsoLen = 54f
        val leanRad = lerp(6f, 32f, p) * PI.toFloat() / 180f
        val hip = Offset(
            x = shoulder.x - sin(leanRad) * torsoLen,
            y = shoulder.y + cos(leanRad) * torsoLen
        )
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)

        val nearAnkle = Offset(196f, floorY - 9f)
        val farAnkle = nearAnkle + Offset(5f, -1f)
        val farHip = hip + Offset(5f, -2f)

        val thighLen = 50f
        val shinLen = 48f
        val farKnee = solveTwoBoneIk(farHip, farAnkle, thighLen, shinLen, bendDir = -1f)
        val nearKnee = solveTwoBoneIk(hip, nearAnkle, thighLen, shinLen, bendDir = -1f)

        // Far arm gripping bar behind upper traps (elbows pointing cleanly DOWN-BACK via bendDir = -1f)
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = barPos + Offset(3f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 24f, 24f, bendDir = -1f)
        drawSculptedLimb(
            farShoulder, farElbow, r1 = 7.2f, r2 = 5.2f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )
        drawSculptedLimb(
            farElbow, farHand, r1 = 5.0f, r2 = 3.8f,
            lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
        )

        // Far leg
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
        drawSculptedLimb(
            hip, nearKnee, r1 = 13.4f, r2 = 9.0f,
            muscleBulgeFront = lerp(0.16f, 0.28f, p), muscleBulgeBack = 0.14f, bulgePos = 0.46f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val shortsEnd = Offset(lerp(hip.x, nearKnee.x, 0.56f), lerp(hip.y, nearKnee.y, 0.56f))
        drawSculptedLimb(
            hip, shortsEnd, r1 = 14.4f, r2 = 11.8f,
            lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
        )
        // Quads & Glutes Bio-Telemetry Glow
        val thighAngleDeg = atan2(nearKnee.y - hip.y, nearKnee.x - hip.x) * 180f / PI.toFloat()
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f) - 4f),
            rx = 16.5f, ry = 6.5f, angleDeg = thighAngleDeg, intensity = 0.25f + p * 0.72f, accent = accent
        )
        drawMuscleActivationGlow(
            center = Offset(hip.x - 4f, hip.y - 2f),
            rx = 8.5f, ry = 9.5f, angleDeg = 10f, intensity = 0.22f + p * 0.68f, accent = accent
        )

        drawSculptedLimb(
            nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f,
            muscleBulgeFront = 0.05f, muscleBulgeBack = 0.26f, bulgePos = 0.34f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawTrainingSneaker(nearAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        // Head & Torso
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 14f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.3f)

        // 3. Guided Olympic Bar, Vertical Linear Bearing Sleeve & Bumper Weight Plate (behind near hand for clear grip)
        drawSteelBeam(barPos + Offset(0f, -11f), barPos + Offset(0f, 11f), thickness = 7.5f)
        drawWeightPlateDisc(center = barPos, radius = 19f, accent = accent)

        // Near arm gripping bar shaft cleanly with elbow pointing DOWN-BACK
        val nearHand = barPos + Offset(-3f, -1f)
        val nearElbow = solveTwoBoneIk(shoulder, nearHand, 24f, 24f, bendDir = -1f)
        drawSculptedLimb(
            shoulder, nearElbow, r1 = 8.6f, r2 = 6.2f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.44f), lerp(shoulder.y, nearElbow.y, 0.44f))
        drawSculptedLimb(
            shoulder, sleeveEnd, r1 = 9.6f, r2 = 8.2f,
            lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
        )
        drawDeltoidCap(shoulder, radius = 8.5f, isClothed = true)
        drawSculptedLimb(
            nearElbow, nearHand, r1 = 6.0f, r2 = 4.4f,
            lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(nearHand, isFar = false)
    }
}
