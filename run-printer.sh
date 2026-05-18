#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="${ROOT}/rate-printer"

ZK_CONNECT="${1:-localhost:2181}"
INTERVAL_SECONDS="${2:-5}"
REGISTRY_PATH="${3:-/services/currency-rate-provider}"
INSTANCE_NAME="${4:-client}"
SERVER_PORT="${5:-8090}"

APP_JAR="$(find "${APP_DIR}/target" -maxdepth 1 -type f -name 'rate-printer-*.jar' ! -name '*.original' | head -n 1)"

if [[ -z "${APP_JAR}" ]]; then
  echo "The compiled client jar was not found"
  echo "First run: ./scripts/build-release.sh"
  exit 1
fi

exec java -jar "${APP_JAR}" \
  "--server.port=${SERVER_PORT}" \
  "--printer.zookeeper-connect=${ZK_CONNECT}" \
  "--printer.interval=${INTERVAL_SECONDS}s" \
  "--printer.registry-path=${REGISTRY_PATH}" \
  "--printer.instance-name=${INSTANCE_NAME}"
