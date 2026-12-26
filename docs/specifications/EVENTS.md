# Quy tắc sự kiện và nhắc nhở

- Sự kiện lặp bắt đầu từ ngày gốc.
- Ngày quá cuối tháng (30 âm ở tháng thiếu, 31 hoặc 29/2 dương) lấy ngày cuối tháng.
- Sự kiện tháng nhuận, lặp hằng năm: năm không có tháng nhuận đó thì tính ở tháng thường.
- Sự kiện âm lặp hằng tháng tính cả tháng nhuận.
- Nhắc: đúng ngày hoặc trước 1/2/3/7 ngày, một giờ chung (mặc định 08:00 giờ Việt Nam).
- Chỉ đặt một báo thức không chính xác (`setAndAllowWhileIdle`) cho ngày nhắc gần nhất; đặt lại khi mở app,
  đổi sự kiện/cấu hình, khởi động lại máy, cập nhật app hoặc đổi giờ.
