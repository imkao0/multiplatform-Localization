# Kotlin Multiplatform Localization SDK

> **One deterministic engine for locale selection, CLDR fallback, plurals, and string serving across Android, iOS, macOS, and JVM Desktop.**

[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-blue.svg?logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
[![JitPack](https://jitpack.io/v/imkao0/multiplatform-Localization.svg)](https://jitpack.io/#imkao0/multiplatform-Localization)
[![License](https://img.shields.io/badge/License-Apache_2.0-green.svg)](LICENSE)
[![SemVer](https://img.shields.io/badge/Version-1.0.0-orange.svg)](docs/RELEASE.md)

---

## Overview

The **Localization SDK** provides a single, pure Kotlin decision engine for multiplatform applications. It eliminates platform-level localization divergences (where Android, iOS, and JVM pick different locales or evaluate plurals differently for the same user) by enforcing deterministic CLDR 49 rules, script isolation, and binary-compiled string catalogs.

---

## Key Features

- 🎯 **Pure Multiplatform Core (`commonMain`)**: Zero platform imports (`java.*`, `android.*`, `platform.*`), zero reflection, and zero runtime IO in decision logic.
- 🌐 **CLDR 49 Parent Fallback**: Correct parent locale chain resolution with script isolation (`zh-Hant -> und`, `sr-Latn -> und`, `hi-Latn -> en-IN`, `pt-MZ -> pt-PT`).
- 🔢 **CLDR Plural Category Engine**: Full 6-category plural evaluator (`ZERO`, `ONE`, `TWO`, `FEW`, `MANY`, `OTHER`) preserving visible decimal fraction digits ($v$).
- 📦 **Binary CBOR Catalog Runtime**: Parses Android `strings.xml` at compile-time via Gradle plugin, encodes into chunked Base64 embedded catalogs, and serves strings with zero startup IO.
- 🎨 **Declarative Compose Multiplatform**: `@Composable` integration (`LocalizationProvider`, `localizedString`, `localizedPlural`) with instant, reactive UI recomposition on locale switch.
- 🌉 **Strangler App Migration**: `AndroidResourceStringSource` bridge allowing existing Android apps to adopt the SDK incrementally with an unmigrated string ratchet (`inventoryStrings`).
- 📐 **Bidi & Layout Direction**: Region/script-driven text direction (`LTR` vs `RTL`) and pseudo-locales (`en-XA` layout expansion & `ar-XB` RTL testing).

---

## Architecture & Modules

| Module | Coordinate | Included Transitively | Description |
|---|---|---|---|
| **`LocCompose`** | `com.github.imkao0.multiplatform-Localization:LocCompose` | **`LocCore` + `LocCatalog` + `LocCommon`** | Umbrella dependency for Compose Multiplatform apps (`LocalizationProvider`, `localizedString`). |
| **`LocCore`** | `com.github.imkao0.multiplatform-Localization:LocCore` | **`LocCatalog` + `LocCommon`** | Umbrella dependency for Standard Kotlin / KMP apps (`LocalizationInjection`, `StringsManager`). |
| **`LocRemote`** | `com.github.imkao0.multiplatform-Localization:LocRemote` | (Optional) | Optional OTA (Over-The-Air) remote translation overlay loader. |
| **`locPlugin`** | `com.github.imkao0.localization` | N/A (Gradle Plugin) | Gradle plugin for XML qualification, translation validation (`%1$s`), and `L10n.kt` codegen. |

---

## Installation & Setup

### 1. Add Repository & Dependency

In your `settings.gradle.kts`, add the **JitPack** repository:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

In your app's `build.gradle.kts`, include the single umbrella dependency matching your project type:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            // For Compose Multiplatform projects (Transitively includes LocCore, LocCatalog, and LocCommon):
            implementation("com.github.imkao0.multiplatform-Localization:LocCompose:1.0.0")

            // OR for Standard Kotlin / KMP projects without Compose:
            // implementation("com.github.imkao0.multiplatform-Localization:LocCore:1.0.0")
        }
    }
}
```

### 2. Initialization & Usage

Initialize the SDK container once at application startup:

```kotlin
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccore.LocalizationInjection
import com.localization.sdk.generated.BundledCatalog
import com.localization.sdk.generated.L10n

// Initialize container
val container = LocalizationInjection.initialize(
    catalogSet = BundledCatalog.INSTANCE,
    defaultLocale = LocaleTag.parse("en")
)

// Standard Kotlin usage
val welcomeText = container.stringsManager.getString(L10n.welcome)
val fileText = container.stringsManager.getPlural(L10n.filesSelected, count = 21, 21)
```

### 3. Compose Multiplatform UI

Wrap your top-level Composable in `LocalizationProvider`:

```kotlin
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import com.localization.sdk.loccompose.LocalizationProvider
import com.localization.sdk.loccompose.localizedString
import com.localization.sdk.loccompose.localizedPlural
import com.localization.sdk.generated.L10n

@Composable
fun AppUI() {
    LocalizationProvider {
        Text(text = localizedString(L10n.welcome))
        Text(text = localizedPlural(L10n.filesSelected, count = 5, 5))
    }
}
```

---

## Documentation Index

- [AGENTS.md](AGENTS.md) — Repo hard rules, definition of done, and pinned CLDR behaviors.
- [ARCHITECTURE.md](ARCHITECTURE.md) — Module hierarchy, target matrix, and data flow.
- [CONTRIBUTING.md](CONTRIBUTING.md) — Contribution workflow, Conventional Commits, and merge commit policies.
- [SECURITY.md](SECURITY.md) — Hardened XML parsing rules, privacy guarantees, and secret management.
- [INVARIANTS.md](docs/INVARIANTS.md) — Mechanically enforced invariants (I1–I14).
- [DECISIONS.md](docs/DECISIONS.md) — Architectural decision record (ADR-001…013).
- [TESTING.md](docs/TESTING.md) — Test suites, golden calculation rules, and guard verification.
- [DATA-PROVENANCE.md](docs/DATA-PROVENANCE.md) — Vendored CLDR 49 data provenance and bump runbook.
- [RELEASE.md](docs/RELEASE.md) — Versioning policies and release runbook.
- [PLAYBOOKS.md](docs/PLAYBOOKS.md) — Step-by-step recipes for language additions, API changes, CI fixes, and app adoption.

---

## License

This project is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
