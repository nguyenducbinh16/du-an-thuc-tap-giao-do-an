package com.rikkei.dispatch.repository;

import com.rikkei.dispatch.entity.Dispatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DispatchRepository extends JpaRepository<Dispatch, Long> {
    Optional<Dispatch> findByOrderId(Long orderId);
}