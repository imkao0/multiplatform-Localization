# Fix a CI failure

| Failure | Cause | Fix |
|---|---|---|
| `semantic-commit` | Non-conventional title or commit | Reword; see `CONTRIBUTING.md` |
| `checkPurity` | Platform import in `commonMain` | Move to a source set; inject a port |
| `generate*.py --check` | Generated file edited or data changed | Regenerate; never hand-edit |
| `generateGoldenFixture` diff | Plugin compiler changed | Regenerate the fixture; review the schema |
| `apiCheck` | Public API changed | `apiDump` + review, or revert the leak |
| `validateTranslations` | Missing key / placeholder / plural category | Fix the translation, not the validator |
| `checkArtifactSize` | Budget exceeded | Justify and raise, or reduce |
| `PerfTripwireTest` | 50× regression | Real bug. Profile before touching the bound |
| Apple job only | Native/SKIE issue | Reproduce on macOS; check the pinned SKIE |

**Never** make a guard green by weakening the guard. Fix the input or raise the budget
with a recorded rationale.
