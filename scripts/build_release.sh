#!/usr/bin/env bash
set -euo pipefail
: "${RAKOVAR_KEYSTORE_PATH:?Set RAKOVAR_KEYSTORE_PATH to your local release keystore (.jks)}"
: "${RAKOVAR_KEY_ALIAS:?Set RAKOVAR_KEY_ALIAS}"
echo "[RAKOVAR] Building Release APK & AAB..."
./gradlew :app:assembleRelease :app:bundleRelease
echo "[RAKOVAR] Unsigned/signed artifacts in app/build/outputs/apk/release/ and app/build/outputs/bundle/release/"
