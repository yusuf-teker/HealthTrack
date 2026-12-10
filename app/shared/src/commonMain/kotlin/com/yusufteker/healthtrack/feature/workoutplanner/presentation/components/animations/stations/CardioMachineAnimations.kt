package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Commercial Elliptical Cross-Trainer (`elliptical_trainer`).
 * Rear flywheel + true rigid rocker-arm handles (pivoting cleanly on the upright mast!)
 * with counter-phase elliptical pedal stride & verified 2-bone IK arm/leg reach.
 */
object EllipticalTrainerAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 134f))

        drawRubberMachineFoot(92f, floorY, 18f)
        drawRubberMachineFoot(258f, floorY, 18f)
        drawSteelBeam(Offset(86f, floorY - 5f), Offset(264f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(238f, floorY - 5f), Offset(248f, 88f), thickness = 8.0f)
        drawSteelBeam(Offset(236f, 86f), Offset(258f, 76f), thickness = 9.0f) // Console

        val flywheelCenter = Offset(112f, 198f)
        drawWeightPlateDisc(center = flywheelCenter, radius = 26f, accent = accent)

        val theta = p * 2f * PI.toFloat()
        val nearFoot = Offset(152f + cos(theta) * 22f, 196f + sin(theta) * 10f)
        val farFoot = Offset(152f + cos(theta + PI.toFloat()) * 22f, 196f + sin(theta + PI.toFloat()) * 10f)

        val hip = Offset(154f, 126f)
        val shoulder = Offset(164f, 78f)
        val neckBase = Offset(166f, 68f)

        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farFoot, 42f, 42f, bendDir = -1f)
        val nearKnee = solveTwoBoneIk(hip, nearFoot, 42f, 42f, bendDir = -1f)

        // True upright rocker arms pivoting at the mast hub (never shoot off-frame!)
        val rockerPivot = Offset(234f, 146f)
        val nearSwing = -cos(theta) // opposite phase to near foot (left/right natural gait)
        val farSwing = cos(theta)
        val nearHandle = Offset(214f + nearSwing * 14f, 98f + abs(nearSwing) * 2f)
        val farHandle = Offset(214f + farSwing * 14f, 96f + abs(farSwing) * 2f)
        val nearLowerLink = Offset(rockerPivot.x - nearSwing * 14f, 196f)
        val farLowerLink = Offset(rockerPivot.x - farSwing * 14f, 196f)

        // Far handle rocker bar
        drawSteelBeam(farLowerLink, rockerPivot, thickness = 4.2f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
        drawSteelBeam(rockerPivot, farHandle, thickness = 4.5f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
        drawErgonomicHandle(farHandle, gripLength = 13f, angleDeg = 12f, accent = accent.copy(alpha = 0.55f))

        // Far arm (l1=32, l2=32 -> max reach 64px; max dist to farHandle = 64px? Check: shoulder(168,76) -> farHandle(228,98) = 63.9px!)
        val farShoulder = shoulder + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHandle, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.6f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHandle, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHandle, isFar = true)

        // Far pedal rail & foot platform (cleanly beneath sneaker sole)
        val farCrankPin = Offset(flywheelCenter.x + cos(theta + PI.toFloat()) * 14f, flywheelCenter.y + sin(theta + PI.toFloat()) * 14f)
        drawChromeBar(farCrankPin, farFoot + Offset(-6f, 9.5f), thickness = 3.2f)
        drawSteelBeam(farFoot + Offset(-12f, 9.5f), farFoot + Offset(14f, 9.5f), thickness = 4.6f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
        drawChromeBar(farFoot + Offset(12f, 9.5f), farLowerLink, thickness = 2.8f)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farFoot, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farFoot, footAngleDeg = 0f, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearFoot, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(nearFoot, footAngleDeg = 0f, accent = accent, isFar = false)

        // Near pedal rail & foot platform (cleanly beneath sneaker sole)
        val nearCrankPin = Offset(flywheelCenter.x + cos(theta) * 14f, flywheelCenter.y + sin(theta) * 14f)
        drawChromeBar(nearCrankPin, nearFoot + Offset(-6f, 9.5f), thickness = 3.6f)
        drawSteelBeam(nearFoot + Offset(-12f, 9.5f), nearFoot + Offset(15f, 9.5f), thickness = 5.0f)
        drawChromeBar(nearFoot + Offset(13f, 9.5f), nearLowerLink, thickness = 3.0f)
        drawPivotCamHub(center = flywheelCenter, radius = 7.5f, rotationDeg = p * 360f, accent = accent)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 4f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f)), rx = 14f, ry = 6.5f, angleDeg = 45f, intensity = 0.55f, accent = accent)

        // Near handle rocker bar & near arm (34 + 34 = 68px reach; max dist 65px -> zero detachment!)
        drawSteelBeam(nearLowerLink, rockerPivot, thickness = 4.6f)
        drawSteelBeam(rockerPivot, nearHandle, thickness = 5.2f)
        drawPivotCamHub(center = rockerPivot, radius = 5.5f, rotationDeg = nearSwing * 22f, accent = accent)
        drawErgonomicHandle(nearHandle, gripLength = 14f, angleDeg = 12f, accent = accent)
        val nearElbow = solveTwoBoneIk(shoulder, nearHandle, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, nearElbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 9.0f, isFar = false)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(nearElbow, nearHandle, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(nearHandle, isFar = false)
    }
}

