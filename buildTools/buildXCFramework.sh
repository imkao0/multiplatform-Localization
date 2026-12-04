#!/usr/bin/env bash
set -e

export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

cd "$REPO_ROOT"

echo "=== Building XCFrameworks for Localization SDK Modules ==="
./gradlew -PwithSamples :LocCommon:assembleLocCommonReleaseXCFramework
./gradlew -PwithSamples :LocCatalog:assembleLocCatalogReleaseXCFramework
./gradlew -PwithSamples :LocCore:assembleLocCoreReleaseXCFramework
./gradlew -PwithSamples :LocCompose:assembleLocComposeReleaseXCFramework

echo "=== XCFrameworks Built Successfully ==="
