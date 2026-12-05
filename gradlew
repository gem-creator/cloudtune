#!/usr/bin/env bash
# CloudTune Gradle wrapper (bootstrap).
# Uses `gradle` on PATH if available; otherwise downloads Gradle 8.0 once into ~/.cloudtune-gradle.
set -euo pipefail

GRADLE_VERSION="8.0"
INSTALL_DIR="$HOME/.cloudtune-gradle"
GRADLE_BIN="$INSTALL_DIR/gradle-${GRADLE_VERSION}/bin/gradle"
DOWNLOAD_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"

# 1) Use system gradle if present
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi

# 2) Use previously downloaded gradle
if [[ -x "$GRADLE_BIN" ]]; then
  exec "$GRADLE_BIN" "$@"
fi

# 3) Download and bootstrap
echo "Gradle not found on PATH; downloading Gradle ${GRADLE_VERSION}..." >&2
mkdir -p "$INSTALL_DIR"
TMPZIP="$(mktemp)"
curl -fsSL --max-time 300 "$DOWNLOAD_URL" -o "$TMPZIP"
unzip -q -o "$TMPZIP" -d "$INSTALL_DIR"
rm -f "$TMPZIP"
exec "$GRADLE_BIN" "$@"
