#!/usr/bin/env bash
# Inicializa tickets_db en un MySQL local (Workbench / servicio instalado).
# Uso: ./scripts/init-mysql-local.sh
# Variables opcionales: MYSQL_HOST MYSQL_PORT MYSQL_USER MYSQL_PWD

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PWD="${MYSQL_PWD:-root}"

echo "Aplicando schema en ${MYSQL_HOST}:${MYSQL_PORT} como ${MYSQL_USER}..."
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_PWD" < "$ROOT_DIR/src/main/resources/db/schema.sql"
mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_PWD" < "$ROOT_DIR/src/main/resources/db/data.sql"
echo "Listo: base tickets_db creada con datos de ejemplo."
