package com.rikkei.interaction.dto.request;

import com.rikkei.interaction.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;

public record ComplaintStatusRequest(
    @NotNull ComplaintStatus status,
    String adminResponse
) {}