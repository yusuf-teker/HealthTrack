package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.easeInOutSine
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPulleyWheel
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker

/**
 * Commercial Cable Glute Kickback (`cable_glute_kickback`).
 * Side-profile facing low pulley on right: ankle cuff kicks straight back (`p=0 -> 1`)
 * squeezing glutes while bracing frame with hands.
 */
object CableGluteKickbackAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 134f))

        drawCommercialWeightStack(
            leftX = 258f, topY = 28f, bottomY = floorY, width = 58f,
            totalPlates = 9, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val lowPulley = Offset(256f, 206f)

        val hip = Offset(164f, 134f)
        val shoulder = Offset(190f, 92f)
        val neckBase = Offset(194f, 83f)

        // Supporting standing leg
        val standKnee = Offset(168f, 182f)
        val standAnkle = Offset(166f, floorY - 8.5f)

        // Kicking working leg (sweeps backward to the left)
        val kickAnkle = Offset(lerp(164f, 92f, p), lerp(214f, 168f, p))
        val kickKnee = Offset(lerp(164f, 128f, p), lerp(176f, 152f, p))

        drawBraidedCable(listOf(lowPulley, kickAnkle))
        drawPulleyWheel(lowPulley, radius = 5.8f, accent = accent)

        // Supporting leg (far)
        drawSculptedLimb(hip + Offset(4f, -2f), standKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(standKnee, standAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(standAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Kicking leg (near)
        drawSculptedLimb(hip, kickKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, kickKnee.x, 0.56f), lerp(hip.y, kickKnee.y, 0.56f)), 14.0f, 11.4f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(kickKnee, kickAnkle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(kickAnkle, footAngleDeg = lerp(5f, 34f, p), accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 12f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(hip.x - 5f, hip.y - 2f), rx = 9.0f, ry = 10.0f, angleDeg = 10f, intensity = p, accent = accent)

        // Bracing arm holding cable tower frame
        val frameGrip = Offset(250f, 112f)
        val elbow = solveTwoBoneIk(shoulder, frameGrip, 34f, 34f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, frameGrip, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(frameGrip, isFar = false)
    }
}

/**
 * Commercial Cable Woodchop (`cable_woodchop`).
 * 3D-projected three-quarter view:
 *  - Starts rotated left, left shoulder raised reaching up-left toward high pulley, head looking up-left at the cable
 *  - Chops diagonally down-right across the trunk: cable-side shoulder visibly dips down & rotates forward,
 *    ribcage foreshortens in 3D, and head rotates & tilts down following the hands to the opposite hip
 */
object CableWoodchopAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 204f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

        drawCommercialWeightStack(
            leftX = 36f, topY = 26f, bottomY = floorY, width = 56f,
            totalPlates = 8, movingPlates = 4, liftPx = p * 26f, accent = accent
        )
        val highPulley = Offset(94f, 52f)
        val turn = easeInOutSine(p.coerceIn(0f, 1f))

        // 3D Ribcage projection: widest when facing front (turn = 0.5), foreshortened at 3/4 extremes
        val centerFactor = kotlin.math.sin(turn * kotlin.math.PI.toFloat()).coerceIn(0f, 1f)
        val shoulderHalfW = lerp(15f, 23f, centerFactor)
        val waistHalfW = lerp(13.5f, 16.5f, centerFactor)

        val shoulderCenterX = lerp(cx - 4f, cx + 10f, turn)
        val shoulderCenterY = lerp(92f, 102f, turn)
        val waistCenterX = lerp(cx - 2f, cx + 4f, turn)
        val hipY = 156f

        // Shoulder dip: cable-side (left) shoulder starts high reaching to pulley, then dips down into the chop
        val leftShoulder = Offset(shoulderCenterX - shoulderHalfW, shoulderCenterY + lerp(-6f, 8f, turn))
        val rightShoulder = Offset(shoulderCenterX + shoulderHalfW, shoulderCenterY + lerp(4f, -2f, turn))

        // Diagonal chop handle path within natural 2-bone arm reach
        val handleCenter = Offset(
            x = lerp(154f, 232f, turn),
            y = lerp(68f, 148f, turn)
        )
        val farHand = Offset(handleCenter.x - 4f, handleCenter.y - 4f)
        val nearHand = Offset(handleCenter.x + 4f, handleCenter.y + 4f)
        drawBraidedCable(listOf(highPulley, farHand))
        drawPulleyWheel(highPulley, radius = 5.8f, accent = accent)

        // Athletic semi-squat stance; knees pivot subtly with the hip/trunk rotation
        val leftHip = Offset(waistCenterX - 10f, hipY + 8f)
        val rightHip = Offset(waistCenterX + 10f, hipY + 8f)
        val leftKnee = Offset(lerp(cx - 22f, cx - 14f, turn), 192f)
        val rightKnee = Offset(lerp(cx + 16f, cx + 24f, turn), 192f)
        val leftAnkle = Offset(cx - 24f, floorY - 10f)
        val rightAnkle = Offset(cx + 26f, floorY - 10f)

        // Draw legs (rear/far shading shifts subtly with turn)
        drawSculptedLimb(rightHip, rightKnee, 12.0f, 8.6f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(rightKnee, rightAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(rightAnkle.x, floorY, accent)

        drawSculptedLimb(leftHip, leftKnee, 12.0f, 8.6f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(leftKnee, leftAnkle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawFrontTrainingSneaker(leftAnkle.x, floorY, accent)

        // 3D Torso matching dipping shoulders & rotating waist
        val leftTop = Offset(leftShoulder.x, leftShoulder.y - 3f)
        val rightTop = Offset(rightShoulder.x, rightShoulder.y - 3f)
        val leftWaist = Offset(waistCenterX - waistHalfW, hipY)
        val rightWaist = Offset(waistCenterX + waistHalfW, hipY)
        val torsoPath = Path().apply {
            moveTo(leftTop.x, leftTop.y)
            cubicTo(leftTop.x + 1f, lerp(leftTop.y, leftWaist.y, 0.45f), leftWaist.x - 2f, lerp(leftTop.y, leftWaist.y, 0.75f), leftWaist.x, leftWaist.y)
            lineTo(rightWaist.x, rightWaist.y)
            cubicTo(rightWaist.x + 2f, lerp(rightTop.y, rightWaist.y, 0.75f), rightTop.x - 1f, lerp(rightTop.y, rightWaist.y, 0.45f), rightTop.x, rightTop.y)
            quadraticTo(shoulderCenterX, (leftTop.y + rightTop.y) * 0.5f - 6f, leftTop.x, leftTop.y)
            close()
        }
        drawPath(
            path = torsoPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    GymStudioPalette.ApparelDark,
                    GymStudioPalette.ApparelLight,
                    GymStudioPalette.ApparelMid,
                    GymStudioPalette.ApparelDark
                ),
                startX = leftTop.x,
                endX = rightTop.x
            )
        )
        // Rotating center chest/seam line to emphasize 3D trunk twist
        val seamOffset = lerp(-6f, 7f, turn)
        drawLine(
            color = accent.copy(alpha = 0.40f),
            start = Offset(shoulderCenterX + seamOffset, (leftTop.y + rightTop.y) * 0.5f + 6f),
            end = Offset(waistCenterX + seamOffset * 0.5f, hipY - 5f),
            strokeWidth = 1.3f
        )
        drawOval(
            color = GymStudioPalette.SkinMid,
            topLeft = Offset(shoulderCenterX - 6f, (leftTop.y + rightTop.y) * 0.5f - 5f),
            size = Size(12f, 6f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(GymStudioPalette.ShortsLight, GymStudioPalette.ShortsDark),
                startY = hipY - 3f,
                endY = hipY + 18f
            ),
            topLeft = Offset(waistCenterX - waistHalfW - 2f, hipY - 3f),
            size = Size((waistHalfW + 2f) * 2f, 20f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Oblique activation glow on working side
        drawMuscleActivationGlow(
            center = Offset(lerp(cx + 8f, cx - 4f, turn), 134f),
            rx = 7.5f,
            ry = 13f,
            angleDeg = lerp(-8f, 14f, turn),
            intensity = p,
            accent = accent
        )

        // 3D Head: starts looking up-left at the cable pulley (yaw = -0.85, pitch = -4f),
        // rotates through center, and finishes looking down-right at the hands/hip (yaw = +0.85, pitch = +6f)
        val neckBase = Offset(shoulderCenterX, (leftTop.y + rightTop.y) * 0.5f - 3f)
        val yaw = lerp(-0.85f, 0.85f, turn)
        val pitchY = lerp(-4.0f, 6.0f, turn)
        val headTilt = lerp(-6f, 16f, turn)

        rotate(degrees = headTilt, pivot = neckBase) {
            // Neck
            drawOval(
                color = GymStudioPalette.SkinShadow,
                topLeft = Offset(neckBase.x - 5.2f, neckBase.y - 13f),
                size = Size(10.4f, 14f)
            )
            // Ear on opposite side of turn
            val earX = neckBase.x - yaw * 9.5f
            drawOval(
                color = GymStudioPalette.SkinMid,
                topLeft = Offset(earX - 2.0f, neckBase.y - 27f + pitchY * 0.3f),
                size = Size(4.0f, 6.5f)
            )
            // Sculpted skull & jaw
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(GymStudioPalette.SkinLight, GymStudioPalette.SkinMid, GymStudioPalette.SkinShadow),
                    center = Offset(neckBase.x + yaw * 3f, neckBase.y - 28f + pitchY * 0.4f),
                    radius = 16f
                ),
                topLeft = Offset(neckBase.x - 10.2f, neckBase.y - 40f),
                size = Size(20.4f, 26.5f)
            )
            // Athletic short hair cap
            val hairPath = Path().apply {
                moveTo(neckBase.x - 10.5f, neckBase.y - 28f)
                cubicTo(
                    neckBase.x - 10.8f, neckBase.y - 40.5f,
                    neckBase.x + 10.8f, neckBase.y - 40.5f,
                    neckBase.x + 10.5f, neckBase.y - 28f
                )
                quadraticTo(
                    neckBase.x - yaw * 2f, neckBase.y - 34f + pitchY * 0.35f,
                    neckBase.x - 10.5f, neckBase.y - 28f
                )
                close()
            }
            drawPath(path = hairPath, color = GymStudioPalette.HairDark)

            // Brow & nose bridge shifting with 3D yaw & pitch
            val browCenterX = neckBase.x + yaw * 6.5f
            val browY = neckBase.y - 29f + pitchY
            drawLine(
                color = GymStudioPalette.SkinShadow,
                start = Offset(browCenterX - 3.2f, browY),
                end = Offset(browCenterX + 3.2f, browY + yaw * 1.2f),
                strokeWidth = 1.6f
            )
            drawLine(
                color = GymStudioPalette.SkinShadow.copy(alpha = 0.8f),
                start = Offset(browCenterX + yaw * 1.2f, browY + 1f),
                end = Offset(browCenterX + yaw * 2.8f, browY + 5.5f),
                strokeWidth = 1.4f
            )
        }

        // True 2-bone IK arms (constant 32f + 32f bone lengths, natural downward elbow bend)
        val leftElbow = solveTwoBoneIk(leftShoulder, farHand, 32f, 32f, bendDir = if (farHand.x < leftShoulder.x) -1f else 1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, nearHand, 32f, 32f, bendDir = -1f)

        // Draw far arm first based on rotation
        if (turn < 0.5f) {
            // Left arm is closer to pulley (far), right arm crosses in front
            drawSculptedLimb(leftShoulder, leftElbow, 7.6f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
            drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.38f), lerp(leftShoulder.y, leftElbow.y, 0.38f)), 8.8f, 7.4f, lightColor = GymStudioPalette.ApparelDark, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
            drawSculptedLimb(leftElbow, farHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

            drawSculptedLimb(rightShoulder, rightElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
            drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.38f), lerp(rightShoulder.y, rightElbow.y, 0.38f)), 9.2f, 7.6f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
            drawSculptedLimb(rightElbow, nearHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        } else {
            // Right arm is behind on the finish side, left arm sweeps in front
            drawSculptedLimb(rightShoulder, rightElbow, 7.6f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
            drawSculptedLimb(rightShoulder, Offset(lerp(rightShoulder.x, rightElbow.x, 0.38f), lerp(rightShoulder.y, rightElbow.y, 0.38f)), 8.8f, 7.4f, lightColor = GymStudioPalette.ApparelDark, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
            drawSculptedLimb(rightElbow, nearHand, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

            drawSculptedLimb(leftShoulder, leftElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
            drawSculptedLimb(leftShoulder, Offset(lerp(leftShoulder.x, leftElbow.x, 0.38f), lerp(leftShoulder.y, leftElbow.y, 0.38f)), 9.2f, 7.6f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
            drawSculptedLimb(leftElbow, farHand, 5.6f, 4.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        }

        drawErgonomicHandle(handleCenter, gripLength = 15f, angleDeg = -42f, accent = accent)
        drawGrippingHand(farHand, isFar = turn < 0.5f)
        drawGrippingHand(nearHand, isFar = turn >= 0.5f)
    }
}
