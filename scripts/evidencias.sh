#!/usr/bin/env bash
# Ejecuta las peticiones de prueba de los puntos 1-8 contra la API en ejecución
# y genera un reporte Markdown con cada petición, código HTTP, headers y cuerpo.
#
# Uso:   ./scripts/evidencias.sh [BASE_URL] [ARCHIVO_SALIDA]
# Ej.:   ./scripts/evidencias.sh http://localhost:8080 docs/evidencias.md
# Requiere: curl y jq.

set -uo pipefail

BASE="${1:-http://localhost:8080}"
OUT="${2:-docs/evidencias.md}"
mkdir -p "$(dirname "$OUT")"

PQRS='{
  "clienteId": 1,
  "servicioId": 2,
  "categoriaPqrs": "QUEJA",
  "asunto": "Cobro indebido en factura",
  "descripcion": "Aparece un cargo por un servicio que no contraté.",
  "prioridad": "ALTA",
  "canal": "WEB"
}'

{
  echo "# Evidencias de funcionamiento — API de Tickets (Equipo 9)"
  echo
  echo "Generado automáticamente con \`scripts/evidencias.sh\` el $(date '+%Y-%m-%d %H:%M:%S %z') contra \`$BASE\`."
  echo
} > "$OUT"

# caso "<titulo>" <args de curl...>
caso() {
  local titulo="$1"; shift
  local headers body status ctype
  headers=$(mktemp); body=$(mktemp)
  status=$(curl -s -o "$body" -D "$headers" -w '%{http_code}' "$@")
  ctype=$(grep -i '^content-type:' "$headers" | head -1 | cut -d' ' -f2- | tr -d '\r')
  {
    echo "### $titulo"
    echo
    echo '```bash'
    printf 'curl'; printf " %q" "$@"; echo
    echo '```'
    echo
    echo "**HTTP $status** · Content-Type: \`${ctype:-n/a}\`"
    local extra
    extra=$(grep -iE '^(location|x-api-version):' "$headers" | tr -d '\r')
    if [ -n "$extra" ]; then echo; echo '```'; echo "$extra"; echo '```'; fi
    if [ -s "$body" ]; then
      echo
      echo '```json'
      jq . "$body" 2>/dev/null || cat "$body"
      echo '```'
    fi
    echo
  } >> "$OUT"
  printf '%-4s %s\n' "$status" "$titulo"
  rm -f "$headers" "$body"
}

seccion() { printf '\n## %s\n\n' "$1" >> "$OUT"; echo "== $1"; }

seccion "Puntos 1-3 · GET estado, POST PQRS y base de datos relacional"
caso "GET estado de incidencia (id=1, internet)" "$BASE/api/tickets/1/estado" -H "X-API-Version: 1"
caso "GET estado de incidencia (id=2, televisión)" "$BASE/api/tickets/2/estado" -H "X-API-Version: 1"
caso "POST crear PQRS" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 1" -H "Content-Type: application/json" -d "$PQRS"
caso "GET detalle del ticket PQRS sembrado (id=3)" "$BASE/api/tickets/3" -H "X-API-Version: 1"

seccion "Punto 4 · Documentación OpenAPI / Swagger"
caso "Swagger UI" -o /dev/null "$BASE/swagger-ui/index.html"
{
  echo "### Resumen de la especificación OpenAPI por versión"
  echo
  for v in v1 v2; do
    echo "**/v3/api-docs/$v**"
    echo
    echo '```json'
    curl -s "$BASE/v3/api-docs/$v" | jq '{openapi, title: .info.title, operaciones: [.paths | to_entries[] | .key as $p | .value | to_entries[] | {ruta: $p, metodo: (.key|ascii_upcase), resumen: .value.summary, header: [.value.parameters[]? | select(.in=="header") | {name, required, valor: .schema.default}], respuestas: (.value.responses | keys)}]}'
    echo '```'
    echo
  done
} >> "$OUT"

seccion "Punto 5 · Respuestas en JSON (éxito y error)"
caso "Éxito → application/json (HAL)" "$BASE/api/tickets/1" -H "X-API-Version: 1"
caso "Error → también JSON con estructura uniforme" "$BASE/api/tickets/999" -H "X-API-Version: 1"

seccion "Punto 6 · Versionamiento con Custom Request Header (X-API-Version)"
caso "Sin header → 400" "$BASE/api/tickets/1/estado"
caso "Versión no soportada (9) → 400" "$BASE/api/tickets/1/estado" -H "X-API-Version: 9"
caso "Versión 1 → respuesta básica" "$BASE/api/tickets/4/estado" -H "X-API-Version: 1"
caso "Versión 2 → respuesta extendida (descripcionEstado, finalizado, horasDesdeCreacion)" "$BASE/api/tickets/4/estado" -H "X-API-Version: 2"

seccion "Punto 7 · HATEOAS"
caso "Estado con enlaces self, ticket y crear-pqrs" "$BASE/api/tickets/2/estado" -H "X-API-Version: 1"
caso "Detalle de incidencia con enlace a su estado" "$BASE/api/tickets/2" -H "X-API-Version: 1"
caso "POST → Location y _links.self apuntan al recurso creado" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 2" -H "Content-Type: application/json" -d "$PQRS"

seccion "Punto 8 · Códigos de estado HTTP"
caso "200 OK" "$BASE/api/tickets/1" -H "X-API-Version: 1"
caso "201 Created" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 1" -H "Content-Type: application/json" -d "$PQRS"
caso "400 Bad Request — validación de campos" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 1" -H "Content-Type: application/json" -d '{"clienteId": 1}'
caso "400 Bad Request — JSON mal formado" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 1" -H "Content-Type: application/json" -d '{ no es json'
caso "400 Bad Request — id no numérico" "$BASE/api/tickets/abc/estado" -H "X-API-Version: 1"
caso "404 Not Found — ticket inexistente" "$BASE/api/tickets/999/estado" -H "X-API-Version: 1"
caso "404 Not Found — el id 3 es PQRS, no incidencia" "$BASE/api/tickets/3/estado" -H "X-API-Version: 1"
caso "404 Not Found — cliente inexistente" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 1" -H "Content-Type: application/json" -d "${PQRS/\"clienteId\": 1/\"clienteId\": 999}"
caso "405 Method Not Allowed" -X DELETE "$BASE/api/tickets/1" -H "X-API-Version: 1"
caso "406 Not Acceptable" "$BASE/api/tickets/1" -H "X-API-Version: 1" -H "Accept: application/xml"
caso "415 Unsupported Media Type" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 1" -H "Content-Type: text/plain" -d 'hola'
caso "422 Unprocessable Entity — cliente inactivo" -X POST "$BASE/api/tickets/pqrs" -H "X-API-Version: 1" -H "Content-Type: application/json" -d "${PQRS/\"clienteId\": 1/\"clienteId\": 4}"

echo
echo "Reporte generado en $OUT"
