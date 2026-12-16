Set-Location "D:\DuAnThucTap"
$utf8 = [System.Text.UTF8Encoding]::new($false)

$part1 = @'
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
Vai trò người dùngVai tròMã vai trò (role)Cách đăng nhập và phạm vi hoạt độngKhách hàngCUSTOMERĐăng ký/đăng nhập bằng email và mật khẩu qua JWT. Tìm kiếm nhà hàng & món ăn, quản lý địa chỉ nhận hàng, đặt đơn, áp dụng ưu đãi, theo dõi đơn và đánh giáNhà hàngRESTAURANTĐăng nhập cổng Web Portal qua JWT. Quản lý hồ sơ quán, khung giờ hoạt động, danh mục, thực đơn/món ăn/topping, tiếp nhận và xử lý đơn hàngTài xếDRIVERĐăng nhập ứng dụng Mobile qua JWT. Quản lý hồ sơ tài xế, cập nhật trạng thái/vị trí, nhận đơn và xác nhận giao hàngQuản trị viênADMINĐăng nhập cổng Web Admin qua JWT. Kiểm duyệt nhà hàng/tài xế, quản lý người dùng, danh mục, khuyến mãi, xử lý sự cố và giám sát hệ thống2. Tính năng chínhHệ thống gồm 6 nhóm module nghiệp vụ chính:#ModuleNội dung1Xác thực và tài khoảnĐăng ký, đăng nhập, cấp và kiểm tra JWT stateless, phân quyền theo 4 vai trò (CUSTOMER, RESTAURANT, DRIVER, ADMIN)2Hồ sơ và địa chỉThông tin cá nhân, sổ địa chỉ giao hàng của khách, hồ sơ pháp lý/phương tiện và tọa độ hoạt động của tài xế3Nhà hàng và thực đơnHồ sơ nhà hàng, giờ mở cửa, danh mục, món ăn, biến thể/topping và trạng thái bán4Đơn hàng và thanh toánGiỏ hàng, tạo đơn hàng, tính phí giao hàng/khuyến mãi, vòng đời trạng thái đơn, phương thức thanh toán và giao dịch5Giao hàng và tương tácĐiều phối/nhận giao, theo dõi vị trí tài xế, thông báo, trao đổi/hỗ trợ, đánh giá và xử lý sự cố6Quản trị và vận hànhQuản lý người dùng, phê duyệt đối tác, cấu hình danh mục/khuyến mãi và giám sát hệ thốngBa luồng nghiệp vụ cốt lõiĐặt và giao đơn hàng: Khách hàng (CUSTOMER) chọn món từ nhà hàng đang mở cửa -> hệ thống kiểm tra tính hợp lệ, tính tổng tiền và tạo đơn -> nhà hàng (RESTAURANT) xác nhận và chuẩn bị -> tài xế (DRIVER) nhận đơn và giao tới địa chỉ -> hoàn tất đơn, thanh toán và đánh giá.Quản lý thực đơn và hoạt động nhà hàng: Chủ nhà hàng cấu hình khung giờ hoạt động, quản lý danh mục/món ăn/topping, bật/tắt trạng thái món và theo dõi đơn hàng theo ngày.Kiểm duyệt và điều hành hệ thống: Quản trị viên (ADMIN) duyệt hồ sơ đối tác mới, tạo chương trình khuyến mãi toàn sàn và xử lý các khiếu nại/sự cố phát sinh.Quy tắc nghiệp vụ chínhMọi thao tác thay đổi trạng thái đơn hàng phải tuân thủ đúng thứ tự vòng đời hợp lệ (PENDING -> CONFIRMED -> PREPARING -> DELIVERING -> COMPLETED hoặc CANCELLED).Đơn hàng chỉ được tạo từ các món đang ở trạng thái mở bán của nhà hàng đang hoạt động.Người dùng chỉ được thao tác trên dữ liệu thuộc quyền sở hữu hoặc vai trò được cấp phép.3. Phạm vi MVPDự án được thực hiện độc lập trong 09 tuần (14/12/2026 – 19/02/2027), ưu tiên hoàn thiện luồng nghiệp vụ đầu-cuối (end-to-end) và các ràng buộc bảo mật cốt lõi:Hạng mụcCách xử lý trong MVPKiến trúc BackendModular Monolith (Spring Boot 4.2.0) chia gói rõ theo miền nghiệp vụ, sẵn sàng tách service khi mở rộngCơ sở dữ liệuPostgreSQL 18.1 với 21 bảng chuẩn hóa (schema.sql) và bộ dữ liệu mẫu (seed.sql)Thanh toán trực tuyếnHỗ trợ thanh toán tiền mặt (COD) và mô phỏng cổng thanh toán trực tuyến theo giao dịch chuẩnBản đồ & Định vịLưu tọa độ kinh độ/vĩ độ và lịch sử vị trí tài xế trong PostgreSQL, hiển thị bản đồ phía clientTriển khai CloudBackend triển khai trên Render, Web Frontend triển khai trên Vercel4. Kiến trúcToàn bộ ứng dụng client (Web và Mobile) giao tiếp với Backend API qua RESTful JSON kèm header Authorization: Bearer <JWT>. Backend đóng vai trò trung tâm kiểm tra chữ ký token, xác thực vai trò/quyền sở hữu dữ liệu và làm việc trực tiếp với PostgreSQL 18.1.Mermaidflowchart LR
    WEB["Web Portal (React / Vercel)"] -->|"HTTPS + Bearer JWT"| API["Spring Boot API :8080 (Render)"]
    MOB["Mobile App (Customer / Driver)"] -->|"HTTPS + Bearer JWT"| API
    API -->|"Spring Data JPA / JDBC (ddl-auto: validate)"| PG[("PostgreSQL 18.1: fastfood_delivery")]
