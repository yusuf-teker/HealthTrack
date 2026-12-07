package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.model.FollowRequestItemDto
import com.yusufteker.healthtrack.core.model.FriendActivityType
import com.yusufteker.healthtrack.core.model.FriendBaselineEntry
import com.yusufteker.healthtrack.core.model.FriendNotificationBus
import com.yusufteker.healthtrack.core.model.FriendNotificationEvent
import com.yusufteker.healthtrack.core.model.LeaderboardCategory
import com.yusufteker.healthtrack.core.model.LeaderboardEntryDto
import com.yusufteker.healthtrack.core.model.LeaderboardPeriod
import com.yusufteker.healthtrack.core.model.LeaderboardScope
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates Friend Activity Notifications for both:
 * 1. **Stored/Queued Pushes** received while offline/closed — restored and shown at the top when the app opens.
 * 2. **Live In-App Push & Friend Activity Sync** while the app is open — immediately pops the top banner.
 */
class FriendActivityMonitor(
    private val apiClient: HealthApiClient,
    private val tokenStorage: TokenStorage
) {
    private val _queue = MutableStateFlow<List<FriendNotificationEvent>>(emptyList())
    private val _currentBanner = MutableStateFlow<FriendNotificationEvent?>(null)
    val currentBanner: StateFlow<FriendNotificationEvent?> = _currentBanner.asStateFlow()
    private val _pendingFollowRequestsCount = MutableStateFlow(0)
    val pendingFollowRequestsCount: StateFlow<Int> = _pendingFollowRequestsCount.asStateFlow()
    private val socialPrefs = tokenStorage.social
    private val _hasUnreadNotifications = MutableStateFlow(socialPrefs.getHasUnreadNotificationBadge())
    val hasUnreadNotifications: StateFlow<Boolean> = _hasUnreadNotifications.asStateFlow()
    private val checkMutex = Mutex()
    private var lastCheckMs: Long = 0L
    private val recentPushWorkoutActorMs = mutableMapOf<Int, Long>()
    private val recentBannerKeys = mutableMapOf<String, Long>()

    private fun recordPushReceived(event: FriendNotificationEvent, nowMs: Long = currentTimeMillis()) {
        if ((event.type == FriendActivityType.WORKOUT || event.type == FriendActivityType.CHALLENGE_UPDATE) && event.actorUserId > 0) {
            recentPushWorkoutActorMs[event.actorUserId] = nowMs
        }
    }

    /**
     * Collects live push events emitted by Android FCM / iOS Notification bridges while the app is open.
     * Should be launched once in a long-lived app scope.
     */
    suspend fun observeLivePushBus() {
        FriendNotificationBus.liveEvents.collect { event ->
            if (event.type == FriendActivityType.MEAL) return@collect
            if (event.type == FriendActivityType.WORKOUT && !socialPrefs.isFriendWorkoutTrackingEnabled(event.actorUserId)) {
                return@collect
            }
            markHasUnreadNotification()
            if (event.type == FriendActivityType.FOLLOW_REQUEST) {
                _pendingFollowRequestsCount.value = maxOf(_pendingFollowRequestsCount.value, 1)
            }
            if (!isSupportedNotification(event)) return@collect
            recordPushReceived(event)
            if (tokenStorage.isLoggedIn()) {
                enqueueForImmediateDisplay(event)
            } else {
                // Save so it shows up as a top popup as soon as the user signs in / opens the app
                socialPrefs.enqueuePendingFriendNotification(event)
            }
        }
    }

    /**
     * Flushes push notifications persisted by Firebase/APNs while the app was closed/backgrounded.
     * Returns the supported events that were enqueued for display.
     */
    fun flushPendingPushes(): List<FriendNotificationEvent> {
        syncUnreadBadgeFromStorage()
        val storedPushes = socialPrefs.getPendingFriendNotifications()
        if (storedPushes.isEmpty()) return emptyList()
        socialPrefs.clearPendingFriendNotifications()
        val eligible = storedPushes
            .filter(::isSupportedNotification)
            .filter { it.type != FriendActivityType.WORKOUT || socialPrefs.isFriendWorkoutTrackingEnabled(it.actorUserId) }
        if (eligible.isNotEmpty()) {
            markHasUnreadNotification()
            val nowMs = currentTimeMillis()
            eligible.forEach { recordPushReceived(it, nowMs) }
            if (eligible.any { it.type == FriendActivityType.FOLLOW_REQUEST }) {
                _pendingFollowRequestsCount.value = maxOf(_pendingFollowRequestsCount.value, 1)
            }
        }
        eligible.forEach { enqueueForImmediateDisplay(it) }
        return eligible
    }

    /**
     * Restores any push notifications that arrived while the app was closed/logged out,
     * and checks live friend daily activity deltas + follow requests from the backend.
     * Returns newly detected backend events (so callers can also fire a native system top notification).
     */
    suspend fun checkForUpdates(
        userId: Int,
        todayIso: String = getTodayIso(),
        force: Boolean = false,
        minIntervalMs: Long = 10_000L
    ): List<FriendNotificationEvent> = checkMutex.withLock {
        if (userId <= 0 || !tokenStorage.isLoggedIn()) return@withLock emptyList()

        // 1. Flush any push events persisted while app was closed / in background
        val flushedPushes = flushPendingPushes()
        syncUnreadBadgeFromStorage()
        val flushedWorkoutActorIds = flushedPushes
            .filter { it.type == FriendActivityType.WORKOUT && it.actorUserId > 0 }
            .map { it.actorUserId }
            .toSet()

        val nowMs = currentTimeMillis()
        recentPushWorkoutActorMs.entries.removeAll { nowMs - it.value > PUSH_ACTOR_SUPPRESSION_MS }
        val recentlyPushedWorkoutActorIds = flushedWorkoutActorIds + recentPushWorkoutActorMs.keys
        if (!force && lastCheckMs > 0L && nowMs - lastCheckMs < minIntervalMs) {
            return@withLock emptyList()
        }
        lastCheckMs = nowMs

        // Sync muted workout friend ids from backend
        apiClient.getMutedWorkoutFriendIds().onSuccess { mutedList ->
            socialPrefs.syncMutedWorkoutFriendIds(mutedList, userId)
        }

        val generatedEvents = mutableListOf<FriendNotificationEvent>()

        // 2. Check new incoming follow requests
        val seenRequestIds = socialPrefs.getSeenFollowRequestIds(userId)
        val requestsResult = apiClient.getFollowRequests()
        requestsResult.onSuccess { requests ->
            _pendingFollowRequestsCount.value = requests.size
            val currentIds = requests.map { it.id }.toSet()
            val newlyArrived = requests.filter { it.id !in seenRequestIds }
            newlyArrived.forEach { req ->
                generatedEvents.add(buildFollowRequestNotification(req, nowMs))
            }
            socialPrefs.saveSeenFollowRequestIds(userId, seenRequestIds + currentIds)
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Napier.d("Follow request poll skipped: ${err.message}", tag = "FRIEND_NOTIFY")
        }

        // 3. Diff friend daily leaderboard metrics to surface real-time friend activity
        val leaderboardResult = apiClient.getLeaderboard(
            period = LeaderboardPeriod.DAILY,
            scope = LeaderboardScope.FRIENDS,
            category = LeaderboardCategory.DISCIPLINE_XP,
            dateIso = todayIso
        )
        leaderboardResult.onSuccess { dto ->
            socialPrefs.setFriendsCount(dto.friendsCount, userId)
            val previousBaseline = socialPrefs.getFriendActivityBaseline(userId, todayIso)
            val currentFriends = dto.entries.filter { !it.isCurrentUser && it.userId != userId }

            val mutedIds = socialPrefs.getMutedWorkoutFriendIds(userId)
            val detected = detectFriendActivityChanges(
                previous = previousBaseline.orEmpty(),
                current = currentFriends,
                dateIso = todayIso,
                nowMs = nowMs,
                mutedUserIds = mutedIds
            ).filter { it.actorUserId !in recentlyPushedWorkoutActorIds }
            generatedEvents.addAll(detected)

            val updatedBaseline = currentFriends.map { entry ->
                FriendBaselineEntry(
                    userId = entry.userId,
                    score = entry.score,
                    caloriesBurned = entry.caloriesBurned,
                    workoutMinutes = entry.workoutMinutes,
                    healthyEatingScore = entry.healthyEatingScore,
                    streakDays = entry.streakDays
                )
            }
            socialPrefs.saveFriendActivityBaseline(userId, todayIso, updatedBaseline)
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Napier.d("Friend leaderboard poll skipped: ${err.message}", tag = "FRIEND_NOTIFY")
        }

        if (generatedEvents.isNotEmpty()) {
            markHasUnreadNotification()
        }
        generatedEvents.forEach { enqueueForImmediateDisplay(it) }
        return@withLock generatedEvents
    }

    fun enqueueForImmediateDisplay(event: FriendNotificationEvent) {
        if (!isSupportedNotification(event)) return
        val current = _currentBanner.value
        val existingQueue = _queue.value
        if (current?.id == event.id || existingQueue.any { it.id == event.id }) return

        val nowMs = currentTimeMillis()
        recentBannerKeys.entries.removeAll { nowMs - it.value > BANNER_DEDUP_WINDOW_MS }
        if (event.actorUserId > 0) {
            val actorKey = "${event.type.name}:${event.actorUserId}"
            val prevAt = recentBannerKeys[actorKey]
            if (prevAt != null && nowMs - prevAt < BANNER_DEDUP_WINDOW_MS) {
                return
            }
            recentBannerKeys[actorKey] = nowMs
        }

        markHasUnreadNotification()
        if (current == null) {
            _currentBanner.value = event
        } else {
            _queue.value = existingQueue + event
        }
    }

    fun dismissCurrentBanner() {
        val next = _queue.value.firstOrNull()
        if (next != null) {
            _queue.value = _queue.value.drop(1)
            _currentBanner.value = next
        } else {
            _currentBanner.value = null
        }
    }

    fun updatePendingFollowRequestsCount(count: Int) {
        _pendingFollowRequestsCount.value = count.coerceAtLeast(0)
    }

    fun markHasUnreadNotification() {
        _hasUnreadNotifications.value = true
        socialPrefs.setHasUnreadNotificationBadge(true)
    }

    fun markNotificationsAsRead() {
        _hasUnreadNotifications.value = false
        socialPrefs.setHasUnreadNotificationBadge(false)
    }

    fun syncUnreadBadgeFromStorage() {
        if (socialPrefs.getHasUnreadNotificationBadge()) {
            _hasUnreadNotifications.value = true
        }
    }

    fun clearAll() {
        _queue.value = emptyList()
        _currentBanner.value = null
        _pendingFollowRequestsCount.value = 0
        _hasUnreadNotifications.value = false
        socialPrefs.setHasUnreadNotificationBadge(false)
        recentPushWorkoutActorMs.clear()
        recentBannerKeys.clear()
        lastCheckMs = 0L
    }

    companion object {
        private const val PUSH_ACTOR_SUPPRESSION_MS = 15L * 60L * 1000L
        private const val BANNER_DEDUP_WINDOW_MS = 60_000L
        fun isSupportedNotification(event: FriendNotificationEvent): Boolean {
            return event.type == FriendActivityType.WORKOUT ||
                event.type == FriendActivityType.FOLLOW_REQUEST ||
                event.type == FriendActivityType.CHALLENGE_INVITE ||
                event.type == FriendActivityType.CHALLENGE_UPDATE
        }

        fun buildFollowRequestNotification(
            req: FollowRequestItemDto,
            nowMs: Long = currentTimeMillis()
        ): FriendNotificationEvent {
            val handle = req.requesterUsername.takeIf { it.isNotBlank() }?.let { " (@$it)" } ?: ""
            return FriendNotificationEvent(
                id = "follow_req_${req.id}",
                actorUserId = req.requesterId,
                actorName = req.requesterName,
                actorUsername = req.requesterUsername,
                type = FriendActivityType.FOLLOW_REQUEST,
                titleTr = "${req.requesterName}$handle",
                titleEn = "${req.requesterName}$handle",
                messageTr = "Sana arkadaşlık isteği gönderdi.",
                messageEn = "Sent you a friend request.",
                createdAtMs = nowMs
            )
        }

        /**
         * Pure diff engine comparing a friend's previous daily metrics to their latest metrics.
         * Produces localized activity notifications whenever a friend logs a workout.
         */
        fun detectFriendActivityChanges(
            previous: List<FriendBaselineEntry>,
            current: List<LeaderboardEntryDto>,
            dateIso: String,
            nowMs: Long = currentTimeMillis(),
            mutedUserIds: Set<Int> = emptySet()
        ): List<FriendNotificationEvent> {
            val prevById = previous.associateBy { it.userId }
            val results = mutableListOf<FriendNotificationEvent>()

            current.forEach { entry ->
                if (entry.userId in mutedUserIds) return@forEach
                val prev = prevById[entry.userId] ?: FriendBaselineEntry(userId = entry.userId)
                val actor = entry.name.trim().substringBefore(" ")
                    .ifBlank { entry.username.ifBlank { "Arkadaşın" } }

                when {
                    entry.caloriesBurned > prev.caloriesBurned -> {
                        val deltaBurn = entry.caloriesBurned - prev.caloriesBurned
                        val deltaMin = (entry.workoutMinutes - prev.workoutMinutes).coerceAtLeast(0)
                        val titleTr = if (deltaMin > 0) "💪 $actor $deltaMin dk antrenman yaptı" else "💪 $actor spor yaptı"
                        val titleEn = if (deltaMin > 0) "💪 $actor worked out for $deltaMin min" else "💪 $actor completed a workout"
                        results.add(
                            FriendNotificationEvent(
                                id = "act_${entry.userId}_${dateIso}_burn_${entry.caloriesBurned}",
                                actorUserId = entry.userId,
                                actorName = actor,
                                actorUsername = entry.username,
                                type = FriendActivityType.WORKOUT,
                                titleTr = titleTr,
                                titleEn = titleEn,
                                messageTr = "🔥 +$deltaBurn kcal yaktı • Sen de serini koru!",
                                messageEn = "🔥 Burned +$deltaBurn kcal • Keep your streak alive!",
                                createdAtMs = nowMs
                            )
                        )
                    }

                    entry.workoutMinutes > prev.workoutMinutes -> {
                        val deltaMin = entry.workoutMinutes - prev.workoutMinutes
                        results.add(
                            FriendNotificationEvent(
                                id = "act_${entry.userId}_${dateIso}_min_${entry.workoutMinutes}",
                                actorUserId = entry.userId,
                                actorName = actor,
                                actorUsername = entry.username,
                                type = FriendActivityType.WORKOUT,
                                titleTr = "🏃 $actor $deltaMin dk antrenman yaptı",
                                titleEn = "🏃 $actor worked out for $deltaMin min",
                                messageTr = "+$deltaMin dk aktif egzersiz kaydetti • Sen de serini koru!",
                                messageEn = "Logged +$deltaMin min of active exercise • Keep your streak alive!",
                                createdAtMs = nowMs
                            )
                        )
                    }
                }
            }
            return results
        }
    }
}

