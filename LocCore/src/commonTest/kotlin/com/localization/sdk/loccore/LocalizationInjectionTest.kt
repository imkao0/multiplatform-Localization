package com.localization.sdk.loccore

import com.localization.sdk.loccatalog.CatalogBundle
import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.StringKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class LocalizationInjectionTest {

    @Test
    fun initializesSingletonContainer() {
        val enTag = LocaleTag.parse("en")
        val catalogSet = CatalogSet(
            mapOf("en" to CatalogBundle(localeTag = "en", strings = mapOf("app_name" to "Demo App")))
        )

        val container = LocalizationInjection.initialize(
            catalogSet = catalogSet,
            defaultLocale = enTag,
            systemLocaleProvider = StubSystemLocaleProvider(systemPreferences = listOf(enTag)),
            preferenceStore = MemoryLocalePreferenceStore()
        )

        assertNotNull(LocalizationInjection.instance)
        assertEquals(container, LocalizationInjection.instance)

        val result = container.stringsManager.getString(StringKey("app_name"))
        assertEquals("Demo App", result)
    }
}
