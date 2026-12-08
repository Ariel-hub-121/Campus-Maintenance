#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! -f build/campus-maintenance-system.jar ]]; then bash scripts/build.sh; fi
if [[ -n "${JAVA_HOME:-}" ]]; then JAVA="$JAVA_HOME/bin/java"; else JAVA=java; fi
"$JAVA" -jar build/campus-maintenance-system.jar "$@"
