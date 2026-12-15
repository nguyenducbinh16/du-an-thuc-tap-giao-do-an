# TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS)
## Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng (Web ReactJS & App Flutter)

- **Sinh viên thực hiện:** Nguyễn Đức Bình — Nhóm 2
- **Đơn vị thực tập:** Rikkei Education (rikkei.edu.vn) — Quản lý trên IOC / LMS-PM & GitHub
- **Thời gian triển khai:** 09 tuần làm việc (14/12/2026 – 19/02/2027)
- **Thiết bị phát triển & kiểm thử:** Laptop Windows 10 (IntelliJ IDEA, PostgreSQL, VS Code) & Điện thoại Redmi Note 11 (Flutter)

---

## 1. Mục tiêu & Kiến trúc tổng thể
- **Backend trung tâm:** Java Spring Boot 3.x (REST API, JWT Security, Spring Data JPA, Spring WebSocket STOMP, Validation, Scheduling) chạy trên IntelliJ IDEA, kết nối PostgreSQL.
- **Web Frontend:** ReactJS (Vite) chạy trên VS Code phục vụ các vai trò CUSTOMER, RESTAURANT, ADMIN.
- **Mobile App:** Flutter (Dart) chạy trên VS Code và cài test trực tiếp trên **Redmi Note 11** phục vụ DRIVER và CUSTOMER.

---

## 2. Yêu cầu chức năng theo 4 vai trò

### 2.1. Khách hàng (CUSTOMER — Web & Flutter)
- Đăng ký, đăng nhập; tìm kiếm và lọc cửa hàng/món ăn theo danh mục, khoảng cách, đánh giá sao.
- Tùy biến món ăn nhiều tầng (kích cỡ, mức đường/đá, topping bắt buộc/tối đa, giá cộng thêm) và tính tổng tiền tự động.
- Chọn vị trí nhận hàng trên bản đồ, tính phí giao hàng theo khoảng cách tọa độ (công thức Haversine), áp dụng Voucher và chọn thanh toán COD hoặc thanh toán trực tuyến mô phỏng (ONLINE).
- Theo dõi trạng thái đơn hàng real-time qua WebSocket (PENDING -> CONFIRMED -> PREPARING -> READY_FOR_PICKUP -> PICKED_UP -> DELIVERED / CANCELLED).
- Xem bản đồ vị trí tài xế di chuyển theo thời gian thực khi đơn đang giao và nhắn tin Chat 1-1 với tài xế theo từng đơn hàng.
- Đánh giá sao và nhận xét cho cả cửa hàng và tài xế sau khi hoàn tất giao hàng.

### 2.2. Tài xế giao hàng (DRIVER — App Flutter trên Redmi Note 11 & Web)
- Bật/tắt trạng thái trực tuyến (ONLINE / OFFLINE); nhận thông báo đơn mới quanh khu vực.
- Nhận đơn có khóa giao dịch cơ sở dữ liệu chống tranh chấp để khi nhiều tài xế cùng bấm nhận chỉ 01 tài xế nhận thành công.
- Gửi tọa độ định kỳ khi đi giao, mở nhanh ứng dụng bản đồ chỉ đường, hiển thị rõ số tiền COD cần thu của khách hoặc trạng thái đã thanh toán trước.
- Xác nhận giao hàng kèm ảnh chụp/chọn ảnh bằng chứng (Proof of Delivery) hoặc ghi nhận báo cáo sự cố theo lý do chuẩn (Khách không liên lạc được, Sai địa chỉ, Quán hết món, Sự cố phương tiện).
- Chat real-time với khách hàng và sử dụng **Chatbot hỗ trợ tài xế** (hỏi quy trình xử lý sự cố, quy định nộp COD, thưởng mốc đơn và tự động truy vấn thông tin đơn hàng đang giao).
- Theo dõi chỉ số hiệu suất (tỷ lệ hoàn thành, điểm đánh giá sao, thưởng mốc đơn) và ví thu nhập / số dư tiền mặt COD cần đối soát.

### 2.3. Cửa hàng (RESTAURANT — Web ReactJS)
- Quản lý trạng thái mở/đóng cửa, tọa độ quán, danh mục, món ăn, trạng thái hết món và nhóm tùy chọn.
- Nhận đơn mới tức thì, xác nhận chế biến, báo sẵn sàng giao hoặc từ chối kèm lý do.
- Xem thống kê doanh thu thuần (sau chiết khấu sàn) và món bán chạy.

### 2.4. Quản trị hệ thống (ADMIN — Web ReactJS)
- Duyệt hồ sơ cửa hàng/tài xế, quản lý tài khoản và theo dõi các báo cáo sự cố giao hàng.
- Cấu hình Voucher toàn sàn, đơn giá cước vận chuyển/km, tỷ lệ chiết khấu và quy tắc thưởng mốc đơn cho tài xế.
- Dashboard tổng quan đơn hàng, GMV, doanh thu sàn, đối soát ví quán/tài xế và quyết toán tiền COD.

---

## 3. Yêu cầu phi chức năng
- Phân quyền chặt chẽ bằng JWT theo từng vai trò.
- Toàn vẹn dữ liệu giao dịch (@Transactional + Locking) khi tạo đơn, trừ lượt voucher, nhận đơn và đối soát ví/COD.
- Đồng bộ trạng thái đơn, tọa độ tài xế và chat qua WebSocket STOMP ổn định qua mạng LAN và Internet.
