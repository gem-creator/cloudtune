#!/usr/bin/env bash
# Gradle wrapper startup script for CloudTune.
# Requires the `gradle` command on PATH (provided by CI via setup-gradle).
set -e

APP_NAME="Gradle"
APP_BASE_NAME=$(basename "$0")

if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
else
  echo "ERROR: 'gradle' command not found on PATH." >&2
  echo "Install Gradle or run this project via GitHub Actions (see .github/workflows/build.yml)." >&2
  exit 1
fi
