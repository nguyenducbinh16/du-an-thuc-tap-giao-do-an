package com.rikkei.interaction.dto.request;

import com.rikkei.interaction.enums.FavoriteTargetType;
import jakarta.validation.constraints.NotNull;

public record FavoriteRequest(
    @NotNull FavoriteTargetType targetType,
    @NotNull Long targetId
) {}