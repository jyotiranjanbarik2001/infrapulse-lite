package com.infrapulse.lite.repo;

import com.infrapulse.lite.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findByStatusOrderByCreatedAtDesc(String status);
    List<Incident> findAllByOrderByCreatedAtDesc();
}
