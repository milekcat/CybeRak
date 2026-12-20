#!/usr/bin/env bash
set -euo pipefail
echo "[RAKOVAR] Building Debug APK..."
./gradlew :app:assembleDebug :app:testDebugUnitTest
echo "[RAKOVAR] Debug APK: app/build/outputs/apk/debug/app-debug.apk"
