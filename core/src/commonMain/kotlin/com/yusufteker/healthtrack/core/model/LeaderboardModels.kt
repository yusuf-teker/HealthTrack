package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import kotlinx.serialization.Serializable

@Serializable
enum class LeaderboardPeriod(val id: String, val titleTr: String, val titleEn: String) {
    DAILY("DAILY", "Bugün", "Today"),
    WEEKLY("WEEKLY", "Bu Hafta", "This Week");

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)
}

@Serializable
enum class LeaderboardScope(val id: String, val titleTr: String, val titleEn: String) {
    GLOBAL("GLOBAL", "Genel", "Global"),
    FRIENDS("FRIENDS", "Arkadaşlar", "Friends");

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)
}

@Serializable
enum class LeaderboardCategory(val id: String, val titleTr: String, val titleEn: String) {
    CALORIES_BURNED("CALORIES_BURNED", "Spor", "Workout"),
    HEALTHY_EATING("HEALTHY_EATING", "Beslenme", "Nutrition"),
    DISCIPLINE_XP("DISCIPLINE_XP", "Disiplin", "Discipline");

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedDescription(language: AppLanguage = LocalizationManager.currentLanguage): String =
        when (this) {
            CALORIES_BURNED -> trEn(
                "Antrenman ve aktivitelerde yakılan aktif kalori (kcal) sıralaması",
                "Ranked by active calories (kcal) burned in workouts",
                language
            )
            HEALTHY_EATING -> trEn(
                "Öğünlerin besin kalitesi ve makro dengesine göre sağlık puanı",
                "Ranked by meal nutrition quality & macro balance score",
                language
            )
            DISCIPLINE_XP -> trEn(
                "Düzenli kayıt girme, günlük hedef tutturma ve seri (XP) puanı",
                "Ranked by daily logging consistency, goal completion & streak XP",
                language
            )
        }
}

@Serializable
data class LeaderboardEntryDto(
    val rank: Int,
    val userId: Int,
    val name: String,
    val username: String,
    val avatarId: String = "avatar_1",
    val profileImageUrl: String? = null,
    val isPremium: Boolean = false,
    val isCurrentUser: Boolean = false,
    val isFollowedByMe: Boolean = false,
    val followRequestStatus: String? = null,
    val score: Int = 0,
    val primaryValueLabel: String = "",
    val secondaryLabel: String = "",
    val streakDays: Int = 0,
    val caloriesBurned: Int = 0,
    val workoutMinutes: Int = 0,
    val healthyEatingScore: Int = 0,
    val activeDays: Int = 0
)

@Serializable
data class LeaderboardResponseDto(
    val period: String,
    val scope: String,
    val category: String,
    val startDate: String,
    val endDate: String,
    val totalParticipants: Int,
    val friendsCount: Int,
    val entries: List<LeaderboardEntryDto> = emptyList(),
    val myEntry: LeaderboardEntryDto? = null
)

@Serializable
data class FriendUserDto(
    val id: Int,
    val name: String,
    val username: String = "",
    val avatarId: String = "avatar_1",
    val profileImageUrl: String? = null,
    val isFollowedByMe: Boolean = false,
    val followRequestStatus: String? = null,
    val isPremium: Boolean = false
)

@Serializable
data class SearchUsersResponseDto(
    val users: List<FriendUserDto> = emptyList()
)

@Serializable
data class FollowRequestItemDto(
    val id: Int,
    val requesterId: Int,
    val requesterName: String,
    val requesterUsername: String = "",
    val requesterAvatarId: String = "avatar_1",
    val status: String = "PENDING",
    val requesterProfileImageUrl: String? = null
)

@Serializable
data class UserProfileDetailDto(
    val id: Int,
    val name: String,
    val username: String = "",
    val email: String = "",
    val avatarId: String = "avatar_1",
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val postsCount: Int = 0,
    val profileImageUrl: String? = null,
    val isPremium: Boolean = false,
    val premiumUntil: String? = null
)

@Serializable
data class ProfileImageUploadResponseDto(
    val profileImageUrl: String = ""
)

fun LeaderboardEntryDto.toFriendUserDto(): FriendUserDto = FriendUserDto(
    id = userId,
    name = name,
    username = username,
    avatarId = avatarId,
    profileImageUrl = profileImageUrl,
    isFollowedByMe = isFollowedByMe,
    followRequestStatus = followRequestStatus,
    isPremium = isPremium
)

@Serializable
data class FriendWorkoutActivityDto(
    val id: String,
    val date: String,
    val rawText: String,
    val sportType: String,
    val caloriesBurned: Int = 0,
    val durationMinutes: Int = 0
)

@Serializable
data class FriendWeightPointDto(
    val date: String,
    val weightKg: Double
)

@Serializable
data class FriendWeightSummaryDto(
    val latestWeightKg: Double? = null,
    val latestWeightDate: String? = null,
    val targetWeightKg: Double? = null,
    val changeLast30DaysKg: Double? = null,
    val recentWeights: List<FriendWeightPointDto> = emptyList()
)

@Serializable
data class FriendHealthProfileDto(
    val userId: Int,
    val isFriend: Boolean = false,
    val isFollowedByMe: Boolean = false,
    val followRequestStatus: String? = null,
    val weightSummary: FriendWeightSummaryDto? = null,
    val weeklyWorkoutCount: Int = 0,
    val weeklyCaloriesBurned: Int = 0,
    val weeklyDurationMinutes: Int = 0,
    val streakDays: Int = 0,
    val recentActivities: List<FriendWorkoutActivityDto> = emptyList()
)

