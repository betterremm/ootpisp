#!/bin/bash
# Preferred way to run: Gradle puts JavaFX on the module-path (no unnamed-module warning).
set -e
cd "$(dirname "$0")"
./gradlew run "$@"
