# KIẾN TRÚC & CÔNG NGHỆ ỨNG DỤNG (ARCHITECTURE & TECH STACK)

Mô tả những "vũ khí" kỹ thuật mạnh nhất được tích hợp dưới nền của SneakerApp.

## 1. Kiến trúc Android & Giao diện (UI)
*   **Ngôn ngữ:** Kotlin 100% - Đảm bảo mã an toàn, Null Safety.
*   **ViewBinding:** Thay thế indViewById cũ kỹ, chống crash app do null view, tăng tốc độ liên kết giao diện và logic.
*   **ConstraintLayout:** Kiến trúc UI phẳng, giúp ứng dụng không bị giật lag khi cuộn màn hình, xử lý tốt các màn hình đè nhau (như chỗ giá tiền và nút Hủy).
*   **RecyclerView + Adapter:** Nền tảng cốt lõi của mọi danh sách trong app. Dùng cơ chế "Tái chế View" (ViewHolder) giúp cuộn 1000 sản phẩm vẫn mượt mà không tràn RAM.

## 2. Xử lý Bất đồng bộ (Asynchronous)
*   **Kotlin Coroutines:** Thay vì dùng Threads/AsyncTask nặng nề, app dùng Coroutines kết hợp Dispatchers.IO để chạy các luồng ngầm (như gọi API bắn thông báo, lưu file) mà không làm đứng màn hình chính (Main Thread).

## 3. Cơ sở dữ liệu & Đám mây (Firebase Ecosystem)
*   **Firebase Authentication:** Xử lý toàn bộ logic Đăng ký, Đăng nhập, Mã hóa mật khẩu, Quên mật khẩu.
*   **Cloud Firestore:** Database NoSQL Realtime. Dữ liệu (Sản phẩm, Đơn hàng) được đồng bộ hóa tức thì giữa máy Khách và máy Admin.
*   **Firebase Storage:** Kho lưu trữ hình ảnh vật lý. Dùng để chứa ảnh do Admin tải lên.
*   **Firebase Cloud Messaging (FCM):** Trái tim của hệ thống Thông báo (Push Notification).

## 4. Các thư viện thứ 3 (Third-party Libraries)
*   **Glide:** Thư viện "thần thánh" xử lý load ảnh từ URL mạng, tự động cache ảnh xuống bộ nhớ tạm của điện thoại để lần sau mở app không tốn 3G.
*   **OSMDroid (OpenStreetMap):** Giải pháp Bản đồ (Map) hoàn toàn miễn phí, kết hợp Google Play Services Location để lấy tọa độ GPS của người dùng với độ chính xác cao.
