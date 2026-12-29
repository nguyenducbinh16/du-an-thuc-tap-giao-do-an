package com.rikkei.dispatch.service;

import com.rikkei.dispatch.client.MapProviderClient;
import com.rikkei.dispatch.dto.request.UpdateLocationRequest;
import com.rikkei.dispatch.dto.response.DriverLocationResponse;
import com.rikkei.dispatch.dto.response.TrackingResponse;
import com.rikkei.dispatch.entity.DeliveryTracking;
import com.rikkei.dispatch.entity.Dispatch;
import com.rikkei.dispatch.entity.DriverLocation;
import com.rikkei.dispatch.exception.ResourceNotFoundException;
import com.rikkei.dispatch.repository.DeliveryTrackingRepository;
import com.rikkei.dispatch.repository.DispatchRepository;
import com.rikkei.dispatch.repository.DriverLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class TrackingService {

    private final DriverLocationRepository locationRepo;
    private final DeliveryTrackingRepository trackingRepo;
    private final DispatchRepository dispatchRepo;
    private final MapProviderClient mapClient;
    private final EtaService etaService;

    public TrackingService(DriverLocationRepository locationRepo,
                           DeliveryTrackingRepository trackingRepo,
                           DispatchRepository dispatchRepo,
                           MapProviderClient mapClient,
                           EtaService etaService) {
        this.locationRepo = locationRepo;
        this.trackingRepo = trackingRepo;
        this.dispatchRepo = dispatchRepo;
        this.mapClient = mapClient;
        this.etaService = etaService;
    }

    @Transactional
    public DriverLocationResponse updateLocation(UpdateLocationRequest req) {
        Instant now = Instant.now();

        DriverLocation loc = new DriverLocation();
        loc.setDriverId(req.driverId());
        loc.setLatitude(req.latitude());
        loc.setLongitude(req.longitude());
        loc.setOnline(req.online() == null || req.online());
        loc.setBusy(req.busy() != null && req.busy());
        loc.setRecordedAt(now);
        locationRepo.save(loc);

        if (req.activeOrderId() != null) {
            dispatchRepo.findByOrderId(req.activeOrderId()).ifPresent(d -> {
                BigDecimal targetLat = (d.getPickedUpAt() == null) ? d.getPickupLat() : d.getDropoffLat();
                BigDecimal targetLng = (d.getPickedUpAt() == null) ? d.getPickupLng() : d.getDropoffLng();

                BigDecimal remaining = (targetLat != null && targetLng != null)
                        ? mapClient.distanceKm(req.latitude(), req.longitude(), targetLat, targetLng)
                        : BigDecimal.ZERO;

                Integer etaMinutes = etaService.estimateMinutes(remaining);
                String statusName = (d.getStatus() != null) ? d.getStatus().name() : "UNKNOWN";

                recordTracking(
                        d.getOrderId(),
                        req.driverId(),
                        statusName,
                        req.latitude(),
                        req.longitude(),
                        remaining,
                        etaMinutes,
                        "GPS update"
                );
            });
        }

        return new DriverLocationResponse(
                loc.getDriverId(),
                loc.getLatitude(),
                loc.getLongitude(),
                loc.isOnline(),
                loc.isBusy(),
                loc.getRecordedAt()
        );
    }

    @Transactional
    public void recordTracking(Long orderId,
                               Long driverId,
                               String status,
                               BigDecimal lat,
                               BigDecimal lng,
                               BigDecimal remainingKm,
                               Integer etaMinutes,
                               String note) {
        DeliveryTracking t = new DeliveryTracking();
        t.setOrderId(orderId);
        t.setDriverId(driverId);
        t.setStatus(status);
        t.setLatitude(lat);
        t.setLongitude(lng);
        t.setRemainingKm(remainingKm);
        t.setEtaMinutes(etaMinutes);
        t.setNote(note);
        trackingRepo.save(t);
    }

    @Transactional(readOnly = true)
    public TrackingResponse getTracking(Long orderId) {
        List<DeliveryTracking> list = trackingRepo.findByOrderIdOrderByUpdatedAtDesc(orderId);
        if (list.isEmpty()) {
            throw new ResourceNotFoundException("Tracking not found for order " + orderId);
        }

        DeliveryTracking latest = list.get(0);
        List<TrackingResponse.DeliveryTrackingItem> items = list.stream()
                .map(t -> new TrackingResponse.DeliveryTrackingItem(
                        t.getStatus(),
                        t.getLatitude(),
                        t.getLongitude(),
                        t.getRemainingKm(),
                        t.getEtaMinutes(),
                        t.getNote(),
                        t.getUpdatedAt()
                ))
                .toList();

        return new TrackingResponse(
                orderId,
                latest.getDriverId(),
                latest.getStatus(),
                latest.getLatitude(),
                latest.getLongitude(),
                latest.getRemainingKm(),
                latest.getEtaMinutes(),
                latest.getUpdatedAt(),
                items
        );
    }
}
