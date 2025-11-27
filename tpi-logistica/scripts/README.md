# 📁 Scripts de Base de Datos

## 🗄️ Crear Bases de Datos PostgreSQL

### Opción 1: Usando pgAdmin (Recomendado)

1. Abrir **pgAdmin**
2. Conectarse al servidor PostgreSQL (localhost)
3. Click derecho en **"Databases"** → **"Query Tool"**
4. Abrir el archivo `create-databases.sql`
5. Ejecutar todo el script (▶️ Execute)
6. Verificar que aparecen 3 nuevas bases de datos en el árbol

### Opción 2: Usando psql (Línea de comandos)

```bash
# Conectarse como postgres
psql -U postgres

# Ejecutar el script
\i C:/Users/maxim/OneDrive/Documentos/TPI_Backend_G87/tpi-logistica/scripts/create-databases.sql

# Salir
\q
```

### Opción 3: Usando PowerShell

```powershell
# Asumiendo que PostgreSQL está en el PATH
$env:PGPASSWORD = "postgres"
psql -U postgres -f "C:\Users\maxim\OneDrive\Documentos\TPI_Backend_G87\tpi-logistica\scripts\create-databases.sql"
```

---

## 📋 Bases de Datos Creadas

| Base de Datos | Servicio | Puerto | Tablas Principales |
|---------------|----------|--------|-------------------|
| `solicitudes_service_db` | solicitudes-service | 8081 | SOLICITUD, RUTA, TRAMO, ESTADO, TIPO_TRAMO |
| `operaciones_db` | operaciones-service | 8082 | ciudad, deposito |
| `flota_db` | flota-service | 8084 | camion, tarifa, estado_camion |

---

## 🔐 Credenciales Estándar

**Usuario:** `postgres`  
**Password:** `postgres`  
**Host:** `localhost`  
**Puerto:** `5432`

---

## ✅ Verificación

Después de crear las bases de datos, verificar con:

```sql
-- En pgAdmin o psql
SELECT datname FROM pg_database 
WHERE datname IN ('solicitudes_service_db', 'operaciones_db', 'flota_db');
```

Deberías ver:
```
       datname        
----------------------
 flota_db
 operaciones_db
 solicitudes_service_db
(3 rows)
```

---

## 📝 Notas Importantes

- Las **tablas se crean automáticamente** al iniciar cada servicio
- Hibernate usa `ddl-auto=update` (actualiza esquema sin borrar datos)
- Los servicios `operaciones-service` y `solicitudes-service` tienen scripts SQL de datos iniciales
- El `flota-service` necesitará datos de prueba manuales o scripts adicionales

---

## 🔄 Reiniciar desde cero

Si necesitas borrar todo y empezar de nuevo:

```sql
DROP DATABASE IF EXISTS solicitudes_service_db;
DROP DATABASE IF EXISTS operaciones_db;
DROP DATABASE IF EXISTS flota_db;
```

Luego ejecutar nuevamente `create-databases.sql`.
