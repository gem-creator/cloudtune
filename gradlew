#!/usr/bin/env bash
# CloudTune Gradle wrapper (bootstrap).
# Always uses Gradle 8.0 (pinned for compatibility with Android Gradle Plugin 8.1).
# Downloads it once into ~/.cloudtune-gradle if not already present.
set -euo pipefail

GRADLE_VERSION="8.0"
INSTALL_DIR="$HOME/.cloudtune-gradle"
GRADLE_BIN="$INSTALL_DIR/gradle-${GRADLE_VERSION}/bin/gradle"
DOWNLOAD_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"

if [[ ! -x "$GRADLE_BIN" ]]; then
  echo "Gradle ${GRADLE_VERSION} not found; downloading..." >&2
  mkdir -p "$INSTALL_DIR"
  TMPZIP="$(mktemp)"
  curl -fsSL --max-time 300 "$DOWNLOAD_URL" -o "$TMPZIP"
  unzip -q -o "$TMPZIP" -d "$INSTALL_DIR"
  rm -f "$TMPZIP"
fi

exec "$GRADLE_BIN" "$@"
