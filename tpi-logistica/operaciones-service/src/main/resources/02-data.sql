-- =====================================================
-- Script de datos iniciales - TPI Backend 2025
-- Microservicio: operaciones-service
-- =====================================================

-- 1. INSERTAR CIUDADES (Forzando IDs para asegurar referencias)
INSERT INTO ciudad (id, nombre) VALUES (1, 'Córdoba')
ON CONFLICT (id) DO NOTHING;

INSERT INTO ciudad (id, nombre) VALUES (2, 'Rosario')
ON CONFLICT (id) DO NOTHING;

-- IMPORTANTE: Ajustar la secuencia automática de IDs de ciudad
-- Esto evita el error "Duplicate Key" cuando crees una ciudad nueva desde la App
SELECT setval(pg_get_serial_sequence('ciudad', 'id'), coalesce(max(id),0) + 1, false) FROM ciudad;


-- 2. INSERTAR DEPÓSITOS
INSERT INTO deposito (id, nombre, direccion, latitud, longitud, id_ciudad) 
VALUES (1, 'Depósito Central', 'Ruta 9 km 22', -31.4, -64.1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO deposito (id, nombre, direccion, latitud, longitud, id_ciudad) 
VALUES (2, 'Depósito Norte', 'Av. Sabattini 5000', -31.39, -64.17, 2)
ON CONFLICT (id) DO NOTHING;

-- Ajustar la secuencia automática de IDs de deposito
SELECT setval(pg_get_serial_sequence('deposito', 'id'), coalesce(max(id),0) + 1, false) FROM deposito;