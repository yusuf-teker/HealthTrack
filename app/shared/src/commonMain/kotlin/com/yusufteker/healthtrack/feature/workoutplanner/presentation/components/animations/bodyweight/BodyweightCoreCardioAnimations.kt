package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.easeInOutSine
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFloorShadow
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
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawWeightPlateDisc
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object PlankAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 186f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        // Straight rigid forearm plank resting cleanly on mat top (y = 229.5)
        val ankle = Offset(86f, 210f)
        val plankRad = -0.12f
        val knee = arcPoint(ankle, 46f, plankRad)
        val hip = arcPoint(knee, 46f, plankRad)
        val shoulder = arcPoint(hip, 50f, plankRad)
        val neckBase = arcPoint(shoulder, 9f, plankRad)
        val elbow = Offset(shoulder.x, 223f)
        val hand = Offset(elbow.x + 28f, 225f)

        // Far leg & far forearm
        val farOffset = Offset(4f, -3f)
        drawSculptedLimb(hip + farOffset, knee + farOffset, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + farOffset, ankle + farOffset, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + farOffset, footAngleDeg = 56f, accent = accent, isFar = true)
        drawSculptedLimb(shoulder + farOffset, elbow + farOffset, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(elbow + farOffset, hand + farOffset, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(hand + farOffset, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 56f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 82f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.48f), lerp(hip.y, shoulder.y, 0.48f) + 6f), rx = 16f, ry = 6.5f, angleDeg = -7f, intensity = 0.5f + breathFill * 0.4f, accent = accent)

        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * True Side-Facing Side Plank (`side_plank`).
 * Front-facing diagonal torso suspended cleanly between stacked feet on the left and a single
 * supporting forearm on the right, with the top arm raised straight up toward the ceiling and
 * lateral obliques glowing.
 */
object SidePlankAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 168f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        // Subtle isometric hip pulse
        val pulse = sin(p * PI.toFloat()) * 4f
        val bottomAnkle = Offset(94f, 220f)
        val topAnkle = Offset(94f, 211f)
        val bodyAngleDeg = -22f
        val bodyRad = bodyAngleDeg * PI.toFloat() / 180f

        val bottomKnee = arcPoint(bottomAnkle, 44f, bodyRad)
        val bottomHip = arcPoint(bottomKnee, 44f, bodyRad) + Offset(0f, -pulse)
        val topKnee = arcPoint(topAnkle, 44f, bodyRad) + Offset(0f, -pulse * 0.5f)
        val topHip = bottomHip + Offset(-3f, -9f)

        val torsoCenterHip = Offset((bottomHip.x + topHip.x) * 0.5f, (bottomHip.y + topHip.y) * 0.5f)
        val shoulderCenter = arcPoint(torsoCenterHip, 50f, bodyRad)
        val bottomShoulder = shoulderCenter + Offset(4f, 10f)
        val topShoulder = shoulderCenter + Offset(-4f, -10f)

        // Supporting bottom forearm braced squarely on mat
        val supportElbow = Offset(bottomShoulder.x + 2f, 223f)
        val supportHand = Offset(supportElbow.x + 28f, 225f)
        drawSculptedLimb(bottomShoulder, supportElbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(supportElbow, supportHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(supportHand, isFar = false)

        // Stacked legs (bottom leg + top leg directly above)
        drawSculptedLimb(bottomHip, bottomKnee, 11.4f, 8.0f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(bottomKnee, bottomAnkle, 7.6f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(bottomAnkle, footAngleDeg = -18f, accent = accent, isFar = true, facingRight = false)

        drawSculptedLimb(topHip, topKnee, 12.2f, 8.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(topHip, Offset(lerp(topHip.x, topKnee.x, 0.56f), lerp(topHip.y, topKnee.y, 0.56f)), 13.2f, 10.6f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(topKnee, topAnkle, 8.0f, 4.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(topAnkle, footAngleDeg = -18f, accent = accent, isFar = false, facingRight = false)

        // Front-facing athletic torso & head rotated cleanly along the diagonal side-plank axis!
        withTransform({
            translate(torsoCenterHip.x, torsoCenterHip.y)
            rotate(degrees = 90f + bodyAngleDeg, pivot = Offset.Zero)
        }) {
            drawFrontAthleticTorso(
                cx = 0f,
                shoulderY = -50f,
                hipY = 0f,
                shoulderHalfW = 19.5f,
                waistHalfW = 13.5f,
                accent = accent
            )
            drawFrontHead(neckBase = Offset(0f, -54f), tiltDeg = 0f)
        }

        // Lateral Oblique Bio-Telemetry Glow along underside waist
        val obliqueMid = Offset(lerp(bottomHip.x, bottomShoulder.x, 0.45f), lerp(bottomHip.y, bottomShoulder.y, 0.45f) + 3f)
        drawMuscleActivationGlow(center = obliqueMid, rx = 16f, ry = 6.5f, angleDeg = bodyAngleDeg, intensity = 0.58f + breathFill * 0.35f, accent = accent)

        // Top arm extended straight vertically toward ceiling (iconic Side Plank silhouette!)
        val topElbow = Offset(topShoulder.x, topShoulder.y - 28f)
        val topHand = Offset(topShoulder.x, topShoulder.y - 54f)
        drawSculptedLimb(topShoulder, topElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(topShoulder, Offset(lerp(topShoulder.x, topElbow.x, 0.40f), lerp(topShoulder.y, topElbow.y, 0.40f)), 9.0f, 7.6f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(topShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(topElbow, topHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(topHand, isFar = false)
    }
}

object BicycleCrunchAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 182f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val hip = Offset(164f, 214f)
        val torsoRad = lerp(-2.64f, -2.50f, sin(p * PI.toFloat()))
        val shoulder = arcPoint(hip, 48f, torsoRad)
        val neckBase = arcPoint(shoulder, 9f, torsoRad)

        // Rigid alternating bicycle leg arcs (thigh=44px, shin=42px -> ZERO limb collapse!)
        val leg1ThighRad = lerp(-1.18f, -0.16f, p)
        val leg1ShinRad = lerp(0.10f, -0.14f, p)
        val knee1 = arcPoint(hip, 44f, leg1ThighRad)
        val ankle1 = arcPoint(knee1, 42f, leg1ShinRad)

        val leg2ThighRad = lerp(-0.16f, -1.18f, p)
        val leg2ShinRad = lerp(-0.14f, 0.10f, p)
        val farHip = hip + Offset(4f, -2f)
        val knee2 = arcPoint(farHip, 44f, leg2ThighRad)
        val ankle2 = arcPoint(knee2, 42f, leg2ShinRad)

        // Far arm twisting forward-inward opposite to near arm
        val farHand = arcPoint(neckBase, 14f, torsoRad - 0.18f)
        val farElbow = arcPoint(shoulder + Offset(4f, -2f), 24f, lerp(-1.35f, -0.35f, p))
        drawSculptedLimb(shoulder + Offset(4f, -2f), farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

        // Far leg
        drawSculptedLimb(farHip, knee2, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee2, ankle2, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle2, footAngleDeg = -75f, accent = accent, isFar = true)

        // Near leg with shorts
        drawSculptedLimb(hip, knee1, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee1.x, 0.56f), lerp(hip.y, knee1.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee1, ankle1, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle1, footAngleDeg = -75f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -46f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.45f), lerp(hip.y, shoulder.y, 0.45f) - 4f), rx = 12f, ry = 6.5f, angleDeg = -22f, intensity = 0.65f, accent = accent)

        // Near arm hands behind head, elbow driving toward tucked opposite knee
        val nearHand = arcPoint(neckBase, 14f, torsoRad + 0.12f)
        val nearElbow = solveTwoBoneIk(shoulder, nearHand, 24f, 23f, bendDir = -1f) + Offset(lerp(12f, -4f, p), 0f)
        drawSculptedLimb(shoulder, nearElbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(nearElbow, nearHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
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
        val hand = Offset(228f, 227f)

        // Far arm braced on mat
        val farShoulder = shoulder + Offset(4f, -3f)
        val farHand = hand + Offset(6f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Rigid alternating climber leg arcs (thigh=44px, shin=42px -> ZERO -49% thigh collapse!)
        val leg1ThighRad = lerp(2.66f, 0.88f, p)
        val leg1ShinRad = lerp(2.68f, 2.86f, p)
        val knee1 = arcPoint(hip, 44f, leg1ThighRad)
        val ankle1 = arcPoint(knee1, 42f, leg1ShinRad)

        val leg2ThighRad = lerp(0.88f, 2.66f, p)
        val leg2ShinRad = lerp(2.86f, 2.68f, p)
        val farHip = hip + Offset(4f, -2f)
        val knee2 = arcPoint(farHip, 44f, leg2ThighRad)
        val ankle2 = arcPoint(knee2, 42f, leg2ShinRad)

        // Far leg
        drawSculptedLimb(farHip, knee2, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee2, ankle2, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle2, footAngleDeg = 54f, accent = accent, isFar = true)

        // Near leg with shorts
        drawSculptedLimb(hip, knee1, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee1.x, 0.56f), lerp(hip.y, knee1.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee1, ankle1, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle1, footAngleDeg = 54f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 74f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(196f, 182f), rx = 15f, ry = 6.5f, angleDeg = 0f, intensity = 0.65f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object RussianTwistAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 174f))
        drawExerciseMat(floorY = floorY, leftX = 64f, rightX = 296f, accent = accent)

        val shoulderY = 136f
        val hipY = 192f
        val twistShift = lerp(-4f, 4f, p)

        // Seated pelvis anchor shadow on mat
        drawFloorShadow(cx, floorY - 6f, 28f, 3.8f, 0.42f)

        drawFrontAthleticTorso(cx = cx + twistShift * 0.4f, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 12f, 166f), rx = 6.5f, ry = 12f, angleDeg = 12f, intensity = 0.4f + (1f - p) * 0.55f, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 12f, 166f), rx = 6.5f, ry = 12f, angleDeg = -12f, intensity = 0.4f + p * 0.55f, accent = accent)
        drawFrontHead(neckBase = Offset(cx + twistShift * 0.5f, shoulderY - 5f), tiltDeg = lerp(-12f, 12f, p))

        // Complete V-sit legs: thighs + bent knees + shins + airborne shoes (zero disembodied sneakers!)
        val leftHip = Offset(cx - 11f, hipY + 4f)
        val rightHip = Offset(cx + 11f, hipY + 4f)
        val leftKnee = Offset(cx - 22f, 174f)
        val rightKnee = Offset(cx + 22f, 174f)
        val leftAnkle = Offset(cx - 10f, 206f)
        val rightAnkle = Offset(cx + 10f, 206f)

        drawSculptedLimb(leftHip, leftKnee, 12.2f, 8.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(rightHip, rightKnee, 12.2f, 8.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(leftAnkle, footAngleDeg = -65f, accent = accent, isFar = false, facingRight = false)
        drawRotatedTrainingSneaker(rightAnkle, footAngleDeg = -65f, accent = accent, isFar = false, facingRight = true)

        // Rotating hands holding weight plate side-to-side (bounded reach <= 60px < 64px)
        val leftShoulder = Offset(cx - 22f + twistShift * 0.5f, shoulderY + 4f)
        val rightShoulder = Offset(cx + 22f + twistShift * 0.5f, shoulderY + 4f)
        val hand = Offset(lerp(cx - 32f, cx + 32f, p), 164f + abs(p - 0.5f) * 8f)
        val leftElbow = solveTwoBoneIk(leftShoulder, hand, 32f, 32f, bendDir = 1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, hand, 32f, 32f, bendDir = -1f)

        drawSculptedLimb(leftShoulder, leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(leftShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(leftElbow, hand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, rightElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(rightShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(rightElbow, hand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawWeightPlateDisc(center = hand, radius = 11.5f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

object DeadBugAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 184f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val hip = Offset(168f, 217f)
        val shoulder = Offset(118f, 217f)
        val neckBase = Offset(108f, 216f)

        // Authentic contralateral Dead Bug: near arm & near leg extend while far arm & far leg hold tabletop (opposite phase!)
        val farHip = hip + Offset(4f, -2f)
        val farShoulder = shoulder + Offset(4f, -2f)

        val farThighRad = lerp(-0.14f, -1.52f, p)
        val farShinRad = lerp(-0.10f, 0.04f, p)
        val farKnee = arcPoint(farHip, 44f, farThighRad)
        val farAnkle = arcPoint(farKnee, 42f, farShinRad)

        val farArmRad = lerp(-PI.toFloat() + 0.16f, -PI.toFloat() * 0.5f, p)
        val farElbow = arcPoint(farShoulder, 28f, farArmRad)
        val farHand = arcPoint(farElbow, 26f, farArmRad)

        // Far contralateral limbs
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = -80f, accent = accent, isFar = true)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Near limbs (rigid circular arcs -> ZERO -25% arm collapse!)
        val nearThighRad = lerp(-1.52f, -0.14f, p)
        val nearShinRad = lerp(0.04f, -0.10f, p)
        val knee = arcPoint(hip, 44f, nearThighRad)
        val ankle = arcPoint(knee, 42f, nearShinRad)

        val nearArmRad = lerp(-PI.toFloat() * 0.5f, -PI.toFloat() + 0.16f, p)
        val elbow = arcPoint(shoulder, 28f, nearArmRad)
        val hand = arcPoint(elbow, 26f, nearArmRad)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = -80f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = -84f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(144f, 209f), rx = 14f, ry = 6.5f, angleDeg = 0f, intensity = 0.28f + p * 0.68f, accent = accent)

        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object BurpeesAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 146f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        // Smooth 2-stage continuous burpee:
        // Stage 1 (p=0.0..0.46): Plank -> Tucked Squat (feet snap forward toward hands, torso lifts)
        // Stage 2 (p=0.46..1.0): Tucked Squat -> Explosive Vertical Jump with overhead arm sweep
        val tuckP = easeInOutSine((p / 0.46f).coerceIn(0f, 1f))
        val jumpP = easeInOutSine(((p - 0.46f) / 0.54f).coerceIn(0f, 1f))

        val hip = Offset(
            x = lerp(164f, 168f, tuckP) + lerp(0f, 10f, jumpP),
            y = lerp(188f, 176f, tuckP) + lerp(0f, -54f, jumpP)
        )
        // Rigid 50px torso rotating smoothly from horizontal plank (-0.12 rad) -> squat (-0.95 rad) -> upright (-1.54 rad)
        val torsoRad = lerp(-0.12f, -0.95f, tuckP) + lerp(0f, -0.59f, jumpP)
        val shoulder = arcPoint(hip, 50f, torsoRad)
        val neckBase = arcPoint(shoulder, 9f, torsoRad)

        // Feet snap from plank toes (86, 210) -> planted squat (186, 222) -> airborne jump (180, 206)
        val ankle = Offset(
            x = lerp(88f, 184f, tuckP) + lerp(0f, -4f, jumpP),
            y = lerp(210f, 220f, tuckP) + lerp(0f, -16f, jumpP)
        )
        val knee = solveTwoBoneIk(hip, ankle, 46f, 46f, bendDir = -1f)
        val footDeg = lerp(56f, 4f, tuckP) + lerp(0f, 22f, jumpP)

        // Arms: planted on mat during plank/tuck -> rigid circular overhead sweep during jump (ZERO 4px stump!)
        val armAngleRad = lerp(1.52f, -1.52f, jumpP)
        val hand = if (jumpP <= 0.02f) {
            Offset(lerp(214f, 206f, tuckP), 228f)
        } else {
            arcPoint(shoulder, 54f, armAngleRad)
        }

        // Far arm
        val farShoulder = shoulder + Offset(4f, -2f)
        val farHand = hand + Offset(5f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        val farHip = hip + Offset(4f, -2f)
        val farAnkle = ankle + Offset(5f, -2f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 46f, 46f, bendDir = -1f)
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(farAnkle, footAngleDeg = footDeg, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = footDeg, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 88f + torsoRad * 180f / PI.toFloat())
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.5f), lerp(hip.y, shoulder.y, 0.5f)), rx = 9f, ry = 12f, angleDeg = 90f + torsoRad * 180f / PI.toFloat(), intensity = 0.3f + jumpP * 0.7f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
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
        val hipY = 150f + hopY
        val legSpread = lerp(12f, 34f, jump)

        // Floor shadow stays anchored strictly on studio floor (softens slightly during air phase)
        drawFloorShadow(cx, floorY, lerp(24f, 38f, jump), 3.6f, lerp(0.50f, 0.24f, jump))

        val leftKnee = Offset(cx - legSpread * 0.65f, 190f + hopY)
        val rightKnee = Offset(cx + legSpread * 0.65f, 190f + hopY)
        val leftAnkle = Offset(cx - legSpread, floorY - 10f + hopY)
        val rightAnkle = Offset(cx + legSpread, floorY - 10f + hopY)

        drawSculptedLimb(Offset(cx - 11f, hipY + 8f), leftKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 11f, hipY + 8f), rightKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, leftAnkle.y + 10f, accent)
        drawFrontTrainingSneaker(rightAnkle.x, rightAnkle.y + 10f, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx, shoulderY + 26f), rx = 12f, ry = 16f, angleDeg = 0f, intensity = 0.4f + jump * 0.5f, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        // True circular overhead jumping-jack arm arcs (`arcPoint`, ZERO 8px arm nub collapse!)
        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val leftAngleRad = lerp(96f, 254f, jump) * PI.toFloat() / 180f
        val rightAngleRad = lerp(84f, -74f, jump) * PI.toFloat() / 180f
        val leftHand = arcPoint(leftShoulder, 56f, leftAngleRad)
        val rightHand = arcPoint(rightShoulder, 56f, rightAngleRad)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 30f, 29f, bendDir = 1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 30f, 29f, bendDir = -1f)

        drawSculptedLimb(leftShoulder, leftElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(leftShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(leftElbow, leftHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        drawSculptedLimb(rightShoulder, rightElbow, 8.2f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(rightShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(rightElbow, rightHand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}

object JumpRopeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 128f))

        // Synchronized hop & 360° rope revolution:
        // p = 0.0 / 1.0: Landed on floor, rope arcs HIGH OVER head (midY = 16f, well above headTop = 48f!)
        // p = 0.5: Peak jump (feet lifted 18px), rope whips cleanly UNDER shoes (midY = floorY - 2f = 234f!)
        val hop = abs(sin(p * PI.toFloat()))
        val hopY = -hop * 18f
        val shoulderY = 92f + hopY
        val hipY = 150f + hopY
        val leftKnee = Offset(cx - 12f, 190f + hopY)
        val rightKnee = Offset(cx + 12f, 190f + hopY)
        val leftAnkle = Offset(cx - 14f, floorY - 10f + hopY)
        val rightAnkle = Offset(cx + 14f, floorY - 10f + hopY)

        val leftHand = Offset(cx - 42f, 134f + hopY)
        val rightHand = Offset(cx + 42f, 134f + hopY)

        // Exact Bezier midpoint formula: B(0.5) = 0.5*handY + 0.5*controlY => controlY = 2*desiredMidY - handY
        val ropePhase = (1f - cos(p * 2f * PI.toFloat())) * 0.5f // 0 = high overhead, 1 = under feet
        val desiredMidY = lerp(16f, floorY - 2f, ropePhase)
        val controlY = 2f * desiredMidY - leftHand.y
        val ropePath = Path().apply {
            moveTo(leftHand.x, leftHand.y)
            quadraticTo(cx, controlY, rightHand.x, rightHand.y)
        }
        val ropeBehindBody = p > 0.5f

        if (ropeBehindBody) {
            drawPath(path = ropePath, color = accent.copy(alpha = 0.65f), style = Stroke(width = 2.2f, cap = StrokeCap.Round))
        }

        // Ground-anchored contact shadow
        drawFloorShadow(cx, floorY, 22f, 3.4f, lerp(0.52f, 0.22f, hop))

        drawSculptedLimb(Offset(cx - 11f, hipY + 8f), leftKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 11f, hipY + 8f), rightKnee, 11.5f, 8.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, leftAnkle.y + 10f, accent)
        drawFrontTrainingSneaker(rightAnkle.x, rightAnkle.y + 10f, accent)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 13f, 206f + hopY), rx = 5.5f, ry = 12f, angleDeg = 0f, intensity = 0.4f + hop * 0.5f, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 13f, 206f + hopY), rx = 5.5f, ry = 12f, angleDeg = 0f, intensity = 0.4f + hop * 0.5f, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 28f, 26f, bendDir = 1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 28f, 26f, bendDir = -1f)
        drawSculptedLimb(leftShoulder, leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(leftShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(leftElbow, leftHand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, rightElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawDeltoidCap(rightShoulder, radius = 8.0f, isClothed = true)
        drawSculptedLimb(rightElbow, rightHand, 5.6f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

        if (!ropeBehindBody) {
            drawPath(path = ropePath, color = accent.copy(alpha = 0.90f), style = Stroke(width = 2.4f, cap = StrokeCap.Round))
        }
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}
