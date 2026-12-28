$ErrorActionPreference = "Stop"

$jdk21 = "C:\Program Files\Java\jdk-21"
if (Test-Path -LiteralPath $jdk21) {
    $env:JAVA_HOME = $jdk21
}

Set-Location -LiteralPath (Join-Path $PSScriptRoot "..\sfis-backend")
Write-Host "=== Backend: clean verify ==="
& .\mvnw.cmd clean verify

Set-Location -LiteralPath (Join-Path $PSScriptRoot "..\sfis-frontend")
if (-not (Test-Path -LiteralPath "node_modules")) {
    npm install
}
Write-Host "=== Frontend: tests + typecheck + build ==="
npm run test
npm run build
