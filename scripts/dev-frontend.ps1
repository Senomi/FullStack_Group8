$ErrorActionPreference = "Stop"

Set-Location -LiteralPath (Join-Path $PSScriptRoot "..\sfis-frontend")

if (-not (Test-Path -LiteralPath "node_modules")) {
    Write-Host "Installing frontend dependencies..."
    npm install
}

npm run dev
