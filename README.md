# InfraPulse Lite

Lightweight IT Infrastructure Monitoring & Incident Management lab project built with **Java 17, Spring Boot 3, MySQL, Bash, and PowerShell**.

## Features
- Cross-platform OS collectors (`linux_health.sh`, `windows_health.ps1`) for CPU, memory, disk, and HTTP health checks.
- REST API (`POST /api/v1/telemetry`, `GET /api/v1/telemetry`, `GET /api/v1/incidents`, `PATCH /api/v1/incidents/{id}/resolve`).
- Automatic `OPEN` incident creation when CPU, memory, disk, or endpoint health breaches thresholds.
- JUnit 5 + Mockito unit tests for `TelemetryService`.
- Troubleshooting runbook (`runbooks/high-cpu-linux.md`).

## Quick Start
1. Ensure MySQL is running on `localhost:3306` and update credentials in `backend/src/main/resources/application.properties` if needed.
2. Run the backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
3. Run unit tests:
   ```bash
   mvn test
   ```
4. Test telemetry ingestion:
   ```bash
   curl -X POST http://localhost:8080/api/v1/telemetry ^
     -H "Content-Type: application/json" ^
     -d "{\"host\":\"win-dev\",\"osType\":\"WINDOWS\",\"cpuPercent\":91.2,\"memoryPercent\":64.0,\"diskPercent\":52.0,\"httpStatus\":200}"
   ```
