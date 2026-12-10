package com.yusufteker.healthtrack.core.utils

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

private val MONTHS_FULL: Map<AppLanguage, List<String>> = mapOf(
    AppLanguage.TR to listOf("", "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"),
    AppLanguage.EN to listOf("", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"),
    AppLanguage.DE to listOf("", "Januar", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember"),
    AppLanguage.FR to listOf("", "Janvier", "Février", "Mars", "Avril", "Mai", "Juin", "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"),
    AppLanguage.ES to listOf("", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"),
    AppLanguage.IT to listOf("", "Gennaio", "Febbraio", "Marzo", "Aprile", "Maggio", "Giugno", "Luglio", "Agosto", "Settembre", "Ottobre", "Novembre", "Dicembre"),
    AppLanguage.PT to listOf("", "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"),
    AppLanguage.RU to listOf("", "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"),
    AppLanguage.JA to listOf("", "1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"),
    AppLanguage.KO to listOf("", "1월", "2월", "3월", "4월", "5월", "6월", "7월", "8월", "9월", "10월", "11월", "12월"),
    AppLanguage.ZH to listOf("", "1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"),
    AppLanguage.NL to listOf("", "Januari", "Februari", "Maart", "April", "Mei", "Juni", "Juli", "Augustus", "September", "Oktober", "November", "December")
)

private val MONTHS_SHORT: Map<AppLanguage, List<String>> = mapOf(
    AppLanguage.TR to listOf("", "Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"),
    AppLanguage.EN to listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
    AppLanguage.DE to listOf("", "Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez"),
    AppLanguage.FR to listOf("", "Jan", "Fév", "Mar", "Avr", "Mai", "Jui", "Jul", "Aoû", "Sep", "Oct", "Nov", "Déc"),
    AppLanguage.ES to listOf("", "Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"),
    AppLanguage.IT to listOf("", "Gen", "Feb", "Mar", "Apr", "Mag", "Giu", "Lug", "Ago", "Set", "Ott", "Nov", "Dic"),
    AppLanguage.PT to listOf("", "Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"),
    AppLanguage.RU to listOf("", "Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек"),
    AppLanguage.JA to listOf("", "1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"),
    AppLanguage.KO to listOf("", "1월", "2월", "3월", "4월", "5월", "6월", "7월", "8월", "9월", "10월", "11월", "12월"),
    AppLanguage.ZH to listOf("", "1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"),
    AppLanguage.NL to listOf("", "Jan", "Feb", "Mrt", "Apr", "Mei", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dec")
)

private val WEEKDAYS_SHORT: Map<AppLanguage, List<String>> = mapOf(
    AppLanguage.TR to listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"),
    AppLanguage.EN to listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    AppLanguage.DE to listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"),
    AppLanguage.FR to listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"),
    AppLanguage.ES to listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"),
    AppLanguage.IT to listOf("Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom"),
    AppLanguage.PT to listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"),
    AppLanguage.RU to listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"),
    AppLanguage.JA to listOf("月", "火", "水", "木", "金", "土", "日"),
    AppLanguage.KO to listOf("월", "화", "수", "목", "금", "토", "일"),
    AppLanguage.ZH to listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日"),
    AppLanguage.NL to listOf("Ma", "Di", "Wo", "Do", "Vr", "Za", "Zo")
)

private fun monthsFor(language: AppLanguage): List<String> =
    MONTHS_FULL[language] ?: MONTHS_FULL.getValue(AppLanguage.EN)

private fun monthsShortFor(language: AppLanguage): List<String> =
    MONTHS_SHORT[language] ?: MONTHS_SHORT.getValue(AppLanguage.EN)

data class WeekDayItem(
    val dayName: String,
    val dayNumber: String,
    val dateString: String
)

/**
 * Returns today's ISO date (YYYY-MM-DD) in current system default timezone.
 */
fun getTodayIso(): String {
    return try {
        Clock.System.todayIn(TimeZone.currentSystemDefault()).toString()
    } catch (_: Throwable) {
        try {
            Clock.System.todayIn(TimeZone.UTC).toString()
        } catch (_: Throwable) {
            val epochDays = (currentTimeMillis() / 86_400_000L).toInt()
            LocalDate.fromEpochDays(epochDays).toString()
        }
    }
}

/**
 * Returns current timestamp in epoch milliseconds.
 */
fun currentTimeMillis(): Long {
    return Clock.System.now().toEpochMilliseconds()
}

/**
 * Returns the current hour of day (0..23) in the system default timezone.
 */
fun getCurrentLocalHour(): Int {
    return try {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
    } catch (_: Throwable) {
        12
    }
}

/**
 * Returns the current local (hour 0..23, minute 0..59) in the system default timezone.
 */
fun getCurrentLocalHourAndMinute(): Pair<Int, Int> {
    return try {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        now.hour to now.minute
    } catch (_: Throwable) {
        12 to 0
    }
}

/**
 * Shifts ISO date (YYYY-MM-DD) by [days] (can be positive or negative).
 */
fun shiftDateIso(isoDate: String, days: Int): String {
    return try {
        val parsed = LocalDate.parse(isoDate.trim())
        parsed.plus(days, DateTimeUnit.DAY).toString()
    } catch (_: Exception) {
        isoDate
    }
}

/**
 * Returns the 7 days of the week containing [centerDate], starting with Monday.
 */
fun getWeekDaysForDate(
    centerDate: String,
    language: AppLanguage = LocalizationManager.currentLanguage
): List<WeekDayItem> {
    val dayNames = WEEKDAYS_SHORT[language] ?: WEEKDAYS_SHORT.getValue(AppLanguage.EN)
    return try {
        val parsed = LocalDate.parse(centerDate.trim())
        val dayIndex = parsed.dayOfWeek.ordinal // Monday is 0, Sunday is 6
        val monday = parsed.plus(-dayIndex, DateTimeUnit.DAY)
        (0..6).map { i ->
            val d = monday.plus(i, DateTimeUnit.DAY)
            val dayNum = if (d.day < 10) "0${d.day}" else "${d.day}"
            WeekDayItem(
                dayName = dayNames[i],
                dayNumber = dayNum,
                dateString = d.toString()
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

/**
 * Formats ISO date to Month Year (e.g. "Kasım 2026" or "November 2026").
 */
fun formatMonthYearHeader(
    isoDate: String,
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    return try {
        val parsed = LocalDate.parse(isoDate.trim())
        val months = monthsFor(language)
        val monthName = months.getOrElse(parsed.month.ordinal + 1) { "" }
        "$monthName ${parsed.year}"
    } catch (_: Exception) {
        isoDate
    }
}

/**
 * Normalizes user-entered date (GG.AA.YYYY, GG-AA-YYYY, GG/AA/YYYY, or YYYY-MM-DD)
 * to standard ISO YYYY-MM-DD for database storage.
 */
fun normalizeDateToIso(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return getTodayIso()

    val dmyParts = trimmed.split('.', '-', '/')
    if (dmyParts.size == 3) {
        if (dmyParts[0].length == 4) {
            val y = dmyParts[0]
            val m = dmyParts[1].padStart(2, '0')
            val d = dmyParts[2].padStart(2, '0')
            return "$y-$m-$d"
        } else if (dmyParts[2].length == 4) {
            val d = dmyParts[0].padStart(2, '0')
            val m = dmyParts[1].padStart(2, '0')
            val y = dmyParts[2]
            return "$y-$m-$d"
        }
    }
    return trimmed
}

/**
 * Formats ISO date (YYYY-MM-DD) to localized Day Month Year format (e.g. "04 Kasım 2026" / "04 November 2026").
 */
fun formatDisplayDateTr(
    isoDate: String,
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    return try {
        val parts = isoDate.split("-").map { it.toInt() }
        val day = if (parts[2] < 10) "0${parts[2]}" else "${parts[2]}"
        val months = monthsFor(language)
        val month = months.getOrElse(parts[1]) { "" }
        val year = parts[0]
        "$day $month $year"
    } catch (_: Exception) {
        isoDate
    }
}

/**
 * Formats ISO date (YYYY-MM-DD) to numeric DD.MM.YYYY (TR) or MM/DD/YYYY (EN).
 */
fun formatShortDateTr(
    isoDate: String,
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    return try {
        val parts = isoDate.split("-").map { it.toInt() }
        val day = if (parts[2] < 10) "0${parts[2]}" else "${parts[2]}"
        val month = if (parts[1] < 10) "0${parts[1]}" else "${parts[1]}"
        val year = parts[0]
        if (language == AppLanguage.TR) "$day.$month.$year" else "$month/$day/$year"
    } catch (_: Exception) {
        isoDate
    }
}

/**
 * Formats ISO date (YYYY-MM-DD) to compact Day Month Year format (e.g. "04 Kas 2026" / "04 Nov 2026").
 */
fun formatDayMonthYear(
    isoDate: String,
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    return try {
        val parts = isoDate.split("-").map { it.toInt() }
        val day = if (parts[2] < 10) "0${parts[2]}" else "${parts[2]}"
        val monthsShort = monthsShortFor(language)
        val month = monthsShort.getOrElse(parts[1]) { "" }
        val year = parts[0]
        "$day $month $year"
    } catch (_: Exception) {
        isoDate
    }
}

/**
 * Returns the Monday and Sunday ISO dates (YYYY-MM-DD) of the week containing [referenceDateIso].
 */
fun getWeekBoundsIso(referenceDateIso: String): Pair<String, String> {
    return try {
        val parsed = LocalDate.parse(referenceDateIso.trim())
        val dayIndex = parsed.dayOfWeek.ordinal // Monday = 0, Sunday = 6
        val monday = parsed.plus(-dayIndex, DateTimeUnit.DAY)
        val sunday = monday.plus(6, DateTimeUnit.DAY)
        monday.toString() to sunday.toString()
    } catch (_: Exception) {
        referenceDateIso to referenceDateIso
    }
}

/**
 * Formats a Monday..Sunday ISO date range into a compact localized label (e.g. "02 - 08 Kas 2026" / "02 - 08 Nov 2026").
 */
fun formatWeekRangeTr(
    mondayIso: String,
    sundayIso: String,
    language: AppLanguage = LocalizationManager.currentLanguage
): String {
    return try {
        val mParts = mondayIso.split("-").map { it.toInt() }
        val sParts = sundayIso.split("-").map { it.toInt() }
        val mDay = if (mParts[2] < 10) "0${mParts[2]}" else "${mParts[2]}"
        val sDay = if (sParts[2] < 10) "0${sParts[2]}" else "${sParts[2]}"
        val monthsShort = monthsShortFor(language)
        val mMonth = monthsShort.getOrElse(mParts[1]) { "" }
        val sMonth = monthsShort.getOrElse(sParts[1]) { "" }
        val year = sParts[0]
        if (mParts[1] == sParts[1]) {
            "$mDay - $sDay $sMonth $year"
        } else {
            "$mDay $mMonth - $sDay $sMonth $year"
        }
    } catch (_: Exception) {
        "$mondayIso - $sundayIso"
    }
}

/**
 * Returns difference in days between [earlierDateIso] and [laterDateIso] (later - earlier).
 */
fun calculateDaysBetween(earlierDateIso: String, laterDateIso: String): Int {
    return try {
        val d1 = LocalDate.parse(earlierDateIso.trim())
        val d2 = LocalDate.parse(laterDateIso.trim())
        (d2.toEpochDays() - d1.toEpochDays()).toInt()
    } catch (_: Exception) {
        0
    }
}

data class CalendarDayCell(
    val dayNumber: Int,
    val dateIso: String,
    val isCurrentMonth: Boolean
)

data class CalendarMonthGrid(
    val year: Int,
    val month: Int,
    val monthTitle: String,
    val weekdayHeaders: List<String>,
    val weeks: List<List<CalendarDayCell>>
)

/**
 * Parses an ISO date (YYYY-MM-DD) into a (year, month 1..12) pair,
 * falling back to today's date (or 2026-01 as final guard) on parse failure.
 */
fun parseYearMonth(isoDate: String): Pair<Int, Int> {
    return try {
        val parsed = LocalDate.parse(isoDate.trim())
        parsed.year to (parsed.month.ordinal + 1)
    } catch (_: Exception) {
        try {
            val today = LocalDate.parse(getTodayIso())
            today.year to (today.month.ordinal + 1)
        } catch (_: Exception) {
            2026 to 1
        }
    }
}

/**
 * Shifts a (year, month 1..12) pair by [deltaMonths] (positive or negative).
 */
fun shiftYearMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
    val safeMonth = month.coerceIn(1, 12)
    val shifted = LocalDate(year, safeMonth, 1).plus(deltaMonths, DateTimeUnit.MONTH)
    return shifted.year to (shifted.month.ordinal + 1)
}

/**
 * Returns localized short month names (Jan..Dec / Oca..Ara) in order 1..12.
 */
fun getLocalizedMonthNamesShort(
    language: AppLanguage = LocalizationManager.currentLanguage
): List<String> {
    return monthsShortFor(language).drop(1)
}

/**
 * Returns Monday-first localized weekday headers.
 */
fun getLocalizedWeekdayHeaders(
    language: AppLanguage = LocalizationManager.currentLanguage
): List<String> {
    return WEEKDAYS_SHORT[language] ?: WEEKDAYS_SHORT.getValue(AppLanguage.EN)
}

/**
 * Builds a Monday-first calendar month grid including leading/trailing days from adjacent months.
 */
fun buildCalendarMonthGrid(
    year: Int,
    month: Int,
    language: AppLanguage = LocalizationManager.currentLanguage
): CalendarMonthGrid {
    val safeMonth = month.coerceIn(1, 12)
    val firstOfMonth = LocalDate(year, safeMonth, 1)
    val leadingDays = firstOfMonth.dayOfWeek.ordinal // Monday = 0 .. Sunday = 6
    val nextMonthFirst = firstOfMonth.plus(1, DateTimeUnit.MONTH)
    val daysInMonth = (nextMonthFirst.toEpochDays() - firstOfMonth.toEpochDays()).toInt()
    val totalCells = ((leadingDays + daysInMonth + 6) / 7) * 7
    val gridStart = firstOfMonth.plus(-leadingDays, DateTimeUnit.DAY)

    val cells = (0 until totalCells).map { offset ->
        val d = gridStart.plus(offset, DateTimeUnit.DAY)
        CalendarDayCell(
            dayNumber = d.day,
            dateIso = d.toString(),
            isCurrentMonth = d.year == year && (d.month.ordinal + 1) == safeMonth
        )
    }

    val months = monthsFor(language)
    val monthTitle = "${months.getOrElse(safeMonth) { "" }} $year"

    return CalendarMonthGrid(
        year = year,
        month = safeMonth,
        monthTitle = monthTitle,
        weekdayHeaders = getLocalizedWeekdayHeaders(language),
        weeks = cells.chunked(7)
    )
}
