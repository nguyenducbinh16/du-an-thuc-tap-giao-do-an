package com.rikkei.order.controller;

import com.rikkei.order.common.ApiResponse;
import com.rikkei.order.dto.OrderDtos.*;
import com.rikkei.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public ApiResponse<OrderResponse> createOrder(
            Authentication auth,
            @Valid @RequestBody CreateOrderRequest req
    ) {
        return ApiResponse.ok("Tạo đơn hàng thành công", orderService.createOrder(extractUserId(auth), req));
    }

    @GetMapping("/orders/me")
    public ApiResponse<?> getMyOrders(
            Authentication auth,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        Long userId = extractUserId(auth);
        if (page != null || size != null) {
            Pageable pageable = PageRequest.of(
                    page != null ? Math.max(0, page) : 0,
                    size != null ? Math.min(100, Math.max(1, size)) : 20
            );
            return ApiResponse.ok("OK", orderService.getMyOrdersPaged(userId, pageable));
        }
        return ApiResponse.ok("OK", orderService.getMyOrders(userId));
    }

    @GetMapping("/restaurants/{restaurantId}/orders")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT','SHIPPER')")
    public ApiResponse<?> getRestaurantOrders(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        if (page != null || size != null) {
            Pageable pageable = PageRequest.of(
                    page != null ? Math.max(0, page) : 0,
                    size != null ? Math.min(100, Math.max(1, size)) : 20
            );
            return ApiResponse.ok("OK", orderService.getRestaurantOrdersPaged(restaurantId, pageable));
        }
        return ApiResponse.ok("OK", orderService.getRestaurantOrders(restaurantId));
    }

    @GetMapping("/orders/{orderId}")
    public ApiResponse<OrderResponse> getById(Authentication auth, @PathVariable Long orderId) {
        return ApiResponse.ok("OK", orderService.getById(orderId, extractUserId(auth), extractRoles(auth)));
    }

    @PatchMapping("/orders/{orderId}/status")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT','SHIPPER')")
    public ApiResponse<OrderResponse> updateStatus(
            Authentication auth,
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest req
    ) {
        return ApiResponse.ok("Cập nhật trạng thái thành công",
                orderService.updateStatus(orderId, req.status(), extractUserId(auth), req.reason(), extractRoles(auth)));
    }

    @PostMapping("/orders/{orderId}/cancel")
    public ApiResponse<OrderResponse> cancelOrder(
            Authentication auth,
            @PathVariable Long orderId,
            @RequestBody(required = false) CancelOrderRequest req
    ) {
        return ApiResponse.ok("Hủy đơn hàng thành công",
                orderService.cancelOrder(orderId, extractUserId(auth), req != null ? req.reason() : null, extractRoles(auth)));
    }

    @GetMapping("/orders/{orderId}/history")
    public ApiResponse<List<OrderStatusHistoryResponse>> getOrderHistory(Authentication auth, @PathVariable Long orderId) {
        return ApiResponse.ok("OK", orderService.getStatusHistory(orderId, extractUserId(auth), extractRoles(auth)));
    }

    @PostMapping("/orders/{orderId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')")
    public ApiResponse<OrderResponse> confirmOrder(Authentication auth, @PathVariable Long orderId) {
        return ApiResponse.ok("Xác nhận nhận đơn thành công",
                orderService.confirmOrder(orderId, extractUserId(auth), extractRoles(auth)));
    }

    @PatchMapping("/orders/{orderId}/delivery-status")
    @PreAuthorize("hasAnyRole('ADMIN','SHIPPER','RESTAURANT')")
    public ApiResponse<OrderResponse> updateDeliveryStatus(
            Authentication auth,
            @PathVariable Long orderId,
            @Valid @RequestBody DeliveryStatusRequest req
    ) {
        return ApiResponse.ok("Cập nhật trạng thái giao hàng thành công",
                orderService.updateDeliveryStatus(orderId, extractUserId(auth), req.status(), req.note(), extractRoles(auth)));
    }

    @PostMapping("/payments/orders/{orderId}/checkout")
    public ApiResponse<GatewayCheckoutResponse> createGatewayCheckout(
            Authentication auth,
            @PathVariable Long orderId,
            HttpServletRequest request
    ) {
        return ApiResponse.ok("Tạo liên kết thanh toán thành công",
                orderService.createGatewayCheckout(orderId, extractUserId(auth), extractRoles(auth), request.getRemoteAddr()));
    }

    @GetMapping("/payments/vnpay/ipn")
    public GatewayCallbackResult vnPayIpn(@RequestParam Map<String, String> params) {
        return orderService.handleVnPayCallback(params);
    }

    @PostMapping("/payments/momo/ipn")
    public GatewayCallbackResult momoIpn(@RequestBody MoMoIpnRequest req) {
        return orderService.handleMoMoIpn(req);
    }

    @GetMapping("/payments")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')")
    public ApiResponse<List<PaymentResponse>> getPayments(
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok("OK", orderService.getPayments(orderId, status));
    }

    @GetMapping("/payments/{paymentId}")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')")
    public ApiResponse<PaymentResponse> getPaymentById(@PathVariable Long paymentId) {
        return ApiResponse.ok("OK", orderService.getPaymentById(paymentId));
    }

    @PostMapping("/payments/orders/{orderId}/pay")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT','SHIPPER')")
    public ApiResponse<OrderResponse> markPaid(
            Authentication auth,
            @PathVariable Long orderId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return ApiResponse.ok("Thanh toán thành công", orderService.markPaid(orderId, idempotencyKey, extractRoles(auth)));
    }

    @PostMapping("/payments/{paymentId}/refund")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')")
    public ApiResponse<PaymentResponse> refundPayment(
            Authentication auth,
            @PathVariable Long paymentId,
            @RequestBody(required = false) RefundRequest req
    ) {
        return ApiResponse.ok("Hoàn tiền thành công",
                orderService.refundPayment(paymentId, extractUserId(auth), req, extractRoles(auth)));
    }

    @GetMapping("/orders/stats/revenue")
    @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')")
    public ApiResponse<RevenueStatsResponse> getRevenueStats(
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to
    ) {
        return ApiResponse.ok("OK", orderService.getRevenueStats(restaurantId, from, to));
    }

    private Set<String> extractRoles(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) return Set.of();
        return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
    }

    private Long extractUserId(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof Map<?, ?> principal) {
            Object raw = principal.get("userId");
            if (raw instanceof Number n) return n.longValue();
            if (raw != null) {
                String s = raw.toString().trim();
                if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) return Long.parseLong(s);
            }
        }
        if (auth != null && auth.getName() != null && auth.getName().matches("\\d+")) {
            return Long.parseLong(auth.getName());
        }
        throw new IllegalArgumentException("Không xác định được userId từ JWT");
    }
}