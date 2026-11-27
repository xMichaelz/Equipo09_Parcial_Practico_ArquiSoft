-- Esquema relacional: Cliente, Servicio, Ticket
-- Compatible con MySQL 8.x

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS tickets_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tickets_db;

CREATE TABLE IF NOT EXISTS cliente (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    documento       VARCHAR(20)  NOT NULL UNIQUE,
    tipo_documento  VARCHAR(10)  NOT NULL,
    nombre          VARCHAR(120) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    telefono        VARCHAR(30),
    direccion       VARCHAR(255),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS servicio (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo          VARCHAR(30)  NOT NULL UNIQUE,
    nombre          VARCHAR(120) NOT NULL,
    tipo            VARCHAR(30)  NOT NULL COMMENT 'INTERNET, TELEVISION, PAQUETE, TELEFONIA',
    descripcion     VARCHAR(500),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ticket (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero              VARCHAR(30)  NOT NULL UNIQUE,
    tipo                VARCHAR(20)  NOT NULL COMMENT 'INCIDENCIA, PQRS',
    estado              VARCHAR(30)  NOT NULL COMMENT 'ABIERTO, EN_PROCESO, RESUELTO, CERRADO, RECHAZADO',
    prioridad           VARCHAR(20)  NOT NULL DEFAULT 'MEDIA',
    asunto              VARCHAR(200) NOT NULL,
    descripcion         TEXT         NOT NULL,
    categoria_pqrs      VARCHAR(30)  NULL COMMENT 'PETICION, QUEJA, RECLAMO, SUGERENCIA (solo PQRS)',
    canal               VARCHAR(30)  NOT NULL DEFAULT 'WEB',
    cliente_id          BIGINT       NOT NULL,
    servicio_id         BIGINT       NOT NULL,
    creado_en           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ticket_cliente  FOREIGN KEY (cliente_id)  REFERENCES cliente(id),
    CONSTRAINT fk_ticket_servicio FOREIGN KEY (servicio_id) REFERENCES servicio(id),
    INDEX idx_ticket_estado (estado),
    INDEX idx_ticket_tipo (tipo),
    INDEX idx_ticket_cliente (cliente_id)
) ENGINE=InnoDB;
