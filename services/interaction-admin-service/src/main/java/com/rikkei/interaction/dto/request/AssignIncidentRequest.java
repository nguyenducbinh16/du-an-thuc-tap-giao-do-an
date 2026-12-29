package com.rikkei.interaction.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AssignIncidentRequest(
        @NotNull Long assigneeId,
        @Size(max = 500) String note
) {}
