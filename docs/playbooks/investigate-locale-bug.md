# Investigate a locale bug

Reproduce in this order — the answer is almost always in step 1 or 2.

```kotlin
LocaleTag.parseOrNull(input)                 // 1. did it parse? extensions are rejected
LocaleFallback.chainFor(tag).map { it.tag }  // 2. is the chain what you expect?
LocaleMatcher.bestMatch(prefs, supported)    // 3. selection
LocaleResolver.resolve(...)                  // 4. resolution order
LocaleDirection.of(tag)                      // 5. direction
PluralRules.categoryFor(tag, operands)       // 6. category — check v/w/t
```

Before changing anything, read `AGENTS.md` §3. Most "bugs" here are CLDR-correct
behaviour: script isolation, cross-language fallback, region-driven direction, visible
fraction digits.

If it is a real bug: add a failing golden computed from vendored data **first**, then fix.
