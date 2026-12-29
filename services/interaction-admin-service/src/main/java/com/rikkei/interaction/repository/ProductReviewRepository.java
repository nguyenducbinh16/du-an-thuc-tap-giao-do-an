package com.rikkei.interaction.repository;

import com.rikkei.interaction.entity.ProductReview;
import com.rikkei.interaction.enums.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    List<ProductReview> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, ReviewStatus status);
    List<ProductReview> findByUserIdOrderByCreatedAtDesc(Long userId);
    boolean existsByUserIdAndProductIdAndOrderId(Long userId, Long productId, Long orderId);
}