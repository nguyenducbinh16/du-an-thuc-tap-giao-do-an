package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateIncidentRequest(
        Long orderId,
        Long targetId,
        @Size(max = 32) String targetType,
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 500) String imageUrl
) {}
