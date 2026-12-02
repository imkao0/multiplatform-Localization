# Architecture

## Modules

| Module | Contains | Depends on |
|---|---|---|
| `LocCommon` | `LocaleTag`, `LocaleFallback`, `LocaleMatcher`, `LocaleResolver`, `PluralRules`, `PluralOperands`, `LocaleDirection`, vendored CLDR tables | stdlib only |
| `LocCatalog` | `CatalogSet`, `StringKey`, `PluralKey`, CBOR decoding, per-key lookup | `LocCommon` (api), kotlinx-serialization-cbor |
| `LocCore` | `LocalizationInjection`, `LocaleManager`, `StringsManager`, formatting, ports, platform adapters | `LocCommon` (api), `LocCatalog` (api) |
| `LocCompose` | `LocalizationProvider`, `localizedString`, `localizedPlural` | `LocCore` (api), compose **runtime** only |

Included builds: `buildTools` (internal conventions, never published),
`locPlugin` (product tooling, published as `com.infomaniak.localization`).

**Dependency rule:** contracts are `api`, engines are `implementation` — unless the
engine's types appear in a public signature, in which case they are `api` (see the
`LocCatalog` correction in `docs/DECISIONS.md`).

**`locPlugin` must never depend on a KMP module.** It is an included build; a dependency
back onto `LocCatalog` would be a cycle between builds. Plugin and runtime each own their
schema classes; the committed golden fixture is the contract that keeps them honest.

## Targets

`androidTarget` (minSdk 24, compileSdk 36) · `iosX64` · `iosArm64` · `iosSimulatorArm64` ·
`macosX64` · `macosArm64` · `jvm("desktop")`. JDK 17.

## Data flow

```
l10n/values*/strings.xml  (+ legacy res/ via legacySourceDirectories)
        │  locPlugin: parse → normalize qualifiers → merge → validate
        ▼
   CBOR bundle (schema v1) ──► Base64 chunks ──► BundledCatalog.kt + L10n.kt
        │
        ▼  runtime
   CatalogSet ──► StringsManager ──► MessageFormat ──► UI
        ▲              ▲
        │              └── LocaleManager ◄── LocaleResolver ◄── LocaleMatcher
   LocaleFallback.chainFor(tag)                  ▲                    ▲
        ▲                                  SystemLocaleProvider  LocalePreferenceStore
   vendored CLDR 49                        (platform actuals)    (platform actuals)
```

## Lookup precedence (single most important behaviour)

1. Requested locale's CLDR chain
2. Default locale's CLDR chain
3. `StringSource` (migration fallback, optional)
4. Missing-key policy: `SENTINEL` or `THROW`, plus a privacy-safe event

Plural categories are **recomputed at each chain step** — if `ru` lacks the key and we
reach `en`, count 5 selects English OTHER, not Russian MANY.

## Threading

`LocaleManager.setOverride` / `refresh`: main thread, single writer. Emissions are
synchronous on the calling thread. All reads are safe from any thread. Every catalog and
engine object is immutable.
