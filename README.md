# Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng

> Nền tảng đặt và giao thức ăn nhanh trực tuyến theo kiến trúc **Microservices** kết nối **Khách hàng**, **Nhà hàng đối tác**, **Tài xế giao hàng** và **Quản trị viên hệ thống** trên cơ sở dữ liệu PostgreSQL 18.1 (21 bảng), phân quyền chặt chẽ và sẵn sàng triển khai trên Render và Vercel.

![Status](https://img.shields.io/badge/status-auth--user--service%20Ready-brightgreen) ![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18.1-4169E1?logo=postgresql) ![JWT](https://img.shields.io/badge/Auth-JWT%20Stateless-orange) ![Deploy](https://img.shields.io/badge/Deploy-Render%20%2B%20Vercel-black)

## Mục lục

* [1. Giới thiệu](#1-gi%E1%BB%9Bi-thi%E1%BB%87u)
* [2. Tính năng chính](#2-t%C3%ADnh-n%C4%83ng-ch%C3%ADnh)
* [3. Phạm vi MVP](#3-ph%E1%BA%A1m-vi-mvp)
* [4. Kiến trúc Microservices](#4-ki%E1%BA%BFn-tr%C3%BAc-microservices)
* [5. Tech stack](#5-tech-stack)
* [6. Cấu trúc repository](#6-c%E1%BA%A5u-tr%C3%BAc-repository)
* [7. Bắt đầu nhanh](#7-b%E1%BA%AFt-%C4%91%E1%BA%A7u-nhanh)
* [8. Quy ước phát triển](#8-quy-%C6%B0%E1%BB%9Bc-ph%C3%A1t-tri%E1%BB%83n)
* [9. Kiểm thử](#9-ki%E1%BB%83m-th%E1%BB%AD)
* [10. Bảo mật và quyền riêng tư](#10-b%E1%BA%A3o-m%E1%BA%ADt-v%C3%A0-quy%E1%BB%81n-ri%C3%AAng-t%C6%B0)
* [11. Lộ trình](#11-l%E1%BB%99-tr%C3%ACnh)
* [12. Rủi ro và câu hỏi còn mở](#12-r%E1%BB%A7i-ro-v%C3%A0-c%C3%A2u-h%E1%BB%8Fi-c%C3%B2n-m%E1%BB%9F)
* [13. Tài liệu](#13-t%C3%A0i-li%E1%BB%87u)
* [14. Đóng góp](#14-%C4%91%C3%B3ng-g%C3%B3p)
* [15. Đội ngũ](#15-%C4%91%E1%BB%99i-ng%C5%A9)

---

## 1. Giới thiệu

**Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng** số hóa toàn bộ quy trình từ khâu tìm kiếm món ăn, đặt đơn, nhà hàng tiếp nhận chế biến, điều phối tài xế giao nhận cho tới thanh toán, đánh giá và đối soát vận hành.

Hành trình xử lý một đơn hàng trên hệ thống:

```text
Khách đặt món (CUSTOMER) -> Nhà hàng xác nhận & chuẩn bị (RESTAURANT) -> Tài xế nhận & giao (DRIVER) -> Hoàn tất & Đánh giá
```

* **Repository:** `https://github.com/nguyenducbinh16/du-an-thuc-tap-giao-do-an.git`
* **Nhánh hiện tại:** `feat/backend-base-project`

### Vai trò người dùng

| Vai trò | Mã vai trò (`role`) | Cách đăng nhập và phạm vi hoạt động |
| --- | --- | --- |
| Khách hàng | `CUSTOMER` | Đăng nhập qua `customer-app` bằng email/mật khẩu (JWT). Tìm kiếm nhà hàng & món ăn, nhập địa chỉ thủ công hoặc GPS, đặt đơn, áp dụng mã giảm giá, theo dõi đơn, xác nhận giao hàng và đánh giá |
| Nhà hàng | `RESTAURANT` | Đăng nhập cổng Web Portal qua JWT. Quản lý hồ sơ quán, khung giờ hoạt động, danh mục, thực đơn/món ăn/topping, tồn kho, tiếp nhận và xử lý đơn hàng |
| Tài xế | `DRIVER` | Đăng nhập qua `driver-app` bằng JWT. Quản lý hồ sơ tài xế, bật/tắt trạng thái online (`is_online`), cập nhật vị trí GPS (`current_lat`, `current_lng`, `last_location_at`), nhận đơn, xác minh OTP/QR, đối soát COD và xem thu nhập |
| Quản trị viên | `ADMIN` | Đăng nhập cổng Web Admin qua JWT. Kiểm duyệt nhà hàng/tài xế, quản lý người dùng, danh mục, khuyến mãi, xử lý đơn/giao hàng bất thường và giám sát hệ thống |

---

## 2. Tính năng chính

Hệ thống được phân tách thành **5 Microservices độc lập** theo đúng miền nghiệp vụ:

| # | Microservice | Port | Trạng thái | Trách nhiệm chính |
| --- | --- | :---: | :---: | :--- |
| 1 | `auth-user-service` | `8081` | **Đã hoàn thiện & đẩy Git (`feat/backend-base-project`)** | Đăng ký, đăng nhập, đổi mật khẩu, đăng xuất JWT stateless (`CUSTOMER`, `RESTAURANT`, `DRIVER`, `ADMIN`), kiểm tra quyền sở hữu tài nguyên, quản lý hồ sơ (`GET/PUT /api/v1/users/me`), sổ địa chỉ (`GET/POST/DELETE /api/v1/users/me/addresses` với cờ `isManualAddress` & kiểm tra tọa độ GPS), trạng thái tài xế (`GET/PUT /api/v1/drivers/me/status`), cập nhật vị trí GPS (`PATCH /api/v1/drivers/me/location`), ví/thu nhập & đối soát COD |
| 2 | `restaurant-service` | `8082` | đã triển khai | Quản lý nhà hàng, khung giờ mở cửa, bán kính/khu vực giao, danh mục, món ăn, topping, kiểm soát tồn kho (trừ/khóa suất cuối) & tìm kiếm/lọc/sắp xếp/gợi ý |
| 3 | `order-payment-service` | `8083` | Chưa triển khai | Tính khoảng cách/phí ship, kiểm tra đơn tối thiểu & mã giảm giá, tính tổng tiền, máy trạng thái đơn (`version` chống xung đột), thanh toán COD/online, `idempotency_key` chống thanh toán trùng & hoàn tiền |
| 4 | `dispatch-tracking-service` | `8084` | Chưa triển khai | Tìm tài xế gần nhất & phân phối đơn, khóa giao dịch tránh 1 đơn có 2 tài xế, giới hạn thời gian nhận/giao đơn, tuyến đường & ETA, tối ưu nhiều đơn, phát hiện giao hàng bất thường, xác minh OTP/QR, cập nhật vị trí định kỳ/mất mạng & ẩn vị trí sau khi đơn hoàn thành |
| 5 | `interaction-admin-service` | `8085` | Chưa triển khai | Đẩy/lưu thông báo 7 sự kiện cho 4 vai trò, đánh giá cửa hàng & tài xế, phát hiện đơn bất thường, báo cáo sự cố, phê duyệt đối tác & giám sát hệ thống |

### Danh sách API đã triển khai trên `auth-user-service` (`http://localhost:8081`)

| Nhóm | Method | Endpoint | Quyền | Mô tả |
| :--- | :--- | :--- | :---: | :--- |
| Health | `GET` | `/api/v1/health` | Public | Kiểm tra trạng thái hoạt động của `auth-user-service` |
| Auth | `POST` | `/api/v1/auth/register` | Public | Đăng ký tài khoản mới |
| Auth | `POST` | `/api/v1/auth/login` | Public | Đăng nhập, trả về JWT token (`data.token`) |
| Auth | `POST` | `/api/v1/auth/change-password` | Bearer Token | Đổi mật khẩu tài khoản hiện tại |
| Auth | `POST` | `/api/v1/auth/logout` | Public / Bearer | Đăng xuất stateless JWT (trả `200 OK`, client xóa token phía client) |
| User | `GET` | `/api/v1/users/me` | Bearer Token | Xem thông tin hồ sơ người dùng hiện tại |
| User | `PUT` | `/api/v1/users/me` | Bearer Token | Cập nhật thông tin hồ sơ (`fullName`, `phone`, `avatarUrl`) |
| Address | `GET` | `/api/v1/users/me/addresses` | Bearer Token | Lấy danh sách địa chỉ giao hàng (ưu tiên `isDefault = true`) |
| Address | `POST` | `/api/v1/users/me/addresses` | Bearer Token | Thêm địa chỉ mới (hỗ trợ `isManualAddress`, kiểm tra GPS `[-90, 90]` / `[-180, 180]`) |
| Address | `DELETE` | `/api/v1/users/me/addresses/{id}` | Bearer Token | Xóa địa chỉ theo `id` (kiểm tra quyền sở hữu `user_id`) |
| Driver | `GET` | `/api/v1/drivers/me/status` | `ROLE_DRIVER` | Xem trạng thái `isOnline`, xe, tọa độ GPS và thống kê đơn/COD (`driver_profiles`) |
| Driver | `PUT` | `/api/v1/drivers/me/status` | `ROLE_DRIVER` | Bật/tắt `isOnline`, cập nhật thông tin xe & tọa độ GPS (`last_location_at`) |
| Driver | `PATCH` | `/api/v1/drivers/me/location` | `ROLE_DRIVER` | Cập nhật vị trí GPS (`current_lat`, `current_lng`) và thời điểm `last_location_at` |

### Thuật toán và chức năng phía Tài xế (`DRIVER`)

| STT | Thuật toán / Chức năng | Chức năng |
| --- | --- | --- |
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
| 15 | Quản lý trạng thái tài xế | Bật/tắt `isOnline`, cập nhật vị trí GPS (`PATCH /api/v1/drivers/me/location`) và xác định trạng thái rảnh/nhận đơn/giao hàng. |

### Thuật toán và chức năng phía Khách hàng (`CUSTOMER`)

| STT | Thuật toán / Chức năng | Chức năng |
| --- | --- | --- |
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

* **Phân quyền sở hữu tài nguyên**: Khách hàng không được truy cập API quản lý cửa hàng; cửa hàng không được xem/sửa đơn hàng của cửa hàng khác; tài xế chỉ được xem đơn được phân công; quản trị viên quản lý theo chính sách hệ thống.
* **Thanh toán, hoàn tiền & đối soát COD**: COD thu tiền khi nhận hàng; thanh toán online kiểm tra kết quả giao dịch; thanh toán thất bại không ghi nhận đã thanh toán; dùng `idempotency_key` chống thanh toán trùng để không cộng tiền hai lần; xác định điều kiện hoàn tiền khi hủy đơn; mã giảm giá không vượt giới hạn sử dụng; tách tiền hàng và tiền công tài xế; đối soát việc tài xế nộp lại tiền thu hộ COD.
* **Xử lý tranh chấp đồng thời**: Ngăn cả hai tài xế cùng nhận một đơn hoặc một đơn có hai người giao; ngăn dữ liệu đơn hàng bị sai khi hai thiết bị cùng chỉnh sửa hoặc cửa hàng xác nhận cùng lúc khách yêu cầu hủy; xử lý an toàn khi hai khách cùng mua món cuối cùng hoặc khách bấm thanh toán nhiều lần.
* **GPS, khoảng cách & quyền riêng tư vị trí**: Cho phép khách nhập địa chỉ thủ công (`isManualAddress`) nếu không lấy được GPS; kiểm tra tọa độ GPS hợp lệ; cập nhật tọa độ & `last_location_at` của tài xế; phân biệt khoảng cách đường chim bay và khoảng cách đường đi thực tế; tính phí giao hàng theo chính sách thống nhất; cập nhật vị trí tài xế định kỳ tiết kiệm tài nguyên; xử lý khi tài xế mất mạng hoặc tắt GPS; không để khách xem vị trí tài xế sau khi đơn hoàn thành.
* **Thông báo 4 vai trò theo 7 sự kiện**: Có đơn mới (Cửa hàng); Cửa hàng xác nhận (Khách hàng); Đơn sẵn sàng lấy (Tài xế); Tài xế nhận đơn (Khách hàng, cửa hàng); Tài xế đang giao (Khách hàng); Giao thành công (Khách hàng, cửa hàng); Có đơn bị hủy (Các bên liên quan).

---

## 3. Phạm vi MVP

Dự án được thực hiện độc lập trong **09 tuần (14/12/2026 – 19/02/2027)**, ưu tiên hoàn thiện luồng nghiệp vụ đầu-cuối (end-to-end) và các ràng buộc bảo mật, đồng thời, đối soát cốt lõi:

| Hạng mục | Cách xử lý trong MVP |
| --- | --- |
| Kiến trúc Backend | **Microservices** gồm 5 service độc lập (Spring Boot 4.2.0, JDK 17), giao tiếp qua REST/HTTP nội bộ và sự kiện nhẹ |
| Cơ sở dữ liệu | PostgreSQL 18.1 (`fastfood_delivery`, 21 bảng) phân tách quyền sở hữu bảng theo từng service với `spring.jpa.hibernate.ddl-auto: validate` kèm ràng buộc chống xung đột, chống trùng thanh toán, đối soát COD & kiểm tra tọa độ |
| Ứng dụng Client | 1 Web Portal (`RESTAURANT` & `ADMIN` trên Vercel) và 2 ứng dụng Mobile riêng (`mobile/customer-app` và `mobile/driver-app`) |
| Bản đồ & Định vị | Kết hợp khoảng cách chim bay, tuyến đường/ETA thực tế, nhập địa chỉ thủ công, gửi vị trí định kỳ và ẩn vị trí sau giao xong |
| Triển khai Cloud | Mỗi Microservice triển khai thành Web Service riêng trên **Render**, Web Frontend triển khai trên **Vercel** |

---

## 4. Kiến trúc Microservices

Toàn bộ ứng dụng client (`Web` và 2 app `Mobile`) giao tiếp với các Microservice qua **RESTful JSON** kèm header `Authorization: Bearer <JWT>`. Mỗi service chịu trách nhiệm xác thực token bằng `APP_JWT_SECRET`, kiểm tra vai trò/quyền sở hữu dữ liệu và quản lý riêng nhóm bảng thuộc miền nghiệp vụ của mình (không truy vấn chéo bảng trực tiếp).

```mermaid
flowchart LR
    WEB["Web Portal (RESTAURANT / ADMIN - Vercel)"] -->|"HTTPS + Bearer JWT"| AUTH["auth-user-service (:8081)"]
    CUST["Customer App (Mobile)"] -->|"HTTPS + Bearer JWT"| REST["restaurant-service (:8082)"]
    DRV["Driver App (Mobile)"] -->|"HTTPS + Bearer JWT"| ORD["order-payment-service (:8083)"]
    WEB --> ORD
    CUST --> ORD
    DRV --> DISP["dispatch-tracking-service (:8084)"]
    ORD <-->|"REST / Events"| REST
    ORD <-->|"REST / Events"| DISP
    ORD -->|"Events"| INT["interaction-admin-service (:8085)"]
    DISP -->|"Events"| INT
    AUTH --> PG[("PostgreSQL 18.1 (21 tables - isolated by domain)")]
    REST --> PG
    ORD --> PG
    DISP --> PG
    INT --> PG
```

### Quyết định kiến trúc chính

| Mã | Quyết định |
| --- | --- |
| D01 | Chia thành **5 Microservices gọn & sát nghiệp vụ** (`auth-user`, `restaurant`, `order-payment`, `dispatch-tracking`, `interaction-admin`) để cá nhân triển khai kịp trong 9 tuần |
| D02 | Tách riêng 2 app Mobile (`mobile/customer-app` và `mobile/driver-app`) cùng 1 Web Portal (`web/`) |
| D03 | Xác thực stateless bằng JWT (JJWT 0.12.6, HMAC-SHA), kiểm tra vai trò và quyền sở hữu ở từng service |
| D04 | Xử lý giao dịch phân tán theo trạng thái trung gian (đơn chờ giữ món/thanh toán, lỗi thì hoàn tiền/nhả giữ rõ ràng); dùng `version` và `idempotency_key` chống xung đột & trùng lặp |
| D05 | Chuẩn hóa toàn bộ JSON trả về theo cấu trúc `ApiResponse<T>` (`success`, `code`, `message`, `data`, `timestamp`) và dùng `spring.jpa.hibernate.ddl-auto: validate` |

---

## 5. Tech stack

| Thành phần | Công nghệ sử dụng |
| --- | --- |
| **Backend (5 Services)** | Java 17, Spring Boot 4.2.0, Spring Web, Spring Security, Spring Data JPA (Hibernate 7), JJWT 0.12.6, Lombok |
| **Database** | PostgreSQL 18.1 (`fastfood_delivery`, 21 bảng phân vùng sở hữu theo service) |
| **Web Frontend** | React / Vite (triển khai trên Vercel) |
| **Mobile Apps** | 2 ứng dụng riêng biệt: `mobile/customer-app` (Khách hàng) và `mobile/driver-app` (Tài xế) |
| **Build & Quản lý mã nguồn** | Maven Wrapper (`mvnw.cmd` 3.9.9), Git & GitHub |
| **Triển khai** | Render (Backend Web Services), Vercel (Web Frontend) |

---

## 6. Cấu trúc repository

```text
du-an-thuc-tap-giao-do-an/
├── services/                                     # Hệ thống 5 Microservices (Spring Boot 4.2.0, Java 17)
│   ├── auth-user-service/                        # [Port 8081 - Đã hoàn thiện] Auth, User, Address, Driver status & GPS
│   │   ├── pom.xml
│   │   ├── mvnw.cmd
│   │   └── src/main/java/com/rikkei/authuser/
│   │       ├── auth/                           # Register, Login, Change Password, Logout
│   │       ├── common/                         # ApiResponse & xử lý chung
│   │       ├── config/                         # SecurityConfig, JWT filter & provider
│   │       ├── driver/                         # DriverProfile, status & GPS location APIs
│   │       └── user/                           # User profile & sổ địa chỉ giao hàng
│   ├── restaurant-service/                       # [Port 8082 - Đã hoàn thiện] Nhà hàng, danh mục, món ăn, tồn kho & internal APIs
│   │   ├── pom.xml
│   │   ├── mvnw.cmd
│   │   └── src/main/java/com/rikkei/restaurant/
│   │       ├── controller/                     # Restaurant, Category, Product, Inventory & Internal controllers
│   │       ├── dto/                            # Request/Response DTOs (basePrice, isAvailable, ...)
│   │       ├── entity/                         # JPA entities (Restaurant, Category, Product, Inventory)
│   │       ├── repository/                     # Spring Data JPA repositories
│   │       ├── security/                       # JwtService, JwtAuthenticationFilter (HS384 + JdbcTemplate userId fallback)
│   │       └── service/                        # Nghiệp vụ quán, thực đơn, tồn kho & reserve/release
│   ├── order-payment-service/                    # [Port 8083] Đơn hàng, voucher, phí ship, máy trạng thái, thanh toán
│   ├── dispatch-tracking-service/                # [Port 8084] Điều phối tài xế, tuyến đường/ETA, GPS, OTP/QR
│   └── interaction-admin-service/                # [Port 8085] Thông báo 7 sự kiện, đánh giá, sự cố, quản trị
├── database/
│   ├── schema.sql                                # Script khởi tạo 21 bảng và ràng buộc khóa ngoại
│   ├── seed.sql                                  # Script nạp dữ liệu mẫu kiểm thử
│   └── bosung.sql                                # Script SQL bổ sung ràng buộc PostgreSQL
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

* **JDK 17**
* **PostgreSQL 18.1** đang chạy tại `localhost:5432`
* Git

### Bước 1: Khởi tạo cơ sở dữ liệu (21 bảng và ràng buộc vận hành)

1. Tạo database tên `fastfood_delivery` trong PostgreSQL 18.1.
2. Chạy `database/schema.sql` để khởi tạo 21 bảng (bao gồm `users`, `user_addresses` 9 cột: `id`, `user_id`, `recipient_name`, `phone`, `address`, `latitude`, `longitude`, `is_default`, `created_at`; và `driver_profiles` 11 cột: `user_id` PK, `vehicle_plate`, `vehicle_type`, `is_online`, `current_lat`, `current_lng`, `last_location_at`, `rating_avg`, `completed_orders`, `cancelled_orders`, `cod_holding_amount`), chạy `database/seed.sql` và `database/bosung.sql`.
3. Đảm bảo cơ sở dữ liệu có đầy đủ các cột, ràng buộc và chỉ mục phục vụ kế hoạch vận hành:
   * Trên `orders`: cột `version` chống sửa/xác nhận/hủy đơn xung đột, `is_manual_address`, `delivery_lat`, `delivery_lng`, `delivery_otp` và chỉ mục theo `(restaurant_id, status)`.
   * Trên bảng giao dịch thanh toán (`payments`): cột `idempotency_key` có ràng buộc `UNIQUE` để không cộng tiền hay ghi nhận thanh toán trùng hai lần.
   * Trên hồ sơ tài xế (`driver_profiles`): cột `cod_holding_amount` theo dõi tiền thu hộ COD đang giữ, `is_online`, `current_lat`, `current_lng`, `last_location_at`.
   * Trên bảng tọa độ/vị trí (`driver_locations`): ràng buộc kiểm tra tọa độ hợp lệ (`latitude` từ -90 đến 90, `longitude` từ -180 đến 180) và chỉ mục truy vấn theo tài xế.
   * Trên tồn kho món ăn & nhận đơn: kiểm tra/trừ tồn kho an toàn không âm khi đặt suất cuối và khóa giao dịch khi tài xế nhận đơn để tránh một đơn có hai người giao.

### Bước 2: Chạy `auth-user-service` trên Local (Port `8081`)

```powershell
Set-Location "D:\DuAnThucTap\services\auth-user-service"
.\mvnw.cmd spring-boot:run
```

### Bước 3: Kiểm tra hoạt động & ví dụ Request Body (Postman)

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/v1/health"
```

* **Thêm địa chỉ (`POST http://localhost:8081/api/v1/users/me/addresses`)**:
  ```json
  {
    "recipientName": "Nguyen Duc Binh",
    "phone": "0912345678",
    "address": "123 Tran Phu, Ha Dong, Ha Noi",
    "isManualAddress": true,
    "latitude": 20.9721,
    "longitude": 105.7782,
    "isDefault": true
  }
  ```
* **Bật/tắt trạng thái tài xế (`PUT http://localhost:8081/api/v1/drivers/me/status`)**:
  ```json
  {
    "isOnline": true,
    "latitude": 20.9721,
    "longitude": 105.7782,
    "vehiclePlate": "29H1-12345",
    "vehicleType": "MOTORBIKE"
  }
  ```
* **Cập nhật vị trí GPS tài xế (`PATCH http://localhost:8081/api/v1/drivers/me/location`)**:
  ```json
  {
    "latitude": 20.9750,
    "longitude": 105.7810
  }
  ```

### Triển khai lên Render (Backend) và Vercel (Web)

* **Các Microservices trên Render**:
  1. Khởi tạo PostgreSQL và thực thi `database/schema.sql`, `database/seed.sql`, `database/bosung.sql`.
  2. Tạo **Web Service** riêng cho từng service trong `services/<ten-service>`, **Build Command**: `./mvnw clean package -DskipTests`, **Start Command**: `java -Dspring.profiles.active=prod -jar target/*.jar`.
  3. Khai báo các biến môi trường: `PORT`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `APP_JWT_SECRET`, `APP_JWT_EXPIRATION_MS=86400000`, và URL các service liên quan khi gọi chéo nội bộ.
* **Web Frontend trên Vercel**:
  1. Import repo vào **Vercel** và đặt **Root Directory** là `web`.
  2. Khai báo biến môi trường trỏ tới các endpoint service trên Render (`VITE_API_BASE_URL` hoặc URL từng service tương ứng).

---

## 8. Quy ước phát triển

* **Chiến lược nhánh Git**:
  * `main`: Nhánh ổn định, chứa mã nguồn đã kiểm thử và sẵn sàng demo/deploy.
  * `feat/<ten-tinh-nang>` (hiện đang làm trên `feat/backend-base-project`): Nhánh phát triển từng tính năng hoặc service mới.
  * `docs/<noi-dung>`: Nhánh cập nhật tài liệu đặc tả, thiết kế cơ sở dữ liệu.
* **Quy ước Commit**: Sử dụng tiền tố rõ ràng (`chore(...)`, `feat(...)`, `fix(...)`, `docs(...)`).
* **Chuẩn API & Database**: JSON trả về dùng `camelCase`, cột PostgreSQL dùng `snake_case` và ánh xạ tường minh qua `@Column(name = "...")` với `spring.jpa.hibernate.ddl-auto: validate`. Không truy vấn chéo bảng trực tiếp giữa các service khác nhau.

---

## 9. Kiểm thử

* **Kiểm thử biên dịch & khởi động**: Chạy `.\mvnw.cmd test-compile` và `.\mvnw.cmd spring-boot:run` cho từng service để đảm bảo Hibernate `ddl-auto: validate` khớp hoàn toàn với schema PostgreSQL 18.1 (đã xác nhận thành công trên `auth-user-service` với `user_addresses` 9 cột và `driver_profiles` 11 cột).
* **Kiểm thử phân quyền & đồng thời**: Kiểm thử truy cập trái quyền theo từng vai trò (đã kiểm thử quyền `DRIVER`, auth/logout, sổ địa chỉ & vị trí GPS trên `auth-user-service`), gửi trùng yêu cầu thanh toán (`idempotency_key`), tranh chấp nhận đơn giữa 2 tài xế, mua suất cuối cùng và xác nhận/hủy đơn đồng thời.
* **Kiểm thử tích hợp liên-service**: Kiểm thử luồng đặt đơn từ `customer-app` -> `order-payment-service` -> `restaurant-service` -> `dispatch-tracking-service` -> `interaction-admin-service`, kèm timeout/xử lý lỗi khi một service phản hồi chậm.

---

## 10. Bảo mật và quyền riêng tư

* **Mật khẩu**: Băm một chiều bằng `BCryptPasswordEncoder` trước khi lưu xuống cột `password_hash`; không bao giờ trả về mật khẩu trong JSON.
* **Token xác thực**: JWT ký bằng khóa bí mật HMAC-SHA (`APP_JWT_SECRET`), dùng chung secret giữa các service để xác thực stateless.
* **Quyền riêng tư vị trí**: Chỉ chia sẻ tọa độ tài xế khi đơn đang trong quá trình giao và ngừng cho khách xem vị trí tài xế ngay sau khi đơn hoàn thành.
* **Bảo mật cấu hình**: Tuyệt đối không commit file `.env`, `application-dev.yml` chứa mật khẩu thật hoặc khóa bí mật lên repository công khai.

---

## 11. Lộ trình

* **Tuần 1 (14/12/2026 – 20/12/2026)**: Chốt kiến trúc 5 Microservices, ranh giới dữ liệu 21 bảng, hợp đồng API, bổ sung ràng buộc SQL trên PostgreSQL 18.1 và dựng khung base các service.
* **Tuần 2 – 3**: Hoàn thiện `auth-user-service` (port `8081`: JWT, auth/logout, hồ sơ, địa chỉ/GPS, trạng thái tài xế & cập nhật vị trí GPS — **đã xong & đẩy Git**) và triển khai tiếp `restaurant-service` (port `8082`: quán, giờ mở cửa, thực đơn, tồn kho, tìm kiếm/lọc/gợi ý).
* **Tuần 4 – 6**: Xây dựng `order-payment-service` (port `8083`: đặt đơn, voucher, phí ship, máy trạng thái `version`, `idempotency_key`, hoàn tiền, chống tranh chấp đồng thời).
* **Tuần 7 – 8**: Xây dựng `dispatch-tracking-service` (port `8084`: nhận đơn có khóa, ETA/tuyến đường, tối ưu nhiều đơn, OTP/QR, ẩn vị trí sau giao xong, xử lý mất GPS/mạng) và `interaction-admin-service` (port `8085`: thông báo 7 sự kiện, đánh giá, phát hiện bất thường, quản trị), đồng thời làm Web Portal & 2 App Mobile (`customer-app`, `driver-app`).
* **Tuần 9 (đến 19/02/2027)**: Triển khai từng service lên Render, Web lên Vercel, kiểm thử tích hợp liên-service, xử lý cold start và nghiệm thu dự án.

---

## 12. Rủi ro và câu hỏi còn mở

* **Độ trễ khởi động (Cold Start) trên Render gói miễn phí**: Khi chạy nhiều Web Service trên Render free tier, service có thể nghỉ sau một thời gian không có request, dễ gây timeout khi gọi chéo giữa các service; cần cấu hình timeout hợp lý và truy cập làm nóng service trước các buổi demo.
* **Giao dịch phân tán & đồng bộ dữ liệu**: Cần kiểm soát chặt trạng thái trung gian giữa `order-payment-service`, `restaurant-service` và `dispatch-tracking-service` để đảm bảo không sai lệch tồn kho, tiền thanh toán hay gán nhầm 2 tài xế cho cùng 1 đơn.

---

## 13. Tài liệu

* `docs/SRS.md`: Tài liệu đặc tả yêu cầu phần mềm (Software Requirements Specification).
* `docs/erd.drawio`: Sơ đồ thực thể liên kết (ERD) 21 bảng của hệ thống.
* `database/schema.sql`: Mã nguồn DDL khởi tạo cơ sở dữ liệu `fastfood_delivery` (21 bảng).
* `database/seed.sql`: Dữ liệu mẫu phục vụ phát triển và kiểm thử.
* `database/bosung.sql`: Script SQL bổ sung ràng buộc PostgreSQL.

---

## 14. Đóng góp

1. Tạo nhánh mới từ `main` hoặc nhánh phát triển hiện hành theo quy ước `feat/<ten-tinh-nang>`.
2. Đảm bảo biên dịch sạch (`.\mvnw.cmd test-compile`) và không chứa thông tin nhạy cảm trước khi commit.
3. Tạo Pull Request kèm mô tả rõ phạm vi thay đổi trước khi gộp vào `main`.

---

## 15. Đội ngũ

| Thành viên | Vai trò | Phạm vi phụ trách |
| --- | --- | --- |
| **Nguyễn Đức Bình** | Full-stack Developer (Thực hiện độc lập) | Phân tích thiết kế hệ thống (SRS, ERD 21 bảng), phát triển 5 Microservices (Spring Boot), Web Portal, 2 App Mobile (`customer-app`, `driver-app`) và triển khai Render/Vercel |

* **Đơn vị thực tập**: Rikkei Education (Lớp PM28.11)
* **Thời gian thực hiện**: 14/12/2026 – 19/02/2027
* **Repository**: `https://github.com/nguyenducbinh16/du-an-thuc-tap-giao-do-an`
* **Nhánh hiện tại**: `feat/backend-base-project`
