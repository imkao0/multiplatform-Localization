#!/usr/bin/env bash
set -e

echo "=== 1. Verifying Purity ==="
python3 buildTools/checkPurity.py

echo "=== 2. Verifying API Dumps (BCV) ==="
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home ./gradlew apiCheck

echo "=== 3. Verifying Multiplatform Modules Build & Unit Tests ==="
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home ./gradlew :LocCommon:desktopTest :LocCatalog:desktopTest :LocCore:desktopTest :LocCompose:check :LocRemote:desktopTest

echo "=== 4. Verifying Compose Desktop Sample Recomposition Proof ==="
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home ./gradlew -PwithSamples :samples:desktop:desktopTest

echo "=== All Environment Verifications PASSED Successfully ==="
