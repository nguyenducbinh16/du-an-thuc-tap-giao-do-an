-- ============================================================================
-- SCRIPT DỮ LIỆU MẪU KIỂM THỬ (SEED DATA) - 21 BẢNG POSTGRESQL
-- Dự án: Hệ thống Giao thức ăn nhanh Trực tuyến Đa nền tảng
-- Sinh viên thực hiện: Nguyễn Đức Bình — Nhóm 2
-- ============================================================================

-- 1. Người dùng (1 Admin, 2 Chủ quán, 2 Tài xế, 2 Khách hàng)
INSERT INTO users (full_name, email, phone, password_hash, role, status) VALUES
('Nguyễn Đức Bình (Admin)', 'admin@fastfood.vn', '0901000001', '$2a$10$dummyhashadmin123456789012345678901234567890', 'ADMIN', 'ACTIVE'),
('Trần Văn Hùng (Chủ quán)', 'owner.burger@fastfood.vn', '0901000002', '$2a$10$dummyhashowner123456789012345678901234567890', 'RESTAURANT', 'ACTIVE'),
('Lê Thị Mai (Chủ quán)', 'owner.chicken@fastfood.vn', '0901000003', '$2a$10$dummyhashowner223456789012345678901234567890', 'RESTAURANT', 'ACTIVE'),
('Phạm Minh Tuấn (Tài xế)', 'driver1@fastfood.vn', '0902000001', '$2a$10$dummyhashdriver13456789012345678901234567890', 'DRIVER', 'ACTIVE'),
('Hoàng Quốc Bảo (Tài xế)', 'driver2@fastfood.vn', '0902000002', '$2a$10$dummyhashdriver23456789012345678901234567890', 'DRIVER', 'ACTIVE'),
('Nguyễn Thu Hà (Khách)', 'customer1@fastfood.vn', '0903000001', '$2a$10$dummyhashcust1234567890123456789012345678901', 'CUSTOMER', 'ACTIVE'),
('Đỗ Gia Huy (Khách)', 'customer2@fastfood.vn', '0903000002', '$2a$10$dummyhashcust2234567890123456789012345678901', 'CUSTOMER', 'ACTIVE');

-- 2. Địa chỉ giao hàng của khách (user_addresses)
INSERT INTO user_addresses (user_id, recipient_name, phone, address, latitude, longitude, is_default) VALUES
(6, 'Nguyễn Thu Hà', '0903000001', 'Số 15 Phạm Hùng, Nam Từ Liêm, Hà Nội', 21.0285110, 105.7812340, TRUE),
(6, 'Nguyễn Thu Hà (Văn phòng)', '0903000001', 'Tòa nhà Sông Đà, Mễ Trì, Hà Nội', 21.0168200, 105.7805100, FALSE),
(7, 'Đỗ Gia Huy', '0903000002', 'Số 88 Xuân Thủy, Cầu Giấy, Hà Nội', 21.0367800, 105.7824500, TRUE);

-- 3. Hồ sơ tài xế (driver_profiles)
INSERT INTO driver_profiles (user_id, vehicle_plate, vehicle_type, is_online, current_lat, current_lng, last_location_at, rating_avg, completed_orders, cod_holding_amount) VALUES
(4, '29B1-686.88', 'MOTORBIKE', TRUE, 21.0291000, 105.7832000, NOW(), 4.95, 128, 145000.00),
(5, '29D2-555.19', 'MOTORBIKE', TRUE, 21.0352000, 105.7851000, NOW(), 4.88, 64, 0.00);

-- 4. Cửa hàng (restaurants)
INSERT INTO restaurants (owner_id, name, address, latitude, longitude, is_open, approval_status, commission_rate, rating_avg) VALUES
(2, 'Burger King Express - Cầu Giấy', '120 Cầu Giấy, Quan Hoa, Cầu Giấy, Hà Nội', 21.0315000, 105.7982000, TRUE, 'APPROVED', 15.00, 4.80),
(3, 'Gà Rán Crispy & Trà Sữa - Mỹ Đình', '45 Lê Đức Thọ, Mỹ Đình, Nam Từ Liêm, Hà Nội', 21.0241000, 105.7695000, TRUE, 'APPROVED', 15.00, 4.75);

-- 5. Giờ hoạt động nhà hàng (restaurant_hours)
INSERT INTO restaurant_hours (restaurant_id, day_of_week, open_time, close_time, is_closed) VALUES
(1, 1, '08:00', '22:30', FALSE), (1, 2, '08:00', '22:30', FALSE), (1, 3, '08:00', '22:30', FALSE),
(1, 4, '08:00', '22:30', FALSE), (1, 5, '08:00', '23:00', FALSE), (1, 6, '08:30', '23:00', FALSE), (1, 7, '08:30', '22:30', FALSE),
(2, 1, '09:00', '22:00', FALSE), (2, 2, '09:00', '22:00', FALSE), (2, 3, '09:00', '22:00', FALSE),
(2, 4, '09:00', '22:00', FALSE), (2, 5, '09:00', '22:30', FALSE), (2, 6, '09:00', '22:30', FALSE), (2, 7, '09:00', '22:00', FALSE);

