package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import kotlinx.serialization.Serializable

@Serializable
enum class ChallengeMode(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String
) {
    COOP(
        id = "COOP",
        titleTr = "Ortak Hedef",
        titleEn = "Co-op Goal",
        subtitleTr = "Birlikte hedefe koş, ödülü paylaş",
        subtitleEn = "Hit a shared target & unlock the reward together"
    ),
    COMPETITIVE(
        id = "COMPETITIVE",
        titleTr = "Düello / Yarışma",
        titleEn = "Duel / Versus",
        subtitleTr = "Haftalık puan topla, şampiyon ol",
        subtitleEn = "Earn weekly round points & crown a winner"
    );

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    companion object {
        fun fromWire(raw: String?): ChallengeMode {
            return entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: COMPETITIVE
        }
    }
}

@Serializable
enum class CoopGoalType(
    val id: String,
    val emoji: String,
    val titleTr: String,
    val titleEn: String,
    val unitTr: String,
    val unitEn: String,
    val presets: List<Int>
) {
    CALORIES_BURNED(
        id = "CALORIES_BURNED",
        emoji = "🔥",
        titleTr = "Toplam Kalori",
        titleEn = "Total Burned",
        unitTr = "kcal",
        unitEn = "kcal",
        presets = listOf(10_000, 25_000, 50_000, 100_000)
    ),
    WORKOUT_MINUTES(
        id = "WORKOUT_MINUTES",
        emoji = "⏱️",
        titleTr = "Toplam Süre",
        titleEn = "Total Minutes",
        unitTr = "dk",
        unitEn = "min",
        presets = listOf(300, 600, 1_000, 2_000)
    ),
    WORKOUT_DAYS(
        id = "WORKOUT_DAYS",
        emoji = "🏋️",
        titleTr = "Ortak Gün",
        titleEn = "Team Days",
        unitTr = "gün",
        unitEn = "days",
        presets = listOf(14, 30, 60, 100)
    );

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedUnit(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(unitTr, unitEn, language)

    companion object {
        fun fromWire(raw: String?): CoopGoalType {
            return entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: CALORIES_BURNED
        }
    }
}

enum class ChallengeRewardPreset(
    val emoji: String,
    val labelTr: String,
    val labelEn: String,
    val sampleTr: String,
    val sampleEn: String
) {
    VACATION("✈️", "Tatil", "Trip", "Hafta sonu kaçamağı / tatil", "Weekend getaway trip"),
    FEAST("🍽️", "Ziyafet", "Feast", "Ödül akşam yemeği ziyafeti", "Celebration dinner feast"),
    COFFEE("☕", "Kahve & Tatlı", "Coffee & Treat", "Kahve ve tatlı ısmarlaması", "Coffee & dessert treat"),
    SHOPPING("🛍️", "Alışveriş", "Shopping", "Spor ekipmanı / hediye alışverişi", "Gear or gift shopping"),
    EVENT("🎬", "Etkinlik", "Event", "Konser / sinema gecesi", "Concert or movie night");

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)

    fun localizedSample(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(sampleTr, sampleEn, language)
}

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
    val targetDaysPerWeek: Int = 3,
    val minWorkoutMinutes: Int = 20,
    val calorieTolerancePercent: Int = 5,
    val durationWeeks: Int = 1,
    val inviteeUserIds: List<Int>,
    val note: String? = null,
    val mode: String = "COMPETITIVE",
    val coopGoalType: String? = null,
    val coopTargetValue: Int = 0,
    val rewardTitle: String? = null,
    val rewardEmoji: String? = null,
    val penaltyTitle: String? = null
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
    val targetValue: Int,
    val hasWorkout: Boolean = false,
    val hasPhoto: Boolean = false,
    val photoUrl: String? = null
)

@Serializable
data class UploadChallengePhotoRequestDto(
    val date: String,
    val imageBase64: String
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
    val currentRoundDays: List<ChallengeDayProgressDto> = emptyList(),
    val coopContributionValue: Int = 0,
    val coopContributionPercent: Int = 0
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
    val targetDaysPerWeek: Int = 3,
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
    val nudgeCooldownRemainingSeconds: Long = 0L,
    val mode: String = "COMPETITIVE",
    val coopGoalType: String? = null,
    val coopTargetValue: Int = 0,
    val coopCurrentValue: Int = 0,
    val coopProgressPercent: Int = 0,
    val coopSucceeded: Boolean = false,
    val daysRemainingTotal: Int = 0,
    val rewardTitle: String? = null,
    val rewardEmoji: String? = null,
    val penaltyTitle: String? = null,
    val rewardClaimedAt: Long? = null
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
        return trEnFmt("{0}sn", "{0}s", secs, lang = language)
    }
    val totalMinutes = ((remainingMs + 59_999L) / 60_000L).coerceAtLeast(1L)
    val hours = totalMinutes / 60L
    val mins = totalMinutes % 60L
    return when {
        hours > 0L && mins > 0L -> trEnFmt("{0}s {1}dk", "{0}h {1}m", hours, mins, lang = language)
        hours > 0L -> trEnFmt("{0}s", "{0}h", hours, lang = language)
        else -> trEnFmt("{0}dk", "{0}m", mins, lang = language)
    }
}

