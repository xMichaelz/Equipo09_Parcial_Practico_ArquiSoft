# API REST de Tickets (Equipo 9)

Aplicación Spring Boot para el parcial práctico de Arquitectura de Software.

## Qué incluye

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
| 9 | **Evidencias** de funcionamiento y pruebas | [`docs/evidencias.md`](docs/evidencias.md) (generado contra el stack Docker) + 44 pruebas automatizadas | ✅ |
| 10 | **Repositorio GitHub** | https://github.com/xMichaelz/Equipo09_Parcial_Practico_ArquiSoft | ✅ |
| 11 | **Diagrama de arquitectura** (C4 + UML) | [`diagrama-arquitectura.html`](diagrama-arquitectura.html): contexto, contenedores, componentes, despliegue, secuencias y modelo de datos | ✅ |
| 12 | **Contenedores Docker** | `Dockerfile` + `docker compose` (app, MySQL, Redis, Prometheus, Grafana) | ✅ |
| 13 | **Observabilidad** Prometheus / Grafana | Actuator + Micrometer → Prometheus → dashboard Grafana de 15 paneles (tráfico, latencia p50/p95/p99, errores, caché, negocio, JVM, BD) | ✅ |
| 14 | **Caché Redis** + **paginación** | `@Cacheable`/`@CacheEvict` en Redis (TTL 60 s); `GET /api/tickets?page=&size=&sort=` | ✅ |

Cada punto está cubierto por pruebas (`TicketApiIntegrationTest`, `TicketServiceTest`, `CacheConfigTest`) y por las
evidencias en [`docs/evidencias.md`](docs/evidencias.md).

## 11. Diagrama de arquitectura

Abrir [`diagrama-arquitectura.html`](diagrama-arquitectura.html) en el navegador (requiere internet para cargar Mermaid).
Cada pestaña permite descargar el diagrama en SVG.

1. **Contexto (C4 N1)** — actores (cliente, desarrollador, operaciones) y el sistema.
2. **Contenedores (C4 N2)** — API, MySQL, Redis, Prometheus y Grafana.
3. **Componentes (C4 N3)** — capas reales del código (`config`, `controller`, `service`, `repository`…).
4. **Despliegue (UML)** — contenedores Docker, puertos, volúmenes y archivos de aprovisionamiento.
5. **Secuencia POST PQRS** — validación, reglas de negocio, invalidación de caché y 201 + `Location`.
6. **Modelo de datos** — entidades `cliente`, `servicio`, `ticket`.
7. **Secuencia GET estado** — flujo cache hit / cache miss con Redis y métricas.

## Stack

- Java 17
- Spring Boot 3.3
- Spring Data JPA + HATEOAS + Validation + Cache + Redis
- Spring Boot Actuator + Micrometer (Prometheus)
- MySQL 8
- Redis 7
- springdoc-openapi (Swagger UI)
- Docker / Docker Compose

## Estructura del proyecto

```
src/main/java/com/equipo9/tickets/
  controller/     # Endpoints REST
  service/        # Lógica de negocio + caché
  repository/     # Acceso a datos
  entity/         # Cliente, Servicio, Ticket + enums
  dto/            # Request / Response
  config/         # Versionado API, OpenAPI, Redis Cache
  exception/      # Manejo centralizado de errores
src/main/resources/db/
  schema.sql      # DDL MySQL
  data.sql        # Datos de prueba
observability/
  prometheus/     # scrape de /actuator/prometheus
  grafana/        # datasource + dashboard
Dockerfile        # imagen de la API
docker-compose.yml
diagrama-arquitectura.html  # diagramas C4 / UML (punto 11)
scripts/
  evidencias.sh
docs/
  evidencias.md
```

## Base de datos

### Opción A — Stack completo con Docker (recomendado, puntos 12–14)

Requisito: Docker Desktop / Docker Engine.

```bash
docker compose up -d --build
```

Esto levanta:

| Servicio    | URL / puerto              | Usuario / clave   |
|-------------|---------------------------|-------------------|
| API         | http://localhost:8080     | —                 |
| MySQL       | localhost:3306            | tickets / tickets123 |
| Redis       | localhost:6379            | —                 |
| Prometheus  | http://localhost:9090     | —                 |
| Grafana     | http://localhost:3000     | admin / admin     |

MySQL ejecuta automáticamente `schema.sql` y `data.sql` al crear el volumen.

> Si el puerto `3306` o `8080` ya está ocupado, cámbialo en `docker-compose.yml`.

Solo infraestructura (sin rebuild de la app), por ejemplo para correr con Maven local:

```bash
docker compose up -d mysql redis
```


### Opción B — MySQL local (Workbench / instalación nativa)

1. Abrir MySQL Workbench o la CLI.
2. Ejecutar el script `src/main/resources/db/schema.sql`.
3. Ejecutar el script `src/main/resources/db/data.sql`.
4. Ajustar usuario/clave en `src/main/resources/application.yml` si es distinto.

Si usas el usuario `root` con password `root`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local-root
```

### Opción C — Perfil H2 (solo demo rápida sin MySQL/Redis)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Usa caché **simple** en memoria (sin Redis). La entrega oficial usa **MySQL + Redis** vía Docker.

## Cómo correr la aplicación (Maven local)

Con MySQL y Redis ya levantados (`docker compose up -d mysql redis`):

```bash
mvn clean spring-boot:run
```

La API queda en: `http://localhost:8080`

## 12. Contenedores Docker

