package com.rikkei.dispatch.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdateLocationRequest(
        @NotNull Long driverId,
        @NotNull BigDecimal latitude,
        @NotNull BigDecimal longitude,
        Boolean online,
        Boolean busy,
        Long activeOrderId
) {}