package com.rikkei.interaction.controller;

import com.rikkei.interaction.dto.request.HandleReviewReportRequest;
import com.rikkei.interaction.entity.ReviewReport;
import com.rikkei.interaction.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/review-reports")
public class AdminReviewReportController {

    private final ReviewService service;

    public AdminReviewReportController(ReviewService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ReviewReport> list(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Authentication auth,
            HttpServletRequest request
    ) {
        requireAdmin(auth, request);
        return service.getReviewReports(status, page, size);
    }

    @PatchMapping("/{id}/handle")
    public ReviewReport handle(
            @PathVariable(name = "id") Long id,
            @Valid @RequestBody HandleReviewReportRequest req,
            Authentication auth,
            HttpServletRequest request
    ) {
        requireAdmin(auth, request);
        return service.handleReviewReport(id, resolveAdminId(auth, request), req);
    }

    private void requireAdmin(Authentication auth, HttpServletRequest request) {
        boolean isAdmin = false;
        if (auth != null && auth.getAuthorities() != null) {
            for (GrantedAuthority authority : auth.getAuthorities()) {
                if (authority != null && "ROLE_ADMIN".equalsIgnoreCase(authority.getAuthority())) {
                    isAdmin = true;
                    break;
                }
            }
        }
        if (!isAdmin) {
            for (String headerName : List.of("X-User-Roles", "X-User-Role")) {
                String raw = request.getHeader(headerName);
                if (raw != null && !raw.isBlank()) {
                    isAdmin = Arrays.stream(raw.split(","))
                            .map(String::trim)
                            .map(String::toUpperCase)
                            .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                            .anyMatch("ROLE_ADMIN"::equals);
                    if (isAdmin) break;
                }
            }
        }
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only ADMIN can manage review reports");
        }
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
