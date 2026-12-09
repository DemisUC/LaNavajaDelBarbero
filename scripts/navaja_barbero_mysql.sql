CREATE DATABASE IF NOT EXISTS navaja_barbero
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE navaja_barbero;

-- 1. Tabla Cliente (C4)
CREATE TABLE cliente (
                         rut VARCHAR(12) NOT NULL,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono VARCHAR(9) NOT NULL,
                         correo VARCHAR(100) NOT NULL,
                         PRIMARY KEY (rut)
);

-- 2. Tabla Padre Reserva (C1, C5, C6)
CREATE TABLE reserva (
                         codigo VARCHAR(20) NOT NULL,
                         fecha_reserva DATE NOT NULL,
                         hora_inicio TIME NOT NULL,
                         estado ENUM('Pendiente', 'Confirmada', 'En curso', 'Finalizada') NOT NULL DEFAULT 'Pendiente',
                         tipo_servicio ENUM('CORTE', 'BARBA', 'FACIAL') NOT NULL,
                         rut_cliente VARCHAR(12) NOT NULL,
                         PRIMARY KEY (codigo),
                         CONSTRAINT fk_reserva_cliente FOREIGN KEY (rut_cliente)
                             REFERENCES cliente(rut)
                             ON UPDATE CASCADE
                             ON DELETE RESTRICT
);

-- 3. Tabla Hija: Corte de Cabello (C1, C3)
CREATE TABLE corte_cabello (
                               codigo_reserva VARCHAR(20) NOT NULL,
                               estilo ENUM('clásico', 'degradado', 'rapado') NOT NULL,
                               duracion_minutos INT NOT NULL,
                               asesoria_solicitada VARCHAR(255) DEFAULT 'Sin asesoría',
                               PRIMARY KEY (codigo_reserva),
                               CONSTRAINT fk_corte_reserva FOREIGN KEY (codigo_reserva)
                                   REFERENCES reserva(codigo)
                                   ON DELETE CASCADE
);

-- 4. Tabla Hija: Arreglo de Barba (C1, C3)
CREATE TABLE arreglo_barba (
                               codigo_reserva VARCHAR(20) NOT NULL,
                               barbero VARCHAR(40) NOT NULL,
                               duracion_minutos INT NOT NULL,
                               asesoria_solicitada VARCHAR(255) DEFAULT 'Sin asesoría',
                               PRIMARY KEY (codigo_reserva),
                               CONSTRAINT fk_barba_reserva FOREIGN KEY (codigo_reserva)
                                   REFERENCES reserva(codigo)
                                   ON DELETE CASCADE
);

-- 5. Tabla Hija: Cuidado Facial (C1, C3)
CREATE TABLE cuidado_facial (
                                codigo_reserva VARCHAR(20) NOT NULL,
                                tipo_facial ENUM('afeitado clásico', 'limpieza facial', 'mascarilla') NOT NULL,
                                incluye_masaje TINYINT(1) NOT NULL DEFAULT 0,
                                productos_registrados VARCHAR(255) DEFAULT 'Sin productos',
                                PRIMARY KEY (codigo_reserva),
                                CONSTRAINT fk_facial_reserva FOREIGN KEY (codigo_reserva)
                                    REFERENCES reserva(codigo)
                                    ON DELETE CASCADE
);

-- Datos iniciales de prueba
INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES
                                                                 ('12345678-9', 'Carlos Mendoza', '987654321', 'carlos.mendoza@correo.cl'),
                                                                 ('98765432-1', 'Matías Rojas', '912345678', 'matias.rojas@correo.cl');

INSERT INTO reserva (codigo, fecha_reserva, hora_inicio, estado, tipo_servicio, rut_cliente) VALUES
                                                                                                 ('NB-20261207-001', '2026-12-10', '10:30:00', 'Pendiente', 'CORTE', '12345678-9'),
                                                                                                 ('NB-20261207-002', '2026-12-10', '11:30:00', 'Confirmada', 'BARBA', '98765432-1'),
                                                                                                 ('NB-20261207-003', '2026-12-11', '15:00:00', 'Pendiente', 'FACIAL', '12345678-9');

INSERT INTO corte_cabello (codigo_reserva, estilo, duracion_minutos, asesoria_solicitada) VALUES
    ('NB-20261207-001', 'degradado', 60, 'Corte degradado medio con tijera arriba');

INSERT INTO arreglo_barba (codigo_reserva, barbero, duracion_minutos, asesoria_solicitada) VALUES
    ('NB-20261207-002', 'Don Pedro', 45, 'Perfilado con navaja y aceite hidratante');

INSERT INTO cuidado_facial (codigo_reserva, tipo_facial, incluye_masaje, productos_registrados) VALUES
    ('NB-20261207-003', 'limpieza facial', 1, 'Exfoliante carbón activo, tónico facial');