package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReportReviewRequest(
        @NotBlank @Size(max = 32) String reviewType,
        @NotBlank @Size(max = 500) String reason
) {}
