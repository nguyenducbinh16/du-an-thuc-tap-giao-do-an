package com.rikkei.dispatch.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TrackingResponse(
        Long orderId, Long driverId, String status,
        BigDecimal latitude, BigDecimal longitude,
        BigDecimal remainingKm, Integer etaMinutes,
        Instant updatedAt, List<DeliveryTrackingItem> history
) {
    public record DeliveryTrackingItem(
            String status, BigDecimal latitude, BigDecimal longitude,
            BigDecimal remainingKm, Integer etaMinutes, String note, Instant updatedAt
    ) {}
}