# API REST de Tickets (Equipo 9)

Aplicación Spring Boot para el parcial práctico de Arquitectura de Software.

## Qué incluye (puntos 1–8)

| # | Requisito | Dónde / cómo | Estado |
|---|-----------|--------------|--------|
| 1 | **GET** estado de un ticket de incidencia (internet / TV) | `GET /api/tickets/{id}/estado` | ✅ |
| 2 | **POST** nuevo ticket **PQRS** | `POST /api/tickets/pqrs` | ✅ |
| 3 | BD relacional (**MySQL**) con **Cliente**, **Servicio**, **Ticket** | `db/schema.sql`, `entity/` | ✅ |
| 4 | Documentación **OpenAPI / Swagger** | Swagger UI con un grupo por versión (`v1`, `v2`) | ✅ |
| 5 | Respuestas en **JSON** | Éxito y errores en `application/json` (HAL) | ✅ |
| 6 | Versionamiento por **Custom Request Header** | Header `X-API-Version` (1 y 2) | ✅ |
| 7 | **HATEOAS** | `_links` navegables + header `Location` | ✅ |
| 8 | **Códigos de estado HTTP** | 200, 201, 400, 404, 405, 406, 415, 422, 500 | ✅ |

Cada punto está cubierto por pruebas automáticas (`TicketApiIntegrationTest`) y por las evidencias
reales en [`docs/evidencias.md`](docs/evidencias.md).

> Nota: Docker de la app, Redis, Prometheus/Grafana, paginación, frontend y diagramas quedan fuera de este alcance.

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
  config/         # Versionado API (ApiVersionFilter) y OpenAPI
  exception/      # Manejo centralizado de errores
src/main/resources/db/
  schema.sql      # DDL MySQL
  data.sql        # Datos de prueba
scripts/
  evidencias.sh   # Genera docs/evidencias.md con peticiones reales
docs/
  evidencias.md   # Evidencias de funcionamiento (puntos 1–8)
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

> Si ya tienes un MySQL local ocupando el puerto `3306`, detenlo o cambia el mapeo
> de puertos en `docker-compose.yml` (p. ej. `"3307:3306"`) y la URL en `application.yml`.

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

## 4. Documentación OpenAPI / Swagger

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
  (selector **"Select a definition"** arriba a la derecha: *API v1* / *API v2*).
