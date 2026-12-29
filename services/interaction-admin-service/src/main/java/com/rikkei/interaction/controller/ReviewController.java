package com.rikkei.interaction.controller;

import com.rikkei.interaction.dto.request.CreateReviewRequest;
import com.rikkei.interaction.dto.request.ReplyReviewRequest;
import com.rikkei.interaction.dto.request.ReportReviewRequest;
import com.rikkei.interaction.dto.request.UpdateReviewRequest;
import com.rikkei.interaction.entity.ReviewReport;
import com.rikkei.interaction.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    private Long uid(Authentication auth, HttpServletRequest request) {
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
            Long nameParsed = tryParseLong(auth.getName());
            if (nameParsed != null) return nameParsed;
        }

        String headerUid = request.getHeader("X-User-Id");
        Long headerParsed = tryParseLong(headerUid);
        if (headerParsed != null) return headerParsed;

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Cannot resolve numeric userId from token or X-User-Id header"
        );
    }

    private boolean hasAnyRole(Authentication auth, HttpServletRequest request, String... roles) {
        List<String> expected = Arrays.stream(roles)
                .map(r -> r.trim().toUpperCase())
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .toList();

        if (auth != null && auth.getAuthorities() != null) {
            for (GrantedAuthority authority : auth.getAuthorities()) {
                if (authority != null && expected.contains(authority.getAuthority().toUpperCase())) {
                    return true;
                }
            }
        }

        for (String headerName : List.of("X-User-Roles", "X-User-Role")) {
            String raw = request.getHeader(headerName);
            if (raw != null && !raw.isBlank()) {
                boolean matched = Arrays.stream(raw.split(","))
                        .map(String::trim)
                        .map(String::toUpperCase)
                        .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                        .anyMatch(expected::contains);
                if (matched) return true;
            }
        }
        return false;
    }

    private Long tryParseLong(Object value) {
        if (value == null) return null;
        if (value instanceof Number num) return num.longValue();
        String s = String.valueOf(value).trim();
        return s.matches("\\d+") ? Long.parseLong(s) : null;
    }

    @GetMapping
    public Map<String, Object> list(@RequestParam(name = "targetType", required = false) String targetType,
                                    @RequestParam(name = "targetId", required = false) Long targetId,
                                    @RequestParam(name = "rating", required = false) Integer rating,
                                    @RequestParam(name = "hasImages", required = false) Boolean hasImages,
                                    @RequestParam(name = "sort", defaultValue = "newest") String sort,
                                    @RequestParam(name = "page", defaultValue = "0") int page,
                                    @RequestParam(name = "size", defaultValue = "10") int size,
                                    Authentication auth,
                                    HttpServletRequest request) {
        if (targetType != null && targetId != null) {
            boolean hasFilterOrPaging = rating != null || hasImages != null || page > 0 || size != 10
                    || !"newest".equalsIgnoreCase(sort);
            if (hasFilterOrPaging) {
                return service.searchReviews(targetType, targetId, rating, hasImages, sort, page, size);
            }
            return switch (targetType.trim().toUpperCase()) {
                case "RESTAURANT", "RESTAURANTS" -> service.getRestaurantReviews(targetId);
                case "PRODUCT", "PRODUCTS" -> service.getProductReviews(targetId);
                case "DRIVER", "DRIVERS" -> service.getDriverReviews(targetId);
                default -> throw new IllegalArgumentException("Unsupported targetType: " + targetType);
            };
        }
        return service.getMyReviews(uid(auth, request));
    }

    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam(name = "targetType") String targetType,
                                      @RequestParam(name = "targetId") Long targetId,
                                      @RequestParam(name = "rating", required = false) Integer rating,
                                      @RequestParam(name = "hasImages", required = false) Boolean hasImages,
                                      @RequestParam(name = "sort", defaultValue = "newest") String sort,
                                      @RequestParam(name = "page", defaultValue = "0") int page,
                                      @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.searchReviews(targetType, targetId, rating, hasImages, sort, page, size);
    }

    @GetMapping("/{type}/{targetId}/statistics")
    public Map<String, Object> statistics(@PathVariable(name = "type") String type,
                                          @PathVariable(name = "targetId") Long targetId) {
        return service.getRatingStatistics(type, targetId);
    }

    @PostMapping("/restaurants")
    @ResponseStatus(HttpStatus.CREATED)
    public Object createRestaurant(Authentication auth,
                                   HttpServletRequest request,
                                   @Valid @RequestBody CreateReviewRequest req) {
        return service.createRestaurantReview(uid(auth, request), req);
    }

    @GetMapping("/restaurants/{id}")
    public Map<String, Object> getRestaurant(@PathVariable(name = "id") Long id) {
        return service.getRestaurantReviews(id);
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Object createProduct(Authentication auth,
                                HttpServletRequest request,
                                @Valid @RequestBody CreateReviewRequest req) {
        return service.createProductReview(uid(auth, request), req);
    }

    @GetMapping("/products/{id}")
    public Map<String, Object> getProduct(@PathVariable(name = "id") Long id) {
        return service.getProductReviews(id);
    }

    @PostMapping("/drivers")
    @ResponseStatus(HttpStatus.CREATED)
    public Object createDriver(Authentication auth,
                               HttpServletRequest request,
                               @Valid @RequestBody CreateReviewRequest req) {
        return service.createDriverReview(uid(auth, request), req);
    }

    @GetMapping("/drivers/{id}")
    public Map<String, Object> getDriver(@PathVariable(name = "id") Long id) {
        return service.getDriverReviews(id);
    }

    @GetMapping("/me")
    public Map<String, Object> mine(Authentication auth, HttpServletRequest request) {
        return service.getMyReviews(uid(auth, request));
    }

    @PostMapping("/{id}/report")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewReport report(Authentication auth,
                               HttpServletRequest request,
                               @PathVariable(name = "id") Long reviewId,
                               @Valid @RequestBody ReportReviewRequest req) {
        return service.reportReview(uid(auth, request), reviewId, req);
    }

    @PostMapping("/{id}/reply")
    public Object reply(Authentication auth,
                        HttpServletRequest request,
                        @PathVariable(name = "id") Long reviewId,
                        @Valid @RequestBody ReplyReviewRequest req) {
        Long actorId = uid(auth, request);
        boolean isOwnerOrAdmin = hasAnyRole(auth, request, "OWNER", "ADMIN");
        return service.replyRestaurantReview(reviewId, actorId, isOwnerOrAdmin, req);
    }

    @PatchMapping("/{type}/{id}")
    public Object update(Authentication auth,
                         HttpServletRequest request,
                         @PathVariable(name = "type") String type,
                         @PathVariable(name = "id") Long id,
                         @Valid @RequestBody UpdateReviewRequest req) {
        return service.updateReview(type, id, uid(auth, request), req);
    }

    @DeleteMapping("/{type}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth,
                       HttpServletRequest request,
                       @PathVariable(name = "type") String type,
                       @PathVariable(name = "id") Long id) {
        service.deleteReview(type, id, uid(auth, request));
    }
}
