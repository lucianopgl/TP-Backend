-- Insertar estados
INSERT INTO ESTADO (id_estado, nombre) VALUES (1, 'BORRADOR');
INSERT INTO ESTADO (id_estado, nombre) VALUES (2, 'PROGRAMADA');
INSERT INTO ESTADO (id_estado, nombre) VALUES (3, 'EN_TRANSITO');
INSERT INTO ESTADO (id_estado, nombre) VALUES (4, 'ENTREGADA');
INSERT INTO ESTADO (id_estado, nombre) VALUES (5, 'CANCELADA');

-- Insertar tipos de tramo
INSERT INTO TIPO_TRAMO (id_tipo_tramo, nombre) VALUES (1, 'VIAJE');
INSERT INTO TIPO_TRAMO (id_tipo_tramo, nombre) VALUES (2, 'DEPOSITO');