package com.localization.sdk.loccommon

/**
 * Locale matching algorithm matching user preference tags against supported application locales.
 */
public object LocaleMatcher {

    /**
     * Resolves the best matching supported locale from [userPreferences].
     *
     * Precedence:
     * 1. Exact match or ancestor chain match in order of user preference dominance.
     * 2. Upward matching (if user requested `pt`, match supported `pt-PT` or `pt-BR`).
     * 3. Fallback to [defaultLocale].
     */
    public fun bestMatch(
        userPreferences: List<LocaleTag>,
        supported: Set<LocaleTag>,
        defaultLocale: LocaleTag
    ): LocaleTag {
        if (userPreferences.isEmpty() || supported.isEmpty()) {
            return defaultLocale
        }

        val supportedMap = supported.associateBy { it.tag }

        // 1. Direct chain matching (downward fallback)
        for (pref in userPreferences) {
            val chain = LocaleFallback.chainFor(pref)
            for (candidate in chain) {
                if (candidate.isRoot) break
                val match = supportedMap[candidate.tag]
                if (match != null) {
                    return match
                }
            }
        }

        // 2. Upward matching (child locale matching parent request)
        for (pref in userPreferences) {
            if (pref.isRoot) continue
            val prefTag = pref.tag
            // Find supported tags whose fallback chain includes pref
            val childMatch = supported.firstOrNull { sup ->
                LocaleFallback.chainFor(sup).any { it.tag == prefTag }
            }
            if (childMatch != null) {
                return childMatch
            }
        }

        // 3. Fallback
        return defaultLocale
    }
}
