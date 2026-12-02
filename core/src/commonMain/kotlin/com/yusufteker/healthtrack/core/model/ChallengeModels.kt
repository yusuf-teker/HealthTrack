package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import kotlinx.serialization.Serializable

@Serializable
enum class ChallengeType(
    val id: String,
    val titleTr: String,
    val titleEn: String
) {
    WORKOUT_DAYS("WORKOUT_DAYS", "Spor", "Workout"),
    CALORIE_LIMIT("CALORIE_LIMIT", "Beslenme", "Nutrition");

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    companion object {
        fun fromWire(raw: String?): ChallengeType {
            return entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: WORKOUT_DAYS
        }
    }
}

@Serializable
enum class ChallengeStatus(
    val id: String,
    val titleTr: String,
    val titleEn: String
) {
    PENDING("PENDING", "Bekliyor", "Pending"),
    ACTIVE("ACTIVE", "Aktif", "Active"),
    COMPLETED("COMPLETED", "Tamamlandı", "Completed"),
    CANCELLED("CANCELLED", "İptal Edildi", "Cancelled"),
    DECLINED("DECLINED", "Reddedildi", "Declined");

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    companion object {
        fun fromWire(raw: String?): ChallengeStatus {
            return entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
        }
    }
}

@Serializable
enum class ChallengeInviteStatus(val id: String) {
    ACCEPTED("ACCEPTED"),
    PENDING("PENDING"),
    DECLINED("DECLINED"),
    LEFT("LEFT");

    companion object {
        fun fromWire(raw: String?): ChallengeInviteStatus {
            return entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
        }
    }
}

enum class ChallengeDurationPreset(
    val weeks: Int,
    val titleTr: String,
    val titleEn: String
) {
    ONE_WEEK(1, "1 Hafta", "1 Week"),
    ONE_MONTH(4, "1 Ay", "1 Month"),
    THREE_MONTHS(12, "3 Ay", "3 Months"),
    ONE_YEAR(52, "1 Yıl", "1 Year"),
    CUSTOM(0, "Özel", "Custom");

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)
}

@Serializable
data class CreateChallengeRequestDto(
    val title: String = "",
    val type: String,
    val targetDaysPerWeek: Int,
    val minWorkoutMinutes: Int = 20,
    val calorieTolerancePercent: Int = 5,
    val durationWeeks: Int = 1,
    val inviteeUserIds: List<Int>,
    val note: String? = null
)

@Serializable
data class RespondChallengeRequestDto(
    val accept: Boolean
)

@Serializable
data class ChallengeDayProgressDto(
    val date: String,
    val dayIndex: Int,
    val isQualified: Boolean,
    val isFuture: Boolean,
    val actualValue: Int,
    val targetValue: Int
)

@Serializable
data class ChallengeParticipantDto(
    val userId: Int,
    val name: String,
    val username: String = "",
    val avatarId: String = "avatar_1",
    val profileImageUrl: String? = null,
    val role: String = "INVITEE",
    val inviteStatus: String = "PENDING",
    val roundPoints: Int = 0,
    val weekStars: Int = 0,
    val totalQualifiedDays: Int = 0,
    val totalMetricValue: Int = 0,
    val currentRoundQualifiedDays: Int = 0,
    val hasMetCurrentRoundTarget: Boolean = false,
    val isCurrentUser: Boolean = false,
    val currentRoundDays: List<ChallengeDayProgressDto> = emptyList()
)

@Serializable
data class ChallengeRoundParticipantResultDto(
    val userId: Int,
    val name: String,
    val qualifiedDays: Int,
    val targetDays: Int,
    val metricValue: Int,
    val earnedPoint: Int,
    val isWeekStar: Boolean
)

@Serializable
data class ChallengeRoundDto(
    val roundNumber: Int,
    val startDate: String,
    val endDate: String,
    val status: String,
    val starUserId: Int? = null,
    val results: List<ChallengeRoundParticipantResultDto> = emptyList()
)

@Serializable
data class ChallengeDto(
    val id: String,
    val creatorId: Int,
    val title: String,
    val type: String,
    val targetDaysPerWeek: Int,
    val minWorkoutMinutes: Int = 20,
    val calorieTolerancePercent: Int = 5,
    val durationWeeks: Int = 1,
    val startDate: String? = null,
    val endDate: String? = null,
    val status: String,
    val note: String? = null,
    val winnerUserId: Int? = null,
    val isTie: Boolean = false,
    val currentRoundNumber: Int = 1,
    val daysRemainingInRound: Int = 0,
    val isGroup: Boolean = false,
    val myInviteStatus: String = "PENDING",
    val participants: List<ChallengeParticipantDto> = emptyList(),
    val createdAt: Long = 0L,
    val nextNudgeAvailableAtMs: Long? = null,
    val nudgeCooldownRemainingSeconds: Long = 0L
)

@Serializable
data class ChallengeDetailDto(
    val challenge: ChallengeDto,
    val rounds: List<ChallengeRoundDto> = emptyList()
)

@Serializable
data class ChallengeChampionDto(
    val rank: Int,
    val userId: Int,
    val name: String,
    val username: String = "",
    val avatarId: String = "avatar_1",
    val profileImageUrl: String? = null,
    val championshipsWon: Int = 0,
    val tieChampionships: Int = 0,
    val totalRoundPoints: Int = 0,
    val totalWeekStars: Int = 0,
    val totalChallengesCompleted: Int = 0,
    val isCurrentUser: Boolean = false
)

