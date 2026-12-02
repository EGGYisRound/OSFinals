#!/usr/bin/env bash
# Build script (Linux/macOS).  Usage:  ./build.sh        -> builds dist/RoundRobin-Simulator.jar
#                                      ./build.sh test   -> compiles and runs the Round Robin tests
set -euo pipefail
cd "$(dirname "$0")"

OUT=out
DIST=dist
JAR="$DIST/RoundRobin-Simulator.jar"

rm -rf "$OUT"
mkdir -p "$OUT" "$DIST"
find src -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -d "$OUT" @"$OUT/sources.txt"

if [ "${1:-}" = "test" ]; then
  mkdir -p "$OUT/test-classes"
  javac -encoding UTF-8 -cp "$OUT" -d "$OUT/test-classes" test/scheduler/RoundRobinTests.java
  java -cp "$OUT:$OUT/test-classes" scheduler.RoundRobinTests
  exit 0
fi

printf 'Main-Class: scheduler.App\n' > "$OUT/manifest.txt"
jar cfm "$JAR" "$OUT/manifest.txt" -C "$OUT" scheduler
echo "Built $JAR  (run with: java -jar $JAR)"
