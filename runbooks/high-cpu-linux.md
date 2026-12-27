# Runbook: High CPU on Linux

1. Confirm snapshot alert and check load average: `uptime`
2. Identify top CPU consumers: `ps -eo pid,ppid,cmd,%cpu,%mem --sort=-%cpu | head -n 10`
3. Check service logs: `journalctl -u <service-name> -n 100 --no-pager`
4. Mitigate (restart hung unit or throttle batch job), then resolve the incident via `PATCH /api/v1/incidents/{id}/resolve` with root cause and notes.
