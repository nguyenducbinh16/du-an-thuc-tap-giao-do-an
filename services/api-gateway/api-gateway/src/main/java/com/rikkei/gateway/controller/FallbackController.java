package com.rikkei.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/interaction")
    public ResponseEntity<Map<String, Object>> interactionFallback() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", "SERVICE_UNAVAILABLE");
        body.put("service", "interaction-admin-service");
        body.put("message", "Interaction/Admin service is temporarily unavailable. Please retry.");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
