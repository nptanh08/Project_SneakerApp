# CHI TIẾT CHỨC NĂNG DÀNH CHO KHÁCH HÀNG (USER)

Ứng dụng cung cấp một luồng mua sắm hoàn chỉnh từ lúc tải app đến lúc nhận hàng. Dưới đây là mô tả chi tiết các màn hình và những gì ứng dụng làm được.

## 1. Màn hình Xác thực (Authentication)
**Bao gồm:** Đăng nhập, Đăng ký, Quên mật khẩu.
*   **Có gì ở đây?**
    *   Form nhập liệu (Email, Mật khẩu, Họ tên, SĐT) có kiểm tra tính hợp lệ (Validation).
    *   Nút chuyển đổi linh hoạt giữa Đăng nhập và Đăng ký.
    *   Nút "Quên mật khẩu" hiển thị hộp thoại pop-up.
*   **Làm được gì?**
    *   Xác thực tài khoản trực tiếp qua Firebase Authentication.
    *   Tự động mã hóa và bảo mật mật khẩu.
    *   Gửi email reset mật khẩu tự động về hòm thư Gmail của khách hàng.
    *   Tạo document UserProfile tương ứng trong Firestore (Lưu điểm kPoints = 0, SĐT, Tên, Avatar mặc định).

## 2. Trang chủ (Home)
*   **Có gì ở đây?**
    *   Thanh Tìm kiếm (Search bar) trên cùng.
    *   Danh mục sản phẩm dạng lưới (Grid 2 cột).
*   **Làm được gì?**
    *   Tải dữ liệu danh sách giày trực tiếp từ Firestore.
    *   Hiển thị hình ảnh giày mượt mà nhờ thư viện Glide (có cache ảnh).
    *   Vuốt để cuộn danh sách trơn tru với RecyclerView.

## 3. Màn hình Chi tiết Sản phẩm (Product Detail)
*   **Có gì ở đây?**
    *   Hình ảnh sản phẩm tràn viền (Full-width), hiển thị theo tỉ lệ trung tâm (centerCrop).
    *   Tên, Hãng, Giá tiền định dạng chuẩn (VND).
    *   Đoạn mô tả chi tiết sản phẩm.
    *   Bộ nút bấm tăng/giảm số lượng.
    *   Nút "Thêm vào giỏ hàng" to, rõ ràng.
*   **Làm được gì?**
    *   Truyền ID sản phẩm từ Trang chủ qua Intent và lấy dữ liệu chi tiết cực nhanh.
    *   Khách hàng có thể tăng giảm số lượng mua.
    *   Khi bấm thêm vào giỏ, hệ thống tự động kiểm tra xem sản phẩm đã có trong giỏ chưa, nếu có thì cộng dồn số lượng.

## 4. Giỏ hàng & Đặt hàng (Cart & Checkout)
*   **Có gì ở đây?**
    *   Màn hình Giỏ hàng hiển thị danh sách các món đồ đã chọn, tính tổng tạm tính.
    *   Nút thùng rác để xóa sản phẩm khỏi giỏ.
    *   Màn hình Đặt hàng (Checkout) yêu cầu điền: Tên, SĐT, Địa chỉ.
    *   Tích hợp Bản đồ (Map) mini để chọn vị trí.
*   **Làm được gì?**
    *   Tự động tính tổng tiền toàn bộ giỏ hàng (Total Amount).
    *   Khách hàng bấm vào nút "Chọn trên bản đồ", máy sẽ mở màn hình OpenStreetMap. Hệ thống định vị GPS tự động trỏ về vị trí hiện tại và convert tọa độ thành địa chỉ chữ (Geocoding) điền thẳng vào form.
    *   Khi bấm Đặt Hàng, đẩy toàn bộ list sản phẩm tạo thành 1 Document Order vào Firestore với trạng thái PENDING (Chờ xác nhận), đồng thời xóa sạch Giỏ hàng.

## 5. Cá nhân & Lịch sử mua hàng (Profile & History)
*   **Có gì ở đây?**
    *   Màn hình Profile: Hiển thị Avatar (hình đại diện tròn), Tên, Email, số điểm kPoints.
    *   Màn hình Lịch sử đơn hàng: Danh sách các đơn đã đặt.
*   **Làm được gì?**
    *   Tích điểm: Khách hàng mua nhiều sẽ tăng điểm kPoints, nếu > 1000 điểm sẽ thành "VIP Member".
    *   Theo dõi đơn hàng: Xem được đơn đang ở trạng thái nào (Chờ xác nhận, Đang giao, Thành công).
    *   Đăng xuất tài khoản an toàn (Xóa session Firebase).
