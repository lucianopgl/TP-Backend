-- =====================================================
-- Script DDL - TPI Backend 2025
-- Microservicio: operaciones-service
-- Base de datos: PostgreSQL
-- =====================================================

-- Eliminar tablas existentes (en orden inverso por dependencias)
DROP TABLE IF EXISTS deposito CASCADE;
DROP TABLE IF EXISTS ciudad CASCADE;

-- =====================================================
-- Tabla: ciudad
-- Descripción: Almacena las ciudades donde se ubican los depósitos
-- =====================================================
CREATE TABLE ciudad (
    id_ciudad SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

-- =====================================================
-- Tabla: deposito
-- Descripción: Almacena la información de los depósitos logísticos
-- Incluye ubicación geográfica (latitud/longitud) y relación con ciudad
-- =====================================================
CREATE TABLE deposito (
    id_deposito SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    latitud DECIMAL(10, 7) NOT NULL,
    longitud DECIMAL(10, 7) NOT NULL,
    id_ciudad INTEGER NOT NULL,
    
    -- Clave foránea hacia ciudad con eliminación en cascada
    CONSTRAINT fk_deposito_ciudad 
        FOREIGN KEY (id_ciudad) 
        REFERENCES ciudad(id_ciudad) 
        ON DELETE CASCADE
);

-- =====================================================
-- Índices adicionales para optimizar consultas
-- =====================================================
CREATE INDEX idx_deposito_ciudad ON deposito(id_ciudad);
CREATE INDEX idx_ciudad_nombre ON ciudad(nombre);
