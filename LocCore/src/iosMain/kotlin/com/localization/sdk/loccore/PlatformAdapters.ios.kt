package com.localization.sdk.loccore

import com.localization.sdk.loccommon.LocaleTag
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

public class AppleSystemLocaleProvider : SystemLocaleProvider {
    override fun getPerAppLocale(): LocaleTag? = null

    override fun getSystemPreferences(): List<LocaleTag> {
        val prefs = mutableListOf<LocaleTag>()
        val languages = NSLocale.preferredLanguages
        for (i in 0 until languages.size.toInt()) {
            val langStr = languages[i] as? String ?: continue
            val parsed = LocaleTag.parseOrNull(langStr) ?: continue
            prefs.add(parsed)
        }
        return if (prefs.isNotEmpty()) prefs else listOf(LocaleTag.ROOT)
    }
}

public class AppleLocalePreferenceStore : LocalePreferenceStore {
    private val OVERRIDE_KEY = "com.localization.sdk.override_locale"

    override fun getOverride(): LocaleTag? {
        val saved = NSUserDefaults.standardUserDefaults.stringForKey(OVERRIDE_KEY)
        return LocaleTag.parseOrNull(saved)
    }

    override fun setOverride(locale: LocaleTag?) {
        if (locale == null) {
            NSUserDefaults.standardUserDefaults.removeObjectForKey(OVERRIDE_KEY)
        } else {
            NSUserDefaults.standardUserDefaults.setObject(locale.tag, OVERRIDE_KEY)
        }
    }
}

public actual fun createPlatformSystemLocaleProvider(): SystemLocaleProvider {
    return AppleSystemLocaleProvider()
}

public actual fun createPlatformLocalePreferenceStore(): LocalePreferenceStore {
    return AppleLocalePreferenceStore()
}
