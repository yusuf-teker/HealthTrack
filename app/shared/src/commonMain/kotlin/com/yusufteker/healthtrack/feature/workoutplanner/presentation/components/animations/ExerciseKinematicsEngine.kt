package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Reusable 2D biomechanics & commercial dark-studio rendering primitives for HealthTrack's
 * 60fps Compose Canvas exercise animations.
 *
 * All coordinates operate in a clean logical stage of [STAGE_W] x [STAGE_H] (360 x 260),
 * uniformly scaled and centered inside any Compose viewport (104dp list card or 250dp detail hero)
 * with reserved clearance at the bottom so the phase badge overlay never overlaps the machine feet.
 */
internal object KinematicsEngine {
    const val STAGE_W = 360f
    const val STAGE_H = 260f

    fun easeInOutSine(t: Float): Float {
        val c = t.coerceIn(0f, 1f)
        return (-(cos(PI * c) - 1.0) / 2.0).toFloat()
    }

    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
        Offset(lerp(a.x, b.x, t), lerp(a.y, b.y, t))

    /**
     * Returns a point at exact distance [radius] from [pivot] at [angleRad] (0 = right, +PI/2 = down).
     * Guarantees rigid bone-length conservation (zero collapsing limbs mid-rep).
     */
    fun arcPoint(pivot: Offset, radius: Float, angleRad: Float): Offset =
        Offset(
            x = pivot.x + cos(angleRad) * radius,
            y = pivot.y + sin(angleRad) * radius
        )

    /**
     * Clamps [target] within the valid 2-bone IK reach annulus `[minReach, maxReach]` around [origin].
     */
    fun clampReach(
        origin: Offset,
        target: Offset,
        maxReach: Float,
        minReach: Float = 2f
    ): Offset {
        val dx = target.x - origin.x
        val dy = target.y - origin.y
        val dist = hypot(dx, dy).coerceAtLeast(0.001f)
        val clamped = dist.coerceIn(minReach, maxReach)
        if (abs(clamped - dist) < 0.01f) return target
        val ratio = clamped / dist
        return Offset(origin.x + dx * ratio, origin.y + dy * ratio)
    }

    /**
     * Exact 2-bone analytic Inverse Kinematics solver in Canvas coordinates (+X right, +Y down).
     * [bendDir] = +1f bends clockwise (down/right); -1f bends counter-clockwise (up/left).
     */
    fun solveTwoBoneIk(
        origin: Offset,
        target: Offset,
        l1: Float,
        l2: Float,
        bendDir: Float
    ): Offset {
        val dx = target.x - origin.x
        val dy = target.y - origin.y
        val rawDist = hypot(dx, dy)
        val minD = abs(l1 - l2) + 0.5f
        val maxD = l1 + l2 - 0.5f
        val d = rawDist.coerceIn(minD, maxD)
        val baseAngle = atan2(dy, dx)
        val cosAlpha = ((l1 * l1 + d * d - l2 * l2) / (2f * l1 * d)).coerceIn(-1f, 1f)
        val alpha = acos(cosAlpha)
        val jointAngle = baseAngle + bendDir * alpha
        return Offset(
            x = origin.x + cos(jointAngle) * l1,
            y = origin.y + sin(jointAngle) * l1
        )
    }

    inline fun DrawScope.withLogicalStage(
        bottomReserveRatio: Float = 0.11f,
        block: DrawScope.() -> Unit
    ) {
        val usableH = size.height * (1f - bottomReserveRatio)
        val scale = minOf(size.width / STAGE_W, usableH / STAGE_H)
        val offsetX = (size.width - STAGE_W * scale) / 2f
        val offsetY = (usableH - STAGE_H * scale) / 2f
        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            block()
        }
    }
}

internal object GymStudioPalette {
    // Commercial steel frame (Technogym / Life Fitness matte graphite)
    val SteelHighlight = Color(0xFF5A6B82)
    val SteelMid = Color(0xFF2B3648)
    val SteelDark = Color(0xFF131A26)
    val SteelDeep = Color(0xFF0A0F18)
    val SteelRim = Color(0xFF7B8FA8)

    // Brushed chrome & cables
    val ChromeBright = Color(0xFFE2E8F0)
    val ChromeMid = Color(0xFF94A3B8)
    val ChromeDark = Color(0xFF475569)
    val CableSteel = Color(0xFFA8B8CC)

    // Contoured leather upholstery pads
    val LeatherHighlight = Color(0xFF394559)
    val LeatherMid = Color(0xFF1F2838)
    val LeatherDark = Color(0xFF0E1420)
    val LeatherStitch = Color(0xFF4E5D75)

    // Weight plates & selector pin
    val PlateHighlight = Color(0xFF46556B)
    val PlateMid = Color(0xFF283344)
    val PlateDark = Color(0xFF161D29)
    val PinRed = Color(0xFFF43F5E)

    // Realistic athletic figure (lit near side & recessed far side for 3D depth)
    val SkinLight = Color(0xFFE8BEA1)
    val SkinMid = Color(0xFFC99677)
    val SkinShadow = Color(0xFF8F5E45)
    val SkinFarLight = Color(0xFF9B7058)
    val SkinFarDark = Color(0xFF6B4837)

    // Sleek dark obsidian athletic compression apparel
    val ApparelLight = Color(0xFF344156)
    val ApparelMid = Color(0xFF1E2738)
    val ApparelDark = Color(0xFF0F1522)
    val ApparelFar = Color(0xFF141B29)

    val ShortsLight = Color(0xFF253042)
    val ShortsDark = Color(0xFF101624)

    val HairHighlight = Color(0xFF3A4152)
    val HairDark = Color(0xFF141822)

    // Modern training sneakers
    val ShoeUpperLight = Color(0xFF334155)
    val ShoeUpperDark = Color(0xFF141C2B)
    val ShoeSole = Color(0xFFE2E8F0)
    val ShoeSoleShadow = Color(0xFF94A3B8)
}

// =========================================================================
//  STUDIO ENVIRONMENT & COMMERCIAL GYM MACHINE PRIMITIVES
// =========================================================================

internal fun DrawScope.drawStudioFloorAndSpotlight(
    floorY: Float,
    accent: Color,
    spotlightCenter: Offset = Offset(180f, 128f)
) {
    // Subtle dark-studio ambient spotlight behind the machine & athlete
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF1E2D45).copy(alpha = 0.55f),
                accent.copy(alpha = 0.06f),
                Color.Transparent
            ),
            center = spotlightCenter,
            radius = 185f
        ),
        topLeft = Offset.Zero,
        size = Size(KinematicsEngine.STAGE_W, KinematicsEngine.STAGE_H)
    )

    // Subtle gym floor reflection plane beneath floorY
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0E1626).copy(alpha = 0.72f),
                Color(0xFF070B13).copy(alpha = 0.95f)
            ),
            startY = floorY,
            endY = KinematicsEngine.STAGE_H
        ),
        topLeft = Offset(0f, floorY),
        size = Size(KinematicsEngine.STAGE_W, KinematicsEngine.STAGE_H - floorY)
    )

    // Crisp horizon floor edge
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF64748B).copy(alpha = 0.45f),
                Color(0xFF94A3B8).copy(alpha = 0.55f),
                Color(0xFF64748B).copy(alpha = 0.45f),
                Color.Transparent
            ),
            startX = 16f,
            endX = KinematicsEngine.STAGE_W - 16f
        ),
        start = Offset(16f, floorY),
        end = Offset(KinematicsEngine.STAGE_W - 16f, floorY),
        strokeWidth = 1.4f
    )
}

internal fun DrawScope.drawFloorShadow(cx: Float, floorY: Float, rx: Float, ry: Float = 4.5f, alpha: Float = 0.55f) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = alpha), Color.Transparent),
            center = Offset(cx, floorY + 1f),
            radius = rx
        ),
        topLeft = Offset(cx - rx, floorY - ry * 0.5f),
        size = Size(rx * 2f, ry * 2f)
    )
}

/**
 * Renders a 3D metallic tubular/box steel beam between [p1] and [p2] with specular bevel highlight.
 */
