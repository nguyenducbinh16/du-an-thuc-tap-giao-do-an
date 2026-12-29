package com.rikkei.interaction.controller;

import com.rikkei.interaction.enums.ReviewStatus;
import com.rikkei.interaction.service.AdminManagementService;
import com.rikkei.interaction.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminManagementController {

    private final AdminManagementService service;
    private final ReviewService reviewService;

    public AdminManagementController(AdminManagementService service, ReviewService reviewService) {
        this.service = service;
        this.reviewService = reviewService;
    }

    @GetMapping("/users")
    public Object users() {
        return service.users();
    }

    @GetMapping("/restaurants")
    public Object restaurants() {
        return service.restaurants();
    }

    @GetMapping("/drivers")
    public Object drivers() {
        return service.drivers();
    }

    @GetMapping("/orders")
    public Object orders() {
        return service.orders();
    }

    @PatchMapping("/reviews/{type}/{id}/visibility")
    public Map<String, Object> visibility(Authentication auth,
                                          HttpServletRequest request,
                                          @PathVariable String type,
                                          @PathVariable Long id,
                                          @RequestParam ReviewStatus status) {
        Long adminId = resolveAdminId(auth, request);
        reviewService.updateVisibility(type, id, status, adminId);
        return Map.of("success", true, "status", status);
    }

    private Long resolveAdminId(Authentication auth, HttpServletRequest request) {
        if (auth != null) {
            Object principal = auth.getPrincipal();
            if (principal instanceof Map<?, ?> pMap && pMap.get("userId") != null) {
                Long parsed = tryParseLong(pMap.get("userId"));
                if (parsed != null) return parsed;
            }
            Object details = auth.getDetails();
            if (details instanceof Map<?, ?> dMap && dMap.get("userId") != null) {
                Long parsed = tryParseLong(dMap.get("userId"));
                if (parsed != null) return parsed;
            }
            Long fromName = tryParseLong(auth.getName());
            if (fromName != null) return fromName;
        }
        Long fromHeader = tryParseLong(request.getHeader("X-User-Id"));
        if (fromHeader != null) return fromHeader;

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Cannot resolve numeric adminId from token or X-User-Id header"
        );
    }

    private Long tryParseLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        String s = String.valueOf(val).trim();
        return s.matches("\\d+") ? Long.parseLong(s) : null;
    }
}
