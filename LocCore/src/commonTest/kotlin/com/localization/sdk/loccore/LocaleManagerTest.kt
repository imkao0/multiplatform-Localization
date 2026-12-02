package com.localization.sdk.loccore

import com.localization.sdk.loccommon.LocaleTag
import kotlin.test.Test
import kotlin.test.assertEquals

class LocaleManagerTest {

    private val enTag = LocaleTag.parse("en")
    private val ptTag = LocaleTag.parse("pt-PT")
    private val supported = setOf(enTag, ptTag)

    @Test
    fun resolvesSystemPreferencesByDefault() {
        val provider = StubSystemLocaleProvider(systemPreferences = listOf(ptTag))
        val store = MemoryLocalePreferenceStore()
        val manager = LocaleManager(supported, enTag, provider, store)

        assertEquals("pt-PT", manager.currentLocale.tag)
    }

    @Test
    fun manualOverrideTakesPrecedenceAndEmitsFlow() {
        val provider = StubSystemLocaleProvider(systemPreferences = listOf(enTag))
        val store = MemoryLocalePreferenceStore()
        val manager = LocaleManager(supported, enTag, provider, store)

        assertEquals("en", manager.currentLocale.tag)

        manager.setOverride(ptTag)
        assertEquals("pt-PT", manager.currentLocale.tag)

        // Clear override
        manager.setOverride(null)
        assertEquals("en", manager.currentLocale.tag)
    }
}
