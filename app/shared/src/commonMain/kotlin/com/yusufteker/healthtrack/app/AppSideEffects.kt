package com.yusufteker.healthtrack.app

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.yusufteker.healthtrack.HealthTab
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import com.yusufteker.healthtrack.core.model.CheckAppVersionUseCase
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.FriendActivityType
import com.yusufteker.healthtrack.core.model.HealthReminderType
import com.yusufteker.healthtrack.core.model.PushTokenBus
import com.yusufteker.healthtrack.core.model.SyncStatus
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.model.WeightEntry
import com.yusufteker.healthtrack.core.model.WeightReminderFrequency
import com.yusufteker.healthtrack.core.model.WidgetTelemetrySnapshot
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency
import com.yusufteker.healthtrack.core.model.toDeviceHealthSnapshot
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.ChallengeRepository
import com.yusufteker.healthtrack.core.sync.DailyRecapBuilder
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import com.yusufteker.healthtrack.core.sync.SmartNotificationAntiSpamPolicy
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.sync.WeeklySummaryBuilder
import com.yusufteker.healthtrack.core.sync.WidgetSnapshotBuilder
import com.yusufteker.healthtrack.core.utils.BleScaleBridge
import com.yusufteker.healthtrack.core.utils.BleScaleScanState
import com.yusufteker.healthtrack.core.utils.DailyReminderNotifier
import com.yusufteker.healthtrack.core.utils.DeviceHealthBridge
import com.yusufteker.healthtrack.core.utils.HuaweiDeepLinkBus
import com.yusufteker.healthtrack.core.utils.MealSlotResolver
import com.yusufteker.healthtrack.core.utils.WeeklyReportNotifier
import com.yusufteker.healthtrack.core.utils.WidgetBridge
import com.yusufteker.healthtrack.core.utils.WidgetDeepLinkBus
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getCurrentLocalHour
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.feature.gamification.presentation.GamificationSection
import com.yusufteker.healthtrack.feature.weight.presentation.components.BleScaleSheetCoordinator
import com.yusufteker.healthtrack.theme.AppThemeColor
import com.yusufteker.healthtrack.ui.components.WidgetQuickLogMode
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val RAW_APNS_HEX_REGEX = Regex("^[0-9a-fA-F]{64}$")
private const val AUTO_SYNC_RESUME_INTERVAL_MS = 5 * 60 * 1000L
private const val NOTIF_PROMPT_COOLDOWN_MS = 3L * 24 * 60 * 60 * 1000L
private const val BLE_POPUP_COOLDOWN_MS = 12_000L

/**
 * Reconciles all local scheduled reminders (workout, weight, food, weekly WhatsApp)
 * with current user preferences and today's logged records.
 */
