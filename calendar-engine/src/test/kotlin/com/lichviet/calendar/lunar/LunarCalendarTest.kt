package com.lichviet.calendar.lunar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LunarCalendarTest {
    private fun d(s: String) = LocalDate.parse(s)

    @Test fun knownTetDates() {
        mapOf(
            1985 to "1985-01-21", // khác lịch Trung Quốc (20/02/1985)
            2007 to "2007-02-17", // khác lịch Trung Quốc (18/02/2007)
            2020 to "2020-01-25", 2021 to "2021-02-12", 2022 to "2022-02-01",
            2023 to "2023-01-22", 2024 to "2024-02-10", 2025 to "2025-01-29",
            2026 to "2026-02-17", 2027 to "2027-02-06", 2028 to "2028-01-26",
        ).forEach { (year, solar) ->
            assertEquals(LunarDate(1, 1, year), LunarCalendar.solarToLunar(d(solar)))
            assertEquals(d(solar), LunarCalendar.lunarToSolar(LunarDate(1, 1, year)))
        }
    }

    @Test fun knownFestivals() {
        assertEquals(d("2024-09-17"), LunarCalendar.lunarToSolar(LunarDate(15, 8, 2024)))
        assertEquals(d("2025-10-06"), LunarCalendar.lunarToSolar(LunarDate(15, 8, 2025)))
        assertEquals(d("2026-09-25"), LunarCalendar.lunarToSolar(LunarDate(15, 8, 2026)))
        assertEquals(d("2025-04-07"), LunarCalendar.lunarToSolar(LunarDate(10, 3, 2025)))
    }

    @Test fun leapMonths() {
        assertEquals(6, LunarCalendar.leapMonth(2017))
        assertEquals(4, LunarCalendar.leapMonth(2020))
        assertEquals(2, LunarCalendar.leapMonth(2023))
        assertEquals(6, LunarCalendar.leapMonth(2025))
        assertEquals(5, LunarCalendar.leapMonth(2028))
        assertNull(LunarCalendar.leapMonth(2026))
        assertNull(LunarCalendar.lunarToSolar(LunarDate(1, 3, 2026, leap = true)))
    }

    @Test fun roundTripAndContinuityForEveryDay() {
        var date = d("1900-03-01")
        var previous = LunarCalendar.solarToLunar(date)
        while (date < d("2100-12-31")) {
            date = date.plusDays(1)
            val lunar = LunarCalendar.solarToLunar(date)
            if (lunar.day == 1) {
                assertTrue("month length before $date: $previous", previous.day in 29..30)
            } else {
                assertEquals("gap at $date", previous.day + 1, lunar.day)
                assertEquals("month changed at $date", previous.month, lunar.month)
            }
            assertEquals("round trip $date", date, LunarCalendar.lunarToSolar(lunar))
            previous = lunar
        }
    }

    @Test fun ganzhiAndHours() {
        assertEquals("Mậu Ngọ", Traditions.dayGanzhi(d("2000-01-01")).toString())
        assertEquals("Bính Ngọ", Traditions.yearGanzhi(2026).toString())
        assertEquals("Canh Dần", Traditions.monthGanzhi(LunarDate(1, 1, 2026)).toString())
        assertEquals(6, Traditions.hours(d("2026-12-26")).count { it.auspicious })
        assertEquals(0, Traditions.hourBranch(23))
        assertEquals(0, Traditions.hourBranch(0))
        assertEquals(1, Traditions.hourBranch(1))
    }

    @Test fun solarTerms() {
        assertEquals("Đông chí", Traditions.solarTerm(d("2026-12-26")))
        assertEquals("Lập xuân", Traditions.solarTerm(d("2026-02-04")))
        assertEquals("Thanh minh", Traditions.solarTerm(d("2026-04-05")))
    }
}
