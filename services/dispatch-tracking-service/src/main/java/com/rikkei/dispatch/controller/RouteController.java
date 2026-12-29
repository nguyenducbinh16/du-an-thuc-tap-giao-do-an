package com.rikkei.dispatch.controller;

import com.rikkei.dispatch.service.RouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/routes")
public class RouteController {
    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getRoute(@PathVariable Long orderId) {
        return ResponseEntity.ok(Map.of("success", true, "data", routeService.computeRoute(orderId)));
    }
}