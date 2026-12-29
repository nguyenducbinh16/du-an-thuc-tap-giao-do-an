package com.rikkei.dispatch.controller;

import com.rikkei.dispatch.dto.request.DriverResponseRequest;
import com.rikkei.dispatch.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dispatch/orders/{orderId}/assignments")
public class DriverAssignmentController {
    private final DispatchService dispatchService;

    public DriverAssignmentController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping("/respond")
    public ResponseEntity<?> respond(@PathVariable Long orderId,
                                                       @Valid @RequestBody DriverResponseRequest req) {
        return ResponseEntity.ok(Map.of("success", true, "data", dispatchService.respondAssignment(orderId, req)));
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(@PathVariable Long orderId) {
        return ResponseEntity.ok(Map.of("success", true, "data", dispatchService.assignmentHistory(orderId)));
    }
}