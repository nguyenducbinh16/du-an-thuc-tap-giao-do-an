package com.rikkei.interaction.controller;

import com.rikkei.interaction.dto.request.*;
import com.rikkei.interaction.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ComplaintController {
    private final ComplaintService service;
    public ComplaintController(ComplaintService service) { this.service = service; }
    private Long uid(Authentication auth) { return Long.parseLong(auth.getName()); }

    @PostMapping("/complaints") public Object create(Authentication auth, @Valid @RequestBody ComplaintRequest req) { return service.create(uid(auth), req); }
    @GetMapping("/complaints/me") public Object mine(Authentication auth) { return service.listMine(uid(auth)); }
    @GetMapping("/complaints/{id}") public Object get(@PathVariable Long id) { return service.getById(id); }
    @GetMapping("/admin/complaints") public Object all() { return service.listAll(); }
    @PatchMapping("/admin/complaints/{id}/status") public Object status(Authentication auth, @PathVariable Long id, @Valid @RequestBody ComplaintStatusRequest req) {
        return service.updateStatus(id, uid(auth), req);
    }
}