internal fun DrawScope.drawSteelBeam(
    p1: Offset,
    p2: Offset,
    thickness: Float,
    lightColor: Color = GymStudioPalette.SteelHighlight,
    midColor: Color = GymStudioPalette.SteelMid,
    darkColor: Color = GymStudioPalette.SteelDark
) {
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    val nx = -dy / len
    val ny = dx / len
    val half = thickness / 2f

    val path = Path().apply {
        moveTo(p1.x + nx * half, p1.y + ny * half)
        lineTo(p2.x + nx * half, p2.y + ny * half)
        lineTo(p2.x - nx * half, p2.y - ny * half)
        lineTo(p1.x - nx * half, p1.y - ny * half)
        close()
    }

    val midPt = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(lightColor, midColor, darkColor),
            start = Offset(midPt.x + nx * half, midPt.y + ny * half),
            end = Offset(midPt.x - nx * half, midPt.y - ny * half)
        )
    )

    // Rounded steel joint caps
    drawCircle(color = midColor, radius = half, center = p1)
    drawCircle(color = midColor, radius = half, center = p2)

    // Subtle top specular edge line
    drawLine(
        color = GymStudioPalette.SteelRim.copy(alpha = 0.35f),
        start = Offset(p1.x + nx * (half * 0.65f), p1.y + ny * (half * 0.65f)),
        end = Offset(p2.x + nx * (half * 0.65f), p2.y + ny * (half * 0.65f)),
        strokeWidth = 0.9f,
        cap = StrokeCap.Round
    )
}

internal fun DrawScope.drawChromeBar(p1: Offset, p2: Offset, thickness: Float) {
    drawSteelBeam(
        p1 = p1,
        p2 = p2,
        thickness = thickness,
        lightColor = GymStudioPalette.ChromeBright,
        midColor = GymStudioPalette.ChromeMid,
        darkColor = GymStudioPalette.ChromeDark
    )
}

internal fun DrawScope.drawRubberMachineFoot(cx: Float, floorY: Float, width: Float = 18f) {
    drawFloorShadow(cx, floorY, width * 0.85f, 3.5f, 0.55f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF283242), Color(0xFF0B0F18)),
            startY = floorY - 5.5f,
            endY = floorY
        ),
        topLeft = Offset(cx - width / 2f, floorY - 5.5f),
        size = Size(width, 5.5f),
        cornerRadius = CornerRadius(2.5f, 2.5f)
    )
}

/**
 * Draws a contoured 3D leather upholstery pad (seat, backrest, or headrest) with cushion shading
 * and inner stitched bevel highlight.
 */
internal fun DrawScope.drawLeatherPad(
    center: Offset,
    width: Float,
    height: Float,
    angleDeg: Float = 0f,
    cornerRadius: Float = 6f
) {
    rotate(degrees = angleDeg, pivot = center) {
        val topLeft = Offset(center.x - width / 2f, center.y - height / 2f)
        // Backing plastic/steel shell
        drawRoundRect(
            color = Color(0xFF0A0F18),
            topLeft = Offset(topLeft.x - 1.5f, topLeft.y + 1f),
            size = Size(width + 3f, height + 1.5f),
            cornerRadius = CornerRadius(cornerRadius + 1f, cornerRadius + 1f)
        )
        // Main contoured leather cushion
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    GymStudioPalette.LeatherHighlight,
                    GymStudioPalette.LeatherMid,
                    GymStudioPalette.LeatherDark
                ),
                start = topLeft,
                end = Offset(topLeft.x + width, topLeft.y + height)
            ),
            topLeft = topLeft,
            size = Size(width, height),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )
        // Subtle stitched leather rim highlight
        drawRoundRect(
            color = GymStudioPalette.LeatherStitch.copy(alpha = 0.5f),
            topLeft = Offset(topLeft.x + 1.5f, topLeft.y + 1.5f),
            size = Size((width - 3f).coerceAtLeast(1f), (height - 3f).coerceAtLeast(1f)),
            cornerRadius = CornerRadius((cornerRadius - 1f).coerceAtLeast(1f)),
            style = Stroke(width = 0.9f)
        )
    }
}

/**
 * Draws a realistic commercial selectorized weight stack tower (with shroud, chrome guide rods,
 * beveled steel plates, selector pin + lanyard) and returns the top-center anchor point of the
 * moving stack so the cable attaches seamlessly.
 */
internal fun DrawScope.drawCommercialWeightStack(
    leftX: Float,
    topY: Float,
    bottomY: Float,
    width: Float,
    totalPlates: Int,
    movingPlates: Int,
    liftPx: Float,
    accent: Color
): Offset {
    val towerH = bottomY - topY

    // Floor contact shadow under tower
    drawFloorShadow(leftX + width / 2f, bottomY, width * 0.72f, 4.5f, 0.65f)

    // Outer commercial matte-black shroud housing
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF2A3548),
                Color(0xFF17202F),
                Color(0xFF0E1420),
                Color(0xFF1E293B)
            ),
            startX = leftX,
            endX = leftX + width
        ),
        topLeft = Offset(leftX, topY),
        size = Size(width, towerH),
        cornerRadius = CornerRadius(9f, 9f)
    )
    drawRoundRect(
        color = GymStudioPalette.SteelRim.copy(alpha = 0.32f),
        topLeft = Offset(leftX, topY),
        size = Size(width, towerH),
        cornerRadius = CornerRadius(9f, 9f),
        style = Stroke(width = 1.1f)
    )

    // Top molded shroud hood cap
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF3E4C63), Color(0xFF1A2232)),
            startY = topY,
            endY = topY + 14f
        ),
        topLeft = Offset(leftX + 2f, topY + 1.5f),
        size = Size(width - 4f, 13f),
        cornerRadius = CornerRadius(7f, 7f)
    )

    // Recessed inner viewing bay for weight plates
    val bayMargin = 7f
    val bayLeft = leftX + bayMargin
    val bayW = width - bayMargin * 2f
    val bayTop = topY + 18f
    val bayBottom = bottomY - 8f
    drawRoundRect(
        color = Color(0xFF080C14),
        topLeft = Offset(bayLeft, bayTop),
        size = Size(bayW, bayBottom - bayTop),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Dual chrome vertical guide rods
    val rod1X = bayLeft + bayW * 0.22f
    val rod2X = bayLeft + bayW * 0.78f
    drawChromeBar(Offset(rod1X, bayTop + 2f), Offset(rod1X, bayBottom - 2f), 2.2f)
    drawChromeBar(Offset(rod2X, bayTop + 2f), Offset(rod2X, bayBottom - 2f), 2.2f)

    // Center selector stem moving up with the stack
    val centerX = leftX + width / 2f
    val plateH = 7.6f
    val plateGap = 2.0f
    val fixedCount = (totalPlates - movingPlates).coerceAtLeast(1)
    val baseStackBottom = bayBottom - 4f

    // Draw fixed (unselected) bottom plates
    for (i in 0 until fixedCount) {
        val py = baseStackBottom - (i + 1) * (plateH + plateGap)
        drawWeightPlate(bayLeft + 2f, py, bayW - 4f, plateH, isSelected = false, accent = accent)
    }

    // Draw moving (selected) upper plates
    val movingBaseY = baseStackBottom - fixedCount * (plateH + plateGap)
    var topPlateY = movingBaseY
    for (i in 0 until movingPlates) {
        val py = movingBaseY - (i + 1) * (plateH + plateGap) - liftPx
        topPlateY = py
        val isPinPlate = (i == 0)
        drawWeightPlate(bayLeft + 2f, py, bayW - 4f, plateH, isSelected = isPinPlate, accent = accent)

        if (isPinPlate) {
            // Selector pin knob sticking cleanly out of the active plate
            drawCircle(
                color = accent,
                radius = 2.6f,
                center = Offset(centerX, py + plateH / 2f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.75f),
                radius = 1.0f,
                center = Offset(centerX - 0.6f, py + plateH / 2f - 0.6f)
            )
        }
    }

    // Top head-plate cap + cable clevis bracket
    val headPlateY = topPlateY - 5f
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF475569), Color(0xFF1E293B)),
            startX = bayLeft + 5f,
            endX = bayLeft + bayW - 5f
        ),
        topLeft = Offset(bayLeft + 5f, headPlateY),
        size = Size(bayW - 10f, 4.5f),
        cornerRadius = CornerRadius(1.5f, 1.5f)
    )

    // Rubber floor pads under tower corners
    drawRubberMachineFoot(leftX + 10f, bottomY, 14f)
    drawRubberMachineFoot(leftX + width - 10f, bottomY, 14f)

    return Offset(centerX, headPlateY)
}

