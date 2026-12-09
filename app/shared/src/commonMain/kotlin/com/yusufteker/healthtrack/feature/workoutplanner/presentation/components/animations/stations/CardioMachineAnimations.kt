package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPivotCamHub
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Commercial Elliptical Cross-Trainer (`elliptical_trainer`).
 * Side-profile facing right: rear flywheel, alternating elliptical pedal orbit & swinging arm handles.
 */
object EllipticalTrainerAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 134f))

        drawRubberMachineFoot(92f, floorY, 18f)
        drawRubberMachineFoot(258f, floorY, 18f)
        drawSteelBeam(Offset(86f, floorY - 5f), Offset(264f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(238f, floorY - 5f), Offset(248f, 88f), thickness = 8.0f)
        drawSteelBeam(Offset(236f, 86f), Offset(256f, 76f), thickness = 9.0f) // Console

        val flywheelCenter = Offset(112f, 198f)
        drawWeightPlateDisc(center = flywheelCenter, radius = 26f, accent = accent)

        val theta = p * 2f * PI.toFloat()
        val nearFoot = Offset(146f + cos(theta) * 24f, 196f + sin(theta) * 10f)
        val farFoot = Offset(146f + cos(theta + PI.toFloat()) * 24f, 196f + sin(theta + PI.toFloat()) * 10f)

        val hip = Offset(152f, 128f)
        val shoulder = Offset(158f, 80f)
        val neckBase = Offset(160f, 70f)

        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farFoot, 42f, 42f, bendDir = -1f)
        val nearKnee = solveTwoBoneIk(hip, nearFoot, 42f, 42f, bendDir = -1f)

        // Swinging handle bars
        val handlePivot = Offset(240f, 108f)
        val farHandle = Offset(lerp(200f, 224f, (1f - cos(theta)) * 0.5f), 98f)
        val nearHandle = Offset(lerp(224f, 200f, (1f - cos(theta)) * 0.5f), 98f)

        drawSteelBeam(handlePivot, farHandle, thickness = 4.5f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
        drawErgonomicHandle(farHandle, gripLength = 13f, angleDeg = 12f, accent = accent.copy(alpha = 0.55f))

        // Far arm (behind torso) gripping far moving handle
        val farShoulder = shoulder + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHandle, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.6f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHandle, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHandle, isFar = true)

        // Far pedal rail & foot platform
        val farLowerPivot = Offset(handlePivot.x - (farHandle.x - handlePivot.x) * 2.2f, 198f)
        drawChromeBar(flywheelCenter, farFoot + Offset(-4f, 4f), thickness = 3.2f)
        drawSteelBeam(farFoot + Offset(-12f, 4f), farFoot + Offset(12f, 4f), thickness = 5.0f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
        drawChromeBar(farFoot + Offset(10f, 4f), farLowerPivot, thickness = 2.8f)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farFoot, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farFoot, footAngleDeg = 0f, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearFoot, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(nearFoot, footAngleDeg = 0f, accent = accent, isFar = false)

        // Near pedal rail & foot platform
        val nearLowerPivot = Offset(handlePivot.x - (nearHandle.x - handlePivot.x) * 2.2f, 198f)
        drawChromeBar(flywheelCenter, nearFoot + Offset(-4f, 4f), thickness = 3.6f)
        drawSteelBeam(nearFoot + Offset(-12f, 4f), nearFoot + Offset(14f, 4f), thickness = 5.5f)
        drawChromeBar(nearFoot + Offset(12f, 4f), nearLowerPivot, thickness = 3.0f)
        drawPivotCamHub(center = flywheelCenter, radius = 7.5f, rotationDeg = p * 360f, accent = accent)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 4f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f)), rx = 14f, ry = 6.5f, angleDeg = 45f, intensity = 0.55f, accent = accent)

        drawSteelBeam(handlePivot, nearHandle, thickness = 5.2f)
        drawErgonomicHandle(nearHandle, gripLength = 14f, angleDeg = 12f, accent = accent)
        val nearElbow = solveTwoBoneIk(shoulder, nearHandle, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(shoulder, nearElbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(nearElbow, nearHandle, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(nearHandle, isFar = false)
    }
}

/**
 * Commercial Rowing Ergometer (`rowing_machine`).
 * Side-profile facing right: flywheel on right, sliding seat on monorail, `p=0` catch reach -> `p=1` finish pull.
 */
object RowingMachineAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 152f))

        drawRubberMachineFoot(66f, floorY, 16f)
        drawRubberMachineFoot(276f, floorY, 18f)
        // Monorail beam
        drawSteelBeam(Offset(64f, floorY - 5f), Offset(64f, 194f), thickness = 6.5f)
        drawSteelBeam(Offset(64f, 194f), Offset(268f, 194f), thickness = 7.0f)
        drawSteelBeam(Offset(262f, floorY - 5f), Offset(262f, 174f), thickness = 7.5f)

        val flywheelCenter = Offset(276f, 168f)
        drawWeightPlateDisc(center = flywheelCenter, radius = 24f, accent = accent)

        val seatX = lerp(176f, 118f, p)
        drawLeatherPad(center = Offset(seatX, 184f), width = 34f, height = 10f, angleDeg = 0f, cornerRadius = 4.5f)

        val hip = Offset(seatX, 174f)
        val shoulder = Offset(lerp(seatX + 18f, seatX - 14f, p), lerp(130f, 126f, p))
        val neckBase = Offset(shoulder.x + 1f, shoulder.y - 10f)

        val ankle = Offset(228f, 184f)
        val knee = solveTwoBoneIk(hip, ankle, 44f, 44f, bendDir = -1f)
        val hand = Offset(lerp(228f, seatX + 8f, p), lerp(148f, 146f, p))

        // Chain from flywheel to handle
        drawChromeBar(Offset(254f, 152f), hand, thickness = 2.0f)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = -55f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(8f, -4f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.55f) - 4f, lerp(hip.y, shoulder.y, 0.55f)), rx = 7.5f, ry = 13.5f, angleDeg = 12f, intensity = p, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Incline Treadmill Walk (`incline_treadmill_walk`).
 * Side-profile facing right: inclined running deck, front console upright, brisk uphill walking stride.
 */
object InclineTreadmillWalkAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 134f))

        // Inclined treadmill deck
        drawRubberMachineFoot(72f, floorY, 16f)
        drawRubberMachineFoot(262f, floorY, 18f)
        drawSteelBeam(Offset(70f, floorY - 6f), Offset(266f, 200f), thickness = 11.0f)
        drawSteelBeam(Offset(252f, 202f), Offset(262f, 92f), thickness = 8.0f)
        drawSteelBeam(Offset(244f, 92f), Offset(270f, 82f), thickness = 9.0f) // Console
        drawSteelBeam(Offset(256f, 118f), Offset(212f, 126f), thickness = 5.0f) // Handrail

        val stride = sin(p * 2f * PI.toFloat())
        val hip = Offset(164f, 128f - kotlin.math.abs(stride) * 3f)
        val shoulder = Offset(172f, 80f - kotlin.math.abs(stride) * 3f)
        val neckBase = Offset(174f, 70f - kotlin.math.abs(stride) * 3f)

        val nearAnkle = Offset(164f + stride * 24f, 210f - stride * 4f)
        val farAnkle = Offset(164f - stride * 24f, 210f + stride * 4f)
        val nearKnee = solveTwoBoneIk(hip, nearAnkle, 44f, 44f, bendDir = -1f)
        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farAnkle, 44f, 44f, bendDir = -1f)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = -8f, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = -8f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 4f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f)), rx = 14f, ry = 6.5f, angleDeg = 60f, intensity = 0.55f, accent = accent)

        val hand = Offset(shoulder.x - stride * 18f, shoulder.y + 42f)
        val elbow = solveTwoBoneIk(shoulder, hand, 28f, 28f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

/**
 * Commercial Stationary Spin Bike (`stationary_bike`).
 * Side-profile facing right: front flywheel, upright saddle + handlebars, smooth circular pedal stroke.
 */
object StationaryBikeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        drawRubberMachineFoot(102f, floorY, 18f)
        drawRubberMachineFoot(252f, floorY, 18f)
        drawSteelBeam(Offset(96f, floorY - 5f), Offset(258f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(124f, floorY - 5f), Offset(118f, 146f), thickness = 7.5f)
        drawSteelBeam(Offset(234f, floorY - 5f), Offset(224f, 108f), thickness = 7.5f)
        drawSteelBeam(Offset(122f, 178f), Offset(230f, 134f), thickness = 7.5f)

        val flywheelCenter = Offset(238f, 192f)
        drawWeightPlateDisc(center = flywheelCenter, radius = 24f, accent = accent)

        drawLeatherPad(center = Offset(118f, 142f), width = 28f, height = 10f, angleDeg = -4f, cornerRadius = 5f)
        val handleGrip = Offset(216f, 106f)
        drawErgonomicHandle(handleGrip, gripLength = 14f, angleDeg = 72f, accent = accent)

        val crank = Offset(164f, 186f)
        val theta = p * 2f * PI.toFloat()
        val nearFoot = Offset(crank.x + cos(theta) * 18f, crank.y + sin(theta) * 18f)
        val farFoot = Offset(crank.x + cos(theta + PI.toFloat()) * 18f, crank.y + sin(theta + PI.toFloat()) * 18f)

        val hip = Offset(122f, 132f)
        val shoulder = Offset(152f, 88f)
        val neckBase = Offset(156f, 78f)

        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farFoot, 42f, 42f, bendDir = -1f)
        val nearKnee = solveTwoBoneIk(hip, nearFoot, 42f, 42f, bendDir = -1f)

        drawChromeBar(crank, farFoot, thickness = 3.0f)
        drawSteelBeam(farFoot + Offset(-9f, 4f), farFoot + Offset(11f, 4f), thickness = 4.5f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farFoot, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farFoot, footAngleDeg = 0f, accent = accent, isFar = true)

        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearFoot, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(nearFoot, footAngleDeg = 0f, accent = accent, isFar = false)

        drawChromeBar(crank, nearFoot, thickness = 3.6f)
        drawSteelBeam(nearFoot + Offset(-9f, 4f), nearFoot + Offset(12f, 4f), thickness = 5.0f)
        drawPivotCamHub(center = crank, radius = 8.0f, rotationDeg = p * 360f, accent = accent)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 12f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f)), rx = 14f, ry = 6.5f, angleDeg = 28f, intensity = 0.55f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, handleGrip, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, handleGrip, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(handleGrip, isFar = false)
    }
}
