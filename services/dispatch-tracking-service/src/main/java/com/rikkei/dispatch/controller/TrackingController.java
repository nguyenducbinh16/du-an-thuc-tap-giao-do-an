package com.rikkei.dispatch.controller;

import com.rikkei.dispatch.dto.request.UpdateLocationRequest;
import com.rikkei.dispatch.dto.response.DriverLocationResponse;
import com.rikkei.dispatch.dto.response.TrackingResponse;
import com.rikkei.dispatch.service.TrackingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @PostMapping("/drivers/location")
    public ResponseEntity<?> updateLocation(@Valid @RequestBody UpdateLocationRequest req) {
        DriverLocationResponse data = trackingService.updateLocation(req);
        return ResponseEntity.ok(wrapSuccess(data));
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getTracking(@PathVariable Long orderId) {
        TrackingResponse data = trackingService.getTracking(orderId);
        return ResponseEntity.ok(wrapSuccess(data));
    }

    private Map<String, Object> wrapSuccess(Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("data", data);
        return body;
    }
}
