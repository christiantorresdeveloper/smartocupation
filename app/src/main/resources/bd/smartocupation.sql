-- Base de datos de SmartOcupation. La aplicación ejecuta este script la primera vez
-- (si la tabla "alquiler" no existe). También se puede ejecutar a mano en MySQL Workbench.

CREATE TABLE IF NOT EXISTS cliente (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    dni                   VARCHAR(9)   NOT NULL UNIQUE,
    nombre                VARCHAR(60)  NOT NULL,
    apellidos             VARCHAR(100) NOT NULL,
    telefono              VARCHAR(15),
    email                 VARCHAR(100),
    direccion_facturacion VARCHAR(150) NOT NULL,
    ciudad_facturacion    VARCHAR(60)  NOT NULL,
    cp_facturacion        VARCHAR(5)   NOT NULL,
    iban                  VARCHAR(34)
);

CREATE TABLE IF NOT EXISTS vivienda (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    referencia     VARCHAR(12)   NOT NULL UNIQUE,
    direccion      VARCHAR(150)  NOT NULL,
    ciudad         VARCHAR(60)   NOT NULL,
    metros         INT           NOT NULL,
    habitaciones   INT           NOT NULL,
    banos          INT           NOT NULL,
    precio_mensual DECIMAL(8,2)  NOT NULL
);

CREATE TABLE IF NOT EXISTS alquiler (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    num_expediente    VARCHAR(15)  NOT NULL UNIQUE,
    cliente_id        INT          NOT NULL,
    vivienda_id       INT          NOT NULL,
    fecha_entrada     DATE         NOT NULL,
    meses_estimados   INT          NOT NULL,
    estado_cobro      VARCHAR(12)  NOT NULL,
    importe_pendiente DECIMAL(8,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_alquiler_cliente  FOREIGN KEY (cliente_id)  REFERENCES cliente (id),
    CONSTRAINT fk_alquiler_vivienda FOREIGN KEY (vivienda_id) REFERENCES vivienda (id),
    CONSTRAINT ck_estado_cobro CHECK (estado_cobro IN ('AL_CORRIENTE', 'PENDIENTE', 'IMPAGADO', 'FINALIZADO'))
);

INSERT INTO cliente (dni, nombre, apellidos, telefono, email, direccion_facturacion, ciudad_facturacion, cp_facturacion, iban) VALUES
('12345678Z', 'Lucía',     'Martín Gómez',     '611223344', 'lucia.martin@correo.es',   'C/ Feria 12, 3ºB',          'Sevilla', '41003', 'ES9121000418450200051332'),
('23456789D', 'Javier',    'Ruiz Fernández',   '622334455', 'jruiz@correo.es',          'Av. de la Constitución 5',  'Sevilla', '41004', 'ES7921000813610123456789'),
('34567890V', 'Carmen',    'López Romero',     '633445566', 'carmen.lopez@correo.es',   'C/ Larios 8, 1ºA',          'Málaga',  '29005', 'ES1000492352082414205416'),
('45678901G', 'Antonio',   'Sánchez Pérez',    '644556677', 'asanchez@correo.es',       'C/ Recogidas 22',           'Granada', '18005', 'ES6000491500051234567892'),
('56789012B', 'María',     'García Navarro',   '655667788', 'maria.garcia@correo.es',   'Plaza de las Tendillas 3',  'Córdoba', '14002', 'ES2114650100722030876293'),
('67890123B', 'David',     'Moreno Castillo',  '666778899', 'dmoreno@correo.es',        'C/ Ancha 41',               'Cádiz',   '11001', 'ES6621000418401234567891'),
('78901234X', 'Elena',     'Jiménez Ortega',   '677889900', 'elena.jimenez@correo.es',  'Av. Andalucía 77, 4ºC',     'Málaga',  '29002', 'ES8023100001180000012345'),
('89012345E', 'Pablo',     'Díaz Herrera',     '688990011', 'pdiaz@correo.es',          'C/ Asunción 50',            'Sevilla', '41011', NULL);

INSERT INTO vivienda (referencia, direccion, ciudad, metros, habitaciones, banos, precio_mensual) VALUES
('SO-SEV-001', 'C/ Betis 14, 2ºA',              'Sevilla', 85,  3, 1,  950.00),
('SO-SEV-002', 'C/ San Vicente 30, Bajo',       'Sevilla', 60,  2, 1,  780.00),
('SO-SEV-003', 'Av. de la Palmera 102, 5ºD',    'Sevilla', 120, 4, 2, 1350.00),
('SO-MAL-001', 'C/ Victoria 9, 1ºB',            'Málaga',  70,  2, 1,  900.00),
('SO-MAL-002', 'Paseo Marítimo Pedregalejo 21', 'Málaga',  95,  3, 2, 1500.00),
('SO-GRA-001', 'C/ Elvira 63, 3º',              'Granada', 55,  1, 1,  620.00),
('SO-COR-001', 'C/ Cruz Conde 17, 2ºA',         'Córdoba', 90,  3, 2,  720.00),
('SO-CAD-001', 'C/ Sagasta 88, 1º',             'Cádiz',   65,  2, 1,  850.00);

INSERT INTO alquiler (num_expediente, cliente_id, vivienda_id, fecha_entrada, meses_estimados, estado_cobro, importe_pendiente) VALUES
('EXP-2025-0001', 1, 1, '2025-01-15', 12, 'FINALIZADO',      0.00),
('EXP-2025-0002', 2, 4, '2025-02-01', 24, 'AL_CORRIENTE',    0.00),
('EXP-2025-0003', 3, 6, '2025-03-10',  6, 'FINALIZADO',      0.00),
('EXP-2025-0004', 4, 7, '2025-04-01', 12, 'IMPAGADO',     1440.00),
('EXP-2025-0005', 5, 2, '2025-05-20', 12, 'AL_CORRIENTE',    0.00),
('EXP-2025-0006', 6, 8, '2025-06-01', 18, 'PENDIENTE',     850.00),
('EXP-2025-0007', 7, 5, '2025-07-01',  3, 'FINALIZADO',      0.00),
('EXP-2025-0008', 8, 3, '2025-09-15', 24, 'AL_CORRIENTE',    0.00),
('EXP-2025-0009', 3, 6, '2025-11-01', 12, 'PENDIENTE',     620.00),
('EXP-2026-0001', 1, 1, '2026-01-20', 12, 'AL_CORRIENTE',    0.00),
('EXP-2026-0002', 7, 5, '2026-02-01', 12, 'IMPAGADO',     3000.00),
('EXP-2026-0003', 2, 4, '2026-03-01',  6, 'AL_CORRIENTE',    0.00),
('EXP-2026-0004', 4, 7, '2026-04-15', 12, 'PENDIENTE',     720.00),
('EXP-2026-0005', 5, 2, '2026-06-01', 12, 'AL_CORRIENTE',    0.00),
('EXP-2026-0006', 6, 8, '2026-07-01',  9, 'AL_CORRIENTE',    0.00),
('EXP-2026-0007', 8, 3, '2026-09-01', 12, 'PENDIENTE',    1350.00),
('EXP-2026-0008', 3, 6, '2026-10-15',  6, 'AL_CORRIENTE',    0.00),
('EXP-2026-0009', 1, 5, '2026-11-01', 12, 'AL_CORRIENTE',    0.00),
('EXP-2026-0010', 7, 4, '2026-12-01', 12, 'PENDIENTE',     900.00);
