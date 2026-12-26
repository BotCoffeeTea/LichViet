# Kiến trúc

- `calendar-engine`: Kotlin/JVM thuần, không phụ thuộc Android. Lịch âm, Can Chi, tiết khí, giờ hoàng đạo.
- `app`: giao diện Jetpack Compose.

Chỉ tách thêm module khi có code thật (Room, mạng, thông báo).

## Thuật toán lịch âm
Phương pháp thiên văn Hồ Ngọc Đức / J. Meeus, UTC+7, phạm vi 1900–2100.

Đã kiểm chứng: mùng 1 Tết 1985, 2007, 2020–2028; vài ngày lễ; tháng nhuận 2017/2020/2023/2025/2028;
tính liên tục và đổi ngược mọi ngày 1900-03-01 đến 2100-12-31. Các mốc đối chiếu do người viết nhập tay,
chưa đối chiếu với bộ dữ liệu chính thức độc lập. Trước 1968 có thể lệch với lịch từng dùng tại Việt Nam.

## Giờ hoàng đạo
Dùng bảng phổ biến theo chi ngày (cùng hệ với tài liệu Hồ Ngọc Đức).

Vì mã engine thuần Kotlin nhưng dùng `java.time`, khi làm iOS cần thay lớp ngày tháng.
