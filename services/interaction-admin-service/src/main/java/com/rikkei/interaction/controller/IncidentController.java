package com.rikkei.interaction.controller;

import com.rikkei.interaction.dto.request.AssignIncidentRequest;
import com.rikkei.interaction.dto.request.CreateIncidentRequest;
import com.rikkei.interaction.dto.request.IncidentMessageRequest;
import com.rikkei.interaction.dto.request.UpdateIncidentStatusRequest;
import com.rikkei.interaction.entity.IncidentEntity;
import com.rikkei.interaction.entity.IncidentHistory;
import com.rikkei.interaction.entity.IncidentMessage;
import com.rikkei.interaction.service.IncidentService;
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
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final IncidentService service;

    public IncidentController(IncidentService service) {
        this.service = service;
    }

    @GetMapping
    public Page<IncidentEntity> list(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "incidentType", required = false) String incidentType,
            @RequestParam(name = "targetType", required = false) String targetType,
            @RequestParam(name = "assignedTo", required = false) Long assignedTo,
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "fromDate", required = false) String fromDate,
            @RequestParam(name = "toDate", required = false) String toDate,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Authentication auth,
            HttpServletRequest request
    ) {
        Long effectiveUserId = isAdmin(auth, request) ? userId : uid(auth, request);
        return service.search(
                status, type, incidentType, targetType,
                assignedTo, effectiveUserId, keyword,
                fromDate, toDate, page, size
        );
    }

    @GetMapping("/me")
    public List<IncidentEntity> mine(Authentication auth, HttpServletRequest request) {
        return service.getByUser(uid(auth, request));
    }

    @GetMapping("/statistics")
    public Map<String, Object> statistics(
            @RequestParam(name = "fromDate", required = false) String fromDate,
            @RequestParam(name = "toDate", required = false) String toDate,
            Authentication auth,
            HttpServletRequest request
    ) {
        requireAdmin(auth, request, "Only ADMIN can view incident statistics");
        return service.getStatistics(fromDate, toDate);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentEntity create(Authentication auth,
                                 HttpServletRequest request,
                                 @Valid @RequestBody CreateIncidentRequest req) {
        return service.create(uid(auth, request), req);
    }

    @GetMapping("/{id}")
    public IncidentEntity getById(@PathVariable(name = "id") Long id,
                                  Authentication auth,
                                  HttpServletRequest request) {
        return service.getById(id, uid(auth, request), isAdmin(auth, request));
    }

    @PatchMapping("/{id}/assign")
    public IncidentEntity assign(@PathVariable(name = "id") Long id,
                                 @Valid @RequestBody AssignIncidentRequest req,
                                 Authentication auth,
                                 HttpServletRequest request) {
        requireAdmin(auth, request, "Only ADMIN can assign incidents");
        return service.assign(id, uid(auth, request), req);
    }

    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentMessage addMessage(@PathVariable(name = "id") Long id,
                                      @Valid @RequestBody IncidentMessageRequest req,
                                      Authentication auth,
                                      HttpServletRequest request) {
        return service.addMessage(id, uid(auth, request), isAdmin(auth, request), req);
    }

    @GetMapping("/{id}/messages")
    public List<IncidentMessage> getMessages(@PathVariable(name = "id") Long id,
                                             Authentication auth,
                                             HttpServletRequest request) {
        return service.getMessages(id, uid(auth, request), isAdmin(auth, request));
    }

    @GetMapping("/{id}/history")
    public List<IncidentHistory> getHistory(@PathVariable(name = "id") Long id,
                                            Authentication auth,
                                            HttpServletRequest request) {
        return service.getHistory(id, uid(auth, request), isAdmin(auth, request));
    }

    @PatchMapping("/{id}/status")
    public IncidentEntity updateStatus(@PathVariable(name = "id") Long id,
                                       @Valid @RequestBody UpdateIncidentStatusRequest req,
                                       Authentication auth,
                                       HttpServletRequest request) {
        requireAdmin(auth, request, "Only ADMIN can update incident status");
        return service.updateStatus(id, req.status(), req.resolutionNote(), uid(auth, request));
    }

    private void requireAdmin(Authentication auth, HttpServletRequest request, String message) {
        if (!isAdmin(auth, request)) {
            throw new SecurityException(message);
        }
    }

    private Long uid(Authentication auth, HttpServletRequest request) {
        if (auth != null) {
            Object details = auth.getDetails();
            if (details instanceof Map<?, ?> map && map.get("userId") != null) {
                Long parsed = tryParseLong(map.get("userId"));
                if (parsed != null) return parsed;
            }
            Long fromName = tryParseLong(auth.getName());
            if (fromName != null) return fromName;
        }
        Long fromHeader = tryParseLong(request.getHeader("X-User-Id"));
        if (fromHeader != null) return fromHeader;

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Cannot resolve numeric userId from token or X-User-Id header"
        );
    }

    private boolean isAdmin(Authentication auth, HttpServletRequest request) {
        if (auth != null && auth.getAuthorities() != null) {
            for (GrantedAuthority authority : auth.getAuthorities()) {
                if ("ROLE_ADMIN".equalsIgnoreCase(authority.getAuthority())) {
                    return true;
                }
            }
        }
        for (String headerName : List.of("X-User-Roles", "X-User-Role")) {
            String raw = request.getHeader(headerName);
            if (raw != null && !raw.isBlank()) {
                boolean matched = Arrays.stream(raw.split(","))
                        .map(String::trim)
                        .anyMatch(role -> role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("ROLE_ADMIN"));
                if (matched) return true;
            }
        }
        return false;
    }

    private Long tryParseLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        String s = String.valueOf(val).trim();
        return s.matches("\\d+") ? Long.parseLong(s) : null;
    }
}
