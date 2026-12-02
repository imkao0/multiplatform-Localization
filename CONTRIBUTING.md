# Contributing

Human or agent, the workflow is identical.

## 1. Issue first

No PR without an issue. Describe the consumer impact, not the implementation.
This is the reference project's explicit rule and we keep it.

## 2. Branch

`feat/…`, `fix/…`, `chore/…`, `ci/…`, `docs/…`, `refactor/…`, `test/…`

## 3. Commits

Conventional Commits, capitalised imperative subject, optional scope:

```
feat(Locale): Model BCP-47 tags with language, script and region
fix(Fallback): Resolve zh-Hant-TW through zh-Hant before und
docs(Core): Specify which thread locale-change callbacks run on
chore: Add missing throws annotations
ci(Cldr): Verify generated table freshness in PR build
```

Allowed types: `feat fix docs chore ci refactor test perf build`.

**Granularity:** docs, `@Throws`, comment clarifications and import removals get their
own commits. The reference repo averages ~4.2 commits per PR; match that. A reviewer
should be able to read the design commit separately from the test commit.

## 4. Pull request

- Title is itself a Conventional Commit — CI checks it.
- Fill in the checklist below.
- If `main` moved, add the `rebase` label; the bot rebases and force-pushes with lease.

## 5. Merge

**Merge commit only.** Squash and rebase-merge are disabled in repo settings.

```bash
git checkout main
git merge --no-ff feat/thing -m "feat(Thing): Summary (#N)"
```

This preserves both granularities: the PR node for `git log --merges`, the atoms for
`git bisect`. That two-level history is the point.

## PR checklist

- [ ] Issue linked
- [ ] `./gradlew check` green, or failure explained in the description
- [ ] `python3 buildTools/checkPurity.py` green
- [ ] All `--check` freshness guards green
- [ ] `./gradlew apiCheck` green, or `apiDump` included and the diff reviewed
- [ ] Generated files regenerated, never hand-edited
- [ ] Docs updated in this PR for any behaviour change
- [ ] New public throwing API carries `@Throws`
- [ ] Anything unverified recorded in `docs/VERIFICATION-DEBT.md`

## Review rules

Two approvals required for changes to: public API (`*/api/`), `cldr/`, `AGENTS.md`,
`docs/DECISIONS.md`, `docs/INVARIANTS.md`. See `CODEOWNERS`.
