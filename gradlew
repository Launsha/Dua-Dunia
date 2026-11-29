#!/usr/bin/env sh

set -eu

APP_HOME="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
GRADLE_VERSION="8.7"
BOOTSTRAP_DIR="${HOME}/.gradle/bootstrap-gradle-${GRADLE_VERSION}"
GRADLE_BIN="${BOOTSTRAP_DIR}/gradle-${GRADLE_VERSION}/bin/gradle"

if [ -f "$WRAPPER_JAR" ]; then
  exec java -Xmx64m -Xms64m -jar "$WRAPPER_JAR" "$@"
fi

if [ ! -x "$GRADLE_BIN" ]; then
  mkdir -p "$BOOTSTRAP_DIR"
  ZIP_FILE="${BOOTSTRAP_DIR}/gradle-${GRADLE_VERSION}-bin.zip"
  echo "Downloading Gradle ${GRADLE_VERSION}..."
  curl -fsSL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "$ZIP_FILE"
  unzip -q -o "$ZIP_FILE" -d "$BOOTSTRAP_DIR"
  rm -f "$ZIP_FILE"
fi

exec "$GRADLE_BIN" "$@"
