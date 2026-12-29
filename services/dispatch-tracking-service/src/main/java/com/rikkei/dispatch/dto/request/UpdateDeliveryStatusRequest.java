package com.rikkei.dispatch.dto.request;

import com.rikkei.dispatch.enums.DeliveryStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateDeliveryStatusRequest(
        @NotNull DeliveryStatus status,
        String reason
) {}