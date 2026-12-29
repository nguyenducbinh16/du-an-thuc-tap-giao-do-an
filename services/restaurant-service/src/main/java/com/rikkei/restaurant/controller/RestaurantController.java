package com.rikkei.restaurant.controller;

import com.rikkei.restaurant.common.ApiResponse;
import com.rikkei.restaurant.dto.RestaurantDtos.AvailabilityRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.CategoryRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.ProductRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.RatingSummaryRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.ReserveItemRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.StatusRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.StockAdjustRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.UpdateProductRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.UpdateRestaurantRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.ValidateCartRequest;
import com.rikkei.restaurant.entity.Category;
import com.rikkei.restaurant.entity.Inventory;
import com.rikkei.restaurant.entity.Product;
import com.rikkei.restaurant.entity.Restaurant;
import com.rikkei.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService service;

    private Long userId(Authentication auth) {
        if (auth == null) {
            throw new IllegalStateException("Missing userId in token");
        }
        Long id = extractLong(auth.getPrincipal());
        if (id != null) {
            return id;
        }
        id = extractLong(auth.getDetails());
        if (id != null) {
            return id;
        }
        id = parseLongOrNull(auth.getName());
        if (id != null) {
            return id;
        }
        throw new IllegalStateException("Missing userId in token");
    }

    private Long extractLong(Object source) {
        if (source == null) {
            return null;
        }
        Long direct = parseLongOrNull(source);
        if (direct != null) {
            return direct;
        }
        if (source instanceof Map<?, ?> m) {
            for (String key : List.of("userId", "user_id", "uid", "sub")) {
                Long val = parseLongOrNull(m.get(key));
                if (val != null) {
                    return val;
                }
            }
        }
        return null;
    }

    private Long parseLongOrNull(Object value) {
        if (value instanceof Long l) {
            return l;
        }
        if (value instanceof Integer i) {
            return i.longValue();
        }
        if (value instanceof Number n) {
            return n.longValue();
        }
        if (value instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.matches("\\d+")) {
                return Long.parseLong(trimmed);
            }
        }
        return null;
    }

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    @GetMapping("/restaurants")
    public ApiResponse<List<Restaurant>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok("OK", service.listRestaurants(status, keyword));
    }

    @GetMapping("/restaurants/{id}")
    public ApiResponse<Restaurant> get(@PathVariable Long id) {
        return ApiResponse.ok("OK", service.getRestaurant(id));
    }

    @GetMapping("/restaurants/{id}/categories")
    public ApiResponse<List<Category>> categories(@PathVariable Long id) {
        return ApiResponse.ok("OK", service.getCategories(id));
    }

    @GetMapping("/restaurants/{id}/products")
    public ApiResponse<List<Product>> products(
            @PathVariable Long id,
            @RequestParam(required = false) Long categoryId
    ) {
        return ApiResponse.ok("OK", service.getProducts(id, categoryId));
    }

    @GetMapping("/restaurants/me")
    public ApiResponse<Restaurant> myRestaurant(Authentication auth) {
        return ApiResponse.ok("OK", service.getMyRestaurant(userId(auth)));
    }

    @PutMapping("/restaurants/me")
    public ApiResponse<Restaurant> updateMyRestaurant(
            Authentication auth,
            @Valid @RequestBody UpdateRestaurantRequest req
    ) {
        return ApiResponse.ok("Updated", service.updateMyRestaurant(userId(auth), req));
    }

    @PatchMapping("/restaurants/me/status")
    public ApiResponse<Restaurant> changeStatus(
            Authentication auth,
            @Valid @RequestBody StatusRequest req
    ) {
        return ApiResponse.ok("Status updated", service.changeStatus(userId(auth), isAdmin(auth), req));
    }

    @PostMapping("/restaurants/me/categories")
    public ApiResponse<Category> createCategory(
            Authentication auth,
            @Valid @RequestBody CategoryRequest req
    ) {
        return ApiResponse.ok("Category created", service.createCategory(userId(auth), req));
    }

    @PutMapping("/restaurants/me/categories/{categoryId}")
    public ApiResponse<Category> updateCategory(
            Authentication auth,
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryRequest req
    ) {
        return ApiResponse.ok("Category updated",
                service.updateCategory(userId(auth), isAdmin(auth), categoryId, req));
    }

    @DeleteMapping("/restaurants/me/categories/{categoryId}")
    public ApiResponse<Void> deleteCategory(
            Authentication auth,
            @PathVariable Long categoryId
    ) {
        service.deleteCategory(userId(auth), isAdmin(auth), categoryId);
        return ApiResponse.ok("Category deleted", null);
    }

    @PostMapping("/restaurants/me/products")
    public ApiResponse<Product> createProduct(
            Authentication auth,
            @Valid @RequestBody ProductRequest req
    ) {
        return ApiResponse.ok("Product created", service.createProduct(userId(auth), req));
    }

    @PutMapping("/restaurants/me/products/{productId}")
    public ApiResponse<Product> updateProduct(
            Authentication auth,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateProductRequest req
    ) {
        return ApiResponse.ok("Product updated",
                service.updateProduct(userId(auth), isAdmin(auth), productId, req));
    }

    @DeleteMapping("/restaurants/me/products/{productId}")
    public ApiResponse<Void> deleteProduct(
            Authentication auth,
            @PathVariable Long productId
    ) {
        service.deleteProduct(userId(auth), isAdmin(auth), productId);
        return ApiResponse.ok("Product deleted", null);
    }

    @PatchMapping("/products/{id}/availability")
    public ApiResponse<Product> availability(
            Authentication auth,
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityRequest req
    ) {
        return ApiResponse.ok("Availability updated",
                service.updateProductAvailability(userId(auth), isAdmin(auth), id, req.isAvailable()));
    }

    @GetMapping("/restaurants/me/inventory")
    public ApiResponse<List<Inventory>> myInventory(Authentication auth) {
        return ApiResponse.ok("OK", service.getMyInventory(userId(auth)));
    }

    @PatchMapping("/inventory/{productId}")
    public ApiResponse<Inventory> updateStock(
            Authentication auth,
            @PathVariable Long productId,
            @Valid @RequestBody StockAdjustRequest req
    ) {
        return ApiResponse.ok("Stock updated",
                service.updateStock(userId(auth), isAdmin(auth), productId, req.stockQuantity()));
    }

    @PostMapping("/internal/restaurants/validate-cart")
    public ApiResponse<Object> validateCart(@Valid @RequestBody ValidateCartRequest req) {
        return ApiResponse.ok("Validated", service.validateCart(req));
    }

    @PostMapping("/internal/inventory/reserve")
    public ApiResponse<Object> reserve(@Valid @RequestBody ReserveItemRequest req) {
        service.reserveStock(req);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("productId", req.productId());
        payload.put("quantity", req.quantity());
        return ApiResponse.ok("Reserved", payload);
    }

    @PostMapping("/internal/inventory/release")
    public ApiResponse<Object> release(@Valid @RequestBody ReserveItemRequest req) {
        service.releaseStock(req);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("productId", req.productId());
        payload.put("quantity", req.quantity());
        return ApiResponse.ok("Released", payload);
    }

    @PatchMapping("/internal/restaurants/{id}/rating-summary")
    public ApiResponse<Restaurant> syncRating(
            @PathVariable Long id,
            @Valid @RequestBody RatingSummaryRequest req
    ) {
        return ApiResponse.ok("Rating synced", service.syncRatingSummary(id, req));
    }
}
