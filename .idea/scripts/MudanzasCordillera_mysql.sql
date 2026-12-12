DROP DATABASE IF EXISTS MudanzasCordillera;
CREATE DATABASE MudanzasCordillera CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE MudanzasCordillera;

CREATE TABLE tipo_servicio (
    id_tipo                    INT                  PRIMARY KEY,
    descripcion                VARCHAR(30)          NOT NULL UNIQUE
);

CREATE TABLE cliente(
    rut                         VARCHAR(12)         PRIMARY KEY
    nombre_completo             VARCHAR(80)         NOT NULL,
    numero_telefonico           VARCHAR(9)          NOT NULL
);

CREATE TABLE Servicio(
    id_servicio                 VARCHAR(10)         PRIMARY KEY,
    rut_cliente                 VARCHAR(12)         NOT NULL,
    id_tipo                     INT                 NOT NULL,
    fecha                       DATE                NOT NULL,
    distancia_km                INT                 NOT NULL CHECK (distancia_km BETWEEN 1 and 800),
    comuna_origen               VARCHAR(30)         NOT NULL,
    comuna_destino              VARCHAR(30)         NOT NULL,
    ambientes                   INT                 NULL CHECK (ambientes BETWEEN 1 AND 6),
    peso_kg                     INT                 NULL CHECK (peso_kg BETWEEN 1 AND 1500),
    cantidad_ayudantes          INT                 NULL CHECK (cantidad_ayudantes BETWEEN 0 AND 3),
    tipo_objeto                 VARCHAR(20)         NULL CHECK (tipo_objeto IN ('Piano', 'Caja fuerte', 'Obra de arte')),
    pisos_escalera              INT                 NULL CHECK (pisos_escalera BETWEEN 0 AND 10),
    costo_total                 INT                 NOT NULL,
    monto_asegurado             INT                 NOT NULL DEFAULT 0,
    embalaje                    BOOLEAN             NULL,
    estado                      VARCHAR(20)         NOT NULL DEFAULT 'Agendado'
                     CHECK ( estado IN ('Agendado', 'En ruta', 'Entregado', 'Cerrado')),
    CONSTRAINT fk_servicio_cliente FOREIGN  KEY (rut_cliente)REFERENCES cliente(rut),
    CONSTRAINT fk_servicio_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_servicio(id_tipo)

);

INSERT INTO tipo_servicio (id_tipo, descripcion) VALUES(1, 'Mudanza');
INSERT INTO tipo_servicio (id_tipo, descripcion) VALUES(2, 'Objeto especial');
INSERT INTO tipo_servicio (id_tipo, descripcion) VALUES(3, 'Flete');