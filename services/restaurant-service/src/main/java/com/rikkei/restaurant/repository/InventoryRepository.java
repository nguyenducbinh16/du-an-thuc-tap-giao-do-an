package com.rikkei.restaurant.repository;

import com.rikkei.restaurant.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    List<Inventory> findByRestaurantId(Long restaurantId);
    void deleteByProductId(Long productId);
}