private fun DrawScope.drawWeightPlate(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    isSelected: Boolean,
    accent: Color
) {
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = if (isSelected) {
                listOf(accent.copy(alpha = 0.65f), Color(0xFF17363B), Color(0xFF0E1B24))
            } else {
                listOf(GymStudioPalette.PlateHighlight, GymStudioPalette.PlateMid, GymStudioPalette.PlateDark)
            },
            startY = y,
            endY = y + h
        ),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(1.8f, 1.8f)
    )
    // Top crisp bevel sheen
    drawLine(
        color = if (isSelected) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
        start = Offset(x + 2f, y + 0.8f),
        end = Offset(x + w - 2f, y + 0.8f),
        strokeWidth = 0.75f
    )
}

internal fun DrawScope.drawPulleyWheel(center: Offset, radius: Float, accent: Color? = null) {
    // Outer housing rim
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0B111C)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.3f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = GymStudioPalette.SteelRim.copy(alpha = 0.55f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.1f)
    )
    // Inner grooved track
    drawCircle(
        color = Color(0xFF0F172A),
        radius = radius * 0.62f,
        center = center,
        style = Stroke(width = 1.2f)
    )
    // Center bearing bolt
    drawCircle(
        color = accent ?: GymStudioPalette.ChromeMid,
        radius = (radius * 0.28f).coerceAtLeast(2.2f),
        center = center
    )
}

internal fun DrawScope.drawPivotCamHub(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    accent: Color
) {
    rotate(degrees = rotationDeg, pivot = center) {
        // Eccentric metallic cam wheel
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF52627A), Color(0xFF232D3F), Color(0xFF0E1420)),
                center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                radius = radius * 1.4f
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            color = GymStudioPalette.SteelRim.copy(alpha = 0.65f),
            radius = radius,
            center = center,
            style = Stroke(width = 1.2f)
        )
        // Machined spoke marks so rotation is subtly visible
        for (i in 0 until 3) {
            val a = (i * 120.0) * PI / 180.0
            val pOut = Offset(
                center.x + cos(a).toFloat() * (radius * 0.72f),
                center.y + sin(a).toFloat() * (radius * 0.72f)
            )
            drawCircle(
                color = Color(0xFF0B101B),
                radius = radius * 0.16f,
                center = pOut
            )
        }
    }
    // Center anodized accent bolt cap
    drawCircle(color = accent, radius = radius * 0.34f, center = center)
    drawCircle(color = Color.White.copy(alpha = 0.65f), radius = radius * 0.12f, center = Offset(center.x - 1f, center.y - 1f))
}

internal fun DrawScope.drawBraidedCable(points: List<Offset>) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    // Dark sheath shadow
    drawPath(
        path = path,
        color = Color(0xFF06090F),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Bright steel core
    drawPath(
        path = path,
        color = GymStudioPalette.CableSteel,
        style = Stroke(width = 1.35f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

internal fun DrawScope.drawErgonomicHandle(
    gripCenter: Offset,
    gripLength: Float = 15f,
    angleDeg: Float = 0f,
    accent: Color
) {
    rotate(degrees = angleDeg, pivot = gripCenter) {
        val half = gripLength / 2f
        // Chrome end-caps
        drawCircle(color = GymStudioPalette.ChromeMid, radius = 4.2f, center = Offset(gripCenter.x, gripCenter.y - half))
        drawCircle(color = GymStudioPalette.ChromeMid, radius = 4.2f, center = Offset(gripCenter.x, gripCenter.y + half))
        // Textured rubber grip barrel
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF334155), Color(0xFF111827), Color(0xFF070B12)),
                startX = gripCenter.x - 4.2f,
                endX = gripCenter.x + 4.2f
            ),
            topLeft = Offset(gripCenter.x - 4.2f, gripCenter.y - half),
            size = Size(8.4f, gripLength),
            cornerRadius = CornerRadius(3f, 3f)
        )
        // Subtle accent ring collar
        drawLine(
            color = accent.copy(alpha = 0.85f),
            start = Offset(gripCenter.x - 4f, gripCenter.y - half + 2f),
            end = Offset(gripCenter.x + 4f, gripCenter.y - half + 2f),
            strokeWidth = 1.2f
        )
    }
}

/**
 * Draws a thick commercial cylindrical high-density foam roller pad (side-profile circular end view)
 * used on leg extension, leg curl, and lat pulldown thigh-lock stations.
 */
internal fun DrawScope.drawFoamRollerPad(
    center: Offset,
    radius: Float = 9.0f,
    accent: Color
) {
    // Soft shadow lip
    drawCircle(
        color = Color.Black.copy(alpha = 0.45f),
        radius = radius + 1.2f,
        center = Offset(center.x + 1f, center.y + 1.2f)
    )
    // High-density molded foam cylinder
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                GymStudioPalette.LeatherHighlight,
                GymStudioPalette.LeatherMid,
                GymStudioPalette.LeatherDark
            ),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = GymStudioPalette.LeatherStitch.copy(alpha = 0.55f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.1f)
    )
    // Recessed chrome/accent axle end-cap
    drawCircle(
        color = Color(0xFF0B111C),
        radius = radius * 0.42f,
        center = center
    )
    drawCircle(
        color = accent.copy(alpha = 0.85f),
        radius = radius * 0.22f,
        center = center
    )
}

// =========================================================================
//  REALISTIC SCULPTED HUMAN ANATOMY PRIMITIVES
// =========================================================================

/**
 * Draws an anatomically sculpted limb segment (upper arm, forearm, thigh, calf) with
 * natural muscle-belly Bezier curvature and perpendicular 3D cylindrical rim shading.
 */
internal fun DrawScope.drawSculptedLimb(
    p1: Offset,
    p2: Offset,
    r1: Float,
    r2: Float,
    muscleBulgeFront: Float = 0.14f,
    muscleBulgeBack: Float = 0.08f,
    bulgePos: Float = 0.42f,
    lightColor: Color,
    midColor: Color,
    shadowColor: Color
) {
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    val ux = dx / len
    val uy = dy / len
    // Left/top normal
    val nx = -uy
    val ny = ux

    val midR = KinematicsEngine.lerp(r1, r2, bulgePos)
    val c1Front = Offset(
        p1.x + ux * (len * bulgePos) + nx * (midR * (1f + muscleBulgeFront)),
        p1.y + uy * (len * bulgePos) + ny * (midR * (1f + muscleBulgeFront))
    )
    val c1Back = Offset(
        p1.x + ux * (len * bulgePos) - nx * (midR * (1f + muscleBulgeBack)),
        p1.y + uy * (len * bulgePos) - ny * (midR * (1f + muscleBulgeBack))
    )

    val sFront = Offset(p1.x + nx * r1, p1.y + ny * r1)
    val eFront = Offset(p2.x + nx * r2, p2.y + ny * r2)
    val eBack = Offset(p2.x - nx * r2, p2.y - ny * r2)
    val sBack = Offset(p1.x - nx * r1, p1.y - ny * r1)

    val path = Path().apply {
        moveTo(sFront.x, sFront.y)
        quadraticTo(c1Front.x, c1Front.y, eFront.x, eFront.y)
        // Smooth rounded distal joint
        quadraticTo(p2.x + ux * r2, p2.y + uy * r2, eBack.x, eBack.y)
        quadraticTo(c1Back.x, c1Back.y, sBack.x, sBack.y)
        // Smooth rounded proximal joint
        quadraticTo(p1.x - ux * r1, p1.y - uy * r1, sFront.x, sFront.y)
        close()
    }

    val center = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)
    val span = maxOf(r1, r2) * 1.15f
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(lightColor, midColor, shadowColor),
            start = Offset(center.x + nx * span, center.y + ny * span),
            end = Offset(center.x - nx * span, center.y - ny * span)
        )
    )
    // Subtle dark anatomical edge definition
    drawPath(
        path = path,
        color = Color.Black.copy(alpha = 0.22f),
        style = Stroke(width = 0.8f)
    )
}

