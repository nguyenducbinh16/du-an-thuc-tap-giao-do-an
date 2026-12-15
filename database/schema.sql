-- SCRIPT KHỞI TẠO CƠ SỞ DỮ LIỆU POSTGRESQL (15 BẢNG)
-- Dự án: Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng (Web & App Flutter)
-- Sinh viên thực hiện: Nguyễn Đức Bình — Nhóm 2


CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- XÓA BẢNG NẾU ĐÃ TỒN TẠI (THEO THỨ TỰ PHỤ THUỘC KHÓA NGOẠI)
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS wallet_transactions CASCADE;
DROP TABLE IF EXISTS driver_chatbot_logs CASCADE;
DROP TABLE IF EXISTS order_incidents CASCADE;
DROP TABLE IF EXISTS order_messages CASCADE;
DROP TABLE IF EXISTS order_items CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS vouchers CASCADE;
DROP TABLE IF EXISTS option_items CASCADE;
DROP TABLE IF EXISTS option_groups CASCADE;
DROP TABLE IF EXISTS menu_items CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS restaurants CASCADE;
DROP TABLE IF EXISTS driver_profiles CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- ============================================================================
-- NHÓM 1: NGƯỜI DÙNG & ĐỐI TÁC
-- ============================================================================

-- 1. Bảng Người dùng (users)
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL CHECK (role IN ('CUSTOMER', 'RESTAURANT', 'DRIVER', 'ADMIN')),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('PENDING', 'ACTIVE', 'LOCKED')),
    avatar_url VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bảng Hồ sơ Tài xế (driver_profiles)
CREATE TABLE driver_profiles (
    user_id BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    vehicle_plate VARCHAR(30) NOT NULL,
    vehicle_type VARCHAR(50) NOT NULL DEFAULT 'MOTORBIKE',
    is_online BOOLEAN NOT NULL DEFAULT FALSE,
    current_lat DECIMAL(10, 7),
    current_lng DECIMAL(10, 7),
    last_location_at TIMESTAMP WITH TIME ZONE,
    rating_avg DECIMAL(3, 2) NOT NULL DEFAULT 5.00,
    completed_orders INT NOT NULL DEFAULT 0,
    cancelled_orders INT NOT NULL DEFAULT 0,
    cod_holding_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00
);

-- 3. Bảng Cửa hàng (restaurants)
CREATE TABLE restaurants (
    id BIGSERIAL PRIMARY KEY,
    owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    is_open BOOLEAN NOT NULL DEFAULT FALSE,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED' CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED')),
    commission_rate DECIMAL(5, 2) NOT NULL DEFAULT 15.00, -- Ví dụ: 15%
    rating_avg DECIMAL(3, 2) NOT NULL DEFAULT 5.00,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- NHÓM 2: THỰC ĐƠN & TÙY CHỌN ĐA TẦNG
-- ============================================================================

-- 4. Bảng Danh mục món ăn (categories)
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    restaurant_id BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
);

