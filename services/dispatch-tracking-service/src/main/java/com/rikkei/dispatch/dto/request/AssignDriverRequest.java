package com.rikkei.dispatch.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AssignDriverRequest(
        @NotNull Long orderId,
        BigDecimal pickupLat,
        BigDecimal pickupLng,
        BigDecimal dropoffLat,
        BigDecimal dropoffLng
) {}