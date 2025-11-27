# TPI Logística - Guía de Despliegue Docker

## 🐳 Prerequisitos

- Docker Desktop instalado y corriendo
- Maven 3.6+ 
- JDK 21
- 8GB RAM disponible (recomendado)

## 🚀 Inicio Rápido

### Levantar todo el ecosistema:
```powershell
.\docker-start.ps1
```

Este script automáticamente:
1. Verifica Docker
2. Limpia entorno anterior
3. Compila todos los servicios
4. Construye imágenes Docker
5. Inicia bases de datos PostgreSQL
6. Inicia todos los microservicios

**Tiempo estimado:** 5-10 minutos (primera vez)

### Detener el ecosistema:
```powershell
# Detener y eliminar volúmenes (datos)
.\docker-stop.ps1

# Detener pero mantener datos
.\docker-stop.ps1 -KeepData

# Eliminar todo incluidas imágenes
.\docker-stop.ps1 -RemoveImages
```

## 📋 Servicios Disponibles

### Microservicios
| Servicio | Puerto | URL | Descripción |
|----------|--------|-----|-------------|
| Gateway | 8088 | http://localhost:8088 | API Gateway principal |
| Solicitudes | 8081 | http://localhost:8081 | Gestión de solicitudes |
| Flota | 8084 | http://localhost:8084 | Gestión de vehículos |
| Operaciones | 8082 | http://localhost:8082 | Operaciones logísticas |
| Clientes | 9090 | http://localhost:9090 | Gestión de clientes |
| Maps Adapter | 8085 | http://localhost:8085 | Integración con mapas |

### Bases de Datos PostgreSQL
| Base de Datos | Puerto | Conexión |
|---------------|--------|----------|
| Solicitudes DB | 5432 | localhost:5432/solicitudes_db |
| Flota DB | 5433 | localhost:5433/flota_db |
| Operaciones DB | 5434 | localhost:5434/operaciones_db |
| Clientes DB | 5435 | localhost:5435/clientes_db |

**Credenciales:** `postgres / postgres`

## 🔧 Comandos Docker Compose

### Ver logs en tiempo real
```powershell
# Todos los servicios
docker-compose logs -f

# Un servicio específico
docker-compose logs -f gateway-service
docker-compose logs -f solicitudes-service
```

### Verificar estado de servicios
```powershell
docker-compose ps
```

### Reiniciar un servicio
```powershell
docker-compose restart gateway-service
```

### Reconstruir una imagen
```powershell
# Reconstruir un servicio
docker-compose build solicitudes-service

# Reconstruir sin cache
docker-compose build --no-cache solicitudes-service
```

### Ejecutar comandos en un contenedor
```powershell
# Bash en un contenedor
docker-compose exec solicitudes-service sh

# Ver logs de Spring Boot
docker-compose exec solicitudes-service cat /app/logs/app.log
```

## 🧪 Testing de Endpoints

### Health Checks
```powershell
# Gateway
curl http://localhost:8088/actuator/health

# Solicitudes
curl http://localhost:8081/actuator/health

# Flota
curl http://localhost:8084/actuator/health
```

### Endpoints Críticos Implementados

#### RF06 - Rutas Tentativas
```powershell
curl -X POST http://localhost:8081/api/v1/solicitudes/1/rutas/tentativas `
  -H "Content-Type: application/json" `
  -d '{
    "idCliente": 1,
    "origenLatitud": -31.4135,
    "origenLongitud": -64.1811,
    "destinoLatitud": -34.6037,
    "destinoLongitud": -58.3816
  }'
```

#### RF09 - Contenedores Pendientes
```powershell
# Todos los contenedores pendientes
curl http://localhost:9090/api/contenedores/pendientes

# Con filtro de ubicación
curl http://localhost:9090/api/contenedores/pendientes?ubicacion=DEPOSITO
curl http://localhost:9090/api/contenedores/pendientes?ubicacion=EN_TRANSITO
```

#### RF08 - Cerrar Solicitud (con cálculo de costo)
```powershell
curl -X POST http://localhost:8081/api/v1/solicitudes/1/cerrar
```

## 📊 Monitoreo

### Ver uso de recursos
```powershell
docker stats
```

### Inspeccionar red
```powershell
docker network inspect tpi-network
```

### Ver volúmenes de datos
```powershell
docker volume ls
```

## 🐛 Troubleshooting

### Servicio no inicia
```powershell
# Ver logs detallados
docker-compose logs servicio-nombre

# Verificar estado
docker-compose ps

# Reiniciar servicio
docker-compose restart servicio-nombre
```

### Base de datos no responde
```powershell
# Verificar health check
docker-compose ps postgres-solicitudes

# Ver logs de PostgreSQL
docker-compose logs postgres-solicitudes

# Conectar directamente
docker-compose exec postgres-solicitudes psql -U postgres -d solicitudes_db
```

### Puerto en uso
```powershell
# Ver qué está usando el puerto
netstat -ano | findstr :8088

# Detener el proceso
taskkill /PID <PID> /F
```

### Limpiar todo y empezar de cero
```powershell
# Detener y eliminar todo
.\docker-stop.ps1 -RemoveImages

# Limpiar sistema Docker
docker system prune -a --volumes

# Levantar nuevamente
.\docker-start.ps1
```

## 🏗️ Arquitectura

```
┌─────────────────────────────────────────────────┐
│                   Gateway (8088)                │
└────────┬────────────────────────────────────────┘
         │
    ┌────┴─────────────────────────────┐
    │                                  │
    ▼                                  ▼
┌─────────────┐  ┌──────────────┐  ┌──────────────┐
│ Solicitudes │  │    Flota     │  │  Operaciones │
│   (8081)    │  │   (8084)     │  │    (8082)    │
└──────┬──────┘  └──────┬───────┘  └──────┬───────┘
       │                │                  │
       ▼                ▼                  ▼
   ┌────────┐      ┌────────┐         ┌────────┐
   │ PG DB  │      │ PG DB  │         │ PG DB  │
   │ :5432  │      │ :5433  │         │ :5434  │
   └────────┘      └────────┘         └────────┘

┌──────────────┐  ┌──────────────┐
│   Clientes   │  │ Maps Adapter │
│   (9090)     │  │   (8085)     │
└──────┬───────┘  └──────────────┘
       │
       ▼
   ┌────────┐
   │ PG DB  │
   │ :5435  │
   └────────┘
```

## 📝 Notas

- Los datos se persisten en volúmenes Docker
- Los scripts de inicialización SQL se ejecutan automáticamente
- Health checks configurados para todos los servicios
- Timeouts de inicio: 40-60 segundos por servicio

## 🔐 Seguridad

**⚠️ IMPORTANTE:** Esta configuración es para desarrollo local. En producción:
- Cambiar todas las contraseñas
- Usar secrets de Docker
- Configurar TLS/SSL
- Implementar autenticación/autorización
- Usar variables de entorno externas
