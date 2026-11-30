package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.utils.buildCalendarMonthGrid
import com.yusufteker.healthtrack.core.utils.getLocalizedMonthNamesShort
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.parseYearMonth
import com.yusufteker.healthtrack.core.utils.shiftYearMonth
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DateUtilsCalendarTest {

    @Test
    fun parseYearMonth_parsesValidIsoAndFallsBackOnInvalid() {
        assertEquals(2026 to 11, parseYearMonth("2026-11-30"))
        assertEquals(2024 to 2, parseYearMonth(" 2024-02-29 "))

        val today = LocalDate.parse(getTodayIso())
        assertEquals(today.year to (today.month.ordinal + 1), parseYearMonth("invalid-date"))
    }

    @Test
    fun shiftYearMonth_handlesYearBoundariesForwardAndBackward() {
        assertEquals(2025 to 12, shiftYearMonth(2026, 1, -1))
        assertEquals(2027 to 1, shiftYearMonth(2026, 12, 1))
        assertEquals(2026 to 6, shiftYearMonth(2026, 3, 3))
        assertEquals(2025 to 10, shiftYearMonth(2026, 1, -3))
    }

    @Test
    fun buildCalendarMonthGrid_handlesLeapAndNonLeapFebruary() {
        val leapGrid = buildCalendarMonthGrid(2024, 2, AppLanguage.TR)
        val leapCurrentCells = leapGrid.weeks.flatten().filter { it.isCurrentMonth }
        assertEquals(29, leapCurrentCells.size)
        assertEquals("2024-02-01", leapCurrentCells.first().dateIso)
        assertEquals("2024-02-29", leapCurrentCells.last().dateIso)

        val nonLeapGrid = buildCalendarMonthGrid(2026, 2, AppLanguage.TR)
        val nonLeapCurrentCells = nonLeapGrid.weeks.flatten().filter { it.isCurrentMonth }
        assertEquals(28, nonLeapCurrentCells.size)
        assertEquals("2026-02-01", nonLeapCurrentCells.first().dateIso)
        assertEquals("2026-02-28", nonLeapCurrentCells.last().dateIso)
    }

    @Test
    fun buildCalendarMonthGrid_allWeeksHave7CellsStartingMondayWithAdjacentFlags() {
        // Nov 2026 starts on Sunday (6 leading days from Oct) and has 30 days -> 36 -> 6 weeks (42 cells)
        val grid = buildCalendarMonthGrid(2026, 11, AppLanguage.TR)
        assertEquals(2026, grid.year)
        assertEquals(11, grid.month)
        assertEquals("Kasım 2026", grid.monthTitle)
        assertEquals(listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"), grid.weekdayHeaders)

        grid.weeks.forEach { week ->
            assertEquals(7, week.size)
            assertEquals(DayOfWeek.MONDAY, LocalDate.parse(week.first().dateIso).dayOfWeek)
            assertEquals(DayOfWeek.SUNDAY, LocalDate.parse(week.last().dateIso).dayOfWeek)
        }

        val allCells = grid.weeks.flatten()
        assertEquals(30, allCells.count { it.isCurrentMonth })
        assertFalse(allCells.first().isCurrentMonth)
        assertEquals("2026-10-26", allCells.first().dateIso)
        assertTrue(allCells.any { it.dateIso == "2026-11-30" && it.isCurrentMonth })
        assertFalse(allCells.last().isCurrentMonth)
    }

    @Test
    fun buildCalendarMonthGrid_localizesEnglishAndMonthNamesShort() {
        val enGrid = buildCalendarMonthGrid(2026, 11, AppLanguage.EN)
        assertEquals("November 2026", enGrid.monthTitle)
        assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), enGrid.weekdayHeaders)

        val trShort = getLocalizedMonthNamesShort(AppLanguage.TR)
        val enShort = getLocalizedMonthNamesShort(AppLanguage.EN)
        assertEquals(12, trShort.size)
        assertEquals(12, enShort.size)
        assertEquals("Oca", trShort.first())
        assertEquals("Ara", trShort.last())
        assertEquals("Jan", enShort.first())
        assertEquals("Dec", enShort.last())
    }
}
