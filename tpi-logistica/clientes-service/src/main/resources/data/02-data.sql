-- #####################################################################
-- # DML para el servicio "Clientes-service"
-- # Datos iniciales
-- #####################################################################

-- Insertar estados iniciales (catálogo)
-- Estados para contenedores
INSERT INTO estado (id_estado, nombre)
VALUES
    (1,'RETIRADO'),
    (2,'EN_VIAJE'),
    (3,'ENTREGADO'),
    (4,'EN_DEPOSITO');
-- ON CONFLICT DO NOTHING;

-- Insertar clientes de prueba
-- Atributos: DNI(PK), nombre, telefono, id_contenedor(FK), id_solicitud(FK)
INSERT INTO clientes (dni, nombre, telefono, id_contenedor, id_solicitud)
VALUES
    ('12345678', 'Juan Pérez', '1234567890', NULL, NULL),
    ('87654321', 'María García', '0987654321', NULL, NULL),
    ('11223344', 'Carlos López', '5555666777', NULL, NULL);
-- ON CONFLICT (dni) DO NOTHING;

-- Insertar contenedores de prueba
-- Atributos: id_contenedor(PK), dni(FK), peso, volumen, id_estado(FK)
INSERT INTO contenedores (dni, peso, volumen, id_estado)
VALUES
    ('12345678', 18000.0, 33.2, (SELECT id_estado FROM estado WHERE nombre = 'RETIRADO')),
    ('12345678', 22000.0, 67.7, (SELECT id_estado FROM estado WHERE nombre = 'EN_VIAJE')),
    ('87654321', 20000.0, 33.2, (SELECT id_estado FROM estado WHERE nombre = 'ENTREGADO')),
    ('11223344', 22000.0, 67.7, (SELECT id_estado FROM estado WHERE nombre = 'EN_DEPOSITO'));
--ON CONFLICT DO NOTHING;