-- 6. Danh mục món ăn (categories)
INSERT INTO categories (restaurant_id, name, sort_order) VALUES
(1, 'Burger Bò Nướng', 1),
(1, 'Combo Tiết Kiệm & Đồ Uống', 2),
(2, 'Gà Rán Giòn Cay', 1),
(2, 'Trà Sữa & Topping', 2);

-- 7. Món ăn (menu_items)
INSERT INTO menu_items (restaurant_id, category_id, name, description, base_price, is_available) VALUES
(1, 1, 'Burger Bò Phô Mai Đặc Biệt', 'Thịt bò Úc nướng lửa hồng kèm 2 lớp phô mai Cheddar', 65000.00, TRUE),
(1, 2, 'Khoai Tây Chiên Lắc Phô Mai', 'Khoai tây chiên giòn rụm phủ bột phô mai', 32000.00, TRUE),
(2, 3, 'Combo 2 Miếng Gà Giòn Cay', '2 miếng gà rán giòn cay kèm tương ớt đặc biệt', 72000.00, TRUE),
(2, 4, 'Trà Sữa Trân Châu Đường Đen', 'Trà đen nguyên lá kết hợp sữa tươi và đường đen', 35000.00, TRUE);

-- 8. Nhóm tùy chọn (option_groups)
INSERT INTO option_groups (menu_item_id, name, is_required, min_select, max_select) VALUES
(1, 'Chọn kích cỡ Burger', TRUE, 1, 1),
(1, 'Thêm Topping Burger', FALSE, 0, 2),
(4, 'Chọn kích cỡ Ly', TRUE, 1, 1),
(4, 'Chọn Topping Trà Sữa', FALSE, 0, 3);

-- 9. Lựa chọn chi tiết (option_items)
INSERT INTO option_items (option_group_id, name, extra_price, is_available) VALUES
(1, 'Size Tiêu chuẩn (M)', 0.00, TRUE),
(1, 'Size Lớn (L - Gấp đôi bò)', 25000.00, TRUE),
(2, 'Thêm Phô Mai Cheddar', 10000.00, TRUE),
(2, 'Thêm Trứng Ốp La', 8000.00, TRUE),
(3, 'Ly Vừa (M)', 0.00, TRUE),
(3, 'Ly Lớn (L)', 7000.00, TRUE),
(4, 'Trân châu đen', 5000.00, TRUE),
(4, 'Pudding trứng', 7000.00, TRUE);

-- 10. Mã giảm giá (vouchers)
INSERT INTO vouchers (code, restaurant_id, discount_type, discount_value, max_discount, min_order_amount, usage_limit, used_count, valid_from, valid_to, is_active) VALUES
('FREESHIP15K', NULL, 'FIXED', 15000.00, 15000.00, 80000.00, 500, 12, NOW() - INTERVAL '5 days', NOW() + INTERVAL '30 days', TRUE),
('BURGER20', 1, 'PERCENT', 20.00, 30000.00, 100000.00, 100, 5, NOW() - INTERVAL '2 days', NOW() + INTERVAL '15 days', TRUE);

-- 11. Đơn hàng mẫu (orders)
INSERT INTO orders (order_code, customer_id, restaurant_id, driver_id, voucher_id, delivery_address, delivery_lat, delivery_lng, customer_note, payment_method, payment_status, subtotal, shipping_fee, discount_amount, total_amount, status, confirmed_at, picked_up_at, completed_at) VALUES
('ORD-20261215-001', 6, 1, 4, 1, 'Số 15 Phạm Hùng, Nam Từ Liêm, Hà Nội', 21.0285110, 105.7812340, 'Gọi điện khi tới cổng tòa nhà', 'COD', 'COD_COLLECTED', 107000.00, 18000.00, 15000.00, 110000.00, 'DELIVERED', NOW() - INTERVAL '45 minutes', NOW() - INTERVAL '25 minutes', NOW() - INTERVAL '10 minutes'),
('ORD-20261215-002', 7, 2, 5, NULL, 'Số 88 Xuân Thủy, Cầu Giấy, Hà Nội', 21.0367800, 105.7824500, 'Ít đá giúp mình', 'ONLINE_SIMULATED', 'PAID', 112000.00, 16000.00, 0.00, 128000.00, 'PICKED_UP', NOW() - INTERVAL '20 minutes', NOW() - INTERVAL '5 minutes', NULL);

