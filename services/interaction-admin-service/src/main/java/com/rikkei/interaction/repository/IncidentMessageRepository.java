package com.rikkei.interaction.repository;

import com.rikkei.interaction.entity.IncidentMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentMessageRepository extends JpaRepository<IncidentMessage, Long> {
    List<IncidentMessage> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);
}
