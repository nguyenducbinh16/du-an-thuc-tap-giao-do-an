package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComplaintRequest(
    @NotNull Long orderId,
    @NotBlank String type,
    @NotBlank String description,
    String evidenceUrl
) {}