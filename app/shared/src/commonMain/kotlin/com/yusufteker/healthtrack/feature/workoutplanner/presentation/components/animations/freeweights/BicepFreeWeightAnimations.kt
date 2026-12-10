package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDumbbell
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawResistanceBand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI

object DumbbellBicepCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawStandingSideCurl(p = p, accent = accent, breathFill = breathFill, mode = CurlMode.DUMBBELL)
    }
}

object HammerCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawStandingSideCurl(p = p, accent = accent, breathFill = breathFill, mode = CurlMode.HAMMER)
    }
}

object BandBicepCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawStandingSideCurl(p = p, accent = accent, breathFill = breathFill, mode = CurlMode.BAND)
    }
}

object EzBarStandingCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawStandingSideCurl(p = p, accent = accent, breathFill = breathFill, mode = CurlMode.EZ_BAR)
    }
}

private enum class CurlMode { DUMBBELL, HAMMER, BAND, EZ_BAR }

private fun DrawScope.drawStandingSideCurl(
    p: Float,
    accent: Color,
    breathFill: Float,
    mode: CurlMode
) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 130f))

    val hip = Offset(168f, 134f)
    val shoulder = Offset(172f, 86f)
    val neckBase = Offset(174f, 76f)
    val knee = Offset(172f, 182f)
    val ankle = Offset(170f, floorY - 8.5f)

    val elbow = Offset(174f, 120f)
    val angleRad = lerp(1.38f, -1.05f, p)
    val forearmDeg = angleRad * 180f / PI.toFloat()
    val hand = arcPoint(elbow, 34f, angleRad)

    // Far arm & equipment (behind torso)
    val farShoulder = shoulder + Offset(5f, -2f)
    val farElbow = elbow + Offset(5f, -2f)
    val farHand = hand + Offset(6f, -3f)
    if (mode == CurlMode.BAND) {
        drawResistanceBand(Offset(ankle.x + 12f, floorY - 3f), farHand, accent = accent.copy(alpha = 0.6f))
    }
    drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    when (mode) {
        CurlMode.DUMBBELL -> drawDumbbell(center = farHand, angleDeg = forearmDeg - 90f, accent = accent.copy(alpha = 0.65f), scale = 0.86f)
        CurlMode.HAMMER -> drawDumbbell(center = farHand, angleDeg = forearmDeg - 90f, accent = accent.copy(alpha = 0.65f), scale = 0.86f)
        CurlMode.EZ_BAR -> drawChromeBar(farHand, hand, thickness = 4.0f)
        CurlMode.BAND -> {}
    }
    drawGrippingHand(farHand, isFar = true)

    // Far leg
    drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawTrainingSneaker(ankle + Offset(5f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

    // Near leg
    drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.62f), lerp(hip.y, knee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

    if (mode == CurlMode.BAND) {
        drawResistanceBand(Offset(ankle.x + 8f, floorY - 3f), hand, accent = accent)
    }

    drawSculptedLimb(shoulder, elbow, 8.8f, 6.4f, muscleBulgeFront = lerp(0.16f, 0.30f, p), muscleBulgeBack = 0.10f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
    drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.56f) + 5f, lerp(shoulder.y, elbow.y, 0.56f)), rx = 5.5f, ry = 10.5f, angleDeg = 0f, intensity = p, accent = accent)
    drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    when (mode) {
        // Supinated dumbbell: head rotates slightly with forearm while remaining mostly end-on
        CurlMode.DUMBBELL -> drawDumbbell(center = hand, angleDeg = lerp(8f, -12f, p), accent = accent)
        // Neutral hammer grip: dumbbell bar perpendicular to forearm throughout entire arc!
        CurlMode.HAMMER -> drawDumbbell(center = hand, angleDeg = forearmDeg - 90f, accent = accent)
        CurlMode.EZ_BAR -> drawWeightPlateDisc(center = hand, radius = 15f, accent = accent)
        CurlMode.BAND -> {}
    }
    drawGrippingHand(hand, isFar = false)
}

/**
 * EZ-Bar Preacher Curl (`ez_bar_preacher_curl`).
 * Pad inclined flush beneath the upper arm (+34°) with clean rear support post and bilateral arms.
 */
object EzBarPreacherCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        drawRubberMachineFoot(108f, floorY, 16f)
        drawRubberMachineFoot(222f, floorY, 16f)
        drawSteelBeam(Offset(102f, floorY - 5f), Offset(228f, floorY - 5f), thickness = 7.0f)
        drawSteelBeam(Offset(124f, floorY - 5f), Offset(124f, 166f), thickness = 7.0f)
        // Preacher pad pedestal supporting underside of angled arm pad
        drawSteelBeam(Offset(196f, floorY - 5f), Offset(176f, 126f), thickness = 7.0f)

        drawLeatherPad(center = Offset(126f, 162f), width = 38f, height = 12f, angleDeg = 0f, cornerRadius = 5f)
        // Preacher arm pad flush directly underneath the upper arm (shoulder -> elbow at +34°)
        drawLeatherPad(center = Offset(168f, 121f), width = 46f, height = 13f, angleDeg = 34f, cornerRadius = 5.5f)

        val hip = Offset(126f, 152f)
        val shoulder = Offset(148f, 100f)
        val neckBase = Offset(152f, 90f)
        val knee = Offset(168f, 174f)
        val ankle = Offset(166f, floorY - 8.5f)

        val elbow = Offset(178f, 120f)
        val angleRad = lerp(0.75f, -1.25f, p)
        val hand = arcPoint(elbow, 33f, angleRad)

        // Far arm gripping EZ-bar
        val farShoulder = shoulder + Offset(5f, -2f)
        val farElbow = elbow + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawChromeBar(farHand, hand, thickness = 4.0f)
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(ankle + Offset(5f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 12f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, muscleBulgeFront = lerp(0.15f, 0.28f, p), lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.55f) + 3f, lerp(shoulder.y, elbow.y, 0.55f) - 4f), rx = 9.5f, ry = 5.5f, angleDeg = 34f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 14f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Incline Dumbbell Curl (`incline_dumbbell_curl`).
 * Torso & head resting back cleanly on 48° incline pad (`tiltDeg = -36°`) with hanging stretch elbows.
 */
object InclineDumbbellCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 140f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 162f, backrestAngleDeg = -48f)

        val hip = Offset(174f, 160f)
        val shoulder = Offset(140f, 116f)
        val neckBase = Offset(134f, 108f)
        val knee = Offset(214f, 166f)
        val ankle = Offset(218f, floorY - 8.5f)

        val elbow = Offset(140f, 150f)
        val angleRad = lerp(1.48f, -0.95f, p)
        val hand = arcPoint(elbow, 33f, angleRad)

        // Far arm & far dumbbell
        val farShoulder = shoulder + Offset(5f, -2f)
        val farElbow = elbow + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.85f)
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(ankle + Offset(5f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -36f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, muscleBulgeFront = lerp(0.15f, 0.28f, p), lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawMuscleActivationGlow(center = Offset(elbow.x + 4f, lerp(shoulder.y, elbow.y, 0.55f)), rx = 5.5f, ry = 10f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Seated Dumbbell Concentration Curl (`concentration_curl`).
 * Seated on bench top with far hand braced on far knee and near elbow locked against inner thigh.
 */
object ConcentrationCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 144f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 148f, backrestAngleDeg = 0f)

        val hip = Offset(146f, 158f)
        val shoulder = Offset(170f, 118f)
        val neckBase = Offset(176f, 110f)
        val knee = Offset(194f, 162f)
        val ankle = Offset(196f, floorY - 8.5f)

        // Far leg & bracing opposite arm resting on far knee
        val farKnee = knee + Offset(6f, -3f)
        val farAnkle = ankle + Offset(6f, -1f)
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        val farShoulder = shoulder + Offset(5f, -2f)
        val farBraceHand = farKnee + Offset(-2f, -4f)
        val farElbow = Offset(lerp(farShoulder.x, farBraceHand.x, 0.52f) - 4f, lerp(farShoulder.y, farBraceHand.y, 0.52f) + 6f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farBraceHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farBraceHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 28f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        // Realistic 34px upper arm braced against inner thigh + 32px forearm curling smoothly
        val elbow = Offset(184f, 150f)
        val angleRad = lerp(1.52f, -1.12f, p)
        val hand = arcPoint(elbow, 32f, angleRad)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, muscleBulgeFront = lerp(0.16f, 0.30f, p), lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.52f) + 4f, lerp(shoulder.y, elbow.y, 0.52f)), rx = 5.5f, ry = 10f, angleDeg = -20f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}
