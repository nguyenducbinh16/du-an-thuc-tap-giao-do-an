-- =========================================================
-- FastFood Delivery - Align & Supplement Restaurant MVP Schema
-- Khớp schema thực tế PG 18.1 (không phá 21 bảng hiện có)
-- =========================================================

-- Bổ sung cột còn thiếu cho restaurants nếu cần (an toàn)
ALTER TABLE restaurants
    ADD COLUMN IF NOT EXISTS description TEXT,
    ADD COLUMN IF NOT EXISTS phone VARCHAR(30),
    ADD COLUMN IF NOT EXISTS delivery_radius_km NUMERIC(6,2) NOT NULL DEFAULT 5.0,
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'CLOSED',
    ADD COLUMN IF NOT EXISTS rating_count INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS avatar_url TEXT,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

CREATE INDEX IF NOT EXISTS idx_restaurants_owner ON restaurants(owner_id);
CREATE INDEX IF NOT EXISTS idx_restaurants_is_open ON restaurants(is_open);
CREATE INDEX IF NOT EXISTS idx_restaurants_status ON restaurants(status);

-- Lịch sử đóng/mở quán
CREATE TABLE IF NOT EXISTS restaurant_status_history (
    id              BIGSERIAL PRIMARY KEY,
    restaurant_id   BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    old_status      VARCHAR(20),
    new_status      VARCHAR(20) NOT NULL,
    changed_by      BIGINT NOT NULL,
    reason          VARCHAR(255),
    changed_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_status_history_restaurant
    ON restaurant_status_history(restaurant_id, changed_at DESC);

-- Nhân viên quán (MVP: OWNER, MANAGER, STAFF, KITCHEN)
CREATE TABLE IF NOT EXISTS restaurant_employees (
    id              BIGSERIAL PRIMARY KEY,
    restaurant_id   BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    user_id         BIGINT NOT NULL,
    role            VARCHAR(20) NOT NULL,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_emp_role CHECK (role IN ('OWNER', 'MANAGER', 'STAFF', 'KITCHEN')),
    CONSTRAINT uq_restaurant_employee UNIQUE (restaurant_id, user_id)
);

-- Món ăn (nếu chưa có)
CREATE TABLE IF NOT EXISTS products (
    id              BIGSERIAL PRIMARY KEY,
    restaurant_id   BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    category_id     BIGINT REFERENCES categories(id) ON DELETE SET NULL,
    name            VARCHAR(150) NOT NULL,
    description     TEXT,
    base_price      NUMERIC(12,2) NOT NULL,
    image_url       TEXT,
    is_available    BOOLEAN NOT NULL DEFAULT TRUE,
    is_best_seller  BOOLEAN NOT NULL DEFAULT FALSE,
    serve_start     TIME,
    serve_end       TIME,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_products_price CHECK (base_price >= 0)
);

CREATE INDEX IF NOT EXISTS idx_products_restaurant ON products(restaurant_id);
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category_id);

-- Tùy chọn món (size, topping)
CREATE TABLE IF NOT EXISTS product_options (
    id              BIGSERIAL PRIMARY KEY,
    product_id      BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    group_name      VARCHAR(80) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    extra_price     NUMERIC(12,2) NOT NULL DEFAULT 0,
    is_required     BOOLEAN NOT NULL DEFAULT FALSE,
    is_available    BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_option_price CHECK (extra_price >= 0)
);

-- Combo
CREATE TABLE IF NOT EXISTS combos (
    id              BIGSERIAL PRIMARY KEY,
    restaurant_id   BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    name            VARCHAR(150) NOT NULL,
    description     TEXT,
    combo_price     NUMERIC(12,2) NOT NULL,
    image_url       TEXT,
    stock_limit     INTEGER,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    starts_at       TIMESTAMPTZ,
    ends_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_combo_price CHECK (combo_price >= 0)
);

-- Món trong combo
CREATE TABLE IF NOT EXISTS combo_items (
    id              BIGSERIAL PRIMARY KEY,
    combo_id        BIGINT NOT NULL REFERENCES combos(id) ON DELETE CASCADE,
    product_id      BIGINT NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    quantity        INTEGER NOT NULL DEFAULT 1,
    CONSTRAINT chk_combo_qty CHECK (quantity > 0),
    CONSTRAINT uq_combo_product UNIQUE (combo_id, product_id)
);

