package com.yusufteker.healthtrack.core.network

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.preferences.DeviceSyncPreferences
import com.yusufteker.healthtrack.core.preferences.NutritionPreferences
import com.yusufteker.healthtrack.core.preferences.PopupPreferences
import com.yusufteker.healthtrack.core.preferences.ReminderPreferences
import com.yusufteker.healthtrack.core.preferences.SocialPreferences
import com.yusufteker.healthtrack.core.preferences.UserProfilePreferences
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Manages authentication tokens, active user session state (authenticated or guest),
 * subscription entitlement, push (FCM) token, and cloud sync cursor.
 *
 * Non-auth domain preferences live in dedicated stores under `core.preferences`:
 * - [profile] ([UserProfilePreferences]): weight, target weight, height, age, gender, fitness goal, WhatsApp report, Gemini key
 * - [reminders] ([ReminderPreferences]): reminder schedules & anti-spam throttling
 * - [popups] ([PopupPreferences]): onboarding, coachmarks, recap/widget popups, dismissed banners
 * - [deviceSync] ([DeviceSyncPreferences]): Health Connect / Apple Health / Huawei sync & sleep cache
 * - [nutrition] ([NutritionPreferences]): ingredient preferences, meal planner quota, rest mode
 * - [social] ([SocialPreferences]): friends count, push queue, baselines, muted friends, challenge nudges
 */
