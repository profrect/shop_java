#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../admin"
export PATH="/opt/homebrew/opt/node@22/bin:$PATH"

npm run dev