Danh sách module nội bộ (backend)Package / ModuleTrách nhiệmcommonChuẩn hóa phản hồi JSON ApiResponse<T> và bộ xử lý ngoại lệ tập trungconfigCấu hình SecurityConfig (stateless session, CORS, BCryptPasswordEncoder)securityJwtTokenProvider (sinh và xác thực JWT) và JwtAuthenticationFiltermodule.authKiểm tra hệ thống (/api/v1/health), đăng nhập, đăng ký và cấp tokenmodule.userQuản lý người dùng, phân vai trò (Role), sổ địa chỉ và hồ sơ tài xếmodule.restaurantQuản lý nhà hàng, giờ mở cửa, danh mục, món ăn và tùy chọn/toppingmodule.orderQuản lý giỏ hàng, đặt đơn, trạng thái đơn hàng, giao nhận và thanh toánmodule.interactionĐánh giá, thông báo, hội thoại hỗ trợ và xử lý sự cốQuyết định kiến trúc chínhMãQuyết địnhD01Modular Monolith với Spring Boot 4.2.0 trên Java 17, tối ưu tốc độ phát triển và triển khai cá nhânD02Xác thực stateless bằng JWT (JJWT 0.12.6, HMAC-SHA), không lưu session phía serverD03Frontend không được coi là lớp bảo vệ; mọi kiểm tra vai trò và quyền sở hữu thực thi ở BackendD04Bật spring.jpa.hibernate.ddl-auto=validate để đối chiếu chặt chẽ Entity với 21 bảng PostgreSQLD05Chuẩn hóa toàn bộ JSON trả về theo cấu trúc ApiResponse<T> (success, code, message, data, timestamp)5. Tech stackThành phầnCông nghệ sử dụngBackendJava 17, Spring Boot 4.2.0, Spring Web, Spring Security, Spring Data JPA (Hibernate 7), JJWT 0.12.6, LombokDatabasePostgreSQL 18.1 (fastfood_delivery, 21 bảng)Web FrontendReact / Vite (triển khai trên Vercel)Mobile AppAndroid / Cross-platform MobileBuild & Quản lý mã nguồnMaven Wrapper (mvnw 3.9.9), Git & GitHubTriển khaiRender (Backend Web Service), Vercel (Web Frontend)6. Cấu trúc repositoryPlaintextdu-an-thuc-tap-giao-do-an/
├── backend/                                      # Dịch vụ REST API trung tâm (Spring Boot 4.2.0)
│   ├── src/main/java/com/rikkei/fastfood/
│   │   ├── common/                               # Chuẩn phản hồi ApiResponse<T> & xử lý lỗi chung
│   │   ├── config/                               # SecurityConfig (JWT stateless, BCrypt)
│   │   ├── security/                             # JwtTokenProvider, JwtAuthenticationFilter
│   │   └── module/                               # Các module nghiệp vụ (auth, user, restaurant, order, ...)
│   ├── src/main/resources/
│   │   ├── application.yml                       # Cấu hình chung & active profile
│   │   ├── application-dev.yml                   # Cấu hình máy cá nhân (bỏ qua trong Git)
│   │   ├── application-dev.yml.example           # File cấu hình mẫu
│   │   └── application-prod.yml                  # Cấu hình biến môi trường khi chạy trên Render
│   └── pom.xml
├── database/
│   ├── schema.sql                                # Script khởi tạo 21 bảng và ràng buộc khóa ngoại
│   └── seed.sql                                  # Script nạp dữ liệu mẫu kiểm thử
├── docs/                                         # Tài liệu đặc tả yêu cầu (SRS) và sơ đồ ERD
├── web/                                          # Ứng dụng Web cho Nhà hàng & Quản trị viên
├── mobile/                                       # Ứng dụng Mobile cho Khách hàng & Tài xế
├── .gitignore
└── README.md
'@[System.IO.File]::WriteAllText("D:\DuAnThucTap\README.md", $part1, $utf8)
**Khối 2 — Nối tiếp phần còn lại (Mục 7 đến Mục 16) và đẩy lên Git:**
```powershell
$part2 = @'

---

## 7. Bắt đầu nhanh

### Yêu cầu môi trường

- **JDK 17**
- **PostgreSQL 18.1** đang chạy tại `localhost:5432`
- Git

### Bước 1: Khởi tạo cơ sở dữ liệu (21 bảng)

1. Tạo database tên `fastfood_delivery` trong PostgreSQL.
2. Chạy lần lượt `database/schema.sql` (tạo 21 bảng) và `database/seed.sql` (nạp dữ liệu mẫu, bao gồm bảng `users` với 10 cột: `id`, `full_name`, `email`, `phone`, `password_hash`, `role`, `status`, `avatar_url`, `created_at`, `updated_at`).

### Bước 2: Cấu hình và chạy Backend (Local)

```powershell
cd D:\DuAnThucTap\backend
Copy-Item src\main\resources\application-dev.yml.example src\main\resources\application-dev.yml
Mở src/main/resources/application-dev.yml, thay CHANGE_ME bằng mật khẩu tài khoản postgres trên máy bạn, sau đó khởi động server:PowerShell.\mvnw.cmd spring-boot:run
Bước 3: Kiểm tra hoạt độngMở trình duyệt hoặc chạy lệnh PowerShell ở một tab Terminal khác:PowerShellInvoke-RestMethod -Uri "http://localhost:8080/api/v1/health"
Triển khai lên Render (Backend) và Vercel (Web)Backend trên Render:Khởi tạo PostgreSQL và thực thi database/schema.sql + database/seed.sql.Tạo Web Service trỏ tới repo này với Root Directory là backend, Build Command: ./mvnw clean package -DskipTests, Start Command: java -Dspring.profiles.active=prod -jar target/*.jar.Khai báo các biến môi trường: SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD, APP_JWT_SECRET, APP_JWT_EXPIRATION_MS=86400000.Web Frontend trên Vercel:Import repo vào Vercel và đặt Root Directory là web.Khai báo biến môi trường VITE_API_BASE_URL=https://<ten-service>.onrender.com/api/v1.8. Quy ước phát triểnChiến lược nhánh Git:main: Nhánh ổn định, chứa mã nguồn đã kiểm thử và sẵn sàng demo/deploy.feat/<ten-tinh-nang>: Nhánh phát triển từng tính năng hoặc module mới (ví dụ: feat/backend-base-project, feat/auth-login).docs/<noi-dung>: Nhánh cập nhật tài liệu đặc tả, thiết kế cơ sở dữ liệu.Quy ước Commit: Sử dụng tiền tố rõ ràng (chore(...), feat(...), fix(...), docs(...)).Chuẩn API & Database: JSON trả về dùng camelCase, cột PostgreSQL dùng snake_case và ánh xạ tường minh qua @Column(name = "...").9. Kiểm thửKiểm thử biên dịch & khởi động: Chạy .\mvnw.cmd test-compile và .\mvnw.cmd spring-boot:run để đảm bảo Hibernate ddl-auto: validate khớp hoàn toàn với schema PostgreSQL.Kiểm thử API: Sử dụng Postman hoặc Invoke-RestMethod kiểm tra các endpoint công khai (/api/v1/health, /api/v1/auth/**) và các endpoint yêu cầu Authorization: Bearer <token> theo từng vai trò.10. Bảo mật và quyền riêng tưMật khẩu: Băm một chiều bằng BCryptPasswordEncoder trước khi lưu xuống cột password_hash; không bao giờ trả về mật khẩu trong JSON.Token xác thực: JWT ký bằng khóa bí mật HMAC-SHA (APP_JWT_SECRET), có thời hạn hết hạn rõ ràng (expiration-ms).Bảo mật cấu hình: Tuyệt đối không commit file .env, application-dev.yml chứa mật khẩu thật hoặc khóa bí mật lên repository công khai.11. Lộ trìnhTuần 1 (14/12/2026 – 20/12/2026): Hoàn thiện SRS, thiết kế 21 bảng ERD, dựng khung Base Backend (Spring Boot + PostgreSQL + JWT) và chuẩn hóa repository.Tuần 2 – 3: Hoàn thiện module Xác thực (CUSTOMER, RESTAURANT, DRIVER, ADMIN), quản lý người dùng, địa chỉ và hồ sơ nhà hàng/thực đơn.Tuần 4 – 6: Phát triển luồng đặt đơn, giỏ hàng, vòng đời trạng thái đơn hàng, điều phối tài xế và thanh toán.Tuần 7 – 8: Xây dựng tính năng theo dõi vị trí, đánh giá, thông báo, khiếu nại/sự cố và trang quản trị.Tuần 9 (đến 19/02/2027): Kiểm thử tích hợp toàn hệ thống, triển khai hoàn chỉnh lên Render & Vercel và nghiệm thu dự án.12. Rủi ro và câu hỏi còn mởĐộ trễ khởi động (Cold Start) trên Render gói miễn phí: Service có thể nghỉ sau một thời gian không có request, khiến lần gọi đầu tiên mất thêm vài chục giây; cần truy cập làm nóng service trước các buổi demo.Đồng bộ trạng thái thời gian thực: Cần chốt phương án cập nhật trạng thái đơn hàng và vị trí tài xế giữa polling định kỳ và WebSocket (STOMP) phù hợp với hạ tầng triển khai.13. Tài liệudocs/SRS.md: Tài liệu đặc tả yêu cầu phần mềm (Software Requirements Specification).docs/erd.drawio: Sơ đồ thực thể liên kết (ERD) 21 bảng của hệ thống.database/schema.sql: Mã nguồn DDL khởi tạo cơ sở dữ liệu fastfood_delivery.database/seed.sql: Dữ liệu mẫu phục vụ phát triển và kiểm thử.14. Đóng gópTạo nhánh mới từ main hoặc nhánh phát triển hiện hành theo quy ước feat/<ten-tinh-nang>.Đảm bảo biên dịch sạch (.\mvnw.cmd test-compile) và không chứa thông tin nhạy cảm trước khi commit.Tạo Pull Request kèm mô tả rõ phạm vi thay đổi trước khi gộp vào main.15. Đội ngũThành viênVai tròPhạm vi phụ tráchNguyễn Đức BìnhFull-stack Developer (Thực hiện độc lập)Phân tích thiết kế hệ thống (SRS, ERD 21 bảng), phát triển Backend (Spring Boot), Web Frontend, Mobile App và triển khai Render/VercelĐơn vị thực tập: Rikkei Education (IOC / LMS-PM)Thời gian thực hiện: 14/12/2026 – 19/02/2027Repository: https://github.com/nguyenducbinh16/du-an-thuc-tap-giao-do-an