@Serializable
data class FriendChallengeH2HDto(
    val friendUserId: Int,
    val name: String,
    val username: String = "",
    val avatarId: String = "avatar_1",
    val profileImageUrl: String? = null,
    val totalChallengesTogether: Int = 0,
    val duelWins: Int = 0,
    val duelLosses: Int = 0,
    val duelTies: Int = 0,
    val myTotalRoundPoints: Int = 0,
    val friendTotalRoundPoints: Int = 0
)

@Serializable
data class ChallengesOverviewResponseDto(
    val pendingInvites: List<ChallengeDto> = emptyList(),
    val activeChallenges: List<ChallengeDto> = emptyList(),
    val completedChallenges: List<ChallengeDto> = emptyList(),
    val champions: List<ChallengeChampionDto> = emptyList(),
    val headToHead: List<FriendChallengeH2HDto> = emptyList(),
    val pendingInviteCount: Int = 0
)

@Serializable
data class ChallengeNudgeResponseDto(
    val sent: Boolean,
    val nudgedCount: Int = 0,
    val message: String = "",
    val nextNudgeAvailableAtMs: Long? = null,
    val retryAfterSeconds: Long = 0L
)

const val CHALLENGE_NUDGE_COOLDOWN_MS: Long = 6L * 60L * 60L * 1000L

fun formatNudgeCooldownRemaining(
    remainingMs: Long,
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    if (remainingMs <= 0L) return ""
    if (remainingMs < 60_000L) {
        val secs = ((remainingMs + 999L) / 1000L).coerceAtLeast(1L)
        return trEn("${secs}sn", "${secs}s", language)
    }
    val totalMinutes = ((remainingMs + 59_999L) / 60_000L).coerceAtLeast(1L)
    val hours = totalMinutes / 60L
    val mins = totalMinutes % 60L
    return when {
        hours > 0L && mins > 0L -> trEn("${hours}s ${mins}dk", "${hours}h ${mins}m", language)
        hours > 0L -> trEn("${hours}s", "${hours}h", language)
        else -> trEn("${mins}dk", "${mins}m", language)
    }
}

val ChallengeDto.typeEnum: ChallengeType
    get() = ChallengeType.fromWire(type)

val ChallengeDto.statusEnum: ChallengeStatus
    get() = ChallengeStatus.fromWire(status)

val ChallengeDto.myParticipant: ChallengeParticipantDto?
    get() = participants.firstOrNull { it.isCurrentUser }

val ChallengeDto.opponentParticipant: ChallengeParticipantDto?
    get() = participants.firstOrNull { !it.isCurrentUser && it.inviteStatus != "DECLINED" }

private val defaultTrChallengeTitleRegex =
    Regex("^Haftada \\d+ Gün (Spor|Kalori)\\b.*", RegexOption.IGNORE_CASE)
private val defaultEnChallengeTitleRegex =
    Regex("^\\d+ Days/Wk (Workout|Calorie)\\b.*", RegexOption.IGNORE_CASE)

fun ChallengeDto.localizedTitle(
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    val trimmed = title.trim()
    val isDefaultAutoTitle = trimmed.isEmpty() ||
        defaultTrChallengeTitleRegex.matches(trimmed) ||
        defaultEnChallengeTitleRegex.matches(trimmed)
    if (!isDefaultAutoTitle) return title

    return when (typeEnum) {
        ChallengeType.WORKOUT_DAYS -> trEn(
            "Haftada $targetDaysPerWeek Gün Spor ($minWorkoutMinutes dk)",
            "$targetDaysPerWeek Days/Wk Workout (${minWorkoutMinutes}m)",
            language
        )
        ChallengeType.CALORIE_LIMIT -> trEn(
            "Haftada $targetDaysPerWeek Gün Kalori (%$calorieTolerancePercent)",
            "$targetDaysPerWeek Days/Wk Calorie (+$calorieTolerancePercent%)",
            language
        )
    }
}

fun ChallengeDto.localizedRuleSummary(
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    return when (typeEnum) {
        ChallengeType.WORKOUT_DAYS -> trEn(
            "Haftada $targetDaysPerWeek gün • Min $minWorkoutMinutes dk spor",
            "$targetDaysPerWeek days/wk • Min $minWorkoutMinutes min workout",
            language
        )
        ChallengeType.CALORIE_LIMIT -> trEn(
            "Haftada $targetDaysPerWeek gün • Kalori +%$calorieTolerancePercent esneme",
            "$targetDaysPerWeek days/wk • +$calorieTolerancePercent% calorie leeway",
            language
        )
    }
}

fun ChallengeDto.localizedDurationLabel(
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    return when (durationWeeks) {
        1 -> trEn("1 Hafta", "1 Week", language)
        4 -> trEn("1 Ay (4 Hafta)", "1 Month (4 Weeks)", language)
        12 -> trEn("3 Ay (12 Hafta)", "3 Months (12 Weeks)", language)
        52 -> trEn("1 Yıl (52 Hafta)", "1 Year (52 Weeks)", language)
        else -> trEn("$durationWeeks Hafta", "$durationWeeks Weeks", language)
    }
}
