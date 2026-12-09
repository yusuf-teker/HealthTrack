package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.easeInOutSine
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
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

    val shoulder = Offset(lerp(178f, 184f, p), lerp(82f, 130f, p))
    val hip = Offset(lerp(172f, 144f, p), lerp(134f, 178f, p))
    val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)
    val ankle = Offset(190f, floorY - 9f)
    val knee = solveTwoBoneIk(hip, ankle, 50f, 48f, bendDir = -1f)

    drawSculptedLimb(hip, knee, 13.4f, 9.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.4f, 11.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f), lerp(hip.y, knee.y, 0.55f) - 4f), rx = 16f, ry = 6.5f, angleDeg = lerp(65f, 12f, p), intensity = 0.25f + p * 0.72f, accent = accent)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 12f, p))
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

    val hand = if (isBarbell) shoulder + Offset(-2f, -4f) else shoulder + Offset(22f, 14f)
    val elbow = solveTwoBoneIk(shoulder, hand, 24f, 24f, bendDir = 1f)
    drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    if (isBarbell) {
        drawWeightPlateDisc(center = hand, radius = 19f, accent = accent)
    } else {
        drawDumbbell(center = hand, angleDeg = 90f, accent = accent, scale = 0.9f)
    }
    drawGrippingHand(hand, isFar = false)
}

object SumoDumbbellSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 134f))

        val dropY = lerp(0f, 44f, p)
        val shoulderY = 92f + dropY
        val hipY = 150f + dropY
        val leftKnee = Offset(cx - lerp(26f, 42f, p), 186f + dropY * 0.35f)
        val rightKnee = Offset(cx + lerp(26f, 42f, p), 186f + dropY * 0.35f)
        val leftAnkle = Offset(cx - 38f, floorY - 10f)
        val rightAnkle = Offset(cx + 38f, floorY - 10f)

        drawSculptedLimb(Offset(cx - 12f, hipY + 8f), leftKnee, 12.2f, 8.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 12f, hipY + 8f), rightKnee, 12.2f, 8.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.4f, 5.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.4f, 5.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)
        drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 20f, hipY + 12f), rx = 9f, ry = 12f, angleDeg = 20f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 20f, hipY + 12f), rx = 9f, ry = 12f, angleDeg = -20f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val hand = Offset(cx, hipY + 28f)
        drawSculptedLimb(Offset(cx - 22f, shoulderY + 3f), hand, 6.8f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(Offset(cx + 22f, shoulderY + 3f), hand, 6.8f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 90f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object BarbellDeadliftAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        val hip = Offset(lerp(136f, 174f, p), lerp(152f, 132f, p))
        val shoulder = Offset(lerp(188f, 178f, p), lerp(112f, 84f, p))
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)
        val ankle = Offset(188f, floorY - 9f)
        val knee = solveTwoBoneIk(hip, ankle, 48f, 46f, bendDir = -1f)

        drawSculptedLimb(hip, knee, 13.2f, 9.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 14.2f, 11.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(28f, 0f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.35f) - 4f, lerp(hip.y, shoulder.y, 0.35f)), rx = 9f, ry = 13f, angleDeg = lerp(42f, 0f, p), intensity = p, accent = accent)

        val hand = Offset(lerp(194f, 184f, p), lerp(212f, 144f, p))
        drawSculptedLimb(shoulder, hand, 7.2f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 21f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object RomanianDeadliftDbAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        val hip = Offset(lerp(172f, 146f, p), lerp(134f, 140f, p))
        val torsoLen = 52f
        val torsoAngleDeg = lerp(4f, 64f, p)
        val torsoRad = torsoAngleDeg * PI.toFloat() / 180f
        val shoulder = Offset(
            x = hip.x + sin(torsoRad) * torsoLen,
            y = hip.y - cos(torsoRad) * torsoLen
        )
        val neckBase = Offset(
            x = shoulder.x + sin(torsoRad) * 9f + 1f,
            y = shoulder.y - cos(torsoRad) * 9f
        )
        val knee = Offset(lerp(176f, 168f, p), 182f)
        val ankle = Offset(174f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f) - 6f, lerp(hip.y, knee.y, 0.55f)), rx = 6.5f, ry = 15f, angleDeg = lerp(0f, 18f, p), intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 52f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val hand = Offset(shoulder.x - 2f, shoulder.y + 52f)
        drawSculptedLimb(shoulder, hand, 7.2f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object BarbellHipThrustAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 112f, backrestAngleDeg = 0f)
        drawExerciseMat(floorY = floorY, leftX = 154f, rightX = 286f, accent = accent)

        val shoulder = Offset(128f, 162f)
        val neckBase = Offset(shoulder.x - 6f, shoulder.y - 6f)
        val hip = Offset(172f, lerp(212f, 166f, p))
        val knee = Offset(222f, 168f)
        val ankle = Offset(226f, floorY - 8.5f)

        // Far leg behind near leg
        val farKnee = knee + Offset(4f, -3f)
        val farAnkle = ankle + Offset(4f, -1f)
        drawSculptedLimb(hip + Offset(3f, -2f), farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.0f, 11.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(-42f, -64f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(hip.x, hip.y + 4f), rx = 10f, ry = 9f, angleDeg = 0f, intensity = p, accent = accent)

        drawWeightPlateDisc(center = hip, radius = 20f, accent = accent)
        val elbow = solveTwoBoneIk(shoulder, hip, 26f, 24f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 7.8f, 5.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hip, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hip, isFar = false)
    }
}

object BulgarianSplitSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 144f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 96f, backrestAngleDeg = 0f)

        val dropY = lerp(0f, 38f, p)
        val hip = Offset(166f, 134f + dropY)
        val shoulder = Offset(172f, 84f + dropY)
        val neckBase = Offset(174f, 74f + dropY)

        val frontAnkle = Offset(214f, floorY - 8.5f)
        val frontKnee = solveTwoBoneIk(hip, frontAnkle, 48f, 46f, bendDir = -1f)
        val rearAnkle = Offset(112f, 168f)
        val rearKnee = solveTwoBoneIk(hip, rearAnkle, 46f, 44f, bendDir = -1f)

        // Rear elevated leg
        drawSculptedLimb(hip, rearKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(rearKnee, rearAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(rearAnkle, footAngleDeg = 40f, accent = accent, isFar = true)

        // Front working leg
        drawSculptedLimb(hip, frontKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, frontKnee.x, 0.56f), lerp(hip.y, frontKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, frontKnee.x, 0.55f), lerp(hip.y, frontKnee.y, 0.55f) - 4f), rx = 15f, ry = 6.5f, angleDeg = 20f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(frontKnee, frontAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(frontAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 4f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val hand = Offset(shoulder.x + 4f, shoulder.y + 56f)
        drawSculptedLimb(shoulder, hand, 7.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object DumbbellWalkingLungeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        val dropY = lerp(0f, 38f, p)
        val hip = Offset(172f, 134f + dropY)
        val shoulder = Offset(176f, 84f + dropY)
        val neckBase = Offset(178f, 74f + dropY)

        val frontAnkle = Offset(lerp(182f, 224f, p), floorY - 8.5f)
        val rearAnkle = Offset(lerp(174f, 124f, p), floorY - 8.5f)
        val frontKnee = solveTwoBoneIk(hip, frontAnkle, 48f, 46f, bendDir = -1f)
        val rearKnee = solveTwoBoneIk(hip, rearAnkle, 48f, 46f, bendDir = -1f)

        drawSculptedLimb(hip, rearKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(rearKnee, rearAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(rearAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        drawSculptedLimb(hip, frontKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, frontKnee.x, 0.56f), lerp(hip.y, frontKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, frontKnee.x, 0.55f), lerp(hip.y, frontKnee.y, 0.55f) - 4f), rx = 15f, ry = 6.5f, angleDeg = 20f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(frontKnee, frontAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(frontAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val hand = Offset(shoulder.x + 2f, shoulder.y + 56f)
        drawSculptedLimb(shoulder, hand, 7.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object DumbbellStepUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 134f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 212f, backrestAngleDeg = 0f)

        val liftY = lerp(0f, -44f, p)
        val hip = Offset(lerp(168f, 204f, p), 134f + liftY)
        val shoulder = Offset(hip.x + 4f, hip.y - 48f)
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)

        val leadAnkle = Offset(208f, 166f)
        val leadKnee = solveTwoBoneIk(hip, leadAnkle, 46f, 44f, bendDir = -1f)
        val trailAnkle = Offset(lerp(158f, 198f, p), lerp(floorY - 8.5f, 174f, p))
        val trailKnee = solveTwoBoneIk(hip, trailAnkle, 46f, 44f, bendDir = -1f)

        drawSculptedLimb(hip, trailKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(trailKnee, trailAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

        drawSculptedLimb(hip, leadKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, leadKnee.x, 0.56f), lerp(hip.y, leadKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, leadKnee.x, 0.55f), lerp(hip.y, leadKnee.y, 0.55f) - 4f), rx = 14f, ry = 6.5f, angleDeg = 20f, intensity = p, accent = accent)
        drawSculptedLimb(leadKnee, leadAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(leadAnkle, footAngleDeg = 0f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 2f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val hand = Offset(shoulder.x + 2f, shoulder.y + 54f)
        drawSculptedLimb(shoulder, hand, 7.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object KettlebellSwingAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        val hip = Offset(lerp(144f, 174f, p), lerp(140f, 134f, p))
        val shoulder = Offset(lerp(188f, 176f, p), lerp(104f, 84f, p))
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)
        val knee = Offset(lerp(168f, 176f, p), 182f)
        val ankle = Offset(174f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(hip.x - 4f, hip.y), rx = 9f, ry = 10f, angleDeg = 0f, intensity = p, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(24f, 0f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val hand = Offset(lerp(154f, 232f, p), lerp(164f, 94f, p))
        drawSculptedLimb(shoulder, hand, 7.2f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawKettlebell(handleCenter = hand, angleDeg = lerp(28f, -68f, p), accent = accent)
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

    // Authentic 2-phase Thruster timing:
    // 1) p = 0.00 -> 0.54: Explosive leg & hip drive from deep goblet squat to tall standing (weight stays racked at chest)
    // 2) p = 0.42 -> 1.00: Momentum transfers seamlessly into a straight overhead press lockout (biceps aligned with ears)
    val driveP = easeInOutSine((p / 0.54f).coerceIn(0f, 1f))
    val squatDepth = 1f - driveP
    val pressP = easeInOutSine(((p - 0.42f) / 0.58f).coerceIn(0f, 1f))

    val hip = Offset(lerp(180f, 148f, squatDepth), lerp(146f, 186f, squatDepth))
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

    // Far arm (behind torso) gripping the far side of the kettlebell / dumbbell
    val farShoulder = shoulder + Offset(4f, -2f)
    val farHand = hand + Offset(4f, -2f)
    val farElbow = solveTwoBoneIk(farShoulder, farHand, 27f, 27f, bendDir = 1f)
    drawSculptedLimb(
        farShoulder, farElbow, r1 = 7.6f, r2 = 5.4f,
        lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
    )
    drawSculptedLimb(
        farElbow, farHand, r1 = 5.2f, r2 = 4.0f,
        lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
    )
    drawGrippingHand(farHand, isFar = true)

    // Far leg (behind near leg)
    val farHip = hip + Offset(4f, -2f)
    val farAnkle = Offset(194f, floorY - 9.5f)
    val farKnee = solveTwoBoneIk(farHip, farAnkle, 47f, 45f, bendDir = -1f)
    drawSculptedLimb(
        farHip, farKnee, r1 = 11.8f, r2 = 8.2f,
        lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17)
    )
    drawSculptedLimb(
        farKnee, farAnkle, r1 = 7.8f, r2 = 4.8f,
        lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427)
    )
    drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

    // Near leg
    val nearAnkle = Offset(188f, floorY - 8.5f)
    val nearKnee = solveTwoBoneIk(hip, nearAnkle, 47f, 45f, bendDir = -1f)
    drawSculptedLimb(
        hip, nearKnee, r1 = 13.0f, r2 = 8.8f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawSculptedLimb(
        hip, Offset(lerp(hip.x, nearKnee.x, 0.56f), lerp(hip.y, nearKnee.y, 0.56f)), r1 = 14.0f, r2 = 11.2f,
        lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark
    )
    drawMuscleActivationGlow(
        center = Offset(lerp(hip.x, nearKnee.x, 0.55f), lerp(hip.y, nearKnee.y, 0.55f) - 4f),
        rx = 15f, ry = 6.5f, angleDeg = lerp(68f, 8f, squatDepth), intensity = squatDepth * 0.85f, accent = accent
    )
    drawSculptedLimb(
        nearKnee, nearAnkle, r1 = 8.4f, r2 = 5.0f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawTrainingSneaker(nearAnkle, floorY, facingRight = true, accent = accent, isFar = false)

    // Head & Rigid Upright Torso
    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(2f, 8f, squatDepth))
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
    drawMuscleActivationGlow(
        center = Offset(shoulder.x + 2f, shoulder.y + 2f),
        rx = 8.5f, ry = 8f, angleDeg = 0f, intensity = pressP * 0.9f, accent = accent
    )

    // Kettlebell (cradled bell-up so it sits cleanly at chest height in goblet squat and clears head overhead) or Dumbbell
    if (isKettlebell) {
        drawKettlebell(handleCenter = hand, angleDeg = 180f, accent = accent)
    } else {
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
    }

    // Near arm with short sleeve cap
    val nearElbow = solveTwoBoneIk(shoulder, hand, 27f, 27f, bendDir = 1f)
    drawSculptedLimb(
        shoulder, nearElbow, r1 = 8.4f, r2 = 6.0f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    val sleeveEnd = Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f))
    drawSculptedLimb(
        shoulder, sleeveEnd, r1 = 9.4f, r2 = 8.0f,
        lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark
    )
    drawSculptedLimb(
        nearElbow, hand, r1 = 5.8f, r2 = 4.4f,
        lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow
    )
    drawGrippingHand(hand, isFar = false)
}

object DumbbellFarmersWalkAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 130f))

        val stride = sin(p * 2f * PI.toFloat())
        val hip = Offset(176f, 134f - kotlin.math.abs(stride) * 2.5f)
        val shoulder = Offset(178f, 84f - kotlin.math.abs(stride) * 2.5f)
        val neckBase = Offset(180f, 74f - kotlin.math.abs(stride) * 2.5f)

        val nearAnkle = Offset(176f + stride * 20f, floorY - 8.5f)
        val farAnkle = Offset(176f - stride * 20f, floorY - 8.5f)
        val nearKnee = solveTwoBoneIk(hip, nearAnkle, 46f, 46f, bendDir = -1f)
        val farKnee = solveTwoBoneIk(hip + Offset(4f, -2f), farAnkle, 46f, 46f, bendDir = -1f)

        drawSculptedLimb(hip + Offset(4f, -2f), farKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        drawSculptedLimb(hip, nearKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, nearKnee.x, 0.58f), lerp(hip.y, nearKnee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(nearKnee, nearAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(nearAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(shoulder.x - 2f, shoulder.y - 4f), rx = 8f, ry = 6f, angleDeg = 0f, intensity = 0.65f, accent = accent)

        val hand = Offset(shoulder.x + 2f, shoulder.y + 56f)
        drawSculptedLimb(shoulder, hand, 7.2f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDumbbell(center = hand, angleDeg = 0f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}
