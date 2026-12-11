package com.yusufteker.healthtrack.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.model.UpdateStatus
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.preferences.PopupPreferences
import com.yusufteker.healthtrack.core.preferences.UserProfilePreferences
import com.yusufteker.healthtrack.core.sync.DailyRecapSnapshot
import com.yusufteker.healthtrack.core.sync.WeeklySummarySnapshot
import com.yusufteker.healthtrack.feature.gamification.presentation.GamificationSection
import com.yusufteker.healthtrack.feature.profile.presentation.ProfileTab
import com.yusufteker.healthtrack.ui.components.WidgetQuickLogMode

/**
 * Central state holder for top-level screen routing, modal overlays,
 * deep-link handoffs, and global popups in [com.yusufteker.healthtrack.App].
 *
 * Grouping these flags into one state holder eliminates scattered boolean state
 * and makes popup/modal precedence easy to read and debug.
 */
@Stable
class AppNavigationState(
    initialOnboardingVisible: Boolean,
    initialSetupVisible: Boolean,
    initialOpenAnalytics: Boolean
) {
    // ── Full-Screen Routes & Modals ──────────────────────────────────────
    var isOnboardingVisible by mutableStateOf(initialOnboardingVisible)
    var isInitialSetupVisible by mutableStateOf(initialSetupVisible)
    var isProfileScreenOpen by mutableStateOf(false)
    var profileInitialTab by mutableStateOf(ProfileTab.PROFILE_GOALS)
    var isAnalyticsScreenOpen by mutableStateOf(initialOpenAnalytics)
    var isMealPlannerOpen by mutableStateOf(false)
    var isWorkoutPlannerOpen by mutableStateOf(false)
    var isBodyScreenOpen by mutableStateOf(false)
    var isPremiumScreenOpen by mutableStateOf(false)
    var premiumOfferType by mutableStateOf<String?>(null)
    var gamificationSectionOpen by mutableStateOf<GamificationSection?>(null)
    var isGuestAuthOpen by mutableStateOf(false)

    // ── Dashboard Transient UI ───────────────────────────────────────────
    var isMealPlannerCoachmarkVisible by mutableStateOf(false)
    var isEcoSwitcherOpen by mutableStateOf(false)

    // ── Cross-Tab / Deep-Link Handoffs ───────────────────────────────────
    var pendingChallengeFriendId by mutableStateOf<Int?>(null)
    var pendingChallengeDetailId by mutableStateOf<String?>(null)
    var widgetQuickLogMode by mutableStateOf<WidgetQuickLogMode?>(null)

    // ── Global Popups & Auto-Detected Scale State ────────────────────────
    var updateStatus by mutableStateOf<UpdateStatus>(UpdateStatus.UpToDate)
    var isOptionalUpdateDismissed by mutableStateOf(false)
    var isWidgetPromoDialogVisible by mutableStateOf(false)
    var isWidgetInstalled by mutableStateOf(false)
    var isNotifPermDialogVisible by mutableStateOf(false)
    var weeklySummaryPopupData by mutableStateOf<WeeklySummarySnapshot?>(null)
    var dailyRecapPopupData by mutableStateOf<DailyRecapSnapshot?>(null)
    var isAutoBlePopupOpen by mutableStateOf(false)
    var lastAutoBleDismissOrSaveMs by mutableStateOf(0L)
    var autoScaleSuccessMessage by mutableStateOf<String?>(null)

    // ── Derived Visibility Predicates ────────────────────────────────────

    /** True when any full-screen modal route covers the main 4-tab dashboard. */
    val hasFullScreenModalOpen: Boolean
        get() = isOnboardingVisible ||
            isInitialSetupVisible ||
            isProfileScreenOpen ||
            isAnalyticsScreenOpen ||
            isMealPlannerOpen ||
            isWorkoutPlannerOpen ||
            isBodyScreenOpen ||
            isPremiumScreenOpen ||
            isGuestAuthOpen ||
            gamificationSectionOpen != null

    /** True when an authenticated user is looking directly at the main 4-tab dashboard. */
    fun isAuthenticatedDashboardVisible(session: UserSession): Boolean =
        session.isAuthenticated && session.userId > 0 && !hasFullScreenModalOpen

    /**
     * Base gate shared by periodic popups (daily recap, weekly summary, widget promo,
     * notification permission, coachmark) so they never stack on top of full-screen modals
     * or a force/optional update prompt.
     */
    fun canEvaluateBasePopup(session: UserSession): Boolean =
        session.hasActiveSession &&
            session.userId != 0 &&
            !hasFullScreenModalOpen &&
            !isMealPlannerCoachmarkVisible &&
            updateStatus == UpdateStatus.UpToDate

    /** True when a standalone snackbar host is needed outside the main dashboard Scaffold. */
    fun needsRootSnackbarHost(session: UserSession): Boolean =
        !session.hasActiveSession ||
            isGuestAuthOpen ||
            isInitialSetupVisible ||
            isPremiumScreenOpen ||
            isProfileScreenOpen ||
            isAnalyticsScreenOpen ||
            isMealPlannerOpen ||
            isWorkoutPlannerOpen ||
            isBodyScreenOpen ||
            gamificationSectionOpen != null

    // ── Navigation Actions ───────────────────────────────────────────────

    fun openDeviceSettings() {
        profileInitialTab = ProfileTab.DEVICES_ACCOUNT
        isProfileScreenOpen = true
    }

    fun openProfile(tab: ProfileTab = ProfileTab.PROFILE_GOALS) {
        profileInitialTab = tab
        isProfileScreenOpen = true
    }

    fun closeProfile() {
        isProfileScreenOpen = false
        profileInitialTab = ProfileTab.PROFILE_GOALS
    }

    fun openPremium(offerType: String? = null) {
        premiumOfferType = offerType
        isPremiumScreenOpen = true
    }

    fun closePremium() {
        isPremiumScreenOpen = false
        premiumOfferType = null
    }

    fun closeAllModalsForDeepLink() {
        isProfileScreenOpen = false
        isAnalyticsScreenOpen = false
        isMealPlannerOpen = false
        isWorkoutPlannerOpen = false
        isBodyScreenOpen = false
        isMealPlannerCoachmarkVisible = false
        isPremiumScreenOpen = false
        isGuestAuthOpen = false
    }

    fun resetForLogout() {
        isProfileScreenOpen = false
        isAnalyticsScreenOpen = false
        isMealPlannerOpen = false
        isWorkoutPlannerOpen = false
        isBodyScreenOpen = false
        isMealPlannerCoachmarkVisible = false
        isPremiumScreenOpen = false
        premiumOfferType = null
        isGuestAuthOpen = false
        gamificationSectionOpen = null
        weeklySummaryPopupData = null
        dailyRecapPopupData = null
    }
}

