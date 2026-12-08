package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

object PlankAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 186f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val ankle = Offset(88f, floorY - 10f)
        val knee = Offset(132f, 206f)
        val hip = Offset(174f, 194f)
        val shoulder = Offset(224f, 190f)
        val neckBase = Offset(234f, 188f)
        val elbow = Offset(224f, floorY - 10f)
        val hand = Offset(246f, floorY - 8f)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 72f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 76f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(196f, 198f), rx = 16f, ry = 6.5f, angleDeg = 0f, intensity = 0.5f + breathFill * 0.4f, accent = accent)

        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

object SidePlankAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 184f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val ankle = Offset(88f, floorY - 10f)
        val knee = Offset(132f, 206f)
        val hip = Offset(174f, 186f)
        val shoulder = Offset(222f, 174f)
        val neckBase = Offset(232f, 170f)
        val elbow = Offset(222f, floorY - 10f)
        val hand = Offset(244f, floorY - 8f)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 72f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 68f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(196f, 188f), rx = 15f, ry = 6.5f, angleDeg = -10f, intensity = 0.55f + breathFill * 0.35f, accent = accent)

        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

object BicycleCrunchAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 182f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val hip = Offset(164f, 214f)
        val shoulder = Offset(120f, lerp(196f, 186f, p))
        val neckBase = Offset(112f, shoulder.y - 6f)

        val knee1 = Offset(lerp(184f, 224f, p), lerp(176f, 198f, p))
        val ankle1 = Offset(lerp(208f, 266f, p), lerp(182f, 194f, p))
        val knee2 = Offset(lerp(224f, 184f, p), lerp(198f, 176f, p))
        val ankle2 = Offset(lerp(266f, 208f, p), lerp(194f, 182f, p))

        drawSculptedLimb(hip, knee2, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee2, ankle2, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle2, footAngleDeg = -75f, accent = accent, isFar = true)

        drawSculptedLimb(hip, knee1, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(knee1, ankle1, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle1, footAngleDeg = -75f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = false, tiltDeg = -46f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(146f, 204f), rx = 12f, ry = 6.5f, angleDeg = -20f, intensity = 0.65f, accent = accent)

        val hand = Offset(neckBase.x - 4f, neckBase.y - 12f)
        val elbow = Offset(lerp(154f, 134f, p), lerp(178f, 184f, p))
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

object MountainClimbersAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 180f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val hip = Offset(168f, 174f)
        val shoulder = Offset(224f, 174f)
        val neckBase = Offset(234f, 170f)
        val hand = Offset(228f, floorY - 6f)

        val knee1 = Offset(lerp(132f, 198f, p), lerp(202f, 192f, p))
        val ankle1 = Offset(lerp(90f, 172f, p), lerp(floorY - 10f, 214f, p))
        val knee2 = Offset(lerp(198f, 132f, p), lerp(192f, 202f, p))
        val ankle2 = Offset(lerp(172f, 90f, p), lerp(214f, floorY - 10f, p))

        drawSculptedLimb(hip, knee2, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee2, ankle2, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle2, footAngleDeg = 72f, accent = accent, isFar = true)

        drawSculptedLimb(hip, knee1, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(knee1, ankle1, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle1, footAngleDeg = 72f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 68f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(196f, 182f), rx = 15f, ry = 6.5f, angleDeg = 0f, intensity = 0.65f, accent = accent)

        drawSculptedLimb(shoulder, hand, 7.2f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object RussianTwistAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 174f))
        drawExerciseMat(floorY = floorY, leftX = 64f, rightX = 296f, accent = accent)

        val shoulderY = 132f
        val hipY = 184f
        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 12f, 162f), rx = 6.5f, ry = 12f, angleDeg = 12f, intensity = 0.65f, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 12f, 162f), rx = 6.5f, ry = 12f, angleDeg = -12f, intensity = 0.65f, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f), tiltDeg = lerp(-12f, 12f, p))

        // Raised crossed legs
        drawFrontTrainingSneaker(cx - 12f, floorY - 18f, accent)
        drawFrontTrainingSneaker(cx + 12f, floorY - 18f, accent)

        val hand = Offset(lerp(cx - 38f, cx + 38f, p), 162f)
        val leftElbow = solveTwoBoneIk(Offset(cx - 22f, shoulderY + 4f), hand, 28f, 28f, bendDir = 1f)
        val rightElbow = solveTwoBoneIk(Offset(cx + 22f, shoulderY + 4f), hand, 28f, 28f, bendDir = -1f)
        drawSculptedLimb(Offset(cx - 22f, shoulderY + 4f), leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftElbow, hand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(Offset(cx + 22f, shoulderY + 4f), rightElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightElbow, hand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object DeadBugAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 184f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val hip = Offset(168f, 218f)
        val shoulder = Offset(118f, 216f)
        val neckBase = Offset(108f, 214f)

        val knee = Offset(lerp(172f, 214f, p), lerp(176f, 204f, p))
        val ankle = Offset(lerp(208f, 256f, p), lerp(178f, 206f, p))
        val hand = Offset(lerp(122f, 76f, p), lerp(172f, 206f, p))

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = -80f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = false, tiltDeg = -84f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(144f, 210f), rx = 14f, ry = 6.5f, angleDeg = 0f, intensity = 0.25f + p * 0.72f, accent = accent)

        drawSculptedLimb(shoulder, hand, 7.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object BurpeesAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val hip = Offset(168f, lerp(194f, 118f, p))
        val shoulder = Offset(lerp(224f, 174f, p), lerp(190f, 70f, p))
        val neckBase = Offset(shoulder.x + lerp(8f, 2f, p), shoulder.y - lerp(2f, 10f, p))
        val ankle = Offset(lerp(88f, 176f, p), lerp(floorY - 10f, floorY - 22f, p))
        val knee = solveTwoBoneIk(hip, ankle, 46f, 44f, bendDir = -1f)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = lerp(70f, -15f, p), accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(74f, 0f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.5f), lerp(hip.y, shoulder.y, 0.5f)), rx = 9f, ry = 12f, angleDeg = lerp(80f, 0f, p), intensity = p, accent = accent)

        val hand = Offset(lerp(228f, 176f, p), lerp(floorY - 6f, 24f, p))
        drawSculptedLimb(shoulder, hand, 7.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object JumpingJacksAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 128f))

        val jump = abs(sin(p * PI.toFloat()))
        val hopY = -jump * 14f
        val shoulderY = 92f + hopY
        val hipY = 152f + hopY
        val legSpread = lerp(12f, 34f, jump)

        val leftKnee = Offset(cx - legSpread * 0.7f, 192f + hopY)
        val rightKnee = Offset(cx + legSpread * 0.7f, 192f + hopY)
        val leftAnkle = Offset(cx - legSpread, floorY - 10f + hopY * 0.6f)
        val rightAnkle = Offset(cx + legSpread, floorY - 10f + hopY * 0.6f)

        drawSculptedLimb(Offset(cx - 11f, hipY + 8f), leftKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 11f, hipY + 8f), rightKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, floorY + hopY * 0.6f, accent)
        drawFrontTrainingSneaker(rightAnkle.x, floorY + hopY * 0.6f, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx, shoulderY + 26f), rx = 12f, ry = 16f, angleDeg = 0f, intensity = 0.4f + jump * 0.5f, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftHand = Offset(cx - lerp(28f, 36f, jump), lerp(152f, 36f, jump) + hopY)
        val rightHand = Offset(cx + lerp(28f, 36f, jump), lerp(152f, 36f, jump) + hopY)
        drawSculptedLimb(Offset(cx - 24f, shoulderY + 3f), leftHand, 7.2f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(Offset(cx + 24f, shoulderY + 3f), rightHand, 7.2f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}

object JumpRopeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 128f))

        val hop = abs(sin(p * PI.toFloat()))
        val hopY = -hop * 16f
        val shoulderY = 92f + hopY
        val hipY = 152f + hopY
        val leftKnee = Offset(cx - 12f, 192f + hopY)
        val rightKnee = Offset(cx + 12f, 192f + hopY)
        val leftAnkle = Offset(cx - 14f, floorY - 10f + hopY)
        val rightAnkle = Offset(cx + 14f, floorY - 10f + hopY)

        drawSculptedLimb(Offset(cx - 11f, hipY + 8f), leftKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 11f, hipY + 8f), rightKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, floorY + hopY, accent)
        drawFrontTrainingSneaker(rightAnkle.x, floorY + hopY, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 13f, 208f + hopY), rx = 5.5f, ry = 12f, angleDeg = 0f, intensity = 0.4f + hop * 0.5f, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 13f, 208f + hopY), rx = 5.5f, ry = 12f, angleDeg = 0f, intensity = 0.4f + hop * 0.5f, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftHand = Offset(cx - 42f, 134f + hopY)
        val rightHand = Offset(cx + 42f, 134f + hopY)
        val leftElbow = solveTwoBoneIk(Offset(cx - 24f, shoulderY + 3f), leftHand, 28f, 26f, bendDir = 1f)
        val rightElbow = solveTwoBoneIk(Offset(cx + 24f, shoulderY + 3f), rightHand, 28f, 26f, bendDir = -1f)
        drawSculptedLimb(Offset(cx - 24f, shoulderY + 3f), leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftElbow, leftHand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(Offset(cx + 24f, shoulderY + 3f), rightElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightElbow, rightHand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        // Spinning jump rope arc
        val arcY = lerp(floorY - 4f, 26f, sin(p * PI.toFloat()))
        val ropePath = Path().apply {
            moveTo(leftHand.x, leftHand.y)
            quadraticTo(cx, arcY, rightHand.x, rightHand.y)
        }
        drawPath(path = ropePath, color = accent.copy(alpha = 0.85f), style = Stroke(width = 2.2f, cap = StrokeCap.Round))
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}
