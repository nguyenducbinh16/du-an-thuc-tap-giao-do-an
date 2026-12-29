package com.rikkei.dispatch.repository;

import com.rikkei.dispatch.entity.DriverLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface DriverLocationRepository extends JpaRepository<DriverLocation, Long> {
    Optional<DriverLocation> findTopByDriverIdOrderByRecordedAtDesc(Long driverId);

    @Query("""
        SELECT dl FROM DriverLocation dl
        WHERE dl.recordedAt = (
            SELECT MAX(sub.recordedAt) FROM DriverLocation sub WHERE sub.driverId = dl.driverId
        )
        AND dl.online = true AND dl.busy = false
        """)
    List<DriverLocation> findAvailableDriversLatest();
}