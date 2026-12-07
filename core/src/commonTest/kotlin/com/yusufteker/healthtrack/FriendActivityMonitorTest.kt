package com.yusufteker.healthtrack

import com.russhwolf.settings.MapSettings
import com.yusufteker.healthtrack.core.model.FriendActivityType
import com.yusufteker.healthtrack.core.model.FriendBaselineEntry
import com.yusufteker.healthtrack.core.model.FriendNotificationBus
import com.yusufteker.healthtrack.core.model.FriendNotificationEvent
import com.yusufteker.healthtrack.core.model.FriendNotificationJsonCodec
import com.yusufteker.healthtrack.core.model.LeaderboardEntryDto
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.FriendActivityMonitor
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FriendActivityMonitorTest {

    @Test
    fun pendingFriendNotificationsPersistDeduplicateAndClear() {
        val storage = TokenStorage(MapSettings())

        val first = FriendNotificationEvent(
            id = "push_1",
            actorUserId = 10,
            actorName = "Ayşe",
            type = FriendActivityType.WORKOUT,
            titleTr = "Ayşe spor yaptı",
            titleEn = "Ayşe completed a workout",
            messageTr = "+320 kcal yaktı",
            messageEn = "Burned +320 kcal",
            createdAtMs = 1_000L
        )
        val duplicate = first.copy(titleTr = "Duplicate should be ignored")
        val second = first.copy(
            id = "push_2",
            actorUserId = 11,
            actorName = "Emre",
            type = FriendActivityType.MEAL
        )

        storage.social.enqueuePendingFriendNotification(first)
        storage.social.enqueuePendingFriendNotification(duplicate)
        storage.social.enqueuePendingFriendNotification(second)

        val pending = storage.social.getPendingFriendNotifications()
        assertEquals(2, pending.size)
        assertEquals(listOf("push_1", "push_2"), pending.map { it.id })
        assertEquals("Ayşe spor yaptı", pending.first().titleTr)

        storage.social.clearPendingFriendNotifications()
        assertTrue(storage.social.getPendingFriendNotifications().isEmpty())
    }

    @Test
    fun detectFriendActivityChangesGeneratesOnlyWorkoutEvents() {
        val previous = listOf(
            FriendBaselineEntry(userId = 1, score = 100, caloriesBurned = 200, workoutMinutes = 20, healthyEatingScore = 60, streakDays = 2),
            FriendBaselineEntry(userId = 2, score = 80, caloriesBurned = 0, workoutMinutes = 0, healthyEatingScore = 50, streakDays = 1),
            FriendBaselineEntry(userId = 3, score = 50, caloriesBurned = 0, workoutMinutes = 0, healthyEatingScore = 70, streakDays = 2),
            FriendBaselineEntry(userId = 4, score = 120, caloriesBurned = 0, workoutMinutes = 0, healthyEatingScore = 40, streakDays = 1),
            FriendBaselineEntry(userId = 5, score = 90, caloriesBurned = 150, workoutMinutes = 15, healthyEatingScore = 80, streakDays = 3),
            FriendBaselineEntry(userId = 6, score = 60, caloriesBurned = 100, workoutMinutes = 10, healthyEatingScore = 50, streakDays = 1)
        )

        val current = listOf(
            // 1: Burned calories increased -> WORKOUT
            LeaderboardEntryDto(rank = 1, userId = 1, name = "Ayşe", username = "ayse", score = 140, caloriesBurned = 450, workoutMinutes = 45, healthyEatingScore = 60, streakDays = 2),
            // 2: Workout minutes increased -> WORKOUT
            LeaderboardEntryDto(rank = 2, userId = 2, name = "Mert", username = "mert", score = 90, caloriesBurned = 0, workoutMinutes = 30, healthyEatingScore = 50, streakDays = 1),
            // 3: Healthy eating score increased -> ignored (meal notifications disabled)
            LeaderboardEntryDto(rank = 3, userId = 3, name = "Deniz", username = "deniz", score = 70, caloriesBurned = 0, workoutMinutes = 0, healthyEatingScore = 85, streakDays = 2),
            // 4: Streak increased -> ignored
            LeaderboardEntryDto(rank = 4, userId = 4, name = "Zeynep", username = "zeynep", score = 135, caloriesBurned = 0, workoutMinutes = 0, healthyEatingScore = 40, streakDays = 2),
            // 5: XP increased without workout -> ignored
            LeaderboardEntryDto(rank = 5, userId = 5, name = "Can", username = "can", score = 125, caloriesBurned = 150, workoutMinutes = 15, healthyEatingScore = 80, streakDays = 3),
            // 6: Unchanged -> ignored
            LeaderboardEntryDto(rank = 6, userId = 6, name = "Ege", username = "ege", score = 60, caloriesBurned = 100, workoutMinutes = 10, healthyEatingScore = 50, streakDays = 1)
        )

        val events = FriendActivityMonitor.detectFriendActivityChanges(
            previous = previous,
            current = current,
            dateIso = "2026-11-15",
            nowMs = 5_000L
        )

        assertEquals(2, events.size)
        assertTrue(events.all { it.type == FriendActivityType.WORKOUT })
        assertEquals("Ayşe", events[0].actorName)
        assertTrue(events[0].messageTr.contains("+250 kcal"))
        assertTrue(events[0].titleTr.contains("25 dk") || events[0].messageTr.contains("25 dk"))

        assertEquals("Mert", events[1].actorName)
        assertTrue(events[1].messageTr.contains("+30 dk"))
    }

    @Test
    fun jsonCodecRoundTripsEventsAndBaselines() {
        val events = listOf(
            FriendNotificationEvent(
                id = "ev_1",
                actorUserId = 42,
                actorName = "Kaan",
                actorUsername = "kaan_fit",
                type = FriendActivityType.BADGE,
                titleTr = "Rozet kazandı",
                titleEn = "Unlocked a badge",
                messageTr = "Altın seri",
                messageEn = "Gold streak",
                createdAtMs = 99_000L
            )
        )
        val encodedEvents = FriendNotificationJsonCodec.encodeList(events)
        assertEquals(events, FriendNotificationJsonCodec.decodeList(encodedEvents))

        val baselines = listOf(
            FriendBaselineEntry(userId = 42, score = 500, caloriesBurned = 600, workoutMinutes = 55, healthyEatingScore = 90, streakDays = 7)
        )
        val encodedBaseline = FriendNotificationJsonCodec.encodeBaseline(baselines)
        assertEquals(baselines, FriendNotificationJsonCodec.decodeBaseline(encodedBaseline))
    }

    @Test
    fun monitorBannerQueueDisplaysFifoAndClearsCleanly() {
        val storage = TokenStorage(MapSettings())
        val apiClient = HealthApiClient(storage, baseUrl = "http://127.0.0.1:0")
        val monitor = FriendActivityMonitor(apiClient, storage)

        val e1 = FriendNotificationEvent("id_1", 1, "A", type = FriendActivityType.WORKOUT, titleTr = "T1", titleEn = "T1", messageTr = "M1", messageEn = "M1")
        val e2 = FriendNotificationEvent("id_2", 2, "B", type = FriendActivityType.MEAL, titleTr = "T2", titleEn = "T2", messageTr = "M2", messageEn = "M2")
        val e3 = FriendNotificationEvent("id_3", 3, "C", type = FriendActivityType.FOLLOW_REQUEST, titleTr = "T3", titleEn = "T3", messageTr = "M3", messageEn = "M3")

        assertNull(monitor.currentBanner.value)
        monitor.enqueueForImmediateDisplay(e1)
        monitor.enqueueForImmediateDisplay(e1) // duplicate ignored
        monitor.enqueueForImmediateDisplay(e2) // MEAL ignored
        monitor.enqueueForImmediateDisplay(e3)

        assertEquals("id_1", monitor.currentBanner.value?.id)
        monitor.dismissCurrentBanner()
        assertEquals("id_3", monitor.currentBanner.value?.id)

        monitor.clearAll()
        assertNull(monitor.currentBanner.value)
    }

    @Test
    fun detectFriendActivityChangesSkipsMutedFriends() {
        val previous = listOf(
            FriendBaselineEntry(userId = 1, score = 100, caloriesBurned = 200, workoutMinutes = 20, healthyEatingScore = 60, streakDays = 2),
            FriendBaselineEntry(userId = 2, score = 80, caloriesBurned = 0, workoutMinutes = 0, healthyEatingScore = 50, streakDays = 1)
        )

        val current = listOf(
            LeaderboardEntryDto(rank = 1, userId = 1, name = "Ayşe", username = "ayse", score = 140, caloriesBurned = 450, workoutMinutes = 45, healthyEatingScore = 60, streakDays = 2),
            LeaderboardEntryDto(rank = 2, userId = 2, name = "Mert", username = "mert", score = 90, caloriesBurned = 0, workoutMinutes = 30, healthyEatingScore = 50, streakDays = 1)
        )

        // Mute user 1 (Ayşe)
        val events = FriendActivityMonitor.detectFriendActivityChanges(
            previous = previous,
            current = current,
            dateIso = "2026-11-15",
            nowMs = 5_000L,
            mutedUserIds = setOf(1)
        )

        assertEquals(1, events.size)
        assertEquals("Mert", events[0].actorName)
    }

    @Test
    fun tokenStorageManagesMutedFriends() {
        val storage = TokenStorage(MapSettings())
        storage.saveSession(10, "Test", "test", "token", "refresh")

        assertTrue(storage.social.isFriendWorkoutTrackingEnabled(99))
        storage.social.setFriendWorkoutTrackingEnabled(99, enabled = false)
        kotlin.test.assertFalse(storage.social.isFriendWorkoutTrackingEnabled(99))
        assertEquals(setOf(99), storage.social.getMutedWorkoutFriendIds())

        storage.social.setFriendWorkoutTrackingEnabled(99, enabled = true)
        assertTrue(storage.social.isFriendWorkoutTrackingEnabled(99))
        assertTrue(storage.social.getMutedWorkoutFriendIds().isEmpty())
    }

    @Test
    fun detectFriendActivityChangesNotifiesOnFirstOpenOfDayWhenBaselineIsEmpty() {
        val current = listOf(
            LeaderboardEntryDto(rank = 1, userId = 10, name = "Ece Kaya", username = "ece", score = 120, caloriesBurned = 340, workoutMinutes = 35, healthyEatingScore = 80, streakDays = 3),
            LeaderboardEntryDto(rank = 2, userId = 11, name = "Ali", username = "ali", score = 50, caloriesBurned = 0, workoutMinutes = 0, healthyEatingScore = 90, streakDays = 1)
        )

        val events = FriendActivityMonitor.detectFriendActivityChanges(
            previous = emptyList(),
            current = current,
            dateIso = "2026-11-23",
            nowMs = 10_000L
        )

        assertEquals(1, events.size)
        assertEquals(10, events[0].actorUserId)
        assertEquals(FriendActivityType.WORKOUT, events[0].type)
        assertTrue(events[0].titleTr.contains("Ece"))
        assertTrue(events[0].titleTr.contains("35 dk"))
        assertTrue(events[0].messageTr.contains("+340 kcal"))
    }

    @Test
    fun tokenStoragePersistsAndClearsUnreadNotificationBadge() {
        val storage = TokenStorage(MapSettings())
        assertFalse(storage.social.getHasUnreadNotificationBadge())

        storage.social.setHasUnreadNotificationBadge(true)
        assertTrue(storage.social.getHasUnreadNotificationBadge())

        storage.social.setHasUnreadNotificationBadge(false)
        assertFalse(storage.social.getHasUnreadNotificationBadge())
    }

    @Test
    fun monitorInitializesAndUpdatesUnreadBadgeOnPushFlushAndRead() = runTest {
        val settings = MapSettings()
        val storage = TokenStorage(settings)
        storage.saveSession(10, "Test", "test", "token", "refresh")
        storage.social.setHasUnreadNotificationBadge(true)
        val apiClient = HealthApiClient(storage, baseUrl = "http://127.0.0.1:0")

        // Initializes from persisted flag
        val initialMonitor = FriendActivityMonitor(apiClient, storage)
        assertTrue(initialMonitor.hasUnreadNotifications.value)

        // markNotificationsAsRead clears unread flag without wiping pendingFollowRequestsCount
        initialMonitor.updatePendingFollowRequestsCount(2)
        initialMonitor.markNotificationsAsRead()
        assertFalse(initialMonitor.hasUnreadNotifications.value)
        assertFalse(storage.social.getHasUnreadNotificationBadge())
        assertEquals(2, initialMonitor.pendingFollowRequestsCount.value)

        // clearAll clears both unread state (memory & storage) and pendingFollowRequestsCount
        initialMonitor.markHasUnreadNotification()
        assertTrue(initialMonitor.hasUnreadNotifications.value)
        initialMonitor.clearAll()
        assertFalse(initialMonitor.hasUnreadNotifications.value)
        assertFalse(storage.social.getHasUnreadNotificationBadge())
        assertEquals(0, initialMonitor.pendingFollowRequestsCount.value)

        // enqueueForImmediateDisplay sets unread badge
        val workoutEvent = FriendNotificationEvent(
            id = "ev_w",
            actorUserId = 20,
            actorName = "Mert",
            type = FriendActivityType.WORKOUT,
            titleTr = "T",
            titleEn = "T",
            messageTr = "M",
            messageEn = "M"
        )
        initialMonitor.enqueueForImmediateDisplay(workoutEvent)
        assertTrue(initialMonitor.hasUnreadNotifications.value)
        assertTrue(storage.social.getHasUnreadNotificationBadge())
        initialMonitor.clearAll()

        // flushPendingPushes sets unread badge and pendingFollowRequestsCount for FOLLOW_REQUEST
        storage.social.enqueuePendingFriendNotification(
            FriendNotificationEvent(
                id = "ev_req_flush",
                actorUserId = 21,
                actorName = "Deniz",
                type = FriendActivityType.FOLLOW_REQUEST,
                titleTr = "T",
                titleEn = "T",
                messageTr = "M",
                messageEn = "M"
            )
        )
        val flushed = initialMonitor.flushPendingPushes()
        assertEquals(1, flushed.size)
        assertTrue(initialMonitor.hasUnreadNotifications.value)
        assertEquals(1, initialMonitor.pendingFollowRequestsCount.value)
        initialMonitor.clearAll()

        // Live push bus: ignores MEAL & muted WORKOUT, marks unread for WORKOUT / GENERAL / FOLLOW_REQUEST
        storage.social.setFriendWorkoutTrackingEnabled(30, enabled = false)
        val collectorJob = launch(start = CoroutineStart.UNDISPATCHED) {
            initialMonitor.observeLivePushBus()
        }

        FriendNotificationBus.emitLive(
            FriendNotificationEvent(
                id = "live_meal",
                actorUserId = 31,
                actorName = "A",
                type = FriendActivityType.MEAL,
                titleTr = "T",
                titleEn = "T",
                messageTr = "M",
                messageEn = "M"
            )
        )
        FriendNotificationBus.emitLive(
            FriendNotificationEvent(
                id = "live_muted_workout",
                actorUserId = 30,
                actorName = "Muted",
                type = FriendActivityType.WORKOUT,
                titleTr = "T",
                titleEn = "T",
                messageTr = "M",
                messageEn = "M"
            )
        )
        testScheduler.advanceUntilIdle()
        assertFalse(initialMonitor.hasUnreadNotifications.value)

        FriendNotificationBus.emitLive(
            FriendNotificationEvent(
                id = "live_general",
                actorUserId = 32,
                actorName = "HealthTrack",
                type = FriendActivityType.GENERAL,
                titleTr = "T",
                titleEn = "T",
                messageTr = "M",
                messageEn = "M"
            )
        )
        testScheduler.advanceUntilIdle()
        assertTrue(initialMonitor.hasUnreadNotifications.value)
        assertTrue(storage.social.getHasUnreadNotificationBadge())

        initialMonitor.markNotificationsAsRead()
        FriendNotificationBus.emitLive(
            FriendNotificationEvent(
                id = "live_follow_req",
                actorUserId = 33,
                actorName = "Can",
                type = FriendActivityType.FOLLOW_REQUEST,
                titleTr = "T",
                titleEn = "T",
                messageTr = "M",
                messageEn = "M"
            )
        )
        testScheduler.advanceUntilIdle()
        assertTrue(initialMonitor.hasUnreadNotifications.value)
        assertEquals(1, initialMonitor.pendingFollowRequestsCount.value)

        collectorJob.cancel()
    }

    @Test
    fun enqueueForImmediateDisplaySuppressesDuplicateActorAndTypeEvenWithDifferentIds() {
        val storage = TokenStorage(MapSettings())
        val apiClient = HealthApiClient(storage, baseUrl = "http://127.0.0.1:0")
        val monitor = FriendActivityMonitor(apiClient, storage)

        val pushEvent = FriendNotificationEvent(
            id = "push_workout_10_w1",
            actorUserId = 10,
            actorName = "Ece",
            type = FriendActivityType.WORKOUT,
            titleTr = "Ece koşu yaptı",
            titleEn = "Ece went for a run",
            messageTr = "+300 kcal",
            messageEn = "+300 kcal"
        )
        val pollEventSameActor = FriendNotificationEvent(
            id = "act_10_2026-12-04_burn_300",
            actorUserId = 10,
            actorName = "Ece",
            type = FriendActivityType.WORKOUT,
            titleTr = "Ece spor yaptı",
            titleEn = "Ece worked out",
            messageTr = "+300 kcal",
            messageEn = "+300 kcal"
        )
        val differentActorEvent = FriendNotificationEvent(
            id = "push_workout_11_w2",
            actorUserId = 11,
            actorName = "Mert",
            type = FriendActivityType.WORKOUT,
            titleTr = "Mert spor yaptı",
            titleEn = "Mert worked out",
            messageTr = "+400 kcal",
            messageEn = "+400 kcal"
        )

        monitor.enqueueForImmediateDisplay(pushEvent)
        monitor.enqueueForImmediateDisplay(pollEventSameActor) // dropped within 60s
        monitor.enqueueForImmediateDisplay(differentActorEvent) // queued

        assertEquals("push_workout_10_w1", monitor.currentBanner.value?.id)
        monitor.dismissCurrentBanner()
        assertEquals("push_workout_11_w2", monitor.currentBanner.value?.id)
        monitor.dismissCurrentBanner()
        assertNull(monitor.currentBanner.value)
    }
}

