$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $root

Write-Host "Starting MySQL 8.4 container..."
docker compose up -d mysql

Write-Host "Waiting for MySQL to become healthy..."
for ($i = 0; $i -lt 60; $i++) {
    $status = docker inspect --format '{{.State.Health.Status}}' sfis-mysql 2>$null
    if ($status -eq 'healthy') {
        Write-Host "MySQL is healthy on localhost:3306 (database: sfis_db)."
        exit 0
    }
    Start-Sleep -Seconds 2
}

throw "MySQL did not become healthy within 120 seconds. Run 'docker compose logs mysql'."
