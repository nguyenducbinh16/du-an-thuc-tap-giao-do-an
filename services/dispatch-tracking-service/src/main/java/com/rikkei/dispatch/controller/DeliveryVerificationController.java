package com.rikkei.dispatch.controller;

import com.rikkei.dispatch.dto.request.VerifyDeliveryRequest;
import com.rikkei.dispatch.service.DeliveryVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/verifications")
public class DeliveryVerificationController {
    private final DeliveryVerificationService service;

    public DeliveryVerificationController(DeliveryVerificationService service) {
        this.service = service;
    }

    @PostMapping("/orders/{orderId}/issue")
    public ResponseEntity<?> issue(@PathVariable Long orderId) {
        return ResponseEntity.ok(Map.of("success", true, "data", service.issueCredentials(orderId)));
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@Valid @RequestBody VerifyDeliveryRequest req) {
        boolean ok = service.verify(req.orderId(), req.code());
        if (!ok) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid OTP or QR token"));
        }
        return ResponseEntity.ok(Map.of("success", true, "verified", true));
    }
}