val ChallengeDto.typeEnum: ChallengeType
    get() = ChallengeType.fromWire(type)

val ChallengeDto.modeEnum: ChallengeMode
    get() = ChallengeMode.fromWire(mode)

val ChallengeDto.isCoop: Boolean
    get() = modeEnum == ChallengeMode.COOP

val ChallengeDto.coopGoalTypeEnum: CoopGoalType
    get() = CoopGoalType.fromWire(coopGoalType)

val ChallengeDto.coopRemainingValue: Int
    get() = (coopTargetValue - coopCurrentValue).coerceAtLeast(0)

fun formatChallengeNumber(value: Int): String {
    val raw = value.coerceAtLeast(0).toString()
    if (raw.length <= 3) return raw
    return raw.reversed().chunked(3).joinToString(".").reversed()
}

fun ChallengeDto.localizedRewardDisplay(
    language: AppLanguage = LocalizationManager.currentLanguage
): String? {
    val cleanTitle = rewardTitle?.trim()?.takeIf { it.isNotBlank() } ?: return null
    val emoji = rewardEmoji?.trim()?.takeIf { it.isNotBlank() } ?: "🏆"
    return "$emoji $cleanTitle"
}

fun ChallengeDto.localizedCoopRuleSummary(
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    val g = coopGoalTypeEnum
    val formatted = formatChallengeNumber(coopTargetValue)
    return trEnFmt("Ortak Hedef: {0} {1} • {2}", "Team Goal: {0} {1} • {2}", formatted, g.localizedUnit(language), localizedDurationLabel(language), lang = language)
}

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

val ChallengeDto.hasCustomTitle: Boolean
    get() {
        val trimmed = title.trim()
        return trimmed.isNotEmpty() &&
            !defaultTrChallengeTitleRegex.matches(trimmed) &&
            !defaultEnChallengeTitleRegex.matches(trimmed)
    }

fun ChallengeDto.localizedTitle(
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    if (hasCustomTitle) return title

    if (isCoop) {
        val g = coopGoalTypeEnum
        val formatted = formatChallengeNumber(coopTargetValue)
        return trEnFmt("Birlikte {0} {1}", "Together {0} {1}", formatted, g.localizedUnit(language), lang = language)
    }

    return when (typeEnum) {
        ChallengeType.WORKOUT_DAYS -> trEnFmt("Haftada {0} Gün Spor ({1} dk)", "{0} Days/Wk Workout ({1}m)", targetDaysPerWeek, minWorkoutMinutes, lang = language)
        ChallengeType.CALORIE_LIMIT -> trEnFmt("Haftada {0} Gün Kalori (%{1})", "{0} Days/Wk Calorie (+{1}%)", targetDaysPerWeek, calorieTolerancePercent, lang = language)
    }
}

/**
 * Primary heading text for cards/headers: uses the user's custom title when present,
 * otherwise promotes [localizedRuleSummary] (or [localizedTitle] for co-op) directly
 * so UI surfaces don't display two near-identical stacked lines.
 */
fun ChallengeDto.localizedPrimaryHeading(
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    if (isCoop) return localizedTitle(language)
    return if (hasCustomTitle) localizedTitle(language) else localizedRuleSummary(language)
}

/**
 * Optional secondary subtitle shown below [localizedPrimaryHeading]: only returned
 * when [hasCustomTitle] is true for competitive challenges (otherwise null to avoid repetition).
 */
fun ChallengeDto.localizedSecondaryRuleSubtitle(
    language: AppLanguage = LocalizationManager.currentLanguage
): String? {
    if (isCoop) return null
    return if (hasCustomTitle) localizedRuleSummary(language) else null
}

fun ChallengeDto.localizedRuleSummary(
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    if (isCoop) {
        return localizedCoopRuleSummary(language)
    }
    return when (typeEnum) {
        ChallengeType.WORKOUT_DAYS -> trEnFmt("Haftada {0} gün • Min {1} dk spor", "{0} days/wk • Min {1} min workout", targetDaysPerWeek, minWorkoutMinutes, lang = language)
        ChallengeType.CALORIE_LIMIT -> trEnFmt("Haftada {0} gün • Kalori +%{1} esneme", "{0} days/wk • +{1}% calorie leeway", targetDaysPerWeek, calorieTolerancePercent, lang = language)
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
        else -> trEnFmt("{0} Hafta", "{0} Weeks", durationWeeks, lang = language)
    }
}
