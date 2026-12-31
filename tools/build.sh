#!/usr/bin/env bash
# Build completo: clean verify (testes + package + shade + JarContentTest) e checagem do JAR.
# Uso: ./tools/build.sh [argumentos extras do Maven]
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SETTINGS="${MVN_SETTINGS:-$ROOT/tools/settings.xml}"
cd "$ROOT"
mvn -s "$SETTINGS" -B -Djava.awt.headless=true clean verify "$@"

# A versao do parent e a primeira <version> do pom; o JAR tem caminho deterministico
# (evita pegar "o primeiro JAR" de um glob quando coexistirem versoes antigas em target/).
VERSION="$(sed -n 's|^[[:space:]]*<version>\([^<]*\)</version>.*|\1|p' "$ROOT/pom.xml" | head -1)"
if [[ -z "$VERSION" ]]; then
  echo "ERRO: nao foi possivel ler a versao do pom.xml do projeto" >&2
  exit 1
fi
JAR="$ROOT/corsarios-plugin/target/plugin-corsarios-$VERSION.jar"
if [[ ! -f "$JAR" ]]; then
  echo "ERRO: JAR do plugin nao encontrado: $JAR" >&2
  exit 1
fi
echo "==> JAR do plugin: $JAR"
echo "OK: build e JarContentTest concluidos."
