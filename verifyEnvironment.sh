#!/usr/bin/env bash
set -e

export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home

echo "=== 1. Verifying Purity ==="
python3 buildTools/checkPurity.py

echo "=== 2. Verifying API Dumps (BCV) ==="
./gradlew --no-configuration-cache -PwithSamples apiCheck

echo "=== 3. Verifying Multiplatform Modules Build & Unit Tests ==="
./gradlew --no-configuration-cache -PwithSamples :LocCommon:desktopTest :LocCatalog:desktopTest :LocCore:desktopTest :LocCompose:check :LocRemote:desktopTest

echo "=== 4. Verifying Compose Desktop Sample Recomposition Proof ==="
./gradlew --no-configuration-cache -PwithSamples :samples:desktop:desktopTest

echo "=== All Environment Verifications PASSED Successfully ==="