fun syncSmartRemindersForSession(
    session: UserSession,
    database: HealthDatabase,
    tokenStorage: TokenStorage,
    dailyReminderNotifier: DailyReminderNotifier,
    weeklyReportNotifier: WeeklyReportNotifier
) {
    val reminderPrefs = tokenStorage.reminders
    val profilePrefs = tokenStorage.profile

    if (session.hasActiveSession && session.userId != 0) {
        val today = getTodayIso()
        val hasWorkoutToday = database.getWorkouts(session.userId, today)
            .any { !it.isDailySteps && !it.isDeleted }
        val hasFoodToday = database.getFoods(session.userId, today)
            .any { !it.isDeleted && (it.items.isNotEmpty() || it.totalCalories > 0) }
        val weights = database.getWeights(session.userId)
        val hasWeightToday = weights.any { it.date == today && !it.isDeleted }
        val latestWeightTs = weights.maxOfOrNull { it.updatedAt }

        if (reminderPrefs.getWorkoutReminderFrequency() != WorkoutReminderFrequency.OFF) {
            dailyReminderNotifier.scheduleEveningWorkoutReminder(
                hour = reminderPrefs.getWorkoutReminderHour(),
                minute = reminderPrefs.getWorkoutReminderMinute(),
                skipToday = hasWorkoutToday,
                minDaysDelay = SmartNotificationAntiSpamPolicy.requiredBackoffDays(
                    reminderPrefs.getIgnoredWorkoutNotificationCount()
                )
            )
        } else {
            dailyReminderNotifier.cancelEveningWorkoutReminder()
        }

        val weightFreq = reminderPrefs.getWeightReminderFrequency()
        if (weightFreq != WeightReminderFrequency.OFF) {
            dailyReminderNotifier.scheduleMorningWeightReminder(
                hour = reminderPrefs.getWeightReminderHour(),
                minute = reminderPrefs.getWeightReminderMinute(),
                frequency = weightFreq,
                lastWeightTimestamp = latestWeightTs,
                skipToday = hasWeightToday,
                minDaysDelay = SmartNotificationAntiSpamPolicy.requiredBackoffDays(
                    reminderPrefs.getIgnoredWeightNotificationCount()
                )
            )
        } else {
            dailyReminderNotifier.cancelMorningWeightReminder()
        }

        if (reminderPrefs.isFoodReminderEnabled()) {
            dailyReminderNotifier.scheduleMiddayFoodReminder(
                hour = 13,
                minute = 30,
                skipToday = hasFoodToday,
                minDaysDelay = SmartNotificationAntiSpamPolicy.requiredBackoffDays(
                    reminderPrefs.getIgnoredFoodNotificationCount()
                )
            )
        } else {
            dailyReminderNotifier.cancelMiddayFoodReminder()
        }

        if (profilePrefs.isAutoWeeklyWhatsAppEnabled()) {
            weeklyReportNotifier.scheduleSundayEveningReminder(hour = 21, minute = 0)
        } else {
            weeklyReportNotifier.cancelSundayEveningReminder()
        }
    } else {
        dailyReminderNotifier.cancelEveningWorkoutReminder()
        dailyReminderNotifier.cancelMorningWeightReminder()
        dailyReminderNotifier.cancelMiddayFoodReminder()
        weeklyReportNotifier.cancelSundayEveningReminder()
    }
}

/**
 * Starts passive BLE scale scanning using the active user's profile biometrics when permitted.
 */
fun startPassiveBleScaleIfReady(
    session: UserSession,
    tokenStorage: TokenStorage,
    passiveBleScaleBridge: BleScaleBridge
) {
    if (session.hasActiveSession && session.userId != 0 && passiveBleScaleBridge.isSupported) {
        val profilePrefs = tokenStorage.profile
        val height = profilePrefs.getHeight().takeIf { it > 50.0 } ?: 175.0
        val age = profilePrefs.getAge().takeIf { it > 0 } ?: 26
        val isMale = !profilePrefs.getGender().equals("FEMALE", ignoreCase = true)
        passiveBleScaleBridge.startPassiveScanIfPermitted(height, age, isMale)
    }
}

/**
 * Coordinates app-level background side effects:
 * - Version update checks
 * - Smart reminder scheduling & widget telemetry sync
 * - Push token registration & friend activity polling
 * - Passive BLE scale detection & resume/pause lifecycle syncing
 * - Widget & Huawei OAuth deep-link handling
 * - Periodic popup gating (notification permission, daily recap, weekly summary)
 */
