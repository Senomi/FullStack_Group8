$ErrorActionPreference = "Stop"

$jdk21 = "C:\Program Files\Java\jdk-21"
if (Test-Path -LiteralPath $jdk21) {
    $env:JAVA_HOME = $jdk21
}

if (-not $env:JAVA_HOME) {
    throw "JAVA_HOME is not set. Install JDK 21 and set JAVA_HOME before running the backend."
}

Write-Host "Using JAVA_HOME=$env:JAVA_HOME"

Set-Location -LiteralPath (Join-Path $PSScriptRoot "..\sfis-backend")

if (-not (Test-Path -LiteralPath ".\mvnw.cmd")) {
    throw "Maven wrapper not found. Run 'mvn -N wrapper:wrapper' inside sfis-backend."
}

& .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
