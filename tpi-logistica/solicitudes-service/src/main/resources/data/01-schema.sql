
-- =========================================
-- CREACIÓN DE SECUENCIAS
-- =========================================
CREATE SEQUENCE IF NOT EXISTS tramo_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS ruta_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS solicitud_id_seq START WITH 1 INCREMENT BY 1;

-- =========================================
-- CREACIÓN DE TABLAS
-- =========================================

-- Tabla ESTADO
CREATE TABLE ESTADO (
    id_estado INT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

-- Tabla TIPO_TRAMO
CREATE TABLE TIPO_TRAMO (
    id_tipo_tramo INT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
);

-- Tabla TRAMO
CREATE TABLE TRAMO (
    id_tramo INT DEFAULT nextval('tramo_id_seq') PRIMARY KEY,
    origen VARCHAR(100) NOT NULL,
    destino VARCHAR(100) NOT NULL,
    id_tipo_tramo INT NOT NULL,
    id_estado INT NOT NULL,
    costo_real DECIMAL(10,2),
    fecha_hora_inicio TIMESTAMP,
    fecha_hora_fin TIMESTAMP,
    id_camion INT,
    id_ruta INT,
    CONSTRAINT fk_tramo_tipo_tramo FOREIGN KEY (id_tipo_tramo)
        REFERENCES TIPO_TRAMO(id_tipo_tramo),
    CONSTRAINT fk_tramo_estado FOREIGN KEY (id_estado)
        REFERENCES ESTADO(id_estado)
);

-- Tabla RUTA
CREATE TABLE RUTA (
    id_ruta INT DEFAULT nextval('ruta_id_seq') PRIMARY KEY,
    id_solicitud INT,
    cantTramos INT,
    cantDepositos INT
);

-- Tabla SOLICITUD
CREATE TABLE SOLICITUD (
    id_solicitud INT DEFAULT nextval('solicitud_id_seq') PRIMARY KEY,
    costo_estimado DECIMAL(10,2),
    tiempo_estimado DECIMAL(10,2),
    costo_final DECIMAL(10,2),
    tiempo_real DECIMAL(10,2),
    id_cliente INT,
    id_contenedor INT,
    id_estado INT NOT NULL,
    id_ruta INT,
    CONSTRAINT fk_solicitud_ruta FOREIGN KEY (id_ruta)
        REFERENCES RUTA(id_ruta),
    CONSTRAINT fk_solicitud_estado FOREIGN KEY (id_estado)
        REFERENCES ESTADO(id_estado)
);

-- Relación RUTA -> TRAMO (1:N)
ALTER TABLE TRAMO
    ADD CONSTRAINT fk_tramo_ruta FOREIGN KEY (id_ruta)
        REFERENCES RUTA(id_ruta);

-- Relación RUTA -> SOLICITUD (1:1 o 1:N)
ALTER TABLE RUTA
    ADD CONSTRAINT fk_ruta_solicitud FOREIGN KEY (id_solicitud)
        REFERENCES SOLICITUD(id_solicitud);