-- 12. Chi tiết đơn hàng (order_items)
INSERT INTO order_items (order_id, menu_item_id, item_name_snapshot, quantity, unit_price, selected_options_snapshot, total_price) VALUES
(1, 1, 'Burger Bò Phô Mai Đặc Biệt', 1, 75000.00, '[{"group_name": "Chọn kích cỡ Burger", "item_name": "Size Tiêu chuẩn (M)", "extra_price": 0}, {"group_name": "Thêm Topping Burger", "item_name": "Thêm Phô Mai Cheddar", "extra_price": 10000}]'::jsonb, 75000.00),
(1, 2, 'Khoai Tây Chiên Lắc Phô Mai', 1, 32000.00, '[]'::jsonb, 32000.00),
(2, 3, 'Combo 2 Miếng Gà Giòn Cay', 1, 72000.00, '[]'::jsonb, 72000.00),
(2, 4, 'Trà Sữa Trân Châu Đường Đen', 1, 40000.00, '[{"group_name": "Chọn kích cỡ Ly", "item_name": "Ly Vừa (M)", "extra_price": 0}, {"group_name": "Chọn Topping Trà Sữa", "item_name": "Trân châu đen", "extra_price": 5000}]'::jsonb, 40000.00);

-- 13. Lịch sử trạng thái đơn hàng (order_status_history)
INSERT INTO order_status_history (order_id, old_status, new_status, changed_by, note) VALUES
(1, NULL, 'PENDING', 6, 'Khách hàng đặt đơn mới'),
(1, 'PENDING', 'CONFIRMED', 2, 'Quán xác nhận đơn hàng'),
(1, 'CONFIRMED', 'PICKED_UP', 4, 'Tài xế đã lấy món tại quán'),
(1, 'PICKED_UP', 'DELIVERED', 4, 'Giao hàng thành công và thu tiền mặt COD');

-- 14. Thanh toán (payments)
INSERT INTO payments (order_id, payment_method, transaction_code, amount, payment_status, paid_at) VALUES
(1, 'COD', 'COD-20261215-001', 110000.00, 'PAID', NOW() - INTERVAL '10 minutes'),
(2, 'ONLINE_SIMULATED', 'VNPAY-SIM-998877', 128000.00, 'PAID', NOW() - INTERVAL '22 minutes');

-- 15. Tin nhắn chat (order_messages)
INSERT INTO order_messages (order_id, sender_id, sender_role, content) VALUES
(2, 7, 'CUSTOMER', 'Anh ơi tới cổng đại học Quốc Gia gọi em nhé.'),
(2, 5, 'DRIVER', 'Ok bạn, mình đang di chuyển trên đường Xuân Thủy khoảng 5 phút nữa tới.');

-- 16. Lịch sử vị trí tài xế (driver_locations)
INSERT INTO driver_locations (driver_id, order_id, latitude, longitude) VALUES
(5, 2, 21.0280000, 105.7750000),
(5, 2, 21.0325000, 105.7798000),
(5, 2, 21.0352000, 105.7851000);

-- 17. Nhật ký sự cố (order_incidents)
INSERT INTO order_incidents (order_id, reported_by, reason_code, description, resolution_status) VALUES
(1, 4, 'OTHER', 'Khách hẹn chờ thêm 3 phút ở sảnh bảo vệ, đã bàn giao thành công.', 'RESOLVED');

-- 18. Nhật ký Chatbot hỗ trợ tài xế (driver_chatbot_logs)
INSERT INTO driver_chatbot_logs (driver_id, order_id, question, detected_intent, bot_reply) VALUES
(4, 1, 'Hạn mức tiền mặt COD tối đa được giữ trước khi nộp đối soát là bao nhiêu?', 'COD_RULE', 'Hạn mức giữ tiền mặt COD tối đa là 1.000.000 VNĐ. Hiện tại bạn đang giữ 145.000 VNĐ và vẫn có thể tiếp tục nhận đơn COD.');

-- 19. Giao dịch ví & đối soát (wallet_transactions)
INSERT INTO wallet_transactions (user_id, order_id, transaction_type, amount, description) VALUES
(2, 1, 'RESTAURANT_REVENUE', 78200.00, 'Doanh thu đơn ORD-20261215-001 sau trừ chiết khấu 15%'),
(4, 1, 'DELIVERY_FEE', 18000.00, 'Phí giao hàng đơn ORD-20261215-001'),
(4, 1, 'COD_COLLECTED', -110000.00, 'Ghi nợ tiền mặt COD thu hộ khách đơn ORD-20261215-001');

-- 20. Đánh giá (reviews)
INSERT INTO reviews (order_id, customer_id, restaurant_id, driver_id, restaurant_rating, driver_rating, comment) VALUES
(1, 6, 1, 4, 5, 5, 'Burger nóng hổi, tài xế giao rất nhanh và lịch sự.');

-- 21. Thông báo (notifications)
INSERT INTO notifications (user_id, title, content, notification_type, is_read) VALUES
(6, 'Đơn hàng ORD-20261215-001 đã giao thành công', 'Cảm ơn bạn đã đặt món! Hãy đánh giá trải nghiệm món ăn và tài xế nhé.', 'ORDER_STATUS', TRUE),
(7, 'Tài xế đang trên đường giao hàng', 'Tài xế Hoàng Quốc Bảo đã lấy món và đang di chuyển tới địa chỉ của bạn.', 'DELIVERY', FALSE);