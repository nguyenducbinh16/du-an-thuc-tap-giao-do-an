package com.rikkei.dispatch.service;

import com.rikkei.dispatch.dto.request.AssignDriverRequest;
import com.rikkei.dispatch.dto.request.DriverResponseRequest;
import com.rikkei.dispatch.dto.request.UpdateDeliveryStatusRequest;
import com.rikkei.dispatch.dto.response.DispatchResponse;
import com.rikkei.dispatch.entity.Dispatch;
import com.rikkei.dispatch.entity.DriverAssignment;
import com.rikkei.dispatch.enums.DispatchStatus;
import com.rikkei.dispatch.exception.ResourceNotFoundException;
import com.rikkei.dispatch.repository.DispatchRepository;
import com.rikkei.dispatch.repository.DriverLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
public class DispatchService {
    private final DispatchRepository dispatchRepo;
    private final DriverAssignmentService assignmentService;
    private final TrackingService trackingService;
    private final DeliveryVerificationService verificationService;
    private final DriverLocationRepository locationRepo;

    public DispatchService(DispatchRepository dispatchRepo, DriverAssignmentService assignmentService,
                           TrackingService trackingService, DeliveryVerificationService verificationService,
                           DriverLocationRepository locationRepo) {
        this.dispatchRepo = dispatchRepo;
        this.assignmentService = assignmentService;
        this.trackingService = trackingService;
        this.verificationService = verificationService;
        this.locationRepo = locationRepo;
    }

    @Transactional
    public DispatchResponse assignOrder(AssignDriverRequest req) {
        Dispatch d = dispatchRepo.findByOrderId(req.orderId()).orElseGet(Dispatch::new);
        d.setOrderId(req.orderId());
        d.setPickupLat(req.pickupLat());
        d.setPickupLng(req.pickupLng());
        d.setDropoffLat(req.dropoffLat());
        d.setDropoffLng(req.dropoffLng());
        d.setStatus(DispatchStatus.PENDING);
        d.setUpdatedAt(Instant.now());
        dispatchRepo.save(d);

        assignmentService.offerNextClosestDriver(d);
        verificationService.issueCredentials(req.orderId());
        return DispatchResponse.from(d);
    }

    @Transactional
    public DispatchResponse respondAssignment(Long orderId, DriverResponseRequest req) {
        Dispatch d = dispatchRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispatch not found for order " + orderId));
        assignmentService.recordResponse(d, req.driverId(), req.accept(), req.rejectReason());
        return DispatchResponse.from(d);
    }

    @Transactional
    public DispatchResponse updateStatus(Long orderId, UpdateDeliveryStatusRequest req) {
        Dispatch d = dispatchRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispatch not found for order " + orderId));
        DispatchStatus next = DispatchStatus.valueOf(req.status().name());
        d.setStatus(next);
        d.setUpdatedAt(Instant.now());
        if (next == DispatchStatus.PICKED_UP) d.setPickedUpAt(Instant.now());
        if (next == DispatchStatus.FAILED) d.setFailureReason(req.reason());
        if (next == DispatchStatus.DELIVERED || next == DispatchStatus.FAILED || next == DispatchStatus.CANCELLED) {
            d.setCompletedAt(Instant.now());
            if (d.getDriverId() != null) {
                locationRepo.findTopByDriverIdOrderByRecordedAtDesc(d.getDriverId()).ifPresent(loc -> {
                    loc.setBusy(false);
                    locationRepo.save(loc);
                });
            }
        }
        dispatchRepo.save(d);
        if (d.getDriverId() != null) {
            trackingService.recordTracking(orderId, d.getDriverId(), next.name(),
                    d.getPickupLat(), d.getPickupLng(), null, null, req.reason());
        }
        return DispatchResponse.from(d);
    }

    public DispatchResponse getByOrderId(Long orderId) {
        return DispatchResponse.from(dispatchRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispatch not found for order " + orderId)));
    }

    public List<DriverAssignment> assignmentHistory(Long orderId) {
        Dispatch d = dispatchRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispatch not found for order " + orderId));
        return assignmentService.history(d.getId());
    }
}