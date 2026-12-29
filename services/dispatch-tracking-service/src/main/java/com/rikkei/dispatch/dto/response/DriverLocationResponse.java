package com.rikkei.dispatch.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record DriverLocationResponse(
        Long driverId, BigDecimal latitude, BigDecimal longitude,
        boolean online, boolean busy, Instant recordedAt
) {}