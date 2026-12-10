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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI

/**
 * Overhead Dumbbell Triceps Extension (`overhead_dumbbell_tricep_ext`: `p=0` behind head -> `p=1` overhead lockout).
 * Uses rigid polar forearm arc sweeping behind the skull (zero forearm collapse, zero head clipping).
 */
object OverheadDumbbellTricepExtAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

        val hip = Offset(176f, 134f)
        val shoulder = Offset(178f, 86f)
        val neckBase = Offset(180f, 76f)
        val knee = Offset(180f, 182f)
        val ankle = Offset(178f, floorY - 8.5f)

        val elbow = Offset(174f, 52f)
        // Sweep rigidly around elbow behind head: +136° (2.38 rad) -> +273° (4.76 rad = -87° overhead)
        val angleRad = lerp(2.38f, 4.76f, p)
        val hand = arcPoint(elbow, 32f, angleRad)
        val dbAngleDeg = angleRad * 180f / PI.toFloat()

        // Far arm (behind head) gripping same overhead dumbbell
        val farShoulder = shoulder + Offset(5f, -2f)
        val farElbow = elbow + Offset(5f, -2f)
        val farHand = hand + Offset(4f, -2f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(ankle + Offset(5f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.60f), lerp(hip.y, knee.y, 0.60f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.40f), lerp(shoulder.y, elbow.y, 0.40f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawMuscleActivationGlow(center = Offset(170f, 68f), rx = 5.5f, ry = 10f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = dbAngleDeg, accent = accent, scale = 0.9f)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * EZ-Bar Skull Crusher (`ez_bar_skull_crusher`: `p=0` top lockout -> `p=1` behind-crown flexion).
 * Head & back positioned cleanly on top of flat bench; rigid circular forearm arc clears forehead.
 */
object EzBarSkullCrusherAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 158f, backrestAngleDeg = 0f)

        val hip = Offset(188f, 158f)
        val shoulder = Offset(138f, 158f)
        val neckBase = Offset(130f, 158f)
        val knee = Offset(224f, 166f)
        val ankle = Offset(228f, floorY - 8.5f)

        val elbow = Offset(132f, 125f)
        // Rigid 32px forearm arc: -87° (straight up) -> -170° (cleanly above forehead/crown)
        val angleRad = lerp(-1.52f, -2.96f, p)
        val hand = arcPoint(elbow, 32f, angleRad)

        // Far arm & EZ-bar shaft
        val farShoulder = shoulder + Offset(5f, -3f)
        val farElbow = elbow + Offset(5f, -3f)
        val farHand = hand + Offset(6f, -4f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawChromeBar(farHand, hand, thickness = 4.0f)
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

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -84f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawMuscleActivationGlow(center = Offset(130f, 142f), rx = 5.5f, ry = 10f, angleDeg = -8f, intensity = 0.25f + (1f - p) * 0.72f, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 14f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Dumbbell Triceps Kickback (`dumbbell_tricep_kickback`: `p=0` 90° start -> `p=1` full rear lockout).
 * Uses rigid circular forearm arc (`arcPoint`) with far leg & stabilizing opposite arm.
 */
object DumbbellTricepKickbackAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))

        val hip = Offset(146f, 138f)
        val shoulder = Offset(194f, 114f)
        val neckBase = Offset(202f, 108f)
        val knee = Offset(156f, 184f)
        val ankle = Offset(152f, floorY - 8.5f)

        // Far leg & opposite stabilizing arm braced on far thigh
        val farKnee = knee + Offset(6f, -2f)
        val farAnkle = ankle + Offset(6f, -1f)
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        val farShoulder = shoulder + Offset(4f, -2f)
        val farBraceHand = farKnee + Offset(2f, -6f)
        val farElbow = Offset(lerp(farShoulder.x, farBraceHand.x, 0.5f) + 4f, lerp(farShoulder.y, farBraceHand.y, 0.5f) + 4f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farBraceHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farBraceHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 36f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        // Rigid circular forearm kickback arc (+90° down -> +180° full horizontal rear extension)
        val elbow = Offset(164f, 114f)
        val angleRad = lerp(PI.toFloat() * 0.5f, PI.toFloat(), p)
        val hand = arcPoint(elbow, 32f, angleRad)
        val dbAngleDeg = (angleRad * 180f / PI.toFloat()) - 90f

        drawSculptedLimb(shoulder, elbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.5f), elbow.y - 5f), rx = 9.5f, ry = 5.2f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(elbow, hand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = dbAngleDeg, accent = accent, scale = 0.85f)
        drawGrippingHand(hand, isFar = false)
    }
}
