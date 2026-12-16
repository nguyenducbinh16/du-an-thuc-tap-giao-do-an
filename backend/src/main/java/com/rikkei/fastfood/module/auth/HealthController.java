package com.rikkei.fastfood.module.auth;

import com.rikkei.fastfood.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        Integer usersCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
        return ApiResponse.ok(
                Map.of(
                        "service", "fastfood-backend",
                        "database", "fastfood_delivery",
                        "usersCount", usersCount
                ),
                "Ket noi PostgreSQL thanh cong"
        );
    }
}
