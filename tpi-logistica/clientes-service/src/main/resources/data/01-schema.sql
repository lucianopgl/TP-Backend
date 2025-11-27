-- #####################################################################
-- # DDL para el servicio "Clientes-service"
-- # Base de datos PostgreSQL
-- #####################################################################

-- ---
-- Tabla ESTADO
-- Catálogo de estados posibles para contenedores
-- Multiplicidad: 1:N (1 ESTADO -> muchos CONTENEDORES)
-- ---
CREATE TABLE IF NOT EXISTS estado (
    id_estado SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

-- ---
-- Tabla CLIENTES
-- Almacena la información de los clientes registrados
-- Atributos: DNI(PK), nombre, telefono, id_contenedor(FK), id_solicitud(FK)
-- ---
CREATE TABLE IF NOT EXISTS clientes (
    dni VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    id_contenedor INTEGER UNIQUE,
    id_solicitud INTEGER UNIQUE
);

-- ---
-- Tabla CONTENEDORES
-- Almacena la información de los contenedores registrados
-- Atributos: id_contenedor(PK), dni(FK), peso, volumen, id_estado(FK)
-- Multiplicidad: 1 CLIENTE : N CONTENEDORES
-- Multiplicidad: 1 ESTADO : N CONTENEDORES
-- ---
CREATE TABLE IF NOT EXISTS contenedores (
    id_contenedor SERIAL PRIMARY KEY,
    dni VARCHAR(50) NOT NULL REFERENCES clientes(dni) ON DELETE CASCADE,
    peso DOUBLE PRECISION NOT NULL,
    volumen DOUBLE PRECISION NOT NULL,
    id_estado INTEGER NOT NULL REFERENCES estado(id_estado) ON DELETE RESTRICT
);

-- ---
-- Índices para mejorar rendimiento de consultas
-- ---
CREATE INDEX IF NOT EXISTS idx_clientes_dni ON clientes(dni);
CREATE INDEX IF NOT EXISTS idx_contenedores_dni ON contenedores(dni);
CREATE INDEX IF NOT EXISTS idx_contenedores_id_estado ON contenedores(id_estado);
CREATE INDEX IF NOT EXISTS idx_estado_nombre ON estado(nombre);