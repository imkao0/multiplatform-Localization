# AGENTS.md — read this before touching anything

Kotlin Multiplatform Localization SDK. Android · iOS · macOS · JVM desktop.
One deterministic engine for locale selection, CLDR fallback, plurals, and string serving.

## 0. Hard rules (violating these fails CI or breaks the contract)

1. **Never hand-edit generated files.** Regenerate instead. See §2.
2. **Never add platform imports to `commonMain`.** `java.*`, `javax.*`, `android.*`,
   `platform.*`, `kotlin.reflect.full` are forbidden. `python3 buildTools/checkPurity.py`
   enforces this. Platform code lives in `androidMain` / `appleMain` / `desktopMain`.
3. **Never "fix" CLDR-correct behaviour.** See §3 before changing any locale logic.
4. **Never change public API without `./gradlew apiDump` in the same PR.**
5. **Never squash or rebase-merge.** Merge commits only, titled
   `type(Scope): Summary (#N)`.
6. **Never claim verification you did not run.** If you could not run it, say so and record
   it in the PR description. This is the repo's most important cultural rule.
7. **Never implement a non-goal.** Non-goals: machine translation, translation-management
   UI/backend, styled/attributed text, RTL layout mirroring, bidi reordering, date/time
   formatting beyond platform formatters, calendar-relative time beyond weeks, OTA updates
   in core, ordinal plurals, XLIFF 2.0, watchOS/tvOS, iOS method swizzling. If a task
   requires one, stop and ask.
8. **Never add a dependency without recording the decision in the PR description.**
   The catalog lists exactly what is used.
9. **Never bump one toolchain component alone.** Gradle + Kotlin + AGP move together.
10. **Never pin a golden from memory.** Compute it from vendored data, or `--report` it
    and record the review.

## 1. Build and test

```bash
./gradlew check                      # all targets, all modules
./gradlew -p loc-gradle-plugin test  # plugin (JVM) tests
./gradlew :LocCommon:desktopTest     # fastest inner loop
./gradlew -PwithSamples :samples:desktop:test   # UI recomposition proof
./buildTools/verifyEnvironment.sh    # resolves every open VERIFY item
```

Apple targets require macOS. On Linux they disable themselves
(`kotlin.native.ignoreDisabledTargets=true`); that is expected, not a failure.

## 2. Generated files — regenerate, never edit

| File | Generator |
|---|---|
| `LocCommon/**/ParentLocales.kt` | `python3 cldr/generate.py` |
| `LocCommon/**/PluralRulesTable.kt` | `python3 cldr/generate_plurals.py` |
| `LocCommon/**/RtlLocales.kt` | `python3 cldr/generate_direction.py` |
| `loc-gradle-plugin/**/resources/plural-categories.json` | `python3 cldr/generate_plurals.py --categories` |
| `**/BundledCatalog.kt`, `**/L10n.kt` | `./gradlew compileCatalogs` |
| `LocCatalog/**/GoldenFixture.kt`, `LocCore/**/GoldenFixture.kt` | `./gradlew -p loc-gradle-plugin generateGoldenFixture` |
| `*/api/*.api` | `./gradlew apiDump` |

CI diffs every one of these. Hand-editing is always detected.

CLDR pin: `49.0.0` from `unicode-org/cldr-json` tag `49.0.0`. To bump, update the pin
in all three generators together and re-download the JSON files from the new tag.

## 3. Behaviours that look wrong but are correct

Do not change these. Each is pinned by a test computed from CLDR 49.

| Behaviour | Why |
|---|---|
| `zh-Hant → und`, not `zh` | Script isolation. Falling back to `zh` shows Simplified to Traditional users |
| `sr-Latn → und`, not `sr` | Same |
| `hi-Latn → en-IN` | Hinglish inherits Indian English, not Devanagari Hindi |
| `nb → no`, `nn → no` | Norwegian macrolanguage |
| `sd-IN` is LTR, `sd` is RTL | Region changes script (`sd-IN → sd-Deva-IN`) |
| `az-IR` is RTL, `az` is LTR | `az-IR → az-Arab-IR` |
| English `"1.0"` is OTHER, `"1"` is ONE | Plural rules read visible fraction digits (`v`) |
| Polish `101` is MANY, Russian `101` is ONE | Different rules, same number |
| `1.05` rounds to `1.0` | HALF_EVEN, not half-up |
| Map lookup precedes truncation | Otherwise `hi-Latn` and `nb` break |

If a test in this table fails, the data or the algorithm changed. Investigate; do not
adjust the expectation to make it green.

## 4. Definition of done

- [ ] Conventional commits, one logical change each
- [ ] `./gradlew check` green (or the failure explained and recorded)
- [ ] Purity, freshness, and `apiCheck` green
- [ ] Generated files regenerated, not edited
- [ ] Docs updated **in this PR** for any behaviour change
- [ ] New public throwing API carries `@Throws`
- [ ] Unverified claims recorded in the PR description

## 5. When to stop and ask

- The task requires a non-goal.
- Two recorded decisions conflict.
- A golden test disagrees with vendored data.
- You cannot run the verification the change needs.

Stopping with a precise question is a better outcome than a plausible guess.
