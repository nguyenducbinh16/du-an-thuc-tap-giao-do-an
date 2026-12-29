package com.rikkei.interaction.repository;

import com.rikkei.interaction.entity.ReviewReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewReportRepository extends JpaRepository<ReviewReport, Long> {
    boolean existsByReviewTypeAndReviewIdAndReporterId(String reviewType, Long reviewId, Long reporterId);
    Page<ReviewReport> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<ReviewReport> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
}
