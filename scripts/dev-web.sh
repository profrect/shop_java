#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../web"
export PATH="/opt/homebrew/opt/node@22/bin:$PATH"

npm run dev