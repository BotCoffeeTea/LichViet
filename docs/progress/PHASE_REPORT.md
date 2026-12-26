# Tiến độ – giai đoạn 2

## Đã làm
Engine lịch âm; Hôm nay, Lịch, Sự kiện (Room, âm/dương, lặp, nhắc), Cài đặt (8 màu, sáng/tối); CI và emulator test.
Kết quả build/test: xem GitHub Actions của commit tương ứng.

## Chưa làm
Thời tiết, tuổi/phong thủy, văn khấn, widget, nhắc giao thừa, ngày lễ mở rộng, release signing, release.yml.

## Quyết định
- Video tham chiếu chỉ dùng để tham khảo tính năng và bố cục chung; hình ảnh, câu chữ, văn khấn tự làm.
- Cấu hình dùng SharedPreferences (đọc đồng bộ trong receiver) thay cho DataStore.

## Giới hạn
- Khóa debug nằm trong cache Actions (mất nếu không dùng 7 ngày); khi đó phải gỡ app cũ, mất sự kiện.
- Chưa kiểm thử nhắc nhở trên máy thật; chưa có test tự động cho Room/AlarmManager ở mức tích hợp.
- Action đang dùng tag phiên bản, chưa pin theo SHA.
