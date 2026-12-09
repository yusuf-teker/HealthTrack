package com.yusufteker.healthtrack.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import healthtrack.app.shared.generated.resources.Res
import healthtrack.app.shared.generated.resources.ic_analytics
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.GamificationSummary
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.utils.ExternalApp
import com.yusufteker.healthtrack.core.utils.ExternalAppLauncher
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.AvatarImage
import com.yusufteker.healthtrack.ui.components.GradientText
import com.yusufteker.healthtrack.ui.components.ShimmeringStreakPill
import com.yusufteker.healthtrack.ui.components.bounceClick

/**
 * Main dashboard top bar:
 * - Left: Brand "H" pod (expands Planora "P" ecosystem switcher on click)
 * - Center: Streak / Level pill
 * - Right: AI Analytics button, Leaderboard button, and Profile avatar button with notification badge
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTrackTopBar(
    session: UserSession,
    gamificationSummary: GamificationSummary,
    hasProfileNotificationBadge: Boolean,
    isEcoSwitcherOpen: Boolean,
    currentLanguage: AppLanguage,
    appLauncher: ExternalAppLauncher,
    onToggleEcoSwitcher: () -> Unit,
    onShowToast: (String) -> Unit,
    onOpenGamificationOverview: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenProfile: () -> Unit
) {
    CenterAlignedTopAppBar(
        navigationIcon = {
            Row(
                modifier = Modifier.padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BrandMarkPod(onClick = onToggleEcoSwitcher)

                PlanoraSwitcherPod(
                    visible = isEcoSwitcherOpen,
                    appLauncher = appLauncher,
                    currentLanguage = currentLanguage,
                    onShowToast = onShowToast
                )
            }
        },
        title = {
            ShimmeringStreakPill(
                streakDays = gamificationSummary.currentStreakDays,
                isActiveToday = gamificationSummary.isActiveToday,
                level = gamificationSummary.level,
                onClick = onOpenGamificationOverview
            )
        },
        actions = {
            IconButton(
                onClick = onOpenAnalytics,
                modifier = Modifier.size(38.dp).bounceClick()
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_analytics),
                    contentDescription = str("AI Analiz & Rapor", "AI Analytics & Reports"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (!session.isGuest) {
                IconButton(
                    onClick = onOpenLeaderboard,
                    modifier = Modifier.size(38.dp).bounceClick()
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = str("Liderlik Tablosu", "Leaderboard"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ProfileBadgeActionButton(
                session = session,
                hasNotificationBadge = hasProfileNotificationBadge,
                onClick = onOpenProfile,
                modifier = Modifier.padding(end = 6.dp)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun BrandMarkPod(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        HealthColors.GradientPrimary.first().copy(alpha = 0.22f),
                        HealthColors.GradientPrimary.last().copy(alpha = 0.18f)
                    )
                )
            )
            .bounceClick()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        GradientText(
            text = "H",
            colors = HealthColors.GradientPrimary,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
        )
    }
}

@Composable
private fun PlanoraSwitcherPod(
    visible: Boolean,
    appLauncher: ExternalAppLauncher,
    currentLanguage: AppLanguage,
    onShowToast: (String) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandHorizontally(),
        exit = fadeOut() + shrinkHorizontally()
    ) {
        val isPlanoraInstalled = remember(visible) {
            appLauncher.isAppInstalled(ExternalApp.PLANORA)
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF6366F1).copy(alpha = 0.22f),
                            Color(0xFF8B5CF6).copy(alpha = 0.18f)
                        )
                    )
                )
                .bounceClick()
                .clickable {
                    if (isPlanoraInstalled) {
                        appLauncher.openApp(ExternalApp.PLANORA)
                    } else {
                        onShowToast(
                            trEn(
                                "Planora uygulaması cihazınızda yüklü değil.",
                                "Planora app is not installed on your device.",
                                currentLanguage
                            )
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            GradientText(
                text = "P",
                colors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
            )
        }
    }
}

@Composable
private fun ProfileBadgeActionButton(
    session: UserSession,
    hasNotificationBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(38.dp).bounceClick()
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (!session.isGuest || !session.profileImageUrl.isNullOrBlank()) {
                val fallbackInitial = session.name.trim()
                    .ifBlank { session.username.trim() }
                    .ifBlank { "U" }
                AvatarImage(
                    profileImageUrl = session.profileImageUrl,
                    fallbackInitial = fallbackInitial,
                    modifier = Modifier
                        .size(30.dp)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            shape = CircleShape
                        ),
                    textStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    imageSizePx = 120
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = str("Profil & Ayarlar", "Profile & Settings"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (hasNotificationBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                )
            }
        }
    }
}
