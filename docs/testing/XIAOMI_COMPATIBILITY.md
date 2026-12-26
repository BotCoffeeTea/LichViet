# Xiaomi / Redmi / POCO – Android 13

**Chưa kiểm thử trên thiết bị thật.**

- Quyền: POST_NOTIFICATIONS (giải thích trước khi xin, từ chối vẫn dùng được), RECEIVE_BOOT_COMPLETED.
- Không dùng exact alarm, không yêu cầu tắt tối ưu pin, không chạy service, không NDK.
- MIUI/HyperOS có thể chặn khởi động lại lịch nhắc nếu chưa bật Autostart; mở app một lần sẽ đặt lại lịch.

## Cần thử
1. Tạo sự kiện hôm nay với giờ nhắc ngay sau giờ hiện tại, khóa máy, chờ thông báo.
2. Khởi động lại máy trước giờ nhắc, không mở app.
3. Vuốt đóng app khỏi đa nhiệm rồi chờ thông báo.
