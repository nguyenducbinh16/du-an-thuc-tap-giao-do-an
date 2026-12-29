package com.rikkei.dispatch.service;

import com.rikkei.dispatch.client.MapProviderClient;
import com.rikkei.dispatch.dto.response.RouteResponse;
import com.rikkei.dispatch.entity.Dispatch;
import com.rikkei.dispatch.entity.DriverLocation;
import com.rikkei.dispatch.exception.ResourceNotFoundException;
import com.rikkei.dispatch.repository.DispatchRepository;
import com.rikkei.dispatch.repository.DriverLocationRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class RouteService {
    private final DispatchRepository dispatchRepo;
    private final DriverLocationRepository locationRepo;
    private final MapProviderClient mapClient;
    private final EtaService etaService;

    public RouteService(DispatchRepository dispatchRepo, DriverLocationRepository locationRepo,
                        MapProviderClient mapClient, EtaService etaService) {
        this.dispatchRepo = dispatchRepo;
        this.locationRepo = locationRepo;
        this.mapClient = mapClient;
        this.etaService = etaService;
    }

    public RouteResponse computeRoute(Long orderId) {
        Dispatch d = dispatchRepo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispatch not found for order " + orderId));
        BigDecimal dToStore = BigDecimal.ZERO;
        if (d.getDriverId() != null && d.getPickupLat() != null && d.getPickupLng() != null) {
            DriverLocation loc = locationRepo.findTopByDriverIdOrderByRecordedAtDesc(d.getDriverId()).orElse(null);
            if (loc != null) {
                dToStore = mapClient.distanceKm(loc.getLatitude(), loc.getLongitude(), d.getPickupLat(), d.getPickupLng());
            }
        }
        BigDecimal storeToCust = (d.getPickupLat() != null && d.getDropoffLat() != null)
                ? mapClient.distanceKm(d.getPickupLat(), d.getPickupLng(), d.getDropoffLat(), d.getDropoffLng())
                : BigDecimal.valueOf(2.5);
        BigDecimal totalKm = dToStore.add(storeToCust);
        int etaStore = etaService.estimateMinutes(dToStore);
        int etaCust = etaService.estimateMinutes(storeToCust);
        return new RouteResponse(orderId, dToStore, storeToCust, totalKm, etaStore, etaCust, etaStore + etaCust);
    }
}