-- =====================================================
-- Script de creación de bases de datos PostgreSQL
-- TPI Logística - Backend de Aplicaciones 2025
-- =====================================================

-- IMPORTANTE: Ejecutar este script conectado como superusuario 'postgres'
-- En pgAdmin: Conectar a PostgreSQL 14 (o tu versión) → Query Tool → Ejecutar

-- =====================================================
-- 1. SOLICITUDES SERVICE DATABASE
-- =====================================================
DROP DATABASE IF EXISTS solicitudes_service_db;

CREATE DATABASE solicitudes_service_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Spanish_Spain.1252'
    LC_CTYPE = 'Spanish_Spain.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE solicitudes_service_db IS 'Base de datos para gestión de solicitudes de transporte, rutas y tramos';

-- =====================================================
-- 2. OPERACIONES SERVICE DATABASE
-- =====================================================
DROP DATABASE IF EXISTS operaciones_db;

CREATE DATABASE operaciones_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Spanish_Spain.1252'
    LC_CTYPE = 'Spanish_Spain.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE operaciones_db IS 'Base de datos para gestión de ciudades, depósitos y coordenadas geográficas';

-- =====================================================
-- 3. FLOTA SERVICE DATABASE
-- =====================================================
DROP DATABASE IF EXISTS flota_db;

CREATE DATABASE flota_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Spanish_Spain.1252'
    LC_CTYPE = 'Spanish_Spain.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE flota_db IS 'Base de datos para gestión de camiones, transportistas y tarifas';

-- =====================================================
-- 4. CLIENTES SERVICE DATABASE
-- =====================================================
DROP DATABASE IF EXISTS clientes_db;

CREATE DATABASE clientes_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Spanish_Argentina.1252'
    LC_CTYPE = 'Spanish_Argentina.1252'
    TABLESPACE = pg_default
    TEMPLATE template0
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE clientes_db IS 'Base de datos para gestión de clientes y contenedores';

-- =====================================================
-- VERIFICACIÓN
-- =====================================================
-- Listar las bases de datos creadas
SELECT 
    datname AS "Base de Datos",
    pg_encoding_to_char(encoding) AS "Encoding",
    datcollate AS "Collate",
    pg_size_pretty(pg_database_size(datname)) AS "Tamaño"
FROM pg_database
WHERE datname IN ('solicitudes_service_db', 'operaciones_db', 'flota_db', 'clientes_db')
ORDER BY datname;

-- =====================================================
-- INSTRUCCIONES DE USO
-- =====================================================
-- 1. Abrir pgAdmin o psql
-- 2. Conectarse como usuario 'postgres'
-- 3. Ejecutar este script completo
-- 4. Verificar que las 4 bases de datos aparecen en el panel izquierdo
-- 5. Las tablas se crearán automáticamente al iniciar cada servicio
--    (gracias a spring.jpa.hibernate.ddl-auto=update)
-- =====================================================
