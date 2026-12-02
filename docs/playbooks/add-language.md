# Add a language

1. `mkdir -p l10n/values-sw` and copy `values/strings.xml` as the template.
2. Translate. Keep every `%1$s` / `%2$d` token; reordering is fine, deletion is not.
3. Provide the plural categories **that language** requires — not English's two.
   `python3 cldr/generate_plurals.py --report sw` shows the rules.
4. `./gradlew validateTranslations` — fix every reported problem.
5. Add the tag to `supportedLocales` in the app's `LocalizationInjection`.
6. `./gradlew check`. Commit as `feat(L10n): Add Swahili translations`.

No code change beyond step 5. Never add `if (language == "sw")`.
