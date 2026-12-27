CREATE DATABASE IF NOT EXISTS infrapulse_lite;
USE infrapulse_lite;

CREATE TABLE IF NOT EXISTS metric_snapshots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    host VARCHAR(120) NOT NULL,
    os_type VARCHAR(40) NOT NULL,
    cpu_percent DOUBLE NOT NULL,
    memory_percent DOUBLE NOT NULL,
    disk_percent DOUBLE NOT NULL,
    http_status INT NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS incidents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    host VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    summary VARCHAR(255) NOT NULL,
    root_cause TEXT,
    resolution_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL
);
