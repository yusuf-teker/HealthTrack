package com.yusufteker.healthtrack

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import coil3.compose.setSingletonImageLoaderFactory
import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.app.AppGlobalOverlays
import com.yusufteker.healthtrack.app.AppNavigationState
import com.yusufteker.healthtrack.app.AppSideEffects
import com.yusufteker.healthtrack.app.DashboardLayoutManager
import com.yusufteker.healthtrack.app.HealthTrackBottomBar
import com.yusufteker.healthtrack.app.HealthTrackTopBar
import com.yusufteker.healthtrack.app.rememberAppNavigationState
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.CheckAppVersionUseCase
import com.yusufteker.healthtrack.core.model.GamificationSummary
import com.yusufteker.healthtrack.core.model.StoreBillingClient
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.ChallengeRepository
import com.yusufteker.healthtrack.core.sync.DailyRecapBuilder
import com.yusufteker.healthtrack.core.sync.DeviceHealthSyncManager
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import com.yusufteker.healthtrack.core.sync.GamificationManager
import com.yusufteker.healthtrack.core.sync.SyncEngine
import com.yusufteker.healthtrack.core.sync.WeeklySummaryBuilder
import com.yusufteker.healthtrack.core.sync.WidgetSnapshotBuilder
import com.yusufteker.healthtrack.core.utils.ExternalAppLauncher
import com.yusufteker.healthtrack.core.utils.createAppImageLoader
import com.yusufteker.healthtrack.core.utils.rememberAppVersion
import com.yusufteker.healthtrack.core.utils.rememberBleScaleBridge
import com.yusufteker.healthtrack.core.utils.rememberDailyReminderNotifier
import com.yusufteker.healthtrack.core.utils.rememberDeviceHealthBridge
import com.yusufteker.healthtrack.core.utils.rememberExternalAppLauncher
import com.yusufteker.healthtrack.core.utils.rememberWeeklyReportNotifier
import com.yusufteker.healthtrack.core.utils.rememberWidgetBridge
import com.yusufteker.healthtrack.di.appModules
import com.yusufteker.healthtrack.feature.analytics.presentation.AnalyticsScreenRoot
import com.yusufteker.healthtrack.feature.auth.presentation.AuthScreenRoot
import com.yusufteker.healthtrack.feature.body.presentation.BodyScreenRoot
import com.yusufteker.healthtrack.feature.challenge.presentation.ChallengeScreenRoot
import com.yusufteker.healthtrack.feature.food.presentation.FoodScreenRoot
import com.yusufteker.healthtrack.feature.gamification.presentation.GamificationScreenRoot
import com.yusufteker.healthtrack.feature.gamification.presentation.GamificationSection
import com.yusufteker.healthtrack.feature.mealplanner.presentation.MealPlannerScreenRoot
import com.yusufteker.healthtrack.feature.onboarding.presentation.OnboardingScreenRoot
import com.yusufteker.healthtrack.feature.premium.presentation.PremiumScreenRoot
import com.yusufteker.healthtrack.feature.profile.presentation.InitialProfileSetupScreenRoot
import com.yusufteker.healthtrack.feature.profile.presentation.ProfileScreenRoot
import com.yusufteker.healthtrack.feature.profile.presentation.ProfileTab
import com.yusufteker.healthtrack.feature.weight.presentation.WeightScreenRoot
import com.yusufteker.healthtrack.feature.workout.presentation.WorkoutScreenRoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerScreenRoot
import com.yusufteker.healthtrack.theme.AppThemeColor
import com.yusufteker.healthtrack.theme.HealthTrackTheme
import com.yusufteker.healthtrack.theme.LocalBottomBarVisibility
import com.yusufteker.healthtrack.ui.components.HealthSnackbarHost
import com.yusufteker.healthtrack.ui.components.LocalSpotlightController
import com.yusufteker.healthtrack.ui.components.SpotlightBubbleSpec
import com.yusufteker.healthtrack.ui.components.SpotlightOverlay
import com.yusufteker.healthtrack.ui.components.SpotlightTargetId
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.rememberSpotlightController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.mp.KoinPlatformTools

