# THIẾT KẾ CƠ SỞ DỮ LIỆU & SƠ ĐỒ ERD (POSTGRESQL)
## Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng

- **Sinh viên thực hiện:** Nguyễn Đức Bình — Nhóm 2
- **Đơn vị thực tập:** Rikkei Education (rikkei.edu.vn)
- **Hệ quản trị CSDL:** PostgreSQL

---

## 1. Tổng quan 15 bảng dữ liệu

### Nhóm 1: Người dùng & Hồ sơ Đối tác
1. **users**: Tài khoản dùng chung 4 vai trò (`CUSTOMER`, `RESTAURANT`, `DRIVER`, `ADMIN`).
   - Cột chính: `id (PK)`, `full_name`, `email (UNIQUE)`, `phone (UNIQUE)`, `password_hash`, `role`, `status`, `avatar_url`, `created_at`, `updated_at`.
2. **driver_profiles**: Thông tin vận hành và vị trí thời gian thực của tài xế (1-1 với `users`).
   - Cột chính: `user_id (PK, FK -> users.id)`, `vehicle_plate`, `vehicle_type`, `is_online`, `current_lat`, `current_lng`, `last_location_at`, `rating_avg`, `completed_orders`, `cancelled_orders`, `cod_holding_amount`.
3. **restaurants**: Thông tin cửa hàng đối tác (N-1 với `users` qua `owner_id`).
   - Cột chính: `id (PK)`, `owner_id (FK -> users.id)`, `name`, `address`, `latitude`, `longitude`, `is_open`, `approval_status`, `commission_rate`, `rating_avg`, `created_at`.

### Nhóm 2: Thực đơn & Tùy chọn Đa tầng
4. **categories**: Danh mục món ăn của cửa hàng (`id (PK)`, `restaurant_id (FK -> restaurants.id)`, `name`, `sort_order`).
5. **menu_items**: Danh sách món ăn (`id (PK)`, `restaurant_id (FK)`, `category_id (FK)`, `name`, `description`, `base_price`, `image_url`, `is_available`, `created_at`).
6. **option_groups**: Nhóm tùy chọn cho món ăn như kích cỡ, mức đường/đá, topping (`id (PK)`, `menu_item_id (FK -> menu_items.id)`, `name`, `is_required`, `min_select`, `max_select`).
7. **option_items**: Từng lựa chọn trong nhóm tùy chọn (`id (PK)`, `option_group_id (FK -> option_groups.id)`, `name`, `extra_price`, `is_available`).

### Nhóm 3: Khuyến mãi & Đơn hàng
8. **vouchers**: Mã giảm giá (`id (PK)`, `code (UNIQUE)`, `restaurant_id (FK nullable)`, `discount_type`, `discount_value`, `max_discount`, `min_order_amount`, `usage_limit`, `used_count`, `valid_from`, `valid_to`, `is_active`).
9. **orders**: Đơn hàng, thanh toán `COD` / trả trước, trạng thái vòng đời, bằng chứng giao hàng và `version` chống tranh chấp nhận đơn.
   - Cột chính: `id (PK)`, `order_code (UNIQUE)`, `customer_id (FK -> users.id)`, `restaurant_id (FK -> restaurants.id)`, `driver_id (FK -> users.id nullable)`, `voucher_id (FK -> vouchers.id nullable)`, `delivery_address`, `delivery_lat`, `delivery_lng`, `customer_note`, `payment_method`, `payment_status`, `subtotal`, `shipping_fee`, `discount_amount`, `total_amount`, `status`, `proof_image_url`, `delivery_note`, `version`, `created_at`, `confirmed_at`, `picked_up_at`, `completed_at`.
10. **order_items**: Chi tiết món trong đơn và snapshot tùy chọn (`JSONB`) (`id (PK)`, `order_id (FK -> orders.id)`, `menu_item_id (FK -> menu_items.id)`, `item_name_snapshot`, `quantity`, `unit_price`, `selected_options_snapshot`, `total_price`).

### Nhóm 4: Thời gian thực, Sự cố & Chatbot Tài xế
11. **order_messages**: Lịch sử Chat 1-1 khách hàng và tài xế theo đơn (`id (PK)`, `order_id (FK -> orders.id)`, `sender_id (FK -> users.id)`, `sender_role`, `content`, `sent_at`).
12. **order_incidents**: Nhật ký báo cáo sự cố giao hàng (`id (PK)`, `order_id (FK -> orders.id)`, `reported_by (FK -> users.id)`, `reason_code`, `description`, `evidence_image_url`, `resolution_status`, `created_at`).
13. **driver_chatbot_logs**: Lịch sử hỏi đáp với Chatbot hỗ trợ tài xế (`id (PK)`, `driver_id (FK -> users.id)`, `order_id (FK -> orders.id nullable)`, `question`, `detected_intent`, `bot_reply`, `created_at`).

### Nhóm 5: Tài chính, Đối soát & Đánh giá
14. **wallet_transactions**: Biến động ví thu nhập, chiết khấu sàn, thưởng mốc đơn và đối soát `COD` (`id (PK)`, `user_id (FK -> users.id)`, `order_id (FK -> orders.id nullable)`, `transaction_type`, `amount`, `description`, `created_at`).
15. **reviews**: Đánh giá sao cửa hàng và tài xế sau đơn hoàn tất (`id (PK)`, `order_id (FK UNIQUE -> orders.id)`, `customer_id (FK -> users.id)`, `restaurant_id (FK -> restaurants.id)`, `driver_id (FK -> users.id nullable)`, `restaurant_rating`, `driver_rating`, `comment`, `created_at`).

---

## 2. Sơ đồ quan hệ tổng quát (ERD)

```text
users (1) ────── (0..1) driver_profiles
  │
  ├── (1) ────── (0..N) restaurants ── (1) ── (0..N) categories ── (1) ── (0..N) menu_items
  │                         │                                                     │
  │                         └── (1) ── (0..N) vouchers (optional)                 └── (1) ── (0..N) option_groups ── (1) ── (0..N) option_items
  │
  └── (1) ────── (0..N) orders (customer_id / driver_id)
                          │
                          ├── (1) ── (1..N) order_items
                          ├── (1) ── (0..N) order_messages
                          ├── (1) ── (0..N) order_incidents
                          ├── (1) ── (0..1) reviews
                          └── (1) ── (0..N) wallet_transactions

users (DRIVER) (1) ── (0..N) driver_chatbot_logs ── (0..1) orders