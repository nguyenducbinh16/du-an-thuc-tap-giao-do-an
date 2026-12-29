package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateReviewRequest(
    @NotNull Long targetId,
    @NotNull Long orderId,
    @NotNull @Min(1) @Max(5) Integer rating,
    @Min(1) @Max(5) Integer attitudeRating,
    @Min(1) @Max(5) Integer deliveryRating,
    String comment,
    String imageUrl
) {}