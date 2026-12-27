#!/usr/bin/env bash
set -euo pipefail

API_URL="${1:-http://localhost:8080/api/v1/telemetry}"
HEALTH_URL="${2:-http://localhost:8080/actuator/health}"

HOST="$(hostname)"
CPU_IDLE=$(LC_ALL=C top -bn1 | awk -F'id,' '/%Cpu/ {split($1, a, ","); print a[length(a)]}' | tr -dc '0-9.' || true)
CPU_PCT=$(awk -v idle="${CPU_IDLE:-100}" 'BEGIN { val = 100 - idle; if (val < 0) val = 0; printf "%.1f", val }')

MEM_PCT=$(free | awk '/Mem:/ { printf "%.1f", ($3/$2)*100 }')
DISK_PCT=$(df -P / | awk 'NR==2 { gsub("%","",$5); print $5 }')
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" --max-time 5 "$HEALTH_URL" || echo "0")

PAYLOAD=$(cat <<EOF
{"host":"${HOST}","osType":"LINUX","cpuPercent":${CPU_PCT},"memoryPercent":${MEM_PCT},"diskPercent":${DISK_PCT},"httpStatus":${HTTP_CODE}}
EOF
)

curl -sf -X POST -H "Content-Type: application/json" -d "$PAYLOAD" "$API_URL"
echo ""
