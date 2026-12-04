# Operational Playbooks

Step-by-step operational recipes for common tasks. Every playbook ends with a verification step.
If a playbook and [AGENTS.md](../AGENTS.md) disagree, `AGENTS.md` is canonical.

---

## 1. Add a Language

1. `mkdir -p l10n/values-sw` and copy `values/strings.xml` as the template.
2. Translate. Keep every `%1$s` / `%2$d` token; reordering is fine, deletion is not.
3. Provide the plural categories **that language** requires — not English's two.
   `python3 cldr/generate_plurals.py --report sw` shows the rules.
4. `./gradlew validateTranslations` — fix every reported problem.
5. Add the tag to `supportedLocales` in the app's `LocalizationInjection`.
6. `./buildTools/verifyEnvironment.sh`. Commit as `feat(L10n): Add Swahili translations`.

*Rule: No code change beyond step 5. Never write `if (language == "sw")`.*

---

## 2. Add a String Key

1. Add to `l10n/values/strings.xml`. Use positional args (`%1$s`), never `%s`.
2. Add a preceding XML comment if translators need context — it exports as an XLIFF note.
3. Add to every other locale, or set `missingKeysPolicy = WARN` and record the gap.
4. `./gradlew compileCatalogs` regenerates `L10n`.
5. Use `localizedString(L10n.newKey)` in the UI.
6. Commit the source XML and the regenerated accessors together.

*Rule: Never hand-edit `L10n.kt`.*

---

## 3. Change Public API

1. Open an issue describing consumer impact. Two approvals required.
2. Make the change. Every public throwing function gets `@Throws`.
3. `./gradlew apiCheck` — expect red. That is the guard working.
4. `./gradlew apiDump`. **Read the diff.** Confirm no `internal` leaked (`ParentLocales`, `PluralRulesTable`, `RtlLocales`, `MessageFormat`, `CompiledCatalog`, `CatalogBundle` must never appear).
5. Deprecations: `WARNING` one minor, `ERROR` the next, removal only at a major. Use `ReplaceWith`.
6. Commit code + dumps + `CHANGELOG.md` together.

---

## 4. Bump CLDR Data

See [DATA-PROVENANCE.md](DATA-PROVENANCE.md#bump-runbook).

---

## 5. Bump the Toolchain

Gradle, Kotlin and AGP are one compatibility matrix. Bump them in **one commit** — splitting produces commits that do not build, which destroys bisectability.

1. Check the reference project's pinned combination; prefer a proven matrix.
2. `./gradlew wrapper --gradle-version X --gradle-distribution-sha256-sum <sha>` then `./gradlew wrapper` again.
3. Update `gradle/libs.versions.toml`: kotlin, agp, coroutines, serialization, compose, BCV — verify each pairing.
4. `./buildTools/verifyEnvironment.sh`.
5. `chore: Bump Gradle to X, Kotlin to Y and AGP to Z`.

---

## 6. Fix a CI Failure

| Failure | Cause | Fix |
|---|---|---|
| `semantic-commit` | Non-conventional title or commit | Reword; see `CONTRIBUTING.md` |
| `checkPurity` | Platform import in `commonMain` | Move to a source set; inject a port |
| `generate*.py --check` | Generated file edited or data changed | Regenerate; never hand-edit |
| `apiCheck` | Public API changed | `apiDump` + review, or revert the leak |
| `validateTranslations` | Missing key / placeholder / plural category | Fix the translation, not the validator |
| `PerfTripwireTest` | Performance regression | Profile before touching the bound |

*Rule: Never make a guard green by weakening the guard.*

---

## 7. Adopt an Existing Android App

```kotlin
localization {
    legacySourceDirectories.from(layout.projectDirectory.dir("src/main/res"))
    includeKeyPattern.set("(welcome|files|transfer).*")
    defaultLocale.set("en")
}
```

1. Existing `res/values*/strings.xml` is already canonical. Qualifier normalisation handles `es-rMX`, `b+zh+Hant+TW`, and legacy `iw`/`in`/`ji`.
2. `./gradlew inventoryStrings` → ranked work queue. It never rewrites source.
3. Set `maxHardcodedStrings` to today's count. The number may only decrease.
4. Migrate one screen: `LocalizationProvider` + `localizedString`.
5. Wire `AndroidResourceStringSource` so unmigrated keys still resolve.
6. At zero: delete the adapter and the legacy config.

---

## 8. Investigate a Locale Bug

Reproduce in this order:

```kotlin
LocaleTag.parseOrNull(input)                 // 1. did it parse?
LocaleFallback.chainFor(tag).map { it.tag }  // 2. is the chain expected?
LocaleMatcher.bestMatch(prefs, supported)    // 3. selection
LocaleResolver.resolve(...)                  // 4. resolution order
LocaleDirection.of(tag)                      // 5. direction
PluralRules.categoryFor(tag, operands)       // 6. category — check v/w/t
```

Before changing anything, read `AGENTS.md` §3. Most "bugs" are CLDR-correct behaviour: script isolation, cross-language fallback, region-driven direction, visible fraction digits.
