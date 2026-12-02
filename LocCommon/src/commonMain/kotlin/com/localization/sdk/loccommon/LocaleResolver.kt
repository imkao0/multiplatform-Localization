package com.localization.sdk.loccommon

/**
 * Executes the complete locale resolution hierarchy.
 */
public object LocaleResolver {

    /**
     * Resolves the active locale by evaluating sources in strict precedence order:
     * 1. Manual in-app [override] locale (if non-null)
     * 2. Per-app system setting [systemPerApp] locale (if non-null)
     * 3. [systemPreferences] list matched against [supported] via [LocaleMatcher]
     * 4. Application [default] locale fallback
     */
    public fun resolve(
        override: LocaleTag? = null,
        systemPerApp: LocaleTag? = null,
        systemPreferences: List<LocaleTag> = emptyList(),
        supported: Set<LocaleTag>,
        default: LocaleTag
    ): LocaleTag {
        // 1. Manual override
        if (override != null) {
            val matched = LocaleMatcher.bestMatch(listOf(override), supported, default)
            return matched
        }

        // 2. System per-app preference
        if (systemPerApp != null) {
            val matched = LocaleMatcher.bestMatch(listOf(systemPerApp), supported, default)
            return matched
        }

        // 3. System preference list
        if (systemPreferences.isNotEmpty()) {
            return LocaleMatcher.bestMatch(systemPreferences, supported, default)
        }

        // 4. Default fallback
        return default
    }
}