/**
 * Draws a realistic athletic side-profile head (facing right by default) with anatomical jawline,
 * brow/nose contour, neck with sternocleidomastoid shading, ear, and sculpted athletic short hair.
 */
internal fun DrawScope.drawProfileHead(
    neckBase: Offset,
    facingRight: Boolean = true,
    tiltDeg: Float = 0f
) {
    val dir = if (facingRight) 1f else -1f
    withTransform({
        translate(neckBase.x, neckBase.y)
        rotate(degrees = tiltDeg, pivot = Offset.Zero)
        if (!facingRight) scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
    }) {
        // Sculpted neck column (slight forward athletic posture)
        val neckPath = Path().apply {
            moveTo(-5.5f, 3f)
            lineTo(-4.8f, -13f)
            lineTo(5.2f, -12f)
            lineTo(6.2f, 2f)
            close()
        }
        drawPath(
            path = neckPath,
            brush = Brush.horizontalGradient(
                colors = listOf(GymStudioPalette.SkinShadow, GymStudioPalette.SkinMid, GymStudioPalette.SkinLight),
                startX = -6f,
                endX = 7f
            )
        )
        // Subtle under-jaw shadow on upper neck
        drawOval(
            color = GymStudioPalette.SkinShadow.copy(alpha = 0.55f),
            topLeft = Offset(-3f, -14.5f),
            size = Size(10f, 6.5f)
        )

        // Realistic side-profile skull & face contour (nose bridge, lips, chin, jawline)
        val headPath = Path().apply {
            moveTo(-10.5f, -24f) // back of skull
            cubicTo(-11.5f, -34f, -3f, -38.5f, 5.5f, -37.2f) // crown to forehead
            cubicTo(9.8f, -36.5f, 11.4f, -32.8f, 11.0f, -28.8f) // forehead to brow
            lineTo(13.2f, -24.0f) // nose tip
            lineTo(11.3f, -23.0f) // under nose
            cubicTo(11.9f, -21.2f, 11.4f, -19.2f, 10.7f, -17.8f) // lips
            cubicTo(10.5f, -15.5f, 9.2f, -13.8f, 6.5f, -13.4f) // chin
            cubicTo(2.0f, -13.0f, -2.5f, -14.2f, -6.0f, -16.8f) // jawline
            cubicTo(-9.0f, -18.8f, -10.2f, -21.2f, -10.5f, -24f)
            close()
        }
        drawPath(
            path = headPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    GymStudioPalette.SkinLight,
                    GymStudioPalette.SkinMid,
                    GymStudioPalette.SkinShadow
                ),
                center = Offset(5f, -27f),
                radius = 18f
            )
        )

        // Sculpted modern athletic short hair cap
        val hairPath = Path().apply {
            moveTo(-10.8f, -23.5f)
            cubicTo(-12.2f, -34.5f, -4.5f, -40.0f, 5.2f, -38.8f)
            cubicTo(10.2f, -38.2f, 12.2f, -34.8f, 11.4f, -31.8f)
            cubicTo(8.5f, -33.2f, 4.5f, -33.5f, 1.5f, -31.8f)
            cubicTo(-0.5f, -30.5f, -1.5f, -27.2f, -1.8f, -24.5f) // temple/sideburn
            lineTo(-4.2f, -24.5f)
            cubicTo(-5.2f, -21.5f, -7.2f, -18.5f, -9.8f, -18.2f) // nape fade
            cubicTo(-10.6f, -19.8f, -10.8f, -21.8f, -10.8f, -23.5f)
            close()
        }
        drawPath(
            path = hairPath,
            brush = Brush.linearGradient(
                colors = listOf(GymStudioPalette.HairHighlight, GymStudioPalette.HairDark),
                start = Offset(4f, -39f),
                end = Offset(-9f, -20f)
            )
        )

        // Ear detail
        drawOval(
            color = GymStudioPalette.SkinMid,
            topLeft = Offset(-3.5f, -26.2f),
            size = Size(3.6f, 5.4f)
        )
        drawOval(
            color = GymStudioPalette.SkinShadow.copy(alpha = 0.5f),
            topLeft = Offset(-2.7f, -25.2f),
            size = Size(2.0f, 3.2f)
        )

        // Subtle calm brow/eye shadow (no cartoon eyes)
        drawLine(
            color = GymStudioPalette.SkinShadow.copy(alpha = 0.65f),
            start = Offset(6.8f, -28.0f),
            end = Offset(10.2f, -27.8f),
            strokeWidth = 1.2f,
            cap = StrokeCap.Round
        )
    }
    // Suppress unused warning on dir
    if (dir == 0f) return
}

/**
 * Draws a sculpted athletic torso in side-profile wearing a sleek fitted obsidian compression shirt
 * with chest ribcage curve, natural lumbar contour, and subtle athletic accent seam.
 */
internal fun DrawScope.drawProfileTorso(
    hip: Offset,
    shoulder: Offset,
    accent: Color,
    chestExpandPx: Float = 0f,
    facingRight: Boolean = true
) {
    val dx = shoulder.x - hip.x
    val dy = shoulder.y - hip.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    // Forward normal (+X when upright facing right; flipped when facing left/supine)
    val fSign = if (facingRight) 1f else -1f
    val fx = -uy * fSign
    val fy = ux * fSign

    val backLow = Offset(hip.x - fx * 11.5f, hip.y - fy * 11.5f)
    val backMid = Offset(
        KinematicsEngine.lerp(hip.x, shoulder.x, 0.55f) - fx * 12.2f,
        KinematicsEngine.lerp(hip.y, shoulder.y, 0.55f) - fy * 12.2f
    )
    val backTop = Offset(shoulder.x - fx * 11.0f + ux * 5f, shoulder.y - fy * 11.0f + uy * 5f)
    val neckFront = Offset(shoulder.x + fx * 6.5f + ux * 7f, shoulder.y + fy * 6.5f + uy * 7f)
    val chestPeak = Offset(
        KinematicsEngine.lerp(hip.x, shoulder.x, 0.72f) + fx * (16.5f + chestExpandPx),
        KinematicsEngine.lerp(hip.y, shoulder.y, 0.72f) + fy * (16.5f + chestExpandPx)
    )
    val absMid = Offset(
        KinematicsEngine.lerp(hip.x, shoulder.x, 0.32f) + fx * (12.8f + chestExpandPx * 0.4f),
        KinematicsEngine.lerp(hip.y, shoulder.y, 0.32f) + fy * (12.8f + chestExpandPx * 0.4f)
    )
    val frontLow = Offset(hip.x + fx * 12.5f - ux * 3f, hip.y + fy * 12.5f - uy * 3f)

    val torsoPath = Path().apply {
        moveTo(backLow.x, backLow.y)
        quadraticTo(backMid.x, backMid.y, backTop.x, backTop.y)
        lineTo(neckFront.x, neckFront.y)
        cubicTo(
            chestPeak.x + ux * 4f, chestPeak.y + uy * 4f,
            chestPeak.x - ux * 4f, chestPeak.y - uy * 4f,
            absMid.x, absMid.y
        )
        lineTo(frontLow.x, frontLow.y)
        quadraticTo(hip.x - ux * 6f, hip.y - uy * 6f, backLow.x, backLow.y)
        close()
    }

    drawPath(
        path = torsoPath,
        brush = Brush.linearGradient(
            colors = listOf(
                GymStudioPalette.ApparelDark,
                GymStudioPalette.ApparelMid,
                GymStudioPalette.ApparelLight
            ),
            start = backMid,
            end = chestPeak
        )
    )

    // Subtle athletic side-panel seam line
    val seamStart = Offset(hip.x + fx * 2f, hip.y + fy * 2f)
    val seamEnd = Offset(shoulder.x + fx * 1f, shoulder.y + fy * 1f)
    drawLine(
        color = accent.copy(alpha = 0.42f),
        start = seamStart,
        end = seamEnd,
        strokeWidth = 1.2f,
        cap = StrokeCap.Round
    )

    // Crisp rim outline on chest front
    drawPath(
        path = torsoPath,
        color = Color.White.copy(alpha = 0.08f),
        style = Stroke(width = 0.9f)
    )
}

/**
 * Draws a sculpted modern athletic training sneaker in side-profile with heel counter,
 * toe box, cushioned midsole, and subtle teal accent stripe.
 */
