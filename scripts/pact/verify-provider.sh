#!/usr/bin/env bash
set -euo pipefail

BROKER_URL="${PACT_BROKER_BASE_URL:-http://localhost:9292}"
PROVIDER_VERSION="${PACT_PROVIDER_VERSION:-local-dev}"
PROVIDER_TAG="${PACT_PROVIDER_TAG:-main}"

mvn -pl currency-rate-provider test \
  -Dpactbroker.url="${BROKER_URL}" \
  -Dpact.verifier.publishResults=true \
  -Dpact.provider.version="${PROVIDER_VERSION}" \
  -Dpact.provider.tag="${PROVIDER_TAG}"
