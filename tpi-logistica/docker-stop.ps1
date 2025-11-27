# Script para detener el ecosistema TPI Logística Docker
# Autor: Sistema TPI Backend G87
# Fecha: 2025-11-16

param(
    [switch]$KeepData,
    [switch]$RemoveImages
)

Write-Host "========================================" -ForegroundColor Red
Write-Host "  TPI LOGÍSTICA - Docker Shutdown     " -ForegroundColor Red
Write-Host "========================================" -ForegroundColor Red
Write-Host ""

if ($RemoveImages) {
    Write-Host "Deteniendo y eliminando contenedores, volúmenes e imágenes..." -ForegroundColor Yellow
    docker-compose down -v --rmi all
    Write-Host "✓ Todo eliminado (incluidas imágenes)" -ForegroundColor Green
}
elseif ($KeepData) {
    Write-Host "Deteniendo contenedores (manteniendo datos)..." -ForegroundColor Yellow
    docker-compose down
    Write-Host "✓ Contenedores detenidos, datos preservados" -ForegroundColor Green
}
else {
    Write-Host "Deteniendo contenedores y eliminando volúmenes..." -ForegroundColor Yellow
    docker-compose down -v
    Write-Host "✓ Contenedores y volúmenes eliminados" -ForegroundColor Green
}

Write-Host ""
Write-Host "Uso del script:" -ForegroundColor Cyan
Write-Host "  .\docker-stop.ps1              # Detiene y elimina volúmenes" -ForegroundColor White
Write-Host "  .\docker-stop.ps1 -KeepData    # Detiene pero mantiene datos" -ForegroundColor White
Write-Host "  .\docker-stop.ps1 -RemoveImages # Elimina todo incluidas imágenes" -ForegroundColor White
Write-Host ""
