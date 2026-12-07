package com.yusufteker.healthtrack

import android.Manifest
import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.yusufteker.healthtrack.app.shared.R as SharedR
import com.yusufteker.healthtrack.core.model.FriendNotificationBus
import com.yusufteker.healthtrack.core.model.FriendNotificationJsonCodec
import com.yusufteker.healthtrack.core.model.PushTokenBus
import com.yusufteker.healthtrack.core.network.TokenStorage
import io.github.aakira.napier.Napier

class HealthTrackFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Napier.d("FCM token refreshed", tag = "FCM")
        saveFcmToken(this, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        handleIncomingPushPayload(
            context = this,
            data = message.data,
            fallbackTitle = message.notification?.title,
            fallbackBody = message.notification?.body,
            messageId = message.messageId
        )
    }

    companion object {
        const val CHANNEL_ID = "ht_friend_activity_push"
        const val EXTRA_PUSH_NOTIFICATION_ID = "ht_push_notification_id"
        private const val KEY_SEEN_PUSH_DEDUP_IDS = "ht_seen_push_dedup_ids"
        private const val MAX_DEDUP_IDS = 40

        private fun isDuplicateAndRecord(prefs: android.content.SharedPreferences, dedupKey: String): Boolean {
            synchronized(this) {
                val existing = prefs.getString(KEY_SEEN_PUSH_DEDUP_IDS, null)
                    ?.split("|")
                    ?.filter { it.isNotBlank() }
                    .orEmpty()
                if (dedupKey in existing) return true
                val updated = (existing + dedupKey).takeLast(MAX_DEDUP_IDS)
                prefs.edit().putString(KEY_SEEN_PUSH_DEDUP_IDS, updated.joinToString("|")).apply()
                return false
            }
        }

        fun handleIncomingPushPayload(
            context: Context,
            data: Map<String, String>,
            fallbackTitle: String?,
            fallbackBody: String?,
            messageId: String?
        ) {
            val title = data["title"] ?: fallbackTitle
            val body = data["body"] ?: fallbackBody
            val typeRaw = data["activityType"] ?: data["type"]
            if (typeRaw != null && typeRaw.equals("MEAL", ignoreCase = true)) return
            val actorName = data["actorName"] ?: title
            val actorUsername = data["actorUsername"]
            val actorUserId = data["actorUserId"]?.toIntOrNull() ?: 0
            val sportType = data["sportType"]
            val explicitNotificationId = data["notificationId"]?.trim()?.takeIf { it.isNotBlank() }
            val id = explicitNotificationId ?: messageId

            val prefs = context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
            val dedupKey = explicitNotificationId
                ?: "${typeRaw.orEmpty()}_${actorUserId}_${System.currentTimeMillis() / 120_000L}"
            if (isDuplicateAndRecord(prefs, dedupKey)) {
                Napier.d("Duplicate push dropped: $dedupKey", tag = "FCM")
                return
            }

            val storage = TokenStorage(com.russhwolf.settings.SharedPreferencesSettings(prefs))
            if (typeRaw != null && typeRaw.equals("WORKOUT", ignoreCase = true) && actorUserId > 0) {
                if (!storage.social.isFriendWorkoutTrackingEnabled(actorUserId)) {
                    Napier.d("Workout notification dropped for muted friend $actorUserId", tag = "FCM")
                    return
                }
            }
            storage.social.setHasUnreadNotificationBadge(true)

            val isFriendActivity = typeRaw != null && (
                typeRaw.equals("WORKOUT", ignoreCase = true) ||
                    typeRaw.equals("FOLLOW_REQUEST", ignoreCase = true) ||
                    typeRaw.equals("CHALLENGE_INVITE", ignoreCase = true) ||
                    typeRaw.equals("CHALLENGE_UPDATE", ignoreCase = true)
                )
            val openTab = data["open_tab"]?.takeIf { it.isNotBlank() }
                ?: data["targetTab"]?.takeIf { it.isNotBlank() }
                ?: if (typeRaw.equals("WORKOUT", ignoreCase = true) || typeRaw.equals("FOLLOW_REQUEST", ignoreCase = true)) {
                    "LEADERBOARD"
                } else null

            val event = FriendNotificationBus.emitFromPushPayload(
                id = id,
                actorName = actorName,
                actorUsername = actorUsername,
                actorUserId = actorUserId,
                typeRaw = typeRaw,
                sportType = sportType,
                title = title,
                body = body
            )

            val foreground = isAppInForeground(context)
            if (!foreground && isFriendActivity) {
                persistPendingNotification(context, event)
            }
            val restConfig = storage.nutrition.getRestModeConfig()
            val suppressForRestMode = restConfig.isActiveOn() &&
                restConfig.muteReminders &&
                typeRaw.equals("WORKOUT", ignoreCase = true)
            // In foreground, FriendNotificationBus already shows the live in-app banner;
            // only raise a system tray notification when backgrounded (and not muted by Rest Mode).
            if (!foreground && !suppressForRestMode) {
                showSystemNotification(
                    context = context,
                    title = title ?: event.actorName,
                    body = body ?: event.messageTr,
                    eventId = event.id,
                    openTab = openTab
                )
            }
        }

        private fun showSystemNotification(
            context: Context,
            title: String,
            body: String,
            eventId: String,
            openTab: String?
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            ensurePushChannel(manager)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_PUSH_NOTIFICATION_ID, eventId)
                if (openTab != null) {
                    putExtra("open_tab", openTab)
                }
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                eventId.hashCode(),
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val largeIcon = runCatching {
                BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
            }.getOrNull()

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(SharedR.drawable.ic_notification)
                .apply { if (largeIcon != null) setLargeIcon(largeIcon) }
                .setColor(0xFF10B981.toInt())
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .build()

            manager.notify(eventId.hashCode(), notification)
        }

        fun ensurePushChannel(manager: NotificationManager) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "HealthTrack Friend Activity",
                    NotificationManager.IMPORTANCE_HIGH
                )
                manager.createNotificationChannel(channel)
            }
        }

        fun saveFcmToken(context: Context, token: String) {
            val cleaned = token.trim().takeIf { it.isNotBlank() } ?: return
            context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
                .edit()
                .putString(TokenStorage.KEY_FCM_TOKEN, cleaned)
                .apply()
            PushTokenBus.onNewToken(cleaned)
        }

        fun persistPendingNotification(
            context: Context,
            event: com.yusufteker.healthtrack.core.model.FriendNotificationEvent
        ) {
            val prefs = context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
            val current = FriendNotificationJsonCodec.decodeList(
                prefs.getString(TokenStorage.KEY_PENDING_FRIEND_NOTIFS, null)
            ).toMutableList()
            if (current.none { it.id == event.id }) {
                current.add(event)
                prefs.edit()
                    .putString(TokenStorage.KEY_PENDING_FRIEND_NOTIFS, FriendNotificationJsonCodec.encodeList(current))
                    .apply()
            }
        }

        private fun isAppInForeground(context: Context): Boolean {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
            val pid = android.os.Process.myPid()
            return am.runningAppProcesses?.any {
                it.pid == pid && it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
            } == true
        }
    }
}

