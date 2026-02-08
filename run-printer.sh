#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC="${ROOT}/rate-printer/src/main/java"
OUT="${ROOT}/rate-printer/out"

mkdir -p "${OUT}"
javac --release 11 -d "${OUT}" $(find "${SRC}" -name "*.java")

java -cp "${OUT}" com.example.rateprinter.RatePrinterApplication "$@"