-- 5. Bảng Món ăn (menu_items)
CREATE TABLE menu_items (
    id BIGSERIAL PRIMARY KEY,
    restaurant_id BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    base_price DECIMAL(12, 2) NOT NULL CHECK (base_price >= 0),
    image_url VARCHAR(255),
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 6. Bảng Nhóm tùy chọn (option_groups)
CREATE TABLE option_groups (
    id BIGSERIAL PRIMARY KEY,
    menu_item_id BIGINT NOT NULL REFERENCES menu_items(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL, -- Ví dụ: 'Chọn kích cỡ', 'Toppings', 'Mức đường'
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    min_select INT NOT NULL DEFAULT 0,
    max_select INT NOT NULL DEFAULT 1
);

-- 7. Bảng Lựa chọn chi tiết (option_items)
CREATE TABLE option_items (
    id BIGSERIAL PRIMARY KEY,
    option_group_id BIGINT NOT NULL REFERENCES option_groups(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL, -- Ví dụ: 'Size L', 'Trân châu đen', '70% Đá'
    extra_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (extra_price >= 0),
    is_available BOOLEAN NOT NULL DEFAULT TRUE
);

-- ============================================================================
-- NHÓM 3: KHUYẾN MÃI & ĐƠN HÀNG
-- ============================================================================

-- 8. Bảng Mã giảm giá (vouchers)
CREATE TABLE vouchers (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    restaurant_id BIGINT REFERENCES restaurants(id) ON DELETE CASCADE, -- NULL là voucher toàn sàn
    discount_type VARCHAR(20) NOT NULL CHECK (discount_type IN ('PERCENT', 'FIXED')),
    discount_value DECIMAL(12, 2) NOT NULL CHECK (discount_value > 0),
    max_discount DECIMAL(12, 2) CHECK (max_discount >= 0),
    min_order_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (min_order_amount >= 0),
    usage_limit INT NOT NULL DEFAULT 100 CHECK (usage_limit >= 0),
    used_count INT NOT NULL DEFAULT 0 CHECK (used_count >= 0),
    valid_from TIMESTAMP WITH TIME ZONE NOT NULL,
    valid_to TIMESTAMP WITH TIME ZONE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 9. Bảng Đơn hàng (orders)
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_code VARCHAR(50) UNIQUE NOT NULL,
    customer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    restaurant_id BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE RESTRICT,
    driver_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    voucher_id BIGINT REFERENCES vouchers(id) ON DELETE SET NULL,
    delivery_address VARCHAR(255) NOT NULL,
    delivery_lat DECIMAL(10, 7) NOT NULL,
    delivery_lng DECIMAL(10, 7) NOT NULL,
    customer_note VARCHAR(255),
    payment_method VARCHAR(30) NOT NULL CHECK (payment_method IN ('COD', 'ONLINE_SIMULATED')),
    payment_status VARCHAR(30) NOT NULL DEFAULT 'UNPAID' CHECK (payment_status IN ('UNPAID', 'PAID', 'COD_COLLECTED', 'SETTLED')),
    subtotal DECIMAL(12, 2) NOT NULL CHECK (subtotal >= 0),
    shipping_fee DECIMAL(12, 2) NOT NULL CHECK (shipping_fee >= 0),
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (discount_amount >= 0),
    total_amount DECIMAL(12, 2) NOT NULL CHECK (total_amount >= 0),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING' CHECK (status IN (
        'PENDING', 'CONFIRMED', 'PREPARING', 'READY_FOR_PICKUP', 'PICKED_UP', 'DELIVERED', 'INCIDENT_REPORTED', 'CANCELLED'
    )),
    proof_image_url VARCHAR(255),
    delivery_note VARCHAR(255),
    version BIGINT NOT NULL DEFAULT 0, -- Dùng cho Optimistic Locking chống tranh chấp nhận đơn
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    confirmed_at TIMESTAMP WITH TIME ZONE,
    picked_up_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE
);

-- 10. Bảng Chi tiết đơn hàng (order_items)
CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    menu_item_id BIGINT NOT NULL REFERENCES menu_items(id) ON DELETE RESTRICT,
    item_name_snapshot VARCHAR(150) NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(12, 2) NOT NULL CHECK (unit_price >= 0),
    selected_options_snapshot JSONB, -- Lưu snapshot các tùy chọn dạng [{group_name, item_name, extra_price}]
    total_price DECIMAL(12, 2) NOT NULL CHECK (total_price >= 0)
);

-- ============================================================================
-- NHÓM 4: THỜI GIAN THỰC & VẬN HÀNH
-- ============================================================================

