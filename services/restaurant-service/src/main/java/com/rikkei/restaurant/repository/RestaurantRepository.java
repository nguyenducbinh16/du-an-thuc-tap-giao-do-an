package com.rikkei.restaurant.repository;

import com.rikkei.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Optional<Restaurant> findFirstByOwnerId(Long ownerId);
    List<Restaurant> findByStatus(String status);
}