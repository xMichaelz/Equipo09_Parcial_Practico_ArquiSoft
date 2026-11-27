-- Datos de ejemplo para demostrar el GET de estado de tickets
SET NAMES utf8mb4;
USE tickets_db;

INSERT INTO cliente (id, documento, tipo_documento, nombre, email, telefono, direccion, activo)
VALUES
    (1, '1001234567', 'CC', 'Ana María Rojas', 'ana.rojas@email.com', '3001112233', 'Calle 10 #20-30, Bogotá', TRUE),
    (2, '1007654321', 'CC', 'Carlos Pérez Gómez', 'carlos.perez@email.com', '3109876543', 'Carrera 15 #45-12, Medellín', TRUE),
    (3, '900123456', 'NIT', 'Empresa Demo SAS', 'soporte@empresademo.com', '6015556677', 'Av. El Dorado #68-90, Bogotá', TRUE),
    (4, '1019998877', 'CC', 'Cliente Retirado', 'retirado@email.com', '3200000000', 'Calle 1 #1-1, Cali', FALSE)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO servicio (id, codigo, nombre, tipo, descripcion, activo)
VALUES
    (1, 'INT-100', 'Internet Fibra 300 Mbps', 'INTERNET', 'Plan residencial de internet por fibra óptica', TRUE),
    (2, 'TV-200', 'Televisión HD Plus', 'TELEVISION', 'Paquete de canales HD residencial', TRUE),
    (3, 'PQ-300', 'Paquete Triple Play', 'PAQUETE', 'Internet + TV + Telefonía', TRUE),
    (4, 'TEL-400', 'Telefonía Fija Ilimitada', 'TELEFONIA', 'Llamadas locales ilimitadas', TRUE)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO ticket (id, numero, tipo, estado, prioridad, asunto, descripcion, categoria_pqrs, canal, cliente_id, servicio_id)
VALUES
    (1, 'INC-2026-0001', 'INCIDENCIA', 'EN_PROCESO', 'ALTA',
     'Sin servicio de internet',
     'El cliente reporta pérdida total de conectividad desde las 08:00.',
     NULL, 'CALL_CENTER', 1, 1),
    (2, 'INC-2026-0002', 'INCIDENCIA', 'ABIERTO', 'MEDIA',
     'Canales de TV pixelados',
     'Se observa pixelación intermitente en canales HD.',
     NULL, 'APP', 2, 2),
    (3, 'PQRS-2026-0001', 'PQRS', 'ABIERTO', 'BAJA',
     'Solicitud de cambio de plan',
     'El cliente solicita información para subir de 300 Mbps a 600 Mbps.',
     'PETICION', 'WEB', 1, 1),
    (4, 'INC-2026-0003', 'INCIDENCIA', 'RESUELTO', 'ALTA',
     'Modem sin señal',
     'Se restableció la señal óptica tras visita técnica.',
     NULL, 'WEB', 3, 3)
ON DUPLICATE KEY UPDATE estado = VALUES(estado);
