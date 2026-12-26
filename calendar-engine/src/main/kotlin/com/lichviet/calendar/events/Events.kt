package com.lichviet.calendar.events

import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.LunarDate
import com.lichviet.calendar.lunar.Traditions
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Repeat { NONE, DAILY, WEEKLY, MONTHLY, YEARLY }

/** Số ngày nhắc trước được hỗ trợ. */
val REMINDER_OFFSETS = listOf(0, 1, 2, 3, 7)

/**
 * [day]/[month]/[year] là ngày gốc theo lịch âm nếu [lunar], ngược lại theo dương lịch.
 * Sự kiện lặp lại bắt đầu từ ngày gốc.
 */
data class CalendarEvent(
    val id: Long,
    val title: String,
    val lunar: Boolean,
    val day: Int,
    val month: Int,
    val year: Int,
    val leap: Boolean = false,
    val repeat: Repeat = Repeat.YEARLY,
    val reminders: Set<Int> = setOf(0),
    val note: String = "",
)

/** Một lần diễn ra: [date] là ngày dương. */
data class Occurrence(val date: LocalDate, val title: String, val eventId: Long? = null)

data class Reminder(val occurrence: Occurrence, val daysBefore: Int)

object EventRules {
    /**
     * Ngày dương của ngày gốc, hoặc null nếu ngày gốc không tồn tại
     * (vd. 31/4, hoặc 30 của tháng âm thiếu).
     */
    fun anchor(e: CalendarEvent): LocalDate? {
        if (e.year !in LunarCalendar.SUPPORTED_YEARS || e.month !in 1..12) return null
        return if (e.lunar) {
            LunarCalendar.lunarToSolar(LunarDate(e.day, e.month, e.year, e.leap))
        } else {
            runCatching { LocalDate.of(e.year, e.month, e.day) }.getOrNull()
        }
    }

    /**
     * Quy tắc khi ngày gốc không có trong kỳ đang xét:
     * ngày quá cuối tháng thì lấy ngày cuối tháng; sự kiện của tháng nhuận diễn ra ở
     * tháng thường nếu năm đó không có tháng nhuận tương ứng.
     */
    fun occursOn(e: CalendarEvent, date: LocalDate): Boolean {
        val start = anchor(e) ?: return false
        if (date < start || date.year !in LunarCalendar.SUPPORTED_YEARS) return false
        return when (e.repeat) {
            Repeat.NONE -> date == start
            Repeat.DAILY -> true
            Repeat.WEEKLY -> ChronoUnit.DAYS.between(start, date) % 7 == 0L
            Repeat.MONTHLY -> if (e.lunar) {
                val l = LunarCalendar.solarToLunar(date)
                l.day == minOf(e.day, LunarCalendar.monthLength(l.month, l.year, l.leap)!!)
            } else {
                date.dayOfMonth == minOf(e.day, date.lengthOfMonth())
            }
            Repeat.YEARLY -> if (e.lunar) {
                val l = LunarCalendar.solarToLunar(date)
                val wantLeap = e.leap && LunarCalendar.leapMonth(l.year) == e.month
                l.month == e.month && l.leap == wantLeap &&
                    l.day == minOf(e.day, LunarCalendar.monthLength(l.month, l.year, l.leap)!!)
            } else {
                date.monthValue == e.month && date.dayOfMonth == minOf(e.day, date.lengthOfMonth())
            }
        }
    }

    /** Lần diễn ra đầu tiên kể từ [from] (tìm trong tối đa hai năm, hoặc từ ngày gốc nếu muộn hơn). */
    fun next(e: CalendarEvent, from: LocalDate): LocalDate? {
        val start = anchor(e) ?: return null
        if (e.repeat == Repeat.NONE) return start.takeIf { it >= from }
        val first = maxOf(start, from)
        return (0L..800L).asSequence().map(first::plusDays).firstOrNull { occursOn(e, it) }
    }

    /** Ngày lễ, mùng 1 và ngày rằm của một ngày. */
    fun specialDays(date: LocalDate): List<String> {
        val lunar = LunarCalendar.solarToLunar(date)
        val holidays = Traditions.holidays(date, lunar)
        val moon = when (lunar.day) {
            1 -> "Mùng 1 tháng ${lunar.month}${if (lunar.leap) " nhuận" else ""}"
            15 -> "Rằm tháng ${lunar.month}${if (lunar.leap) " nhuận" else ""}"
            else -> null
        }
        // Ngày lễ đã gọi tên ngày đó (Tết, Vu Lan…) thì không thêm dòng mùng 1/rằm.
        return holidays.ifEmpty { listOfNotNull(moon) }
    }

    /** Các mốc sắp tới, gồm ngày lễ, mùng 1, rằm và sự kiện cá nhân. */
    fun upcoming(events: List<CalendarEvent>, from: LocalDate, days: Int): List<Occurrence> =
        (0 until days).map { from.plusDays(it.toLong()) }.flatMap { on(events, it) }

    fun on(events: List<CalendarEvent>, date: LocalDate): List<Occurrence> {
        if (date.year !in LunarCalendar.SUPPORTED_YEARS) return emptyList()
        return events.filter { occursOn(it, date) }.map { Occurrence(date, it.title, it.id) } +
            specialDays(date).map { Occurrence(date, it) }
    }

    fun isNewYearsEve(date: LocalDate): Boolean {
        val next = LunarCalendar.solarToLunar(date.plusDays(1))
        return next.day == 1 && next.month == 1 && !next.leap
    }

    /** Những lời nhắc phải gửi trong ngày [date]. */
    fun remindersOn(
        date: LocalDate,
        events: List<CalendarEvent>,
        moonDays: Boolean,
        newYearsEve: Boolean = false,
    ): List<Reminder> {
        val fromEvents = events.flatMap { e ->
            e.reminders.sorted().mapNotNull { before ->
                val target = date.plusDays(before.toLong())
                if (occursOn(e, target)) Reminder(Occurrence(target, e.title, e.id), before) else null
            }
        }
        if (date.year !in LunarCalendar.SUPPORTED_YEARS) return fromEvents
        if (newYearsEve && isNewYearsEve(date)) {
            return fromEvents + Reminder(Occurrence(date, "Tối nay là giao thừa"), 0)
        }
        if (!moonDays) return fromEvents
        val lunar = LunarCalendar.solarToLunar(date)
        val moon = when (lunar.day) {
            1 -> "Hôm nay mùng 1"
            15 -> "Hôm nay ngày rằm"
            else -> return fromEvents
        }
        return fromEvents + Reminder(Occurrence(date, moon), 0)
    }
}
