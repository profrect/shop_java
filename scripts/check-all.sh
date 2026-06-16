#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
export JAVA_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
export PATH="/opt/homebrew/opt/node@22/bin:$JAVA_HOME/bin:$PATH"

(cd "$ROOT_DIR/backend" && mvn -q -DskipTests package)
(cd "$ROOT_DIR/web" && npm run build)
(cd "$ROOT_DIR/admin" && npm run build)