internal fun DrawScope.drawTrainingSneaker(
    ankle: Offset,
    floorY: Float,
    facingRight: Boolean = true,
    accent: Color,
    isFar: Boolean = false
) {
    val dir = if (facingRight) 1f else -1f
    val heelX = ankle.x - dir * 8.5f
    val toeX = ankle.x + dir * 18.5f
    val soleTopY = floorY - 3.6f

    // Contact shadow on gym floor
    drawFloorShadow(ankle.x + dir * 4.5f, floorY, 16f, 3.2f, if (isFar) 0.35f else 0.55f)

    // Upper sneaker body
    val upperPath = Path().apply {
        moveTo(heelX, soleTopY)
        cubicTo(heelX - dir * 1.5f, ankle.y + 1f, ankle.x - dir * 6f, ankle.y - 3f, ankle.x - dir * 2f, ankle.y - 2.5f)
        lineTo(ankle.x + dir * 4.5f, ankle.y - 1f)
        cubicTo(ankle.x + dir * 10f, ankle.y + 3.5f, toeX - dir * 1f, soleTopY - 4.5f, toeX, soleTopY)
        close()
    }
    drawPath(
        path = upperPath,
        brush = Brush.verticalGradient(
            colors = if (isFar) {
                listOf(Color(0xFF1F2937), Color(0xFF0E1420))
            } else {
                listOf(GymStudioPalette.ShoeUpperLight, GymStudioPalette.ShoeUpperDark)
            },
            startY = ankle.y - 3f,
            endY = soleTopY
        )
    )

    // Cushioned midsole
    val leftX = minOf(heelX, toeX) - 1f
    val rightX = maxOf(heelX, toeX) + 1f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = if (isFar) {
                listOf(Color(0xFF94A3B8), Color(0xFF64748B))
            } else {
                listOf(GymStudioPalette.ShoeSole, GymStudioPalette.ShoeSoleShadow)
            },
            startY = soleTopY,
            endY = floorY
        ),
        topLeft = Offset(leftX, soleTopY),
        size = Size(rightX - leftX, 3.8f),
        cornerRadius = CornerRadius(2f, 2f)
    )

    if (!isFar) {
        // Subtle athletic accent flash on shoe side
        drawLine(
            color = accent.copy(alpha = 0.8f),
            start = Offset(ankle.x - dir * 3f, soleTopY - 3.2f),
            end = Offset(ankle.x + dir * 7.5f, soleTopY - 2.0f),
            strokeWidth = 1.4f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Draws a sculpted athletic training sneaker rotated freely around [ankle] by [footAngleDeg]
 * (0° = flat horizontal pointing right; negative = lifted/dorsiflexed upward).
 * Ideal for suspended-foot exercises like Leg Extension, Leg Curl, and Captain's Chair.
 */
internal fun DrawScope.drawRotatedTrainingSneaker(
    ankle: Offset,
    footAngleDeg: Float,
    accent: Color,
    isFar: Boolean = false,
    facingRight: Boolean = true
) {
    withTransform({
        translate(ankle.x, ankle.y)
        rotate(degrees = footAngleDeg, pivot = Offset.Zero)
        if (!facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
        }
    }) {
        val heelX = -7.5f
        val toeX = 18.0f
        val soleTopY = 5.2f

        val upperPath = Path().apply {
            moveTo(heelX, soleTopY)
            cubicTo(heelX - 1.5f, 1.5f, -5.5f, -3.0f, -1.5f, -2.6f)
            lineTo(4.5f, -1.0f)
            cubicTo(10.0f, 1.8f, toeX - 1.0f, soleTopY - 4.2f, toeX, soleTopY)
            close()
        }
        drawPath(
            path = upperPath,
            brush = Brush.verticalGradient(
                colors = if (isFar) {
                    listOf(Color(0xFF1F2937), Color(0xFF0E1420))
                } else {
                    listOf(GymStudioPalette.ShoeUpperLight, GymStudioPalette.ShoeUpperDark)
                },
                startY = -3f,
                endY = soleTopY
            )
        )

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = if (isFar) {
                    listOf(Color(0xFF94A3B8), Color(0xFF64748B))
                } else {
                    listOf(GymStudioPalette.ShoeSole, GymStudioPalette.ShoeSoleShadow)
                },
                startY = soleTopY,
                endY = soleTopY + 3.6f
            ),
            topLeft = Offset(heelX - 1f, soleTopY),
            size = Size(toeX - heelX + 2f, 3.6f),
            cornerRadius = CornerRadius(1.8f, 1.8f)
        )

        if (!isFar) {
            drawLine(
                color = accent.copy(alpha = 0.8f),
                start = Offset(-2.5f, soleTopY - 3.0f),
                end = Offset(7.5f, soleTopY - 1.8f),
                strokeWidth = 1.4f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Draws a hand gripping a handle cleanly around [gripCenter].
 */
internal fun DrawScope.drawGrippingHand(
    gripCenter: Offset,
    isFar: Boolean = false
) {
    val light = if (isFar) GymStudioPalette.SkinFarLight else GymStudioPalette.SkinLight
    val dark = if (isFar) GymStudioPalette.SkinFarDark else GymStudioPalette.SkinShadow
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(light, dark),
            center = Offset(gripCenter.x - 1f, gripCenter.y - 1.5f),
            radius = 7f
        ),
        topLeft = Offset(gripCenter.x - 5.2f, gripCenter.y - 4.8f),
        size = Size(10.4f, 9.6f)
    )
    // Knuckle wrap highlight lines
    drawLine(
        color = dark.copy(alpha = 0.5f),
        start = Offset(gripCenter.x + 1f, gripCenter.y - 3f),
        end = Offset(gripCenter.x + 1f, gripCenter.y + 3f),
        strokeWidth = 0.8f
    )
}

/**
 * Renders a luxury bio-telemetry glowing muscle activation zone that intensifies smoothly
 * with rep contraction [intensity] (0f..1f).
 */
internal fun DrawScope.drawMuscleActivationGlow(
    center: Offset,
    rx: Float,
    ry: Float,
    angleDeg: Float,
    intensity: Float,
    accent: Color
) {
    val alpha = (0.24f + intensity.coerceIn(0f, 1f) * 0.64f)
    rotate(degrees = angleDeg, pivot = center) {
        // Outer soft bloom
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = alpha * 0.62f),
                    accent.copy(alpha = alpha * 0.18f),
                    Color.Transparent
                ),
                center = center,
                radius = maxOf(rx, ry) * 1.65f
            ),
            topLeft = Offset(center.x - rx * 1.6f, center.y - ry * 1.6f),
            size = Size(rx * 3.2f, ry * 3.2f)
        )
        // Core anatomical muscle belly highlight
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha * 0.35f),
                    accent.copy(alpha = alpha * 0.82f),
                    accent.copy(alpha = alpha * 0.15f)
                ),
                center = center,
                radius = maxOf(rx, ry)
            ),
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f)
        )
        // Subtle anatomical muscle striation lines
        for (i in -1..1) {
            val yOff = i * (ry * 0.38f)
            drawLine(
                color = Color.White.copy(alpha = alpha * 0.32f),
                start = Offset(center.x - rx * 0.58f, center.y + yOff),
                end = Offset(center.x + rx * 0.58f, center.y + yOff * 0.85f),
                strokeWidth = 0.85f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Draws a realistic Olympic bumper weight plate disc for plate-loaded machines
 * (45° Leg Press, Smith Machine) with matte dark rubber rim, recessed inner dish,
 * chrome center sleeve, and subtle accent collar.
 */
internal fun DrawScope.drawWeightPlateDisc(
    center: Offset,
    radius: Float,
    accent: Color
) {
    // Drop shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.45f),
        radius = radius + 1.2f,
        center = Offset(center.x + 1.2f, center.y + 1.5f)
    )
    // Outer rubber bumper rim
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF334155), Color(0xFF161E2B), Color(0xFF0A0E17)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.3f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = GymStudioPalette.SteelRim.copy(alpha = 0.45f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.1f)
    )
    // Recessed inner dish
    drawCircle(
        color = Color(0xFF0E1420),
        radius = radius * 0.72f,
        center = center
    )
    drawCircle(
        color = Color(0xFF283448),
        radius = radius * 0.72f,
        center = center,
        style = Stroke(width = 1.0f)
    )
    // Subtle accent ring
    drawCircle(
        color = accent.copy(alpha = 0.65f),
        radius = radius * 0.46f,
        center = center,
        style = Stroke(width = 1.1f)
    )
    // Chrome Olympic center hub & collar
    drawCircle(
        color = GymStudioPalette.ChromeMid,
        radius = radius * 0.24f,
        center = center
    )
    drawCircle(
        color = Color(0xFF0B101B),
        radius = radius * 0.11f,
        center = center
    )
}

