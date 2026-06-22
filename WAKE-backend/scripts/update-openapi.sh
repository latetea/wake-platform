#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
OUTPUT_FILE="$ROOT_DIR/docs/OpenAPI.json"
LOG_FILE="$ROOT_DIR/target/openapi-server.log"
PORT=18080

cleanup() {
  if [[ -n "${APP_PID:-}" ]] && kill -0 "$APP_PID" >/dev/null 2>&1; then
    kill "$APP_PID" >/dev/null 2>&1 || true
    wait "$APP_PID" >/dev/null 2>&1 || true
  fi
}

trap cleanup EXIT

cd "$ROOT_DIR"
mkdir -p "$ROOT_DIR/target"
mkdir -p "$ROOT_DIR/docs"
rm -f "$LOG_FILE"

mvn -q -DskipTests spring-boot:run \
  -Dspring-boot.run.arguments="--server.port=${PORT} --wake.admin.init-enabled=false" \
  >"$LOG_FILE" 2>&1 &
APP_PID=$!

for _ in $(seq 1 60); do
  if curl -fsS "http://127.0.0.1:${PORT}/v3/api-docs" >/dev/null 2>&1; then
    curl -fsS "http://127.0.0.1:${PORT}/v3/api-docs" >"$OUTPUT_FILE"
    exit 0
  fi
  sleep 1
done

echo "Failed to export OpenAPI document. See $LOG_FILE" >&2
exit 1
