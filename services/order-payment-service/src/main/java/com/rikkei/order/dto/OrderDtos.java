package com.rikkei.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class OrderDtos {

    public record OrderItemRequest(
            @NotNull Long productId,
            @NotBlank String productName,
            BigDecimal unitPrice,
            @NotNull @Min(1) Integer quantity
    ) {}

    public record CreateOrderRequest(
            @NotNull Long restaurantId,
            @NotBlank String deliveryAddress,
            String note,
            @NotBlank String paymentMethod,
            @NotEmpty @Valid List<OrderItemRequest> items
    ) {}

    public record UpdateOrderStatusRequest(
            @NotBlank String status,
            String reason
    ) {}

    public record CancelOrderRequest(
            String reason
    ) {}

    public record DeliveryStatusRequest(
            @NotBlank String status,
            String note
    ) {}

    public record RefundRequest(
            BigDecimal amount,
            String reason
    ) {}

    public record GatewayCheckoutResponse(
            Long orderId,
            Long paymentId,
            String method,
            String paymentUrl,
            String status
    ) {}

    public record MoMoIpnRequest(
            Long orderId,
            String requestId,
            String transId,
            int resultCode,
            String message,
            String signature
    ) {}

    public record OrderItemResponse(
            Long id,
            Long productId,
            String productName,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal subtotal
    ) {}

    public record OrderResponse(
            Long id,
            Long userId,
            Long restaurantId,
            String status,
            BigDecimal totalAmount,
            String deliveryAddress,
            String note,
            String paymentMethod,
            String paymentStatus,
            Instant createdAt,
            Instant updatedAt,
            List<OrderItemResponse> items
    ) {}

    public record PageResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean last
    ) {}

    public record OrderStatusHistoryResponse(
            Long id,
            Long orderId,
            String fromStatus,
            String toStatus,
            Long changedByUserId,
            String reason,
            Instant createdAt
    ) {}

    public record PaymentResponse(
            Long id,
            Long orderId,
            String method,
            String status,
            BigDecimal amount,
            BigDecimal refundedAmount,
            String refundReason,
            String transactionCode,
            Instant paidAt,
            Instant refundedAt,
            Instant createdAt
    ) {}

    public record RevenueStatsResponse(
            Long restaurantId,
            Instant from,
            Instant to,
            long totalOrders,
            long completedOrders,
            BigDecimal grossRevenue,
            BigDecimal refundedAmount,
            BigDecimal netRevenue
    ) {}

    public record GatewayCallbackResult(
            boolean accepted,
            String message,
            Map<String, Object> extra
    ) {}
}