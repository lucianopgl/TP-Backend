-- Script de inicialización para PostgreSQL
-- Crear base de datos clientes_db

CREATE DATABASE clientes_db
    WITH 
    ENCODING = 'UTF8'
    LOCALE = 'en_US.UTF-8'
    TEMPLATE = template0;

-- Conectar a la base de datos
\c clientes_db

-- Crear tabla ESTADO (catálogo)
CREATE TABLE estado (
    id_estado SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

-- Crear tabla CLIENTE
CREATE TABLE clientes (
    dni VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    telefono VARCHAR(255) NOT NULL,
    id_contenedor INTEGER UNIQUE,
    id_solicitud INTEGER UNIQUE
);

-- Crear tabla CONTENEDOR
CREATE TABLE contenedores (
    id_contenedor SERIAL PRIMARY KEY,
    dni VARCHAR(50) NOT NULL,
    peso DOUBLE PRECISION NOT NULL,
    volumen DOUBLE PRECISION NOT NULL,
    id_estado INTEGER NOT NULL,
    FOREIGN KEY (dni) REFERENCES clientes(dni) ON DELETE CASCADE,
    FOREIGN KEY (id_estado) REFERENCES estado(id_estado) ON DELETE RESTRICT
);

-- Crear índices
CREATE INDEX idx_clientes_dni ON clientes(dni);
CREATE INDEX idx_contenedores_dni ON contenedores(dni);
CREATE INDEX idx_contenedores_id_estado ON contenedores(id_estado);
CREATE INDEX idx_estado_nombre ON estado(nombre);

-- Insertar datos iniciales en la tabla ESTADO
INSERT INTO estado (nombre) VALUES ('RETIRADO');
INSERT INTO estado (nombre) VALUES ('EN_VIAJE');
INSERT INTO estado (nombre) VALUES ('ENTREGADO');
INSERT INTO estado (nombre) VALUES ('EN_DEPOSITO');

COMMIT;
