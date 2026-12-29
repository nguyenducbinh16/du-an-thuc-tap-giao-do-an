package com.rikkei.restaurant.service;

import com.rikkei.restaurant.dto.RestaurantDtos.CartItemCheck;
import com.rikkei.restaurant.dto.RestaurantDtos.CategoryRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.ProductRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.RatingSummaryRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.ReserveItemRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.StatusRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.UpdateProductRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.UpdateRestaurantRequest;
import com.rikkei.restaurant.dto.RestaurantDtos.ValidateCartRequest;
import com.rikkei.restaurant.entity.Category;
import com.rikkei.restaurant.entity.Inventory;
import com.rikkei.restaurant.entity.Product;
import com.rikkei.restaurant.entity.Restaurant;
import com.rikkei.restaurant.entity.RestaurantStatusHistory;
import com.rikkei.restaurant.repository.CategoryRepository;
import com.rikkei.restaurant.repository.InventoryRepository;
import com.rikkei.restaurant.repository.ProductRepository;
import com.rikkei.restaurant.repository.RestaurantRepository;
import com.rikkei.restaurant.repository.RestaurantStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final RestaurantStatusHistoryRepository historyRepository;

    public List<Restaurant> listRestaurants(String status, String keyword) {
        List<Restaurant> base = (status != null && !status.isBlank())
                ? restaurantRepository.findByStatus(status.trim().toUpperCase())
                : restaurantRepository.findAll();
        if (keyword == null || keyword.isBlank()) {
            return base;
        }
        String kw = keyword.trim().toLowerCase();
        List<Restaurant> filtered = new ArrayList<>();
        for (Restaurant r : base) {
            if (r.getName().toLowerCase().contains(kw) || r.getAddress().toLowerCase().contains(kw)) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    public Restaurant getRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found: " + id));
    }

    public Restaurant getMyRestaurant(Long userId) {
        return restaurantRepository.findFirstByOwnerId(userId)
                .orElseThrow(() -> new NoSuchElementException("Restaurant not found for owner: " + userId));
    }

    @Transactional
    public Restaurant updateMyRestaurant(Long userId, UpdateRestaurantRequest req) {
        Restaurant r = getMyRestaurant(userId);
        r.setName(req.name());
        r.setDescription(req.description());
        r.setPhone(req.phone());
        r.setAddress(req.address());
        r.setLatitude(req.latitude());
        r.setLongitude(req.longitude());
        r.setDeliveryRadiusKm(req.deliveryRadiusKm());
        r.setAvatarUrl(req.avatarUrl());
        r.setUpdatedAt(Instant.now());
        return restaurantRepository.save(r);
    }

    @Transactional
    public Restaurant changeStatus(Long userId, boolean isAdmin, StatusRequest req) {
        Restaurant r = getMyRestaurant(userId);
        if (!isAdmin && !Objects.equals(r.getOwnerId(), userId)) {
            throw new AccessDeniedException("Not owner of restaurant");
        }
        String nextStatus = req.status().trim().toUpperCase();
        if (!"OPEN".equals(nextStatus) && !"PAUSED".equals(nextStatus) && !"CLOSED".equals(nextStatus)) {
            throw new IllegalArgumentException("Invalid status: " + nextStatus);
        }
        String oldStatus = r.getStatus();
        r.setStatus(nextStatus);
        r.setIsOpen("OPEN".equals(nextStatus));
        r.setUpdatedAt(Instant.now());
        Restaurant saved = restaurantRepository.save(r);
        historyRepository.save(RestaurantStatusHistory.builder()
                .restaurantId(r.getId())
                .oldStatus(oldStatus)
                .newStatus(nextStatus)
                .changedBy(userId)
                .reason(req.reason())
                .changedAt(Instant.now())
                .build());
        return saved;
    }

    public List<Category> getCategories(Long restaurantId) {
        return categoryRepository.findByRestaurantIdOrderBySortOrderAsc(restaurantId);
    }

    @Transactional
    public Category createCategory(Long userId, CategoryRequest req) {
        Restaurant r = getMyRestaurant(userId);
        Category cat = Category.builder()
                .restaurantId(r.getId())
                .name(req.name().trim())
                .sortOrder(req.sortOrder() != null ? req.sortOrder() : 0)
                .isActive(true)
                .createdAt(Instant.now())
                .build();
        return categoryRepository.save(cat);
    }

    @Transactional
    public Category updateCategory(Long userId, boolean isAdmin, Long categoryId, CategoryRequest req) {
        Category cat = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + categoryId));
        Restaurant r = getRestaurant(cat.getRestaurantId());
        if (!isAdmin && !Objects.equals(r.getOwnerId(), userId)) {
            throw new AccessDeniedException("Not owner of category restaurant");
        }
        cat.setName(req.name().trim());
        if (req.sortOrder() != null) {
            cat.setSortOrder(req.sortOrder());
        }
        return categoryRepository.save(cat);
    }

    @Transactional
    public void deleteCategory(Long userId, boolean isAdmin, Long categoryId) {
        Category cat = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException("Category not found: " + categoryId));
        Restaurant r = getRestaurant(cat.getRestaurantId());
        if (!isAdmin && !Objects.equals(r.getOwnerId(), userId)) {
            throw new AccessDeniedException("Not owner of category restaurant");
        }
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new IllegalStateException("Cannot delete category that still has products");
        }
        categoryRepository.delete(cat);
    }

    public List<Product> getProducts(Long restaurantId, Long categoryId) {
        if (categoryId != null) {
            return productRepository.findByRestaurantIdAndCategoryId(restaurantId, categoryId);
        }
        return productRepository.findByRestaurantId(restaurantId);
    }

    @Transactional
    public Product createProduct(Long userId, ProductRequest req) {
        Restaurant r = getMyRestaurant(userId);
        Instant now = Instant.now();
        Product p = Product.builder()
                .restaurantId(r.getId())
                .categoryId(req.categoryId())
                .name(req.name().trim())
                .description(req.description())
                .basePrice(req.basePrice())
                .imageUrl(req.imageUrl())
                .isAvailable(req.isAvailable() == null || req.isAvailable())
                .isBestSeller(Boolean.TRUE.equals(req.isBestSeller()))
                .serveStart(req.serveStart())
                .serveEnd(req.serveEnd())
                .createdAt(now)
                .updatedAt(now)
                .build();
        Product saved = productRepository.save(p);
        int stock = req.initialStock() != null ? Math.max(0, req.initialStock()) : 0;
        inventoryRepository.save(Inventory.builder()
                .productId(saved.getId())
                .restaurantId(r.getId())
                .stockQuantity(stock)
                .reservedQty(0)
                .updatedAt(now)
                .build());
        return saved;
    }

    @Transactional
    public Product updateProduct(Long userId, boolean isAdmin, Long productId, UpdateProductRequest req) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));
        Restaurant r = getRestaurant(p.getRestaurantId());
        if (!isAdmin && !Objects.equals(r.getOwnerId(), userId)) {
            throw new AccessDeniedException("Not owner of product restaurant");
        }
        if (req.categoryId() != null) {
            Category targetCat = categoryRepository.findById(req.categoryId())
                    .orElseThrow(() -> new NoSuchElementException("Category not found: " + req.categoryId()));
            if (!Objects.equals(targetCat.getRestaurantId(), r.getId())) {
                throw new IllegalArgumentException("Category does not belong to this restaurant");
            }
            p.setCategoryId(req.categoryId());
        }
        p.setName(req.name().trim());
        if (req.description() != null) {
            p.setDescription(req.description());
        }
        p.setBasePrice(req.basePrice());
        if (req.imageUrl() != null) {
            p.setImageUrl(req.imageUrl());
        }
        if (req.isBestSeller() != null) {
            p.setIsBestSeller(req.isBestSeller());
        }
        if (req.serveStart() != null) {
            p.setServeStart(req.serveStart());
        }
        if (req.serveEnd() != null) {
            p.setServeEnd(req.serveEnd());
        }
        p.setUpdatedAt(Instant.now());
        return productRepository.save(p);
    }

    @Transactional
    public void deleteProduct(Long userId, boolean isAdmin, Long productId) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));
        Restaurant r = getRestaurant(p.getRestaurantId());
        if (!isAdmin && !Objects.equals(r.getOwnerId(), userId)) {
            throw new AccessDeniedException("Not owner of product restaurant");
        }
        inventoryRepository.deleteByProductId(productId);
        productRepository.delete(p);
    }

    @Transactional
    public Product updateProductAvailability(Long userId, boolean isAdmin, Long productId, boolean available) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + productId));
        Restaurant r = getRestaurant(p.getRestaurantId());
        if (!isAdmin && !Objects.equals(r.getOwnerId(), userId)) {
            throw new AccessDeniedException("Not owner of product restaurant");
        }
        p.setIsAvailable(available);
        p.setUpdatedAt(Instant.now());
        return productRepository.save(p);
    }

    public List<Inventory> getMyInventory(Long userId) {
        Restaurant r = getMyRestaurant(userId);
        return inventoryRepository.findByRestaurantId(r.getId());
    }

    @Transactional
    public Inventory updateStock(Long userId, boolean isAdmin, Long productId, int stockQty) {
        if (stockQty < 0) {
            throw new IllegalArgumentException("stockQuantity must be >= 0");
        }
        Inventory inv = inventoryRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Inventory not found: " + productId));
        Restaurant r = getRestaurant(inv.getRestaurantId());
        if (!isAdmin && !Objects.equals(r.getOwnerId(), userId)) {
            throw new AccessDeniedException("Not owner of inventory restaurant");
        }
        inv.setStockQuantity(stockQty);
        inv.setUpdatedAt(Instant.now());
        return inventoryRepository.save(inv);
    }

    @Transactional
    public void reserveStock(ReserveItemRequest req) {
        Inventory inv = inventoryRepository.findById(req.productId())
                .orElseThrow(() -> new NoSuchElementException("Inventory not found: " + req.productId()));
        int available = inv.getStockQuantity() - inv.getReservedQty();
        if (available < req.quantity()) {
            throw new IllegalStateException("Insufficient stock for product " + req.productId());
        }
        inv.setReservedQty(inv.getReservedQty() + req.quantity());
        inv.setUpdatedAt(Instant.now());
        inventoryRepository.save(inv);
    }

    @Transactional
    public void releaseStock(ReserveItemRequest req) {
        inventoryRepository.findById(req.productId()).ifPresent(inv -> {
            inv.setReservedQty(Math.max(0, inv.getReservedQty() - req.quantity()));
            inv.setUpdatedAt(Instant.now());
            inventoryRepository.save(inv);
        });
    }

    @Transactional
    public Restaurant syncRatingSummary(Long restaurantId, RatingSummaryRequest req) {
        Restaurant r = getRestaurant(restaurantId);
        r.setRatingAvg(req.ratingAvg());
        r.setRatingCount(req.ratingCount());
        r.setUpdatedAt(Instant.now());
        return restaurantRepository.save(r);
    }

    public Map<String, Object> validateCart(ValidateCartRequest req) {
        Restaurant r = getRestaurant(req.restaurantId());
        boolean open = Boolean.TRUE.equals(r.getIsOpen()) && "OPEN".equalsIgnoreCase(r.getStatus());
        BigDecimal subtotal = BigDecimal.ZERO;
        List<Map<String, Object>> itemRows = new ArrayList<>();
        if (req.items() != null) {
            for (CartItemCheck item : req.items()) {
                Product p = productRepository.findById(item.productId())
                        .orElseThrow(() -> new NoSuchElementException("Product not found: " + item.productId()));
                Inventory inv = inventoryRepository.findById(item.productId()).orElse(null);
                int available = inv != null ? inv.getStockQuantity() - inv.getReservedQty() : 0;
                boolean ok = Boolean.TRUE.equals(p.getIsAvailable()) && available >= item.quantity();
                BigDecimal lineTotal = p.getBasePrice().multiply(BigDecimal.valueOf(item.quantity()));
                subtotal = subtotal.add(lineTotal);
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("productId", p.getId());
                row.put("name", p.getName());
                row.put("quantity", item.quantity());
                row.put("unitPrice", p.getBasePrice());
                row.put("availableStock", available);
                row.put("ok", ok);
                itemRows.add(row);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("restaurantId", r.getId());
        result.put("restaurantOpen", open);
        result.put("subtotal", subtotal);
        result.put("items", itemRows);
        return result;
    }
}
