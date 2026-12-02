package com.localization.sdk.loccompose

import androidx.compose.runtime.Composable
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey

/**
 * Returns the localized formatted string for [key] from [LocalLocalization].
 */
@Composable
public fun localizedString(key: StringKey, vararg args: Any?): String {
    val stringsManager = LocalLocalization.current
    return stringsManager.getString(key, *args)
}

/**
 * Returns the localized formatted plural string for [key] and [count] from [LocalLocalization].
 */
@Composable
public fun localizedPlural(key: PluralKey, count: Int, vararg args: Any?): String {
    val stringsManager = LocalLocalization.current
    return stringsManager.getPlural(key, count, *args)
}

/**
 * Returns the localized formatted plural string for [key] and [count] from [LocalLocalization].
 */
@Composable
public fun localizedPlural(key: PluralKey, count: Long, vararg args: Any?): String {
    val stringsManager = LocalLocalization.current
    return stringsManager.getPlural(key, count, *args)
}
