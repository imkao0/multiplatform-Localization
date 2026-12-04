#!/usr/bin/env bash
set -e

export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

VERSION="${1:-1.0.0}"

cd "$REPO_ROOT"

echo "=== Building Localization SDK Release v$VERSION ==="

python3 buildTools/checkPurity.py
./gradlew --no-configuration-cache -PwithSamples apiCheck
./gradlew --no-configuration-cache -PwithSamples -Pcore.version="$VERSION" publishToMavenLocal
./buildTools/buildXCFramework.sh

echo "=== Release Build v$VERSION Completed Successfully ==="
