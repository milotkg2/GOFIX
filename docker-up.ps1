# Levantar todo el stack GOFIX con Docker
# Uso: .\docker-up.ps1          (primera vez o tras cambios)
#      .\docker-up.ps1 -Quick   (sin rebuild)

param(
    [switch]$Quick,
    [switch]$Down
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not (Test-Path ".env")) {
    Copy-Item ".env.example" ".env"
    Write-Host "Archivo .env creado desde .env.example" -ForegroundColor Yellow
}

if ($Down) {
    docker compose down
    exit 0
}

if ($Quick) {
    docker compose up -d
} else {
    docker compose up -d --build
}

Write-Host ""
Write-Host "GOFIX stack iniciado:" -ForegroundColor Green
Write-Host "  App:      http://localhost:4200"
Write-Host "  API:      http://localhost:8080/api/health"
Write-Host "  Swagger:  http://localhost:8080/swagger-ui.html"
Write-Host ""
Write-Host "Admin: admin@gofix.cl / Admin123!"
Write-Host "Cliente demo: cliente1@gofix.cl / Cliente123!"
Write-Host "Logs: docker compose logs -f"
