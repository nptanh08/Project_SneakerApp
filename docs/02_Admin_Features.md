# CHI TIẾT CHỨC NĂNG DÀNH CHO ADMIN (QUẢN TRỊ VIÊN)

Phân hệ Admin được thiết kế để chủ shop có thể quản lý hệ thống ngay trên điện thoại di động một cách tinh gọn nhất.

## 1. Quản lý Đơn hàng (Admin Orders)
*   **Có gì ở đây?**
    *   Danh sách dạng CardView chứa: Tên khách, Địa chỉ, Số điện thoại, Tổng tiền (tự động thu nhỏ chữ nếu quá dài).
    *   Các nút bấm chức năng thay đổi màu sắc và hiển thị tùy theo trạng thái: ĐI ĐƠN, NHẬN HÀNG, HỦY.
    *   Thanh tìm kiếm theo mã đơn hoặc tên khách hàng.
*   **Làm được gì?**
    *   Load Realtime: Khách hàng vừa bấm đặt đơn ở máy họ, máy Admin ngay lập tức nảy lên đơn mới không cần tải lại trang.
    *   Chuyển trạng thái linh hoạt: Từ PENDING -> SHIPPING -> DELIVERED chỉ bằng 1 nút bấm. Giao diện tự động ẩn nút khi đơn hoàn thành.
    *   Gửi Push Notification (FCM): Bất cứ khi nào Admin bấm duyệt/hủy, một luồng Coroutines chạy ngầm sẽ gọi API Firebase bắn thẳng "Ting ting" vào máy của khách hàng tương ứng báo trạng thái đơn.

## 2. Quản lý Sản phẩm (Admin Products)
*   **Có gì ở đây?**
    *   Danh sách toàn bộ giày đang bán trong cửa hàng.
    *   Nút Floating Action Button (+) để tạo mới sản phẩm.
    *   Màn hình Form Nhập liệu: Tên, Hãng, Mô tả, Giá tiền, và Nút chọn ảnh đại diện.
*   **Làm được gì?**
    *   Thêm mới / Sửa / Xóa dữ liệu giày trực tiếp lên Firestore.
    *   Tích hợp truy cập Thư viện ảnh (Gallery) của thiết bị. Khi Admin chọn ảnh, ứng dụng nén ảnh và tải thẳng lên Firebase Storage, sau đó lấy link (URL) lưu vào Firestore.

## 3. Quản lý Khách hàng (Admin Users)
*   **Có gì ở đây?**
    *   Danh sách toàn bộ người dùng đã đăng ký tài khoản trên hệ thống.
    *   Thanh tìm kiếm theo tên hoặc email.
    *   Nhãn (Label) trực quan báo hiệu ai là "VIP Member", "Active" hay "New".
*   **Làm được gì?**
    *   Cho phép chủ shop nắm bắt được lượng khách hàng.
    *   Bộ máy lọc dữ liệu thông minh trên thanh tìm kiếm giúp tìm ra khách hàng cực kỳ nhanh chóng.

