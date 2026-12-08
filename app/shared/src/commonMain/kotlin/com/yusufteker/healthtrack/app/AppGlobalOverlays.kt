package com.yusufteker.healthtrack.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.HealthTab
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.ChallengesOverviewResponseDto
import com.yusufteker.healthtrack.core.model.ChallengeStatus
import com.yusufteker.healthtrack.core.model.DeviceHealthSnapshot
import com.yusufteker.healthtrack.core.model.DeviceWeightRecord
import com.yusufteker.healthtrack.core.model.FriendActivityType
import com.yusufteker.healthtrack.core.model.HealthReminderType
import com.yusufteker.healthtrack.core.model.UpdateStatus
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.model.WidgetTelemetrySnapshot
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.ChallengeRepository
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import com.yusufteker.healthtrack.core.sync.GamificationManager
import com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.sync.WidgetSnapshotBuilder
import com.yusufteker.healthtrack.core.utils.BleScaleBridge
import com.yusufteker.healthtrack.core.utils.DailyReminderNotifier
import com.yusufteker.healthtrack.core.utils.WidgetBridge
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.feature.gamification.presentation.GamificationSection
import com.yusufteker.healthtrack.feature.profile.presentation.ProfileTab
import com.yusufteker.healthtrack.feature.weight.presentation.components.BleScaleMeasureDialogContent
import com.yusufteker.healthtrack.feature.weight.presentation.components.BleScaleSheetCoordinator
import com.yusufteker.healthtrack.theme.AppThemeColor
import com.yusufteker.healthtrack.ui.components.ConfettiCelebrationOverlay
import com.yusufteker.healthtrack.ui.components.DailyRecapPopupDialog
import com.yusufteker.healthtrack.ui.components.ForceUpdateDialog
import com.yusufteker.healthtrack.ui.components.FriendActivityBannerHost
import com.yusufteker.healthtrack.ui.components.HealthSnackbarHost
import com.yusufteker.healthtrack.ui.components.MotivationalToastHost
import com.yusufteker.healthtrack.ui.components.NotificationPermissionDialog
import com.yusufteker.healthtrack.ui.components.WeeklySummaryPopupDialog
import com.yusufteker.healthtrack.ui.components.WidgetPromoDialog
import com.yusufteker.healthtrack.ui.components.WidgetQuickLogSheetOverlay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Renders all global overlays, popups, banners, celebration effects, and quick-log sheets
 * above the active app route inside the root [androidx.compose.foundation.layout.Box].
 */
