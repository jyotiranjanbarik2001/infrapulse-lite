package com.infrapulse.lite.controller;

import com.infrapulse.lite.dto.TelemetryRequest;
import com.infrapulse.lite.model.Incident;
import com.infrapulse.lite.model.MetricSnapshot;
import com.infrapulse.lite.service.TelemetryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class TelemetryController {
    private final TelemetryService service;

    public TelemetryController(TelemetryService service) {
        this.service = service;
    }

    @PostMapping("/telemetry")
    @ResponseStatus(HttpStatus.CREATED)
    public MetricSnapshot ingest(@Valid @RequestBody TelemetryRequest request) {
        return service.ingest(request);
    }

    @GetMapping("/telemetry")
    public List<MetricSnapshot> snapshots() {
        return service.recentSnapshots();
    }

    @GetMapping("/incidents")
    public List<Incident> incidents(@RequestParam(required = false) String status) {
        return service.incidents(status);
    }

    @PatchMapping("/incidents/{id}/resolve")
    public Incident resolve(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.resolveIncident(
            id,
            body.getOrDefault("rootCause", "Investigated via host diagnostics"),
            body.getOrDefault("resolutionNotes", "Threshold returned to normal")
        );
    }
}
