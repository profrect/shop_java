#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../backend"
export JAVA_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

mvn spring-boot:run