// =========================================================================
//  FRONT-VIEW REALISTIC ATHLETE PRIMITIVES (Lat Pulldown, Pec Deck, Hip)
// =========================================================================

/**
 * Draws a realistic athletic head & neck in front view with sculpted jawline, ears,
 * defined sternocleidomastoid neck shading, and modern short athletic hair.
 */
internal fun DrawScope.drawFrontHead(
    neckBase: Offset,
    tiltDeg: Float = 0f
) {
    withTransform({
        translate(neckBase.x, neckBase.y)
        rotate(degrees = tiltDeg, pivot = Offset.Zero)
    }) {
        val neckPath = Path().apply {
            moveTo(-5.8f, 3f)
            lineTo(-5.2f, -12f)
            lineTo(5.2f, -12f)
            lineTo(5.8f, 3f)
            close()
        }
        drawPath(
            path = neckPath,
            brush = Brush.horizontalGradient(
                colors = listOf(GymStudioPalette.SkinShadow, GymStudioPalette.SkinLight, GymStudioPalette.SkinShadow),
                startX = -6f,
                endX = 6f
            )
        )
        drawOval(color = GymStudioPalette.SkinMid, topLeft = Offset(-12.2f, -26.5f), size = Size(3.6f, 6.2f))
        drawOval(color = GymStudioPalette.SkinMid, topLeft = Offset(8.6f, -26.5f), size = Size(3.6f, 6.2f))

        val facePath = Path().apply {
            moveTo(-10.2f, -25.5f)
            cubicTo(-10.5f, -35.5f, -5.8f, -38.8f, 0f, -38.8f)
            cubicTo(5.8f, -38.8f, 10.5f, -35.5f, 10.2f, -25.5f)
            cubicTo(9.8f, -18.5f, 6.2f, -13.2f, 0f, -12.6f)
            cubicTo(-6.2f, -13.2f, -9.8f, -18.5f, -10.2f, -25.5f)
            close()
        }
        drawPath(
            path = facePath,
            brush = Brush.radialGradient(
                colors = listOf(GymStudioPalette.SkinLight, GymStudioPalette.SkinMid, GymStudioPalette.SkinShadow),
                center = Offset(-1.5f, -26f),
                radius = 16f
            )
        )

        val hairPath = Path().apply {
            moveTo(-10.6f, -25.5f)
            cubicTo(-11.4f, -35.8f, -6.2f, -40.2f, 0f, -40.2f)
            cubicTo(6.2f, -40.2f, 11.4f, -35.8f, 10.6f, -25.5f)
            lineTo(9.0f, -25.5f)
            cubicTo(8.8f, -30.5f, 5.2f, -33.2f, 0f, -33.2f)
            cubicTo(-5.2f, -33.2f, -8.8f, -30.5f, -9.0f, -25.5f)
            close()
        }
        drawPath(
            path = hairPath,
            brush = Brush.verticalGradient(
                colors = listOf(GymStudioPalette.HairHighlight, GymStudioPalette.HairDark),
                startY = -40f,
                endY = -25f
            )
        )
    }
}

/**
 * Draws a realistic athletic head & neck seen from behind (for rear-view exercises such as
 * Reverse Pec Deck and Band Pull-Apart) with full posterior hair fade and nape contour.
 */
internal fun DrawScope.drawBackHead(
    neckBase: Offset,
    tiltDeg: Float = 0f
) {
    withTransform({
        translate(neckBase.x, neckBase.y)
        rotate(degrees = tiltDeg, pivot = Offset.Zero)
    }) {
        // Posterior neck & trapezius transition
        val neckPath = Path().apply {
            moveTo(-6.2f, 3.5f)
            lineTo(-5.4f, -13f)
            lineTo(5.4f, -13f)
            lineTo(6.2f, 3.5f)
            close()
        }
        drawPath(
            path = neckPath,
            brush = Brush.horizontalGradient(
                colors = listOf(GymStudioPalette.SkinShadow, GymStudioPalette.SkinMid, GymStudioPalette.SkinShadow),
                startX = -6.2f,
                endX = 6.2f
            )
        )
        // Ears peeking from rear view
        drawOval(color = GymStudioPalette.SkinMid, topLeft = Offset(-12.2f, -26.5f), size = Size(3.4f, 6.0f))
        drawOval(color = GymStudioPalette.SkinMid, topLeft = Offset(8.8f, -26.5f), size = Size(3.4f, 6.0f))

        // Lower nape skin under hairline
        val napePath = Path().apply {
            moveTo(-9.6f, -22f)
            cubicTo(-9.4f, -15.5f, -5.8f, -13.0f, 0f, -12.8f)
            cubicTo(5.8f, -13.0f, 9.4f, -15.5f, 9.6f, -22f)
            close()
        }
        drawPath(
            path = napePath,
            brush = Brush.verticalGradient(
                colors = listOf(GymStudioPalette.SkinShadow, GymStudioPalette.SkinMid),
                startY = -22f,
                endY = -12.8f
            )
        )

        // Full back-of-head athletic hair cap with tapered fade
        val backHairPath = Path().apply {
            moveTo(-10.6f, -24.0f)
            cubicTo(-11.4f, -35.8f, -6.2f, -40.2f, 0f, -40.2f)
            cubicTo(6.2f, -40.2f, 11.4f, -35.8f, 10.6f, -24.0f)
            cubicTo(10.0f, -18.5f, 7.2f, -15.8f, 4.8f, -15.5f)
            lineTo(-4.8f, -15.5f)
            cubicTo(-7.2f, -15.8f, -10.0f, -18.5f, -10.6f, -24.0f)
            close()
        }
        drawPath(
            path = backHairPath,
            brush = Brush.verticalGradient(
                colors = listOf(GymStudioPalette.HairHighlight, GymStudioPalette.HairDark, Color(0xFF0A0E17)),
                startY = -40.2f,
                endY = -15.5f
            )
        )
    }
}

/**
 * Draws a sculpted V-taper athletic torso in front or back view wearing a fitted obsidian
 * compression top with subtle collarbone/upper-back shading, athletic seams, and shorts waist.
 */
internal fun DrawScope.drawFrontAthleticTorso(
    cx: Float,
    shoulderY: Float,
    hipY: Float,
    shoulderHalfW: Float = 24f,
    waistHalfW: Float = 16.5f,
    accent: Color,
    isBackView: Boolean = false
) {
    val torsoPath = Path().apply {
        moveTo(cx - shoulderHalfW, shoulderY)
        cubicTo(
            cx - shoulderHalfW * 0.96f, KinematicsEngine.lerp(shoulderY, hipY, 0.45f),
            cx - waistHalfW * 1.08f, KinematicsEngine.lerp(shoulderY, hipY, 0.72f),
            cx - waistHalfW, hipY
        )
        lineTo(cx + waistHalfW, hipY)
        cubicTo(
            cx + waistHalfW * 1.08f, KinematicsEngine.lerp(shoulderY, hipY, 0.72f),
            cx + shoulderHalfW * 0.96f, KinematicsEngine.lerp(shoulderY, hipY, 0.45f),
            cx + shoulderHalfW, shoulderY
        )
        quadraticTo(cx, shoulderY - 6f, cx - shoulderHalfW, shoulderY)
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
            startX = cx - shoulderHalfW,
            endX = cx + shoulderHalfW
        )
    )
    drawLine(
        color = accent.copy(alpha = 0.35f),
        start = Offset(cx - shoulderHalfW * 0.65f, shoulderY + 6f),
        end = Offset(cx - waistHalfW * 0.72f, hipY - 3f),
        strokeWidth = 1.1f
    )
    drawLine(
        color = accent.copy(alpha = 0.35f),
        start = Offset(cx + shoulderHalfW * 0.65f, shoulderY + 6f),
        end = Offset(cx + waistHalfW * 0.72f, hipY - 3f),
        strokeWidth = 1.1f
    )
    if (!isBackView) {
        drawOval(
            color = GymStudioPalette.SkinMid,
            topLeft = Offset(cx - 7.5f, shoulderY - 5.5f),
            size = Size(15f, 7f)
        )
    } else {
        // Subtle center spine seam for rear-facing view
        drawLine(
            color = Color.White.copy(alpha = 0.08f),
            start = Offset(cx, shoulderY + 4f),
            end = Offset(cx, hipY - 4f),
            strokeWidth = 1.0f
        )
    }
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(GymStudioPalette.ShortsLight, GymStudioPalette.ShortsDark),
            startY = hipY - 4f,
            endY = hipY + 18f
        ),
        topLeft = Offset(cx - waistHalfW - 2.5f, hipY - 4f),
        size = Size((waistHalfW + 2.5f) * 2f, 20f),
        cornerRadius = CornerRadius(7f, 7f)
    )
}