- OpenAPI JSON v1: [http://localhost:8080/v3/api-docs/v1](http://localhost:8080/v3/api-docs/v1)
- OpenAPI JSON v2: [http://localhost:8080/v3/api-docs/v2](http://localhost:8080/v3/api-docs/v2)

Cada operación documenta el header `X-API-Version` (obligatorio, con el valor del grupo), ejemplos
del cuerpo del POST y todas las respuestas posibles con su esquema (`Ticket`, `EstadoTicketV1`,
`EstadoTicketV2`, `Error`). Con *Try it out* se puede probar directamente.

## Endpoints

| Método | Ruta                       | Versiones | Descripción                                   |
|--------|----------------------------|-----------|-----------------------------------------------|
| GET    | `/api/tickets/{id}/estado` | 1, 2      | Estado de un ticket de incidencia             |
| POST   | `/api/tickets/pqrs`        | 1, 2      | Crear ticket PQRS                             |
| GET    | `/api/tickets/{id}`        | 1, 2      | Detalle de un ticket (destino de `self`/`Location`) |

## 5. Formato JSON

Todas las respuestas (éxito **y** error) son `application/json`. Las respuestas exitosas usan el
formato HAL de Spring HATEOAS (`_links`); también se acepta `Accept: application/hal+json`.
Los errores siempre tienen la misma estructura:

```json
{
  "timestamp": "2026-11-27T10:55:31.12",
  "status": 404,
  "error": "Not Found",
  "message": "No se encontró un ticket de incidencia con id 999",
  "path": "/api/tickets/999/estado"
}
```

Las fechas se serializan en ISO-8601 y los campos nulos se omiten.

## 6. Versionamiento por Custom Request Header

**Header obligatorio en todas las peticiones a `/api/**`:**

```
X-API-Version: 1   (o 2)
```

- `ApiVersionFilter` valida el header **antes** del enrutamiento: si falta o la versión no está en
  `api.version.supported` responde **400** en JSON. Si es válida, la respuesta devuelve el mismo header.
- Spring enruta a la implementación de cada versión con `@GetMapping(headers = "X-API-Version=1")` /
  `"X-API-Version=2"`. Los endpoints que no cambian entre versiones aceptan cualquiera soportada.
- **v2** del GET de estado agrega `descripcionEstado`, `finalizado` y `horasDesdeCreacion`
  sin romper a los clientes v1.

```bash
curl -s localhost:8080/api/tickets/4/estado -H "X-API-Version: 1" | jq '{estado}'
curl -s localhost:8080/api/tickets/4/estado -H "X-API-Version: 2" | jq '{estado, descripcionEstado, finalizado}'
```

## 7. HATEOAS

| Recurso | Enlaces |
|---------|---------|
| Estado de incidencia | `self`, `ticket` (detalle), `crear-pqrs` |
| Detalle de ticket | `self`, `estado` (solo si es INCIDENCIA), `crear-pqrs` |
| PQRS creada (201) | `self` (= header `Location`), `crear-pqrs` |

```json
"_links": {
  "self":       { "href": "http://localhost:8080/api/tickets/1/estado" },
  "ticket":     { "href": "http://localhost:8080/api/tickets/1" },
  "crear-pqrs": { "href": "http://localhost:8080/api/tickets/pqrs" }
}
```

## 8. Códigos de estado HTTP

| Código | Cuándo | Ejemplo |
|--------|--------|---------|
| 200 OK | Consulta exitosa | `GET /api/tickets/1/estado` |
| 201 Created | PQRS creada (incluye header `Location`) | `POST /api/tickets/pqrs` |
| 400 Bad Request | Header de versión ausente/no soportado, validación, JSON mal formado, enum inválido, id no numérico | `GET /api/tickets/abc/estado` |
| 404 Not Found | Ticket/cliente/servicio inexistente, el id no es de incidencia, ruta inexistente | `GET /api/tickets/3/estado` (es PQRS) |
| 405 Method Not Allowed | Verbo no soportado | `DELETE /api/tickets/1` |
| 406 Not Acceptable | `Accept` distinto de JSON | `Accept: application/xml` |
| 409 Conflict | Violación de integridad en BD | — |
| 415 Unsupported Media Type | `Content-Type` distinto de JSON en el POST | `Content-Type: text/plain` |
| 422 Unprocessable Entity | Regla de negocio: cliente o servicio inactivo | `clienteId: 4` (cliente semilla inactivo) |
| 500 Internal Server Error | Error no controlado (se registra en el log) | — |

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

Respuesta esperada: HTTP **201 Created**, header `Location: http://localhost:8080/api/tickets/{id}`,
tipo `PQRS`, estado `ABIERTO`.

### Errores útiles

```bash
# Sin header de versión → 400
curl -i "http://localhost:8080/api/tickets/1/estado"

# Ticket inexistente / no es incidencia → 404
curl -i "http://localhost:8080/api/tickets/999/estado" -H "X-API-Version: 1"

# Cliente inactivo → 422
curl -i -X POST "http://localhost:8080/api/tickets/pqrs" -H "X-API-Version: 1" \
  -H "Content-Type: application/json" \
  -d '{"clienteId":4,"servicioId":1,"categoriaPqrs":"PETICION","asunto":"x","descripcion":"y"}'
```

## Modelo de datos (resumen)

- **Cliente**: documento, nombre, email, teléfono, dirección.
- **Servicio**: código, nombre, tipo (`INTERNET`, `TELEVISION`, `PAQUETE`, `TELEFONIA`).
- **Ticket**: número, tipo (`INCIDENCIA` / `PQRS`), estado, prioridad, asunto, descripción, categoría PQRS, canal, relaciones a cliente y servicio.

Datos semilla incluidos: clientes 1–3 (activos) y 4 (inactivo, para probar el 422), servicios 1–4,
tickets de incidencia 1, 2 y 4 (útiles para el GET) y PQRS 3.

## Tests y evidencias

```bash
mvn test
```

- `TicketServiceTest` — pruebas unitarias del servicio (Mockito).
- `TicketApiIntegrationTest` — pruebas de integración (Spring Boot + H2) agrupadas por punto
  del parcial: funcionalidad (1–3), OpenAPI (4), JSON (5), versionamiento (6), HATEOAS (7) y
  códigos HTTP (8). **35 pruebas, 0 fallos.**

Para regenerar las evidencias con la app corriendo (requiere `curl` y `jq`):

```bash
./scripts/evidencias.sh http://localhost:8080 docs/evidencias.md
```

> El `pom.xml` fija Byte Buddy 1.17.8 para que Mockito funcione en JDK 21+ (probado con JDK 25).

## Autores

Equipo 9 — Arquitectura de Software

**Integrantes:**

Michael Molina Mesa
Julian Mercado Narvaez
Juan Manuel Tabares
Shara Olaya Araque
