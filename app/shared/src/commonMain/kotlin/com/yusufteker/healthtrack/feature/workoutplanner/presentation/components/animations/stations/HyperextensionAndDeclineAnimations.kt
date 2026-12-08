package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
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

/**
 * Commercial 45° Back Hyperextension Bench (`back_hyperextension`).
 * Side-profile facing right: ankles locked under rear roller, hips braced on angled pad;
 * `p = 0`: torso hinged downward (`72°`), `p = 1`: neutral straight 45° back extension.
 */
object BackHyperextensionAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))

        drawRubberMachineFoot(96f, floorY, 18f)
        drawRubberMachineFoot(246f, floorY, 18f)
        drawSteelBeam(Offset(92f, floorY - 5f), Offset(250f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(118f, floorY - 5f), Offset(184f, 142f), thickness = 7.5f)
        drawSteelBeam(Offset(116f, 206f), Offset(146f, 206f), thickness = 5.5f)

        val ankle = Offset(118f, 212f)
        val knee = Offset(148f, 180f)
        val hip = Offset(178f, 144f)
        val shoulder = Offset(lerp(212f, 218f, p), lerp(182f, 108f, p))
        val neckBase = Offset(shoulder.x + lerp(4f, 6f, p), shoulder.y - 8f)

        // Hip support pad & ankle roller
        drawLeatherPad(center = Offset(184f, 146f), width = 26f, height = 14f, angleDeg = -45f, cornerRadius = 6f)
        drawFoamRollerPad(center = Offset(116f, 204f), radius = 8.2f, accent = accent)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 42f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(52f, 22f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.35f) - 5f, lerp(hip.y, shoulder.y, 0.35f) - 4f), rx = 12.0f, ry = 6.5f, angleDeg = lerp(35f, -40f, p), intensity = p, accent = accent)

        // Arms crossed over chest
        val elbow = Offset(shoulder.x + 8f, shoulder.y + 18f)
        val hand = Offset(shoulder.x + 14f, shoulder.y + 6f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

/**
 * Commercial Decline Ab Bench Crunch (`decline_bench_crunch`).
 * Side-profile facing right: ankles locked at elevated left end, torso lowered (`p=0`)
 * curling up to top crunch (`p=1`).
 */
object DeclineBenchCrunchAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 152f))

        drawRubberMachineFoot(92f, floorY, 18f)
        drawRubberMachineFoot(252f, floorY, 18f)
        drawSteelBeam(Offset(88f, floorY - 5f), Offset(256f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(112f, floorY - 5f), Offset(112f, 146f), thickness = 7.5f)
        drawSteelBeam(Offset(238f, floorY - 5f), Offset(238f, 206f), thickness = 7.5f)

        // Decline bench pad
        drawLeatherPad(center = Offset(178f, 182f), width = 126f, height = 14f, angleDeg = 22f, cornerRadius = 6f)
        drawFoamRollerPad(center = Offset(112f, 140f), radius = 8.4f, accent = accent)

        val ankle = Offset(104f, 152f)
        val knee = Offset(136f, 146f)
        val hip = Offset(164f, 174f)
        val shoulder = Offset(lerp(218f, 186f, p), lerp(196f, 134f, p))
        val neckBase = Offset(shoulder.x + lerp(6f, -2f, p), shoulder.y - 8f)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = -80f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = false, tiltDeg = lerp(-62f, -18f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.45f) - 4f, lerp(hip.y, shoulder.y, 0.45f) - 6f), rx = 12f, ry = 6.5f, angleDeg = lerp(24f, -45f, p), intensity = p, accent = accent)

        val hand = Offset(neckBase.x - 4f, neckBase.y - 14f)
        val elbow = solveTwoBoneIk(shoulder, hand, 22f, 22f, bendDir = -1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}
