package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationEventRequest(
    @NotNull Long userId,
    @NotBlank String title,
    @NotBlank String message,
    @NotBlank String type,
    Long referenceId
) {}