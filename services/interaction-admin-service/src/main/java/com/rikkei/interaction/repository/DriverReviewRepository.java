package com.rikkei.interaction.repository;

import com.rikkei.interaction.entity.DriverReview;
import com.rikkei.interaction.enums.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DriverReviewRepository extends JpaRepository<DriverReview, Long> {
    List<DriverReview> findByDriverIdAndStatusOrderByCreatedAtDesc(Long driverId, ReviewStatus status);
    List<DriverReview> findByUserIdOrderByCreatedAtDesc(Long userId);
    boolean existsByUserIdAndDriverIdAndOrderId(Long userId, Long driverId, Long orderId);
}