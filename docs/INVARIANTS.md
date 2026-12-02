# Invariants

Each row is mechanically enforced. If you break one, CI tells you which.

| # | Invariant | Enforcement |
|---|---|---|
| I1 | `commonMain` contains no platform code, no reflection | `buildTools/checkPurity.py` |
| I2 | Generated tables match vendored data | `cldr/generate*.py --check` |
| I3 | Golden catalog fixture matches the plugin's compiler | `generateGoldenFixture` + `git diff --exit-code` |
| I4 | Public API matches committed dumps | `./gradlew apiCheck` |
| I5 | Every fallback chain terminates at Root, no cycles | `FallbackTerminationTest` (exhaustive) |
| I6 | Every vendored plural rule parses | generation fails loudly |
| I7 | Key parity, placeholder parity, plural coverage across locales | `validateTranslations` |
| I8 | Commit and PR titles are Conventional Commits | `semantic-commit.yml` |
| I9 | Merges preserve branch atoms | repo setting: merge commits only |
| I10 | Artifacts stay under budget | `checkArtifactSize` |
| I11 | Locale decisions are identical on all targets | pure `commonMain` + shared tests |
| I12 | `FormattedNumber.canonical` is identical on all targets | `FormatConformanceTest` |
| I13 | Hardcoded UI string count never grows | `inventoryStrings` ratchet |
| I14 | Every public throwing API carries `@Throws` | review checklist (not yet automated) |

## Not yet enforced (known gaps)

- Apple/klib ABI (guarded by XCFramework build + Swift sample compile instead).
- Wall-clock performance (shared CI runners are too noisy; tripwires only).
- I14 is a review rule; automating it is a welcome contribution.
