# Tiến độ – giai đoạn 1

## Đã làm
Engine lịch âm + unit test; tab Hôm nay và Lịch; CI, emulator test (API 33/35/36), build APK thủ công.
Kết quả build/test: xem GitHub Actions của commit tương ứng.

## Chưa làm
Thời tiết, Sự kiện, thông báo, Cài đặt (8 màu), tuổi/phong thủy, văn khấn, widget, ngày lễ mở rộng,
tuổi hợp/xung, release signing, release.yml, giao diện theo video tham chiếu (chưa nhận được video).

## Giới hạn
- APK debug được ký bằng khóa tạm của từng lần chạy CI: cài bản mới có thể phải gỡ bản cũ.
- Action đang dùng tag phiên bản, chưa pin theo SHA.
