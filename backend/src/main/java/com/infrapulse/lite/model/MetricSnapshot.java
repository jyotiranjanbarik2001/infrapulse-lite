package com.infrapulse.lite.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "metric_snapshots")
public class MetricSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String host;

    @Column(name = "os_type", nullable = false, length = 40)
    private String osType;

    @Column(name = "cpu_percent", nullable = false)
    private double cpuPercent;

    @Column(name = "memory_percent", nullable = false)
    private double memoryPercent;

    @Column(name = "disk_percent", nullable = false)
    private double diskPercent;

    @Column(name = "http_status", nullable = false)
    private int httpStatus;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    public Long getId() { return id; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getOsType() { return osType; }
    public void setOsType(String osType) { this.osType = osType; }
    public double getCpuPercent() { return cpuPercent; }
    public void setCpuPercent(double cpuPercent) { this.cpuPercent = cpuPercent; }
    public double getMemoryPercent() { return memoryPercent; }
    public void setMemoryPercent(double memoryPercent) { this.memoryPercent = memoryPercent; }
    public double getDiskPercent() { return diskPercent; }
    public void setDiskPercent(double diskPercent) { this.diskPercent = diskPercent; }
    public int getHttpStatus() { return httpStatus; }
    public void setHttpStatus(int httpStatus) { this.httpStatus = httpStatus; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
