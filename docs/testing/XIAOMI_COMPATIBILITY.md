# Xiaomi / Redmi / POCO – Android 13

**Chưa kiểm thử trên thiết bị thật.**

Bản hiện tại không xin quyền nào, không có thông báo, không chạy nền; không dùng NDK.

Khi thêm nhắc sự kiện phải xử lý: quyền POST_NOTIFICATIONS (giải thích trước, chịu được khi bị từ chối);
exact alarm chỉ khi cần, có phương án dự phòng; khôi phục lịch sau BOOT_COMPLETED; lưu sự kiện bằng Room;
hướng dẫn tùy chọn về pin/Autostart (khác nhau giữa MIUI và HyperOS, không hardcode đường dẫn),
không tự yêu cầu tắt tối ưu pin.
