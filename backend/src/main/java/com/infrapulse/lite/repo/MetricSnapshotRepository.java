package com.infrapulse.lite.repo;

import com.infrapulse.lite.model.MetricSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MetricSnapshotRepository extends JpaRepository<MetricSnapshot, Long> {
    List<MetricSnapshot> findTop50ByOrderByRecordedAtDesc();
}
