package com.rikkei.dispatch.dto.response;

import com.rikkei.dispatch.entity.Dispatch;
import com.rikkei.dispatch.enums.DispatchStatus;
import java.time.Instant;

public record DispatchResponse(
        Long id, Long orderId, Long driverId, DispatchStatus status,
        String failureReason, Instant assignedAt, Instant acceptedAt,
        Instant pickedUpAt, Instant completedAt
) {
    public static DispatchResponse from(Dispatch d) {
        return new DispatchResponse(
                d.getId(), d.getOrderId(), d.getDriverId(), d.getStatus(),
                d.getFailureReason(), d.getAssignedAt(), d.getAcceptedAt(),
                d.getPickedUpAt(), d.getCompletedAt()
        );
    }
}