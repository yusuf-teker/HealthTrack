package com.yusufteker.healthtrack.core.preferences

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.model.FriendBaselineEntry
import com.yusufteker.healthtrack.core.model.FriendNotificationEvent
import com.yusufteker.healthtrack.core.model.FriendNotificationJsonCodec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores social & challenge preferences:
 * - Cached friends count (used by gamification badges)
 * - Pending friend push notification queue & unread badge
 * - Daily friend activity baselines & seen follow requests
 * - Muted workout friend IDs
 * - Challenge nudge cooldown unlock timestamps
 */
class SocialPreferences(
    private val settings: Settings = Settings(),
    private val currentUserIdProvider: () -> Int = { settings.getInt(KEY_USER_ID, 0) }
) {

    private val _friendsCountFlow = MutableStateFlow(getFriendsCount())
    val friendsCountFlow: StateFlow<Int> = _friendsCountFlow.asStateFlow()

    // ── Friends Count ────────────────────────────────────────────────────

    fun getFriendsCount(userId: Int = currentUserIdProvider()): Int {
        if (userId <= 0) return 0
        return settings.getInt("${KEY_SOCIAL_FRIENDS_COUNT_PREFIX}_$userId", 0).coerceAtLeast(0)
    }

    fun setFriendsCount(count: Int, userId: Int = currentUserIdProvider()) {
        if (userId <= 0) return
        val normalized = count.coerceAtLeast(0)
        settings.putInt("${KEY_SOCIAL_FRIENDS_COUNT_PREFIX}_$userId", normalized)
        if (userId == currentUserIdProvider()) {
            _friendsCountFlow.value = normalized
        }
    }

    // ── Pending Friend Notification Push Queue ───────────────────────────

    fun getPendingFriendNotifications(): List<FriendNotificationEvent> =
        FriendNotificationJsonCodec.decodeList(settings.getStringOrNull(KEY_PENDING_FRIEND_NOTIFS))

    fun enqueuePendingFriendNotification(event: FriendNotificationEvent) {
        val current = getPendingFriendNotifications().toMutableList()
        if (current.none { it.id == event.id }) {
            current.add(event)
            settings.putString(KEY_PENDING_FRIEND_NOTIFS, FriendNotificationJsonCodec.encodeList(current))
        }
    }

    fun replacePendingFriendNotifications(events: List<FriendNotificationEvent>) {
        if (events.isEmpty()) {
            settings.remove(KEY_PENDING_FRIEND_NOTIFS)
        } else {
            settings.putString(KEY_PENDING_FRIEND_NOTIFS, FriendNotificationJsonCodec.encodeList(events))
        }
    }

    fun removePendingFriendNotification(id: String) {
        val remaining = getPendingFriendNotifications().filterNot { it.id == id }
        replacePendingFriendNotifications(remaining)
    }

    fun clearPendingFriendNotifications() {
        settings.remove(KEY_PENDING_FRIEND_NOTIFS)
    }

    fun getHasUnreadNotificationBadge(): Boolean =
        settings.getBoolean(KEY_HAS_UNREAD_NOTIF_BADGE, false)

    fun setHasUnreadNotificationBadge(hasUnread: Boolean) {
        if (hasUnread) {
            settings.putBoolean(KEY_HAS_UNREAD_NOTIF_BADGE, true)
        } else {
            settings.remove(KEY_HAS_UNREAD_NOTIF_BADGE)
        }
    }

    // ── Friend Activity Baselines & Follow Requests ──────────────────────

    fun getFriendActivityBaseline(userId: Int, dateIso: String): List<FriendBaselineEntry>? {
        val key = "${KEY_FRIEND_BASELINE_PREFIX}_${userId}_$dateIso"
        val raw = settings.getStringOrNull(key) ?: return null
        return FriendNotificationJsonCodec.decodeBaseline(raw)
    }

    fun saveFriendActivityBaseline(
        userId: Int,
        dateIso: String,
        entries: List<FriendBaselineEntry>
    ) {
        val prevDateKey = "${KEY_FRIEND_BASELINE_LAST_DATE}_$userId"
        val prevDate = settings.getStringOrNull(prevDateKey)
        if (!prevDate.isNullOrBlank() && prevDate != dateIso) {
            settings.remove("${KEY_FRIEND_BASELINE_PREFIX}_${userId}_$prevDate")
        }
        settings.putString(prevDateKey, dateIso)
        settings.putString(
            "${KEY_FRIEND_BASELINE_PREFIX}_${userId}_$dateIso",
            FriendNotificationJsonCodec.encodeBaseline(entries)
        )
    }

    fun getSeenFollowRequestIds(userId: Int): Set<Int> {
        val raw = settings.getStringOrNull("${KEY_SEEN_FOLLOW_REQUESTS}_$userId") ?: return emptySet()
        return raw.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun saveSeenFollowRequestIds(userId: Int, ids: Set<Int>) {
        val key = "${KEY_SEEN_FOLLOW_REQUESTS}_$userId"
        if (ids.isEmpty()) {
            settings.remove(key)
        } else {
            settings.putString(key, ids.joinToString(","))
        }
    }

    // ── Muted Workout Friends ────────────────────────────────────────────

    fun getMutedWorkoutFriendIds(userId: Int = currentUserIdProvider()): Set<Int> {
        if (userId <= 0) return emptySet()
        val raw = settings.getStringOrNull("${KEY_MUTED_WORKOUT_FRIENDS_PREFIX}_$userId") ?: return emptySet()
        return raw.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun setFriendWorkoutTrackingEnabled(
        friendUserId: Int,
        enabled: Boolean,
        userId: Int = currentUserIdProvider()
    ) {
        if (userId <= 0 || friendUserId <= 0) return
        val current = getMutedWorkoutFriendIds(userId).toMutableSet()
        if (enabled) {
            current.remove(friendUserId)
        } else {
            current.add(friendUserId)
        }
        val key = "${KEY_MUTED_WORKOUT_FRIENDS_PREFIX}_$userId"
        if (current.isEmpty()) {
            settings.remove(key)
        } else {
            settings.putString(key, current.joinToString(","))
        }
    }

    fun isFriendWorkoutTrackingEnabled(
        friendUserId: Int,
        userId: Int = currentUserIdProvider()
    ): Boolean {
        if (friendUserId <= 0) return true
        return friendUserId !in getMutedWorkoutFriendIds(userId)
    }

    fun syncMutedWorkoutFriendIds(
        mutedIds: Collection<Int>,
        userId: Int = currentUserIdProvider()
    ) {
        if (userId <= 0) return
        val clean = mutedIds.filter { it > 0 }.toSet()
        val key = "${KEY_MUTED_WORKOUT_FRIENDS_PREFIX}_$userId"
        if (clean.isEmpty()) {
            settings.remove(key)
        } else {
            settings.putString(key, clean.joinToString(","))
        }
    }

    // ── Challenge Nudge Cooldowns ────────────────────────────────────────

    fun getChallengeNudgeUnlockAtMs(
        challengeId: String,
        userId: Int = currentUserIdProvider()
    ): Long {
        if (challengeId.isBlank() || userId <= 0) return 0L
        return settings.getLong("challenge_nudge_unlock_${userId}_$challengeId", 0L)
    }

    fun setChallengeNudgeUnlockAtMs(
        challengeId: String,
        unlockAtMs: Long,
        userId: Int = currentUserIdProvider()
    ) {
        if (challengeId.isBlank() || userId <= 0) return
        settings.putLong("challenge_nudge_unlock_${userId}_$challengeId", unlockAtMs)
    }

    // ── Session Lifecycle Helpers ────────────────────────────────────────

    fun reloadForUser(userId: Int) {
        _friendsCountFlow.value = getFriendsCount(userId)
    }

    fun resetInMemoryState() {
        _friendsCountFlow.value = 0
    }

    companion object {
        private const val KEY_USER_ID = "ht_user_id"

        const val KEY_SOCIAL_FRIENDS_COUNT_PREFIX = "ht_social_friends_count"
        const val KEY_PENDING_FRIEND_NOTIFS = "ht_pending_friend_notifs"
        const val KEY_HAS_UNREAD_NOTIF_BADGE = "ht_has_unread_notif_badge"
        private const val KEY_FRIEND_BASELINE_PREFIX = "ht_friend_baseline"
        private const val KEY_FRIEND_BASELINE_LAST_DATE = "ht_friend_baseline_last_date"
        private const val KEY_SEEN_FOLLOW_REQUESTS = "ht_seen_follow_requests"
        private const val KEY_MUTED_WORKOUT_FRIENDS_PREFIX = "ht_muted_workout_friends"
    }
}
