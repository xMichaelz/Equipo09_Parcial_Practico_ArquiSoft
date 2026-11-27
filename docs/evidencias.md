# Evidencias de funcionamiento — API de Tickets (Equipo 9)

Generado automáticamente con `scripts/evidencias.sh` el 2026-11-27 10:55:18 -0500 contra `http://localhost:8089`.


## Puntos 1-3 · GET estado, POST PQRS y base de datos relacional

### GET estado de incidencia (id=1, internet)

```bash
curl http://localhost:8089/api/tickets/1/estado -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 1,
  "numero": "INC-2026-0001",
  "tipo": "INCIDENCIA",
  "estado": "EN_PROCESO",
  "prioridad": "ALTA",
  "asunto": "Sin servicio de internet",
  "descripcion": "El cliente reporta pérdida total de conectividad desde las 08:00.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 1,
    "documento": "1001234567",
    "nombre": "Ana María Rojas",
    "email": "ana.rojas@email.com",
    "telefono": "3001112233"
  },
  "servicio": {
    "id": 1,
    "codigo": "INT-100",
    "nombre": "Internet Fibra 300 Mbps",
    "tipo": "INTERNET"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/1/estado"
    },
    "ticket": {
      "href": "http://localhost:8089/api/tickets/1"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### GET estado de incidencia (id=2, televisión)

```bash
curl http://localhost:8089/api/tickets/2/estado -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 2,
  "numero": "INC-2026-0002",
  "tipo": "INCIDENCIA",
  "estado": "ABIERTO",
  "prioridad": "MEDIA",
  "asunto": "Canales de TV pixelados",
  "descripcion": "Se observa pixelación intermitente en canales HD.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 2,
    "documento": "1007654321",
    "nombre": "Carlos Pérez Gómez",
    "email": "carlos.perez@email.com",
    "telefono": "3109876543"
  },
  "servicio": {
    "id": 2,
    "codigo": "TV-200",
    "nombre": "Televisión HD Plus",
    "tipo": "TELEVISION"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/2/estado"
    },
    "ticket": {
      "href": "http://localhost:8089/api/tickets/2"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### POST crear PQRS

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 1 -H Content-Type:\ application/json -d $'{\n  "clienteId": 1,\n  "servicioId": 2,\n  "categoriaPqrs": "QUEJA",\n  "asunto": "Cobro indebido en factura",\n  "descripcion": "Aparece un cargo por un servicio que no contraté.",\n  "prioridad": "ALTA",\n  "canal": "WEB"\n}'
```

**HTTP 201** · Content-Type: `application/json`

```
X-API-Version: 1
Location: http://localhost:8089/api/tickets/5
```

```json
{
  "id": 5,
  "numero": "PQRS-2026-0002",
  "tipo": "PQRS",
  "estado": "ABIERTO",
  "prioridad": "ALTA",
  "categoriaPqrs": "QUEJA",
  "canal": "WEB",
  "asunto": "Cobro indebido en factura",
  "descripcion": "Aparece un cargo por un servicio que no contraté.",
  "creadoEn": "2026-11-27T10:55:19.188314",
  "actualizadoEn": "2026-11-27T10:55:19.188314",
  "cliente": {
    "id": 1,
    "documento": "1001234567",
    "nombre": "Ana María Rojas",
    "email": "ana.rojas@email.com",
    "telefono": "3001112233"
  },
  "servicio": {
    "id": 2,
    "codigo": "TV-200",
    "nombre": "Televisión HD Plus",
    "tipo": "TELEVISION"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/5"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### GET detalle del ticket PQRS sembrado (id=3)

```bash
curl http://localhost:8089/api/tickets/3 -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 3,
  "numero": "PQRS-2026-0001",
  "tipo": "PQRS",
  "estado": "ABIERTO",
  "prioridad": "BAJA",
  "categoriaPqrs": "PETICION",
  "canal": "WEB",
  "asunto": "Solicitud de cambio de plan",
  "descripcion": "El cliente solicita información para subir de 300 Mbps a 600 Mbps.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 1,
    "documento": "1001234567",
    "nombre": "Ana María Rojas",
    "email": "ana.rojas@email.com",
    "telefono": "3001112233"
  },
  "servicio": {
    "id": 1,
    "codigo": "INT-100",
    "nombre": "Internet Fibra 300 Mbps",
    "tipo": "INTERNET"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/3"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```


## Punto 4 · Documentación OpenAPI / Swagger

### Swagger UI

```bash
curl -o /dev/null http://localhost:8089/swagger-ui/index.html
```

**HTTP 200** · Content-Type: `text/html`

```json
<!-- HTML for static distribution bundle build -->
<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8">
    <title>Swagger UI</title>
    <link rel="stylesheet" type="text/css" href="./swagger-ui.css" />
    <link rel="stylesheet" type="text/css" href="index.css" />
    <link rel="icon" type="image/png" href="./favicon-32x32.png" sizes="32x32" />
    <link rel="icon" type="image/png" href="./favicon-16x16.png" sizes="16x16" />
  </head>

  <body>
    <div id="swagger-ui"></div>
    <script src="./swagger-ui-bundle.js" charset="UTF-8"> </script>
    <script src="./swagger-ui-standalone-preset.js" charset="UTF-8"> </script>
    <script src="./swagger-initializer.js" charset="UTF-8"> </script>
  </body>
</html>
```

### Resumen de la especificación OpenAPI por versión

**/v3/api-docs/v1**

```json
{
  "openapi": "3.0.1",
  "title": "API de Tickets - Equipo 9",
  "operaciones": [
    {
      "ruta": "/api/tickets/pqrs",
      "metodo": "POST",
      "resumen": "Crear un ticket PQRS",
      "header": [
        {
          "name": "X-API-Version",
          "required": true,
          "valor": "1"
        }
      ],
      "respuestas": [
        "201",
        "400",
        "404",
        "415",
        "422",
        "500"
      ]
    },
    {
      "ruta": "/api/tickets/{id}",
      "metodo": "GET",
      "resumen": "Consultar el detalle de un ticket",
      "header": [
        {
          "name": "X-API-Version",
          "required": true,
          "valor": "1"
        }
      ],
      "respuestas": [
        "200",
        "400",
        "404",
        "500"
      ]
    },
    {
      "ruta": "/api/tickets/{id}/estado",
      "metodo": "GET",
      "resumen": "Consultar estado de un ticket de incidencia (v1)",
      "header": [
        {
          "name": "X-API-Version",
          "required": true,
          "valor": "1"
        }
      ],
      "respuestas": [
        "200",
        "400",
        "404",
        "500"
      ]
    }
  ]
}
```

**/v3/api-docs/v2**

```json
{
  "openapi": "3.0.1",
  "title": "API de Tickets - Equipo 9",
  "operaciones": [
    {
      "ruta": "/api/tickets/pqrs",
      "metodo": "POST",
      "resumen": "Crear un ticket PQRS",
      "header": [
        {
          "name": "X-API-Version",
          "required": true,
          "valor": "2"
        }
      ],
      "respuestas": [
        "201",
        "400",
        "404",
        "415",
        "422",
        "500"
      ]
    },
    {
      "ruta": "/api/tickets/{id}",
      "metodo": "GET",
      "resumen": "Consultar el detalle de un ticket",
      "header": [
        {
          "name": "X-API-Version",
          "required": true,
          "valor": "2"
        }
      ],
      "respuestas": [
        "200",
        "400",
        "404",
        "500"
      ]
    },
    {
      "ruta": "/api/tickets/{id}/estado",
      "metodo": "GET",
      "resumen": "Consultar estado de un ticket de incidencia (v2)",
      "header": [
        {
          "name": "X-API-Version",
          "required": true,
          "valor": "2"
        }
      ],
      "respuestas": [
        "200",
        "400",
        "404",
        "500"
      ]
    }
  ]
}
```


## Punto 5 · Respuestas en JSON (éxito y error)

### Éxito → application/json (HAL)

```bash
curl http://localhost:8089/api/tickets/1 -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 1,
  "numero": "INC-2026-0001",
  "tipo": "INCIDENCIA",
  "estado": "EN_PROCESO",
  "prioridad": "ALTA",
  "canal": "CALL_CENTER",
  "asunto": "Sin servicio de internet",
  "descripcion": "El cliente reporta pérdida total de conectividad desde las 08:00.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 1,
    "documento": "1001234567",
    "nombre": "Ana María Rojas",
    "email": "ana.rojas@email.com",
    "telefono": "3001112233"
  },
  "servicio": {
    "id": 1,
    "codigo": "INT-100",
    "nombre": "Internet Fibra 300 Mbps",
    "tipo": "INTERNET"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/1"
    },
    "estado": {
      "href": "http://localhost:8089/api/tickets/1/estado"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### Error → también JSON con estructura uniforme

```bash
curl http://localhost:8089/api/tickets/999 -H X-API-Version:\ 1
```

**HTTP 404** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.398071",
  "status": 404,
  "error": "Not Found",
  "message": "No se encontró un ticket con id 999",
  "path": "/api/tickets/999"
}
```


## Punto 6 · Versionamiento con Custom Request Header (X-API-Version)

### Sin header → 400

```bash
curl http://localhost:8089/api/tickets/1/estado
```

**HTTP 400** · Content-Type: `application/json;charset=UTF-8`

```json
{
  "timestamp": "2026-11-27T10:55:19.423814",
  "status": 400,
  "error": "Unsupported API Version",
  "message": "Debe enviar el header X-API-Version con una versión soportada [1, 2]. Versión actual: 2",
  "path": "/api/tickets/1/estado"
}
```

### Versión no soportada (9) → 400

```bash
curl http://localhost:8089/api/tickets/1/estado -H X-API-Version:\ 9
```

**HTTP 400** · Content-Type: `application/json;charset=UTF-8`

```json
{
  "timestamp": "2026-11-27T10:55:19.448296",
  "status": 400,
  "error": "Unsupported API Version",
  "message": "Versión de API no soportada: '9'. Versiones válidas: [1, 2]",
  "path": "/api/tickets/1/estado"
}
```

### Versión 1 → respuesta básica

```bash
curl http://localhost:8089/api/tickets/4/estado -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 4,
  "numero": "INC-2026-0003",
  "tipo": "INCIDENCIA",
  "estado": "RESUELTO",
  "prioridad": "ALTA",
  "asunto": "Modem sin señal",
  "descripcion": "Se restableció la señal óptica tras visita técnica.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 3,
    "documento": "900123456",
    "nombre": "Empresa Demo SAS",
    "email": "soporte@empresademo.com",
    "telefono": "6015556677"
  },
  "servicio": {
    "id": 3,
    "codigo": "PQ-300",
    "nombre": "Paquete Triple Play",
    "tipo": "PAQUETE"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/4/estado"
    },
    "ticket": {
      "href": "http://localhost:8089/api/tickets/4"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### Versión 2 → respuesta extendida (descripcionEstado, finalizado, horasDesdeCreacion)

```bash
curl http://localhost:8089/api/tickets/4/estado -H X-API-Version:\ 2
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 2
```

```json
{
  "id": 4,
  "numero": "INC-2026-0003",
  "tipo": "INCIDENCIA",
  "estado": "RESUELTO",
  "prioridad": "ALTA",
  "asunto": "Modem sin señal",
  "descripcion": "Se restableció la señal óptica tras visita técnica.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 3,
    "documento": "900123456",
    "nombre": "Empresa Demo SAS",
    "email": "soporte@empresademo.com",
    "telefono": "6015556677"
  },
  "servicio": {
    "id": 3,
    "codigo": "PQ-300",
    "nombre": "Paquete Triple Play",
    "tipo": "PAQUETE"
  },
  "descripcionEstado": "Solución aplicada, pendiente de confirmación del cliente",
  "finalizado": true,
  "horasDesdeCreacion": 0,
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/4/estado"
    },
    "ticket": {
      "href": "http://localhost:8089/api/tickets/4"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```


## Punto 7 · HATEOAS

### Estado con enlaces self, ticket y crear-pqrs

```bash
curl http://localhost:8089/api/tickets/2/estado -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 2,
  "numero": "INC-2026-0002",
  "tipo": "INCIDENCIA",
  "estado": "ABIERTO",
  "prioridad": "MEDIA",
  "asunto": "Canales de TV pixelados",
  "descripcion": "Se observa pixelación intermitente en canales HD.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 2,
    "documento": "1007654321",
    "nombre": "Carlos Pérez Gómez",
    "email": "carlos.perez@email.com",
    "telefono": "3109876543"
  },
  "servicio": {
    "id": 2,
    "codigo": "TV-200",
    "nombre": "Televisión HD Plus",
    "tipo": "TELEVISION"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/2/estado"
    },
    "ticket": {
      "href": "http://localhost:8089/api/tickets/2"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### Detalle de incidencia con enlace a su estado

```bash
curl http://localhost:8089/api/tickets/2 -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 2,
  "numero": "INC-2026-0002",
  "tipo": "INCIDENCIA",
  "estado": "ABIERTO",
  "prioridad": "MEDIA",
  "canal": "APP",
  "asunto": "Canales de TV pixelados",
  "descripcion": "Se observa pixelación intermitente en canales HD.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 2,
    "documento": "1007654321",
    "nombre": "Carlos Pérez Gómez",
    "email": "carlos.perez@email.com",
    "telefono": "3109876543"
  },
  "servicio": {
    "id": 2,
    "codigo": "TV-200",
    "nombre": "Televisión HD Plus",
    "tipo": "TELEVISION"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/2"
    },
    "estado": {
      "href": "http://localhost:8089/api/tickets/2/estado"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### POST → Location y _links.self apuntan al recurso creado

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 2 -H Content-Type:\ application/json -d $'{\n  "clienteId": 1,\n  "servicioId": 2,\n  "categoriaPqrs": "QUEJA",\n  "asunto": "Cobro indebido en factura",\n  "descripcion": "Aparece un cargo por un servicio que no contraté.",\n  "prioridad": "ALTA",\n  "canal": "WEB"\n}'
```

**HTTP 201** · Content-Type: `application/json`

```
X-API-Version: 2
Location: http://localhost:8089/api/tickets/6
```

```json
{
  "id": 6,
  "numero": "PQRS-2026-0003",
  "tipo": "PQRS",
  "estado": "ABIERTO",
  "prioridad": "ALTA",
  "categoriaPqrs": "QUEJA",
  "canal": "WEB",
  "asunto": "Cobro indebido en factura",
  "descripcion": "Aparece un cargo por un servicio que no contraté.",
  "creadoEn": "2026-11-27T10:55:19.617855",
  "actualizadoEn": "2026-11-27T10:55:19.617855",
  "cliente": {
    "id": 1,
    "documento": "1001234567",
    "nombre": "Ana María Rojas",
    "email": "ana.rojas@email.com",
    "telefono": "3001112233"
  },
  "servicio": {
    "id": 2,
    "codigo": "TV-200",
    "nombre": "Televisión HD Plus",
    "tipo": "TELEVISION"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/6"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```


## Punto 8 · Códigos de estado HTTP

### 200 OK

```bash
curl http://localhost:8089/api/tickets/1 -H X-API-Version:\ 1
```

**HTTP 200** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "id": 1,
  "numero": "INC-2026-0001",
  "tipo": "INCIDENCIA",
  "estado": "EN_PROCESO",
  "prioridad": "ALTA",
  "canal": "CALL_CENTER",
  "asunto": "Sin servicio de internet",
  "descripcion": "El cliente reporta pérdida total de conectividad desde las 08:00.",
  "creadoEn": "2026-11-27T10:55:03",
  "actualizadoEn": "2026-11-27T10:55:03",
  "cliente": {
    "id": 1,
    "documento": "1001234567",
    "nombre": "Ana María Rojas",
    "email": "ana.rojas@email.com",
    "telefono": "3001112233"
  },
  "servicio": {
    "id": 1,
    "codigo": "INT-100",
    "nombre": "Internet Fibra 300 Mbps",
    "tipo": "INTERNET"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/1"
    },
    "estado": {
      "href": "http://localhost:8089/api/tickets/1/estado"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### 201 Created

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 1 -H Content-Type:\ application/json -d $'{\n  "clienteId": 1,\n  "servicioId": 2,\n  "categoriaPqrs": "QUEJA",\n  "asunto": "Cobro indebido en factura",\n  "descripcion": "Aparece un cargo por un servicio que no contraté.",\n  "prioridad": "ALTA",\n  "canal": "WEB"\n}'
```

**HTTP 201** · Content-Type: `application/json`

```
X-API-Version: 1
Location: http://localhost:8089/api/tickets/7
```

```json
{
  "id": 7,
  "numero": "PQRS-2026-0004",
  "tipo": "PQRS",
  "estado": "ABIERTO",
  "prioridad": "ALTA",
  "categoriaPqrs": "QUEJA",
  "canal": "WEB",
  "asunto": "Cobro indebido en factura",
  "descripcion": "Aparece un cargo por un servicio que no contraté.",
  "creadoEn": "2026-11-27T10:55:19.689496",
  "actualizadoEn": "2026-11-27T10:55:19.689496",
  "cliente": {
    "id": 1,
    "documento": "1001234567",
    "nombre": "Ana María Rojas",
    "email": "ana.rojas@email.com",
    "telefono": "3001112233"
  },
  "servicio": {
    "id": 2,
    "codigo": "TV-200",
    "nombre": "Televisión HD Plus",
    "tipo": "TELEVISION"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8089/api/tickets/7"
    },
    "crear-pqrs": {
      "href": "http://localhost:8089/api/tickets/pqrs"
    }
  }
}
```

### 400 Bad Request — validación de campos

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 1 -H Content-Type:\ application/json -d \{\"clienteId\":\ 1\}
```

**HTTP 400** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.723883",
  "status": 400,
  "error": "Validation Failed",
  "message": "Los datos enviados no son válidos",
  "path": "/api/tickets/pqrs",
  "details": [
    "asunto: asunto es obligatorio",
    "categoriaPqrs: categoriaPqrs es obligatoria (PETICION, QUEJA, RECLAMO o SUGERENCIA)",
    "descripcion: descripcion es obligatoria",
    "servicioId: servicioId es obligatorio"
  ]
}
```

### 400 Bad Request — JSON mal formado

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 1 -H Content-Type:\ application/json -d \{\ no\ es\ json
```

**HTTP 400** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.749969",
  "status": 400,
  "error": "Bad Request",
  "message": "El cuerpo de la petición JSON es inválido o contiene valores no permitidos",
  "path": "/api/tickets/pqrs"
}
```

### 400 Bad Request — id no numérico

```bash
curl http://localhost:8089/api/tickets/abc/estado -H X-API-Version:\ 1
```

**HTTP 400** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.777151",
  "status": 400,
  "error": "Bad Request",
  "message": "El parámetro 'id' tiene un valor inválido: 'abc'",
  "path": "/api/tickets/abc/estado"
}
```

### 404 Not Found — ticket inexistente

```bash
curl http://localhost:8089/api/tickets/999/estado -H X-API-Version:\ 1
```

**HTTP 404** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.808177",
  "status": 404,
  "error": "Not Found",
  "message": "No se encontró un ticket de incidencia con id 999",
  "path": "/api/tickets/999/estado"
}
```

### 404 Not Found — el id 3 es PQRS, no incidencia

```bash
curl http://localhost:8089/api/tickets/3/estado -H X-API-Version:\ 1
```

**HTTP 404** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.839045",
  "status": 404,
  "error": "Not Found",
  "message": "No se encontró un ticket de incidencia con id 3",
  "path": "/api/tickets/3/estado"
}
```

