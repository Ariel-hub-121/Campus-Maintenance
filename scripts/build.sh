#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -n "${JAVA_HOME:-}" ]]; then JAVAC="$JAVA_HOME/bin/javac"; JAR="$JAVA_HOME/bin/jar"; else JAVAC=javac; JAR=jar; fi
# Remove stale .class files first, so a deleted or renamed source can never linger in the jar.
rm -rf build/classes build/test-classes
mkdir -p build/classes build/test-classes
find src/main/java -name '*.java' -print | LC_ALL=C sort > build/main-sources.txt
find src/test/java -name '*.java' -print | LC_ALL=C sort > build/test-sources.txt
"$JAVAC" --release 21 -encoding UTF-8 -d build/classes @build/main-sources.txt
"$JAVAC" --release 21 -encoding UTF-8 -cp build/classes -d build/test-classes @build/test-sources.txt
"$JAR" --create --file build/campus-maintenance-system.jar --main-class edu.campus.maintenance.app.Main -C build/classes .
echo 'BUILD_OK target=Java21 jar=build/campus-maintenance-system.jar'
