package com.yusufteker.healthtrack.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.HealthTab
import com.yusufteker.healthtrack.core.i18n.AppLanguage

/**
 * Main 4-tab bottom navigation bar. Automatically hides while the soft keyboard (IME)
 * is visible so input forms retain maximum viewport space.
 */
@Composable
fun HealthTrackBottomBar(
    tabOrder: List<HealthTab> = HealthTab.entries,
    selectedTab: HealthTab,
    isBottomBarVisible: Boolean,
    isGuest: Boolean,
    pendingChallengeInvitesCount: Int,
    currentLanguage: AppLanguage,
    onTabSelected: (HealthTab) -> Unit
) {
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    AnimatedVisibility(
        visible = imeBottom == 0 && isBottomBarVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                    thickness = 0.5.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                val bottomInsetPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val itemColors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary
                )

                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
                    modifier = Modifier.height(58.dp + bottomInsetPadding)
                ) {
                    tabOrder.forEach { tab ->
                        val title = tab.localizedTitle(currentLanguage)
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { onTabSelected(tab) },
                            icon = {
                                if (tab == HealthTab.CHALLENGE) {
                                    BadgedBox(
                                        badge = {
                                            if (!isGuest && pendingChallengeInvitesCount > 0) {
                                                Badge(containerColor = MaterialTheme.colorScheme.error) {
                                                    Text(
                                                        text = if (pendingChallengeInvitesCount > 9) "9+" else pendingChallengeInvitesCount.toString(),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(imageVector = tab.icon(), contentDescription = title)
                                    }
                                } else {
                                    Icon(imageVector = tab.icon(), contentDescription = title)
                                }
                            },
                            label = { Text(title) },
                            colors = itemColors
                        )
                    }
                }
            }
        }
    }
}

private fun HealthTab.icon(): ImageVector = when (this) {
    HealthTab.FOOD -> Icons.Default.Restaurant
    HealthTab.WORKOUT -> Icons.Default.FitnessCenter
    HealthTab.WEIGHT -> Icons.Default.MonitorWeight
    HealthTab.CHALLENGE -> Icons.Default.MilitaryTech
}
