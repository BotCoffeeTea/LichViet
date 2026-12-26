# Tiến độ – giai đoạn 3

## Đã làm
Engine lịch âm; 5 tab (Hôm nay, Lịch, Thời tiết, Sự kiện, Cài đặt); tuổi và hợp/xung; 8 bài văn khấn tự biên soạn;
nhắc sự kiện, mùng 1, rằm, giao thừa. Kết quả build/test: xem GitHub Actions của commit tương ứng.

## Chưa làm
Widget, ngày lễ mở rộng, tùy chọn tên tháng âm, ngôn ngữ, chính sách riêng tư/giấy phép trong app,
release signing, release.yml.

## Quyết định
- Video tham chiếu chỉ để tham khảo tính năng và bố cục chung; hình ảnh, câu chữ, văn khấn tự làm.
- Cấu hình dùng SharedPreferences thay cho DataStore; mạng dùng HttpURLConnection thay cho Retrofit/Ktor.

## Giới hạn
- **Open-Meteo miễn phí chỉ cho mục đích phi thương mại.** Muốn bán, gắn quảng cáo hay thuê bao phải mua gói.
- Văn khấn chỉ mang tính tham khảo, chưa được người am hiểu nghi lễ rà soát.
- Khóa debug nằm trong cache Actions (mất nếu không dùng 7 ngày); khi đó phải gỡ app cũ, mất dữ liệu.
- Chưa kiểm thử trên máy thật; test tự động không gọi API thời tiết thật.
