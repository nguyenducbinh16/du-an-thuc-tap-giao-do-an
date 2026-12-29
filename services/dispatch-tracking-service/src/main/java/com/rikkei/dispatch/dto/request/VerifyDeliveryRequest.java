package com.rikkei.dispatch.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VerifyDeliveryRequest(
        @NotNull Long orderId,
        @NotBlank String code
) {}