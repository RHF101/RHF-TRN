#!/usr/bin/env sh
set -eu

VERSION="8.9"
BASE="${TMPDIR:-/tmp}/gradle-rhf-$VERSION"
DIST="$BASE/gradle-$VERSION"

if [ ! -x "$DIST/bin/gradle" ]; then
  mkdir -p "$BASE"
  curl -fsSL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$BASE/gradle.zip"
  unzip -q -o "$BASE/gradle.zip" -d "$BASE"
fi

exec "$DIST/bin/gradle" "$@"
