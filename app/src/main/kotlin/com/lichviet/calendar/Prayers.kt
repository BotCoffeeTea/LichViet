package com.lichviet.calendar

/**
 * Bài khấn do dự án tự biên soạn, dùng để tham khảo. Biến: {ten}, {diachi}, {ngayam}, {namam}, {huonglinh}.
 */
data class Prayer(val title: String, val occasion: String, val description: String, val body: String) {
    fun fill(name: String, address: String, lunarDay: String, lunarYear: String, deceased: String): String {
        val blank = "……"
        return body
            .replace("{ten}", name.ifBlank { blank })
            .replace("{diachi}", address.ifBlank { blank })
            .replace("{ngayam}", lunarDay)
            .replace("{namam}", lunarYear)
            .replace("{huonglinh}", deceased.ifBlank { blank })
    }
}

private const val OPENING = """Nam mô A Di Đà Phật! (3 lần)

Con kính lạy chín phương Trời, mười phương chư Phật.
Con kính lạy Hoàng thiên, Hậu thổ cùng chư vị Tôn thần."""

private const val HOST = "Tín chủ con là {ten}, hiện ở tại {diachi}."

private const val CLOSING = """Lòng thành lễ mọn, cúi xin chứng giám.

Nam mô A Di Đà Phật! (3 lần)"""

private fun prayer(title: String, occasion: String, description: String, addressed: String, wish: String) = Prayer(
    title, occasion, description,
    listOf(OPENING + "\n" + addressed, HOST, wish, CLOSING).joinToString("\n\n"),
)

val PRAYERS = listOf(
    prayer(
        "Gia tiên mùng 1 và ngày rằm", "Mùng 1, ngày 15 âm lịch", "Thắp hương hằng tháng tại nhà.",
        "Con kính lạy Táo quân, Thổ công, Long mạch cai quản nơi đây.\nCon kính lạy tổ tiên nội ngoại hai bên.",
        "Hôm nay là {ngayam} năm {namam}, con sắm sửa hương hoa, trà quả, thành tâm dâng lên. " +
            "Kính mời chư vị Tôn thần và gia tiên về thụ hưởng, phù hộ cho cả nhà mạnh khỏe, thuận hòa, " +
            "công việc hanh thông.",
    ),
    prayer(
        "Ngày giỗ", "Ngày giỗ người thân", "Khấn trước bàn thờ trong ngày cúng giỗ.",
        "Con kính lạy Táo quân, Thổ công cai quản nơi đây.\nCon kính lạy tổ tiên nội ngoại hai bên.",
        "Hôm nay là {ngayam} năm {namam}, đúng ngày giỗ của {huonglinh}. Con cháu nhớ công sinh thành, " +
            "dưỡng dục, sửa soạn mâm cơm, hương hoa dâng lên. Kính mời hương linh {huonglinh} cùng tổ tiên " +
            "về hưởng lễ, chở che cho con cháu bình an, biết thương yêu nhau.",
    ),
    prayer(
        "Ông Công ông Táo", "23 tháng Chạp", "Tiễn Táo quân về trời.",
        "Con kính lạy ngài Đông trù Tư mệnh Táo phủ Thần quân.",
        "Hôm nay là {ngayam} năm {namam}, con bày hương hoa, lễ vật, mũ áo và cá chép, kính tiễn Táo quân " +
            "về chầu Trời. Một năm qua gia đình có điều gì thiếu sót, xin ngài rộng lòng bỏ qua và tâu lên " +
            "những điều lành, để năm mới nhà con được yên vui.",
    ),
    prayer(
        "Giao thừa ngoài trời", "Đêm 30 Tết", "Tiễn năm cũ, đón năm mới ngoài sân.",
        "Con kính lạy các quan Hành khiển, Phán quan của năm cũ và năm mới.",
        "Giờ phút giao thừa đã đến, năm cũ qua đi, năm mới bắt đầu. Con dâng hương hoa, lễ vật giữa trời, " +
            "kính tiễn quan Hành khiển năm cũ, kính đón quan Hành khiển năm mới. Xin phù hộ cho gia đình " +
            "con một năm khỏe mạnh, an lành, làm ăn thuận lợi.",
    ),
    prayer(
        "Gia tiên mùng 1 Tết", "Sáng mùng 1 tháng Giêng", "Cúng đầu năm mới.",
        "Con kính lạy Táo quân, Thổ công cai quản nơi đây.\nCon kính lạy tổ tiên nội ngoại hai bên.",
        "Hôm nay là ngày đầu năm mới, con cháu sửa soạn bánh trái, hương hoa mừng xuân, kính mời tổ tiên về " +
            "ăn Tết cùng gia đình. Xin phù hộ cho cả nhà một năm mới sức khỏe, hòa thuận, gặp nhiều điều may.",
    ),
    prayer(
        "Rằm tháng Giêng", "15 tháng Giêng", "Lễ Thượng nguyên.",
        "Con kính lạy Táo quân, Thổ công cai quản nơi đây.\nCon kính lạy tổ tiên nội ngoại hai bên.",
        "Hôm nay là {ngayam} năm {namam}, ngày rằm đầu tiên của năm, con thành tâm dâng hương hoa, phẩm vật. " +
            "Cầu cho quốc thái dân an, gia đình con quanh năm bình yên, con cháu học hành tấn tới.",
    ),
    prayer(
        "Rằm tháng Bảy", "15 tháng Bảy", "Mùa Vu Lan báo hiếu.",
        "Con kính lạy đức Mục Kiền Liên Tôn giả.\nCon kính lạy tổ tiên nội ngoại hai bên.",
        "Hôm nay là {ngayam} năm {namam}, mùa Vu Lan báo hiếu, con nhớ ơn ông bà, cha mẹ, dâng mâm lễ tỏ " +
            "lòng thành. Cầu cho tổ tiên được siêu thoát, cha mẹ hiện tiền sống lâu, mạnh khỏe.",
    ),
    prayer(
        "Thanh minh", "Tiết Thanh minh", "Khấn khi đi tảo mộ.",
        "Con kính lạy Sơn thần, Thổ địa cai quản khu đất này.\nCon kính lạy hương linh tổ tiên an nghỉ tại đây.",
        "Hôm nay là {ngayam} năm {namam}, nhân tiết Thanh minh, con cháu đến quét dọn, sửa sang phần mộ và " +
            "dâng hương hoa. Xin cho phần mộ được yên ổn, tổ tiên phù hộ con cháu bình an.",
    ),
)