@Composable
fun AppSideEffects(
    session: UserSession,
    navState: AppNavigationState,
    pagerState: PagerState,
    tabOrder: List<HealthTab>,
    selectedTab: HealthTab,
    isDark: Boolean,
    currentThemeColor: AppThemeColor,
    currentLanguage: AppLanguage,
    isIosPlatform: Boolean,
    currentAppVersion: String,
    widgetSnapshot: WidgetTelemetrySnapshot?,
    tokenStorage: TokenStorage,
    database: HealthDatabase,
    syncEngine: SyncEngine,
    deviceHealthSyncManager: DeviceHealthSyncManager,
    friendActivityMonitor: FriendActivityMonitor,
    challengeRepository: ChallengeRepository,
    apiClient: HealthApiClient,
    checkAppVersionUseCase: CheckAppVersionUseCase,
    widgetSnapshotBuilder: WidgetSnapshotBuilder,
    weeklySummaryBuilder: WeeklySummaryBuilder,
    dailyRecapBuilder: DailyRecapBuilder,
    deviceHealthBridge: DeviceHealthBridge,
    passiveBleScaleBridge: BleScaleBridge,
    widgetBridge: WidgetBridge,
    dailyReminderNotifier: DailyReminderNotifier,
    weeklyReportNotifier: WeeklyReportNotifier,
    coroutineScope: CoroutineScope,
    onRegisterFcmTokenRequested: (suspend (Boolean) -> Unit) -> Unit,
    onShowToast: (String) -> Unit
) {
    val profilePrefs = tokenStorage.profile
    val reminderPrefs = tokenStorage.reminders
    val popupPrefs = tokenStorage.popups
    val deviceSyncPrefs = tokenStorage.deviceSync

    val observedPushToken by PushTokenBus.tokenFlow.collectAsState()
    val passiveBleState by passiveBleScaleBridge.state.collectAsState()
    var lastRegisteredFcmKey by remember { mutableStateOf<String?>(null) }
    var inFlightFcmKey by remember { mutableStateOf<String?>(null) }

    // ── 1. App Version Check ─────────────────────────────────────────────
    LaunchedEffect(currentAppVersion) {
        delay(1500L)
        val evaluated = withContext(Dispatchers.Default) {
            apiClient.fetchAppVersionConfig().getOrNull()?.let { config ->
                checkAppVersionUseCase.evaluate(currentAppVersion, config)
            }
        }
        if (evaluated != null) {
            navState.updateStatus = evaluated
        }
    }

    // ── 2. Smart Reminder Re-Sync ────────────────────────────────────────
    LaunchedEffect(session.hasActiveSession, session.userId, widgetSnapshot?.updatedAtMs) {
        withContext(Dispatchers.Default) {
            if (session.hasActiveSession) {
                reminderPrefs.setLastAppActiveAtMs(currentTimeMillis())
            }
            syncSmartRemindersForSession(
                session = session,
                database = database,
                tokenStorage = tokenStorage,
                dailyReminderNotifier = dailyReminderNotifier,
                weeklyReportNotifier = weeklyReportNotifier
            )
        }
    }

    // ── 3. Live Push Bus & FCM Registration ──────────────────────────────
    LaunchedEffect(Unit) {
        friendActivityMonitor.observeLivePushBus()
    }

    suspend fun syncFcmTokenIfNeeded(force: Boolean = false) {
        val currentSession = tokenStorage.sessionFlow.value
        if (!currentSession.isAuthenticated || currentSession.userId <= 0) {
            lastRegisteredFcmKey = null
            inFlightFcmKey = null
            return
        }
        val candidate = (PushTokenBus.tokenFlow.value ?: tokenStorage.getFcmToken())?.trim()
        if (candidate.isNullOrBlank() || (isIosPlatform && RAW_APNS_HEX_REGEX.matches(candidate))) {
            if (isIosPlatform && tokenStorage.getFcmToken()?.let { RAW_APNS_HEX_REGEX.matches(it) } == true) {
                tokenStorage.setFcmToken(null)
            }
            return
        }
        val key = "${currentSession.userId}:$candidate"
        if (!force && (key == lastRegisteredFcmKey || key == inFlightFcmKey)) return
        inFlightFcmKey = key

        val platformLabel = if (isIosPlatform) "HEALTHTRACK_IOS" else "HEALTHTRACK_ANDROID"
        val result = withContext(Dispatchers.Default) {
            apiClient.registerFcmToken(candidate, platformLabel)
        }
        result
            .onSuccess {
                lastRegisteredFcmKey = key
                if (inFlightFcmKey == key) inFlightFcmKey = null
                Napier.d(
                    "FCM token registered for userId=${currentSession.userId} ($platformLabel)",
                    tag = "FCM"
                )
            }
            .onFailure { err ->
                if (inFlightFcmKey == key) inFlightFcmKey = null
                Napier.w(
                    "FCM token register failed, will retry on resume: ${err.message}",
                    tag = "FCM"
                )
            }
    }

    LaunchedEffect(Unit) {
        onRegisterFcmTokenRequested { force -> syncFcmTokenIfNeeded(force) }
    }

    LaunchedEffect(session.isAuthenticated, session.userId, observedPushToken) {
        if (session.isAuthenticated && session.userId > 0) {
            syncFcmTokenIfNeeded()
        } else {
            lastRegisteredFcmKey = null
        }
    }

    // ── 4. Friend Activity Polling & Challenge Refresh ───────────────────
    suspend fun checkFriendUpdatesAndNotify(force: Boolean = false) {
        val currentSession = tokenStorage.sessionFlow.value
        if (!currentSession.isAuthenticated || currentSession.userId <= 0) return
        val newlyDetected = withContext(Dispatchers.Default) {
            friendActivityMonitor.checkForUpdates(
                userId = currentSession.userId,
                force = force
            )
        }
        newlyDetected
            .filter { it.type != FriendActivityType.WORKOUT }
            .forEach { event ->
                dailyReminderNotifier.sendFriendActivityNotification(
                    id = event.id,
                    title = event.localizedTitle(currentLanguage),
                    body = event.localizedMessage(currentLanguage),
                    targetTab = "LEADERBOARD"
                )
            }
    }

    LaunchedEffect(session.isAuthenticated, session.isGuest, session.userId) {
        if (session.isAuthenticated && !session.isGuest && session.userId > 0) {
            checkFriendUpdatesAndNotify(force = true)
            launch { challengeRepository.refresh(force = true) }
        } else {
            friendActivityMonitor.clearAll()
            challengeRepository.clear()
        }
    }

    val isDashboardVisible = navState.isAuthenticatedDashboardVisible(session)
    LaunchedEffect(isDashboardVisible, session.userId) {
        if (isDashboardVisible) {
            checkFriendUpdatesAndNotify(force = false)
        }
    }

    // ── 5. Home Screen Widget Telemetry Sync & Deep Links ────────────────
    LaunchedEffect(widgetSnapshot, isDark, currentThemeColor, currentLanguage) {
        val snapshot = widgetSnapshot ?: return@LaunchedEffect
        widgetBridge.updateSnapshot(
            snapshot.copy(
                isDarkTheme = isDark,
                themeAccentId = currentThemeColor.id,
                languageCode = currentLanguage.code
            )
        )
    }

    val pendingDeepLink by WidgetDeepLinkBus.pendingTarget.collectAsState()
    LaunchedEffect(pendingDeepLink?.eventId, session.hasActiveSession, navState.isOnboardingVisible) {
        val target = pendingDeepLink ?: return@LaunchedEffect
        if (!session.hasActiveSession || navState.isOnboardingVisible) return@LaunchedEffect
        navState.closeAllModalsForDeepLink()
        if (target.tabName == "LEADERBOARD") {
            navState.gamificationSectionOpen = GamificationSection.LEADERBOARD
            WidgetDeepLinkBus.clearTarget()
            return@LaunchedEffect
        }
        if (target.tabName == "ANALYTICS") {
            navState.gamificationSectionOpen = null
            navState.isAnalyticsScreenOpen = true
            WidgetDeepLinkBus.clearTarget()
            return@LaunchedEffect
        }
        navState.gamificationSectionOpen = null
        val targetTab = when (target.tabName) {
            "WORKOUT" -> HealthTab.WORKOUT
            "WEIGHT" -> HealthTab.WEIGHT
            "CHALLENGE" -> HealthTab.CHALLENGE
            else -> HealthTab.FOOD
        }
        pagerState.scrollToPage(tabOrder.indexOf(targetTab).coerceAtLeast(0))
        when (target.action) {
            "ai_quick_add" -> {
                WidgetDeepLinkBus.clearTarget()
                navState.widgetQuickLogMode = WidgetQuickLogMode.AI_FOOD
            }
            "add_workout" -> {
                WidgetDeepLinkBus.clearTarget()
                navState.widgetQuickLogMode = WidgetQuickLogMode.AI_WORKOUT
            }
            "add_weight" -> {
                WidgetDeepLinkBus.clearTarget()
                navState.widgetQuickLogMode = WidgetQuickLogMode.WEIGHT
            }
            null -> WidgetDeepLinkBus.clearTarget()
        }
    }

    // ── 6. Huawei Cloud Sync & OAuth Callback ────────────────────────────
    suspend fun syncHuaweiCloudIfReady(showFeedbackAlways: Boolean = false) {
        if (!tokenStorage.isAuthenticated()) return
        apiClient.syncHuaweiHealth(days = 7).onSuccess { dto ->
            deviceSyncPrefs.setHuaweiConnected(dto.connected)
            if (dto.connected && !dto.needsReauth) {
                deviceHealthSyncManager.mergeSnapshot(
                    dto.toDeviceHealthSnapshot(),
                    syncToCloud = true
                )
                deviceSyncPrefs.setLastHuaweiSyncMs(currentTimeMillis())
                if (showFeedbackAlways) {
                    onShowToast(
                        trEn("Huawei Sağlık bağlandı ✓", "Huawei Health connected ✓", currentLanguage)
                    )
                }
            }
        }
    }

    val pendingHuaweiCallback by HuaweiDeepLinkBus.pendingEvent.collectAsState()
    LaunchedEffect(pendingHuaweiCallback, navState.isProfileScreenOpen, session.isAuthenticated) {
        val event = pendingHuaweiCallback ?: return@LaunchedEffect
        if (navState.isProfileScreenOpen || !session.isAuthenticated) return@LaunchedEffect
        HuaweiDeepLinkBus.consume()
        if (event.status.equals("connected", ignoreCase = true)) {
            deviceSyncPrefs.setHuaweiConnected(true)
            syncHuaweiCloudIfReady(showFeedbackAlways = true)
        } else {
            val detail = event.reason?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            onShowToast(
                trEnFmt("Huawei Sağlık bağlantısı tamamlanamadı{0}.", "Could not connect Huawei Health{0}.", detail, lang = currentLanguage)
            )
        }
    }

    // ── 7. Widget Pending Queue Consumption & Widget Promo Gate ──────────
    val evaluateWidgetReminderAndSync: () -> Unit = {
        if (session.hasActiveSession && session.userId != 0) {
            val today = getTodayIso()
            val pendingWaterMl = widgetBridge.consumePendingWaterDeltaMl(today)
            val pendingWorkouts = widgetBridge.consumePendingWorkouts()
            val pendingWeights = widgetBridge.consumePendingWeights()
            val pendingFoods = widgetBridge.consumePendingFoods()
            if (pendingWaterMl > 0 || pendingWorkouts.isNotEmpty() || pendingWeights.isNotEmpty() || pendingFoods.isNotEmpty()) {
                coroutineScope.launch {
                    val nowMs = currentTimeMillis()
                    if (pendingWaterMl > 0) {
                        val currentTarget = widgetSnapshotBuilder.buildTodaySnapshot(session.userId, today).waterTargetMl
                        database.addWater(session.userId, today, pendingWaterMl, currentTarget)
                    }
                    pendingFoods.forEachIndexed { idx, item ->
                        val ts = item.createdAtMs.takeIf { it > 0L } ?: (nowMs + idx)
                        val entryDate = item.dateIso.ifBlank { today }
                        val logId = "food_${session.userId}_$entryDate"
                        val existingLog = database.getFoodById(logId)
                        val foodItem = FoodItem(
                            id = "widget_food_${session.userId}_${ts}_$idx",
                            name = item.name.trim(),
                            formattedPortion = item.portion.ifBlank { "1 Porsiyon" },
                            calories = item.calories.coerceAtLeast(0),
                            proteinG = item.proteinG.coerceAtLeast(0.0),
                            carbsG = item.carbsG.coerceAtLeast(0.0),
                            fatG = item.fatG.coerceAtLeast(0.0),
                            fiberG = item.fiberG.coerceAtLeast(0.0),
                            mealSlot = MealSlotResolver.inferMealSlotFromHour(getCurrentLocalHour()),
                            loggedAt = ts
                        )
                        val combinedItems = listOf(foodItem) + (existingLog?.items ?: emptyList())
                        val totalCals = combinedItems.sumOf { it.calories }
                        database.upsertFood(
                            FoodLog(
                                id = logId,
                                userId = session.userId,
                                date = entryDate,
                                rawText = combinedItems.joinToString(", ") { "${it.name} (${it.formattedPortion})" },
                                summary = existingLog?.summary,
                                totalCalories = totalCals,
                                items = combinedItems,
                                createdAt = existingLog?.createdAt ?: ts,
                                updatedAt = ts,
                                syncStatus = SyncStatus.PENDING
                            )
                        )
                        SmartNotificationAntiSpamPolicy.markDomainEngaged(
                            tokenStorage = tokenStorage,
                            type = HealthReminderType.FOOD,
                            nowMs = ts
                        )
                    }
                    pendingWorkouts.forEachIndexed { idx, item ->
                        val ts = item.createdAtMs.takeIf { it > 0L } ?: (nowMs + idx)
                        val entryDate = item.dateIso.ifBlank { today }
                        database.upsertWorkout(
                            WorkoutLog(
                                id = "widget_workout_${session.userId}_${ts}_$idx",
                                userId = session.userId,
                                date = entryDate,
                                rawText = item.rawText,
                                caloriesBurned = item.caloriesBurned.coerceAtLeast(0),
                                durationMinutes = item.durationMinutes.coerceAtLeast(0),
                                createdAt = ts,
                                updatedAt = ts,
                                syncStatus = SyncStatus.PENDING
                            )
                        )
                        SmartNotificationAntiSpamPolicy.markDomainEngaged(
                            tokenStorage = tokenStorage,
                            type = HealthReminderType.WORKOUT,
                            nowMs = ts
                        )
                    }
                    pendingWeights.forEachIndexed { idx, item ->
                        val ts = item.createdAtMs.takeIf { it > 0L } ?: (nowMs + idx)
                        val entryDate = item.dateIso.ifBlank { today }
                        database.upsertWeight(
                            WeightEntry(
                                id = "widget_weight_${session.userId}_${entryDate}_$ts",
                                userId = session.userId,
                                date = entryDate,
                                weightKg = item.weightKg,
                                createdAt = ts,
                                updatedAt = ts,
                                syncStatus = SyncStatus.PENDING
                            )
                        )
                        SmartNotificationAntiSpamPolicy.markDomainEngaged(
                            tokenStorage = tokenStorage,
                            type = HealthReminderType.WEIGHT,
                            nowMs = ts
                        )
                    }
                    val refreshed = widgetSnapshotBuilder.buildTodaySnapshot(session.userId, today)
                    widgetBridge.updateSnapshot(refreshed)
                    runCatching { syncEngine.sync() }
                }
            }
            widgetBridge.checkWidgetInstalled { installed ->
                navState.isWidgetInstalled = installed
                val canShowModal = navState.canEvaluateBasePopup(session) &&
                    navState.dailyRecapPopupData == null &&
                    navState.weeklySummaryPopupData == null &&
                    widgetBridge.isWidgetSupportedOnPlatform &&
                    popupPrefs.shouldShowDailyWidgetReminder(today, installed)
                if (canShowModal) {
                    popupPrefs.setLastWidgetReminderDate(today)
                    navState.isWidgetPromoDialogVisible = true
                }
            }
        }
    }

    // ── 8. Passive BLE Scale Auto-Detection ──────────────────────────────
    LaunchedEffect(session.hasActiveSession, session.userId) {
        if (session.hasActiveSession && session.userId != 0) {
            startPassiveBleScaleIfReady(session, tokenStorage, passiveBleScaleBridge)
        } else {
            passiveBleScaleBridge.stopScan()
        }
    }

    val passiveReadingDetected = passiveBleState.liveReading?.takeIf {
        session.hasActiveSession &&
            !navState.isOnboardingVisible &&
            !navState.isInitialSetupVisible &&
            !BleScaleSheetCoordinator.isManualSheetOpen &&
            !it.isWeightRemoved &&
            (passiveBleState.scanState == BleScaleScanState.MEASURING ||
                passiveBleState.scanState == BleScaleScanState.STABILIZED)
    }
    LaunchedEffect(
        passiveReadingDetected?.weightKg,
        passiveBleState.scanState,
        navState.isOnboardingVisible,
        navState.isInitialSetupVisible
    ) {
        if (passiveReadingDetected != null && !navState.isAutoBlePopupOpen) {
            val nowMs = currentTimeMillis()
            if (nowMs - navState.lastAutoBleDismissOrSaveMs > BLE_POPUP_COOLDOWN_MS) {
                navState.isAutoBlePopupOpen = true
            }
        }
    }

    // ── 9. Lifecycle ON_RESUME / ON_PAUSE Sync ───────────────────────────
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(
        lifecycleOwner,
        session.hasActiveSession,
        session.isAuthenticated,
        session.userId,
        navState.isOnboardingVisible,
        navState.isProfileScreenOpen,
        navState.isInitialSetupVisible
    ) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                passiveBleScaleBridge.stopScan()
            } else if (event == Lifecycle.Event.ON_RESUME) {
                if (session.hasActiveSession && session.userId != 0) {
                    reminderPrefs.setLastAppActiveAtMs(currentTimeMillis())
                    coroutineScope.launch(Dispatchers.Default) {
                        syncSmartRemindersForSession(
                            session = session,
                            database = database,
                            tokenStorage = tokenStorage,
                            dailyReminderNotifier = dailyReminderNotifier,
                            weeklyReportNotifier = weeklyReportNotifier
                        )
                    }
                }
                startPassiveBleScaleIfReady(session, tokenStorage, passiveBleScaleBridge)
                evaluateWidgetReminderAndSync()
                friendActivityMonitor.syncUnreadBadgeFromStorage()

                if (session.hasActiveSession && session.userId != 0) {
                    if (session.isAuthenticated && !session.isGuest) {
                        coroutineScope.launch {
                            syncFcmTokenIfNeeded()
                            checkFriendUpdatesAndNotify(force = true)
                            challengeRepository.refresh(force = false)
                        }
                    }
                    if (deviceSyncPrefs.isAutoDeviceSyncEnabled()) {
                        val nowMs = currentTimeMillis()
                        if (nowMs - deviceSyncPrefs.getLastDeviceSyncMs() >= AUTO_SYNC_RESUME_INTERVAL_MS) {
                            deviceHealthBridge.syncSilentlyIfAuthorized(days = 7) { result ->
                                result.onSuccess { snapshot ->
                                    coroutineScope.launch {
                                        deviceHealthSyncManager.mergeSnapshot(
                                            snapshot,
                                            syncToCloud = session.isAuthenticated
                                        )
                                    }
                                }
                            }
                        }
                        if (session.isAuthenticated &&
                            deviceSyncPrefs.isHuaweiConnected() &&
                            nowMs - deviceSyncPrefs.getLastHuaweiSyncMs() >= AUTO_SYNC_RESUME_INTERVAL_MS
                        ) {
                            coroutineScope.launch { syncHuaweiCloudIfReady() }
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // ── 10. Periodic Popups (Notif Permission, Daily Recap, Weekly Summary)
    val hasNotificationPermission = dailyReminderNotifier.hasPermission
    LaunchedEffect(
        session.hasActiveSession,
        session.userId,
        navState.hasFullScreenModalOpen,
        navState.isMealPlannerCoachmarkVisible,
        navState.updateStatus,
        hasNotificationPermission
    ) {
        evaluateWidgetReminderAndSync()
        val canShowNotifPrompt = navState.canEvaluateBasePopup(session) &&
            !navState.isWidgetPromoDialogVisible &&
            navState.weeklySummaryPopupData == null &&
            navState.dailyRecapPopupData == null &&
            !hasNotificationPermission
        if (canShowNotifPrompt) {
            val nowMs = currentTimeMillis()
            if (nowMs - reminderPrefs.getLastNotifPermPromptMs() >= NOTIF_PROMPT_COOLDOWN_MS) {
                reminderPrefs.setLastNotifPermPromptMs(nowMs)
                navState.isNotifPermDialogVisible = true
            }
        }
    }

    LaunchedEffect(
        session.hasActiveSession,
        session.userId,
        navState.hasFullScreenModalOpen,
        navState.isMealPlannerCoachmarkVisible,
        navState.updateStatus,
        navState.isAutoBlePopupOpen,
        navState.weeklySummaryPopupData
    ) {
        val canEvaluateDailyRecap = navState.canEvaluateBasePopup(session) &&
            !navState.isAutoBlePopupOpen &&
            navState.weeklySummaryPopupData == null &&
            navState.dailyRecapPopupData == null
        if (canEvaluateDailyRecap) {
            val today = getTodayIso()
            if (popupPrefs.shouldShowDailyRecapPopup(session.userId, today)) {
                val recap = withContext(Dispatchers.Default) {
                    dailyRecapBuilder.buildDailyRecap(userId = session.userId, todayIso = today)
                }
                if (recap != null) {
                    popupPrefs.markDailyRecapSeen(today, session.userId)
                    navState.dailyRecapPopupData = recap
                }
            }
        }
    }

    LaunchedEffect(
        session.hasActiveSession,
        session.userId,
        navState.hasFullScreenModalOpen,
        navState.isMealPlannerCoachmarkVisible,
        navState.updateStatus,
        navState.isWidgetPromoDialogVisible,
        navState.isNotifPermDialogVisible,
        navState.isAutoBlePopupOpen,
        navState.dailyRecapPopupData
    ) {
        val canEvaluateWeeklyPopup = navState.canEvaluateBasePopup(session) &&
            !navState.isWidgetPromoDialogVisible &&
            !navState.isNotifPermDialogVisible &&
            !navState.isAutoBlePopupOpen &&
            navState.dailyRecapPopupData == null &&
            navState.weeklySummaryPopupData == null
        if (canEvaluateWeeklyPopup) {
            val computed = withContext(Dispatchers.Default) {
                weeklySummaryBuilder.buildPreviousWeekSummary(
                    userId = session.userId,
                    todayIso = getTodayIso()
                )
            }
            if (computed != null && popupPrefs.shouldShowWeeklySummaryPopup(
                    userId = session.userId,
                    prevWeekMondayIso = computed.weekMondayIso,
                    hasEnoughData = computed.hasEnoughData
                )
            ) {
                popupPrefs.markWeeklySummarySeen(computed.weekMondayIso, session.userId)
                navState.weeklySummaryPopupData = computed
            }
        }
    }

    // ── 11. Startup Cloud / Device Sync & Screen Telemetry Logs ──────────
    LaunchedEffect(session.hasActiveSession, session.isAuthenticated, session.userId) {
        if (session.hasActiveSession && session.userId != 0) {
            if (session.isAuthenticated) {
                Napier.d("SYNC: Oturum açık, uygulama açılışında otomatik sync tetikleniyor (userId=${session.userId})...")
                withContext(Dispatchers.Default) {
                    launch {
                        apiClient.fetchSubscriptionStatus().onSuccess { subStatus ->
                            tokenStorage.setPremium(subStatus.isPremium, subStatus.premiumUntil)
                        }
                    }
                    launch {
                        apiClient.getHuaweiStatus().onSuccess { status ->
                            deviceSyncPrefs.setHuaweiConnected(status.connected)
                            if (deviceSyncPrefs.isAutoDeviceSyncEnabled() && status.connected && !status.needsReauth) {
                                syncHuaweiCloudIfReady()
                            }
                        }
                    }
                    syncEngine.sync()
                }
            } else {
                Napier.d("GUEST: Misafir modu aktif (userId=${session.userId}), bulut sync atlanıyor.")
            }
            if (deviceSyncPrefs.isAutoDeviceSyncEnabled()) {
                deviceHealthBridge.syncSilentlyIfAuthorized(days = 30) { result ->
                    result.onSuccess { snapshot ->
                        coroutineScope.launch(Dispatchers.Default) {
                            deviceHealthSyncManager.mergeSnapshot(
                                snapshot,
                                syncToCloud = session.isAuthenticated
                            )
                        }
                    }
                }
            }
            if (database.getWeights(session.userId).isNotEmpty()) {
                navState.isInitialSetupVisible = false
                navState.isProfileScreenOpen = false
            }
        } else if (!session.hasActiveSession) {
            Napier.d("SCREEN: AuthScreen açıldı")
        }
    }

    LaunchedEffect(selectedTab, session.hasActiveSession) {
        if (session.hasActiveSession) {
            Napier.d("SCREEN: ${selectedTab.name} (${selectedTab.title}) açıldı")
        }
    }

    LaunchedEffect(navState.isProfileScreenOpen) {
        if (navState.isProfileScreenOpen) {
            Napier.d("SCREEN: ProfileScreen açıldı")
        }
    }
}