- `Dockerfile`: build multi-etapa (Maven + JRE 17).
- `docker-compose.yml`: **app**, **mysql**, **redis**, **prometheus**, **grafana**.

```bash
docker compose up -d --build
curl -s http://localhost:8080/actuator/health
```

## 13. Observabilidad (Prometheus / Grafana)

- **Actuator** expone `/actuator/health` (con el estado de MySQL y Redis) y `/actuator/prometheus`.
- **Micrometer** publica:
  - `http_server_requests_seconds_*` con histograma (percentiles p50/p95/p99) por endpoint y código HTTP.
  - `cache_gets_total{cache, result="hit|miss"}` y `cache_puts_total` de cada caché Redis.
  - `tickets_pqrs_creados_total{categoria, servicio}` — métrica de negocio propia.
  - `hikaricp_connections_*` (pool MySQL), `jvm_*`, `process_cpu_usage`.
- **Prometheus** scrapea la app cada 15 s (`observability/prometheus/prometheus.yml`).
- **Grafana** se aprovisiona sola (datasource + dashboard **Tickets API - Equipo 9**) con 15 paneles en 4 filas:
  resumen (API arriba, peticiones, % 5xx, cache hit ratio, PQRS creadas, p95), tráfico HTTP,
  caché Redis y negocio, JVM y base de datos.

Tras `docker compose up -d --build`:

1. Abrir Grafana → http://localhost:3000 (`admin` / `admin`) → *Dashboards → Tickets API → Tickets API - Equipo 9*.
2. Verificar el target en Prometheus → http://localhost:9090/targets (estado **UP**).
3. Generar tráfico (por ejemplo con `./scripts/evidencias.sh`) para ver las gráficas moverse.

## 14. Caché Redis + paginación

- Consultas `GET /api/tickets/{id}` y `GET /api/tickets/{id}/estado` (v1 y v2) usan `@Cacheable` sobre Redis
  (cachés `ticketById`, `estadoIncidenciaV1`, `estadoIncidenciaV2`, TTL 60 s, valores en JSON).
- El `POST /api/tickets/pqrs` invalida esas cachés (`@CacheEvict`).
- Ver la caché en acción:

```bash
docker exec tickets-redis redis-cli KEYS '*'          # claves cacheadas
docker exec tickets-redis redis-cli TTL estadoIncidenciaV1::1
```
- Listado paginado:

```bash
curl -s "http://localhost:8080/api/tickets?page=0&size=2&sort=id,asc" \
  -H "X-API-Version: 1" | jq '{page, links: ._links}'
```

Parámetros: `page` (desde 0), `size` (máx. 50), `sort` (ej. `id,desc`).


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
| GET    | `/api/tickets`             | 1, 2      | Listado paginado de tickets                   |
| GET    | `/api/tickets/{id}/estado` | 1, 2      | Estado de un ticket de incidencia             |
| POST   | `/api/tickets/pqrs`        | 1, 2      | Crear ticket PQRS                             |
| GET    | `/api/tickets/{id}`        | 1, 2      | Detalle de un ticket (destino de `self`/`Location`) |
| GET    | `/actuator/health`         | —         | Salud de la app, MySQL y Redis                |
| GET    | `/actuator/prometheus`     | —         | Métricas para Prometheus                      |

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
| Estado de incidencia | `self`, `ticket` (detalle), `crear-pqrs`, `tickets` (colección) |
| Detalle de ticket | `self`, `estado` (solo si es INCIDENCIA), `crear-pqrs`, `tickets` |
| PQRS creada (201) | `self` (= header `Location`), `crear-pqrs`, `tickets` |
| Listado paginado | `self`, `first`, `prev`, `next`, `last`, `crear-pqrs`; cada ítem con sus propios enlaces |

```json
"_links": {
  "self":       { "href": "http://localhost:8080/api/tickets/1/estado" },
  "ticket":     { "href": "http://localhost:8080/api/tickets/1" },
  "crear-pqrs": { "href": "http://localhost:8080/api/tickets/pqrs" },
  "tickets":    { "href": "http://localhost:8080/api/tickets" }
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

44 pruebas:

- `TicketServiceTest` — pruebas unitarias del servicio (Mockito).
- `TicketApiIntegrationTest` — pruebas de integración (Spring Boot + H2) agrupadas por punto
  del parcial: funcionalidad (1–3), OpenAPI (4), JSON (5), versionamiento (6), HATEOAS (7),
  códigos HTTP (8), observabilidad (13) y paginación/caché (14).
- `CacheConfigTest` — ida y vuelta de los DTO por el serializador real de Redis (fechas `LocalDateTime`).

Para regenerar las evidencias (punto 9) con el stack levantado (`docker compose up -d --build`; requiere `curl`,
`jq` y `docker`):

```bash
./scripts/evidencias.sh http://localhost:8080 docs/evidencias.md
```

El reporte incluye cada petición `curl` con su código HTTP, headers y cuerpo para los puntos 1–8, y para los
puntos 12–14 el estado de los contenedores, health check, métricas, targets y consultas de Prometheus,
el dashboard de Grafana, la paginación y la caché Redis (miss → hit, TTL e invalidación).

> El `pom.xml` fija Byte Buddy 1.17.8 para que Mockito funcione en JDK 21+ (probado con JDK 25).

## Autores

Equipo 9 — Arquitectura de Software

**Integrantes:**

Michael Molina Mesa
Julian Mercado Narvaez
Juan Manuel Tabares
Shara Olaya Araque
