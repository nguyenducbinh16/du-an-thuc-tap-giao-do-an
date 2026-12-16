-- 1. Bổ sung cột phục vụ concurrency, địa chỉ nhập tay, OTP giao hàng & tọa độ lên bảng orders (nếu có)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'orders') THEN
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'version') THEN
            ALTER TABLE public.orders ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'is_manual_address') THEN
            ALTER TABLE public.orders ADD COLUMN is_manual_address BOOLEAN NOT NULL DEFAULT FALSE;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'delivery_lat') THEN
            ALTER TABLE public.orders ADD COLUMN delivery_lat DOUBLE PRECISION;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'delivery_lng') THEN
            ALTER TABLE public.orders ADD COLUMN delivery_lng DOUBLE PRECISION;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'orders' AND column_name = 'delivery_otp') THEN
            ALTER TABLE public.orders ADD COLUMN delivery_otp VARCHAR(10);
        END IF;
    END IF;
END $$;

-- 2. Chống thanh toán trùng (idempotency_key UNIQUE) trên bảng payments (nếu có)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'payments') THEN
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'payments' AND column_name = 'idempotency_key') THEN
            ALTER TABLE public.payments ADD COLUMN idempotency_key VARCHAR(120);
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint
            WHERE conname = 'uq_payments_idempotency_key'
        ) THEN
            ALTER TABLE public.payments ADD CONSTRAINT uq_payments_idempotency_key UNIQUE (idempotency_key);
        END IF;
    END IF;
END $$;

-- 3. Theo dõi công nợ tiền thu hộ COD của tài xế trên driver_profiles (nếu có)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'driver_profiles') THEN
        IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = 'driver_profiles' AND column_name = 'cod_holding_amount') THEN
            ALTER TABLE public.driver_profiles ADD COLUMN cod_holding_amount NUMERIC(12, 2) NOT NULL DEFAULT 0.00;
        END IF;
    END IF;
END $$;

-- 4. Kiểm tra tọa độ GPS hợp lệ (latitude [-90, 90], longitude [-180, 180]) trên driver_locations (nếu có)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'driver_locations') THEN
        IF EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'driver_locations' AND column_name = 'latitude'
        ) AND EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'driver_locations' AND column_name = 'longitude'
        ) AND NOT EXISTS (
            SELECT 1 FROM pg_constraint WHERE conname = 'chk_driver_locations_valid_coords'
        ) THEN
            ALTER TABLE public.driver_locations
                ADD CONSTRAINT chk_driver_locations_valid_coords
                CHECK (latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180);
        END IF;
    END IF;
END $$;

-- 5. Tạo index hỗ trợ truy vấn nhanh cho đơn hàng và vị trí tài xế (nếu có)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'orders') THEN
        IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE schemaname = 'public' AND indexname = 'idx_orders_restaurant_status') THEN
            CREATE INDEX idx_orders_restaurant_status ON public.orders (restaurant_id, status);
        END IF;
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'driver_locations') THEN
        IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE schemaname = 'public' AND indexname = 'idx_driver_locations_driver_id') THEN
            CREATE INDEX idx_driver_locations_driver_id ON public.driver_locations (driver_id);
        END IF;
    END IF;
END $$;










