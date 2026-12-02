# Glossary

- **Locale tag** — BCP-47 `language[-Script][-REGION]`, canonicalised. `LocaleTag`.
- **Chain** — ordered fallback list from a tag to Root (`und`). `LocaleFallback.chainFor`.
- **Root / `und`** — the undefined locale; terminal element of every chain. CLDR's
  historical `"root"` string is normalised to `und`.
- **Truncation** — structural fallback: drop region, then script. Applied *after* the
  explicit CLDR map lookup.
- **Script isolation** — a non-default script falling back to Root rather than the base
  language, so `zh-Hant` never inherits `zh` (Simplified) content.
- **Operands** — `n i f t v w e`, derived from the *visible decimal string*. `v` counts
  fraction digits including trailing zeros; `w`/`t` exclude them.
- **Canonical** — `FormattedNumber.canonical`: invariant symbols, no grouping, specified
  rounding. Identical across platforms. Feeds the plural engine.
- **Display** — `FormattedNumber.display`: locale-formatted, may differ per platform.
- **Parity (three kinds)** — key parity (same keys), placeholder parity (same indices and
  types), plural coverage (categories the locale requires).
- **Ratchet** — a baseline count that may only decrease. Used for hardcoded strings.
- **Strangler migration** — new catalog wins; legacy `StringSource` fills gaps; delete the
  adapter when the ratchet reaches zero.
- **Pseudo-locale** — `en-XA` (accented + expanded, finds layout bugs), `ar-XB` (forces RTL
  mirroring with readable text).
- **Tripwire** — a deliberately loose CI bound that catches catastrophe, not drift.