class TokenStorage(
    private val settings: Settings = Settings(),
    val profile: UserProfilePreferences = UserProfilePreferences(settings),
    val reminders: ReminderPreferences = ReminderPreferences(settings),
    val popups: PopupPreferences = PopupPreferences(settings),
    val deviceSync: DeviceSyncPreferences = DeviceSyncPreferences(settings),
    val nutrition: NutritionPreferences = NutritionPreferences(settings),
    val social: SocialPreferences = SocialPreferences(settings)
) {

    private val _sessionFlow = MutableStateFlow(loadSession())
    val sessionFlow: StateFlow<UserSession> = _sessionFlow.asStateFlow()

    private val _isPremiumFlow = MutableStateFlow(isPremium())
    val isPremiumFlow: StateFlow<Boolean> = _isPremiumFlow.asStateFlow()

    private val _premiumUntilFlow = MutableStateFlow(getPremiumUntil())
    val premiumUntilFlow: StateFlow<String?> = _premiumUntilFlow.asStateFlow()

    // ── Auth & Session Identity ──────────────────────────────────────────

    fun getAccessToken(): String? = settings.getStringOrNull(KEY_ACCESS_TOKEN)
    fun getRefreshToken(): String? = settings.getStringOrNull(KEY_REFRESH_TOKEN)
    fun getUserId(): Int = settings.getInt(KEY_USER_ID, 0)
    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank() && getUserId() > 0
    fun isGuest(): Boolean = settings.getBoolean(KEY_IS_GUEST, false) && getUserId() == UserSession.GUEST_USER_ID
    fun isAuthenticated(): Boolean = isLoggedIn() && !isGuest()
    fun hasActiveSession(): Boolean = isLoggedIn() || isGuest()
    fun getUsername(): String = settings.getString(KEY_USERNAME, "")
    fun getName(): String = settings.getString(KEY_NAME, "")
    fun getAvatarId(): String? = settings.getStringOrNull(KEY_AVATAR_ID)
    fun getProfileImageUrl(): String? =
        settings.getStringOrNull(KEY_PROFILE_IMAGE_URL)?.takeIf { it.isNotBlank() }

    fun setProfileImageUrl(url: String?) {
        val clean = url?.trim()?.takeIf { it.isNotBlank() }
        if (clean != null) {
            settings.putString(KEY_PROFILE_IMAGE_URL, clean)
        } else {
            settings.remove(KEY_PROFILE_IMAGE_URL)
        }
        _sessionFlow.value = _sessionFlow.value.copy(profileImageUrl = clean)
    }

    // ── Subscription Entitlement ─────────────────────────────────────────

    @OptIn(ExperimentalTime::class)
    fun isPremium(): Boolean {
        if (!settings.getBoolean(KEY_IS_PREMIUM, false)) return false
        val untilRaw = getPremiumUntil() ?: return true
        val parsed = runCatching { Instant.parse(untilRaw) }.getOrNull() ?: return true
        return parsed.toEpochMilliseconds() > currentTimeMillis()
    }

    fun getPremiumUntil(): String? = settings.getStringOrNull(KEY_PREMIUM_UNTIL)

    fun setPremium(isPremium: Boolean, premiumUntil: String? = null) {
        settings.putBoolean(KEY_IS_PREMIUM, isPremium)
        if (!premiumUntil.isNullOrBlank()) {
            settings.putString(KEY_PREMIUM_UNTIL, premiumUntil)
        } else {
            settings.remove(KEY_PREMIUM_UNTIL)
        }
        _isPremiumFlow.value = isPremium
        _premiumUntilFlow.value = premiumUntil?.takeIf { it.isNotBlank() }
    }

    // ── Cloud Sync Cursor & Push Token ───────────────────────────────────

    fun getLastSyncTimestamp(): Long = settings.getLong(KEY_LAST_SYNC_TS, 0L)
    fun setLastSyncTimestamp(ts: Long) {
        settings.putLong(KEY_LAST_SYNC_TS, ts)
    }

    fun getFcmToken(): String? = settings.getStringOrNull(KEY_FCM_TOKEN)?.takeIf { it.isNotBlank() }
    fun setFcmToken(token: String?) {
        val clean = token?.trim()?.takeIf { it.isNotBlank() }
        if (clean != null) {
            settings.putString(KEY_FCM_TOKEN, clean)
        } else {
            settings.remove(KEY_FCM_TOKEN)
        }
    }

    // ── Session Transitions (Tokens, Guest, Login, Logout) ───────────────

    fun saveTokens(accessToken: String, refreshToken: String) {
        settings.putString(KEY_ACCESS_TOKEN, accessToken)
        settings.putString(KEY_REFRESH_TOKEN, refreshToken)
        _sessionFlow.value = _sessionFlow.value.copy(
            accessToken = accessToken,
            refreshToken = refreshToken,
            isLoggedIn = true
        )
    }

    fun startGuestSession(guestName: String = "Misafir") {
        val prevUserId = getUserId()
        if (prevUserId != UserSession.GUEST_USER_ID) {
            clearUserScopedPreferences()
        }

        settings.remove(KEY_ACCESS_TOKEN)
        settings.remove(KEY_REFRESH_TOKEN)
        settings.remove(KEY_IS_PREMIUM)
        settings.remove(KEY_PREMIUM_UNTIL)
        settings.putInt(KEY_USER_ID, UserSession.GUEST_USER_ID)
        settings.putBoolean(KEY_IS_GUEST, true)
        settings.putString(KEY_NAME, guestName)
        settings.putString(KEY_USERNAME, "guest")

        _isPremiumFlow.value = false
        _premiumUntilFlow.value = null
        social.resetInMemoryState()
        deviceSync.reloadForUser(UserSession.GUEST_USER_ID)
        nutrition.reloadForUser(UserSession.GUEST_USER_ID)

        _sessionFlow.value = UserSession(
            userId = UserSession.GUEST_USER_ID,
            name = guestName,
            username = "guest",
            accessToken = "",
            refreshToken = "",
            avatarId = settings.getStringOrNull(KEY_AVATAR_ID),
            profileImageUrl = null,
            isPremium = false,
            isLoggedIn = false,
            isGuest = true
        )
    }

    fun saveSession(
        userId: Int,
        name: String,
        username: String,
        accessToken: String,
        refreshToken: String,
        avatarId: String? = null,
        profileImageUrl: String? = null,
        isPremium: Boolean = false,
        preserveGuestPreferences: Boolean = false
    ) {
        val prevUserId = getUserId()
        val upgradingFromGuest = prevUserId == UserSession.GUEST_USER_ID && preserveGuestPreferences
        if (prevUserId != userId && !upgradingFromGuest) {
            clearUserScopedPreferences()
        } else if (upgradingFromGuest) {
            // Preserve local guest profile & device settings, migrate nutrition preferences & reset sync cursor
            nutrition.migrateFromGuest(targetUserId = userId)
            settings.remove(KEY_LAST_SYNC_TS)
        }

        settings.remove(KEY_IS_GUEST)
        settings.putInt(KEY_USER_ID, userId)
        settings.putString(KEY_NAME, name)
        settings.putString(KEY_USERNAME, username)
        settings.putString(KEY_ACCESS_TOKEN, accessToken)
        settings.putString(KEY_REFRESH_TOKEN, refreshToken)
        settings.putBoolean(KEY_IS_PREMIUM, isPremium)
        if (avatarId != null) {
            settings.putString(KEY_AVATAR_ID, avatarId)
        } else {
            settings.remove(KEY_AVATAR_ID)
        }
        if (!profileImageUrl.isNullOrBlank()) {
            settings.putString(KEY_PROFILE_IMAGE_URL, profileImageUrl)
        } else {
            settings.remove(KEY_PROFILE_IMAGE_URL)
        }

        _isPremiumFlow.value = isPremium
        _sessionFlow.value = UserSession(
            userId = userId,
            name = name,
            username = username,
            accessToken = accessToken,
            refreshToken = refreshToken,
            avatarId = avatarId,
            profileImageUrl = profileImageUrl?.takeIf { it.isNotBlank() },
            isPremium = isPremium,
            isLoggedIn = true,
            isGuest = false
        )
        social.reloadForUser(userId)
        deviceSync.reloadForUser(userId)
        nutrition.reloadForUser(userId)
    }

    fun clearSession() {
        settings.remove(KEY_USER_ID)
        settings.remove(KEY_IS_GUEST)
        settings.remove(KEY_NAME)
        settings.remove(KEY_USERNAME)
        settings.remove(KEY_ACCESS_TOKEN)
        settings.remove(KEY_REFRESH_TOKEN)
        settings.remove(KEY_IS_PREMIUM)
        settings.remove(KEY_PREMIUM_UNTIL)

        clearUserScopedPreferences()

        _isPremiumFlow.value = false
        _premiumUntilFlow.value = null
        social.resetInMemoryState()
        deviceSync.resetInMemoryState()
        nutrition.resetInMemoryState()

        _sessionFlow.value = UserSession(
            userId = 0,
            name = "",
            username = "",
            accessToken = "",
            refreshToken = "",
            isLoggedIn = false,
            isGuest = false
        )
    }

    private fun clearUserScopedPreferences() {
        settings.remove(KEY_AVATAR_ID)
        settings.remove(KEY_PROFILE_IMAGE_URL)
        settings.remove(KEY_LAST_SYNC_TS)
        profile.clearUserScopedData()
        reminders.clearUserScopedData()
        popups.clearUserScopedData()
        deviceSync.clearUserScopedData()
    }

    private fun loadSession(): UserSession {
        val token = getAccessToken()
        val userId = getUserId()
        return when {
            !token.isNullOrBlank() && userId > 0 -> UserSession(
                userId = userId,
                name = getName(),
                username = getUsername(),
                accessToken = token,
                refreshToken = getRefreshToken() ?: "",
                avatarId = settings.getStringOrNull(KEY_AVATAR_ID),
                profileImageUrl = getProfileImageUrl(),
                isPremium = isPremium(),
                isLoggedIn = true,
                isGuest = false
            )
            settings.getBoolean(KEY_IS_GUEST, false) && userId == UserSession.GUEST_USER_ID -> UserSession(
                userId = UserSession.GUEST_USER_ID,
                name = getName().ifBlank { "Misafir" },
                username = "guest",
                accessToken = "",
                refreshToken = "",
                avatarId = settings.getStringOrNull(KEY_AVATAR_ID),
                profileImageUrl = null,
                isPremium = false,
                isLoggedIn = false,
                isGuest = true
            )
            else -> UserSession(
                userId = 0,
                name = "",
                username = "",
                accessToken = "",
                refreshToken = "",
                isLoggedIn = false,
                isGuest = false
            )
        }
    }

    companion object {
        private const val KEY_ACCESS_TOKEN = "ht_access_token"
        private const val KEY_REFRESH_TOKEN = "ht_refresh_token"
        private const val KEY_USER_ID = "ht_user_id"
        private const val KEY_IS_GUEST = "ht_is_guest"
        private const val KEY_NAME = "ht_name"
        private const val KEY_USERNAME = "ht_username"
        private const val KEY_AVATAR_ID = "ht_avatar_id"
        private const val KEY_PROFILE_IMAGE_URL = "ht_profile_image_url"
        private const val KEY_LAST_SYNC_TS = "ht_last_sync_timestamp"
        private const val KEY_IS_PREMIUM = "ht_is_premium"
        private const val KEY_PREMIUM_UNTIL = "ht_premium_until"

        const val KEY_FCM_TOKEN = "ht_fcm_token"

        // Cross-platform storage key aliases (used by Android FCM / iOS PushBridge)
        const val KEY_PENDING_FRIEND_NOTIFS = SocialPreferences.KEY_PENDING_FRIEND_NOTIFS
        const val KEY_HAS_UNREAD_NOTIF_BADGE = SocialPreferences.KEY_HAS_UNREAD_NOTIF_BADGE
        const val KEY_HAS_CONNECTED_DEVICE = DeviceSyncPreferences.KEY_HAS_CONNECTED_DEVICE
        const val KEY_SOCIAL_FRIENDS_COUNT_PREFIX = SocialPreferences.KEY_SOCIAL_FRIENDS_COUNT_PREFIX
    }
}
