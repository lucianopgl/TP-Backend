# Script para levantar todo el ecosistema TPI Logística con Docker
# Autor: Sistema TPI Backend G87
# Fecha: 2025-11-16
# Incluye: Keycloak + PostgreSQL + 6 Microservicios

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  TPI LOGÍSTICA - Docker Deployment FULL   " -ForegroundColor Cyan
Write-Host "  13 Contenedores: Keycloak + Services     " -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Verificar que Docker está corriendo
Write-Host "[1/6] Verificando Docker..." -ForegroundColor Yellow
$dockerRunning = docker info 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ Docker no está corriendo. Por favor inicia Docker Desktop." -ForegroundColor Red
    exit 1
}
Write-Host "✓ Docker está corriendo" -ForegroundColor Green

# Limpiar contenedores y volúmenes anteriores
Write-Host ""
Write-Host "[2/6] Limpiando entorno anterior..." -ForegroundColor Yellow
docker-compose down -v 2>$null
Write-Host "✓ Entorno limpio" -ForegroundColor Green

# Compilar todos los servicios
Write-Host ""
Write-Host "[3/6] Compilando servicios Java..." -ForegroundColor Yellow
Write-Host "    Esto puede tomar varios minutos..." -ForegroundColor Gray
mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ Error en compilación" -ForegroundColor Red
    exit 1
}
Write-Host "✓ Compilación exitosa" -ForegroundColor Green

# Construir imágenes Docker
Write-Host ""
Write-Host "[4/6] Construyendo imágenes Docker..." -ForegroundColor Yellow
Write-Host "    Esto puede tomar varios minutos la primera vez..." -ForegroundColor Gray
docker-compose build
if ($LASTEXITCODE -ne 0) {
    Write-Host "✗ Error construyendo imágenes" -ForegroundColor Red
    exit 1
}
Write-Host "✓ Imágenes construidas" -ForegroundColor Green

# Levantar PostgreSQL para Keycloak primero
Write-Host ""
Write-Host "[5/8] Iniciando PostgreSQL para Keycloak..." -ForegroundColor Yellow
docker-compose up -d postgres-keycloak
Write-Host "    Esperando PostgreSQL Keycloak (15 segundos)..." -ForegroundColor Gray
Start-Sleep -Seconds 15
Write-Host "✓ PostgreSQL Keycloak iniciado" -ForegroundColor Green

# Levantar Keycloak
Write-Host ""
Write-Host "[6/8] Iniciando Keycloak (OAuth2/JWT)..." -ForegroundColor Yellow
Write-Host "    Keycloak puede tardar 60-90 segundos..." -ForegroundColor Gray
docker-compose up -d keycloak
Start-Sleep -Seconds 90
Write-Host "✓ Keycloak iniciado" -ForegroundColor Green

# Levantar bases de datos de microservicios
Write-Host ""
Write-Host "[7/8] Iniciando bases de datos de microservicios..." -ForegroundColor Yellow
docker-compose up -d postgres-solicitudes postgres-flota postgres-operaciones postgres-clientes
Write-Host "    Esperando que las bases de datos estén listas (30 segundos)..." -ForegroundColor Gray
Start-Sleep -Seconds 30
Write-Host "✓ Bases de datos iniciadas" -ForegroundColor Green

# Levantar todos los servicios
Write-Host ""
Write-Host "[8/8] Iniciando microservicios..." -ForegroundColor Yellow
Write-Host "    Esto puede tomar 1-2 minutos..." -ForegroundColor Gray
docker-compose up -d
Start-Sleep -Seconds 60

# Verificar estado
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  ESTADO DE LOS SERVICIOS              " -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
docker-compose ps

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  DESPLIEGUE COMPLETADO              " -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Keycloak (OAuth2 / JWT):" -ForegroundColor Cyan
Write-Host "  Admin Console:    http://localhost:8080 (admin/admin)" -ForegroundColor White
Write-Host "  Realm:            http://localhost:8080/realms/logistica" -ForegroundColor White
Write-Host ""
Write-Host "URLs de los servicios:" -ForegroundColor Cyan
Write-Host "  Gateway:          http://localhost:8088" -ForegroundColor White
Write-Host "  Solicitudes:      http://localhost:8081" -ForegroundColor White
Write-Host "  Flota:            http://localhost:8084" -ForegroundColor White
Write-Host "  Operaciones:      http://localhost:8082" -ForegroundColor White
Write-Host "  Clientes:         http://localhost:9090" -ForegroundColor White
Write-Host "  Maps:             http://localhost:8085" -ForegroundColor White
Write-Host ""
Write-Host "Bases de datos PostgreSQL:" -ForegroundColor Cyan
Write-Host "  Keycloak DB:      (interno) keycloak/keycloak" -ForegroundColor White
Write-Host "  Solicitudes:      localhost:5432 (postgres/postgres)" -ForegroundColor White
Write-Host "  Flota:            localhost:5433 (postgres/postgres)" -ForegroundColor White
Write-Host "  Operaciones:      localhost:5434 (postgres/postgres)" -ForegroundColor White
Write-Host "  Clientes:         localhost:5435 (postgres/postgres)" -ForegroundColor White
Write-Host ""
Write-Host "Configuracion de Keycloak Requerida:" -ForegroundColor Yellow
Write-Host "  1. Acceder a http://localhost:8080" -ForegroundColor White
Write-Host "  2. Crear Realm 'logistica'" -ForegroundColor White
Write-Host "  3. Crear Roles: ADMIN, OPERADOR, CLIENTE, TRANSPORTISTA" -ForegroundColor White
Write-Host "  4. Crear Cliente OAuth2: 'tpi-backend'" -ForegroundColor White
Write-Host "  5. Ver DOCKER-README.md para mas detalles" -ForegroundColor White
Write-Host ""
Write-Host "Comandos utiles:" -ForegroundColor Cyan
Write-Host "  Ver logs:         docker-compose logs -f SERVICIO" -ForegroundColor White
Write-Host "  Detener todo:     docker-compose down" -ForegroundColor White
Write-Host "  Reiniciar:        docker-compose restart SERVICIO" -ForegroundColor White
Write-Host ""
