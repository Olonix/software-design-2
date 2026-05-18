#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="${ROOT}/currency-rate-provider"

PORT="${1:-8080}"
ADVERTISED_HOST="${2:-localhost}"
ZK_CONNECT="${3:-localhost:2181}"
REGISTRY_PATH="${4:-/services/currency-rate-provider}"
INSTANCE_NAME="${5:-service1}"

APP_JAR="$(find "${APP_DIR}/target" -maxdepth 1 -type f -name 'currency-rate-provider-*.jar' ! -name '*.original' | head -n 1)"

if [[ -z "${APP_JAR}" ]]; then
  echo "The compiled provider jar was not found"
  echo "First run: ./scripts/build-release.sh"
  exit 1
fi

exec java -jar "${APP_JAR}" \
  "--server.port=${PORT}" \
  "--provider.advertised-host=${ADVERTISED_HOST}" \
  "--provider.zookeeper-connect=${ZK_CONNECT}" \
  "--provider.registry-path=${REGISTRY_PATH}" \
  "--provider.instance-name=${INSTANCE_NAME}"
