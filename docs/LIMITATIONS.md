# Non-goals and known gaps

If a task requires something here, **stop and ask**. Do not implement it helpfully.

## Deliberate non-goals

| Area | Why |
|---|---|
| Machine translation | Humans write translations; we store, validate, select, serve |
| Translation management UI/backend | Use a TMS; we interoperate via XLIFF |
| Styled / attributed text (`<b>`, links) | Needs an attributed-string model on three platforms. Build fails loudly |
| RTL layout mirroring | App's job. We expose direction and isolation marks |
| Bidi reordering (UAX #9) | Renderer's job |
| Date/time formatting beyond platform formatters | ADR-011 |
| Calendar-dependent relative time (months, years) | Needs real date data; we stop at weeks |
| OTA string updates | ADR-009, deferred to `LocRemote` |
| Ordinal plurals (1st/2nd/3rd) | Separate dataset, not vendored |
| XLIFF 2.0 | ADR-012 |
| watchOS / tvOS | No demand established |
| Method swizzling on iOS | Blast radius in a shared SDK |

## Known gaps (implemented but limited)

- **Compact notation:** `PluralOperands.e` is always 0, so the `e != 0..5` branch of the
  fr/pt/es/it `many` rules is unreachable. "1M" is not handled.
- **Supplementary-plane RTL content** (Adlam U+1E900, Hanifi Rohingya U+10D00) is not
  detected by `BidiIsolation.containsStrongRtl`. The direction *table* handles them.
- **Matcher refinement:** no CLDR paradigm locales, no likely-subtags maximisation.
  Ties break lexicographically.
- **Plural coverage lookup** in the plugin is exact-tag then language-subtag, not full
  chain-aware.
- **Legacy plurals** are not served through `StringSource` — platform plural rules differ
  and mixing them reintroduces divergence.
- **`pluralOf` patterns must use `%1$s`**, not `%1$d`; the substituted value is a
  formatted string. `%1$d` throws.
- **Bidi isolates survive copy-paste.** Default-ignorable, but present.
- **Perf gates are tripwires**, not budgets (50× headroom on shared runners).
- **Apple/klib ABI** is not dump-guarded.

## Sharp edges (correct, but surprising)

See `AGENTS.md` §3. Do not "fix" those.
