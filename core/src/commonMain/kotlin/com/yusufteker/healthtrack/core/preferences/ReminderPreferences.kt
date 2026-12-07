package com.yusufteker.healthtrack.core.preferences

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.model.WeightReminderFrequency
import com.yusufteker.healthtrack.core.model.WorkoutReminderFrequency

/**
 * Stores local notification schedules (weight, workout, food, weekly report)
 * and anti-spam throttling metadata (daily caps, ignored counters, permission cooldowns).
 */
class ReminderPreferences(private val settings: Settings = Settings()) {

    // ── Weight Reminder Schedule ─────────────────────────────────────────

    fun getWeightReminderFrequency(): WeightReminderFrequency =
        WeightReminderFrequency.fromId(settings.getStringOrNull(KEY_WEIGHT_REMINDER_FREQ))

    fun setWeightReminderFrequency(freq: WeightReminderFrequency) {
        settings.putString(KEY_WEIGHT_REMINDER_FREQ, freq.id)
    }

    fun getWeightReminderHour(): Int = settings.getInt(KEY_WEIGHT_REMINDER_HOUR, 8)
    fun setWeightReminderHour(hour: Int) {
        settings.putInt(KEY_WEIGHT_REMINDER_HOUR, hour.coerceIn(0, 23))
    }

    fun getWeightReminderMinute(): Int = settings.getInt(KEY_WEIGHT_REMINDER_MINUTE, 0)
    fun setWeightReminderMinute(minute: Int) {
        settings.putInt(KEY_WEIGHT_REMINDER_MINUTE, minute.coerceIn(0, 59))
    }

    fun getLastWeightReminderDate(): String? = settings.getStringOrNull(KEY_LAST_WEIGHT_REMINDER_DATE)
    fun setLastWeightReminderDate(dateIso: String) {
        settings.putString(KEY_LAST_WEIGHT_REMINDER_DATE, dateIso)
    }

    fun getIgnoredWeightNotificationCount(): Int = settings.getInt(KEY_IGNORED_WEIGHT_NOTIF_COUNT, 0)
    fun setIgnoredWeightNotificationCount(count: Int) {
        settings.putInt(KEY_IGNORED_WEIGHT_NOTIF_COUNT, count.coerceAtLeast(0))
    }

    // ── Workout Reminder Schedule ────────────────────────────────────────

    fun getWorkoutReminderFrequency(): WorkoutReminderFrequency =
        WorkoutReminderFrequency.fromId(settings.getStringOrNull(KEY_WORKOUT_REMINDER_FREQ))

    fun setWorkoutReminderFrequency(freq: WorkoutReminderFrequency) {
        settings.putString(KEY_WORKOUT_REMINDER_FREQ, freq.id)
    }

    fun getWorkoutReminderHour(): Int = settings.getInt(KEY_WORKOUT_REMINDER_HOUR, 18)
    fun setWorkoutReminderHour(hour: Int) {
        settings.putInt(KEY_WORKOUT_REMINDER_HOUR, hour)
    }

    fun getWorkoutReminderMinute(): Int = settings.getInt(KEY_WORKOUT_REMINDER_MINUTE, 0)
    fun setWorkoutReminderMinute(minute: Int) {
        settings.putInt(KEY_WORKOUT_REMINDER_MINUTE, minute)
    }

    fun getLastWorkoutReminderDate(): String? = settings.getStringOrNull(KEY_LAST_WORKOUT_REMINDER_DATE)
    fun setLastWorkoutReminderDate(dateIso: String) {
        settings.putString(KEY_LAST_WORKOUT_REMINDER_DATE, dateIso)
    }

    fun getIgnoredWorkoutNotificationCount(): Int = settings.getInt(KEY_IGNORED_WORKOUT_NOTIF_COUNT, 0)
    fun setIgnoredWorkoutNotificationCount(count: Int) {
        settings.putInt(KEY_IGNORED_WORKOUT_NOTIF_COUNT, count)
    }

    // ── Food & Weekly Report Reminders ───────────────────────────────────

