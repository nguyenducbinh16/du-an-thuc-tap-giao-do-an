package com.rikkei.interaction.repository;

import com.rikkei.interaction.entity.IncidentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface IncidentRepository extends JpaRepository<IncidentEntity, Long>,
        JpaSpecificationExecutor<IncidentEntity> {
    List<IncidentEntity> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<IncidentEntity> findByStatusOrderByCreatedAtDesc(String status);
    List<IncidentEntity> findAllByOrderByCreatedAtDesc();
}
