#!/usr/bin/env bash
# Roda a suite de testes headless de todos os modulos (JUnit 5).
# Uso: ./tools/test.sh [argumentos extras do Maven]
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SETTINGS="${MVN_SETTINGS:-$ROOT/tools/settings.xml}"
cd "$ROOT"
exec mvn -s "$SETTINGS" -B -Djava.awt.headless=true test "$@"
