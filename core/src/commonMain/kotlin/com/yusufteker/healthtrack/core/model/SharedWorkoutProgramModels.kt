package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val sharedProgramJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

@Serializable
enum class SharedProgramStatus(
    val id: String,
    val labelTr: String,
    val labelEn: String
) {
    PENDING("PENDING", "Yeni", "New"),
    ACCEPTED("ACCEPTED", "Başlatıldı", "Started"),
    SAVED("SAVED", "Kaydedildi", "Saved"),
    DECLINED("DECLINED", "Reddedildi", "Declined");

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)

    companion object {
        fun fromId(raw: String?): SharedProgramStatus =
            entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: PENDING
    }
}

@Serializable
data class ShareWorkoutProgramRequestDto(
    val recipientUserIds: List<Int>,
    val programName: String,
    val note: String? = null,
    val daysPerWeek: Int = 4,
    val exerciseCount: Int = 0,
    val environment: String = "GYM",
    val splitType: String = "CUSTOM",
    val goal: String = "BUILD_MUSCLE",
    val level: String = "INTERMEDIATE",
    val duration: String = "WEEKLY",
    val programJson: String
)

@Serializable
data class RespondSharedWorkoutProgramRequestDto(
    val action: String // ACCEPT | SAVE | DECLINE
)

@Serializable
data class SharedWorkoutProgramDto(
    val id: String,
    val senderUserId: Int,
    val senderName: String,
    val senderUsername: String = "",
    val senderProfileImageUrl: String? = null,
    val recipientUserId: Int,
    val recipientName: String,
    val recipientUsername: String = "",
    val recipientProfileImageUrl: String? = null,
    val programName: String,
    val note: String? = null,
    val daysPerWeek: Int = 4,
    val exerciseCount: Int = 0,
    val environment: String = "GYM",
    val splitType: String = "CUSTOM",
    val goal: String = "BUILD_MUSCLE",
    val level: String = "INTERMEDIATE",
    val duration: String = "WEEKLY",
    val programJson: String,
    val status: String = "PENDING",
    val createdAt: Long = 0L,
    val respondedAt: Long? = null
) {
    val parsedStatus: SharedProgramStatus
        get() = SharedProgramStatus.fromId(status)

    val parsedEnvironment: TrainingEnvironment
        get() = TrainingEnvironment.entries.firstOrNull {
            it.name.equals(environment, ignoreCase = true) || it.id.equals(environment, ignoreCase = true)
        } ?: TrainingEnvironment.GYM

    fun decodeProgram(): WorkoutProgram? =
        runCatching { sharedProgramJson.decodeFromString<WorkoutProgram>(programJson) }.getOrNull()

    /**
     * Converts the shared program payload into a clean, ready-to-save [WorkoutProgram] owned by [recipientUserId].
     * Strips the sender's personal completion dates so the recipient starts fresh.
     */
    fun prepareForRecipient(
        recipientUserId: Int,
        newProgramId: String,
        asSavedTemplate: Boolean,
        nowMs: Long
    ): WorkoutProgram? {
        val decoded = decodeProgram() ?: return null
        val cleanWeeks = decoded.weeks.map { week ->
            week.copy(
                days = week.days.map { day ->
                    day.copy(loggedDatesIso = emptySet())
                }
            )
        }
        return decoded.copy(
            id = newProgramId,
            userId = recipientUserId,
            name = programName.ifBlank { decoded.name },
            weeks = cleanWeeks,
            activeWeekNumber = 1,
            isSavedTemplate = asSavedTemplate,
            createdAt = nowMs,
            updatedAt = nowMs
        )
    }
}

@Serializable
data class SharedWorkoutProgramsOverviewDto(
    val incoming: List<SharedWorkoutProgramDto> = emptyList(),
    val sent: List<SharedWorkoutProgramDto> = emptyList(),
    val pendingCount: Int = 0
)

@Serializable
data class ShareWorkoutProgramResponseDto(
    val sharedCount: Int = 0,
    val shares: List<SharedWorkoutProgramDto> = emptyList()
)

fun WorkoutProgram.toShareRequest(
    recipientUserIds: List<Int>,
    note: String? = null
): ShareWorkoutProgramRequestDto {
    val cleanWeeks = weeks.map { week ->
        week.copy(days = week.days.map { day -> day.copy(loggedDatesIso = emptySet()) })
    }
    val sanitized = copy(
        weeks = cleanWeeks,
        activeWeekNumber = 1,
        isSavedTemplate = false
    )
    val firstWeek = cleanWeeks.firstOrNull()
    val activeDaysCount = firstWeek?.days?.count { !it.isRestDay }?.takeIf { it > 0 } ?: daysPerWeek
    val totalExercises = firstWeek?.days?.sumOf { it.exercises.size } ?: 0
    return ShareWorkoutProgramRequestDto(
        recipientUserIds = recipientUserIds.distinct(),
        programName = name.trim().take(120).ifBlank { "Haftalık Antrenman Programı" },
        note = note?.trim()?.takeIf { it.isNotBlank() }?.take(250),
        daysPerWeek = activeDaysCount.coerceIn(1, 7),
        exerciseCount = totalExercises,
        environment = inventory.environment.name,
        splitType = splitType.name,
        goal = goal.name,
        level = level.name,
        duration = duration.name,
        programJson = sharedProgramJson.encodeToString(sanitized)
    )
}
