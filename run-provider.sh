#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

PORT="${1:-8080}"
ADVERTISED_HOST="${2:-localhost}"
ZK_CONNECT="${3:-localhost:2181}"
REGISTRY_PATH="${4:-/services/currency-rate-provider}"
INSTANCE_NAME="${5:-service1}"

mvn -pl currency-rate-provider clean spring-boot:run \
  -Dspring-boot.run.arguments="--server.port=${PORT} --provider.advertised-host=${ADVERTISED_HOST} --provider.zookeeper-connect=${ZK_CONNECT} --provider.registry-path=${REGISTRY_PATH} --provider.instance-name=${INSTANCE_NAME}"
