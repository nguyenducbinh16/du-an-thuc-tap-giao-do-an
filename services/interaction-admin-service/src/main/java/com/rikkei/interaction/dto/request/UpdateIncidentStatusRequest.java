package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateIncidentStatusRequest(
        @NotBlank @Size(max = 32) String status,
        @Size(max = 1000) String resolutionNote
) {}
