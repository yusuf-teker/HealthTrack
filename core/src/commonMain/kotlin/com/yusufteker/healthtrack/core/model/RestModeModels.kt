package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.utils.calculateDaysBetween
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import kotlinx.serialization.Serializable

@Serializable
enum class RestModeReason(
    val id: String,
    val emoji: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String
) {
    VACATION(
        id = "VACATION",
        emoji = "🏖️",
        titleTr = "Tatil / Seyahat",
        titleEn = "Vacation / Travel",
        subtitleTr = "Serin korunur, tatilin tadını çıkar",
        subtitleEn = "Streak protected while you enjoy your trip"
    ),
    SICK_RECOVERY(
        id = "SICK_RECOVERY",
        emoji = "🤒",
        titleTr = "Hasta / Toparlanma",
        titleEn = "Sick / Recovery",
        subtitleTr = "İyileşene kadar bildirimler ve baskı durur",
        subtitleEn = "Pause reminders and pressure while recovering"
    ),
    MENTAL_BREAK(
        id = "MENTAL_BREAK",
        emoji = "🧘",
        titleTr = "Esnek Mola",
        titleEn = "Flexible Break",
        subtitleTr = "Kısa bir zihinsel mola, kaldığın yerden devam",
        subtitleEn = "Take a short breather and resume anytime"
    );

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    companion object {
        fun fromId(raw: String?): RestModeReason {
            return entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: VACATION
        }
    }
}

@Serializable
data class RestModeConfig(
    val isEnabled: Boolean = false,
    val reason: RestModeReason = RestModeReason.VACATION,
    val startDateIso: String = "",
    val endDateIso: String? = null,
    val muteReminders: Boolean = true,
    val historicalProtectedDates: Set<String> = emptySet()
) {
    fun isActiveOn(dateIso: String = getTodayIso()): Boolean {
        if (!isEnabled || startDateIso.isBlank()) return false
        if (dateIso < startDateIso) return false
        val end = endDateIso?.takeIf { it.isNotBlank() }
        return end == null || dateIso <= end
    }

    fun remainingDays(todayIso: String = getTodayIso()): Int? {
        if (!isActiveOn(todayIso)) return null
        val end = endDateIso?.takeIf { it.isNotBlank() } ?: return null
        return (calculateDaysBetween(todayIso, end) + 1).coerceAtLeast(1)
    }

    fun allProtectedDatesUpTo(todayIso: String = getTodayIso()): Set<String> {
        if (!isEnabled || startDateIso.isBlank()) return historicalProtectedDates
        val effectiveEnd = when {
            endDateIso.isNullOrBlank() -> todayIso
            endDateIso < todayIso -> endDateIso
            else -> todayIso
        }
        if (effectiveEnd < startDateIso) return historicalProtectedDates
        val span = calculateDaysBetween(startDateIso, effectiveEnd).coerceIn(0, 60)
        val activeRange = (0..span).map { offset -> shiftDateIso(startDateIso, offset) }
        return historicalProtectedDates + activeRange
    }

    fun localizedStatusSummary(
        todayIso: String = getTodayIso(),
        language: AppLanguage = LocalizationManager.currentLanguage
    ): String {
        if (!isActiveOn(todayIso)) {
            return trEn("Kapalı", "Off", language)
        }
        val remaining = remainingDays(todayIso)
        return if (remaining != null) {
            trEn(
                "${reason.emoji} ${reason.localizedTitle(language)} · $remaining gün kaldı",
                "${reason.emoji} ${reason.localizedTitle(language)} · ${remaining}d left",
                language
            )
        } else {
            trEn(
                "${reason.emoji} ${reason.localizedTitle(language)} · Süresiz",
                "${reason.emoji} ${reason.localizedTitle(language)} · Open-ended",
                language
            )
        }
    }
}
