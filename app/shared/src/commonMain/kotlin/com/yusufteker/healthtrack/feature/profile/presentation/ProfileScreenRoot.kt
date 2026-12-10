package com.yusufteker.healthtrack.feature.profile.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yusufteker.healthtrack.app.DashboardLayoutManager
import com.yusufteker.healthtrack.core.model.WeightReminderFrequency
import com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency
import com.yusufteker.healthtrack.core.utils.HuaweiDeepLinkBus
import com.yusufteker.healthtrack.core.utils.rememberDailyReminderNotifier
import com.yusufteker.healthtrack.core.utils.rememberDeviceHealthBridge
import com.yusufteker.healthtrack.feature.profile.presentation.components.LayoutCustomizationBottomSheet
import com.yusufteker.healthtrack.theme.AppThemeColor
import kotlinx.coroutines.Dispatchers
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreenRoot(
    onBack: () -> Unit,
    onThemeAccentChanged: (AppThemeColor) -> Unit,
    onDarkModeChanged: (Boolean) -> Unit,
    onOpenPremium: (() -> Unit)? = null,
    onOpenGuestAuth: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onOpenWidgetPromo: (() -> Unit)? = null,
    onStartChallenge: ((Int) -> Unit)? = null,
    onLogout: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
    initialTab: ProfileTab = ProfileTab.PROFILE_GOALS,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val dailyReminderNotifier = rememberDailyReminderNotifier()
    val deviceHealthBridge = rememberDeviceHealthBridge()
    val uriHandler = LocalUriHandler.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hasNotifPermission = dailyReminderNotifier.hasPermission
    var isDeviceAuthorized by remember { mutableStateOf(state.hasConnectedDevice) }
    var showLayoutCustomizationSheet by remember { mutableStateOf(false) }
    val tabOrder by DashboardLayoutManager.tabOrder.collectAsState()
    val foodSectionOrder by DashboardLayoutManager.foodSectionOrder.collectAsState()
    val hiddenFoodSections by DashboardLayoutManager.hiddenFoodSections.collectAsState()
    val workoutSectionOrder by DashboardLayoutManager.workoutSectionOrder.collectAsState()
    val hiddenWorkoutSections by DashboardLayoutManager.hiddenWorkoutSections.collectAsState()
    val weightSectionOrder by DashboardLayoutManager.weightSectionOrder.collectAsState()
    val hiddenWeightSections by DashboardLayoutManager.hiddenWeightSections.collectAsState()

    val huaweiCallbackEvent by HuaweiDeepLinkBus.pendingEvent.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.onIntent(ProfileIntent.OnRefreshSocial)
    }
    LaunchedEffect(huaweiCallbackEvent) {
        val event = huaweiCallbackEvent ?: return@LaunchedEffect
        HuaweiDeepLinkBus.consume()
        viewModel.onIntent(ProfileIntent.OnHuaweiOAuthCallback(event.status, event.reason))
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onIntent(ProfileIntent.OnRefreshHuaweiStatus)
                viewModel.onIntent(ProfileIntent.OnRefreshSocial)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(deviceHealthBridge.status, state.hasConnectedDevice, state.isDeviceSyncing) {
        isDeviceAuthorized = state.hasConnectedDevice || deviceHealthBridge.isAuthorized()
    }

    LaunchedEffect(state.workoutReminderFrequency) {
        if (state.workoutReminderFrequency == WorkoutReminderFrequency.OFF) {
            dailyReminderNotifier.cancelEveningWorkoutReminder()
        } else {
            dailyReminderNotifier.scheduleEveningWorkoutReminder(hour = 18, minute = 0)
        }
    }

    LaunchedEffect(state.weightReminderFrequency, state.weightReminderHour, state.weightReminderMinute) {
        if (state.weightReminderFrequency == WeightReminderFrequency.OFF) {
            dailyReminderNotifier.cancelMorningWeightReminder()
        } else {
            dailyReminderNotifier.scheduleMorningWeightReminder(
                hour = state.weightReminderHour,
                minute = state.weightReminderMinute,
                frequency = state.weightReminderFrequency
            )
        }
    }

    LaunchedEffect(state.foodReminderEnabled) {
        if (state.foodReminderEnabled) {
            dailyReminderNotifier.scheduleMiddayFoodReminder(hour = 13, minute = 30)
        } else {
            dailyReminderNotifier.cancelMiddayFoodReminder()
        }
    }

    LaunchedEffect(state.themeAccent) {
        onThemeAccentChanged(state.themeAccent)
    }

    LaunchedEffect(state.isDarkMode) {
        onDarkModeChanged(state.isDarkMode)
    }

    LaunchedEffect(state.infoMessage) {
        state.infoMessage?.let {
            onShowToast(it)
            viewModel.onIntent(ProfileIntent.OnDismissInfoMessage)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.onIntent(ProfileIntent.OnScreenAppeared)
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProfileEffect.NavigateBack -> onBack()
                is ProfileEffect.LoggedOut -> onLogout()
                is ProfileEffect.ShowToast -> onShowToast(effect.message)
                is ProfileEffect.OpenExternalUrl -> runCatching { uriHandler.openUri(effect.url) }
            }
        }
    }

    ProfileScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onOpenPremium = onOpenPremium,
        onOpenGuestAuth = onOpenGuestAuth,
        onReplayOnboarding = onReplayOnboarding,
        onOpenWidgetPromo = onOpenWidgetPromo,
        onStartChallenge = onStartChallenge,
        onOpenLayoutCustomization = { showLayoutCustomizationSheet = true },
        onLogout = onLogout,
        onShowToast = onShowToast,
        hasNotificationPermission = hasNotifPermission,
        onRequestNotificationPermission = {
            dailyReminderNotifier.requestPermission { _ -> }
        },
        isDeviceAuthorized = isDeviceAuthorized,
        initialTab = initialTab,
        modifier = modifier
    )

    if (showLayoutCustomizationSheet) {
        LayoutCustomizationBottomSheet(
            tabOrder = tabOrder,
            foodSectionOrder = foodSectionOrder,
            hiddenFoodSections = hiddenFoodSections,
            workoutSectionOrder = workoutSectionOrder,
            hiddenWorkoutSections = hiddenWorkoutSections,
            weightSectionOrder = weightSectionOrder,
            hiddenWeightSections = hiddenWeightSections,
            onMoveTab = DashboardLayoutManager::moveTab,
            onMoveFoodSection = DashboardLayoutManager::moveFoodSection,
            onToggleFoodSectionVisibility = DashboardLayoutManager::toggleFoodSectionVisibility,
            onMoveWorkoutSection = DashboardLayoutManager::moveWorkoutSection,
            onToggleWorkoutSectionVisibility = DashboardLayoutManager::toggleWorkoutSectionVisibility,
            onMoveWeightSection = DashboardLayoutManager::moveWeightSection,
            onToggleWeightSectionVisibility = DashboardLayoutManager::toggleWeightSectionVisibility,
            onResetDefaults = DashboardLayoutManager::resetToDefaults,
            onDismiss = { showLayoutCustomizationSheet = false }
        )
    }
}

