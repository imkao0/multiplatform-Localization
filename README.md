# Localization SDK

Core KMP localization engine for the Localization SDK. This repository contains the centralized,
deterministic localization codebase, implemented using Kotlin Multiplatform (KMP) to support Android,
iOS, macOS, and JVM Desktop.

## Overview

The Localization SDK provides a single, pure Kotlin decision engine for locale selection, CLDR parent
fallback, plural categories, and string serving. It eliminates platform-level localization divergences
(where Android, iOS, and JVM pick different locales or evaluate plurals differently for the same user)
by enforcing deterministic CLDR rules and binary-compiled string catalogs.

## Main Modules

This repository is structured into four main modules:

### 1. LocCompose

**Description**:
The LocCompose module integrates the SDK with Compose Multiplatform. It exposes `LocalizationProvider`,
`localizedString`, and `localizedPlural` for reactive UI recomposition on locale switch.

**Key Features**:

- Declarative Compose Multiplatform integration
- Instant UI recomposition on locale change
- Transitively includes `LocCore`, `LocCatalog`, and `LocCommon`

### 2. LocCore

**Description**:
The LocCore module is the main facade for standard Kotlin and KMP consumers. It exposes
`LocalizationInjection` and `StringsManager` for locale selection, plural resolution, and string serving.

**Key Features**:

- Single initialization entry point (`LocalizationInjection.initialize`)
- CLDR 49 parent fallback with script isolation
- Six-category plural engine (`ZERO`, `ONE`, `TWO`, `FEW`, `MANY`, `OTHER`)
- Transitively includes `LocCatalog` and `LocCommon`

### 3. LocRemote

**Description**:
The LocRemote module is an optional overlay that loads remote (OTA) translation catalogs on top of the
bundled ones.

**Key Features**:

- Optional dependency — not required for local-only usage
- Ktor-based client for Android, iOS, and Desktop

### 4. locPlugin

**Description**:
The locPlugin module is a Gradle plugin that validates translations, generates typed `L10n` accessors,
and compiles `strings.xml` into binary CBOR catalogs at build time.

**Key Features**:

- `strings.xml` → compiled catalog + typed accessors codegen
- Placeholder validation (`%1$s`) and XLIFF 1.2 import/export
- Pseudo-locales (`en-XA`, `ar-XB`) for layout and RTL testing

## Installation

### Android

#### Step 1

Add the JitPack repository to your `settings.gradle.kts`:

```kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

#### Step 2

Add the dependency to your `build.gradle.kts`:

```kts
// For Compose Multiplatform projects (includes LocCore, LocCatalog, LocCommon):
implementation("com.github.imkao0:LocCompose:{tag}")

// OR for standard Kotlin / KMP projects without Compose:
// implementation("com.github.imkao0:LocCore:{tag}")
```

### iOS

For iOS, the SDK is provided as an XCFramework. Build it with:

```bash
./buildTools/buildXCFramework.sh
```

The frameworks are written to `build/XCFrameworks/release/`. `Package.swift` already declares `LocCore`
as a binary target pointing at that path, so the package resolves once the framework exists.

## Getting Started

Initialize the SDK container once at application startup:

```kotlin
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccore.LocalizationInjection
import com.localization.sdk.generated.BundledCatalog
import com.localization.sdk.generated.L10n

val container = LocalizationInjection.initialize(
    catalogSet = BundledCatalog.INSTANCE,
    defaultLocale = LocaleTag.parse("en")
)

val welcomeText = container.stringsManager.getString(L10n.welcome)
val fileText = container.stringsManager.getPlural(L10n.filesSelected, count = 21, 21)
```

For Compose Multiplatform UI, wrap your top-level composable:

```kotlin
@Composable
fun AppUI() {
    LocalizationProvider {
        Text(text = localizedString(L10n.welcome))
        Text(text = localizedPlural(L10n.filesSelected, count = 5, 5))
    }
}
```

## Release Process

Releases are cut from version tags (`x.y.z`). JitPack builds the artifacts automatically on tag push.

To verify a release locally and produce the Apple XCFrameworks:

```bash
./buildTools/buildRelease.sh <version>
```

Then push the tag to trigger the JitPack build:

```bash
git tag <version> && git push origin <version>
```

## Contributing

If you see a bug or an enhanceable point, feel free to create an issue so we can discuss it. Please don't
open a merge request before creating an issue.

## License

This project is licensed under the Apache License, Version 2.0. See the [LICENSE](LICENSE) file for details.
