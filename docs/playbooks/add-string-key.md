# Add a string key

1. Add to `l10n/values/strings.xml`. Use positional args (`%1$s`), never `%s`.
2. Add a preceding XML comment if translators need context — it exports as an XLIFF note.
3. Add to every other locale, or set `missingKeysPolicy = WARN` and record the gap.
4. `./gradlew compileCatalogs` regenerates `L10n`.
5. Use `localizedString(L10n.newKey)` in the UI.
6. Commit the source XML and the regenerated accessors together.

Never hand-edit `L10n.kt`.