-- 11. Bảng Tin nhắn Chat (order_messages)
CREATE TABLE order_messages (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    sender_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    sender_role VARCHAR(30) NOT NULL CHECK (sender_role IN ('CUSTOMER', 'DRIVER')),
    content TEXT NOT NULL,
    sent_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 12. Bảng Nhật ký sự cố giao hàng (order_incidents)
CREATE TABLE order_incidents (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    reported_by BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    reason_code VARCHAR(50) NOT NULL CHECK (reason_code IN (
        'CUSTOMER_UNREACHABLE', 'WRONG_ADDRESS', 'OUT_OF_STOCK', 'VEHICLE_ISSUE', 'OTHER'
    )),
    description TEXT NOT NULL,
    evidence_image_url VARCHAR(255),
    resolution_status VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (resolution_status IN ('OPEN', 'RESOLVED', 'CANCELLED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 13. Bảng Nhật ký Chatbot hỗ trợ tài xế (driver_chatbot_logs)
CREATE TABLE driver_chatbot_logs (
    id BIGSERIAL PRIMARY KEY,
    driver_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    order_id BIGINT REFERENCES orders(id) ON DELETE SET NULL,
    question TEXT NOT NULL,
    detected_intent VARCHAR(50), -- Ví dụ: 'INCIDENT_PROCEDURE', 'COD_RULE', 'CURRENT_ORDER', 'BONUS_INQUIRY'
    bot_reply TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- NHÓM 5: TÀI CHÍNH & ĐÁNH GIÁ
-- ============================================================================

-- 14. Bảng Giao dịch ví & Đối soát (wallet_transactions)
CREATE TABLE wallet_transactions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    order_id BIGINT REFERENCES orders(id) ON DELETE SET NULL,
    transaction_type VARCHAR(50) NOT NULL CHECK (transaction_type IN (
        'RESTAURANT_REVENUE', 'DELIVERY_FEE', 'DRIVER_BONUS', 'PLATFORM_COMMISSION', 'COD_COLLECTED', 'COD_SETTLEMENT'
    )),
    amount DECIMAL(12, 2) NOT NULL, -- Có thể dương (cộng) hoặc âm (trừ/quyết toán)
    description TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 15. Bảng Đánh giá (reviews)
CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT UNIQUE NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    customer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    restaurant_id BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE RESTRICT,
    driver_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    restaurant_rating INT CHECK (restaurant_rating BETWEEN 1 AND 5),
    driver_rating INT CHECK (driver_rating BETWEEN 1 AND 5),
    comment TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- TẠO INDEX TỐI ƯU TRUY VẤN
-- ============================================================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_driver_profiles_online ON driver_profiles(is_online);
CREATE INDEX idx_restaurants_owner ON restaurants(owner_id);
CREATE INDEX idx_menu_items_restaurant ON menu_items(restaurant_id);
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_driver ON orders(driver_id);
CREATE INDEX idx_orders_restaurant ON orders(restaurant_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_messages_order ON order_messages(order_id);
CREATE INDEX idx_order_incidents_order ON order_incidents(order_id);
CREATE INDEX idx_wallet_transactions_user ON wallet_transactions(user_id);




-- 16. Bảng Địa chỉ giao hàng của người dùng (user_addresses)
CREATE TABLE user_addresses (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    recipient_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 17. Bảng Thanh toán đơn hàng (payments)
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    payment_method VARCHAR(30) NOT NULL CHECK (payment_method IN ('COD', 'BANK_TRANSFER', 'E_WALLET', 'ONLINE_SIMULATED')),
    transaction_code VARCHAR(100),
    amount DECIMAL(12, 2) NOT NULL CHECK (amount >= 0),
    payment_status VARCHAR(30) NOT NULL DEFAULT 'UNPAID' CHECK (payment_status IN ('UNPAID', 'PAID', 'FAILED', 'REFUNDED', 'SETTLED')),
    paid_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 18. Bảng Lịch sử trạng thái đơn hàng (order_status_history)
CREATE TABLE order_status_history (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
    note VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 19. Bảng Giờ hoạt động nhà hàng theo ngày (restaurant_hours)
CREATE TABLE restaurant_hours (
    id BIGSERIAL PRIMARY KEY,
    restaurant_id BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    day_of_week SMALLINT NOT NULL CHECK (day_of_week BETWEEN 1 AND 7), -- 1: Thứ 2 ... 7: Chủ nhật
    open_time TIME NOT NULL,
    close_time TIME NOT NULL,
    is_closed BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (restaurant_id, day_of_week)
);

-- 20. Bảng Lịch sử vị trí tài xế theo thời gian thực (driver_locations)
CREATE TABLE driver_locations (
    id BIGSERIAL PRIMARY KEY,
    driver_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    order_id BIGINT REFERENCES orders(id) ON DELETE SET NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 21. Bảng Thông báo hệ thống (notifications)
CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    notification_type VARCHAR(40) NOT NULL DEFAULT 'ORDER_STATUS', -- ORDER_STATUS, PROMOTION, DELIVERY, SYSTEM
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- INDEX TỐI ƯU CHO 6 BẢNG BỔ SUNG
CREATE INDEX idx_user_addresses_user ON user_addresses(user_id);
CREATE INDEX idx_payments_order ON payments(order_id);
CREATE INDEX idx_order_status_history_order ON order_status_history(order_id);
CREATE INDEX idx_restaurant_hours_restaurant ON restaurant_hours(restaurant_id);
CREATE INDEX idx_driver_locations_driver_time ON driver_locations(driver_id, recorded_at DESC);
CREATE INDEX idx_driver_locations_order ON driver_locations(order_id);
CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read, created_at DESC);