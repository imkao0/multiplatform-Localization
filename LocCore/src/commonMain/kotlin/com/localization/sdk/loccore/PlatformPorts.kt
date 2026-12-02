package com.localization.sdk.loccore

import com.localization.sdk.loccommon.LocaleTag

/**
 * Port interface for retrieving platform system locale preferences.
 */
public interface SystemLocaleProvider {
    public fun getPerAppLocale(): LocaleTag?
    public fun getSystemPreferences(): List<LocaleTag>
}

/**
 * Port interface for persisting manual in-app locale overrides.
 */
public interface LocalePreferenceStore {
    public fun getOverride(): LocaleTag?
    public fun setOverride(locale: LocaleTag?)
}

/**
 * Default in-memory preference store for common testing.
 */
public class MemoryLocalePreferenceStore(
    private var initialOverride: LocaleTag? = null
) : LocalePreferenceStore {

    override fun getOverride(): LocaleTag? = initialOverride

    override fun setOverride(locale: LocaleTag?) {
        initialOverride = locale
    }
}

/**
 * Default stub system locale provider for common testing.
 */
public class StubSystemLocaleProvider(
    private val perApp: LocaleTag? = null,
    private val systemPreferences: List<LocaleTag> = emptyList()
) : SystemLocaleProvider {

    override fun getPerAppLocale(): LocaleTag? = perApp

    override fun getSystemPreferences(): List<LocaleTag> = systemPreferences
}

public expect fun createPlatformSystemLocaleProvider(): SystemLocaleProvider
public expect fun createPlatformLocalePreferenceStore(): LocalePreferenceStore
