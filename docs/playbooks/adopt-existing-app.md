# Adopt an existing Android app

```kotlin
localization {
    legacySourceDirectories.from(layout.projectDirectory.dir("src/main/res"))
    includeKeyPattern.set("(welcome|files|transfer).*")
    defaultLocale.set("en")
}
```

1. Existing `res/values*/strings.xml` is already canonical. Qualifier normalisation handles
   `es-rMX`, `b+zh+Hant+TW`, and legacy `iw`/`in`/`ji`.
2. `./gradlew inventoryStrings` → ranked work queue. It never rewrites source.
3. Set `maxHardcodedStrings` to today's HIGH count. The number may only decrease.
4. Migrate one screen: `LocalizationProvider` + `localizedString`.
5. Wire `AndroidResourceStringSource` so unmigrated keys still resolve.
6. At zero: delete the adapter and the legacy config.

Costs to state in the PR: `getIdentifier` is a slow name lookup and defeats resource
shrinking — keep the names in your shrinker config.