@Composable
fun BoxScope.AppGlobalOverlays(
    session: UserSession,
    navState: AppNavigationState,
    pagerState: PagerState,
    tabOrder: List<HealthTab>,
    isDark: Boolean,
    currentThemeColor: AppThemeColor,
    currentLanguage: AppLanguage,
    isIosPlatform: Boolean,
    widgetSnapshot: WidgetTelemetrySnapshot?,
    challengeOverview: ChallengesOverviewResponseDto?,
    snackbarHostState: SnackbarHostState,
    tokenStorage: TokenStorage,
    database: HealthDatabase,
    apiClient: HealthApiClient,
    syncEngine: SyncEngine,
    deviceHealthSyncManager: DeviceHealthSyncManager,
    gamificationManager: GamificationManager,
    friendActivityMonitor: FriendActivityMonitor,
    challengeRepository: ChallengeRepository,
    widgetSnapshotBuilder: WidgetSnapshotBuilder,
    passiveBleScaleBridge: BleScaleBridge,
    widgetBridge: WidgetBridge,
    dailyReminderNotifier: DailyReminderNotifier,
    coroutineScope: CoroutineScope,
    onForceSyncFcmToken: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val profilePrefs = tokenStorage.profile
    val popupPrefs = tokenStorage.popups

    val passiveBleState by passiveBleScaleBridge.state.collectAsState()
    val activeCelebration by gamificationManager.currentCelebration.collectAsState()
    val activeMotivationalToast by gamificationManager.currentMotivationalToast.collectAsState()
    val activeFriendBanner by friendActivityMonitor.currentBanner.collectAsState()

    // ── 1. Force / Optional App Update Dialog ────────────────────────────
    when (val status = navState.updateStatus) {
        is UpdateStatus.ForceUpdateRequired -> {
            ForceUpdateDialog(config = status.config, isForceUpdate = true)
        }
        is UpdateStatus.OptionalUpdateAvailable -> {
            if (!navState.isOptionalUpdateDismissed) {
                ForceUpdateDialog(
                    config = status.config,
                    isForceUpdate = false,
                    onDismiss = { navState.isOptionalUpdateDismissed = true }
                )
            }
        }
        UpdateStatus.UpToDate -> Unit
    }

    // ── 2. Root Snackbar Host (when a full-screen modal covers the main Scaffold)
    if (navState.needsRootSnackbarHost(session)) {
        HealthSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 8.dp)
        )
    }

    // ── 3. In-App Friend Activity Banner (hidden in Guest Mode) ──────────
    if (!session.isGuest) {
        FriendActivityBannerHost(
            event = activeFriendBanner,
            onOpenLeaderboard = {
                friendActivityMonitor.markNotificationsAsRead()
                navState.isPremiumScreenOpen = false
                when (activeFriendBanner?.type) {
                    FriendActivityType.FOLLOW_REQUEST -> {
                        navState.gamificationSectionOpen = null
                        navState.isAnalyticsScreenOpen = false
                        navState.openProfile(ProfileTab.PROFILE_GOALS)
                    }
                    FriendActivityType.CHALLENGE_INVITE,
                    FriendActivityType.CHALLENGE_UPDATE -> {
                        navState.isProfileScreenOpen = false
                        navState.isAnalyticsScreenOpen = false
                        navState.gamificationSectionOpen = null
                        coroutineScope.launch {
                            challengeRepository.refresh(force = true)
                            pagerState.animateScrollToPage(
                                tabOrder.indexOf(HealthTab.CHALLENGE).coerceAtLeast(0)
                            )
                        }
                    }
                    else -> {
                        navState.isProfileScreenOpen = false
                        navState.isAnalyticsScreenOpen = false
                        navState.gamificationSectionOpen = GamificationSection.LEADERBOARD
                    }
                }
            },
            onDismiss = { friendActivityMonitor.dismissCurrentBanner() },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    // ── 4. Auto-Detected BLE Scale Dialog & Confirmation Banner ──────────
    if (navState.isAutoBlePopupOpen && !BleScaleSheetCoordinator.isManualSheetOpen) {
        val userHeight = profilePrefs.getHeight().takeIf { it > 50.0 } ?: 175.0
        val userAgeVal = profilePrefs.getAge().takeIf { it > 0 } ?: 26
        val userIsMaleVal = !profilePrefs.getGender().equals("FEMALE", ignoreCase = true)

        BleScaleMeasureDialogContent(
            bleState = passiveBleState,
            userHeightCm = userHeight,
            userAge = userAgeVal,
            userIsMale = userIsMaleVal,
            onRetryScan = { startPassiveBleScaleIfReady(session, tokenStorage, passiveBleScaleBridge) },
            onSaveReading = { reading ->
                navState.isAutoBlePopupOpen = false
                navState.lastAutoBleDismissOrSaveMs = currentTimeMillis()
                passiveBleScaleBridge.stopScan()

                coroutineScope.launch {
                    val nowMs = currentTimeMillis()
                    val todayIso = getTodayIso()
                    val snapshot = DeviceHealthSnapshot(
                        weights = listOf(
                            DeviceWeightRecord(
                                externalId = "ble_auto_$nowMs",
                                date = todayIso,
                                weightKg = reading.weightKg,
                                bodyFatPercent = reading.bodyFatPercent,
                                leanBodyMassKg = reading.leanBodyMassKg,
                                boneMassKg = reading.boneMassKg,
                                muscleMassKg = reading.muscleMassKg,
                                musclePercent = reading.musclePercent,
                                impedanceOhm = reading.impedanceOhm,
                                measuredAtMillis = nowMs,
                                sourcePackage = "ble.scale.auto",
                                sourceName = reading.scaleModel
                            )
                        ),
                        platformName = "Bluetooth (${reading.scaleModel})"
                    )
                    deviceHealthSyncManager.mergeSnapshot(
                        snapshot,
                        syncToCloud = session.isAuthenticated
                    )
                    profilePrefs.setWeight(reading.weightKg)
                    SmartNotificationAntiSpamPolicy.markDomainEngaged(
                        tokenStorage = tokenStorage,
                        type = HealthReminderType.WEIGHT,
                        nowMs = nowMs
                    )

                    val fatPart = reading.bodyFatPercent?.let {
                        " • %$it ${trEn("Yağ", "Fat", currentLanguage)}"
                    }.orEmpty()
                    val musclePart = reading.muscleMassKg?.let {
                        " • $it kg ${trEn("Kas", "Muscle", currentLanguage)}"
                    }.orEmpty()
                    val msg = trEn(
                        "Tartı ölçümü başarıyla kaydedildi: ${reading.weightKg} kg$fatPart$musclePart",
                        "Scale reading saved: ${reading.weightKg} kg$fatPart$musclePart",
                        currentLanguage
                    )
                    navState.autoScaleSuccessMessage = msg
                    delay(4500L)
                    if (navState.autoScaleSuccessMessage == msg) {
                        navState.autoScaleSuccessMessage = null
                    }
                    delay(5500L)
                    startPassiveBleScaleIfReady(session, tokenStorage, passiveBleScaleBridge)
                }
            },
            onDismiss = {
                navState.isAutoBlePopupOpen = false
                navState.lastAutoBleDismissOrSaveMs = currentTimeMillis()
                passiveBleScaleBridge.stopScan()
                coroutineScope.launch {
                    delay(12_000L)
                    startPassiveBleScaleIfReady(session, tokenStorage, passiveBleScaleBridge)
                }
            }
        )
    }

    BleScaleSavedBanner(
        visible = session.hasActiveSession && navState.autoScaleSuccessMessage != null,
        message = navState.autoScaleSuccessMessage,
        isDark = isDark,
        currentLanguage = currentLanguage,
        onDismiss = { navState.autoScaleSuccessMessage = null },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    )

    // ── 5. Motivational Toast & Confetti Celebration ─────────────────────
    MotivationalToastHost(
        event = activeMotivationalToast,
        onDismiss = { gamificationManager.dismissMotivationalToast() },
        modifier = Modifier.align(Alignment.TopCenter)
    )

    ConfettiCelebrationOverlay(
        event = activeCelebration,
        onDismiss = { gamificationManager.dismissCurrentCelebration() }
    )

    // ── 6. Notification Permission Dialog ────────────────────────────────
    if (navState.isNotifPermDialogVisible) {
        NotificationPermissionDialog(
            onAllowClick = {
                navState.isNotifPermDialogVisible = false
                dailyReminderNotifier.requestPermission { granted ->
                    if (granted) onForceSyncFcmToken()
                    onShowToast(
                        if (granted) {
                            trEn("Bildirimler açıldı!", "Notifications enabled!", currentLanguage)
                        } else {
                            trEn(
                                "Bildirim izni verilmedi. Profil > Bildirim & Tema'dan açabilirsiniz.",
                                "Notifications declined. You can enable them in Profile > Alerts & Theme.",
                                currentLanguage
                            )
                        }
                    )
                }
            },
            onLaterClick = { navState.isNotifPermDialogVisible = false }
        )
    }

    // ── 7. Daily Yesterday Recap Popup ───────────────────────────────────
    val activeDailyRecap = navState.dailyRecapPopupData
    val activeDailyChallenges = remember(challengeOverview) {
        challengeOverview?.activeChallenges?.filter {
            it.status == ChallengeStatus.ACTIVE.id
        }.orEmpty()
    }
    if (activeDailyRecap != null) {
        DailyRecapPopupDialog(
            recap = activeDailyRecap,
            activeChallenges = activeDailyChallenges,
            onOpenChallengeClick = { chId ->
                popupPrefs.markDailyRecapSeen(activeDailyRecap.todayIso, session.userId)
                navState.dailyRecapPopupData = null
                navState.pendingChallengeDetailId = chId
                coroutineScope.launch {
                    pagerState.animateScrollToPage(
                        tabOrder.indexOf(HealthTab.CHALLENGE).coerceAtLeast(0)
                    )
                }
            },
            onOpenWorkoutClick = {
                popupPrefs.markDailyRecapSeen(activeDailyRecap.todayIso, session.userId)
                navState.dailyRecapPopupData = null
                coroutineScope.launch {
                    pagerState.animateScrollToPage(
                        tabOrder.indexOf(HealthTab.WORKOUT).coerceAtLeast(0)
                    )
                }
            },
            onDismiss = {
                popupPrefs.markDailyRecapSeen(activeDailyRecap.todayIso, session.userId)
                navState.dailyRecapPopupData = null
            },
            onDisableDailyRecap = {
                popupPrefs.setDailyRecapPopupEnabled(false)
                popupPrefs.markDailyRecapSeen(activeDailyRecap.todayIso, session.userId)
                navState.dailyRecapPopupData = null
                onShowToast(
                    trEn(
                        "Günlük özet kapatıldı. Profil > Bildirim & Tema'dan tekrar açabilirsin.",
                        "Daily recap disabled. You can re-enable it in Profile > Alerts & Theme.",
                        currentLanguage
                    )
                )
            }
        )
    }

    // ── 8. Weekly Summary Popup ──────────────────────────────────────────
    val activeWeeklySummary = navState.weeklySummaryPopupData
    if (activeWeeklySummary != null) {
        WeeklySummaryPopupDialog(
            summary = activeWeeklySummary,
            onOpenAnalyticsClick = {
                popupPrefs.markWeeklySummarySeen(activeWeeklySummary.weekMondayIso, session.userId)
                navState.weeklySummaryPopupData = null
                navState.isAnalyticsScreenOpen = true
            },
            onDismiss = {
                popupPrefs.markWeeklySummarySeen(activeWeeklySummary.weekMondayIso, session.userId)
                navState.weeklySummaryPopupData = null
            },
            onDisableWeeklySummary = {
                popupPrefs.setWeeklySummaryPopupEnabled(false)
                popupPrefs.markWeeklySummarySeen(activeWeeklySummary.weekMondayIso, session.userId)
                navState.weeklySummaryPopupData = null
                onShowToast(
                    trEn(
                        "Haftalık özet kapatıldı. Profil > Bildirim & Tema'dan tekrar açabilirsin.",
                        "Weekly summary disabled. You can re-enable it in Profile > Alerts & Theme.",
                        currentLanguage
                    )
                )
            }
        )
    }

    // ── 9. Home Screen Widget Promo Dialog ───────────────────────────────
    if (navState.isWidgetPromoDialogVisible) {
        val promoSnapshot = widgetSnapshot ?: remember(session.userId) {
            widgetSnapshotBuilder.buildTodaySnapshot(session.userId)
        }
        WidgetPromoDialog(
            snapshot = promoSnapshot.copy(
                isDarkTheme = isDark,
                themeAccentId = currentThemeColor.id,
                languageCode = currentLanguage.code
            ),
            supportsOneTapPinning = widgetBridge.supportsOneTapPinning,
            isIosPlatform = isIosPlatform,
            onAddWidgetClick = {
                widgetBridge.requestAddWidget { success, msg ->
                    if (success) {
                        navState.isWidgetInstalled = true
                        navState.isWidgetPromoDialogVisible = false
                        if (!msg.isNullOrBlank()) onShowToast(msg)
                    }
                }
            },
            onDismissForToday = {
                popupPrefs.setLastWidgetReminderDate(getTodayIso())
                navState.isWidgetPromoDialogVisible = false
            },
            onDisableDailyReminder = {
                popupPrefs.setWidgetReminderEnabled(false)
                popupPrefs.setLastWidgetReminderDate(getTodayIso())
                navState.isWidgetPromoDialogVisible = false
                onShowToast(
                    trEn(
                        "Günlük widget hatırlatması kapatıldı. Profil > Bildirim & Tema'dan tekrar açabilirsin.",
                        "Daily widget reminder disabled. You can re-enable it in Profile > Alerts & Theme.",
                        currentLanguage
                    )
                )
            }
        )
    }

    // ── 10. Home Screen Widget Quick-Log Sheet Overlay ───────────────────
    val activeQuickLogMode = navState.widgetQuickLogMode
    if (activeQuickLogMode != null && session.hasActiveSession && !navState.isOnboardingVisible) {
        WidgetQuickLogSheetOverlay(
            initialMode = activeQuickLogMode,
            isDark = isDark,
            isTr = currentLanguage.code.lowercase().startsWith("tr"),
            defaultWeightKg = widgetSnapshot?.latestWeightKg,
            themeAccentId = currentThemeColor.id,
            languageCode = currentLanguage.code,
            tokenStorage = tokenStorage,
            database = database,
            apiClient = apiClient,
            widgetSnapshotBuilder = widgetSnapshotBuilder,
            widgetBridge = widgetBridge,
            syncEngine = syncEngine,
            onDismiss = { navState.widgetQuickLogMode = null },
            onQuotaExceeded = { navState.openPremium("quota_exceeded") }
        )
    }
}

@Composable
private fun BleScaleSavedBanner(
    visible: Boolean,
    message: String?,
    isDark: Boolean,
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val accent = Color(0xFF10B981)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isDark) Color(0xF0121A2A) else Color(0xF5FFFFFF),
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onDismiss)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trEn("Ölçüm Başarıyla Kaydedildi ✓", "Measurement Saved Successfully ✓", currentLanguage),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (message != null) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
