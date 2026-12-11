CREATE DATABASE IF NOT EXISTS veterinaria_san_roque
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE veterinaria_san_roque;

CREATE TABLE IF NOT EXISTS tutores (
                                       rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
    );

CREATE TABLE IF NOT EXISTS atenciones (
                                          codigo VARCHAR(10) PRIMARY KEY,
    tipo_atencion VARCHAR(20) NOT NULL,
    nombre_mascota VARCHAR(60) NOT NULL,
    dias_hospitalizacion INT NOT NULL DEFAULT 0,
    tarifa_base INT NOT NULL,
    estado VARCHAR(25) NOT NULL,
    tutor_rut VARCHAR(12) NOT NULL,
    peso_kg DOUBLE NULL,
    tipo_consulta VARCHAR(30) NULL,
    duracion_minutos INT NULL,
    anestesia_general BOOLEAN NULL,
    tamano_mascota VARCHAR(20) NULL,
    servicio_extra VARCHAR(30) NULL,
    CONSTRAINT fk_atencion_tutor FOREIGN KEY (tutor_rut) REFERENCES tutores(rut)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
    );

INSERT IGNORE INTO tutores (rut, nombre_completo, telefono) VALUES
('15432876-2', 'Camila Rojas Muñoz', '987654321'),
('18901234-K', 'Matías Soto Paredes', '912345678');

INSERT IGNORE INTO atenciones (
    codigo, tipo_atencion, nombre_mascota, dias_hospitalizacion, tarifa_base, estado, tutor_rut,
    peso_kg, tipo_consulta, duracion_minutos, anestesia_general, tamano_mascota, servicio_extra
) VALUES
('CON-101', 'CONSULTA', 'Luna', 0, 25000, 'INGRESADO', '15432876-2', 14.5, 'General', NULL, NULL, NULL, NULL),
('CIR-201', 'CIRUGIA', 'Max', 2, 120000, 'EN_ATENCION', '18901234-K', NULL, NULL, 110, TRUE, NULL, NULL),
('PEL-301', 'PELUQUERIA', 'Toby', 0, 18000, 'INGRESADO', '15432876-2', NULL, NULL, NULL, NULL, 'Mediano', 'Baño Medicado');