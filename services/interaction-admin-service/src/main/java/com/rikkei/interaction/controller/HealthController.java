package com.rikkei.interaction.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/interaction")
public class HealthController {
    @GetMapping("/health")
    public Map<String, Object> health() { return Map.of("service", "interaction-admin-service", "port", 8085, "status", "UP"); }
}