@Composable
fun rememberAppNavigationState(
    session: UserSession,
    database: HealthDatabase,
    profilePrefs: UserProfilePreferences,
    popupPrefs: PopupPreferences,
    initialOpenAnalytics: Boolean
): AppNavigationState {
    val navState = remember {
        AppNavigationState(
            initialOnboardingVisible = !popupPrefs.hasSeenOnboarding(),
            initialSetupVisible = session.hasActiveSession &&
                !profilePrefs.isProfileConfigured() &&
                database.getWeights(session.userId).isEmpty(),
            initialOpenAnalytics = initialOpenAnalytics
        )
    }

    // Reset session-scoped routes cleanly when auth/session identity changes
    androidx.compose.runtime.LaunchedEffect(session.isAuthenticated) {
        navState.isGuestAuthOpen = false
    }
    androidx.compose.runtime.LaunchedEffect(session.hasActiveSession, session.userId) {
        navState.isInitialSetupVisible = session.hasActiveSession &&
            !profilePrefs.isProfileConfigured() &&
            database.getWeights(session.userId).isEmpty()
    }
    androidx.compose.runtime.LaunchedEffect(session.hasActiveSession) {
        if (!session.hasActiveSession) {
            navState.isProfileScreenOpen = false
            navState.profileInitialTab = ProfileTab.PROFILE_GOALS
            navState.isAnalyticsScreenOpen = initialOpenAnalytics
            navState.isMealPlannerOpen = false
            navState.isWorkoutPlannerOpen = false
            navState.isBodyScreenOpen = false
            navState.isMealPlannerCoachmarkVisible = false
        }
    }

    return navState
}
