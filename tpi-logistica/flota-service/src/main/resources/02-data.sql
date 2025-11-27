-- ===========================================================================
-- DATOS DE PRUEBA - FLOTA SERVICE
-- ===========================================================================

-- 1. ESTADOS DE CAMIÓN
-- (Forzamos IDs 1, 2, 3 para usarlos luego en las FK)
INSERT INTO estado_camion (id_estado, nombre) VALUES (1, 'DISPONIBLE') ON CONFLICT (id_estado) DO NOTHING;
INSERT INTO estado_camion (id_estado, nombre) VALUES (2, 'ASIGNADO')   ON CONFLICT (id_estado) DO NOTHING;
INSERT INTO estado_camion (id_estado, nombre) VALUES (3, 'MANTENIMIENTO') ON CONFLICT (id_estado) DO NOTHING;
INSERT INTO estado_camion (id_estado, nombre) VALUES (4, 'EN_VIAJE')   ON CONFLICT (id_estado) DO NOTHING;

-- 2. TARIFAS
INSERT INTO tarifa (id_tarifa, descripcion, valor) VALUES (1, 'Tarifa Base', 120.00) ON CONFLICT (id_tarifa) DO NOTHING;
INSERT INTO tarifa (id_tarifa, descripcion, valor) VALUES (2, 'Tarifa Premium', 250.00) ON CONFLICT (id_tarifa) DO NOTHING;
INSERT INTO tarifa (id_tarifa, descripcion, valor) VALUES (3, 'Tarifa Larga Distancia', 180.50) ON CONFLICT (id_tarifa) DO NOTHING;

-- CAMIONES

-- 1. La "Bestia": Camión grande para cargas pesadas
INSERT INTO camion (id_camion, nombre_transportista, patente, modelo, telefono, capacidad_peso, capacidad_volumen, disponibilidad, costo, id_tarifa, id_estado)
VALUES (1, 'Transportes El Gigante', 'AA123BB', 'Scania R540', '351-111-2222', 45000.00, 90.00, true, 180.00, 2, 1)
ON CONFLICT (id_camion) DO NOTHING;

-- 2. El "Urbano": Camión mediano (para probar que NO acepte cargas grandes)
INSERT INTO camion (id_camion, nombre_transportista, patente, modelo, telefono, capacidad_peso, capacidad_volumen, disponibilidad, costo, id_tarifa, id_estado)
VALUES (2, 'Logística Rápida', 'CC987DD', 'Mercedes Atego', '351-333-4444', 8000.00, 35.00, true, 110.00, 1, 1)
ON CONFLICT (id_camion) DO NOTHING;

-- 3. El "Roto": Camión en mantenimiento (para probar validación de estado)
INSERT INTO camion (id_camion, nombre_transportista, patente, modelo, telefono, capacidad_peso, capacidad_volumen, disponibilidad, costo, id_tarifa, id_estado)
VALUES (3, 'Fletes Mario', 'ZZ555XX', 'Iveco Daily', '351-555-6666', 5000.00, 20.00, false, 90.00, 1, 3)
ON CONFLICT (id_camion) DO NOTHING;

-- ===========================================================================
-- RESETEO DE SECUENCIAS (CRÍTICO PARA POSTGRESQL)
-- Evita error "Duplicate Key" al insertar nuevos registros desde la API
-- ===========================================================================
SELECT setval(pg_get_serial_sequence('estado_camion', 'id_estado'), coalesce(max(id_estado),0) + 1, false) FROM estado_camion;
SELECT setval(pg_get_serial_sequence('tarifa', 'id_tarifa'), coalesce(max(id_tarifa),0) + 1, false) FROM tarifa;
SELECT setval(pg_get_serial_sequence('camion', 'id_camion'), coalesce(max(id_camion),0) + 1, false) FROM camion;