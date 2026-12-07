package com.yusufteker.healthtrack.core.preferences

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores onboarding completion flags, coachmark state, dismissed UI tips,
 * and gating state for one-time / periodic in-app popups (daily recap,
 * weekly summary, widget reminder).
 */
class PopupPreferences(
    private val settings: Settings = Settings(),
    private val currentUserIdProvider: () -> Int = { settings.getInt(KEY_USER_ID, 0) },
    private val hasActiveSessionProvider: () -> Boolean = {
        val uid = currentUserIdProvider()
        val hasToken = !settings.getStringOrNull(KEY_ACCESS_TOKEN).isNullOrBlank() && uid > 0
        val isGuest = settings.getBoolean(KEY_IS_GUEST, false) && uid == GUEST_USER_ID
        hasToken || isGuest
    }
) {

    private val _workoutDeviceTipDismissedFlow = MutableStateFlow(isWorkoutDeviceTipDismissed())
    val workoutDeviceTipDismissedFlow: StateFlow<Boolean> = _workoutDeviceTipDismissedFlow.asStateFlow()

    private val _weightScaleTipDismissedFlow = MutableStateFlow(isWeightScaleTipDismissed())
    val weightScaleTipDismissedFlow: StateFlow<Boolean> = _weightScaleTipDismissedFlow.asStateFlow()

    // ── Onboarding & Coachmarks ──────────────────────────────────────────

    fun hasSeenOnboarding(): Boolean = settings.getBoolean(KEY_HAS_SEEN_ONBOARDING, false)
    fun setOnboardingSeen(seen: Boolean = true) {
        settings.putBoolean(KEY_HAS_SEEN_ONBOARDING, seen)
    }

    fun hasSeenMealPlannerCoachmark(): Boolean =
        settings.getBoolean(KEY_HAS_SEEN_MEAL_PLANNER_COACHMARK, false)

    fun setMealPlannerCoachmarkSeen(seen: Boolean = true) {
        settings.putBoolean(KEY_HAS_SEEN_MEAL_PLANNER_COACHMARK, seen)
    }

    // ── Dismissed Feature Banners & Tips ─────────────────────────────────

    fun getDailyMealPlanDismissedDate(): String? =
        settings.getStringOrNull(KEY_DAILY_MEAL_PLAN_DISMISSED_DATE)

    fun setDailyMealPlanDismissedDate(dateIso: String) {
        settings.putString(KEY_DAILY_MEAL_PLAN_DISMISSED_DATE, dateIso)
    }

    fun isWorkoutDeviceTipDismissed(): Boolean =
        settings.getBoolean(KEY_WORKOUT_DEVICE_TIP_DISMISSED, false)

    fun setWorkoutDeviceTipDismissed(dismissed: Boolean) {
        settings.putBoolean(KEY_WORKOUT_DEVICE_TIP_DISMISSED, dismissed)
        _workoutDeviceTipDismissedFlow.value = dismissed
    }

    fun isWeightScaleTipDismissed(): Boolean =
        settings.getBoolean(KEY_WEIGHT_SCALE_TIP_DISMISSED, false)

    fun setWeightScaleTipDismissed(dismissed: Boolean) {
        settings.putBoolean(KEY_WEIGHT_SCALE_TIP_DISMISSED, dismissed)
        _weightScaleTipDismissedFlow.value = dismissed
    }

    // ── Weekly Summary Popup ─────────────────────────────────────────────

    fun getLastSeenWeeklySummaryMonday(userId: Int = currentUserIdProvider()): String? {
        if (userId == 0) return null
        return settings.getStringOrNull("${KEY_LAST_SEEN_WEEKLY_SUMMARY_MONDAY}_$userId")
    }

    fun markWeeklySummarySeen(weekMondayIso: String, userId: Int = currentUserIdProvider()) {
        if (userId == 0 || weekMondayIso.isBlank()) return
        settings.putString("${KEY_LAST_SEEN_WEEKLY_SUMMARY_MONDAY}_$userId", weekMondayIso)
    }

    fun isWeeklySummaryPopupEnabled(): Boolean =
        settings.getBoolean(KEY_WEEKLY_SUMMARY_POPUP_ENABLED, true)

    fun setWeeklySummaryPopupEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_WEEKLY_SUMMARY_POPUP_ENABLED, enabled)
    }

    /**
     * Returns true strictly once per completed week (identified by [prevWeekMondayIso])
     * when the user has an active session and meaningful data for that week.
     */
    fun shouldShowWeeklySummaryPopup(
        userId: Int,
        prevWeekMondayIso: String,
        hasEnoughData: Boolean
    ): Boolean {
        if (!hasActiveSessionProvider() || userId == 0 || prevWeekMondayIso.isBlank() ||
            !hasEnoughData || !isWeeklySummaryPopupEnabled()
        ) {
            return false
        }
        return getLastSeenWeeklySummaryMonday(userId) != prevWeekMondayIso
    }

    // ── Daily Recap Popup ────────────────────────────────────────────────

    fun getLastSeenDailyRecapDate(userId: Int = currentUserIdProvider()): String? {
        if (userId == 0) return null
        return settings.getStringOrNull("${KEY_LAST_SEEN_DAILY_RECAP_DATE}_$userId")
    }

    fun markDailyRecapSeen(todayIso: String, userId: Int = currentUserIdProvider()) {
        if (userId == 0 || todayIso.isBlank()) return
        settings.putString("${KEY_LAST_SEEN_DAILY_RECAP_DATE}_$userId", todayIso)
    }

    fun isDailyRecapPopupEnabled(): Boolean =
        settings.getBoolean(KEY_DAILY_RECAP_POPUP_ENABLED, true)

    fun setDailyRecapPopupEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_DAILY_RECAP_POPUP_ENABLED, enabled)
    }

    fun shouldShowDailyRecapPopup(userId: Int, todayIso: String): Boolean {
        if (!hasActiveSessionProvider() || userId == 0 || todayIso.isBlank() || !isDailyRecapPopupEnabled()) {
            return false
        }
        return getLastSeenDailyRecapDate(userId) != todayIso
    }

    // ── Home Screen Widget Reminder Popup ────────────────────────────────

    fun getLastWidgetReminderDate(): String? = settings.getStringOrNull(KEY_LAST_WIDGET_REMINDER_DATE)
    fun setLastWidgetReminderDate(dateIso: String) {
        settings.putString(KEY_LAST_WIDGET_REMINDER_DATE, dateIso)
    }

    fun isWidgetReminderEnabled(): Boolean = settings.getBoolean(KEY_WIDGET_REMINDER_ENABLED, true)
    fun setWidgetReminderEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_WIDGET_REMINDER_ENABLED, enabled)
    }

    /**
     * Returns true at most once per calendar day when the user has not yet added a home-screen widget.
     */
    fun shouldShowDailyWidgetReminder(todayIso: String, isWidgetInstalled: Boolean): Boolean {
        if (!hasActiveSessionProvider() || isWidgetInstalled || !isWidgetReminderEnabled()) return false
        return getLastWidgetReminderDate() != todayIso
    }

    // ── Session Cleanup ──────────────────────────────────────────────────

    fun clearUserScopedData() {
        settings.remove(KEY_DAILY_MEAL_PLAN_DISMISSED_DATE)
    }

    companion object {
        private const val KEY_USER_ID = "ht_user_id"
        private const val KEY_ACCESS_TOKEN = "ht_access_token"
        private const val KEY_IS_GUEST = "ht_is_guest"
        private const val GUEST_USER_ID = -1

        private const val KEY_HAS_SEEN_ONBOARDING = "ht_has_seen_onboarding"
        private const val KEY_HAS_SEEN_MEAL_PLANNER_COACHMARK = "ht_has_seen_meal_planner_coachmark"
        private const val KEY_DAILY_MEAL_PLAN_DISMISSED_DATE = "ht_daily_meal_plan_dismissed_date"
        private const val KEY_WORKOUT_DEVICE_TIP_DISMISSED = "ht_workout_device_tip_dismissed"
        private const val KEY_WEIGHT_SCALE_TIP_DISMISSED = "ht_weight_scale_tip_dismissed"
        private const val KEY_LAST_SEEN_WEEKLY_SUMMARY_MONDAY = "ht_last_seen_weekly_summary_monday"
        private const val KEY_WEEKLY_SUMMARY_POPUP_ENABLED = "ht_weekly_summary_popup_enabled"
        private const val KEY_LAST_SEEN_DAILY_RECAP_DATE = "ht_last_seen_daily_recap_date"
        private const val KEY_DAILY_RECAP_POPUP_ENABLED = "ht_daily_recap_popup_enabled"
        private const val KEY_LAST_WIDGET_REMINDER_DATE = "ht_last_widget_reminder_date"
        private const val KEY_WIDGET_REMINDER_ENABLED = "ht_widget_reminder_enabled"
    }
}
