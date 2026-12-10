package com.yusufteker.healthtrack.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.HealthTab
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.ui.components.bounceClick
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val BottomBarRowHeight = 64.dp
private val AiButtonSize = 52.dp
private val AiButtonBottomPadding = BottomBarRowHeight - (AiButtonSize / 2)

/**
 * Planora-style floating glassmorphic pill bottom bar with a centered half-protruding
 * animated AI sparkle button. Automatically hides while the soft keyboard (IME) is visible.
 */
@Composable
fun HealthTrackBottomBar(
    tabOrder: List<HealthTab> = HealthTab.entries,
    selectedTab: HealthTab,
    isBottomBarVisible: Boolean,
    isGuest: Boolean,
    pendingChallengeInvitesCount: Int,
    currentLanguage: AppLanguage,
    onTabSelected: (HealthTab) -> Unit,
    onAiButtonClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val primaryColor = HealthColors.Primary
    val secondaryColor = HealthColors.Secondary
    val surfaceColor = if (isDark) Color(0xDC141824) else Color(0xF0FFFFFF)
    val pillShape = RoundedCornerShape(32.dp)
    val borderBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.03f))
        } else {
            listOf(Color.White.copy(alpha = 0.9f), primaryColor.copy(alpha = 0.2f))
        }
    )

    AnimatedVisibility(
        visible = imeBottom == 0 && isBottomBarVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = navBarsBottom + 10.dp)
        ) {
            Surface(
                color = surfaceColor,
                shape = pillShape,
                border = BorderStroke(1.dp, borderBrush),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = pillShape,
                        spotColor = if (isDark) Color.Black else primaryColor.copy(alpha = 0.25f),
                        ambientColor = if (isDark) Color.Black else primaryColor.copy(alpha = 0.15f)
                    )
            ) {
                val splitIndex = if (tabOrder.size == 4) 2 else -1
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(BottomBarRowHeight),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabOrder.forEachIndexed { index, tab ->
                        if (index == splitIndex) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        val title = tab.localizedTitle(currentLanguage)
                        FloatingBottomNavItem(
                            label = title,
                            selectedIcon = tab.selectedIcon(),
                            unselectedIcon = tab.unselectedIcon(),
                            isSelected = selectedTab == tab,
                            badgeCount = if (tab == HealthTab.CHALLENGE && !isGuest) pendingChallengeInvitesCount else 0,
                            onClick = { onTabSelected(tab) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            val aiButtonBgColor = if (isDark) Color(0xFF141824) else MaterialTheme.colorScheme.surface
            val a11yLabel = trEn("AI ile Fotoğraftan Analiz Et", "AI Photo Scan", currentLanguage)

            Box(
                modifier = Modifier
                    .padding(bottom = AiButtonBottomPadding)
                    .size(AiButtonSize)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        spotColor = primaryColor.copy(alpha = 0.4f),
                        ambientColor = primaryColor.copy(alpha = 0.2f)
                    )
                    .background(
                        color = aiButtonBgColor,
                        shape = CircleShape
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(colors = listOf(primaryColor, secondaryColor)),
                        shape = CircleShape
                    )
                    .bounceClick()
                    .semantics {
                        contentDescription = a11yLabel
                        role = Role.Button
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onAiButtonClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                HealthTrackAiSparkleIcon(
                    modifier = Modifier.size(36.dp),
                    strokeWidth = 2.dp,
                    gradientColors = listOf(primaryColor, secondaryColor)
                )
            }
        }
    }
}

@Composable
private fun FloatingBottomNavItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isSelected: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .height(BottomBarRowHeight)
            .bounceClick()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (badgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                            Text(
                                text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isSelected) selectedIcon else unselectedIcon,
                        contentDescription = label,
                        tint = contentColor
                    )
                }
            } else {
                Icon(
                    imageVector = if (isSelected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = contentColor
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                color = contentColor
            )
        }
    }
}

