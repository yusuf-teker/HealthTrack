package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable

import androidx.compose.ui.geometry.Offset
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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPulleyWheel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker

/**
 * Commercial Cable Bicep Curl (`cable_bicep_curl`).
 */
object CableBicepCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 130f))

        drawCommercialWeightStack(
            leftX = 258f, topY = 28f, bottomY = floorY, width = 58f,
            totalPlates = 9, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val lowPulley = Offset(256f, 198f)

        val hip = Offset(132f, 134f)
        val shoulder = Offset(136f, 86f)
        val neckBase = Offset(138f, 76f)
        val elbow = Offset(142f, 120f)
        val forearmLen = 34f
        val angleRad = lerp(1.15f, -1.05f, p)
        val hand = Offset(elbow.x + kotlin.math.cos(angleRad) * forearmLen, elbow.y + kotlin.math.sin(angleRad) * forearmLen)

        drawBraidedCable(listOf(lowPulley, hand))
        drawPulleyWheel(lowPulley, radius = 6.0f, accent = accent)

        val knee = Offset(136f, 182f)
        val ankle = Offset(134f, floorY - 8.5f)
        drawStandingLegsSide(hip, knee, ankle, floorY, accent)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        drawSculptedLimb(shoulder, elbow, 8.8f, 6.4f, muscleBulgeFront = lerp(0.16f, 0.30f, p), muscleBulgeBack = 0.10f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.55f) + 5f, lerp(shoulder.y, elbow.y, 0.55f)), rx = 5.5f, ry = 10.5f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = 10f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Cable Triceps Rope Pushdown (`tricep_rope_pushdown`).
 */
object TricepRopePushdownAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 130f))

        drawCommercialWeightStack(
            leftX = 258f, topY = 28f, bottomY = floorY, width = 58f,
            totalPlates = 9, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val highPulley = Offset(256f, 40f)

        val hip = Offset(132f, 134f)
        val shoulder = Offset(138f, 86f)
        val neckBase = Offset(140f, 76f)
        val elbow = Offset(144f, 118f)
        val forearmLen = 34f
        val angleRad = lerp(-0.15f, 1.38f, p)
        val hand = Offset(elbow.x + kotlin.math.cos(angleRad) * forearmLen, elbow.y + kotlin.math.sin(angleRad) * forearmLen)

        drawBraidedCable(listOf(highPulley, hand))
        drawPulleyWheel(highPulley, radius = 6.0f, accent = accent)

        val knee = Offset(136f, 182f)
        val ankle = Offset(134f, floorY - 8.5f)
        drawStandingLegsSide(hip, knee, ankle, floorY, accent)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 4f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        drawSculptedLimb(shoulder, elbow, 8.8f, 6.4f, muscleBulgeFront = 0.12f, muscleBulgeBack = lerp(0.14f, 0.28f, p), lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.56f) - 5.5f, lerp(shoulder.y, elbow.y, 0.56f)), rx = 5.2f, ry = 10.5f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = -15f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Overhead Cable Triceps Extension (`overhead_cable_tricep_ext`).
 */
object OverheadCableTricepExtAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

        drawCommercialWeightStack(
            leftX = 42f, topY = 28f, bottomY = floorY, width = 58f,
            totalPlates = 9, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val pulley = Offset(102f, 76f)

        val hip = Offset(164f, 134f)
        val shoulder = Offset(180f, 90f)
        val neckBase = Offset(183f, 80f)
        val elbow = Offset(194f, 64f)
        val hand = Offset(lerp(166f, 224f, p), lerp(74f, 52f, p))

        drawBraidedCable(listOf(pulley, hand))
        drawPulleyWheel(pulley, radius = 6.0f, accent = accent)

        val knee = Offset(172f, 182f)
        val ankle = Offset(168f, floorY - 8.5f)
        drawStandingLegsSide(hip, knee, ankle, floorY, accent)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 12f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.45f), lerp(shoulder.y, elbow.y, 0.45f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.55f) - 4f, lerp(shoulder.y, elbow.y, 0.55f) - 2f), rx = 6.0f, ry = 10.0f, angleDeg = 28f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawErgonomicHandle(hand, gripLength = 12f, angleDeg = 45f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

private fun DrawScope.drawStandingLegsSide(
    hip: Offset,
    knee: Offset,
    ankle: Offset,
    floorY: Float,
    accent: Color
) {
    drawSculptedLimb(hip + Offset(5f, -2f), knee + Offset(6f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(knee + Offset(6f, -2f), ankle + Offset(6f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawTrainingSneaker(ankle + Offset(6f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

    drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.62f), lerp(hip.y, knee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, muscleBulgeFront = 0.05f, muscleBulgeBack = 0.25f, bulgePos = 0.34f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)
}
