package com.rikkei.dispatch.repository;

import com.rikkei.dispatch.entity.DeliveryVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeliveryVerificationRepository extends JpaRepository<DeliveryVerification, Long> {
    Optional<DeliveryVerification> findByOrderId(Long orderId);
}