@Composable
private fun HealthTrackAiSparkleIcon(
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.dp,
    gradientColors: List<Color>
) {
    val infiniteTransition = rememberInfiniteTransition(label = "healthtrack_ai_sparkle")

    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_progress"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_glow"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_rotation"
    )

    val sparklePath = remember { Path() }

    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val strokePx = strokeWidth.toPx()
        val radius = (canvasWidth / 2f) - (strokePx / 2f)
        val centerOffset = Offset(canvasWidth / 2f, canvasHeight / 2f)

        val rad = (rotationAngle * (PI / 180f)).toFloat()
        val brush = Brush.linearGradient(
            colors = gradientColors,
            start = Offset(centerOffset.x - radius * cos(rad), centerOffset.y - radius * sin(rad)),
            end = Offset(centerOffset.x + radius * cos(rad), centerOffset.y + radius * sin(rad))
        )

        val glowStroke = Stroke(width = 1.dp.toPx())
        val p = animProgress
        for (spec in AI_SPARKLE_SPECS) {
            val alpha = when {
                p < spec.appearStart -> 0f
                p in spec.appearStart..spec.appearEnd -> (p - spec.appearStart) / (spec.appearEnd - spec.appearStart)
                p in spec.appearEnd..spec.fadeStart -> 1f
                p in spec.fadeStart..spec.fadeEnd -> 1f - (p - spec.fadeStart) / (spec.fadeEnd - spec.fadeStart)
                else -> 0f
            }

            if (alpha > 0f) {
                val scale = when {
                    p < spec.appearStart -> 0.3f
                    p in spec.appearStart..spec.appearEnd -> 0.3f + 0.7f * ((p - spec.appearStart) / (spec.appearEnd - spec.appearStart))
                    p in spec.appearEnd..spec.fadeStart -> 1f
                    p in spec.fadeStart..spec.fadeEnd -> 1f - 0.3f * ((p - spec.fadeStart) / (spec.fadeEnd - spec.fadeStart))
                    else -> 0.3f
                }

                val cx = canvasWidth * spec.cxFraction
                val cy = canvasHeight * spec.cyFraction
                val r = canvasWidth * spec.radiusFraction * scale

                sparklePath.reset()
                sparklePath.moveTo(cx, cy - r)
                sparklePath.quadraticTo(cx, cy, cx + r, cy)
                sparklePath.quadraticTo(cx, cy, cx, cy + r)
                sparklePath.quadraticTo(cx, cy, cx - r, cy)
                sparklePath.quadraticTo(cx, cy, cx, cy - r)
                sparklePath.close()

                drawPath(
                    path = sparklePath,
                    brush = brush,
                    alpha = alpha
                )
                drawPath(
                    path = sparklePath,
                    color = Color.White.copy(alpha = alpha * glowAlpha),
                    style = glowStroke
                )
            }
        }
    }
}

private data class AiSparkleSpec(
    val cxFraction: Float,
    val cyFraction: Float,
    val radiusFraction: Float,
    val appearStart: Float,
    val appearEnd: Float,
    val fadeStart: Float = 0.75f,
    val fadeEnd: Float = 0.95f
)

private val AI_SPARKLE_SPECS = listOf(
    AiSparkleSpec(0.50f, 0.54f, 0.22f, 0.00f, 0.20f),
    AiSparkleSpec(0.68f, 0.30f, 0.13f, 0.20f, 0.40f),
    AiSparkleSpec(0.32f, 0.34f, 0.09f, 0.40f, 0.60f)
)

private fun HealthTab.selectedIcon(): ImageVector = when (this) {
    HealthTab.FOOD -> Icons.Filled.Restaurant
    HealthTab.WORKOUT -> Icons.Filled.FitnessCenter
    HealthTab.WEIGHT -> Icons.Filled.MonitorWeight
    HealthTab.CHALLENGE -> Icons.Filled.MilitaryTech
}

private fun HealthTab.unselectedIcon(): ImageVector = when (this) {
    HealthTab.FOOD -> Icons.Outlined.Restaurant
    HealthTab.WORKOUT -> Icons.Outlined.FitnessCenter
    HealthTab.WEIGHT -> Icons.Outlined.MonitorWeight
    HealthTab.CHALLENGE -> Icons.Outlined.MilitaryTech
}
