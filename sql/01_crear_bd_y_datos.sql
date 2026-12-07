-- VerdeUrbano | DSY1102 EFT Caso 03 | MySQL / MariaDB | solo datos ficticios
-- Se puede ejecutar varias veces sin borrar la información existente.
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS verdeurbano_eft CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE verdeurbano_eft;

CREATE TABLE IF NOT EXISTS tipo_orden (
                                          id INT PRIMARY KEY,
                                          nombre VARCHAR(45) NOT NULL UNIQUE
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS solicitante (
                                           id INT AUTO_INCREMENT PRIMARY KEY,
                                           codigo VARCHAR(8) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    CONSTRAINT ck_sol_codigo CHECK (codigo REGEXP '^ENT-[0-9]{4}$')
    ) ENGINE=InnoDB;

-- Poda y Riego en una sola tabla; los campos que no aplican quedan en NULL (igual que "equipo" en AulaEquip).
CREATE TABLE IF NOT EXISTS orden_jardineria (
                                                id INT AUTO_INCREMENT PRIMARY KEY,
                                                codigo VARCHAR(8) NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_visitas INT NOT NULL,
    tipo_id INT NOT NULL,
    estado VARCHAR(12) NOT NULL DEFAULT 'Pendiente',
    solicitante_id INT NOT NULL,
    plantas INT NULL,
    altura VARCHAR(5) NULL,
    sistema VARCHAR(10) NULL,
    sector VARCHAR(10) NULL,
    CONSTRAINT fk_orden_tipo FOREIGN KEY (tipo_id) REFERENCES tipo_orden(id),
    CONSTRAINT fk_orden_solicitante FOREIGN KEY (solicitante_id) REFERENCES solicitante(id),
    CONSTRAINT ck_orden_codigo CHECK (codigo REGEXP '^JAR-[0-9]{4}$'),
    CONSTRAINT ck_orden_visitas CHECK (cantidad_visitas BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('Pendiente','En proceso','Finalizada')),
    CONSTRAINT ck_orden_subtipo CHECK (
    (tipo_id = 1 AND plantas BETWEEN 1 AND 500 AND altura IN ('baja','alta') AND sistema IS NULL AND sector IS NULL)
    OR
(tipo_id = 2 AND plantas IS NULL AND altura IS NULL AND sistema IN ('goteo','aspersion') AND sector IN ('interior','exterior'))
    )
    ) ENGINE=InnoDB;

INSERT INTO tipo_orden (id, nombre) VALUES (1, 'Poda'), (2, 'Riego')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO solicitante (id, codigo, nombre, correo) VALUES
                                                         (1, 'ENT-0001', 'Ana Rojas Ficticia',    'ana.rojas@correo-ficticio.cl'),
                                                         (2, 'ENT-0002', 'Condominio Los Aromos', 'admin@losaromos-ficticio.cl'),
                                                         (3, 'ENT-0003', 'Pedro Soto Ficticio',   'pedro.soto@correo-ficticio.cl')
    ON DUPLICATE KEY UPDATE codigo = VALUES(codigo);

-- JAR-0001 ($3.000) y JAR-0002 ($12.000) son los ejemplos de la guía. JAR-0004 está Finalizada (prueba de R1).
INSERT INTO orden_jardineria
(id, codigo, descripcion, cantidad_visitas, tipo_id, estado, solicitante_id, plantas, altura, sistema, sector)
VALUES
    (1, 'JAR-0001', 'Poda de arbustos del antejardín',     2, 1, 'Pendiente',  1, 10,   'alta', NULL,        NULL),
    (2, 'JAR-0002', 'Riego del jardín trasero',            3, 2, 'En proceso', 2, NULL, NULL,   'aspersion', 'exterior'),
    (3, 'JAR-0003', 'Poda baja de setos del condominio',   4, 1, 'Pendiente',  2, 200,  'baja', NULL,        NULL),
    (4, 'JAR-0004', 'Riego por goteo de terraza interior', 5, 2, 'Finalizada', 3, NULL, NULL,   'goteo',     'interior'),
    (5, 'JAR-0005', 'Riego por goteo de huerta exterior',  2, 2, 'Pendiente',  1, NULL, NULL,   'goteo',     'exterior')
    ON DUPLICATE KEY UPDATE codigo = VALUES(codigo);

SELECT * FROM solicitante;
SELECT * FROM orden_jardineria;