-- Tồn kho (chống tranh chấp suất cuối bằng version)
CREATE TABLE IF NOT EXISTS inventory (
    product_id      BIGINT PRIMARY KEY REFERENCES products(id) ON DELETE CASCADE,
    restaurant_id   BIGINT NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    stock_quantity  INTEGER NOT NULL DEFAULT 0,
    reserved_qty    INTEGER NOT NULL DEFAULT 0,
    version         BIGINT NOT NULL DEFAULT 0,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_inv_stock CHECK (stock_quantity >= 0),
    CONSTRAINT chk_inv_reserved CHECK (reserved_qty >= 0)
);

CREATE INDEX IF NOT EXISTS idx_inventory_restaurant ON inventory(restaurant_id);












ALTER TABLE public.categories
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

ALTER TABLE orders
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

ALTER TABLE orders
    ADD COLUMN IF NOT EXISTS user_id BIGINT;


SELECT table_name, column_name, data_type
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name IN ('orders', 'order_items', 'payments')
ORDER BY table_name, ordinal_position;





ALTER TABLE orders
    ALTER COLUMN order_code SET DEFAULT 'ORD-TEST';



UPDATE orders
SET customer_id = user_id
WHERE customer_id IS NULL AND user_id IS NOT NULL;

ALTER TABLE orders
    ALTER COLUMN customer_id SET DEFAULT 2;






ALTER TABLE orders
    ALTER COLUMN order_code SET DEFAULT ('ORD-' || EXTRACT(EPOCH FROM clock_timestamp())::bigint);



ALTER TABLE orders
    ALTER COLUMN delivery_lat SET DEFAULT 21.0315000,
    ALTER COLUMN delivery_lng SET DEFAULT 105.7982000;

UPDATE orders
SET delivery_lat = COALESCE(delivery_lat, 21.0315000),
    delivery_lng = COALESCE(delivery_lng, 105.7982000);


SELECT column_name, is_nullable, column_default
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name = 'orders'
  AND is_nullable = 'NO'
ORDER BY ordinal_position;


ALTER TABLE orders
    ALTER COLUMN payment_method SET DEFAULT 'COD',
    ALTER COLUMN subtotal SET DEFAULT 0.00,
    ALTER COLUMN shipping_fee SET DEFAULT 0.00;

UPDATE orders
SET payment_method = COALESCE(payment_method, 'COD'),
    subtotal       = COALESCE(subtotal, total_amount, 0.00),
    shipping_fee   = COALESCE(shipping_fee, 0.00);







ALTER TABLE order_items
    ADD COLUMN IF NOT EXISTS product_id BIGINT,
    ADD COLUMN IF NOT EXISTS product_name VARCHAR(255),
    ADD COLUMN IF NOT EXISTS subtotal NUMERIC(12,2);

ALTER TABLE order_items
    ALTER COLUMN menu_item_id DROP NOT NULL,
    ALTER COLUMN item_name_snapshot DROP NOT NULL,
    ALTER COLUMN total_price DROP NOT NULL;







ALTER TABLE payments
    ADD COLUMN IF NOT EXISTS method VARCHAR(50),
    ADD COLUMN IF NOT EXISTS status VARCHAR(50);

ALTER TABLE payments
    ALTER COLUMN payment_method DROP NOT NULL,
    ALTER COLUMN payment_status DROP NOT NULL;


	

SELECT conname, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE conrelid = 'orders'::regclass
  AND conname = 'orders_status_check';


SELECT id, status, payment_status
FROM orders
WHERE status IS NULL
   OR status NOT IN (
       'PENDING',
       'CONFIRMED',
       'PREPARING',
       'READY',
       'DELIVERING',
       'DELIVERED',
       'COMPLETED',
       'CANCELLED'
   );


ALTER TABLE orders
    DROP CONSTRAINT IF EXISTS orders_status_check;

ALTER TABLE orders
    ADD CONSTRAINT orders_status_check
    CHECK (status IN (
        'PENDING',
        'CONFIRMED',
        'PREPARING',
        'READY',
        'PICKED_UP',
        'DELIVERING',
        'DELIVERED',
        'COMPLETED',
        'CANCELLED'
    ));





UPDATE orders
SET status = 'DELIVERING'
WHERE id = 2 AND status = 'PICKED_UP';
	

