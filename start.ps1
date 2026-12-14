$ErrorActionPreference = "Stop"

$RootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $RootDir "backend"
$FrontendDir = Join-Path $RootDir "frontend"

# Ensure JAVA_HOME is set
if (-not $env:JAVA_HOME) {
    $env:JAVA_HOME = [System.Environment]::GetEnvironmentVariable("JAVA_HOME", "User")
}
if (-not $env:JAVA_HOME) {
    $env:JAVA_HOME = [System.Environment]::GetEnvironmentVariable("JAVA_HOME", "Machine")
}
if (-not $env:JAVA_HOME) {
    $jdk = Get-ChildItem "C:\Program Files\Eclipse Adoptium" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
    if ($jdk) { $env:JAVA_HOME = $jdk }
}

if (-not $env:JAVA_HOME) {
    Write-Error "JAVA_HOME is not set and no JDK was found. Please install JDK 17+."
    exit 1
}

Write-Host "Starting Online Banking Backend on http://127.0.0.1:8070 ..." -ForegroundColor Cyan
$GitBash = "C:\Program Files\Git\bin\bash.exe"
if (Test-Path $GitBash) {
    $backendProc = Start-Process -FilePath $GitBash -ArgumentList "-c", "./mvnw spring-boot:run" -WorkingDirectory $BackendDir -PassThru
} else {
    $backendProc = Start-Process -FilePath (Join-Path $BackendDir "mvnw.cmd") -ArgumentList "spring-boot:run" -WorkingDirectory $BackendDir -PassThru
}

Write-Host "Starting Online Banking Frontend on http://localhost:3000 ..." -ForegroundColor Cyan
$frontendProc = Start-Process -FilePath "npm.cmd" -ArgumentList "start" -WorkingDirectory $FrontendDir -PassThru

Write-Host ""
Write-Host "Both services are starting:" -ForegroundColor Green
Write-Host "  Frontend: http://localhost:3000"
Write-Host "  Backend:  http://127.0.0.1:8070"
Write-Host "Press Ctrl+C or close the spawned windows to stop."

try {
    Wait-Process -Id $backendProc.Id, $frontendProc.Id
} finally {
    if (-not $backendProc.HasExited) { Stop-Process -Id $backendProc.Id -Force -ErrorAction SilentlyContinue }
    if (-not $frontendProc.HasExited) { Stop-Process -Id $frontendProc.Id -Force -ErrorAction SilentlyContinue }
}
