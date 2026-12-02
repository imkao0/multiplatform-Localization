# Vendored data

**Pin: CLDR 49 · Unicode 16.0.0 · tag `49.0.0` · `unicode-org/cldr-json`**

The JSON distribution moved. `unicode-cldr/cldr-core` froze at CLDR 37 (2020) and
`unicode-org/cldr` no longer carries JSON. Copying an old blog post's URL ships
five-year-old locale rules.

| File | Path in tag `49.0.0` | Consumer |
|---|---|---|
| `cldr/parentLocales.json` | `cldr-json/cldr-core/supplemental/parentLocales.json` | `generate.py` → `ParentLocales.kt` |
| `cldr/plurals.json` | `…/plurals.json` | `generate_plurals.py` → `PluralRulesTable.kt`, `plural-categories.json` |
| `cldr/likelySubtags.json` | `…/likelySubtags.json` | `generate_direction.py` → `RtlLocales.kt` |
| `cldr/rtl_scripts.py` | hand-authored | scripts with `Bidi_Class` R or AL |

`scriptMetadata.json` **does not exist** at that path — verified 404. Do not add a
generator that expects it.

## Scope

Only `parentLocales.parentLocale`, `plurals-type-cardinal`, and `likelySubtags`.
`collations`, `_localeRules`, `segmentations`, ordinals in the same files are inputs to
other algorithms and are deliberately ignored.

## Bump runbook

```bash
# 1. Bump PINNED in all three generators together.
# 2. Re-download all three files from the new tag.
for f in parentLocales plurals likelySubtags; do
  curl -fsSL -o cldr/$f.json \
    https://raw.githubusercontent.com/unicode-org/cldr-json/<TAG>/cldr-json/cldr-core/supplemental/$f.json
done
# 3. Regenerate everything. Validation must pass.
python3 cldr/generate.py && python3 cldr/generate_plurals.py \
  && python3 cldr/generate_plurals.py --categories && python3 cldr/generate_direction.py
# 4. Review the table diffs LINE BY LINE. This is the review artifact.
# 5. Full matrix + freshness guards.
./gradlew check
# 6. One commit: data + tables + generators + LICENSES.md year.
git commit -m "chore(Cldr): Bump CLDR to <version>"
```

Also review `cldr/rtl_scripts.py` against UAX #9 on each Unicode bump. The ancient-script
tail is non-exhaustive in the cited source.

## Licence

CLDR data is Unicode License v3, not GPL. Attribution lives in `LICENSES.md` and must be
updated with each bump.
