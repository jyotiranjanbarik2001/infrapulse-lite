package com.infrapulse.lite.service;

import com.infrapulse.lite.dto.TelemetryRequest;
import com.infrapulse.lite.model.Incident;
import com.infrapulse.lite.model.MetricSnapshot;
import com.infrapulse.lite.repo.IncidentRepository;
import com.infrapulse.lite.repo.MetricSnapshotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class TelemetryService {
    private final MetricSnapshotRepository snapshotRepo;
    private final IncidentRepository incidentRepo;

    @Value("${infrapulse.thresholds.cpu:85.0}")
    private double cpuThreshold;

    @Value("${infrapulse.thresholds.memory:90.0}")
    private double memoryThreshold;

    @Value("${infrapulse.thresholds.disk:85.0}")
    private double diskThreshold;

    public TelemetryService(MetricSnapshotRepository snapshotRepo, IncidentRepository incidentRepo) {
        this.snapshotRepo = snapshotRepo;
        this.incidentRepo = incidentRepo;
    }

    public MetricSnapshot ingest(TelemetryRequest req) {
        MetricSnapshot snap = new MetricSnapshot();
        snap.setHost(req.host());
        snap.setOsType(req.osType());
        snap.setCpuPercent(req.cpuPercent());
        snap.setMemoryPercent(req.memoryPercent());
        snap.setDiskPercent(req.diskPercent());
        snap.setHttpStatus(req.httpStatus());
        MetricSnapshot saved = snapshotRepo.save(snap);

        List<Incident> created = new ArrayList<>();
        if (req.cpuPercent() >= cpuThreshold) {
            created.add(openIncident(req.host(), "CPU", "HIGH",
                "CPU usage at " + req.cpuPercent() + "% (>= " + cpuThreshold + "%)"));
        }
        if (req.memoryPercent() >= memoryThreshold) {
            created.add(openIncident(req.host(), "MEMORY", "HIGH",
                "Memory usage at " + req.memoryPercent() + "% (>= " + memoryThreshold + "%)"));
        }
        if (req.diskPercent() >= diskThreshold) {
            created.add(openIncident(req.host(), "DISK", "MEDIUM",
                "Disk usage at " + req.diskPercent() + "% (>= " + diskThreshold + "%)"));
        }
        if (req.httpStatus() >= 500 || req.httpStatus() == 0) {
            created.add(openIncident(req.host(), "ENDPOINT", "CRITICAL",
                "Endpoint health check failed with status " + req.httpStatus()));
        }
        if (!created.isEmpty()) {
            incidentRepo.saveAll(created);
        }
        return saved;
    }

    private Incident openIncident(String host, String category, String severity, String summary) {
        Incident inc = new Incident();
        inc.setHost(host);
        inc.setCategory(category);
        inc.setSeverity(severity);
        inc.setStatus("OPEN");
        inc.setSummary(summary);
        return inc;
    }

    public List<MetricSnapshot> recentSnapshots() {
        return snapshotRepo.findTop50ByOrderByRecordedAtDesc();
    }

    public List<Incident> incidents(String status) {
        if (status == null || status.isBlank()) {
            return incidentRepo.findAllByOrderByCreatedAtDesc();
        }
        return incidentRepo.findByStatusOrderByCreatedAtDesc(status.toUpperCase());
    }

    public Incident resolveIncident(Long id, String rootCause, String resolutionNotes) {
        Incident inc = incidentRepo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Incident not found: " + id));
        inc.setStatus("RESOLVED");
        inc.setRootCause(rootCause);
        inc.setResolutionNotes(resolutionNotes);
        inc.setResolvedAt(Instant.now());
        return incidentRepo.save(inc);
    }
}
