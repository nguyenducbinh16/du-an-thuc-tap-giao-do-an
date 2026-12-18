package com.rikkei.restaurant.repository;

import com.rikkei.restaurant.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByRestaurantIdOrderBySortOrderAsc(Long restaurantId);
}