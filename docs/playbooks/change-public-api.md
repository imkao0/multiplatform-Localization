# Change public API

1. Open an issue describing consumer impact. Two approvals required.
2. Make the change. Every public throwing function gets `@Throws`.
3. `./gradlew apiCheck` — expect red. That is the guard working.
4. `./gradlew apiDump`. **Read the diff.** Confirm no `internal` leaked
   (`ParentLocales`, `PluralRulesTable`, `RtlLocales`, `MessageFormat`, `CompiledCatalog`,
   `CatalogBundle`, `OVERRIDE_KEY` must never appear).
5. Deprecations: `WARNING` one minor, `ERROR` the next, removal only at a major. Use
   `ReplaceWith`.
6. Commit code + dumps + `CHANGELOG.md` together.

Apple ABI is not dump-guarded: also build the XCFramework and compile the Swift sample.
