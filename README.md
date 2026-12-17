# Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng

> Nền tảng đặt và giao thức ăn nhanh trực tuyến kết nối **Khách hàng**, **Nhà hàng đối tác**, **Tài xế giao hàng** và **Quản trị viên hệ thống** trên cấu trúc cơ sở dữ liệu 21 bảng thống nhất, phân quyền chặt chẽ và sẵn sàng triển khai trên Render và Vercel.

![Status](https://img.shields.io/badge/status-Base%20Ready-brightgreen)
![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18.1-4169E1?logo=postgresql)
![JWT](https://img.shields.io/badge/Auth-JWT%20Stateless-orange)
![Deploy](https://img.shields.io/badge/Deploy-Render%20%2B%20Vercel-black)

## Mục lục

- [1. Giới thiệu](#1-giới-thiệu)
- [2. Tính năng chính](#2-tính-năng-chính)
- [3. Phạm vi MVP](#3-phạm-vi-mvp)
- [4. Kiến trúc](#4-kiến-trúc)
- [5. Tech stack](#5-tech-stack)
- [6. Cấu trúc repository](#6-cấu-trúc-repository)
- [7. Bắt đầu nhanh](#7-bắt-đầu-nhanh)
- [8. Quy ước phát triển](#8-quy-ước-phát-triển)
- [9. Kiểm thử](#9-kiểm-thử)
- [10. Bảo mật và quyền riêng tư](#10-bảo-mật-và-quyền-riêng-tư)
- [11. Lộ trình](#11-lộ-trình)
- [12. Rủi ro và câu hỏi còn mở](#12-rủi-ro-và-câu-hỏi-còn-mở)
- [13. Tài liệu](#13-tài-liệu)
- [14. Đóng góp](#14-đóng-góp)
- [15. Đội ngũ](#15-đội-ngũ)

---

## 1. Giới thiệu

**Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng** số hóa toàn bộ quy trình từ khâu tìm kiếm món ăn, đặt đơn, nhà hàng tiếp nhận chế biến, điều phối tài xế giao nhận cho tới thanh toán, đánh giá và đối soát vận hành.

Hành trình xử lý một đơn hàng trên hệ thống:

```text
Khách đặt món (CUSTOMER) -> Nhà hàng xác nhận & chuẩn bị (RESTAURANT) -> Tài xế nhận & giao (DRIVER) -> Hoàn tất & Đánh giá
```

### Vai trò người dùng

| Vai trò | Mã vai trò (`role`) | Cách đăng nhập và phạm vi hoạt động |
|---|---|---|
| Khách hàng | `CUSTOMER` | Đăng ký/đăng nhập bằng email và mật khẩu qua JWT. Tìm kiếm nhà hàng & món ăn, nhập địa chỉ thủ công hoặc GPS, đặt đơn, áp dụng mã giảm giá, theo dõi đơn, xác nhận giao hàng và đánh giá |
| Nhà hàng | `RESTAURANT` | Đăng nhập cổng Web Portal qua JWT. Quản lý hồ sơ quán, khung giờ hoạt động, danh mục, thực đơn/món ăn/topping, tồn kho, tiếp nhận và xử lý đơn hàng |
| Tài xế | `DRIVER` | Đăng nhập ứng dụng Mobile tài xế qua JWT. Quản lý hồ sơ tài xế, trạng thái nhận đơn, cập nhật vị trí định kỳ, nhận đơn, xác minh OTP/QR, đối soát COD và xem thu nhập |
| Quản trị viên | `ADMIN` | Đăng nhập cổng Web Admin qua JWT. Kiểm duyệt nhà hàng/tài xế, quản lý người dùng, danh mục, khuyến mãi, xử lý đơn/giao hàng bất thường và giám sát hệ thống |

---

## 2. Tính năng chính

Hệ thống gồm **6 nhóm module nghiệp vụ** chính:

| # | Module | Nội dung |
|---|---|---|
| 1 | Xác thực và phân quyền | Đăng ký, đăng nhập, cấp và kiểm tra JWT stateless, phân quyền theo 4 vai trò và kiểm tra sở hữu tài nguyên |
| 2 | Hồ sơ, địa chỉ và tài xế | Thông tin cá nhân, sổ địa chỉ/nhập địa chỉ thủ công, kiểm tra tọa độ GPS, trạng thái tài xế, ví/thu nhập và đối soát COD |
| 3 | Nhà hàng và thực đơn | Hồ sơ nhà hàng, giờ mở cửa, bán kính/khu vực giao hàng, danh mục, món ăn, topping và kiểm soát tồn kho |
| 4 | Đơn hàng và thanh toán | Giỏ hàng, đơn tối thiểu, mã giảm giá, tính tổng tiền & phí ship, máy trạng thái đơn chống xung đột, COD/online, chống thanh toán trùng và hoàn tiền |
| 5 | Điều phối, định vị và tương tác | Tìm tài xế gần nhất & phân phối đơn, thời gian nhận/giao đơn, tối ưu nhiều đơn, tuyến đường & ETA, phát hiện bất thường, OTP/QR, ẩn vị trí sau giao xong và thông báo 7 sự kiện |
| 6 | Đánh giá, sự cố và quản trị | Đánh giá cửa hàng & tài xế, phát hiện đơn bất thường, báo cáo sự cố, phê duyệt đối tác và giám sát hệ thống |

### Thuật toán và chức năng phía Tài xế (`DRIVER`)

| STT | Thuật toán / Chức năng | Chức năng |
|---|---|---|
| 1 | Tính khoảng cách | Tính khoảng cách từ tài xế đến cửa hàng và khách hàng. |
| 2 | Phân phối đơn hàng | Tự động tìm tài xế phù hợp để giao đơn. |
| 3 | Tìm tài xế gần nhất | Ưu tiên tài xế có vị trí gần cửa hàng. |
| 4 | Tính toán tuyến đường | Tìm đường đi tối ưu bằng Google Maps API. |
| 5 | Ước tính thời gian (ETA) | Dự đoán thời gian đến cửa hàng và khách hàng. |
| 6 | Tính phí giao hàng | Tính phí dựa trên khoảng cách, khu vực và thời điểm. |
| 7 | Tính thu nhập tài xế | Tính tiền công, thưởng và phụ phí mỗi đơn. |
| 8 | Quản lý thời gian nhận đơn | Giới hạn thời gian tài xế phản hồi đơn hàng. |
| 9 | Quản lý thời gian giao hàng | Theo dõi thời gian lấy hàng và hoàn thành đơn. |
| 10 | Tối ưu hóa nhiều đơn | Sắp xếp thứ tự giao khi tài xế nhận nhiều đơn. |
| 11 | Phát hiện giao hàng bất thường | Phát hiện tài xế đi sai tuyến hoặc dừng quá lâu. |
| 12 | Xác minh giao hàng | Xác nhận giao hàng bằng OTP hoặc mã QR. |
| 13 | Tính tỷ lệ hoàn thành | Tính tỷ lệ đơn giao thành công và đơn bị hủy. |
| 14 | Đánh giá tài xế | Tính điểm đánh giá dựa trên phản hồi khách hàng. |
| 15 | Quản lý trạng thái tài xế | Xác định tài xế đang rảnh, đang nhận đơn hay đang giao hàng. |

### Thuật toán và chức năng phía Khách hàng (`CUSTOMER`)

| STT | Thuật toán / Chức năng | Chức năng |
|---|---|---|
| 1 | Giới hạn bán kính đặt hàng | Chỉ cho phép đặt món trong bán kính 5km hoặc theo cấu hình cửa hàng. |
| 2 | Tìm cửa hàng gần nhất | Hiển thị cửa hàng gần vị trí khách hàng. |
| 3 | Lọc cửa hàng theo khoảng cách | Chỉ hiển thị cửa hàng nằm trong phạm vi phục vụ. |
| 4 | Tính phí giao hàng | Tính phí dựa trên khoảng cách từ cửa hàng đến khách. |
| 5 | Kiểm tra khu vực giao hàng | Xác định địa chỉ khách có thuộc khu vực phục vụ hay không. |
| 6 | Tìm kiếm món ăn | Tìm theo tên món, danh mục, cửa hàng. |
| 7 | Gợi ý món ăn | Đề xuất món dựa trên lịch sử đặt hàng và sở thích. |
| 8 | Sắp xếp cửa hàng | Theo khoảng cách, đánh giá, thời gian giao hàng. |
| 9 | Kiểm tra đơn hàng tối thiểu | Không cho đặt nếu tổng tiền chưa đạt mức tối thiểu. |
| 10 | Tính tổng tiền đơn hàng | Tính tiền món ăn, phí giao hàng, giảm giá và phụ phí. |
| 11 | Áp dụng mã giảm giá | Kiểm tra điều kiện và tính số tiền được giảm. |
| 12 | Kiểm tra tồn kho | Không cho đặt món đã hết hàng. |
| 13 | Ước tính thời gian giao hàng | Dự đoán thời gian nhận món. |
| 14 | Theo dõi đơn hàng | Cập nhật trạng thái đơn hàng theo thời gian thực. |
| 15 | Đánh giá cửa hàng và tài xế | Tính điểm đánh giá từ khách hàng. |
| 16 | Phát hiện đơn hàng bất thường | Phát hiện spam đơn, đặt hàng liên tục hoặc hành vi đáng ngờ. |

### Quy tắc nghiệp vụ, thanh toán, GPS và thông báo

- **Phân quyền sở hữu tài nguyên**: Khách hàng không được truy cập API quản lý cửa hàng; cửa hàng không được xem/sửa đơn hàng của cửa hàng khác; tài xế chỉ được xem đơn được phân công; quản trị viên quản lý theo chính sách hệ thống.
- **Thanh toán, hoàn tiền & đối soát COD**: COD thu tiền khi nhận hàng; thanh toán online kiểm tra kết quả giao dịch; thanh toán thất bại không ghi nhận đã thanh toán; dùng `idempotency_key` chống thanh toán trùng để không cộng tiền hai lần; xác định điều kiện hoàn tiền khi hủy đơn; mã giảm giá không vượt giới hạn sử dụng; tách tiền hàng và tiền công tài xế; đối soát việc tài xế nộp lại tiền thu hộ COD.
- **Xử lý tranh chấp đồng thời**: Ngăn cả hai tài xế cùng nhận một đơn hoặc một đơn có hai người giao; ngăn dữ liệu đơn hàng bị sai khi hai thiết bị cùng chỉnh sửa hoặc cửa hàng xác nhận cùng lúc khách yêu cầu hủy; xử lý an toàn khi hai khách cùng mua món cuối cùng hoặc khách bấm thanh toán nhiều lần.
- **GPS, khoảng cách & quyền riêng tư vị trí**: Cho phép khách nhập địa chỉ thủ công nếu không lấy được GPS; kiểm tra tọa độ GPS hợp lệ; phân biệt khoảng cách đường chim bay và khoảng cách đường đi thực tế; tính phí giao hàng theo chính sách thống nhất; cập nhật vị trí tài xế định kỳ tiết kiệm tài nguyên; xử lý khi tài xế mất mạng hoặc tắt GPS; không để khách xem vị trí tài xế sau khi đơn hoàn thành.
- **Thông báo 4 vai trò theo 7 sự kiện**: Có đơn mới (Cửa hàng); Cửa hàng xác nhận (Khách hàng); Đơn sẵn sàng lấy (Tài xế); Tài xế nhận đơn (Khách hàng, cửa hàng); Tài xế đang giao (Khách hàng); Giao thành công (Khách hàng, cửa hàng); Có đơn bị hủy (Các bên liên quan).

---

## 3. Phạm vi MVP

Dự án được thực hiện độc lập trong **09 tuần (14/12/2026 - 19/02/2027)**, ưu tiên hoàn thiện luồng nghiệp vụ đầu-cuối (end-to-end) và các ràng buộc bảo mật, đồng thời và đối soát cốt lõi:

| Hạng mục | Cách xử lý trong MVP |
|---|---|
| Kiến trúc Backend | Modular Monolith (Spring Boot 4.2.0) chia gói rõ theo miền nghiệp vụ, đảm bảo giao dịch nhất quán trên 21 bảng |
| Cơ sở dữ liệu | PostgreSQL 18.1 (`fastfood_delivery`, 21 bảng) kèm ràng buộc chống xung đột, chống trùng thanh toán, đối soát COD và kiểm tra tọa độ |
| Ứng dụng Client | 1 Web Portal (`RESTAURANT` & `ADMIN` trên Vercel) và 2 ứng dụng Mobile riêng (`mobile/customer-app` và `mobile/driver-app`) |
| Bản đồ & Định vị | Kết hợp khoảng cách chim bay, tuyến đường/ETA thực tế, nhập địa chỉ thủ công, gửi vị trí định kỳ và ẩn vị trí sau giao xong |
| Triển khai Cloud | Backend triển khai trên **Render**, Web Frontend triển khai trên **Vercel** |

---

## 4. Kiến trúc

Toàn bộ ứng dụng client (`Web` và 2 app `Mobile`) giao tiếp với `Backend API` qua **RESTful JSON** kèm header `Authorization: Bearer <JWT>`. Backend đóng vai trò trung tâm kiểm tra chữ ký token, xác thực vai trò/quyền sở hữu dữ liệu và làm việc trực tiếp với **PostgreSQL 18.1**.

```mermaid
flowchart LR
    WEB["Web Portal (RESTAURANT / ADMIN - Vercel)"] -->|"HTTPS + Bearer JWT"| API["Spring Boot API :8080 (Render)"]
    CUST["Customer App (Mobile)"] -->|"HTTPS + Bearer JWT"| API
    DRV["Driver App (Mobile)"] -->|"HTTPS + Bearer JWT"| API
    API -->|"Spring Data JPA / JDBC (ddl-auto: validate)"| PG[("PostgreSQL 18.1: fastfood_delivery (21 tables)")]
```

### Danh sách module nội bộ (`backend`)

| Package / Module | Trách nhiệm |
|---|---|
| `common` | Chuẩn hóa phản hồi JSON `ApiResponse<T>` và bộ xử lý ngoại lệ tập trung |
| `config` | Cấu hình `SecurityConfig` (stateless session, CORS, `BCryptPasswordEncoder`) |
| `security` | `JwtTokenProvider` (sinh và xác thực JWT) và `JwtAuthenticationFilter` |
| `module.auth` | Kiểm tra hệ thống (`/api/v1/health`), đăng nhập, đăng ký và cấp token |
| `module.user` | Quản lý người dùng, phân vai trò, sổ địa chỉ/nhập tay, hồ sơ tài xế, thu nhập & đối soát COD |
| `module.restaurant` | Quản lý nhà hàng, giờ mở cửa, bán kính/khu vực, danh mục, món ăn, topping & tồn kho |
| `module.order` | Đặt đơn, mã giảm giá, tính tổng tiền/phí ship, máy trạng thái đơn, thanh toán idempotent, hoàn tiền & giao nhận |
| `module.interaction` | Thông báo 7 sự kiện cho 4 vai trò, đánh giá, phát hiện bất thường và hỗ trợ/sự cố |

### Quyết định kiến trúc chính

| Mã | Quyết định |
|---|---|
| D01 | Modular Monolith với Spring Boot 4.2.0 trên Java 17, giữ giao dịch toàn vẹn và dễ triển khai độc lập |
| D02 | Tách riêng 2 app Mobile (`mobile/customer-app` và `mobile/driver-app`) cùng 1 Web Portal (`web/`) |
| D03 | Xác thực stateless bằng JWT (JJWT 0.12.6, HMAC-SHA), kiểm tra vai trò và quyền sở hữu ở tầng Backend |
| D04 | Áp dụng khóa giao dịch/phiên bản (`version`) khi nhận/sửa/hủy đơn và trừ tồn kho suất cuối; dùng `idempotency_key` chống thanh toán trùng |
| D05 | Chuẩn hóa toàn bộ JSON trả về theo cấu trúc `ApiResponse<T>` (`success`, `code`, `message`, `data`, `timestamp`) |

---

## 5. Tech stack

| Thành phần | Công nghệ sử dụng |
|---|---|
| **Backend** | Java 17, Spring Boot 4.2.0, Spring Web, Spring Security, Spring Data JPA (Hibernate 7), JJWT 0.12.6, Lombok |
| **Database** | PostgreSQL 18.1 (`fastfood_delivery`, 21 bảng) |
| **Web Frontend** | React / Vite (triển khai trên Vercel) |
| **Mobile Apps** | 2 ứng dụng riêng biệt: `mobile/customer-app` (Khách hàng) và `mobile/driver-app` (Tài xế) |
| **Build & Quản lý mã nguồn** | Maven Wrapper (`mvnw` 3.9.9), Git & GitHub |
| **Triển khai** | Render (Backend Web Service), Vercel (Web Frontend) |

---

## 6. Cấu trúc repository

```text
du-an-thuc-tap-giao-do-an/
├── backend/                                      # Dịch vụ REST API trung tâm (Spring Boot 4.2.0)
│   ├── src/main/java/com/rikkei/fastfood/
│   │   ├── common/                               # Chuẩn phản hồi ApiResponse<T> & xử lý lỗi chung
│   │   ├── config/                               # SecurityConfig (JWT stateless, BCrypt)
│   │   ├── security/                             # JwtTokenProvider, JwtAuthenticationFilter
│   │   └── module/                               # Các module nghiệp vụ (auth, user, restaurant, order, interaction)
│   ├── src/main/resources/
│   │   ├── application.yml                       # Cấu hình chung & active profile
│   │   ├── application-dev.yml                   # Cấu hình máy cá nhân (bỏ qua trong Git)
│   │   ├── application-dev.yml.example           # File cấu hình mẫu cho thành viên/môi trường mới
│   │   └── application-prod.yml                  # Cấu hình biến môi trường khi chạy trên Render
│   └── pom.xml
├── database/
│   ├── schema.sql                                # Script khởi tạo 21 bảng và ràng buộc khóa ngoại
│   └── seed.sql                                  # Script nạp dữ liệu mẫu kiểm thử
├── docs/                                         # Tài liệu đặc tả yêu cầu (SRS) và sơ đồ ERD
├── web/                                          # Ứng dụng Web cho Nhà hàng & Quản trị viên (Vercel)
├── mobile/
│   ├── customer-app/                             # Ứng dụng Mobile dành riêng cho Khách hàng
│   └── driver-app/                               # Ứng dụng Mobile dành riêng cho Tài xế
├── .gitignore
└── README.md
```

---

## 7. Bắt đầu nhanh

### Yêu cầu môi trường

- **JDK 17**
- **PostgreSQL 18.1** đang chạy tại `localhost:5432`
- Git

### Bước 1: Khởi tạo cơ sở dữ liệu (21 bảng và ràng buộc vận hành)

1. Tạo database tên `fastfood_delivery` trong PostgreSQL 18.1.
2. Chạy `database/schema.sql` để khởi tạo 21 bảng (bao gồm bảng `users` với 10 cột: `id`, `full_name`, `email`, `phone`, `password_hash`, `role`, `status`, `avatar_url`, `created_at`, `updated_at`) và chạy `database/seed.sql` để nạp dữ liệu mẫu.
3. Đảm bảo cơ sở dữ liệu có đầy đủ các cột, ràng buộc và chỉ mục phục vụ kế hoạch vận hành:
   - Trên `orders`: cột `version` chống sửa/xác nhận/hủy đơn xung đột, `is_manual_address`, `delivery_lat`, `delivery_lng`, `delivery_otp` và chỉ mục theo `(restaurant_id, status)`.
   - Trên bảng giao dịch thanh toán: cột `idempotency_key` có ràng buộc `UNIQUE` để không cộng tiền hay ghi nhận thanh toán trùng hai lần.
   - Trên hồ sơ tài xế: cột theo dõi tiền thu hộ COD đang giữ (`cod_holding_amount`) phục vụ tách thu nhập và đối soát nộp lại tiền.
   - Trên bảng tọa độ/vị trí: ràng buộc kiểm tra tọa độ hợp lệ (`latitude` từ -90 đến 90, `longitude` từ -180 đến 180) và chỉ mục truy vấn theo tài xế.
   - Trên tồn kho món ăn & nhận đơn: kiểm tra/trừ tồn kho an toàn không âm khi đặt suất cuối và khóa giao dịch khi tài xế nhận đơn để tránh một đơn có hai người giao.

### Bước 2: Cấu hình và chạy Backend (Local)

```powershell
cd D:\DuAnThucTap\backend
Copy-Item src\main\resources\application-dev.yml.example src\main\resources\application-dev.yml
```

Mở `src/main/resources/application-dev.yml`, thay `CHANGE_ME` bằng mật khẩu tài khoản `postgres` trên máy bạn, sau đó khởi động server:

```powershell
.\mvnw.cmd spring-boot:run
```

### Bước 3: Kiểm tra hoạt động

Mở trình duyệt hoặc chạy lệnh PowerShell ở một tab Terminal khác:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/health"
```

### Triển khai lên Render (Backend) và Vercel (Web)

- **Backend trên Render**:
  1. Khởi tạo PostgreSQL và thực thi `database/schema.sql` + `database/seed.sql` cùng các ràng buộc/chỉ mục vận hành.
  2. Tạo **Web Service** trỏ tới repo này với **Root Directory** là `backend`, **Build Command**: `./mvnw clean package -DskipTests`, **Start Command**: `java -Dspring.profiles.active=prod -jar target/*.jar`.
  3. Khai báo các biến môi trường: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `APP_JWT_SECRET`, `APP_JWT_EXPIRATION_MS=86400000`.
- **Web Frontend trên Vercel**:
  1. Import repo vào **Vercel** và đặt **Root Directory** là `web`.
  2. Khai báo biến môi trường `VITE_API_BASE_URL=https://<ten-service>.onrender.com/api/v1`.

---

## 8. Quy ước phát triển

- **Chiến lược nhánh Git**:
  - `main`: Nhánh ổn định, chứa mã nguồn đã kiểm thử và sẵn sàng demo/deploy.
  - `feat/<ten-tinh-nang>`: Nhánh phát triển từng tính năng hoặc module mới (ví dụ: `feat/backend-base-project`, `feat/auth-login`).
  - `docs/<noi-dung>`: Nhánh cập nhật tài liệu đặc tả, thiết kế cơ sở dữ liệu.
- **Quy ước Commit**: Sử dụng tiền tố rõ ràng (`chore(...)`, `feat(...)`, `fix(...)`, `docs(...)`).
- **Chuẩn API & Database**: JSON trả về dùng `camelCase`, cột PostgreSQL dùng `snake_case` và ánh xạ tường minh qua `@Column(name = "...")`.

---

## 9. Kiểm thử

- **Kiểm thử biên dịch & khởi động**: Chạy `.\mvnw.cmd test-compile` và `.\mvnw.cmd spring-boot:run` để đảm bảo Hibernate `ddl-auto: validate` khớp hoàn toàn với schema PostgreSQL 18.1.
- **Kiểm thử phân quyền & đồng thời**: Kiểm thử truy cập trái quyền theo từng vai trò, gửi trùng yêu cầu thanh toán (`idempotency_key`), tranh chấp nhận đơn giữa 2 tài xế, mua suất cuối cùng và xác nhận/hủy đơn đồng thời.
- **Kiểm thử API**: Sử dụng Postman hoặc `Invoke-RestMethod` kiểm tra các endpoint công khai (`/api/v1/health`, `/api/v1/auth/**`) và các endpoint yêu cầu `Authorization: Bearer <token>`.

---

## 10. Bảo mật và quyền riêng tư

- **Mật khẩu**: Băm một chiều bằng `BCryptPasswordEncoder` trước khi lưu xuống cột `password_hash`; không bao giờ trả về mật khẩu trong JSON.
- **Token xác thực**: JWT ký bằng khóa bí mật HMAC-SHA (`APP_JWT_SECRET`), có thời hạn hết hạn rõ ràng (`expiration-ms`).
- **Quyền riêng tư vị trí**: Chỉ chia sẻ tọa độ tài xế khi đơn đang trong quá trình giao và ngừng cho khách xem vị trí tài xế ngay sau khi đơn hoàn thành.
- **Bảo mật cấu hình**: Tuyệt đối không commit file `.env`, `application-dev.yml` chứa mật khẩu thật hoặc khóa bí mật lên repository công khai.

---

## 11. Lộ trình

- **Tuần 1 (14/12/2026 - 20/12/2026)**: Hoàn thiện SRS, thiết kế 21 bảng ERD, dựng khung Base Backend (`Spring Boot` + `PostgreSQL` + `JWT`), chuẩn hóa repository và bổ sung ràng buộc DB/kế hoạch.
- **Tuần 2 - 3**: Hoàn thiện module Xác thực (`CUSTOMER`, `RESTAURANT`, `DRIVER`, `ADMIN`), quản lý người dùng, địa chỉ/nhập tay, tọa độ GPS, nhà hàng, thực đơn & tồn kho.
- **Tuần 4 - 6**: Phát triển tìm kiếm/lọc/sắp xếp/gợi ý, đặt đơn, đơn tối thiểu, mã giảm giá, tính tổng tiền/phí ship, máy trạng thái đơn, thanh toán idempotent/hoàn tiền/đối soát COD & điều phối tài xế.
- **Tuần 7 - 8**: Xây dựng tuyến đường/ETA, tối ưu nhiều đơn, phát hiện giao/đặt đơn bất thường, xác minh OTP/QR, ẩn vị trí sau giao xong, thông báo 7 sự kiện, đánh giá, Web Portal (`web/`) và 2 App Mobile (`customer-app`, `driver-app`).
- **Tuần 9 (đến 19/02/2027)**: Kiểm thử tích hợp toàn hệ thống, triển khai hoàn chỉnh lên Render & Vercel và nghiệm thu dự án.

---

## 12. Rủi ro và câu hỏi còn mở

- **Độ trễ khởi động (Cold Start) trên Render gói miễn phí**: Service có thể nghỉ sau một thời gian không có request, khiến lần gọi đầu tiên mất thêm vài chục giây; cần truy cập làm nóng service trước các buổi demo.
- **Đồng bộ trạng thái thời gian thực & chi phí bản đồ**: Cần cân đối tần suất gửi vị trí định kỳ của tài xế, xử lý mất mạng/tắt GPS và tối ưu số lần gọi API bản đồ giữa lọc khoảng cách chim bay với tính tuyến đường thực tế.

---

## 13. Tài liệu

- `docs/SRS.md`: Tài liệu đặc tả yêu cầu phần mềm (Software Requirements Specification).
- `docs/erd.drawio`: Sơ đồ thực thể liên kết (ERD) 21 bảng của hệ thống.
- `database/schema.sql`: Mã nguồn DDL khởi tạo cơ sở dữ liệu `fastfood_delivery` (21 bảng).
- `database/seed.sql`: Dữ liệu mẫu phục vụ phát triển và kiểm thử.

---

## 14. Đóng góp

1. Tạo nhánh mới từ `main` hoặc nhánh phát triển hiện hành theo quy ước `feat/<ten-tinh-nang>`.
2. Đảm bảo biên dịch sạch (`.\mvnw.cmd test-compile`) và không chứa thông tin nhạy cảm trước khi commit.
3. Tạo Pull Request kèm mô tả rõ phạm vi thay đổi trước khi gộp vào `main`.

---

## 15. Đội ngũ

| Thành viên | Vai trò | Phạm vi phụ trách |
|---|---|---|
| **Nguyễn Đức Bình** | Full-stack Developer (Thực hiện độc lập) | Phân tích thiết kế hệ thống (SRS, ERD 21 bảng), phát triển Backend (Spring Boot), Web Portal, 2 App Mobile (`customer-app`, `driver-app`) và triển khai Render/Vercel |

- **Đơn vị thực tập**: Rikkei Education (Lớp PM28.11)
- **Thời gian thực hiện**: 14/12/2026 - 19/02/2027
- **Repository**: `https://github.com/nguyenducbinh16/du-an-thuc-tap-giao-do-an`
