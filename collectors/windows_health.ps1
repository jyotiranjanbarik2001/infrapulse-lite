param(
    [string]$ApiUrl = "http://localhost:8080/api/v1/telemetry",
    [string]$HealthUrl = "http://localhost:8080/actuator/health"
)

$hostName = $env:COMPUTERNAME
$cpu = (Get-CimInstance Win32_Processor | Measure-Object -Property LoadPercentage -Average).Average
if ($null -eq $cpu) { $cpu = 0 }

$os = Get-CimInstance Win32_OperatingSystem
$memPct = [math]::Round((($os.TotalVisibleMemorySize - $os.FreePhysicalMemory) / $os.TotalVisibleMemorySize) * 100, 1)

$disk = Get-CimInstance Win32_LogicalDisk -Filter "DeviceID='C:'"
$diskPct = [math]::Round((($disk.Size - $disk.FreeSpace) / $disk.Size) * 100, 1)

try {
    $resp = Invoke-WebRequest -Uri $HealthUrl -TimeoutSec 5 -UseBasicParsing
    $httpCode = [int]$resp.StatusCode
} catch {
    $httpCode = 0
}

$body = @{
    host          = $hostName
    osType        = "WINDOWS"
    cpuPercent    = [math]::Round([double]$cpu, 1)
    memoryPercent = $memPct
    diskPercent   = $diskPct
    httpStatus    = $httpCode
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri $ApiUrl -ContentType "application/json" -Body $body
