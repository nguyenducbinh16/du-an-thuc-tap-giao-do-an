package com.rikkei.order.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> status() {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("service", "order-payment-service");
        res.put("port", 8083);
        res.put("status", "UP");
        return res;
    }
}