enum class HealthTab(val titleTr: String, val titleEn: String) {
    FOOD("Yemek", "Food"),
    WORKOUT("Spor", "Workout"),
    WEIGHT("Kilo", "Weight"),
    CHALLENGE("Challenge", "Challenges");

    val title: String
        get() = localizedTitle()

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)
}

@Composable
fun App(
    initialTab: HealthTab? = null,
    initialOpenAnalytics: Boolean = false
) {
    setSingletonImageLoaderFactory { context ->
        createAppImageLoader(context)
    }
    val isKoinStarted = remember { KoinPlatformTools.defaultContext().getOrNull() != null }
    if (isKoinStarted) {
        AppContent(initialTab = initialTab, initialOpenAnalytics = initialOpenAnalytics)
    } else {
        KoinApplication(application = { modules(appModules) }) {
            AppContent(initialTab = initialTab, initialOpenAnalytics = initialOpenAnalytics)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppContent(
    initialTab: HealthTab?,
    initialOpenAnalytics: Boolean = false
) {
    val settings: Settings = koinInject()
    remember(settings) {
        LocalizationManager.init(settings)
        DashboardLayoutManager.init(settings)
    }
    val currentLanguage by LocalizationManager.languageFlow.collectAsState()
    val tabOrder by DashboardLayoutManager.tabOrder.collectAsState()
    var isDark by remember { mutableStateOf(settings.getBoolean("dark_mode", true)) }
    var currentThemeColor by remember {
        mutableStateOf(AppThemeColor.fromId(settings.getString("theme_accent", AppThemeColor.OCEAN.id)))
    }

    HealthTrackTheme(
        darkTheme = isDark,
        themeAccent = currentThemeColor,
        language = currentLanguage
    ) {
        // ── Core Dependencies ────────────────────────────────────────────
        val tokenStorage: TokenStorage = koinInject()
        val database: HealthDatabase = koinInject()
        val syncEngine: SyncEngine = koinInject()
        val deviceHealthSyncManager: DeviceHealthSyncManager = koinInject()
        val gamificationManager: GamificationManager = koinInject()
        val friendActivityMonitor: FriendActivityMonitor = koinInject()
        val challengeRepository: ChallengeRepository = koinInject()
        val apiClient: HealthApiClient = koinInject()
        val checkAppVersionUseCase: CheckAppVersionUseCase = koinInject()
        val storeBillingClient: StoreBillingClient = koinInject()
        val widgetSnapshotBuilder: WidgetSnapshotBuilder = koinInject()
        val weeklySummaryBuilder: WeeklySummaryBuilder = koinInject()
        val dailyRecapBuilder: DailyRecapBuilder = koinInject()

        // ── Platform Bridges ─────────────────────────────────────────────
        val deviceHealthBridge = rememberDeviceHealthBridge()
        val passiveBleScaleBridge = rememberBleScaleBridge()
        val widgetBridge = rememberWidgetBridge()
        val dailyReminderNotifier = rememberDailyReminderNotifier()
        val weeklyReportNotifier = rememberWeeklyReportNotifier()
        val appLauncher = rememberExternalAppLauncher()
        val currentAppVersion = rememberAppVersion()
        val isIosPlatform = remember {
            val pName = getPlatform().name
            pName.contains("iOS", ignoreCase = true) || pName.contains("iPad", ignoreCase = true)
        }

        // ── Reactive App State ───────────────────────────────────────────
        val session by tokenStorage.sessionFlow.collectAsState()
        val widgetSnapshot by remember(session.hasActiveSession, session.userId) {
            widgetSnapshotBuilder.observeTodaySnapshot(session.userId)
        }.collectAsState(initial = null)
        val gamificationSummary by remember(session.hasActiveSession, session.userId) {
            if (session.hasActiveSession && session.userId != 0) {
                gamificationManager.observeSummary(session.userId).flowOn(Dispatchers.Default)
            } else {
                flowOf(GamificationSummary())
            }
        }.collectAsState(initial = GamificationSummary())
        val pendingFollowRequestsCount by friendActivityMonitor.pendingFollowRequestsCount.collectAsState()
        val hasUnreadNotifications by friendActivityMonitor.hasUnreadNotifications.collectAsState()
        val hasProfileNotificationBadge = (!session.isGuest && pendingFollowRequestsCount > 0) || hasUnreadNotifications
        val challengeOverview by challengeRepository.overview.collectAsState()
        val pendingChallengeInvitesCount by challengeRepository.pendingInviteCount.collectAsState()

        val navState = rememberAppNavigationState(
            session = session,
            database = database,
            profilePrefs = tokenStorage.profile,
            popupPrefs = tokenStorage.popups,
            initialOpenAnalytics = initialOpenAnalytics
        )
        val initialPage = remember(initialTab) {
            if (initialTab != null) tabOrder.indexOf(initialTab).coerceAtLeast(0) else 0
        }
        val pagerState = rememberPagerState(initialPage = initialPage) { tabOrder.size }
        val selectedTab = tabOrder.getOrElse(pagerState.currentPage) { tabOrder.first() }
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()
        val showToast: (String) -> Unit = { msg ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }
        var forceSyncFcmTokenAction by remember { mutableStateOf<(suspend (Boolean) -> Unit)?>(null) }

        // ── Side Effects (Sync, Push, Deep Links, Lifecycle, Popups) ─────
        AppSideEffects(
            session = session,
            navState = navState,
            pagerState = pagerState,
            tabOrder = tabOrder,
            selectedTab = selectedTab,
            isDark = isDark,
            currentThemeColor = currentThemeColor,
            currentLanguage = currentLanguage,
            isIosPlatform = isIosPlatform,
            currentAppVersion = currentAppVersion,
            widgetSnapshot = widgetSnapshot,
            tokenStorage = tokenStorage,
            database = database,
            syncEngine = syncEngine,
            deviceHealthSyncManager = deviceHealthSyncManager,
            friendActivityMonitor = friendActivityMonitor,
            challengeRepository = challengeRepository,
            apiClient = apiClient,
            checkAppVersionUseCase = checkAppVersionUseCase,
            widgetSnapshotBuilder = widgetSnapshotBuilder,
            weeklySummaryBuilder = weeklySummaryBuilder,
            dailyRecapBuilder = dailyRecapBuilder,
            deviceHealthBridge = deviceHealthBridge,
            passiveBleScaleBridge = passiveBleScaleBridge,
            widgetBridge = widgetBridge,
            dailyReminderNotifier = dailyReminderNotifier,
            weeklyReportNotifier = weeklyReportNotifier,
            coroutineScope = coroutineScope,
            onRegisterFcmTokenRequested = { syncFn -> forceSyncFcmTokenAction = syncFn },
            onShowToast = showToast
        )

        // ── Root Route Switcher & Global Overlays ────────────────────────
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                navState.isOnboardingVisible -> {
                    @Suppress("DEPRECATION")
                    @OptIn(ExperimentalComposeUiApi::class)
                    BackHandler(enabled = session.hasActiveSession) {
                        tokenStorage.popups.setOnboardingSeen(true)
                        tokenStorage.popups.setMealPlannerCoachmarkSeen(true)
                        navState.isOnboardingVisible = false
                    }
                    OnboardingScreenRoot(
                        onFinish = {
                            tokenStorage.popups.setOnboardingSeen(true)
                            tokenStorage.popups.setMealPlannerCoachmarkSeen(true)
                            navState.isOnboardingVisible = false
                            if (session.isAuthenticated && !tokenStorage.isPremium() && storeBillingClient.isStoreConnected) {
                                navState.openPremium("welcome")
                            }
                        },
                        onLanguageSelected = { newLang -> LocalizationManager.setLanguage(newLang) }
                    )
                }

                !session.hasActiveSession -> {
                    AuthScreenRoot(
                        onLoginSuccess = { /* SessionFlow drives navigation */ },
                        onShowToast = showToast
                    )
                }

                navState.isGuestAuthOpen && session.isGuest -> {
                    @Suppress("DEPRECATION")
                    @OptIn(ExperimentalComposeUiApi::class)
                    BackHandler(enabled = true) { navState.isGuestAuthOpen = false }
                    AuthScreenRoot(
                        isGuestUpgrade = true,
                        onBackFromGuestUpgrade = { navState.isGuestAuthOpen = false },
                        onLoginSuccess = {
                            navState.isGuestAuthOpen = false
                            navState.isProfileScreenOpen = false
                        },
                        onShowToast = showToast
                    )
                }

                navState.isInitialSetupVisible -> {
                    InitialProfileSetupScreenRoot(
                        onComplete = { navState.isInitialSetupVisible = false },
                        onShowToast = showToast
                    )
                }

                navState.isPremiumScreenOpen -> {
                    @Suppress("DEPRECATION")
                    @OptIn(ExperimentalComposeUiApi::class)
                    BackHandler(enabled = true) { navState.closePremium() }
                    PremiumScreenRoot(
                        offerType = navState.premiumOfferType,
                        onNavigateBack = { navState.closePremium() },
                        onShowToast = showToast
                    )
                }

                navState.gamificationSectionOpen != null -> {
                    @Suppress("DEPRECATION")
                    @OptIn(ExperimentalComposeUiApi::class)
                    BackHandler(enabled = true) { navState.gamificationSectionOpen = null }
                    GamificationScreenRoot(
                        initialSection = navState.gamificationSectionOpen ?: GamificationSection.OVERVIEW,
                        onBack = { navState.gamificationSectionOpen = null },
                        onStartChallenge = { friendId ->
                            navState.gamificationSectionOpen = null
                            navState.pendingChallengeFriendId = friendId
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    tabOrder.indexOf(HealthTab.CHALLENGE).coerceAtLeast(0)
                                )
                            }
                        },
                        onShowToast = showToast
                    )
                }

                navState.isAnalyticsScreenOpen -> {
                    AnalyticsScreenRoot(
                        onClose = { navState.isAnalyticsScreenOpen = false },
                        onShowToast = showToast,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                navState.isMealPlannerOpen -> {
                    MealPlannerScreenRoot(
                        onClose = { navState.isMealPlannerOpen = false },
                        onOpenPremium = if (storeBillingClient.isStoreConnected) {
                            { offerType -> navState.openPremium(offerType) }
                        } else null,
                        onShowToast = showToast,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                navState.isWorkoutPlannerOpen -> {
                    WorkoutPlannerScreenRoot(
                        onClose = { navState.isWorkoutPlannerOpen = false },
                        onShowToast = showToast,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                navState.isBodyScreenOpen -> {
                    BodyScreenRoot(
                        onClose = { navState.isBodyScreenOpen = false },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                navState.isProfileScreenOpen -> {
                    @Suppress("DEPRECATION")
                    @OptIn(ExperimentalComposeUiApi::class)
                    BackHandler(enabled = true) { navState.closeProfile() }
                    ProfileScreenRoot(
                        initialTab = navState.profileInitialTab,
                        onBack = { navState.closeProfile() },
                        onThemeAccentChanged = { currentThemeColor = it },
                        onDarkModeChanged = { isDark = it },
                        onOpenPremium = if (storeBillingClient.isStoreConnected) {
                            { navState.openPremium(null) }
                        } else null,
                        onOpenGuestAuth = {
                            navState.isProfileScreenOpen = false
                            navState.isGuestAuthOpen = true
                        },
                        onReplayOnboarding = {
                            navState.isProfileScreenOpen = false
                            navState.isOnboardingVisible = true
                        },
                        onOpenWidgetPromo = if (widgetBridge.isWidgetSupportedOnPlatform) {
                            {
                                tokenStorage.popups.setWidgetReminderEnabled(true)
                                navState.isWidgetPromoDialogVisible = true
                            }
                        } else null,
                        onStartChallenge = { friendId ->
                            navState.isProfileScreenOpen = false
                            navState.pendingChallengeFriendId = friendId
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    tabOrder.indexOf(HealthTab.CHALLENGE).coerceAtLeast(0)
                                )
                            }
                        },
                        onLogout = {
                            navState.resetForLogout()
                            gamificationManager.clearAllCelebrations()
                            friendActivityMonitor.clearAll()
                            challengeRepository.clear()
                            coroutineScope.launch {
                                if (session.isAuthenticated) {
                                    tokenStorage.getFcmToken()?.let { token ->
                                        runCatching { apiClient.unregisterFcmToken(token) }
                                    }
                                }
                                database.clearAll()
                                tokenStorage.clearSession()
                            }
                        },
                        onShowToast = showToast
                    )
                }

                else -> {
                    MainDashboardShell(
                        session = session,
                        navState = navState,
                        pagerState = pagerState,
                        tabOrder = tabOrder,
                        selectedTab = selectedTab,
                        gamificationSummary = gamificationSummary,
                        hasProfileNotificationBadge = hasProfileNotificationBadge,
                        pendingChallengeInvitesCount = pendingChallengeInvitesCount,
                        currentLanguage = currentLanguage,
                        snackbarHostState = snackbarHostState,
                        tokenStorage = tokenStorage,
                        database = database,
                        storeBillingClient = storeBillingClient,
                        friendActivityMonitor = friendActivityMonitor,
                        appLauncher = appLauncher,
                        coroutineScope = coroutineScope,
                        onShowToast = showToast
                    )
                }
            }

            AppGlobalOverlays(
                session = session,
                navState = navState,
                pagerState = pagerState,
                tabOrder = tabOrder,
                isDark = isDark,
                currentThemeColor = currentThemeColor,
                currentLanguage = currentLanguage,
                isIosPlatform = isIosPlatform,
                widgetSnapshot = widgetSnapshot,
                challengeOverview = challengeOverview,
                snackbarHostState = snackbarHostState,
                tokenStorage = tokenStorage,
                database = database,
                apiClient = apiClient,
                syncEngine = syncEngine,
                deviceHealthSyncManager = deviceHealthSyncManager,
                gamificationManager = gamificationManager,
                friendActivityMonitor = friendActivityMonitor,
                challengeRepository = challengeRepository,
                widgetSnapshotBuilder = widgetSnapshotBuilder,
                passiveBleScaleBridge = passiveBleScaleBridge,
                widgetBridge = widgetBridge,
                dailyReminderNotifier = dailyReminderNotifier,
                coroutineScope = coroutineScope,
                onForceSyncFcmToken = {
                    coroutineScope.launch { forceSyncFcmTokenAction?.invoke(true) }
                },
                onShowToast = showToast
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainDashboardShell(
    session: UserSession,
    navState: AppNavigationState,
    pagerState: PagerState,
    tabOrder: List<HealthTab>,
    selectedTab: HealthTab,
    gamificationSummary: GamificationSummary,
    hasProfileNotificationBadge: Boolean,
    pendingChallengeInvitesCount: Int,
    currentLanguage: AppLanguage,
    snackbarHostState: SnackbarHostState,
    tokenStorage: TokenStorage,
    database: HealthDatabase,
    storeBillingClient: StoreBillingClient,
    friendActivityMonitor: FriendActivityMonitor,
    appLauncher: ExternalAppLauncher,
    coroutineScope: CoroutineScope,
    onShowToast: (String) -> Unit
) {
    val popupPrefs = tokenStorage.popups
    val mealPlannerSpotlightController = rememberSpotlightController()

    @Suppress("DEPRECATION")
    @OptIn(ExperimentalComposeUiApi::class)
    BackHandler(enabled = navState.isMealPlannerCoachmarkVisible) {
        popupPrefs.setMealPlannerCoachmarkSeen(true)
        navState.isMealPlannerCoachmarkVisible = false
    }
    @Suppress("DEPRECATION")
    @OptIn(ExperimentalComposeUiApi::class)
    BackHandler(enabled = navState.isEcoSwitcherOpen) {
        navState.isEcoSwitcherOpen = false
    }

    val bottomBarVisibility = remember { mutableStateOf(true) }

    // Evaluate one-time Meal Planner spotlight coachmark on Food tab
    LaunchedEffect(
        session.hasActiveSession,
        session.userId,
        selectedTab,
        navState.hasFullScreenModalOpen,
        navState.updateStatus,
        navState.isWidgetPromoDialogVisible,
        navState.isNotifPermDialogVisible,
        navState.isAutoBlePopupOpen,
        navState.dailyRecapPopupData,
        navState.weeklySummaryPopupData,
        bottomBarVisibility.value
    ) {
        if (selectedTab != HealthTab.FOOD && navState.isMealPlannerCoachmarkVisible) {
            navState.isMealPlannerCoachmarkVisible = false
            return@LaunchedEffect
        }
        val canShowCoachmark = navState.canEvaluateBasePopup(session) &&
            selectedTab == HealthTab.FOOD &&
            popupPrefs.hasSeenOnboarding() &&
            !popupPrefs.hasSeenMealPlannerCoachmark() &&
            !navState.isWidgetPromoDialogVisible &&
            !navState.isNotifPermDialogVisible &&
            !navState.isAutoBlePopupOpen &&
            navState.dailyRecapPopupData == null &&
            navState.weeklySummaryPopupData == null &&
            bottomBarVisibility.value
        if (canShowCoachmark) {
            if (database.getMealPlannerPreferencesSync(session.userId) != null) {
                popupPrefs.setMealPlannerCoachmarkSeen(true)
                return@LaunchedEffect
            }
            delay(650L)
            if (!popupPrefs.hasSeenMealPlannerCoachmark() &&
                selectedTab == HealthTab.FOOD &&
                bottomBarVisibility.value
            ) {
                navState.isMealPlannerCoachmarkVisible = true
            }
        }
    }

    var pendingPhotoScanTrigger by remember { mutableIntStateOf(0) }

    CompositionLocalProvider(
        LocalBottomBarVisibility provides bottomBarVisibility,
        LocalSpotlightController provides (if (navState.isMealPlannerCoachmarkVisible) mealPlannerSpotlightController else null)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                snackbarHost = { HealthSnackbarHost(snackbarHostState) },
                topBar = {
                    HealthTrackTopBar(
                        session = session,
                        gamificationSummary = gamificationSummary,
                        hasProfileNotificationBadge = hasProfileNotificationBadge,
                        isEcoSwitcherOpen = navState.isEcoSwitcherOpen,
                        currentLanguage = currentLanguage,
                        appLauncher = appLauncher,
                        onToggleEcoSwitcher = { navState.isEcoSwitcherOpen = !navState.isEcoSwitcherOpen },
                        onShowToast = onShowToast,
                        onOpenGamificationOverview = { navState.gamificationSectionOpen = GamificationSection.OVERVIEW },
                        onOpenAnalytics = { navState.isAnalyticsScreenOpen = true },
                        onOpenLeaderboard = { navState.gamificationSectionOpen = GamificationSection.LEADERBOARD },
                        onOpenProfile = {
                            friendActivityMonitor.markNotificationsAsRead()
                            navState.openProfile(ProfileTab.PROFILE_GOALS)
                        }
                    )
                }
            ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding()
                    .clearFocusOnTap()
            ) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = !navState.isMealPlannerCoachmarkVisible,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 0
                ) { page ->
                    when (tabOrder[page]) {
                        HealthTab.FOOD -> FoodScreenRoot(
                            onNavigateToWeight = {
                                val weightIndex = tabOrder.indexOf(HealthTab.WEIGHT).coerceAtLeast(0)
                                coroutineScope.launch { pagerState.animateScrollToPage(weightIndex) }
                            },
                            onOpenMealPlanner = {
                                popupPrefs.setMealPlannerCoachmarkSeen(true)
                                navState.isMealPlannerCoachmarkVisible = false
                                navState.isMealPlannerOpen = true
                            },
                            onOpenPremiumOffer = { navState.openPremium("quota_exceeded") },
                            onOpenGuestAuth = { navState.isGuestAuthOpen = true },
                            onShowToast = onShowToast,
                            photoScanTrigger = pendingPhotoScanTrigger,
                            onConsumePhotoScanTrigger = { pendingPhotoScanTrigger = 0 }
                        )

                        HealthTab.WORKOUT -> WorkoutScreenRoot(
                            onOpenPremiumOffer = { navState.openPremium("quota_exceeded") },
                            onOpenGuestAuth = { navState.isGuestAuthOpen = true },
                            onOpenDeviceSettings = { navState.openDeviceSettings() },
                            onOpenWorkoutPlanner = { navState.isWorkoutPlannerOpen = true },
                            onShowToast = onShowToast
                        )

                        HealthTab.WEIGHT -> WeightScreenRoot(
                            onOpenDeviceSettings = { navState.openDeviceSettings() },
                            onOpenBody = { navState.isBodyScreenOpen = true },
                            onShowToast = onShowToast
                        )

                        HealthTab.CHALLENGE -> ChallengeScreenRoot(
                            pendingFriendIdToChallenge = navState.pendingChallengeFriendId,
                            onConsumePendingFriendId = { navState.pendingChallengeFriendId = null },
                            pendingChallengeIdToOpen = navState.pendingChallengeDetailId,
                            onConsumePendingChallengeId = { navState.pendingChallengeDetailId = null },
                            onOpenGuestAuth = { navState.isGuestAuthOpen = true },
                            onShowToast = onShowToast
                        )
                    }
                }

                if (navState.isMealPlannerCoachmarkVisible && selectedTab == HealthTab.FOOD) {
                    SpotlightOverlay(
                        controller = mealPlannerSpotlightController,
                        targetId = SpotlightTargetId.FOOD_MEAL_PLANNER_CARD,
                        preferTopScroll = false,
                        allowCutoutInteraction = true,
                        bubbleSpec = SpotlightBubbleSpec(
                            badge = trEn("YENİ ÖZELLİK", "NEW FEATURE", currentLanguage),
                            title = trEn("Ne Yesem? Yenilendi 🥗", "What to Eat? Upgraded 🥗", currentLanguage),
                            description = trEn(
                                "Sevdiğin tarifleri seç; hedeflerine uygun haftalık yemek planın ve alışveriş listen otomatik hazırlansın.",
                                "Pick the recipes you love to generate your weekly meal plan and automatic grocery list.",
                                currentLanguage
                            ),
                            primaryActionLabel = trEn("Hemen Dene →", "Try It Now →", currentLanguage),
                            secondarySkipLabel = trEn("Sonra", "Later", currentLanguage),
                            showBackButton = false,
                            preferAbove = true
                        ),
                        onPrimaryAction = {
                            popupPrefs.setMealPlannerCoachmarkSeen(true)
                            navState.isMealPlannerCoachmarkVisible = false
                            navState.isMealPlannerOpen = true
                        },
                        onSecondarySkip = {
                            popupPrefs.setMealPlannerCoachmarkSeen(true)
                            navState.isMealPlannerCoachmarkVisible = false
                        },
                        onBack = {
                            popupPrefs.setMealPlannerCoachmarkSeen(true)
                            navState.isMealPlannerCoachmarkVisible = false
                        }
                    )
                }
            }
        }

            HealthTrackBottomBar(
                tabOrder = tabOrder,
                selectedTab = selectedTab,
                isBottomBarVisible = bottomBarVisibility.value && !navState.isMealPlannerCoachmarkVisible,
                isGuest = session.isGuest,
                pendingChallengeInvitesCount = pendingChallengeInvitesCount,
                currentLanguage = currentLanguage,
                onTabSelected = { tab ->
                    val targetIndex = tabOrder.indexOf(tab).coerceAtLeast(0)
                    coroutineScope.launch { pagerState.animateScrollToPage(targetIndex) }
                },
                onAiButtonClick = {
                    val foodIndex = tabOrder.indexOf(HealthTab.FOOD).coerceAtLeast(0)
                    if (pagerState.currentPage != foodIndex) {
                        coroutineScope.launch { pagerState.animateScrollToPage(foodIndex) }
                    }
                    pendingPhotoScanTrigger++
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
