package com.infrapulse.lite.dto;

import jakarta.validation.constraints.*;

public record TelemetryRequest(
    @NotBlank String host,
    @NotBlank String osType,
    @Min(0) @Max(100) double cpuPercent,
    @Min(0) @Max(100) double memoryPercent,
    @Min(0) @Max(100) double diskPercent,
    @Min(0) @Max(599) int httpStatus
) {}
