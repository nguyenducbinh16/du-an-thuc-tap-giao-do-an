package com.rikkei.dispatch.repository;

import com.rikkei.dispatch.entity.DriverAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DriverAssignmentRepository extends JpaRepository<DriverAssignment, Long> {
    List<DriverAssignment> findByDispatchIdOrderByOfferedAtDesc(Long dispatchId);
    Optional<DriverAssignment> findTopByDispatchIdAndDriverIdOrderByOfferedAtDesc(Long dispatchId, Long driverId);
}