#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC="${ROOT}/currency-rate-provider/src/main/java"
OUT="${ROOT}/currency-rate-provider/out"

mkdir -p "${OUT}"
javac --release 11 -d "${OUT}" $(find "${SRC}" -name "*.java")

java -cp "${OUT}" com.example.rateprovider.CurrencyRateProviderApplication "$@"
