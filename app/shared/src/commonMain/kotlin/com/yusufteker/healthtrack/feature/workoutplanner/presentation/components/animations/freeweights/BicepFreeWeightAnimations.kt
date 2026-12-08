package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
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
import kotlin.math.cos
import kotlin.math.sin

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

    drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawTrainingSneaker(ankle + Offset(5f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

    drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.62f), lerp(hip.y, knee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

    val elbow = Offset(174f, 120f)
    val angleRad = lerp(1.38f, -1.05f, p)
    val hand = Offset(elbow.x + cos(angleRad) * 34f, elbow.y + sin(angleRad) * 34f)

    if (mode == CurlMode.BAND) {
        drawResistanceBand(Offset(ankle.x + 8f, floorY - 3f), hand, accent = accent)
    }

    drawSculptedLimb(shoulder, elbow, 8.8f, 6.4f, muscleBulgeFront = lerp(0.16f, 0.30f, p), muscleBulgeBack = 0.10f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.56f) + 5f, lerp(shoulder.y, elbow.y, 0.56f)), rx = 5.5f, ry = 10.5f, angleDeg = 0f, intensity = p, accent = accent)
    drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    when (mode) {
        CurlMode.DUMBBELL -> drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        CurlMode.HAMMER -> drawDumbbell(center = hand, angleDeg = 75f, accent = accent)
        CurlMode.EZ_BAR -> drawWeightPlateDisc(center = hand, radius = 15f, accent = accent)
        CurlMode.BAND -> {}
    }
    drawGrippingHand(hand, isFar = false)
}

/**
 * EZ-Bar Preacher Curl (`ez_bar_preacher_curl`).
 */
object EzBarPreacherCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        drawRubberMachineFoot(108f, floorY, 16f)
        drawRubberMachineFoot(222f, floorY, 16f)
        drawSteelBeam(Offset(102f, floorY - 5f), Offset(228f, floorY - 5f), thickness = 7.0f)
        drawSteelBeam(Offset(124f, floorY - 5f), Offset(124f, 166f), thickness = 7.0f)
        drawSteelBeam(Offset(204f, floorY - 5f), Offset(194f, 114f), thickness = 7.0f)

        drawLeatherPad(center = Offset(126f, 162f), width = 38f, height = 12f, angleDeg = 0f, cornerRadius = 5f)
        drawLeatherPad(center = Offset(186f, 118f), width = 14f, height = 46f, angleDeg = -32f, cornerRadius = 5.5f)

        val hip = Offset(128f, 152f)
        val shoulder = Offset(150f, 102f)
        val neckBase = Offset(154f, 92f)
        val knee = Offset(164f, 174f)
        val ankle = Offset(162f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 12f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = Offset(186f, 122f)
        val angleRad = lerp(0.88f, -1.25f, p)
        val hand = Offset(elbow.x + cos(angleRad) * 32f, elbow.y + sin(angleRad) * 32f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, muscleBulgeFront = lerp(0.15f, 0.28f, p), lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.55f) + 3f, lerp(shoulder.y, elbow.y, 0.55f) - 4f), rx = 9.5f, ry = 5.5f, angleDeg = 28f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 14f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Incline Dumbbell Curl (`incline_dumbbell_curl`).
 */
object InclineDumbbellCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 140f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 166f, backrestAngleDeg = -48f)

        val hip = Offset(172f, 166f)
        val shoulder = Offset(138f, 122f)
        val neckBase = Offset(132f, 114f)
        val knee = Offset(214f, 168f)
        val ankle = Offset(218f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 22f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = Offset(138f, 154f)
        val angleRad = lerp(1.48f, -0.95f, p)
        val hand = Offset(elbow.x + cos(angleRad) * 32f, elbow.y + sin(angleRad) * 32f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, muscleBulgeFront = lerp(0.15f, 0.28f, p), lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawMuscleActivationGlow(center = Offset(elbow.x + 4f, lerp(shoulder.y, elbow.y, 0.55f)), rx = 5.5f, ry = 10f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Seated Dumbbell Concentration Curl (`concentration_curl`).
 */
object ConcentrationCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 144f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 148f, backrestAngleDeg = 0f)

        val hip = Offset(146f, 166f)
        val shoulder = Offset(172f, 120f)
        val neckBase = Offset(178f, 112f)
        val knee = Offset(196f, 168f)
        val ankle = Offset(198f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 28f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = Offset(190f, 158f)
        val angleRad = lerp(1.52f, -1.12f, p)
        val hand = Offset(elbow.x + cos(angleRad) * 32f, elbow.y + sin(angleRad) * 32f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, muscleBulgeFront = lerp(0.16f, 0.30f, p), lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.52f) + 4f, lerp(shoulder.y, elbow.y, 0.52f)), rx = 5.5f, ry = 10f, angleDeg = -20f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}
