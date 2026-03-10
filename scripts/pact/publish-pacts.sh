#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
PACT_DIR="${ROOT}/pacts"
BROKER_URL="${PACT_BROKER_BASE_URL:-http://localhost:9292}"
CONSUMER_VERSION="${PACT_CONSUMER_VERSION:-local-dev}"
CONSUMER_BRANCH="${PACT_CONSUMER_BRANCH:-main}"
DOCKER_BROKER_URL="${BROKER_URL}"

if [ ! -d "${PACT_DIR}" ]; then
  echo "Pact directory not found: ${PACT_DIR}"
  echo "Run consumer tests first: mvn -pl rate-printer test"
  exit 1
fi

# pact-cli runs in Docker; map localhost broker URL to host gateway.
if [[ "${BROKER_URL}" == http://localhost* ]] || [[ "${BROKER_URL}" == https://localhost* ]] || [[ "${BROKER_URL}" == http://127.0.0.1* ]] || [[ "${BROKER_URL}" == https://127.0.0.1* ]]; then
  DOCKER_BROKER_URL="${BROKER_URL/localhost/host.docker.internal}"
  DOCKER_BROKER_URL="${DOCKER_BROKER_URL/127.0.0.1/host.docker.internal}"
fi

docker run --rm \
  --add-host=host.docker.internal:host-gateway \
  -v "${PACT_DIR}:/pacts" \
  pactfoundation/pact-cli:latest \
  broker publish /pacts \
  --broker-base-url "${DOCKER_BROKER_URL}" \
  --consumer-app-version "${CONSUMER_VERSION}" \
  --branch "${CONSUMER_BRANCH}"

echo "Published pact files from ${PACT_DIR} to ${BROKER_URL}"
