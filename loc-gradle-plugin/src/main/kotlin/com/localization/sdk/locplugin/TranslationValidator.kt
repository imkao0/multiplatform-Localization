package com.localization.sdk.locplugin

public data class ValidationError(
    public val localeTag: String,
    public val key: String,
    public val message: String
)

public object TranslationValidator {

    private val PLACEHOLDER_REGEX = Regex("""%(\d+\$)?[-#+ 0,(<]*\d*(\.\d+)?([a-zA-Z])""")

    /**
     * Extracts formatted string placeholders from [pattern].
     * Example: "Hello %1$s, you have %2$d items" -> ["%1$s", "%2$d"]
     */
    public fun extractPlaceholders(pattern: String): List<String> {
        return PLACEHOLDER_REGEX.findAll(pattern).map { it.value }.sorted().toList()
    }

    /**
     * Validates all target locale catalogs against [defaultCatalog].
     */
    public fun validate(
        defaultCatalog: ParsedResourceCatalog,
        targetCatalogs: List<ParsedResourceCatalog>
    ): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        for (target in targetCatalogs) {
            if (target.localeTag == defaultCatalog.localeTag) continue

            // 1. String Key presence & Placeholder parity
            for ((key, defaultPattern) in defaultCatalog.strings) {
                val targetPattern = target.strings[key]
                if (targetPattern == null) {
                    errors.add(ValidationError(target.localeTag, key, "Missing string translation for key '$key'"))
                    continue
                }

                val defaultTokens = extractPlaceholders(defaultPattern)
                val targetTokens = extractPlaceholders(targetPattern)

                if (defaultTokens != targetTokens) {
                    errors.add(
                        ValidationError(
                            target.localeTag,
                            key,
                            "Placeholder mismatch for key '$key': expected $defaultTokens but got $targetTokens"
                        )
                    )
                }
            }

            // 2. Plural Key presence & Placeholder parity
            for ((key, defaultItems) in defaultCatalog.plurals) {
                val targetItems = target.plurals[key]
                if (targetItems == null) {
                    errors.add(ValidationError(target.localeTag, key, "Missing plural translation for key '$key'"))
                    continue
                }

                val defaultRefPattern = defaultItems["other"] ?: defaultItems.values.firstOrNull() ?: ""
                val defaultTokens = extractPlaceholders(defaultRefPattern)

                for ((quantity, targetPattern) in targetItems) {
                    val targetTokens = extractPlaceholders(targetPattern)
                    if (defaultTokens != targetTokens) {
                        errors.add(
                            ValidationError(
                                target.localeTag,
                                key,
                                "Placeholder mismatch in plural '$key' item '$quantity': expected $defaultTokens but got $targetTokens"
                            )
                        )
                    }
                }
            }
        }

        return errors
    }
}
