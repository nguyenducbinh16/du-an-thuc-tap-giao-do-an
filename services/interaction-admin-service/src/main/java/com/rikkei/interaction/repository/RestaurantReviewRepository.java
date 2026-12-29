package com.rikkei.interaction.repository;

import com.rikkei.interaction.entity.RestaurantReview;
import com.rikkei.interaction.enums.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RestaurantReviewRepository extends JpaRepository<RestaurantReview, Long> {
    List<RestaurantReview> findByRestaurantIdAndStatusOrderByCreatedAtDesc(Long restaurantId, ReviewStatus status);
    List<RestaurantReview> findByUserIdOrderByCreatedAtDesc(Long userId);
    boolean existsByUserIdAndRestaurantIdAndOrderId(Long userId, Long restaurantId, Long orderId);
}