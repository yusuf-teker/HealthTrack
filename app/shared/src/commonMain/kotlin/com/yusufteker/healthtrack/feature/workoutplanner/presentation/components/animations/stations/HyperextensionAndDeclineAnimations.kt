package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFoamRollerPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import kotlin.math.PI

/**
 * Commercial 45° Back Hyperextension Bench (`back_hyperextension`).
 * Side-profile facing right (prone): ankles anchored under rear roller with angled footplate,
 * hips braced on 45° thigh pad; rigid 52px torso hinges smoothly from +52° downward (`p=0`)
 * up to aligned 45° neutral spine (`p=1`) with aligned head & crossed arms.
 */
object BackHyperextensionAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))

        drawRubberMachineFoot(96f, floorY, 18f)
        drawRubberMachineFoot(246f, floorY, 18f)
        drawSteelBeam(Offset(92f, floorY - 5f), Offset(250f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(118f, floorY - 5f), Offset(184f, 142f), thickness = 7.5f)
        // Rear footplate + roller bracket
        drawSteelBeam(Offset(102f, 224f), Offset(124f, 202f), thickness = 5.5f)

        val hip = Offset(178f, 144f)
        val knee = arcPoint(hip, 44f, 2.34f)
        val ankle = arcPoint(knee, 42f, 2.36f)

        // Rigid 52px torso pivoting cleanly around hip (zero shrinking!)
        // +0.85 rad (~+49° down-right) at bottom hinge -> -0.78 rad (-45° up-right aligned with legs!) at top
        val torsoAngleRad = lerp(0.85f, -0.78f, p)
        val shoulder = arcPoint(hip, 52f, torsoAngleRad)
        val neckBase = arcPoint(shoulder, 9f, torsoAngleRad)
        val torsoDegFromUp = (torsoAngleRad * 180f / PI.toFloat()) + 90f

        // Hip support pad & ankle roller
        drawLeatherPad(center = Offset(174f, 152f), width = 28f, height = 14f, angleDeg = -45f, cornerRadius = 6f)
        drawFoamRollerPad(center = Offset(ankle.x - 2f, ankle.y - 10f), radius = 8.2f, accent = accent)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(4f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(4f, -2f), ankle + Offset(4f, -2f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + Offset(4f, -2f), footAngleDeg = 46f, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 46f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = torsoDegFromUp)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f, facingRight = true)
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, shoulder.x, 0.36f) - 5f, lerp(hip.y, shoulder.y, 0.36f) - 5f),
            rx = 12.5f, ry = 6.5f, angleDeg = torsoAngleRad * 180f / PI.toFloat(), intensity = p, accent = accent
        )

        // Arms crossed cleanly over chest following torso orientation
        val elbow = arcPoint(shoulder, 24f, torsoAngleRad + 1.55f)
        val hand = arcPoint(elbow, 18f, torsoAngleRad + 0.15f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.8f, isFar = false)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

/**
 * Commercial Decline Ab Bench Crunch (`decline_bench_crunch`).
 * Side-profile supine facing LEFT: ankles locked under elevated left roller,
 * rigid 54px torso curling up cleanly from decline bench (`p=0`) to top crunch (`p=1`)
 * with anatomically correct chest-up orientation (`facingRight = false`).
 */
object DeclineBenchCrunchAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 152f))

        drawRubberMachineFoot(92f, floorY, 18f)
        drawRubberMachineFoot(252f, floorY, 18f)
        drawSteelBeam(Offset(88f, floorY - 5f), Offset(256f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(106f, floorY - 5f), Offset(106f, 142f), thickness = 7.5f)
        drawSteelBeam(Offset(238f, floorY - 5f), Offset(238f, 206f), thickness = 7.5f)

        // Decline bench pad
        drawLeatherPad(center = Offset(178f, 184f), width = 126f, height = 14f, angleDeg = 22f, cornerRadius = 6f)
        drawFoamRollerPad(center = Offset(106f, 140f), radius = 8.4f, accent = accent)

        val hip = Offset(164f, 166f)
        val knee = Offset(136f, 140f)
        val ankle = Offset(104f, 152f)

        // Rigid 54px torso curling smoothly from lying on 22° decline (+0.38 rad) up to seated crunch (-1.05 rad)
        val torsoAngleRad = lerp(0.38f, -1.05f, p)
        val shoulder = arcPoint(hip, 54f, torsoAngleRad)
        val neckBase = arcPoint(shoulder, 9f, torsoAngleRad)
        // Head tilt aligned with torso (torsoAngleRad + PI/2 = angle from upright; + slight crunch chin tuck)
        val headTiltDeg = (torsoAngleRad * 180f / PI.toFloat()) + 90f - lerp(12f, 18f, p)

        // Far leg
        drawSculptedLimb(hip + Offset(-3f, -2f), knee + Offset(-3f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(-3f, -2f), ankle + Offset(-3f, -2f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + Offset(-3f, -2f), footAngleDeg = 72f, accent = accent, isFar = true, facingRight = false)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 72f, accent = accent, isFar = false, facingRight = false)

        drawProfileHead(neckBase = neckBase, facingRight = false, tiltDeg = headTiltDeg)
        // facingRight = false ensures chest & abs face UPWARD toward ceiling instead of downward into bench!
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f, facingRight = false)
        drawMuscleActivationGlow(
            center = Offset(lerp(hip.x, shoulder.x, 0.44f) - 4f, lerp(hip.y, shoulder.y, 0.44f) - 6f),
            rx = 12f, ry = 6.5f, angleDeg = torsoAngleRad * 180f / PI.toFloat(), intensity = p, accent = accent
        )

        // Hands behind/beside temples with natural forward-upward elbows
        val hand = arcPoint(neckBase, 14f, torsoAngleRad - 0.35f)
        val elbow = solveTwoBoneIk(shoulder, hand, 22f, 22f, bendDir = -1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.6f, isFar = false)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}
