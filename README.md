# API REST de Tickets (Equipo 9)

Aplicación Spring Boot para el parcial práctico de Arquitectura de Software.

## Qué incluye (puntos 1–3)

1. **GET** — Consultar el estado de un ticket de **incidencia** (internet / TV).
2. **POST** — Crear un ticket **PQRS** de telecomunicaciones.
3. **MySQL** relacional con entidades **Cliente**, **Servicio** y **Ticket**.

Reglas aplicadas en estos endpoints:

- Respuestas en **JSON**
- Versionamiento por header **`X-API-Version`**
- Enlaces **HATEOAS**
- Códigos HTTP adecuados (`200`, `201`, `400`, `404`, …)
- Documentación **OpenAPI / Swagger**

> Nota: Docker de la app, Redis, Prometheus/Grafana, paginación, frontend y diagramas quedan fuera de este alcance inicial.

## Stack

- Java 17
- Spring Boot 3.3
- Spring Data JPA + HATEOAS + Validation
- MySQL 8
- springdoc-openapi (Swagger UI)

## Estructura del proyecto

```
src/main/java/com/equipo9/tickets/
  controller/     # Endpoints REST
  service/        # Lógica de negocio
  repository/     # Acceso a datos
  entity/         # Cliente, Servicio, Ticket + enums
  dto/            # Request / Response
  config/         # Versionado API y OpenAPI
  exception/      # Manejo centralizado de errores
src/main/resources/db/
  schema.sql      # DDL MySQL
  data.sql        # Datos de prueba
```

## Base de datos

### Opción A — MySQL con Docker (recomendado)

Requisito: Docker Desktop / Docker Engine.

```bash
docker compose up -d
```

Esto levanta MySQL 8 en el puerto `3306` y ejecuta automáticamente:

- `src/main/resources/db/schema.sql`
- `src/main/resources/db/data.sql`

Credenciales por defecto:

| Variable | Valor        |
|----------|--------------|
| Host     | localhost    |
| Puerto   | 3306         |
| BD       | tickets_db   |
| Usuario  | tickets      |
| Password | tickets123   |
| Root     | root / root  |

### Opción B — MySQL local (Workbench / instalación nativa)

1. Abrir MySQL Workbench o la CLI.
2. Ejecutar el script `src/main/resources/db/schema.sql`.
3. Ejecutar el script `src/main/resources/db/data.sql`.
4. Ajustar usuario/clave en `src/main/resources/application.yml` si es distinto.

Si usas el usuario `root` con password `root`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local-root
```

### Opción C — Perfil H2 (solo demo rápida sin MySQL)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

La entrega oficial usa **MySQL**; H2 es solo para probar la API sin contenedor.

## Cómo correr la aplicación

```bash
# Java 17+ y Maven
mvn clean spring-boot:run
```

La API queda en: `http://localhost:8080`

Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Endpoints

| Método | Ruta                         | Descripción                          |
|--------|------------------------------|--------------------------------------|
| GET    | `/api/tickets/{id}/estado`   | Estado de un ticket de incidencia    |
| POST   | `/api/tickets/pqrs`          | Crear ticket PQRS                    |

**Header obligatorio en todas las peticiones a `/api/**`:**

```
X-API-Version: 1
```

### Ejemplo GET (ticket de incidencia id=1)

```bash
curl -s -X GET "http://localhost:8080/api/tickets/1/estado" \
  -H "X-API-Version: 1" \
  -H "Accept: application/json" | jq
```

Respuesta esperada (resumida): estado `EN_PROCESO`, número `INC-2026-0001`, con `_links` HATEOAS.

### Ejemplo POST (crear PQRS)

```bash
curl -s -X POST "http://localhost:8080/api/tickets/pqrs" \
  -H "X-API-Version: 1" \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{
    "clienteId": 1,
    "servicioId": 1,
    "categoriaPqrs": "QUEJA",
    "asunto": "Cobro indebido en factura",
    "descripcion": "Aparece un cargo por un servicio que no contraté.",
    "prioridad": "ALTA",
    "canal": "WEB"
  }' | jq
```

Respuesta esperada: HTTP **201 Created**, tipo `PQRS`, estado `ABIERTO`.

### Errores útiles

```bash
# Sin header de versión → 400
curl -i "http://localhost:8080/api/tickets/1/estado"

# Ticket inexistente / no es incidencia → 404
curl -i "http://localhost:8080/api/tickets/999/estado" -H "X-API-Version: 1"
```

## Modelo de datos (resumen)

- **Cliente**: documento, nombre, email, teléfono, dirección.
- **Servicio**: código, nombre, tipo (`INTERNET`, `TELEVISION`, `PAQUETE`, `TELEFONIA`).
- **Ticket**: número, tipo (`INCIDENCIA` / `PQRS`), estado, prioridad, asunto, descripción, categoría PQRS, canal, relaciones a cliente y servicio.

Datos semilla incluidos: clientes 1–3, servicios 1–4, tickets de incidencia 1, 2 y 4 (útiles para el GET).

## Tests

```bash
mvn test
```

## Autores

Equipo 9 — Arquitectura de Software (Michael Molina y compañeros).
