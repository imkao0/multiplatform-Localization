package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals

class LocaleMatcherTest {

    @Test
    fun matchesUserPreferenceInSupported() {
        val prefs = listOf(LocaleTag.parse("pt-MZ"), LocaleTag.parse("en"))
        val supported = setOf("pt-PT", "pt-BR", "en").map { LocaleTag.parse(it) }.toSet()
        val default = LocaleTag.parse("en")

        val match = LocaleMatcher.bestMatch(prefs, supported, default)
        assertEquals("pt-PT", match.tag)
    }

    @Test
    fun fallsBackToDefaultWhenNoPreferenceMatches() {
        val prefs = listOf(LocaleTag.parse("ja"), LocaleTag.parse("ko"))
        val supported = setOf("en", "fr").map { LocaleTag.parse(it) }.toSet()
        val default = LocaleTag.parse("en")

        val match = LocaleMatcher.bestMatch(prefs, supported, default)
        assertEquals("en", match.tag)
    }
}
