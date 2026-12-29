package com.rikkei.interaction.controller;

import com.rikkei.interaction.dto.request.FavoriteRequest;
import com.rikkei.interaction.enums.FavoriteTargetType;
import com.rikkei.interaction.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteController {
    private final FavoriteService service;
    public FavoriteController(FavoriteService service) { this.service = service; }
    private Long uid(Authentication auth) { return Long.parseLong(auth.getName()); }

    @PostMapping public Object add(Authentication auth, @Valid @RequestBody FavoriteRequest req) { return service.add(uid(auth), req); }
    @GetMapping("/me") public Object mine(Authentication auth) { return service.listMine(uid(auth)); }
    @DeleteMapping("/{id}") public void remove(Authentication auth, @PathVariable Long id) { service.remove(id, uid(auth)); }
    @GetMapping("/check") public Map<String, Object> check(Authentication auth, @RequestParam FavoriteTargetType targetType, @RequestParam Long targetId) {
        return Map.of("favorite", service.check(uid(auth), targetType, targetId));
    }
}