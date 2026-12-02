package com.localization.sdk.loccore

import com.localization.sdk.loccommon.LocaleTag
import java.util.Locale

public class DesktopSystemLocaleProvider : SystemLocaleProvider {
    override fun getPerAppLocale(): LocaleTag? = null

    override fun getSystemPreferences(): List<LocaleTag> {
        val sysLoc = Locale.getDefault()
        val tagStr = sysLoc.toLanguageTag()
        val parsed = LocaleTag.parseOrNull(tagStr) ?: LocaleTag.ROOT
        return listOf(parsed)
    }
}

public class DesktopLocalePreferenceStore : LocalePreferenceStore {
    private var memoryOverride: LocaleTag? = null

    override fun getOverride(): LocaleTag? = memoryOverride

    override fun setOverride(locale: LocaleTag?) {
        memoryOverride = locale
    }
}

public actual fun createPlatformSystemLocaleProvider(): SystemLocaleProvider {
    return DesktopSystemLocaleProvider()
}

public actual fun createPlatformLocalePreferenceStore(): LocalePreferenceStore {
    return DesktopLocalePreferenceStore()
}
