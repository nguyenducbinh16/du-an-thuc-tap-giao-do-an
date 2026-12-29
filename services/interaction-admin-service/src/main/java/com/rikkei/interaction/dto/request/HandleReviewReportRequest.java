package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HandleReviewReportRequest(
        @NotBlank @Size(max = 32) String status,
        boolean hideReview,
        @Size(max = 300) String note
) {}
