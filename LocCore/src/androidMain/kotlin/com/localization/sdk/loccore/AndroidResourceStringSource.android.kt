package com.localization.sdk.loccore

import android.content.res.Resources
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey

/**
 * Android platform adapter wrapping legacy `android.content.res.Resources` for strangler migration.
 */
public class AndroidResourceStringSource(
    private val resources: Resources,
    private val packageName: String
) : StringSource {

    override fun getString(key: StringKey, locale: LocaleTag): String? {
        val resId = resources.getIdentifier(key.key, "string", packageName)
        if (resId == 0) return null
        return try {
            resources.getString(resId)
        } catch (_: Resources.NotFoundException) {
            null
        }
    }

    override fun getPlural(key: PluralKey, count: Int, locale: LocaleTag): String? {
        val resId = resources.getIdentifier(key.key, "plurals", packageName)
        if (resId == 0) return null
        return try {
            resources.getQuantityString(resId, count)
        } catch (_: Resources.NotFoundException) {
            null
        }
    }
}
