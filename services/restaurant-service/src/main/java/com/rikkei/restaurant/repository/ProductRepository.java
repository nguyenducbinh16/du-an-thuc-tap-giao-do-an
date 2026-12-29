package com.rikkei.restaurant.repository;

import com.rikkei.restaurant.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByRestaurantId(Long restaurantId);
    List<Product> findByRestaurantIdAndCategoryId(Long restaurantId, Long categoryId);
    boolean existsByCategoryId(Long categoryId);
}
