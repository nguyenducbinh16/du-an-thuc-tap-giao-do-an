package com.rikkei.dispatch.controller;

import com.rikkei.dispatch.dto.request.AssignDriverRequest;
import com.rikkei.dispatch.dto.request.UpdateDeliveryStatusRequest;
import com.rikkei.dispatch.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dispatch")
public class DispatchController {
    private final DispatchService dispatchService;

    public DispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("service", "dispatch-tracking-service", "port", 8084, "status", "UP");
    }

    @PostMapping("/assign")
    public ResponseEntity<?> assign(@Valid @RequestBody AssignDriverRequest req) {
        return ResponseEntity.ok(Map.of("success", true, "data", dispatchService.assignOrder(req)));
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getOrderDispatch(@PathVariable Long orderId) {
        return ResponseEntity.ok(Map.of("success", true, "data", dispatchService.getByOrderId(orderId)));
    }

    @PatchMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long orderId,
                                                            @Valid @RequestBody UpdateDeliveryStatusRequest req) {
        return ResponseEntity.ok(Map.of("success", true, "data", dispatchService.updateStatus(orderId, req)));
    }
}