package com.lichviet.calendar.astrology

import com.lichviet.calendar.lunar.Ganzhi

enum class Element(val label: String) {
    KIM("Kim"), THUY("Thủy"), MOC("Mộc"), HOA("Hỏa"), THO("Thổ");

    /** Ngũ hành tương sinh: Kim → Thủy → Mộc → Hỏa → Thổ → Kim. */
    val generatedBy get() = entries[(ordinal + 4) % 5]

    /** Ngũ hành tương khắc: Kim → Mộc → Thổ → Thủy → Hỏa → Kim. */
    val overcomeBy get() = when (this) {
        KIM -> HOA
        THUY -> THO
        MOC -> KIM
        HOA -> THUY
        THO -> MOC
    }
}

enum class Relation(val label: String) {
    TAM_HOP("tam hợp"), LUC_HOP("lục hợp"), XUNG("xung"), BINH_THUONG("bình thường")
}

/** Hệ quy tắc: Lục thập hoa giáp (nạp âm), tam hợp, lục hợp và lục xung theo địa chi. */
object Astrology {
    private val ANIMALS = listOf("Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn")

    // 30 nạp âm, mỗi nạp âm ứng với hai năm liên tiếp kể từ Giáp Tý.
    private val NAP_AM = listOf(
        "Hải Trung Kim", "Lư Trung Hỏa", "Đại Lâm Mộc", "Lộ Bàng Thổ", "Kiếm Phong Kim", "Sơn Đầu Hỏa",
        "Giản Hạ Thủy", "Thành Đầu Thổ", "Bạch Lạp Kim", "Dương Liễu Mộc", "Tuyền Trung Thủy", "Ốc Thượng Thổ",
        "Tích Lịch Hỏa", "Tùng Bách Mộc", "Trường Lưu Thủy", "Sa Trung Kim", "Sơn Hạ Hỏa", "Bình Địa Mộc",
        "Bích Thượng Thổ", "Kim Bạch Kim", "Phú Đăng Hỏa", "Thiên Hà Thủy", "Đại Trạch Thổ", "Thoa Xuyến Kim",
        "Tang Đố Mộc", "Đại Khê Thủy", "Sa Trung Thổ", "Thiên Thượng Hỏa", "Thạch Lựu Mộc", "Đại Hải Thủy",
    )

    fun animal(branch: Int) = ANIMALS[branch]

    fun napAm(lunarYear: Int): String = NAP_AM[Math.floorMod(lunarYear - 4, 60) / 2]

    fun element(lunarYear: Int): Element {
        val name = napAm(lunarYear).substringAfterLast(' ')
        return Element.entries.first { it.label == name }
    }

    /** Ba chi cùng nhóm tam hợp, gồm cả [branch]. */
    fun tamHop(branch: Int): List<Int> = listOf(0, 4, 8).map { (branch + it) % 12 }

    fun lucHop(branch: Int): Int = Math.floorMod(1 - branch, 12)

    fun xung(branch: Int): Int = (branch + 6) % 12

    fun relation(mine: Int, other: Int): Relation = when {
        other == xung(mine) -> Relation.XUNG
        other == lucHop(mine) -> Relation.LUC_HOP
        other != mine && other in tamHop(mine) -> Relation.TAM_HOP
        else -> Relation.BINH_THUONG
    }

    /** Các tuổi (địa chi) hợp và xung với một ngày. */
    fun compatibleWithDay(day: Ganzhi): List<Int> = (tamHop(day.branch) - day.branch) + lucHop(day.branch)
}
