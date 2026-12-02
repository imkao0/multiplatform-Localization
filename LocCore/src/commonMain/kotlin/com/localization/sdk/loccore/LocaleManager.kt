package com.localization.sdk.loccore

import com.localization.sdk.loccommon.LocaleResolver
import com.localization.sdk.loccommon.LocaleTag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages active locale selection, manual in-app overrides, and reactive locale state flow.
 */
public class LocaleManager(
    public val supportedLocales: Set<LocaleTag>,
    public val defaultLocale: LocaleTag,
    private val systemLocaleProvider: SystemLocaleProvider,
    private val preferenceStore: LocalePreferenceStore
) {

    private var currentOverride: LocaleTag? = preferenceStore.getOverride()

    private val _localeFlow: MutableStateFlow<LocaleTag> = MutableStateFlow(resolveActiveLocale())

    /**
     * Active resolved locale tag.
     */
    public val currentLocale: LocaleTag get() = _localeFlow.value

    /**
     * Reactive state flow emitting active locale changes.
     */
    public val localeFlow: StateFlow<LocaleTag> = _localeFlow.asStateFlow()

    /**
     * Sets a manual in-app override locale.
     *
     * Pass `null` to clear the manual override and revert to system preferences.
     */
    public fun setOverride(override: LocaleTag?) {
        currentOverride = override
        preferenceStore.setOverride(override)
        refresh()
    }

    /**
     * Re-evaluates system preferences and updates active locale state.
     */
    public fun refresh() {
        val resolved = resolveActiveLocale()
        _localeFlow.value = resolved
    }

    private fun resolveActiveLocale(): LocaleTag {
        val systemPerApp = systemLocaleProvider.getPerAppLocale()
        val systemPrefs = systemLocaleProvider.getSystemPreferences()

        return LocaleResolver.resolve(
            override = currentOverride,
            systemPerApp = systemPerApp,
            systemPreferences = systemPrefs,
            supported = supportedLocales,
            default = defaultLocale
        )
    }
}
