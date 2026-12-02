# multiplatform-Localization Architecture Plan

## Architecture Overview

`multiplatform-Localization` is a Kotlin Multiplatform (KMP) localization SDK designed according to house architecture standards.

### Modules

- **`LocCommon`**: Pure Kotlin foundation.
  - BCP-47 language tag model & parser
  - Fallback engine (`fr-CH` -> `fr` -> `root`)
  - Plural category evaluator (zero, one, two, few, many, other)
  - Catalog contract interfaces (`LocalizationCatalog`, `StringResourceKey`)
  - Dependencies: `kotlinx-datetime`, `kotlinx-serialization` only.

- **`LocCatalog`**: Compiled-catalog runtime.
  - In-memory catalog lookup table
  - Snapshotting & cache management
  - Persistence & loading ports

- **`LocRemote`**: Optional OTA translation overlay module.
  - Remote fetching via Ktor Client
  - Dynamic overlay updating

- **`LocCore`**: Core SDK Facade.
  - `LocalizationInjection` (service locator/container)
  - `LocaleManager` & `StringsManager`
  - Re-exports `LocCommon` contracts via `api(LocCommon)`

- **`LocCompose`**: Optional Compose Multiplatform integration.
  - `CompositionLocal` providers
  - Recomposition triggers on locale change

- **`loc-gradle-plugin`**: Compile-time tooling.
  - Codegen for type-safe string keys
  - Translation completeness validation tasks

- **`buildTools`**: Composite build convention plugins (`com.localization.sdk`).

- **`cldr`**: Pinned CLDR JSON dataset & generator scripts.

- **`samples`**: Minimal smoke test applications for Android, iOS, and Desktop.
