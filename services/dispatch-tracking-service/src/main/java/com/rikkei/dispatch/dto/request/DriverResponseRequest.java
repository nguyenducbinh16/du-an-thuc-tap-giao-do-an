package com.rikkei.dispatch.dto.request;

import jakarta.validation.constraints.NotNull;

public record DriverResponseRequest(
        @NotNull Long driverId,
        @NotNull Boolean accept,
        String rejectReason
) {}