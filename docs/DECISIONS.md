# Decision register

Status: **A** accepted · **S** superseded · **D** deferred

Changing an accepted decision requires an issue, two approvals, and an updated entry here.

| ADR | Status | Decision | Rejected alternative |
|---|---|---|---|
| 001 | A | One engine in `commonMain`; `expect/actual` only at the edges; SKIE for Swift | Per-platform wrappers around `NSLocalizedString` / Android resources / `ResourceBundle` — three subtly different behaviours |
| 002 | A | BCP-47 model + CLDR `parentLocales` fallback; naive truncation banned | `substringBefore('-')` — shows Simplified Chinese to `zh-Hant` users |
| 003 | A | Android `strings.xml` in → compiled CBOR catalog + typed accessors out | Runtime XML parsing; JSON/ARB as canonical (breaks translator tooling) |
| 004 | A | CLDR plural rules in common code, all six categories | Android `getQuantityString` (absent on Apple/JVM); JVM `ChoiceFormat` (not CLDR) |
| 005 | A | Immutable catalog snapshot; atomic locale swap; documented threading | Activity recreation / bundle swapping |
| 006 | A | Persistence is a port; platform defaults; single-writer rule | Adding `multiplatform-settings` (dependency creep) |
| 007 | A | Strings ≠ formatting; `%d` is plain decimal | Locale-grouping inside patterns (reintroduces divergence) |
| 008 | A | Gradle plugin is the leverage: validate / generate / XLIFF / pseudo-locale | Relying on review vigilance across many contributors |
| 009 | D | OTA updates: designed, deferred to a separate `LocRemote` artifact | Shipping a network dependency in core at 1.0 |
| 010 | A | `explicitApi` + BCV + SemVer; catalog schema versioning; budgets in CI | Retrofitting visibility onto a published API |
| 011 | A | Formatting delegates to platform ICU/Foundation/java.text **using our resolved locale**; canonical parity is contract, display parity is not | Vendoring CLDR number/date patterns (megabytes, reimplementing ICU) |
| 012 | A | XLIFF 1.2; placeholders as protected `<x/>`; partial deliveries first-class | XLIFF 2.0 (uneven tool support) |
| 013 | A | Direction is a decision (common code, vendored); bidi reordering is the renderer's job; mirroring is the app's job | `TextUtils.getLayoutDirectionFromLocale` / `NSLocale.characterDirection` — platforms disagree |
| 014 | A | Publish the Android release via `androidTarget { publishLibraryVariants("release") }` (+ AGP `singleVariant`/`withSourcesJar`); artifact lands as `<Module>-android` | `android.publishing.singleVariant` alone — selects the AGP variant but creates no `MavenPublication`, so no publish task or AAR is produced |

## Corrections on the record

- **ADR-002** originally claimed `zh-Hant-TW → zh-Hant → zh`. Vendored CLDR 49 proved
  `zh-Hant → und`. Corrected in commit 43. Data beats the plan.
- **ADR-001** was under-delivered in Session 5: the facade took a platform token, making
  it unconstructible from common tests. Replaced with ports + platform factories
  (commits 134–140).
- **`LocCatalog` visibility** moved from `implementation` to `api` when the facade began
  exposing `CatalogSet` publicly (commit 118). The dependency rule follows the API.
