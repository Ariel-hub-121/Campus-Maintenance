#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash scripts/build.sh
if [[ -n "${JAVA_HOME:-}" ]]; then JAVA="$JAVA_HOME/bin/java"; else JAVA=java; fi
if [[ "${OS:-}" == "Windows_NT" ]]; then CLASSPATH='build/classes;build/test-classes'; else CLASSPATH='build/classes:build/test-classes'; fi
"$JAVA" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Djava.awt.headless=true -cp "$CLASSPATH" edu.campus.maintenance.test.AllTests
"$JAVA" -jar build/campus-maintenance-system.jar --check
