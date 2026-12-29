package com.rikkei.interaction.controller;

import com.rikkei.interaction.dto.request.NotificationEventRequest;
import com.rikkei.interaction.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    private Long uid(Authentication auth, HttpServletRequest request) {
        if (auth != null) {
            Object details = auth.getDetails();
            if (details instanceof Map<?, ?> map && map.get("userId") != null) {
                return Long.valueOf(String.valueOf(map.get("userId")));
            }
            String name = auth.getName();
            if (name != null && name.matches("\\d+")) {
                return Long.parseLong(name);
            }
        }
        String headerUid = request.getHeader("X-User-Id");
        if (headerUid != null && headerUid.matches("\\d+")) {
            return Long.parseLong(headerUid);
        }
        throw new IllegalArgumentException("Cannot resolve numeric userId from token or X-User-Id header");
    }

    @GetMapping
    public Object list(Authentication auth, HttpServletRequest request) {
        return service.listMine(uid(auth, request));
    }

    @GetMapping("/me")
    public Object mine(Authentication auth, HttpServletRequest request) {
        return service.listMine(uid(auth, request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Object create(@Valid @RequestBody NotificationEventRequest req) {
        return service.publishEvent(req);
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public Object event(@Valid @RequestBody NotificationEventRequest req) {
        return service.publishEvent(req);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> count(Authentication auth, HttpServletRequest request) {
        return Map.of("count", service.unreadCount(uid(auth, request)));
    }

    @PatchMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(Authentication auth, HttpServletRequest request, @PathVariable Long id) {
        service.markRead(id, uid(auth, request));
    }

    @PatchMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(Authentication auth, HttpServletRequest request) {
        service.markAllRead(uid(auth, request));
    }
}
