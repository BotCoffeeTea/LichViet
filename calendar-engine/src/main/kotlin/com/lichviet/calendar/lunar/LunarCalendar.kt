package com.lichviet.calendar.lunar

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Lịch âm Việt Nam (UTC+7), theo phương pháp thiên văn do Hồ Ngọc Đức công bố
 * (công thức điểm sóc và kinh độ mặt trời dựa trên J. Meeus). Phạm vi hỗ trợ: 1900–2100.
 * Trước 1968 lịch chính thức ở Việt Nam tính theo múi giờ khác nên có thể lệch.
 */
data class LunarDate(val day: Int, val month: Int, val year: Int, val leap: Boolean = false)

object LunarCalendar {
    private const val TZ = 7.0
    private const val SYNODIC = 29.530588853
    /** JDN của 1970-01-01. */
    private const val EPOCH_JDN = 2440588L
    val SUPPORTED_YEARS = 1900..2100

    fun jdn(date: LocalDate): Long = date.toEpochDay() + EPOCH_JDN

    private fun dateOf(jdn: Long): LocalDate = LocalDate.ofEpochDay(jdn - EPOCH_JDN)

    /** JDN (giờ địa phương) của ngày chứa điểm sóc thứ k tính từ 01/1900. */
    private fun newMoonDay(k: Long): Long {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180
        var jd = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mp = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c += -0.4068 * sin(mp * dr) + 0.0161 * sin(dr * 2 * mp) - 0.0004 * sin(dr * 3 * mp)
        c += 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mp))
        c += -0.0074 * sin(dr * (m - mp)) + 0.0004 * sin(dr * (2 * f + m))
        c += -0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mp))
        c += 0.0010 * sin(dr * (2 * f - mp)) + 0.0005 * sin(dr * (2 * mp + m))
        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return floor(jd + c - deltaT + 0.5 + TZ / 24).toLong()
    }

    /** Kinh độ mặt trời (độ, 0..360) lúc 00:00 giờ địa phương của ngày [jdn]. */
    internal fun sunLongitude(jdn: Long): Double {
        val t = (jdn - 0.5 - TZ / 24 - 2451545.0) / 36525
        val t2 = t * t
        val dr = PI / 180
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        val l = (l0 + dl) % 360
        return if (l < 0) l + 360 else l
    }

    private fun majorTerm(jdn: Long): Int = (sunLongitude(jdn) / 30).toInt()

    /** Ngày đầu tháng 11 âm (tháng chứa Đông chí) của năm dương [year]. */
    private fun month11(year: Int): Long {
        val off = jdn(LocalDate.of(year, 12, 31)) - 2415021
        val k = floor(off / SYNODIC).toLong()
        val nm = newMoonDay(k)
        return if (majorTerm(nm) >= 9) newMoonDay(k - 1) else nm
    }

    private fun lunationIndex(monthStart: Long): Long =
        floor(0.5 + (monthStart - 2415021.076998695) / SYNODIC).toLong()

    /** Vị trí (tính từ tháng 11) của tháng không có trung khí. */
    private fun leapOffset(a11: Long): Int {
        val k = lunationIndex(a11)
        var i = 1
        var arc = majorTerm(newMoonDay(k + i))
        var last: Int
        do {
            last = arc
            i++
            arc = majorTerm(newMoonDay(k + i))
        } while (arc != last && i < 14)
        return i - 1
    }

    fun solarToLunar(date: LocalDate): LunarDate {
        require(date.year in SUPPORTED_YEARS) { "Ngoài phạm vi $SUPPORTED_YEARS: $date" }
        val day = jdn(date)
        val k = floor((day - 2415021.076998695) / SYNODIC).toLong()
        // Ước lượng k có thể lệch một tháng: lùi cho tới điểm sóc không sau ngày cần tính.
        var i = k + 1
        while (newMoonDay(i) > day) i--
        val start = newMoonDay(i)
        var a11 = month11(date.year)
        var b11 = a11
        var year: Int
        if (a11 >= start) {
            year = date.year
            a11 = month11(date.year - 1)
        } else {
            year = date.year + 1
            b11 = month11(date.year + 1)
        }
        val diff = floor((start - a11) / 29.0).toInt()
        var leap = false
        var month = diff + 11
        if (b11 - a11 > 365) {
            val leapDiff = leapOffset(a11)
            if (diff >= leapDiff) {
                month = diff + 10
                leap = diff == leapDiff
            }
        }
        if (month > 12) month -= 12
        if (month >= 11 && diff < 4) year -= 1
        return LunarDate((day - start + 1).toInt(), month, year, leap)
    }

    /** Ngày đầu tháng âm, hoặc null nếu tháng nhuận yêu cầu không tồn tại. */
    private fun monthStart(month: Int, year: Int, leap: Boolean): Long? {
        require(month in 1..12) { "Tháng không hợp lệ: $month" }
        val a11 = month11(if (month < 11) year - 1 else year)
        val b11 = month11(if (month < 11) year else year + 1)
        var off = month - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = leapOffset(a11)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (leap && month != leapMonth) return null
            if (leap || off >= leapOff) off += 1
        } else if (leap) {
            return null
        }
        return newMoonDay(lunationIndex(a11) + off)
    }

    /** Số ngày của tháng âm (29 hoặc 30), hoặc null nếu tháng không tồn tại. */
    fun monthLength(month: Int, year: Int, leap: Boolean = false): Int? {
        val start = monthStart(month, year, leap) ?: return null
        return (newMoonDay(lunationIndex(start) + 1) - start).toInt()
    }

    /** Trả về null nếu ngày âm không tồn tại. */
    fun lunarToSolar(lunar: LunarDate): LocalDate? {
        val length = monthLength(lunar.month, lunar.year, lunar.leap) ?: return null
        if (lunar.day !in 1..length) return null
        val start = monthStart(lunar.month, lunar.year, lunar.leap) ?: return null
        return dateOf(start + lunar.day - 1)
    }

    fun leapMonth(lunarYear: Int): Int? =
        (1..12).firstOrNull { monthStart(it, lunarYear, true) != null }
}
