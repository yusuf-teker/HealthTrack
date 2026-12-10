package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object BodyweightSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        // Rigid 54px torso hinging smoothly with depth
        val hip = Offset(lerp(174f, 148f, p), lerp(136f, 178f, p))
        val leanRad = lerp(5f, 30f, p) * PI.toFloat() / 180f
        val shoulder = Offset(hip.x + sin(leanRad) * 54f, hip.y - cos(leanRad) * 54f)
        val neckBase = Offset(shoulder.x + sin(leanRad) * 9f + 1.5f, shoulder.y - cos(leanRad) * 9f)
        val ankle = Offset(188f, floorY - 9f)
        val farAnkle = ankle + Offset(5f, -1f)
        val farHip = hip + Offset(4f, -2f)

        val knee = solveTwoBoneIk(hip, ankle, 50f, 48f, bendDir = -1f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 50f, 48f, bendDir = -1f)

        // Counterbalance arms sweeping on circular arc from sides (`+82°`) to forward horizontal (`+4°`)
        val armRad = lerp(1.42f, 0.06f, p)
        val hand = arcPoint(shoulder, 54f, armRad)

        // Far arm
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 13.4f, 9.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.4f, 11.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        val thighDeg = atan2(knee.y - hip.y, knee.x - hip.x) * 180f / PI.toFloat()
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f), lerp(hip.y, knee.y, 0.55f) - 4f), rx = 16f, ry = 6.5f, angleDeg = thighDeg, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(0f, 12f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        val elbow = solveTwoBoneIk(shoulder, hand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object BodyweightReverseLungeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        // Front foot remains firmly planted while rear leg steps back & heel lifts onto toes!
        val frontAnkle = Offset(198f, floorY - 8.5f)
        val hip = Offset(lerp(184f, 166f, p), lerp(140f, 174f, p))
        val shoulder = Offset(hip.x + 4f, hip.y - 50f)
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)

        val rearAnkle = Offset(lerp(186f, 126f, p), lerp(floorY - 8.5f, floorY - 15f, p))
        val frontKnee = solveTwoBoneIk(hip, frontAnkle, 48f, 48f, bendDir = -1f)
        val rearKnee = solveTwoBoneIk(hip, rearAnkle, 48f, 48f, bendDir = -1f)

        // Far arm braced cleanly at hip
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hip + Offset(6f, -4f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 27f, 27f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Rear stepping leg (heel lifts naturally onto ball of foot at lunge depth)
        drawSculptedLimb(hip, rearKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(rearKnee, rearAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(rearAnkle, footAngleDeg = lerp(0f, 40f, p), accent = accent, isFar = true)

        // Front planted working leg
        drawSculptedLimb(hip, frontKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, frontKnee.x, 0.56f), lerp(hip.y, frontKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        val thighDeg = atan2(frontKnee.y - hip.y, frontKnee.x - hip.x) * 180f / PI.toFloat()
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, frontKnee.x, 0.55f), lerp(hip.y, frontKnee.y, 0.55f) - 4f), rx = 15f, ry = 6.5f, angleDeg = thighDeg, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(frontKnee, frontAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(frontAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        // Near arm hands-on-hips athletic stance
        val nearHand = hip + Offset(4f, -2f)
        val nearElbow = solveTwoBoneIk(shoulder, nearHand, 27f, 27f, bendDir = 1f)
        drawSculptedLimb(shoulder, nearElbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(nearElbow, nearHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(nearHand, isFar = false)
    }
}

object WallSitAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 148f))

        // Vertical studio wall on left
        drawSteelBeam(Offset(118f, 36f), Offset(118f, floorY), thickness = 10.0f)

        // Balanced 90° wall sit proportions (48px thigh, 53px shin, 50px upright torso)
        val hip = Offset(134f, 174f)
        val shoulder = Offset(134f, 124f)
        val neckBase = Offset(136f, 114f)
        val knee = Offset(182f, 174f)
        val ankle = Offset(184f, floorY - 8.5f)

        // Far leg
        val farHip = hip + Offset(4f, -2f)
        val farKnee = knee + Offset(5f, -2f)
        val farAnkle = ankle + Offset(5f, -1f)
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Far arm resting along wall
        val farShoulder = shoulder + Offset(4f, -2f)
        val farHand = Offset(146f, 166f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 27f, 26f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f), hip.y - 5f), rx = 18f, ry = 6.5f, angleDeg = 0f, intensity = 0.55f + p * 0.35f, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        val hand = Offset(142f, 170f)
        val elbow = solveTwoBoneIk(shoulder, hand, 27f, 26f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object GluteBridgeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawMatBridge(p = p, accent = accent, breathFill = breathFill, isSingleLeg = false)
    }
}

object SingleLegGluteBridgeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawMatBridge(p = p, accent = accent, breathFill = breathFill, isSingleLeg = true)
    }
}

private fun DrawScope.drawMatBridge(p: Float, accent: Color, breathFill: Float, isSingleLeg: Boolean) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 184f))
    drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

    // Upper back anchored cleanly ON TOP of mat (y = 229.5); rigid 52px torso + 2-bone leg IK
    val shoulder = Offset(112f, 217f)
    val neckBase = Offset(102f, 216f)
    val torsoRad = lerp(0.02f, -0.58f, p)
    val hip = arcPoint(shoulder, 52f, torsoRad)

    val ankle = Offset(214f, floorY - 8.5f)
    val knee = solveTwoBoneIk(hip, ankle, 46f, 45f, bendDir = -1f)

    // Far arm flat on mat
    val farShoulder = shoulder + Offset(4f, -2f)
    val farHand = Offset(farShoulder.x + 48f, 226f)
    drawSculptedLimb(farShoulder, Offset(farShoulder.x + 24f, 224f), 6.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawSculptedLimb(Offset(farShoulder.x + 24f, 224f), farHand, 4.8f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

    // Far leg: extended in line with torso for Single-Leg Bridge, or planted beside near leg for standard Bridge
    if (isSingleLeg) {
        val extKnee = arcPoint(hip + Offset(3f, -2f), 46f, torsoRad)
        val extAnkle = arcPoint(extKnee, 44f, torsoRad)
        drawSculptedLimb(hip + Offset(3f, -2f), extKnee, 12.2f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(extKnee, extAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(extAnkle, footAngleDeg = -85f + torsoRad * 180f / PI.toFloat(), accent = accent, isFar = true)
    } else {
        val farHip = hip + Offset(4f, -2f)
        val farAnkle = ankle + Offset(5f, -1f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 46f, 45f, bendDir = -1f)
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)
    }

    // Near planted leg
    drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -84f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
    drawMuscleActivationGlow(center = Offset(hip.x, hip.y + 4f), rx = 10f, ry = 8f, angleDeg = torsoRad * 180f / PI.toFloat(), intensity = p, accent = accent)

    // Near arm anchored flat on mat
    val nearElbow = Offset(shoulder.x + 26f, 224f)
    val nearHand = Offset(shoulder.x + 52f, 226f)
    drawSculptedLimb(shoulder, nearElbow, 8.0f, 5.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawDeltoidCap(shoulder, radius = 8.0f, isClothed = true)
    drawSculptedLimb(nearElbow, nearHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawGrippingHand(nearHand, isFar = false)
}
