#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC="${ROOT}/currency-rate-provider/src/main/java"
OUT="${ROOT}/currency-rate-provider/out"
LIBS="${ROOT}/libs"

mkdir -p "${OUT}"

CP="${OUT}"
if compgen -G "${LIBS}/*.jar" > /dev/null; then
  for jar in "${LIBS}"/*.jar; do
    CP="${CP}:${jar}"
  done
fi

javac --release 11 -cp "${CP}" -d "${OUT}" $(find "${SRC}" -name "*.java")

java -cp "${CP}" com.example.rateprovider.CurrencyRateProviderApplication "$@"