/**
 * Commercial Rowing Ergometer (`rowing_machine`).
 * Side-profile facing right: flywheel & angled foot-stretcher on right, sliding seat on monorail.
 *  - `p = 0` (Catch): knees tucked, torso hinged forward, arms extended straight to flywheel chain
 *  - `p = 1` (Finish): legs extended (exact 44+44=88px reach!), torso leaned back ~18°, elbows driven
 *    BACK behind the torso pulling the handle cleanly into the lower sternum.
 */
object RowingMachineAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 152f))

        drawRubberMachineFoot(66f, floorY, 16f)
        drawRubberMachineFoot(276f, floorY, 18f)
        // Monorail beam & front flywheel housing
        drawSteelBeam(Offset(64f, floorY - 5f), Offset(64f, 194f), thickness = 6.5f)
        drawSteelBeam(Offset(64f, 194f), Offset(268f, 194f), thickness = 7.0f)
        drawSteelBeam(Offset(262f, floorY - 5f), Offset(262f, 162f), thickness = 7.5f)
        // Angled foot-stretcher plate
        drawSteelBeam(Offset(220f, 194f), Offset(244f, 174f), thickness = 6.0f)

        val flywheelCenter = Offset(276f, 162f)
        drawWeightPlateDisc(center = flywheelCenter, radius = 24f, accent = accent)
        val chainExit = Offset(256f, 146f)
        drawPulleyWheel(chainExit, radius = 4.6f, accent = accent)

        // Sliding seat: max distance from hip to ankle(222,182) at p=1 is hypot(84,8)=84.4px <= 88px (ZERO detachment!)
        val seatX = lerp(180f, 138f, p)
        drawLeatherPad(center = Offset(seatX, 184f), width = 34f, height = 10f, angleDeg = 0f, cornerRadius = 4.5f)

        val hip = Offset(seatX, 174f)
        // Rigid 50px torso rotating from +24° forward lean (catch) to -18° layback (finish)
        val torsoAngleRad = lerp(-1.14f, -1.88f, p) // -PI/2 is straight up (-1.57)
        val shoulder = arcPoint(hip, 50f, torsoAngleRad)
        val neckBase = arcPoint(shoulder, 9f, torsoAngleRad)

        val ankle = Offset(222f, 182f)
        val farHip = hip + Offset(4f, -2f)
        val farAnkle = ankle + Offset(5f, -2f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 44f, 44f, bendDir = -1f)
        val knee = solveTwoBoneIk(hip, ankle, 44f, 44f, bendDir = -1f)

        // Handle starts near flywheel (straight arms at catch!) and pulls smoothly to lower sternum
        val hand = Offset(
            x = lerp(shoulder.x + 56f, shoulder.x + 28f, p),
            y = lerp(shoulder.y + 18f, shoulder.y + 22f, p)
        )
        // True rowing elbow: extended forward at catch (p=0), pulled BACK behind ribs at finish (p=1)!
        val elbow = Offset(
            x = lerp(shoulder.x + 29f, shoulder.x - 10f, p),
            y = lerp(shoulder.y + 10f, shoulder.y + 25f, p)
        )
        val farOffset = Offset(5f, -4f)
        val farShoulder = shoulder + farOffset
        val farElbow = elbow + farOffset
        val farHand = hand + farOffset

        // Far leg
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = -50f, accent = accent, isFar = true)

        // Far arm
        drawSculptedLimb(farShoulder, farElbow, 7.6f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Chain from flywheel pulley to handle
        drawBraidedCable(listOf(chainExit, hand))

        // Near leg
        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = -50f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(10f, -6f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.55f) - 4f, lerp(hip.y, shoulder.y, 0.55f)), rx = 7.5f, ry = 13.5f, angleDeg = lerp(20f, -15f, p), intensity = p, accent = accent)

        // Near arm pulling handle to sternum
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 9.0f, isFar = false)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Incline Treadmill Walk (`incline_treadmill_walk`).
 * Feet track cleanly ON TOP of the inclined belt surface (zero sinking into the deck!)
 * with counter-phase swinging near & far arms.
 */
object InclineTreadmillWalkAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 134f))

        // Inclined treadmill deck: from (70, 230) to (266, 200) + solid front elevation support post
        drawRubberMachineFoot(72f, floorY, 16f)
        drawRubberMachineFoot(262f, floorY, 18f)
        drawSteelBeam(Offset(262f, floorY - 5f), Offset(262f, 200f), thickness = 7.5f)
        drawSteelBeam(Offset(70f, floorY - 6f), Offset(266f, 200f), thickness = 11.0f)
        drawSteelBeam(Offset(252f, 202f), Offset(262f, 92f), thickness = 8.0f)
        drawSteelBeam(Offset(244f, 92f), Offset(270f, 82f), thickness = 9.0f) // Console
        drawSteelBeam(Offset(256f, 118f), Offset(212f, 126f), thickness = 5.0f) // Handrail

        fun beltTopY(x: Float): Float {
            val t = ((x - 70f) / 196f).coerceIn(0f, 1f)
            return lerp(floorY - 6f, 200f, t) - 6.0f
        }

        val phase = p * 2f * PI.toFloat()
        val stride = sin(phase)
        val nearLift = maxOf(0f, cos(phase)) * 7f
        val farLift = maxOf(0f, -cos(phase)) * 7f

        val hip = Offset(164f, 120f - abs(stride) * 2.5f)
        val shoulder = Offset(172f, 72f - abs(stride) * 2.5f)
        val neckBase = Offset(174f, 62f - abs(stride) * 2.5f)

        val nearAnkleX = 164f + stride * 22f
        val farAnkleX = 164f - stride * 22f
        // Place ankle 8.5px above belt surface so sneaker sole rides cleanly ON the running belt!
        val nearAnkle = Offset(nearAnkleX, beltTopY(nearAnkleX) - 8.5f - nearLift)
        val farAnkle = Offset(farAnkleX, beltTopY(farAnkleX) - 8.5f - farLift)
        val nearKnee = solveTwoBoneIk(hip, nearAnkle, 44f, 44f, bendDir = -1f)
        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farAnkle, 44f, 44f, bendDir = -1f)

        // Far swinging arm (in phase with near leg)
        val farShoulder = shoulder + Offset(4f, -2f)
        val farHand = Offset(farShoulder.x + stride * 18f, farShoulder.y + 38f - abs(stride) * 4f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 27f, 27f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.6f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = -9f, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = -9f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 5f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f)), rx = 14f, ry = 6.5f, angleDeg = 60f, intensity = 0.55f, accent = accent)

        // Near swinging arm (opposite phase to near leg)
        val hand = Offset(shoulder.x - stride * 18f, shoulder.y + 38f - abs(stride) * 4f)
        val elbow = solveTwoBoneIk(shoulder, hand, 27f, 27f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 9.0f, isFar = false)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Stationary Spin Bike (`stationary_bike`).
 * Solid frame connected cleanly to bottom-bracket crank hub; verified leg reach (`44+44=88px`)
 * across entire 360° crank circle + both far and near arms gripping handlebars.
 */
object StationaryBikeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        val crank = Offset(164f, 186f)
        drawRubberMachineFoot(102f, floorY, 18f)
        drawRubberMachineFoot(252f, floorY, 18f)
        drawSteelBeam(Offset(96f, floorY - 5f), Offset(258f, floorY - 5f), thickness = 7.5f)
        // Seat tube & down tube meeting cleanly at bottom bracket crank hub
        drawSteelBeam(crank, Offset(124f, 144f), thickness = 7.5f)
        drawSteelBeam(crank, Offset(228f, 134f), thickness = 7.5f)
        drawSteelBeam(Offset(118f, floorY - 5f), Offset(132f, 186f), thickness = 6.5f)
        drawSteelBeam(Offset(132f, 186f), crank, thickness = 6.5f)
        drawSteelBeam(Offset(234f, floorY - 5f), Offset(224f, 108f), thickness = 7.5f)

        val flywheelCenter = Offset(238f, 192f)
        drawWeightPlateDisc(center = flywheelCenter, radius = 24f, accent = accent)
        drawChromeBar(crank, flywheelCenter, thickness = 2.4f) // drive belt/chain

        drawLeatherPad(center = Offset(124f, 140f), width = 28f, height = 10f, angleDeg = -4f, cornerRadius = 5f)
        val handleGrip = Offset(216f, 106f)
        val farHandleGrip = handleGrip + Offset(4f, -3f)
        drawErgonomicHandle(handleGrip, gripLength = 14f, angleDeg = 72f, accent = accent)

        val theta = p * 2f * PI.toFloat()
        val nearFoot = Offset(crank.x + cos(theta) * 17f, crank.y + sin(theta) * 17f)
        val farFoot = Offset(crank.x + cos(theta + PI.toFloat()) * 17f, crank.y + sin(theta + PI.toFloat()) * 17f)

        val hip = Offset(128f, 132f)
        val shoulder = Offset(158f, 88f)
        val neckBase = Offset(162f, 78f)

        // Max dist(hip, foot) = hypot(53, 71) = 88.6 -> use 45 + 45 = 90px so ZERO detachment at bottom stroke!
        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farFoot, 45f, 45f, bendDir = -1f)
        val nearKnee = solveTwoBoneIk(hip, nearFoot, 45f, 45f, bendDir = -1f)

        // Far arm gripping handlebar
        val farShoulder = shoulder + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHandleGrip, 33f, 33f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.6f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHandleGrip, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHandleGrip, isFar = true)

        drawChromeBar(crank, farFoot + Offset(0f, 9.5f), thickness = 3.0f)
        drawSteelBeam(farFoot + Offset(-9f, 9.5f), farFoot + Offset(11f, 9.5f), thickness = 4.2f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farFoot, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farFoot, footAngleDeg = 0f, accent = accent, isFar = true)

        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearFoot, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(nearFoot, footAngleDeg = 0f, accent = accent, isFar = false)

        drawChromeBar(crank, nearFoot + Offset(0f, 9.5f), thickness = 3.6f)
        drawSteelBeam(nearFoot + Offset(-9f, 9.5f), nearFoot + Offset(12f, 9.5f), thickness = 4.6f)
        drawPivotCamHub(center = crank, radius = 8.0f, rotationDeg = p * 360f, accent = accent)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 14f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f)), rx = 14f, ry = 6.5f, angleDeg = 28f, intensity = 0.55f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, handleGrip, 33f, 33f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 9.0f, isFar = false)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, handleGrip, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(handleGrip, isFar = false)
    }
}
