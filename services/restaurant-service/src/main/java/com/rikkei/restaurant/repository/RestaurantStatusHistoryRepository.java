package com.rikkei.restaurant.repository;

import com.rikkei.restaurant.entity.RestaurantStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantStatusHistoryRepository extends JpaRepository<RestaurantStatusHistory, Long> {
}