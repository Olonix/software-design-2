#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

ZK_CONNECT="${1:-localhost:2181}"
INTERVAL_SECONDS="${2:-5}"
REGISTRY_PATH="${3:-/services/currency-rate-provider}"
INSTANCE_NAME="${4:-client}"
SERVER_PORT="${5:-8090}"

mvn -pl rate-printer clean spring-boot:run \
  -Dspring-boot.run.arguments="--server.port=${SERVER_PORT} --printer.zookeeper-connect=${ZK_CONNECT} --printer.interval=${INTERVAL_SECONDS}s --printer.registry-path=${REGISTRY_PATH} --printer.instance-name=${INSTANCE_NAME}"
