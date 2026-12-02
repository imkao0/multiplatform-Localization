package com.localization.sdk.loccore

import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey

public enum class MissingKeyPolicy {
    SENTINEL,
    THROW
}

public fun interface MissingKeyListener {
    public fun onMissingKey(key: String, locale: LocaleTag)
}

public class StringsManager(
    public val catalogSet: CatalogSet,
    public val localeManager: LocaleManager,
    public val missingKeyPolicy: MissingKeyPolicy = MissingKeyPolicy.SENTINEL,
    public val missingKeyListener: MissingKeyListener? = null
) {

    public fun getString(key: StringKey, vararg args: Any?): String {
        val currentLocale = localeManager.currentLocale
        val rawPattern = catalogSet.getString(key, currentLocale)

        if (rawPattern == null) {
            missingKeyListener?.onMissingKey(key.key, currentLocale)
            return when (missingKeyPolicy) {
                MissingKeyPolicy.SENTINEL -> "!!${key.key}!!"
                MissingKeyPolicy.THROW -> throw IllegalArgumentException("Missing translation key '${key.key}' for locale '${currentLocale.tag}'")
            }
        }

        return MessageFormat.format(rawPattern, *args)
    }

    public fun getPlural(key: PluralKey, count: Int, vararg args: Any?): String {
        val currentLocale = localeManager.currentLocale
        val rawPattern = catalogSet.getPlural(key, count, currentLocale)

        if (rawPattern == null) {
            missingKeyListener?.onMissingKey(key.key, currentLocale)
            return when (missingKeyPolicy) {
                MissingKeyPolicy.SENTINEL -> "!!${key.key}!!"
                MissingKeyPolicy.THROW -> throw IllegalArgumentException("Missing translation plural key '${key.key}' for locale '${currentLocale.tag}'")
            }
        }

        return MessageFormat.format(rawPattern, *args)
    }

    public fun getPlural(key: PluralKey, count: Long, vararg args: Any?): String {
        val currentLocale = localeManager.currentLocale
        val rawPattern = catalogSet.getPlural(key, count, currentLocale)

        if (rawPattern == null) {
            missingKeyListener?.onMissingKey(key.key, currentLocale)
            return when (missingKeyPolicy) {
                MissingKeyPolicy.SENTINEL -> "!!${key.key}!!"
                MissingKeyPolicy.THROW -> throw IllegalArgumentException("Missing translation plural key '${key.key}' for locale '${currentLocale.tag}'")
            }
        }

        return MessageFormat.format(rawPattern, *args)
    }
}
