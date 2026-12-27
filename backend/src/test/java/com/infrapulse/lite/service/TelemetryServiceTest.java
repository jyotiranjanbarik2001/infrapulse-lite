package com.infrapulse.lite.service;

import com.infrapulse.lite.dto.TelemetryRequest;
import com.infrapulse.lite.model.Incident;
import com.infrapulse.lite.model.MetricSnapshot;
import com.infrapulse.lite.repo.IncidentRepository;
import com.infrapulse.lite.repo.MetricSnapshotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelemetryServiceTest {

    @Mock
    private MetricSnapshotRepository snapshotRepo;

    @Mock
    private IncidentRepository incidentRepo;

    @InjectMocks
    private TelemetryService telemetryService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(telemetryService, "cpuThreshold", 85.0);
        ReflectionTestUtils.setField(telemetryService, "memoryThreshold", 90.0);
        ReflectionTestUtils.setField(telemetryService, "diskThreshold", 85.0);

        when(snapshotRepo.save(any(MetricSnapshot.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void ingest_healthyMetrics_savesSnapshotAndCreatesNoIncidents() {
        TelemetryRequest request = new TelemetryRequest(
            "linux-node-1", "LINUX", 42.5, 61.0, 55.0, 200
        );
        MetricSnapshot saved = telemetryService.ingest(request);
        assertEquals("linux-node-1", saved.getHost());
        assertEquals(200, saved.getHttpStatus());
        verify(snapshotRepo, times(1)).save(any(MetricSnapshot.class));
        verify(incidentRepo, never()).saveAll(any());
    }

    @Test
    void ingest_thresholdBreaches_createsOpenIncidentsForEachViolation() {
        TelemetryRequest request = new TelemetryRequest(
            "win-app-1", "WINDOWS", 92.0, 95.5, 88.0, 503
        );
        telemetryService.ingest(request);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Incident>> captor = ArgumentCaptor.forClass(List.class);
        verify(incidentRepo, times(1)).saveAll(captor.capture());

        List<Incident> created = captor.getValue();
        assertEquals(4, created.size());
        assertTrue(created.stream().allMatch(inc -> "OPEN".equals(inc.getStatus())));
        assertTrue(created.stream().allMatch(inc -> "win-app-1".equals(inc.getHost())));

        Set<String> categories = created.stream()
            .map(Incident::getCategory)
            .collect(Collectors.toSet());
        assertEquals(Set.of("CPU", "MEMORY", "DISK", "ENDPOINT"), categories);

        Incident endpointIncident = created.stream()
            .filter(inc -> "ENDPOINT".equals(inc.getCategory()))
            .findFirst()
            .orElseThrow();
        assertEquals("CRITICAL", endpointIncident.getSeverity());
    }

    @Test
    void ingest_zeroHttpStatus_createsCriticalEndpointIncident() {
        TelemetryRequest request = new TelemetryRequest(
            "linux-node-2", "LINUX", 20.0, 30.0, 40.0, 0
        );
        telemetryService.ingest(request);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Incident>> captor = ArgumentCaptor.forClass(List.class);
        verify(incidentRepo, times(1)).saveAll(captor.capture());

        List<Incident> created = captor.getValue();
        assertEquals(1, created.size());
        assertEquals("ENDPOINT", created.get(0).getCategory());
        assertEquals("CRITICAL", created.get(0).getSeverity());
        assertEquals("OPEN", created.get(0).getStatus());
    }
}
