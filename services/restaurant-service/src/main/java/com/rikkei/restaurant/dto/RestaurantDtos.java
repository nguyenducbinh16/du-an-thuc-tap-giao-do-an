package com.rikkei.restaurant.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public class RestaurantDtos {

    public record UpdateRestaurantRequest(
            @NotBlank String name,
            String description,
            String phone,
            @NotBlank String address,
            @NotNull BigDecimal latitude,
            @NotNull BigDecimal longitude,
            @NotNull @DecimalMin("0.5") BigDecimal deliveryRadiusKm,
            String avatarUrl
    ) {}

    public record StatusRequest(
            @NotBlank String status, // OPEN | PAUSED | CLOSED
            String reason
    ) {}

    public record CategoryRequest(
            @NotBlank String name,
            String description,
            Integer sortOrder
    ) {}

    public record ProductRequest(
            Long categoryId,
            @NotBlank String name,
            String description,
            @NotNull @DecimalMin("0.0") BigDecimal basePrice,
            String imageUrl,
            Boolean isAvailable,
            Boolean isBestSeller,
            LocalTime serveStart,
            LocalTime serveEnd,
            Integer initialStock
    ) {}

    public record UpdateProductRequest(
            Long categoryId,
            @NotBlank String name,
            String description,
            @NotNull @DecimalMin("0.0") BigDecimal basePrice,
            String imageUrl,
            Boolean isBestSeller,
            LocalTime serveStart,
            LocalTime serveEnd
    ) {}

    public record AvailabilityRequest(
            @NotNull Boolean isAvailable
    ) {}

    public record StockAdjustRequest(
            @NotNull Integer stockQuantity
    ) {}

    public record CartItemCheck(
            @NotNull Long productId,
            @NotNull @Positive Integer quantity
    ) {}

    public record ValidateCartRequest(
            @NotNull Long restaurantId,
            Double customerLat,
            Double customerLng,
            List<CartItemCheck> items
    ) {}

    public record ReserveItemRequest(
            @NotNull Long productId,
            @NotNull @Positive Integer quantity
    ) {}

    public record RatingSummaryRequest(
            @NotNull BigDecimal ratingAvg,
            @NotNull Integer ratingCount
    ) {}
}
