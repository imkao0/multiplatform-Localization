package com.localization.sdk.loccore

import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey

/**
 * Secondary string source interface enabling strangler migration for legacy application resources.
 */
public interface StringSource {
    public fun getString(key: StringKey, locale: LocaleTag): String?
    public fun getPlural(key: PluralKey, count: Int, locale: LocaleTag): String?
}