/**
 * Draws a front-view modern training sneaker planted firmly on [floorY].
 */
internal fun DrawScope.drawFrontTrainingSneaker(
    cx: Float,
    floorY: Float,
    accent: Color
) {
    drawFloorShadow(cx, floorY, 13f, 3.2f, 0.55f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(GymStudioPalette.ShoeUpperLight, GymStudioPalette.ShoeUpperDark),
            startY = floorY - 11f,
            endY = floorY - 3f
        ),
        topLeft = Offset(cx - 9f, floorY - 10.5f),
        size = Size(18f, 7.5f),
        cornerRadius = CornerRadius(4.5f, 4.5f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(GymStudioPalette.ShoeSole, GymStudioPalette.ShoeSoleShadow),
            startY = floorY - 3.5f,
            endY = floorY
        ),
        topLeft = Offset(cx - 9.5f, floorY - 3.5f),
        size = Size(19f, 3.5f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawLine(
        color = accent.copy(alpha = 0.8f),
        start = Offset(cx - 5f, floorY - 5.5f),
        end = Offset(cx + 5f, floorY - 5.5f),
        strokeWidth = 1.2f,
        cap = StrokeCap.Round
    )
}

// =========================================================================
//  FREE-WEIGHT, BENCH, MAT & PULL-UP RIG PRIMITIVES
// =========================================================================

/**
 * Draws a sleek commercial matte-black hex/beveled dumbbell with knurled chrome handle.
 */
internal fun DrawScope.drawDumbbell(
    center: Offset,
    angleDeg: Float = 0f,
    accent: Color,
    scale: Float = 1f
) {
    withTransform({
        translate(center.x, center.y)
        rotate(degrees = angleDeg, pivot = Offset.Zero)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        // Knurled chrome handle
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(GymStudioPalette.ChromeBright, GymStudioPalette.ChromeMid, GymStudioPalette.ChromeDark),
                startY = -2.2f,
                endY = 2.2f
            ),
            topLeft = Offset(-12f, -2.1f),
            size = Size(24f, 4.2f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
        // Left & right matte rubber heads
        for (side in listOf(-1f, 1f)) {
            val headX = side * 9.5f - 4.2f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF3A485E), Color(0xFF1A2232), Color(0xFF0B0F18)),
                    startY = -8.5f,
                    endY = 8.5f
                ),
                topLeft = Offset(headX, -8.2f),
                size = Size(8.4f, 16.4f),
                cornerRadius = CornerRadius(2.8f, 2.8f)
            )
            drawRoundRect(
                color = GymStudioPalette.SteelRim.copy(alpha = 0.4f),
                topLeft = Offset(headX, -8.2f),
                size = Size(8.4f, 16.4f),
                cornerRadius = CornerRadius(2.8f, 2.8f),
                style = Stroke(width = 0.85f)
            )
            drawLine(
                color = accent.copy(alpha = 0.7f),
                start = Offset(headX + 4.2f, -6.2f),
                end = Offset(headX + 4.2f, 6.2f),
                strokeWidth = 1.0f
            )
        }
    }
}

/**
 * Draws a matte cast-iron competition kettlebell hanging from [handleCenter].
 */
internal fun DrawScope.drawKettlebell(
    handleCenter: Offset,
    angleDeg: Float = 0f,
    accent: Color
) {
    withTransform({
        translate(handleCenter.x, handleCenter.y)
        rotate(degrees = angleDeg, pivot = Offset.Zero)
    }) {
        // Steel arched handle
        drawArc(
            color = GymStudioPalette.ChromeMid,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(-7.5f, -3.5f),
            size = Size(15f, 15f),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )
        // Matte cast-iron bell sphere
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0A0F18)),
                center = Offset(-3f, 10f),
                radius = 13f
            ),
            radius = 10.5f,
            center = Offset(0f, 13.5f)
        )
        drawCircle(
            color = accent.copy(alpha = 0.55f),
            radius = 10.5f,
            center = Offset(0f, 13.5f),
            style = Stroke(width = 0.9f)
        )
    }
}

/**
 * Draws an elastic fabric resistance band under tension between [p1] and [p2].
 */
internal fun DrawScope.drawResistanceBand(
    p1: Offset,
    p2: Offset,
    accent: Color,
    thickness: Float = 3.6f
) {
    drawLine(
        color = accent.copy(alpha = 0.25f),
        start = p1,
        end = p2,
        strokeWidth = thickness + 3.5f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = p1,
        end = p2,
        strokeWidth = thickness,
        cap = StrokeCap.Round
    )
}

/**
 * Draws a commercial matte-black adjustable weight bench in side-profile.
 * [backrestAngleDeg] = 0f is flat horizontal; negative angles incline upward to the left.
 */
internal fun DrawScope.drawAdjustableBench(
    floorY: Float,
    seatCenterX: Float = 180f,
    backrestAngleDeg: Float = 0f
) {
    val benchY = 176f
    val rearFootX = seatCenterX - 58f
    val frontFootX = seatCenterX + 54f
    drawRubberMachineFoot(rearFootX, floorY, 16f)
    drawRubberMachineFoot(frontFootX, floorY, 16f)

    // Main horizontal frame rail & leg posts
    drawSteelBeam(Offset(rearFootX, floorY - 5f), Offset(frontFootX, floorY - 5f), thickness = 6.5f)
    drawSteelBeam(Offset(rearFootX + 8f, floorY - 5f), Offset(seatCenterX - 24f, benchY + 6f), thickness = 6.5f)
    drawSteelBeam(Offset(frontFootX - 8f, floorY - 5f), Offset(seatCenterX + 34f, benchY + 6f), thickness = 6.5f)

    // Front seat pad
    drawLeatherPad(
        center = Offset(seatCenterX + 28f, benchY),
        width = 36f,
        height = 12f,
        angleDeg = if (backrestAngleDeg < -10f) 10f else 0f,
        cornerRadius = 5f
    )
    // Backrest pad pivoted at hinge
    val hinge = Offset(seatCenterX + 6f, benchY)
    val rad = backrestAngleDeg * PI.toFloat() / 180f
    val backLen = 68f
    val backCenter = Offset(
        hinge.x - cos(rad) * (backLen / 2f),
        hinge.y + sin(rad) * (backLen / 2f)
    )
    drawLeatherPad(
        center = backCenter,
        width = backLen,
        height = 13f,
        angleDeg = -backrestAngleDeg,
        cornerRadius = 5.5f
    )
}

/**
 * Draws a thick high-density charcoal exercise mat resting on [floorY].
 */
internal fun DrawScope.drawExerciseMat(
    floorY: Float,
    leftX: Float = 54f,
    rightX: Float = 306f,
    accent: Color
) {
    drawFloorShadow((leftX + rightX) / 2f, floorY, (rightX - leftX) * 0.5f, 3.5f, 0.4f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF283448), Color(0xFF121927)),
            startY = floorY - 6.5f,
            endY = floorY
        ),
        topLeft = Offset(leftX, floorY - 6.5f),
        size = Size(rightX - leftX, 6.5f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawLine(
        color = accent.copy(alpha = 0.4f),
        start = Offset(leftX + 4f, floorY - 5.5f),
        end = Offset(rightX - 4f, floorY - 5.5f),
        strokeWidth = 0.9f
    )
}

