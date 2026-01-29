#!/usr/bin/env bash
set -euo pipefail

# Runs SQL checks and app smoke tests in one go.

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

# Optional: ORACLE_CONNECT for Oracle checks
# Optional: BASE_URL / APP_USER / APP_PASSWORD for smoke

./verify/run_checks.sh
./verify/smoke.sh

echo "Verification complete. See verify/results/."
