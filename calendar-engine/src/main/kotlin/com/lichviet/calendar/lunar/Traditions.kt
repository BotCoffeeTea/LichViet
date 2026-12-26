package com.lichviet.calendar.lunar

import java.time.LocalDate

val STEMS = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
val BRANCHES = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

data class Ganzhi(val stem: Int, val branch: Int) {
    override fun toString() = "${STEMS[stem]} ${BRANCHES[branch]}"
}

data class ChineseHour(val branch: Int, val startHour: Int, val endHour: Int, val auspicious: Boolean) {
    val name get() = BRANCHES[branch]
}

object Traditions {
    fun yearGanzhi(lunarYear: Int) = Ganzhi((lunarYear + 6) % 10, (lunarYear + 8) % 12)

    /** Tháng nhuận dùng chung Can Chi với tháng chính. */
    fun monthGanzhi(lunar: LunarDate) =
        Ganzhi((lunar.year * 12 + lunar.month + 3) % 10, (lunar.month + 1) % 12)

    fun dayGanzhi(date: LocalDate): Ganzhi {
        val jd = LunarCalendar.jdn(date)
        return Ganzhi(((jd + 9) % 10).toInt(), ((jd + 1) % 12).toInt())
    }

    private val TERMS = listOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập",
    )

    /** Tiết khí đang hiệu lực (ngày chuyển tiết tính cho tiết mới). */
    fun solarTerm(date: LocalDate): String =
        TERMS[(LunarCalendar.sunLongitude(LunarCalendar.jdn(date) + 1) / 15).toInt() % 24]

    // Bảng giờ hoàng đạo theo chi ngày (mod 6), giờ Tý → Hợi.
    private val HOURS = listOf(
        "110100101100", "001101001011", "110011010010",
        "101100110100", "001011001101", "010010110011",
    )

    fun hours(date: LocalDate): List<ChineseHour> {
        val pattern = HOURS[dayGanzhi(date).branch % 6]
        return (0..11).map { i ->
            ChineseHour(i, (23 + 2 * i) % 24, (1 + 2 * i) % 24, pattern[i] == '1')
        }
    }

    /** Chi của giờ đồng hồ (23:00–00:59 là giờ Tý). */
    fun hourBranch(clockHour: Int): Int = ((clockHour + 1) / 2) % 12

    fun holidays(date: LocalDate, lunar: LunarDate): List<String> = buildList {
        when (date.monthValue to date.dayOfMonth) {
            1 to 1 -> add("Tết Dương lịch")
            4 to 30 -> add("Ngày Giải phóng miền Nam")
            5 to 1 -> add("Quốc tế Lao động")
            9 to 2 -> add("Quốc khánh")
        }
        if (!lunar.leap) when (lunar.month to lunar.day) {
            1 to 1 -> add("Tết Nguyên Đán")
            1 to 15 -> add("Rằm tháng Giêng")
            3 to 10 -> add("Giỗ Tổ Hùng Vương")
            5 to 5 -> add("Tết Đoan Ngọ")
            7 to 15 -> add("Vu Lan")
            8 to 15 -> add("Tết Trung Thu")
            12 to 23 -> add("Ông Công ông Táo")
        }
    }
}