/**
 * Draws a commercial matte-black steel pull-up rig with knurled horizontal bar.
 */
internal fun DrawScope.drawPullUpBarFrame(
    floorY: Float,
    barY: Float = 34f,
    cx: Float = 180f
) {
    drawRubberMachineFoot(cx - 72f, floorY, 16f)
    drawRubberMachineFoot(cx + 72f, floorY, 16f)
    drawSteelBeam(Offset(cx - 72f, floorY - 5f), Offset(cx - 72f, barY), thickness = 7.5f)
    drawSteelBeam(Offset(cx + 72f, floorY - 5f), Offset(cx + 72f, barY), thickness = 7.5f)
    drawChromeBar(Offset(cx - 74f, barY), Offset(cx + 74f, barY), thickness = 5.0f)
}

/**
 * Draws a complete commercial functional-trainer cable column:
 * selectorized weight stack + vertical chrome height-adjustment post + sliding pulley carriage +
 * overhead boom/crown pulley, and routes the braided steel cable continuously from the moving
 * weight stack through the pulleys to [cableTarget].
 *
 * Returns the exact carriage pulley center so callers can layer handles or extra routing cleanly.
 */
internal fun DrawScope.drawCableTower(
    stackLeftX: Float,
    topY: Float,
    floorY: Float,
    stackWidth: Float = 54f,
    pulleyOnLeftSide: Boolean,
    pulleyY: Float,
    boomReachPx: Float = 0f,
    totalPlates: Int = 9,
    movingPlates: Int = 4,
    liftPx: Float,
    cableTarget: Offset,
    accent: Color,
    drawCableToTarget: Boolean = true
): Offset {
    val stackTop = drawCommercialWeightStack(
        leftX = stackLeftX,
        topY = topY,
        bottomY = floorY,
        width = stackWidth,
        totalPlates = totalPlates,
        movingPlates = movingPlates,
        liftPx = liftPx,
        accent = accent
    )

    val dir = if (pulleyOnLeftSide) -1f else 1f
    val columnX = if (pulleyOnLeftSide) stackLeftX - 10f else stackLeftX + stackWidth + 10f
    val crownY = topY + 6f
    val stackCrown = Offset(stackTop.x, crownY)
    val columnCrown = Offset(columnX, crownY)

    // Structural top cross-beam & base tie connecting stack to cable post
    drawSteelBeam(Offset(stackTop.x, crownY), columnCrown, thickness = 7.0f)
    drawSteelBeam(Offset(stackLeftX + if (pulleyOnLeftSide) 4f else stackWidth - 4f, floorY - 6f), Offset(columnX, floorY - 6f), thickness = 7.0f)

    // Vertical chrome adjustment rail & steel backing channel
    drawSteelBeam(Offset(columnX - dir * 3f, crownY), Offset(columnX - dir * 3f, floorY - 5f), thickness = 5.5f)
    drawChromeBar(Offset(columnX + dir * 2.5f, crownY + 4f), Offset(columnX + dir * 2.5f, floorY - 7f), thickness = 2.6f)
    drawRubberMachineFoot(columnX, floorY, 16f)

    // Optional overhead boom arm (e.g. Tricep Rope Pushdown / Lat Pulldown)
    val pulleyCenter = if (boomReachPx > 0.5f) {
        val boomEnd = Offset(columnX + dir * boomReachPx, crownY)
        drawSteelBeam(columnCrown, boomEnd, thickness = 6.5f)
        Offset(boomEnd.x, boomEnd.y + 7f)
    } else {
        // Sliding adjustable carriage block at pulleyY
        val carriageTop = pulleyY - 8f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(GymStudioPalette.SteelHighlight, GymStudioPalette.SteelDark),
                startY = carriageTop,
                endY = carriageTop + 16f
            ),
            topLeft = Offset(columnX - 7f, carriageTop),
            size = Size(14f, 16f),
            cornerRadius = CornerRadius(3.5f, 3.5f)
        )
        drawCircle(color = accent, radius = 2.2f, center = Offset(columnX - dir * 3f, pulleyY))
        Offset(columnX + dir * 8f, pulleyY)
    }

    // Continuous braided cable from moving weight stack -> crown pulleys -> active pulley -> target
    val cablePoints = buildList {
        add(stackTop)
        add(stackCrown)
        add(columnCrown)
        add(pulleyCenter)
        if (drawCableToTarget) add(cableTarget)
    }
    drawBraidedCable(cablePoints)

    // Pulley wheels rendered cleanly on top of cable bends
    drawPulleyWheel(stackCrown, radius = 4.8f, accent = null)
    drawPulleyWheel(columnCrown, radius = 4.8f, accent = null)
    drawPulleyWheel(pulleyCenter, radius = 5.8f, accent = accent)

    return pulleyCenter
}

/**
 * Draws a braided black nylon V-rope attachment (with chrome carabiner & rubber end-knobs)
 * connecting [cableAnchor] to [gripPoint] (and optional [farGripPoint] for 3D dual-tail spread).
 */
internal fun DrawScope.drawTricepRopeAttachment(
    cableAnchor: Offset,
    gripPoint: Offset,
    farGripPoint: Offset? = null,
    accent: Color
) {
    // Chrome swivel carabiner at top of rope
    drawCircle(color = GymStudioPalette.ChromeMid, radius = 3.2f, center = cableAnchor)
    drawCircle(color = Color(0xFF0B111C), radius = 1.4f, center = cableAnchor)

    fun drawRopeTail(endPt: Offset, isFar: Boolean) {
        val color = if (isFar) Color(0xFF1E293B) else Color(0xFF334155)
        drawLine(
            color = Color(0xFF06090F),
            start = cableAnchor,
            end = endPt,
            strokeWidth = 5.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = cableAnchor,
            end = endPt,
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
        // Molded rubber stopper bell at end of rope
        val dx = endPt.x - cableAnchor.x
        val dy = endPt.y - cableAnchor.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val knobCenter = Offset(endPt.x + (dx / len) * 4.5f, endPt.y + (dy / len) * 4.5f)
        drawCircle(color = Color(0xFF0F172A), radius = 4.6f, center = knobCenter)
        drawCircle(color = accent.copy(alpha = if (isFar) 0.4f else 0.8f), radius = 2.0f, center = knobCenter)
    }

    if (farGripPoint != null) drawRopeTail(farGripPoint, isFar = true)
    drawRopeTail(gripPoint, isFar = false)
}

/**
 * Draws a padded neoprene cable ankle cuff with metal D-ring around [ankle].
 */
internal fun DrawScope.drawAnkleCuff(
    ankle: Offset,
    dRingOffset: Offset,
    accent: Color
) {
    drawCircle(
        color = Color(0xFF0F172A),
        radius = 7.0f,
        center = ankle
    )
    drawCircle(
        color = accent.copy(alpha = 0.8f),
        radius = 7.0f,
        center = ankle,
        style = Stroke(width = 1.6f)
    )
    // Metal D-ring attaching to cable carabiner
    drawCircle(
        color = GymStudioPalette.ChromeBright,
        radius = 3.2f,
        center = dRingOffset,
        style = Stroke(width = 1.4f)
    )
}

/**
 * Draws a sculpted shoulder/deltoid cap seamlessly bridging torso and upper arm.
 */
internal fun DrawScope.drawDeltoidCap(
    shoulder: Offset,
    radius: Float = 9.5f,
    isFar: Boolean = false,
    isClothed: Boolean = true
) {
    val colors = when {
        isClothed && isFar -> listOf(GymStudioPalette.ApparelMid, GymStudioPalette.ApparelDark)
        isClothed -> listOf(GymStudioPalette.ApparelLight, GymStudioPalette.ApparelMid, GymStudioPalette.ApparelDark)
        isFar -> listOf(GymStudioPalette.SkinFarLight, GymStudioPalette.SkinFarDark)
        else -> listOf(GymStudioPalette.SkinLight, GymStudioPalette.SkinMid, GymStudioPalette.SkinShadow)
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = colors,
            center = Offset(shoulder.x - 2f, shoulder.y - 2f),
            radius = radius * 1.25f
        ),
        radius = radius,
        center = shoulder
    )
}