### 404 Not Found — cliente inexistente

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 1 -H Content-Type:\ application/json -d $'{\n  "clienteId": 999,\n  "servicioId": 2,\n  "categoriaPqrs": "QUEJA",\n  "asunto": "Cobro indebido en factura",\n  "descripcion": "Aparece un cargo por un servicio que no contraté.",\n  "prioridad": "ALTA",\n  "canal": "WEB"\n}'
```

**HTTP 404** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.868772",
  "status": 404,
  "error": "Not Found",
  "message": "Cliente no encontrado con id 999",
  "path": "/api/tickets/pqrs"
}
```

### 405 Method Not Allowed

```bash
curl -X DELETE http://localhost:8089/api/tickets/1 -H X-API-Version:\ 1
```

**HTTP 405** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.894281",
  "status": 405,
  "error": "Method Not Allowed",
  "message": "Método DELETE no permitido. Métodos soportados: [GET]",
  "path": "/api/tickets/1"
}
```

### 406 Not Acceptable

```bash
curl http://localhost:8089/api/tickets/1 -H X-API-Version:\ 1 -H Accept:\ application/xml
```

**HTTP 406** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.919386",
  "status": 406,
  "error": "Not Acceptable",
  "message": "Formato de respuesta no disponible. Formatos soportados: application/json, application/hal+json",
  "path": "/api/tickets/1"
}
```

### 415 Unsupported Media Type

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 1 -H Content-Type:\ text/plain -d hola
```

**HTTP 415** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.944862",
  "status": 415,
  "error": "Unsupported Media Type",
  "message": "Content-Type no soportado: text/plain. Use application/json",
  "path": "/api/tickets/pqrs"
}
```

### 422 Unprocessable Entity — cliente inactivo

```bash
curl -X POST http://localhost:8089/api/tickets/pqrs -H X-API-Version:\ 1 -H Content-Type:\ application/json -d $'{\n  "clienteId": 4,\n  "servicioId": 2,\n  "categoriaPqrs": "QUEJA",\n  "asunto": "Cobro indebido en factura",\n  "descripcion": "Aparece un cargo por un servicio que no contraté.",\n  "prioridad": "ALTA",\n  "canal": "WEB"\n}'
```

**HTTP 422** · Content-Type: `application/json`

```
X-API-Version: 1
```

```json
{
  "timestamp": "2026-11-27T10:55:19.974723",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "El cliente indicado no está activo",
  "path": "/api/tickets/pqrs"
}
```

