package com.rikkei.interaction.controller;

import com.rikkei.interaction.service.AdminDashboardService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminDashboardController {
    private final AdminDashboardService service;
    public AdminDashboardController(AdminDashboardService service) { this.service = service; }

    @GetMapping("/dashboard/overview") public Map<String, Object> overview() { return service.overview(); }
    @GetMapping("/statistics/revenue") public Object revenue(@RequestParam(defaultValue = "DAY") String period) { return service.revenue(period); }
    @GetMapping("/statistics/orders") public Object orders() { return service.orders(); }
    @GetMapping("/statistics/users") public Object users() { return service.users(); }
    @GetMapping("/statistics/drivers") public Object drivers() { return service.drivers(); }
}