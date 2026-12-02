# multiplatform-Localization

Core KMP localization SDK.

## Modules

- `LocCommon`: Pure Kotlin BCP-47 language tag parsing, fallback engine, plural contracts, and CLDR rules.
- `LocCatalog`: Compiled-catalog loader, lookup runtime, snapshotting, and persistence ports.
- `LocRemote`: Optional artifact for OTA (Over-The-Air) translation overlay fetching via Ktor Client.
- `LocCore`: Core facade (`LocalizationInjection`, `LocaleManager`, `StringsManager`).
- `LocCompose`: Optional Compose Multiplatform integration (`CompositionLocalProvider`).
- `loc-gradle-plugin`: Gradle plugin for compile-time key code generation and translation validation.
