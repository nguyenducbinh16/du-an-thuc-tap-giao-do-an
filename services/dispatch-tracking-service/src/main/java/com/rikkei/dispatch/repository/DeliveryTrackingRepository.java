package com.rikkei.dispatch.repository;

import com.rikkei.dispatch.entity.DeliveryTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeliveryTrackingRepository extends JpaRepository<DeliveryTracking, Long> {
    List<DeliveryTracking> findByOrderIdOrderByUpdatedAtDesc(Long orderId);
    Optional<DeliveryTracking> findTopByOrderIdOrderByUpdatedAtDesc(Long orderId);
}