    fun isFoodReminderEnabled(): Boolean = settings.getBoolean(KEY_FOOD_REMINDER_ENABLED, true)
    fun setFoodReminderEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_FOOD_REMINDER_ENABLED, enabled)
    }

    fun getLastFoodReminderDate(): String? = settings.getStringOrNull(KEY_LAST_FOOD_REMINDER_DATE)
    fun setLastFoodReminderDate(dateIso: String) {
        settings.putString(KEY_LAST_FOOD_REMINDER_DATE, dateIso)
    }

    fun getIgnoredFoodNotificationCount(): Int = settings.getInt(KEY_IGNORED_FOOD_NOTIF_COUNT, 0)
    fun setIgnoredFoodNotificationCount(count: Int) {
        settings.putInt(KEY_IGNORED_FOOD_NOTIF_COUNT, count.coerceAtLeast(0))
    }

    fun getLastWeeklyReportReminderDate(): String? = settings.getStringOrNull(KEY_LAST_WEEKLY_REPORT_REMINDER_DATE)
    fun setLastWeeklyReportReminderDate(dateIso: String) {
        settings.putString(KEY_LAST_WEEKLY_REPORT_REMINDER_DATE, dateIso)
    }

    // ── Global Anti-Spam & Permission Cooldowns ──────────────────────────

    fun getDailyReminderCountForDate(dateIso: String): Int {
        val storedDate = settings.getStringOrNull(KEY_DAILY_REMINDER_SENT_DATE)
        return if (storedDate == dateIso) settings.getInt(KEY_DAILY_REMINDER_SENT_COUNT, 0) else 0
    }

    fun incrementDailyReminderCount(dateIso: String): Int {
        val nextCount = getDailyReminderCountForDate(dateIso) + 1
        settings.putString(KEY_DAILY_REMINDER_SENT_DATE, dateIso)
        settings.putInt(KEY_DAILY_REMINDER_SENT_COUNT, nextCount)
        return nextCount
    }

    fun getLastLocalReminderSentAtMs(): Long = settings.getLong(KEY_LAST_LOCAL_REMINDER_SENT_MS, 0L)
    fun setLastLocalReminderSentAtMs(ms: Long) {
        settings.putLong(KEY_LAST_LOCAL_REMINDER_SENT_MS, ms)
    }

    fun getLastAppActiveAtMs(): Long = settings.getLong(KEY_LAST_APP_ACTIVE_MS, 0L)
    fun setLastAppActiveAtMs(ms: Long) {
        settings.putLong(KEY_LAST_APP_ACTIVE_MS, ms)
    }

    fun getLastNotifPermPromptMs(): Long = settings.getLong(KEY_LAST_NOTIF_PERM_PROMPT_MS, 0L)
    fun setLastNotifPermPromptMs(ms: Long) {
        settings.putLong(KEY_LAST_NOTIF_PERM_PROMPT_MS, ms)
    }

    // ── Session Cleanup ──────────────────────────────────────────────────

    fun clearUserScopedData() {
        settings.remove(KEY_LAST_WORKOUT_REMINDER_DATE)
        settings.remove(KEY_IGNORED_WORKOUT_NOTIF_COUNT)
        settings.remove(KEY_LAST_WEIGHT_REMINDER_DATE)
        settings.remove(KEY_LAST_FOOD_REMINDER_DATE)
        settings.remove(KEY_LAST_WEEKLY_REPORT_REMINDER_DATE)
        settings.remove(KEY_IGNORED_FOOD_NOTIF_COUNT)
        settings.remove(KEY_IGNORED_WEIGHT_NOTIF_COUNT)
        settings.remove(KEY_DAILY_REMINDER_SENT_DATE)
        settings.remove(KEY_DAILY_REMINDER_SENT_COUNT)
        settings.remove(KEY_LAST_LOCAL_REMINDER_SENT_MS)
        settings.remove(KEY_LAST_APP_ACTIVE_MS)
    }

    companion object {
        private const val KEY_WEIGHT_REMINDER_FREQ = "ht_weight_reminder_frequency"
        private const val KEY_WEIGHT_REMINDER_HOUR = "ht_weight_reminder_hour"
        private const val KEY_WEIGHT_REMINDER_MINUTE = "ht_weight_reminder_minute"
        private const val KEY_WORKOUT_REMINDER_FREQ = "ht_workout_reminder_frequency"
        private const val KEY_WORKOUT_REMINDER_HOUR = "ht_workout_reminder_hour"
        private const val KEY_WORKOUT_REMINDER_MINUTE = "ht_workout_reminder_minute"
        private const val KEY_LAST_WORKOUT_REMINDER_DATE = "ht_last_workout_reminder_date"
        private const val KEY_IGNORED_WORKOUT_NOTIF_COUNT = "ht_ignored_workout_notif_count"
        private const val KEY_FOOD_REMINDER_ENABLED = "ht_food_reminder_enabled"
        private const val KEY_LAST_WEIGHT_REMINDER_DATE = "ht_last_weight_reminder_date"
        private const val KEY_LAST_FOOD_REMINDER_DATE = "ht_last_food_reminder_date"
        private const val KEY_LAST_WEEKLY_REPORT_REMINDER_DATE = "ht_last_weekly_report_reminder_date"
        private const val KEY_IGNORED_FOOD_NOTIF_COUNT = "ht_ignored_food_notif_count"
        private const val KEY_IGNORED_WEIGHT_NOTIF_COUNT = "ht_ignored_weight_notif_count"
        private const val KEY_DAILY_REMINDER_SENT_DATE = "ht_daily_reminder_sent_date"
        private const val KEY_DAILY_REMINDER_SENT_COUNT = "ht_daily_reminder_sent_count"
        private const val KEY_LAST_LOCAL_REMINDER_SENT_MS = "ht_last_local_reminder_sent_ms"
        private const val KEY_LAST_APP_ACTIVE_MS = "ht_last_app_active_ms"
        private const val KEY_LAST_NOTIF_PERM_PROMPT_MS = "ht_last_notif_perm_prompt_ms"
    }
}