CREATE TABLE IF NOT EXISTS order_status_history (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    changed_by_user_id BIGINT,
    reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_order_status_history_order_id
    ON order_status_history(order_id, created_at DESC);

ALTER TABLE payments
    ADD COLUMN IF NOT EXISTS refunded_amount NUMERIC(12,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN IF NOT EXISTS refund_reason VARCHAR(500),
    ADD COLUMN IF NOT EXISTS refunded_at TIMESTAMPTZ;
	
UPDATE payments SET refunded_amount = 0.00 WHERE refunded_amount IS NULL;






ALTER TABLE orders ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE payments ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE payments ADD COLUMN IF NOT EXISTS transaction_code VARCHAR(120);
ALTER TABLE payments ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(120);
CREATE UNIQUE INDEX IF NOT EXISTS uk_payments_idempotency_key
    ON payments(idempotency_key) WHERE idempotency_key IS NOT NULL;



ALTER TABLE order_status_history
    ADD COLUMN IF NOT EXISTS changed_by_user_id BIGINT;


ALTER TABLE order_status_history
    ADD COLUMN IF NOT EXISTS from_status VARCHAR(30),
    ADD COLUMN IF NOT EXISTS to_status VARCHAR(30),
    ADD COLUMN IF NOT EXISTS changed_by_user_id BIGINT,
    ADD COLUMN IF NOT EXISTS reason VARCHAR(500),
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ NOT NULL DEFAULT NOW();







UPDATE order_status_history
SET new_status = to_status
WHERE new_status IS NULL AND to_status IS NOT NULL;

ALTER TABLE order_status_history
    ALTER COLUMN new_status DROP NOT NULL;













CREATE TABLE IF NOT EXISTS dispatches (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    driver_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    pickup_lat DECIMAL(10,7),
    pickup_lng DECIMAL(10,7),
    dropoff_lat DECIMAL(10,7),
    dropoff_lng DECIMAL(10,7),
    failure_reason VARCHAR(500),
    assigned_at TIMESTAMPTZ,
    accepted_at TIMESTAMPTZ,
    picked_up_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS driver_assignments (
    id BIGSERIAL PRIMARY KEY,
    dispatch_id BIGINT NOT NULL REFERENCES dispatches(id) ON DELETE CASCADE,
    driver_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    distance_km DECIMAL(10,3),
    offered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    responded_at TIMESTAMPTZ,
    reject_reason VARCHAR(300)
);

CREATE TABLE IF NOT EXISTS driver_locations (
    id BIGSERIAL PRIMARY KEY,
    driver_id BIGINT NOT NULL,
    latitude DECIMAL(10,7) NOT NULL,
    longitude DECIMAL(10,7) NOT NULL,
    online BOOLEAN NOT NULL DEFAULT TRUE,
    busy BOOLEAN NOT NULL DEFAULT FALSE,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_driver_locations_driver_time
    ON driver_locations(driver_id, recorded_at DESC);

CREATE TABLE IF NOT EXISTS delivery_trackings (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    driver_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    remaining_km DECIMAL(10,3),
    eta_minutes INTEGER,
    note VARCHAR(300),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_delivery_trackings_order_time
    ON delivery_trackings(order_id, updated_at DESC);

CREATE TABLE IF NOT EXISTS delivery_verifications (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    otp_hash VARCHAR(255) NOT NULL,
    qr_token_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    verified_at TIMESTAMPTZ,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    attempts INTEGER NOT NULL DEFAULT 0
);

ALTER TABLE driver_locations
    ADD COLUMN IF NOT EXISTS online BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS busy BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW();












ALTER TABLE driver_locations
    ADD COLUMN IF NOT EXISTS busy BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS online BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW();



	




SELECT column_name, data_type, is_nullable, column_default
FROM information_schema.columns
WHERE table_name = 'driver_locations'
ORDER BY ordinal_position;











SELECT conname, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE conrelid = 'driver_locations'::regclass;



SELECT id, email, role FROM users ORDER BY id;










CREATE TABLE IF NOT EXISTS admin_audit_logs (
    id BIGSERIAL PRIMARY KEY,
    admin_id BIGINT NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(50) NOT NULL,
    target_id VARCHAR(100),
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);











SELECT column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name = 'notifications'
ORDER BY ordinal_position;







ALTER TABLE public.notifications
RENAME COLUMN content TO message;








SELECT table_name, column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name IN (
    'restaurant_reviews',
    'product_reviews',
    'driver_reviews',
    'favorites',
    'complaints',
    'notifications',
    'admin_audit_logs'
  )
ORDER BY table_name, ordinal_position;









SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_name IN (
    'restaurant_reviews',
    'product_reviews',
    'driver_reviews',
    'favorites',
    'complaints',
    'notifications',
    'admin_audit_logs'
  )
ORDER BY table_name;










ALTER TABLE driver_reviews
    ADD COLUMN IF NOT EXISTS attitude_rating INTEGER,
    ADD COLUMN IF NOT EXISTS delivery_rating INTEGER,
    ADD COLUMN IF NOT EXISTS status VARCHAR(30) NOT NULL DEFAULT 'VISIBLE',
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NOT NULL DEFAULT NOW();




	ALTER TABLE notifications
ADD COLUMN IF NOT EXISTS read_at TIMESTAMP;

