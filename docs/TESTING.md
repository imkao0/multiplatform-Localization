# Testing

## Commands

```bash
./gradlew check                                   # everything, every target
./gradlew :LocCommon:desktopTest                  # fastest loop
./gradlew :LocCommon:testDebugUnitTest            # Android JVM
./gradlew :LocCommon:iosSimulatorArm64Test        # macOS host only
./gradlew :LocCommon:macosArm64Test
./gradlew -p locPlugin test                       # plugin
./gradlew -PwithSamples :samples:desktop:test     # recomposition proof
```

## What each suite proves

| Suite | Claim |
|---|---|
| `LocaleTagTest` | Grammar, normalisation, rejection |
| `LocaleFallbackTest` | 15 golden chains, computed from CLDR 49 |
| `FallbackTerminationTest` | Termination + acyclicity over the **whole** input domain |
| `LocaleMatcherTest` | Preference dominance, upward > downward, tie-breaks |
| `LocaleResolverTest` | Resolution order, fail-fast default |
| `PluralRulesTest` | Six categories, visible fractions, ru vs pl on 101 |
| `PluralOperandsTest` | `v/w/f/t` semantics, malformed input |
| `LocaleDirectionTest` | Region- and script-driven direction |
| `CatalogSetTest` | Fixture decode, per-key fallback, cross-language recomputation |
| `MessageFormatTest` | Substitution, reordering, strict argument checks |
| `LocalizationInjectionTest` | Override flow, missing-key policies, listener privacy |
| `TranslationValidatorTest` | Each validation rule **observed failing** |
| `FormatConformanceTest` | Canonical parity; display divergence reported to CSV |
| `PerfTripwireTest` | Catastrophic-regression tripwires (50× headroom) |
| `RecompositionTest` (sample) | Locale switch rewrites text without recreation |

## Adding a golden

1. Compute it from vendored data — never from memory.
2. If you cannot compute it, run the relevant `--report` and paste the observed rule into
   the PR description.
3. Name the test after the promise it pins (`traditionalChineseNeverFallsBackToSimplified`),
   not the mechanism.
4. If a golden fails later, the data or algorithm changed. Investigate; do not edit the
   expectation to get green.

## Guarding a guard

A CI check that has never been observed failing is not a guard. When adding one, break
the input deliberately, watch it fail, revert. Record that in the PR.
