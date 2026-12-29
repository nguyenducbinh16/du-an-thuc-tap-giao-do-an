package com.rikkei.order.service;

import com.rikkei.order.dto.OrderDtos.*;
import com.rikkei.order.entity.Order;
import com.rikkei.order.entity.OrderItem;
import com.rikkei.order.entity.OrderStatusHistory;
import com.rikkei.order.entity.Payment;
import com.rikkei.order.repository.OrderRepository;
import com.rikkei.order.repository.OrderStatusHistoryRepository;
import com.rikkei.order.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING", "CONFIRMED", "PREPARING", "READY",
            "PICKED_UP", "DELIVERING", "DELIVERED", "COMPLETED", "CANCELLED"
    );

    private static final Set<String> DELIVERY_STATUSES = Set.of(
            "PICKED_UP", "DELIVERING", "DELIVERED"
    );

    private static final Set<String> PAID_OR_REFUNDED_STATUSES = Set.of(
            "PAID", "PARTIALLY_REFUNDED", "REFUNDED"
    );

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "PENDING", Set.of("CONFIRMED", "CANCELLED"),
            "CONFIRMED", Set.of("PREPARING", "CANCELLED"),
            "PREPARING", Set.of("READY", "CANCELLED"),
            "READY", Set.of("PICKED_UP", "CANCELLED"),
            "PICKED_UP", Set.of("DELIVERING"),
            "DELIVERING", Set.of("DELIVERED"),
            "DELIVERED", Set.of("COMPLETED"),
            "COMPLETED", Set.of(),
            "CANCELLED", Set.of()
    );

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final RestaurantMenuClient restaurantMenuClient;
    private final PaymentGatewayService paymentGatewayService;

    @Value("${app.payment.allow-manual-gateway-pay:true}")
    private boolean allowManualGatewayPay;

    public OrderService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            OrderStatusHistoryRepository historyRepository,
            RestaurantMenuClient restaurantMenuClient,
            PaymentGatewayService paymentGatewayService
    ) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.historyRepository = historyRepository;
        this.restaurantMenuClient = restaurantMenuClient;
        this.paymentGatewayService = paymentGatewayService;
    }

    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest req) {
        Order order = new Order();
        order.setUserId(userId);
        order.setRestaurantId(req.restaurantId());
        order.setDeliveryAddress(req.deliveryAddress().trim());
        order.setNote(req.note() != null ? req.note().trim() : null);
        order.setStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (OrderItemRequest itemReq : req.items()) {
            RestaurantMenuClient.VerifiedMenuItem verified = restaurantMenuClient.verifyItem(
                    req.restaurantId(),
                    itemReq.productId(),
                    itemReq.productName().trim(),
                    itemReq.unitPrice()
            );
            BigDecimal authoritativePrice = verified.price();
            BigDecimal subtotal = authoritativePrice.multiply(BigDecimal.valueOf(itemReq.quantity()));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(itemReq.productId());
            item.setProductName(verified.name());
            item.setUnitPrice(authoritativePrice);
            item.setQuantity(itemReq.quantity());
            item.setSubtotal(subtotal);
            items.add(item);
            total = total.add(subtotal);
        }

        order.setItems(items);
        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);

        String method = req.paymentMethod().trim().toUpperCase();
        Payment payment = new Payment();
        payment.setOrderId(savedOrder.getId());
        payment.setMethod(method);
        payment.setStatus("UNPAID");
        payment.setAmount(total);
        Payment savedPayment = paymentRepository.save(payment);

        recordHistory(savedOrder.getId(), null, "PENDING", userId, "Tạo đơn hàng");
        return toResponse(savedOrder, savedPayment);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getMyOrdersPaged(Long userId, Pageable pageable) {
        return toPageResponse(orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getRestaurantOrdersPaged(Long restaurantId, Pageable pageable) {
        return toPageResponse(orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId, pageable));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long userId) {
        return mapOrdersWithPayments(orderRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getRestaurantOrders(Long restaurantId) {
        return mapOrdersWithPayments(orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId));
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long orderId, Long userId, Set<String> roles) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        if (!canAccessOrder(order, userId, roles)) {
            throw new AccessDeniedException("Bạn không có quyền xem đơn hàng #" + orderId);
        }
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return toResponse(order, payment);
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, String rawStatus) {
        return updateStatus(orderId, rawStatus, null, null, Set.of("ROLE_ADMIN"));
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, String rawStatus, Long userId, String reason, Set<String> roles) {
        requireAnyRole(roles, Set.of("ROLE_ADMIN", "ROLE_RESTAURANT", "ROLE_SHIPPER"), "cập nhật trạng thái đơn hàng");
        String status = rawStatus.trim().toUpperCase();
        if (!VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ: " + status);
        }

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        String oldStatus = order.getStatus();
        validateTransition(oldStatus, status);

        order.setStatus(status);
        Order saved = orderRepository.save(order);
        recordHistory(orderId, oldStatus, status, userId, reason);

        Payment payment = paymentRepository.findByOrderIdForUpdate(orderId).orElse(null);
        if (payment != null && "COMPLETED".equals(status) && "COD".equals(payment.getMethod())) {
            payment.setStatus("PAID");
            payment.setPaidAt(Instant.now());
            payment = paymentRepository.save(payment);
        }
        return toResponse(saved, payment);
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId, String reason, Set<String> roles) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        if (!canAccessOrder(order, userId, roles)) {
            throw new AccessDeniedException("Bạn không có quyền hủy đơn hàng #" + orderId);
        }
        if ("COMPLETED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new IllegalStateException("Không thể hủy đơn ở trạng thái: " + order.getStatus());
        }

        String oldStatus = order.getStatus();
        validateTransition(oldStatus, "CANCELLED");
        order.setStatus("CANCELLED");
        Order saved = orderRepository.save(order);
        recordHistory(orderId, oldStatus, "CANCELLED", userId,
                (reason != null && !reason.isBlank()) ? reason.trim() : "Hủy đơn hàng");

        Payment payment = paymentRepository.findByOrderIdForUpdate(orderId).orElse(null);
        if (payment != null && ("PAID".equals(payment.getStatus()) || "PARTIALLY_REFUNDED".equals(payment.getStatus()))) {
            if ("COD".equals(payment.getMethod())) {
                refundPaymentInternal(payment, userId, null, "Hoàn tiền COD do hủy đơn");
            } else {
                payment.setStatus("REFUND_PENDING");
                payment.setRefundReason("Chờ hoàn tiền cổng thanh toán do hủy đơn");
                payment = paymentRepository.save(payment);
                recordHistory(orderId, "CANCELLED", "REFUND_PENDING", userId, "Đánh dấu chờ hoàn tiền online");
            }
        }
        return toResponse(saved, payment);
    }

    @Transactional(readOnly = true)
    public List<OrderStatusHistoryResponse> getStatusHistory(Long orderId, Long userId, Set<String> roles) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        if (!canAccessOrder(order, userId, roles)) {
            throw new AccessDeniedException("Bạn không có quyền xem lịch sử đơn hàng #" + orderId);
        }
        return historyRepository.findByOrderIdOrderByCreatedAtDesc(orderId).stream()
                .map(h -> new OrderStatusHistoryResponse(
                        h.getId(), h.getOrderId(), h.getFromStatus(),
                        h.getToStatus(), h.getChangedByUserId(), h.getReason(), h.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public OrderResponse confirmOrder(Long orderId, Long userId, Set<String> roles) {
        requireAnyRole(roles, Set.of("ROLE_ADMIN", "ROLE_RESTAURANT"), "xác nhận nhận đơn");
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Chỉ có thể xác nhận đơn ở trạng thái PENDING");
        }
        String oldStatus = order.getStatus();
        order.setStatus("CONFIRMED");
        Order saved = orderRepository.save(order);
        recordHistory(orderId, oldStatus, "CONFIRMED", userId, "Nhà hàng xác nhận đơn");

        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return toResponse(saved, payment);
    }

    @Transactional
    public OrderResponse updateDeliveryStatus(Long orderId, Long userId, String rawStatus, String note, Set<String> roles) {
        requireAnyRole(roles, Set.of("ROLE_ADMIN", "ROLE_SHIPPER", "ROLE_RESTAURANT"), "cập nhật trạng thái giao hàng");
        String status = rawStatus.trim().toUpperCase();
        if (!DELIVERY_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Trạng thái giao hàng không hợp lệ: " + status);
        }
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        String oldStatus = order.getStatus();
        validateTransition(oldStatus, status);

        order.setStatus(status);
        Order saved = orderRepository.save(order);
        recordHistory(orderId, oldStatus, status, userId, note);

        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return toResponse(saved, payment);
    }

    @Transactional
    public GatewayCheckoutResponse createGatewayCheckout(Long orderId, Long userId, Set<String> roles, String clientIp) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        if (!canAccessOrder(order, userId, roles)) {
            throw new AccessDeniedException("Bạn không có quyền thanh toán đơn hàng #" + orderId);
        }
        Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thanh toán cho đơn #" + orderId));

        String method = payment.getMethod().toUpperCase(Locale.ROOT);
        String url;
        if ("VNPAY".equals(method)) {
            url = paymentGatewayService.createVnPayPaymentUrl(order, payment, clientIp);
        } else if ("MOMO".equals(method)) {
            url = paymentGatewayService.createMoMoCheckoutPayload(order, payment);
        } else {
            throw new IllegalArgumentException("Phương thức không hỗ trợ tạo URL thanh toán: " + method);
        }
        if ("UNPAID".equals(payment.getStatus())) {
            payment.setStatus("PENDING_GATEWAY");
            payment = paymentRepository.save(payment);
        }
        return new GatewayCheckoutResponse(order.getId(), payment.getId(), method, url, payment.getStatus());
    }

    @Transactional
    public GatewayCallbackResult handleVnPayCallback(Map<String, String> params) {
        if (!paymentGatewayService.verifyVnPaySignature(params)) {
            return new GatewayCallbackResult(false, "Chữ ký VNPay không hợp lệ", Map.of());
        }
        Long orderId = Long.parseLong(params.get("vnp_TxnRef"));
        String rspCode = params.get("vnp_ResponseCode");
        String txNo = params.get("vnp_TransactionNo");

        Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy payment cho đơn #" + orderId));

        String idempKey = "VNPAY-" + txNo;
        if (StringUtils.hasText(txNo) && idempKey.equals(payment.getIdempotencyKey()) && "PAID".equals(payment.getStatus())) {
            return new GatewayCallbackResult(true, "Đã xử lý giao dịch VNPay trước đó", Map.of("orderId", orderId));
        }

        if ("00".equals(rspCode)) {
            payment.setStatus("PAID");
            payment.setPaidAt(Instant.now());
            payment.setTransactionCode(txNo);
            payment.setIdempotencyKey(idempKey);
            paymentRepository.save(payment);
            recordHistory(orderId, null, "PAID", null, "VNPay IPN thành công #" + txNo);
            return new GatewayCallbackResult(true, "Thanh toán VNPay thành công", Map.of("orderId", orderId));
        }
        payment.setStatus("FAILED");
        paymentRepository.save(payment);
        return new GatewayCallbackResult(false, "Thanh toán VNPay thất bại: " + rspCode, Map.of("orderId", orderId));
    }

    @Transactional
    public GatewayCallbackResult handleMoMoIpn(MoMoIpnRequest req) {
        String rawData = "orderId=" + req.orderId() + "&requestId=" + req.requestId() + "&resultCode=" + req.resultCode();
        if (!paymentGatewayService.verifyMoMoSignature(rawData, req.signature())) {
            return new GatewayCallbackResult(false, "Chữ ký MoMo không hợp lệ", Map.of());
        }
        Payment payment = paymentRepository.findByOrderIdForUpdate(req.orderId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy payment cho đơn #" + req.orderId()));

        String idempKey = "MOMO-" + req.transId();
        if (StringUtils.hasText(req.transId()) && idempKey.equals(payment.getIdempotencyKey()) && "PAID".equals(payment.getStatus())) {
            return new GatewayCallbackResult(true, "Đã xử lý IPN MoMo trước đó", Map.of("orderId", req.orderId()));
        }

        if (req.resultCode() == 0) {
            payment.setStatus("PAID");
            payment.setPaidAt(Instant.now());
            payment.setTransactionCode(req.transId());
            payment.setIdempotencyKey(idempKey);
            paymentRepository.save(payment);
            recordHistory(req.orderId(), null, "PAID", null, "MoMo IPN thành công #" + req.transId());
            return new GatewayCallbackResult(true, "Thanh toán MoMo thành công", Map.of("orderId", req.orderId()));
        }
        payment.setStatus("FAILED");
        paymentRepository.save(payment);
        return new GatewayCallbackResult(false, "Thanh toán MoMo thất bại", Map.of("orderId", req.orderId()));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPayments(Long orderId, String status) {
        List<Payment> source;
        if (orderId != null) {
            source = paymentRepository.findByOrderId(orderId).map(List::of).orElse(List.of());
        } else if (status != null && !status.isBlank()) {
            source = paymentRepository.findByStatusIgnoreCaseOrderByCreatedAtDesc(status.trim());
        } else {
            source = paymentRepository.findAllByOrderByCreatedAtDesc();
        }
        return source.stream()
                .filter(p -> status == null || status.isBlank() || status.equalsIgnoreCase(p.getStatus()))
                .map(this::toPaymentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment p = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thanh toán #" + paymentId));
        return toPaymentResponse(p);
    }

    @Transactional
    public OrderResponse markPaid(Long orderId) {
        return markPaid(orderId, null, Set.of("ROLE_ADMIN", "ROLE_RESTAURANT", "ROLE_SHIPPER"));
    }

    @Transactional
    public OrderResponse markPaid(Long orderId, String idempotencyKey, Set<String> roles) {
        requireAnyRole(roles, Set.of("ROLE_ADMIN", "ROLE_RESTAURANT", "ROLE_SHIPPER"), "xác nhận thanh toán");
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));
        if ("CANCELLED".equals(order.getStatus())) {
            throw new IllegalStateException("Không thể xác nhận thanh toán cho đơn đã hủy");
        }
        Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thanh toán cho đơn #" + orderId));

        if (StringUtils.hasText(idempotencyKey)) {
            Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey.trim());
            if (existing.isPresent() && "PAID".equals(existing.get().getStatus())) {
                return toResponse(order, existing.get());
            }
        }

        String method = payment.getMethod() != null ? payment.getMethod().toUpperCase(Locale.ROOT) : "COD";
        if (!"COD".equals(method) && !allowManualGatewayPay) {
            throw new IllegalStateException("Phương thức " + method + " phải xác nhận qua callback/IPN");
        }

        if (!"PAID".equals(payment.getStatus())) {
            payment.setStatus("PAID");
            payment.setPaidAt(Instant.now());
            if (StringUtils.hasText(idempotencyKey)) payment.setIdempotencyKey(idempotencyKey.trim());
            payment = paymentRepository.save(payment);
            recordHistory(orderId, order.getStatus(), order.getStatus(), null, "Xác nhận thanh toán (" + method + ")");
        }
        return toResponse(order, payment);
    }

    @Transactional
    public PaymentResponse refundPayment(Long paymentId, Long userId, RefundRequest req, Set<String> roles) {
        requireAnyRole(roles, Set.of("ROLE_ADMIN", "ROLE_RESTAURANT"), "hoàn tiền");
        Payment p = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thanh toán #" + paymentId));
        Payment saved = refundPaymentInternal(p, userId, req != null ? req.amount() : null, req != null ? req.reason() : "Hoàn tiền");
        return toPaymentResponse(saved);
    }

    private Payment refundPaymentInternal(Payment p, Long userId, BigDecimal requestedAmount, String reason) {
        if (!Set.of("PAID", "PARTIALLY_REFUNDED", "REFUND_PENDING").contains(p.getStatus())) {
            throw new IllegalStateException("Thanh toán không thể hoàn tiền ở trạng thái: " + p.getStatus());
        }
        BigDecimal baseAmount = p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO;
        BigDecimal currentRefund = p.getRefundedAmount() != null ? p.getRefundedAmount() : BigDecimal.ZERO;
        BigDecimal refundAmt = (requestedAmount != null) ? requestedAmount : baseAmount.subtract(currentRefund);
        if (refundAmt.compareTo(BigDecimal.ZERO) <= 0 || currentRefund.add(refundAmt).compareTo(baseAmount) > 0) {
            throw new IllegalArgumentException("Số tiền hoàn không hợp lệ");
        }
        BigDecimal newRefund = currentRefund.add(refundAmt);
        p.setRefundedAmount(newRefund);
        p.setRefundReason(StringUtils.hasText(reason) ? reason.trim() : "Hoàn tiền");
        p.setRefundedAt(Instant.now());
        p.setStatus(newRefund.compareTo(baseAmount) == 0 ? "REFUNDED" : "PARTIALLY_REFUNDED");
        Payment saved = paymentRepository.save(p);
        recordHistory(p.getOrderId(), null, "REFUND_UPDATED", userId, "Hoàn tiền: " + refundAmt);
        return saved;
    }

    @Transactional(readOnly = true)
    public RevenueStatsResponse getRevenueStats(Long restaurantId, Instant from, Instant to) {
        Instant effectiveFrom = (from != null) ? from : Instant.EPOCH;
        Instant effectiveTo = (to != null) ? to : Instant.now();
        List<Order> orders = (restaurantId != null)
                ? orderRepository.findByRestaurantIdAndCreatedAtBetweenOrderByCreatedAtDesc(restaurantId, effectiveFrom, effectiveTo)
                : orderRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(effectiveFrom, effectiveTo);

        List<Long> orderIds = orders.stream().map(Order::getId).toList();
        Map<Long, Payment> paymentMap = paymentMapByOrderIds(orderIds);

        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal refunded = BigDecimal.ZERO;
        long completed = 0;

        for (Order o : orders) {
            if ("COMPLETED".equals(o.getStatus())) completed++;
            Payment p = paymentMap.get(o.getId());
            if (p != null && PAID_OR_REFUNDED_STATUSES.contains(p.getStatus())) {
                gross = gross.add(p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO);
                refunded = refunded.add(p.getRefundedAmount() != null ? p.getRefundedAmount() : BigDecimal.ZERO);
            }
        }
        return new RevenueStatsResponse(restaurantId, from, to, orders.size(), completed, gross, refunded, gross.subtract(refunded));
    }

    private void validateTransition(String current, String next) {
        if (current.equals(next)) return;
        if (!ALLOWED_TRANSITIONS.getOrDefault(current, Set.of()).contains(next)) {
            throw new IllegalStateException("Không thể chuyển trạng thái từ " + current + " sang " + next);
        }
    }

    private boolean canAccessOrder(Order order, Long userId, Set<String> roles) {
        if (roles != null && (roles.contains("ROLE_ADMIN") || roles.contains("ROLE_RESTAURANT") || roles.contains("ROLE_SHIPPER"))) {
            return true;
        }
        return Objects.equals(order.getUserId(), userId);
    }

    private void requireAnyRole(Set<String> roles, Set<String> allowed, String action) {
        if (roles == null || roles.stream().noneMatch(allowed::contains)) {
            throw new AccessDeniedException("Bạn không có quyền " + action);
        }
    }

    private PageResponse<OrderResponse> toPageResponse(Page<Order> page) {
        return new PageResponse<>(
                mapOrdersWithPayments(page.getContent()),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), page.isLast()
        );
    }

    private List<OrderResponse> mapOrdersWithPayments(List<Order> orders) {
        if (orders.isEmpty()) return List.of();
        Map<Long, Payment> paymentMap = paymentMapByOrderIds(orders.stream().map(Order::getId).toList());
        return orders.stream().map(o -> toResponse(o, paymentMap.get(o.getId()))).toList();
    }

    private Map<Long, Payment> paymentMapByOrderIds(List<Long> orderIds) {
        if (orderIds.isEmpty()) return Map.of();
        return paymentRepository.findByOrderIdIn(orderIds).stream()
                .collect(Collectors.toMap(Payment::getOrderId, p -> p, (a, b) -> a));
    }

    private void recordHistory(Long orderId, String fromStatus, String toStatus, Long userId, String reason) {
        OrderStatusHistory h = new OrderStatusHistory();
        h.setOrderId(orderId);
        h.setFromStatus(fromStatus);
        h.setToStatus(toStatus);
        h.setChangedByUserId(userId);
        h.setReason(reason);
        historyRepository.save(h);
    }

    private PaymentResponse toPaymentResponse(Payment p) {
        return new PaymentResponse(
                p.getId(), p.getOrderId(), p.getMethod(), p.getStatus(),
                p.getAmount(), p.getRefundedAmount(), p.getRefundReason(),
                p.getTransactionCode(), p.getPaidAt(), p.getRefundedAt(), p.getCreatedAt()
        );
    }

    private OrderResponse toResponse(Order o, Payment p) {
        List<OrderItemResponse> itemResponses = o.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getId(), i.getProductId(), i.getProductName(),
                        i.getUnitPrice(), i.getQuantity(), i.getSubtotal()
                )).toList();
        return new OrderResponse(
                o.getId(), o.getUserId(), o.getRestaurantId(), o.getStatus(),
                o.getTotalAmount(), o.getDeliveryAddress(), o.getNote(),
                p != null ? p.getMethod() : null, p != null ? p.getStatus() : null,
                o.getCreatedAt(), o.getUpdatedAt(), itemResponses
        );
    }
}