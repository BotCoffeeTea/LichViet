package com.lichviet.calendar.events

import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.LunarDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EventRulesTest {
    private fun d(s: String) = LocalDate.parse(s)
    private fun solar(y: Int, m: Int, day: Int) = LunarCalendar.lunarToSolar(LunarDate(day, m, y))!!
    private fun lunarEvent(day: Int, month: Int, year: Int, leap: Boolean = false, repeat: Repeat = Repeat.YEARLY) =
        CalendarEvent(1, "Giỗ", true, day, month, year, leap, repeat)

    @Test fun lunarYearlyIsRecalculatedEveryYear() {
        val e = lunarEvent(10, 3, 2024)
        assertEquals(d("2025-04-07"), EventRules.next(e, d("2025-01-01")))
        assertEquals(solar(2026, 3, 10), EventRules.next(e, d("2025-04-08")))
    }

    @Test fun day30FallsBackToLastDayOfShortMonth() {
        val year = (2024..2035).first { LunarCalendar.monthLength(1, it) == 30 }
        val short = (year + 1..2045).first { LunarCalendar.monthLength(1, it) == 29 }
        val e = lunarEvent(30, 1, year)
        assertEquals(solar(short, 1, 29), EventRules.next(e, solar(short, 1, 1)))
    }

    @Test fun leapMonthEventUsesRegularMonthInOtherYears() {
        val e = lunarEvent(5, 6, 2025, leap = true)
        assertEquals(solar(2026, 6, 5), EventRules.next(e, d("2026-01-01")))
        // Không xảy ra ở tháng 6 thường của chính năm nhuận trước ngày gốc.
        assertTrue(!EventRules.occursOn(e, solar(2025, 6, 5)))
    }

    @Test fun solarRules() {
        val leapDay = CalendarEvent(1, "x", false, 29, 2, 2024)
        assertEquals(d("2025-02-28"), EventRules.next(leapDay, d("2025-01-01")))
        val monthly = CalendarEvent(2, "y", false, 31, 1, 2026, repeat = Repeat.MONTHLY)
        assertEquals(d("2026-04-30"), EventRules.next(monthly, d("2026-04-01")))
        val once = CalendarEvent(3, "z", false, 5, 1, 2026, repeat = Repeat.NONE)
        assertNull(EventRules.next(once, d("2026-01-06")))
        val weekly = CalendarEvent(4, "w", false, 5, 1, 2026, repeat = Repeat.WEEKLY)
        assertEquals(d("2026-01-12"), EventRules.next(weekly, d("2026-01-06")))
        assertNull(EventRules.anchor(CalendarEvent(5, "bad", false, 31, 4, 2026)))
    }

    @Test fun reminders() {
        val e = CalendarEvent(1, "Sinh nhật", false, 10, 1, 2027, reminders = setOf(0, 1, 7))
        assertEquals(listOf(7), EventRules.remindersOn(d("2027-01-03"), listOf(e), false).map { it.daysBefore })
        assertEquals(listOf(1), EventRules.remindersOn(d("2027-01-09"), listOf(e), false).map { it.daysBefore })
        assertTrue(EventRules.remindersOn(d("2027-01-05"), listOf(e), false).isEmpty())
        assertEquals(1, EventRules.remindersOn(solar(2027, 2, 1), emptyList(), true).size)
    }

    @Test fun newYearsEve() {
        assertTrue(EventRules.isNewYearsEve(d("2027-02-05")))
        assertEquals(1, EventRules.remindersOn(d("2027-02-05"), emptyList(), false, true).size)
        assertTrue(EventRules.remindersOn(d("2027-02-04"), emptyList(), false, true).isEmpty())
    }

    @Test fun specialDaysDoNotDuplicateNamedFestivals() {
        assertEquals(listOf("Tết Nguyên Đán"), EventRules.specialDays(d("2026-02-17")))
        assertEquals(listOf("Mùng 1 tháng 2"), EventRules.specialDays(solar(2026, 2, 1)))
    }
}
