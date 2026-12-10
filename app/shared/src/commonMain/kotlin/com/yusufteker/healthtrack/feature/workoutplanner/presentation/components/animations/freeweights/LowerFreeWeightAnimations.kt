package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.easeInOutSine
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDumbbell
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawKettlebell
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

object BarbellBackSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawSideSquat(p = p, accent = accent, breathFill = breathFill, isBarbell = true)
    }
}

object GobletSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawSideSquat(p = p, accent = accent, breathFill = breathFill, isBarbell = false)
    }
}

private fun DrawScope.drawSideSquat(p: Float, accent: Color, breathFill: Float, isBarbell: Boolean) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

    if (isBarbell) {
        drawRubberMachineFoot(122f, floorY, 16f)
        drawSteelBeam(Offset(122f, floorY - 5f), Offset(122f, 64f), thickness = 7.0f)
        drawSteelBeam(Offset(122f, 82f), Offset(138f, 82f), thickness = 5.0f)
    }

    // Rigid 54px torso hinging smoothly with depth
    val hip = Offset(lerp(174f, 148f, p), lerp(136f, 178f, p))
    val leanRad = lerp(6f, 30f, p) * PI.toFloat() / 180f
    val shoulder = Offset(hip.x + sin(leanRad) * 54f, hip.y - cos(leanRad) * 54f)
    val neckBase = Offset(shoulder.x + sin(leanRad) * 9f + 1.5f, shoulder.y - cos(leanRad) * 9f)
    val ankle = Offset(190f, floorY - 9f)
    val farAnkle = ankle + Offset(5f, -1f)
    val farHip = hip + Offset(4f, -2f)

    val knee = solveTwoBoneIk(hip, ankle, 50f, 48f, bendDir = -1f)
    val farKnee = solveTwoBoneIk(farHip, farAnkle, 50f, 48f, bendDir = -1f)

    val hand = if (isBarbell) shoulder + Offset(-3f, -4f) else shoulder + Offset(22f, 14f)
    val armBendDir = if (isBarbell) -1f else 1f // -1f points elbows cleanly DOWN-BACK for back squat!

    // Far arm
    val farShoulder = shoulder + Offset(5f, -2f)
    val farHand = hand + Offset(5f, -2f)
    val farElbow = solveTwoBoneIk(farShoulder, farHand, 24f, 24f, bendDir = armBendDir)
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
    val thighAngleDeg = atan2(knee.y - hip.y, knee.x - hip.x) * 180f / PI.toFloat()
    drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f), lerp(hip.y, knee.y, 0.55f) - 4f), rx = 16f, ry = 6.5f, angleDeg = thighAngleDeg, intensity = 0.25f + p * 0.72f, accent = accent)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 14f, p))
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

    if (isBarbell) {
        drawWeightPlateDisc(center = hand, radius = 19f, accent = accent)
    }
    val elbow = solveTwoBoneIk(shoulder, hand, 24f, 24f, bendDir = armBendDir)
    drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
    drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    if (!isBarbell) {
        drawDumbbell(center = hand, angleDeg = 90f, accent = accent, scale = 0.9f)
    }
    drawGrippingHand(hand, isFar = false)
}

object SumoDumbbellSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 134f))

        val dropY = lerp(0f, 34f, p)
        val shoulderY = 90f + dropY
        val hipY = 144f + dropY
        val leftAnkle = Offset(cx - 42f, floorY - 10f)
        val rightAnkle = Offset(cx + 42f, floorY - 10f)
        // Wide knees track cleanly over ankles without 40% shin collapse
        val leftKnee = Offset(cx - lerp(30f, 44f, p), lerp(186f, 192f, p))
        val rightKnee = Offset(cx + lerp(30f, 44f, p), lerp(186f, 192f, p))

        drawSculptedLimb(Offset(cx - 12f, hipY + 8f), leftKnee, 12.2f, 8.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 12f, hipY + 8f), rightKnee, 12.2f, 8.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.4f, 5.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.4f, 5.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
        drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        // Inner thigh / adductor & quad glow
        drawMuscleActivationGlow(center = Offset(lerp(cx - 12f, leftKnee.x, 0.5f), lerp(hipY + 8f, leftKnee.y, 0.5f)), rx = 10f, ry = 7f, angleDeg = -32f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawMuscleActivationGlow(center = Offset(lerp(cx + 12f, rightKnee.x, 0.5f), lerp(hipY + 8f, rightKnee.y, 0.5f)), rx = 10f, ry = 7f, angleDeg = 32f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val leftHand = Offset(cx - 5f, hipY + 22f)
        val rightHand = Offset(cx + 5f, hipY + 22f)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 36f, 36f, bendDir = 1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 36f, 36f, bendDir = -1f)

        drawSculptedLimb(leftShoulder, leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftElbow, leftHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(leftShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(rightShoulder, rightElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightElbow, rightHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(rightShoulder, radius = 8.0f, isClothed = true)

        drawDumbbell(center = Offset(cx, hipY + 26f), angleDeg = 90f, accent = accent, scale = 0.92f)
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}

object BarbellDeadliftAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        // Rigid 52px torso + constant 64px straight-arm pull (zero 40% arm shrink or 27% torso shrink!)
        val hip = Offset(lerp(140f, 176f, p), lerp(174f, 136f, p))
        val torsoRad = lerp(60f, 4f, p) * PI.toFloat() / 180f
        val shoulder = Offset(hip.x + sin(torsoRad) * 52f, hip.y - cos(torsoRad) * 52f)
        val neckBase = Offset(shoulder.x + sin(torsoRad) * 9f + 1.5f, shoulder.y - cos(torsoRad) * 9f)

        val ankle = Offset(188f, floorY - 9f)
        val farAnkle = ankle + Offset(5f, -1f)
        val farHip = hip + Offset(4f, -2f)
        val knee = solveTwoBoneIk(hip, ankle, 48f, 48f, bendDir = -1f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 48f, 48f, bendDir = -1f)

        val hand = Offset(shoulder.x + lerp(2f, 4f, p), shoulder.y + 64f)

        // Far arm & barbell shaft
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 33f, 33f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawChromeBar(farHand, hand, thickness = 4.2f)
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 13.2f, 9.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 14.2f, 11.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(32f, 0f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.35f) - 4f, lerp(hip.y, shoulder.y, 0.35f)), rx = 9f, ry = 13f, angleDeg = lerp(52f, 0f, p), intensity = p, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 33f, 33f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 21f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object RomanianDeadliftDbAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        val hip = Offset(lerp(172f, 144f, p), lerp(136f, 144f, p))
        val torsoLen = 52f
        val torsoAngleDeg = lerp(4f, 66f, p)
        val torsoRad = torsoAngleDeg * PI.toFloat() / 180f
        val shoulder = Offset(hip.x + sin(torsoRad) * torsoLen, hip.y - cos(torsoRad) * torsoLen)
        val neckBase = Offset(shoulder.x + sin(torsoRad) * 9f + 1f, shoulder.y - cos(torsoRad) * 9f)

        val ankle = Offset(174f, floorY - 8.5f)
        val knee = solveTwoBoneIk(hip, ankle, 47f, 47f, bendDir = -1f)
        val farHip = hip + Offset(4f, -2f)
        val farAnkle = ankle + Offset(5f, -1f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 47f, 47f, bendDir = -1f)

        // Dumbbells glide closely down the front of the thighs & shins
        val hand = Offset(lerp(shoulder.x + 2f, ankle.x + 12f, p), shoulder.y + 60f)

        // Far arm & far dumbbell
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 32f, 32f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.85f)
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f) - 6f, lerp(hip.y, knee.y, 0.55f)), rx = 6.5f, ry = 15f, angleDeg = lerp(0f, 22f, p), intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 54f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = solveTwoBoneIk(shoulder, hand, 32f, 32f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.4f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object BarbellHipThrustAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        // Bench positioned to the LEFT so right edge (x=132) supports upper back cleanly without bisecting torso!
        drawAdjustableBench(floorY = floorY, seatCenterX = 86f, backrestAngleDeg = 0f)
        drawExerciseMat(floorY = floorY, leftX = 148f, rightX = 290f, accent = accent)

        val shoulder = Offset(132f, 164f)
        val torsoAngleRad = lerp(0.70f, 0.04f, p)
        val hip = arcPoint(shoulder, 52f, torsoAngleRad)
        val neckBase = arcPoint(shoulder, 9f, torsoAngleRad + PI.toFloat())

        val ankle = Offset(228f, floorY - 8.5f)
        val farAnkle = ankle + Offset(4f, -1f)
        val knee = solveTwoBoneIk(hip, ankle, 48f, 46f, bendDir = -1f)
        val farHip = hip + Offset(3f, -2f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 48f, 46f, bendDir = -1f)

        // Far arm stabilizing barbell on hips
        val farShoulder = shoulder + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHip, 32f, 30f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHip, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHip, isFar = true)

        // Far leg
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.0f, 11.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(-40f, -64f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(hip.x, hip.y + 4f), rx = 10f, ry = 9f, angleDeg = 0f, intensity = p, accent = accent)

        drawWeightPlateDisc(center = hip, radius = 20f, accent = accent)
        val elbow = solveTwoBoneIk(shoulder, hip, 32f, 30f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 7.8f, 5.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(elbow, hip, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hip, isFar = false)
    }
}

object BulgarianSplitSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 144f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 92f, backrestAngleDeg = 0f)

        val dropY = lerp(0f, 34f, p)
        val hip = Offset(168f, 140f + dropY)
        val shoulder = Offset(174f, 90f + dropY)
        val neckBase = Offset(176f, 80f + dropY)

        // Bounded front leg reach (max dist 92.5px < 96px -> ZERO calf stretch!)
        val frontAnkle = Offset(198f, floorY - 8.5f)
        val frontKnee = solveTwoBoneIk(hip, frontAnkle, 48f, 48f, bendDir = -1f)
        val rearAnkle = Offset(120f, 162f)
        val rearKnee = solveTwoBoneIk(hip, rearAnkle, 46f, 46f, bendDir = -1f)

        val hand = Offset(shoulder.x + 4f, shoulder.y + 56f)

        // Far arm + far dumbbell
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.85f)
        drawGrippingHand(farHand, isFar = true)

        // Rear elevated leg with laces resting cleanly ON bench top (facingRight = false!)
        drawSculptedLimb(hip, rearKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(rearKnee, rearAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(rearAnkle, footAngleDeg = -18f, accent = accent, isFar = true, facingRight = false)

        // Front working leg
        drawSculptedLimb(hip, frontKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, frontKnee.x, 0.56f), lerp(hip.y, frontKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        val thighDeg = atan2(frontKnee.y - hip.y, frontKnee.x - hip.x) * 180f / PI.toFloat()
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, frontKnee.x, 0.55f), lerp(hip.y, frontKnee.y, 0.55f) - 4f), rx = 15f, ry = 6.5f, angleDeg = thighDeg, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(frontKnee, frontAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(frontAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 4f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = solveTwoBoneIk(shoulder, hand, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object DumbbellWalkingLungeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        val dropY = lerp(0f, 32f, p)
        val hip = Offset(170f, 142f + dropY)
        val shoulder = Offset(174f, 92f + dropY)
        val neckBase = Offset(176f, 82f + dropY)

        // Anchored split lunge stance: front foot firmly planted; rear heel rises naturally onto toes!
        val frontAnkle = Offset(206f, floorY - 8.5f)
        val rearAnkle = Offset(132f, lerp(floorY - 9f, floorY - 15f, p))
        val frontKnee = solveTwoBoneIk(hip, frontAnkle, 48f, 48f, bendDir = -1f)
        val rearKnee = solveTwoBoneIk(hip, rearAnkle, 48f, 48f, bendDir = -1f)

        val hand = Offset(shoulder.x + 2f, shoulder.y + 56f)

        // Far arm & dumbbell
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.85f)
        drawGrippingHand(farHand, isFar = true)

        // Rear leg on ball of foot
        drawSculptedLimb(hip, rearKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(rearKnee, rearAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(rearAnkle, footAngleDeg = lerp(8f, 40f, p), accent = accent, isFar = true)

        // Front leg firmly planted
        drawSculptedLimb(hip, frontKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, frontKnee.x, 0.56f), lerp(hip.y, frontKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        val thighDeg = atan2(frontKnee.y - hip.y, frontKnee.x - hip.x) * 180f / PI.toFloat()
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, frontKnee.x, 0.55f), lerp(hip.y, frontKnee.y, 0.55f) - 4f), rx = 15f, ry = 6.5f, angleDeg = thighDeg, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(frontKnee, frontAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(frontAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = solveTwoBoneIk(shoulder, hand, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object DumbbellStepUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 134f))

        // Dedicated commercial plyo step-up box cleanly in FRONT of trailing foot (zero leg clipping!)
        val boxTopY = 186f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0B111C)),
                startY = boxTopY,
                endY = floorY
            ),
            topLeft = Offset(194f, boxTopY),
            size = Size(64f, floorY - boxTopY),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawLine(color = accent.copy(alpha = 0.65f), start = Offset(196f, boxTopY + 1.5f), end = Offset(256f, boxTopY + 1.5f), strokeWidth = 1.6f)

        val hip = Offset(lerp(172f, 210f, p), lerp(146f, 102f, p))
        val shoulder = Offset(hip.x + 3f, hip.y - 46f)
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 9f)

        val leadAnkle = Offset(214f, boxTopY - 8.8f)
        val leadKnee = solveTwoBoneIk(hip, leadAnkle, 44f, 42f, bendDir = -1f)
        val trailAnkle = Offset(lerp(158f, 200f, p), lerp(floorY - 8.5f, boxTopY - 12f, p))
        val trailKnee = solveTwoBoneIk(hip, trailAnkle, 44f, 42f, bendDir = -1f)

        val hand = Offset(shoulder.x + 2f, shoulder.y + 54f)

        // Far arm & dumbbell
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.85f)
        drawGrippingHand(farHand, isFar = true)

        // Trailing leg with sneaker
        drawSculptedLimb(hip, trailKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(trailKnee, trailAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(trailAnkle, footAngleDeg = lerp(0f, 12f, p), accent = accent, isFar = true)

        // Lead leg driving up onto plyo box
        drawSculptedLimb(hip, leadKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, leadKnee.x, 0.56f), lerp(hip.y, leadKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        val leadThighDeg = atan2(leadKnee.y - hip.y, leadKnee.x - hip.x) * 180f / PI.toFloat()
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, leadKnee.x, 0.55f), lerp(hip.y, leadKnee.y, 0.55f) - 4f), rx = 14f, ry = 6.5f, angleDeg = leadThighDeg, intensity = p, accent = accent)
        drawSculptedLimb(leadKnee, leadAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(leadAnkle, footAngleDeg = 0f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 2f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = solveTwoBoneIk(shoulder, hand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object KettlebellSwingAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        // Rigid 52px torso hip-hinging + rigid 58px pendulum arm swing (`arcPoint`, zero collapse!)
        val hip = Offset(lerp(148f, 176f, p), lerp(146f, 134f, p))
        val torsoRad = lerp(52f, 2f, p) * PI.toFloat() / 180f
        val shoulder = Offset(hip.x + sin(torsoRad) * 52f, hip.y - cos(torsoRad) * 52f)
        val neckBase = Offset(shoulder.x + sin(torsoRad) * 9f + 1.5f, shoulder.y - cos(torsoRad) * 9f)

        val ankle = Offset(176f, floorY - 8.5f)
        val knee = solveTwoBoneIk(hip, ankle, 47f, 47f, bendDir = -1f)
        val farHip = hip + Offset(4f, -2f)
        val farAnkle = ankle + Offset(5f, -1f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 47f, 47f, bendDir = -1f)

        // Pendulum arc around shoulder: +116° (2.02 rad tucked between legs) -> +6° (0.10 rad horizontal chest-height peak)
        val swingRad = lerp(2.02f, 0.10f, p)
        val hand = arcPoint(shoulder, 58f, swingRad)
        val kbAngleDeg = (swingRad * 180f / PI.toFloat()) - 90f

        // Far arm gripping kettlebell handle
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(hip.x - 4f, hip.y), rx = 9f, ry = 10f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(26f, 0f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = solveTwoBoneIk(shoulder, hand, 30f, 30f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawKettlebell(handleCenter = hand, angleDeg = kbAngleDeg, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object KettlebellGobletThrusterAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawThruster(p = p, accent = accent, breathFill = breathFill, isKettlebell = true)
    }
}

object DumbbellThrusterAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawThruster(p = p, accent = accent, breathFill = breathFill, isKettlebell = false)
    }
}

private fun DrawScope.drawThruster(p: Float, accent: Color, breathFill: Float, isKettlebell: Boolean) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 134f))

    val driveP = easeInOutSine((p / 0.54f).coerceIn(0f, 1f))
    val squatDepth = 1f - driveP
    val pressP = easeInOutSine(((p - 0.42f) / 0.58f).coerceIn(0f, 1f))

    // Tall standing hip height (138f) for crisp lockout
    val hip = Offset(lerp(180f, 148f, squatDepth), lerp(138f, 182f, squatDepth))
    val torsoLen = 48f
    val torsoAngleDeg = lerp(2f, 18f, squatDepth)
    val torsoRad = torsoAngleDeg * PI.toFloat() / 180f

    val shoulder = Offset(
        x = hip.x + sin(torsoRad) * torsoLen,
        y = hip.y - cos(torsoRad) * torsoLen
    )
    val neckBase = Offset(
        x = shoulder.x + sin(torsoRad) * 8f + 1.5f,
        y = shoulder.y - cos(torsoRad) * 8f
    )

    val rackHand = Offset(shoulder.x + 22f, shoulder.y + 18f)
    val overheadHand = Offset(shoulder.x + 4f, shoulder.y - 52f)
    val arcClearX = sin(pressP * PI.toFloat()) * 8f
    val hand = Offset(
        x = lerp(rackHand.x, overheadHand.x, pressP) + arcClearX,
        y = lerp(rackHand.y, overheadHand.y, pressP)
    )

    // Far arm
    val farShoulder = shoulder + Offset(4f, -2f)
    val farHand = hand + Offset(4f, -2f)
    val farElbow = solveTwoBoneIk(farShoulder, farHand, 28f, 28f, bendDir = 1f)
    drawSculptedLimb(farShoulder, farElbow, r1 = 7.6f, r2 = 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawSculptedLimb(farElbow, farHand, r1 = 5.2f, r2 = 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawGrippingHand(farHand, isFar = true)

    // Far leg
    val farHip = hip + Offset(4f, -2f)
    val farAnkle = Offset(194f, floorY - 9.5f)
    val farKnee = solveTwoBoneIk(farHip, farAnkle, 48f, 46f, bendDir = -1f)
    drawSculptedLimb(farHip, farKnee, r1 = 11.8f, r2 = 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

    // Near leg
    val nearAnkle = Offset(188f, floorY - 8.5f)
    val nearKnee = solveTwoBoneIk(hip, nearAnkle, 48f, 46f, bendDir = -1f)
    drawSculptedLimb(hip, nearKnee, r1 = 13.0f, r2 = 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.56f), lerp(hip.y, nearKnee.y, 0.56f)), r1 = 14.0f, r2 = 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawMuscleActivationGlow(center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f) - 4f), rx = 15f, ry = 6.5f, angleDeg = lerp(68f, 8f, squatDepth), intensity = squatDepth * 0.85f, accent = accent)
    drawSculptedLimb(nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(nearAnkle, floorY, facingRight = true, accent = accent, isFar = false)

    // Head & Rigid Upright Torso
    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 8f, squatDepth))
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
    drawMuscleActivationGlow(center = Offset(shoulder.x + 2f, shoulder.y + 2f), rx = 8.5f, ry = 8f, angleDeg = 0f, intensity = pressP * 0.9f, accent = accent)

    if (isKettlebell) {
        drawKettlebell(handleCenter = hand, angleDeg = 180f, accent = accent)
    } else {
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
    }

    // Near arm
    val nearElbow = solveTwoBoneIk(shoulder, hand, 28f, 28f, bendDir = 1f)
    drawSculptedLimb(shoulder, nearElbow, r1 = 8.4f, r2 = 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
    drawSculptedLimb(shoulder, sleeveEnd, r1 = 9.4f, r2 = 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
    drawSculptedLimb(nearElbow, hand, r1 = 5.8f, r2 = 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawGrippingHand(hand, isFar = false)
}

object DumbbellFarmersWalkAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 130f))

        val phase = p * 2f * PI.toFloat()
        val stride = sin(phase)
        val nearLift = maxOf(0f, cos(phase)) * 6f
        val farLift = maxOf(0f, -cos(phase)) * 6f

        // Authentic walking gait vertical bounce: highest at mid-stance (stride=0), lowest at max stride!
        val hipBounce = abs(stride) * 4.5f
        val hip = Offset(176f, 138f + hipBounce)
        val shoulder = Offset(178f, 88f + hipBounce)
        val neckBase = Offset(180f, 78f + hipBounce)

        // Bounded 48+48=96px reach > max dist 90.5px -> ZERO leg overflow across all frames!
        val nearAnkle = Offset(176f + stride * 20f, floorY - 8.5f - nearLift)
        val farAnkle = Offset(176f - stride * 20f, floorY - 8.5f - farLift)
        val nearKnee = solveTwoBoneIk(hip, nearAnkle, 48f, 48f, bendDir = -1f)
        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farAnkle, 48f, 48f, bendDir = -1f)

        val hand = Offset(shoulder.x + 2f, shoulder.y + 56f)

        // Far arm carrying second heavy dumbbell
        val farShoulder = shoulder + Offset(5f, -2f)
        val farHand = hand + Offset(6f, -3f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawDumbbell(center = farHand, angleDeg = 0f, accent = accent.copy(alpha = 0.65f), scale = 0.9f)
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = if (farLift > 0.5f) 8f else 0f, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(nearAnkle, footAngleDeg = if (nearLift > 0.5f) 8f else 0f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(shoulder.x - 2f, shoulder.y - 4f), rx = 8f, ry = 6f, angleDeg = 0f, intensity = 0.65f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}
