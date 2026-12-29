package com.rikkei.dispatch.service;

import com.rikkei.dispatch.client.MapProviderClient;
import com.rikkei.dispatch.entity.Dispatch;
import com.rikkei.dispatch.entity.DriverAssignment;
import com.rikkei.dispatch.entity.DriverLocation;
import com.rikkei.dispatch.enums.AssignmentStatus;
import com.rikkei.dispatch.enums.DispatchStatus;
import com.rikkei.dispatch.repository.DispatchRepository;
import com.rikkei.dispatch.repository.DriverAssignmentRepository;
import com.rikkei.dispatch.repository.DriverLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class DriverAssignmentService {
    private final DriverLocationRepository locationRepo;
    private final DriverAssignmentRepository assignmentRepo;
    private final DispatchRepository dispatchRepo;
    private final MapProviderClient mapClient;

    public DriverAssignmentService(DriverLocationRepository locationRepo, DriverAssignmentRepository assignmentRepo,
                                   DispatchRepository dispatchRepo, MapProviderClient mapClient) {
        this.locationRepo = locationRepo;
        this.assignmentRepo = assignmentRepo;
        this.dispatchRepo = dispatchRepo;
        this.mapClient = mapClient;
    }

    @Transactional
    public Optional<DriverAssignment> offerNextClosestDriver(Dispatch dispatch) {
        List<DriverAssignment> history = assignmentRepo.findByDispatchIdOrderByOfferedAtDesc(dispatch.getId());
        Set<Long> excludedDrivers = new HashSet<>();
        for (DriverAssignment a : history) {
            if (a.getStatus() == AssignmentStatus.REJECTED || a.getStatus() == AssignmentStatus.EXPIRED) {
                excludedDrivers.add(a.getDriverId());
            }
        }
        List<DriverLocation> candidates = locationRepo.findAvailableDriversLatest().stream()
                .filter(loc -> !excludedDrivers.contains(loc.getDriverId()))
                .sorted(Comparator.comparing(loc -> distanceToPickup(loc, dispatch)))
                .toList();
        if (candidates.isEmpty()) return Optional.empty();

        DriverLocation best = candidates.get(0);
        DriverAssignment offer = new DriverAssignment();
        offer.setDispatchId(dispatch.getId());
        offer.setDriverId(best.getDriverId());
        offer.setStatus(AssignmentStatus.OFFERED);
        offer.setDistanceKm(distanceToPickup(best, dispatch));
        assignmentRepo.save(offer);

        dispatch.setDriverId(best.getDriverId());
        dispatch.setStatus(DispatchStatus.ASSIGNED);
        dispatch.setAssignedAt(Instant.now());
        dispatch.setUpdatedAt(Instant.now());
        dispatchRepo.save(dispatch);
        return Optional.of(offer);
    }

    @Transactional
    public void recordResponse(Dispatch dispatch, Long driverId, boolean accept, String rejectReason) {
        DriverAssignment offer = assignmentRepo
                .findTopByDispatchIdAndDriverIdOrderByOfferedAtDesc(dispatch.getId(), driverId)
                .orElseGet(() -> {
                    DriverAssignment a = new DriverAssignment();
                    a.setDispatchId(dispatch.getId());
                    a.setDriverId(driverId);
                    a.setDistanceKm(BigDecimal.ZERO);
                    return a;
                });
        offer.setRespondedAt(Instant.now());
        if (accept) {
            offer.setStatus(AssignmentStatus.ACCEPTED);
            assignmentRepo.save(offer);
            locationRepo.findTopByDriverIdOrderByRecordedAtDesc(driverId).ifPresent(loc -> {
                loc.setBusy(true);
                locationRepo.save(loc);
            });
            dispatch.setDriverId(driverId);
            dispatch.setStatus(DispatchStatus.ACCEPTED);
            dispatch.setAcceptedAt(Instant.now());
            dispatch.setUpdatedAt(Instant.now());
            dispatchRepo.save(dispatch);
        } else {
            offer.setStatus(AssignmentStatus.REJECTED);
            offer.setRejectReason(rejectReason);
            assignmentRepo.save(offer);
            offerNextClosestDriver(dispatch);
        }
    }

    public List<DriverAssignment> history(Long dispatchId) {
        return assignmentRepo.findByDispatchIdOrderByOfferedAtDesc(dispatchId);
    }

    private BigDecimal distanceToPickup(DriverLocation loc, Dispatch d) {
        if (d.getPickupLat() == null || d.getPickupLng() == null) return BigDecimal.ZERO;
        return mapClient.distanceKm(loc.getLatitude(), loc.getLongitude(), d.getPickupLat(), d.getPickupLng());
    }
}