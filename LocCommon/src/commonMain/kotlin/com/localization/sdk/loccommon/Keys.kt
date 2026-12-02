package com.localization.sdk.loccommon

import kotlin.jvm.JvmInline

@JvmInline
public value class StringKey(public val key: String) {
    override fun toString(): String = key
}

@JvmInline
public value class PluralKey(public val key: String) {
    override fun toString(): String = key
}

/**
 * Common contract interface for translated catalog lookup.
 */
public interface LocalizationCatalog {
    public val locale: LocaleTag
    public fun getString(key: StringKey): String?
    public fun getPlural(key: PluralKey, category: PluralCategory): String?
}
