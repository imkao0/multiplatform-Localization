package com.localization.sdk.loccompose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.staticCompositionLocalOf
import com.localization.sdk.loccore.LocalizationInjection
import com.localization.sdk.loccore.StringsManager

/**
 * CompositionLocal key providing the current [StringsManager] to composables.
 */
public val LocalLocalization: ProvidableCompositionLocal<StringsManager> = staticCompositionLocalOf {
    error("No StringsManager provided. Wrap your Composable hierarchy in LocalizationProvider.")
}

/**
 * CompositionLocal provider that observes locale state changes and triggers instant UI recomposition.
 */
@Composable
public fun LocalizationProvider(
    localization: LocalizationInjection = LocalizationInjection.instance,
    content: @Composable () -> Unit
) {
    val activeLocale by localization.localeManager.localeFlow.collectAsState()

    key(activeLocale.tag) {
        CompositionLocalProvider(
            LocalLocalization provides localization.stringsManager,
            content = content
        )
    }
}
