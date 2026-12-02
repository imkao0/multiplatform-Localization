package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals

class LocaleFallbackTest {

    @Test
    fun traditionalChineseNeverFallsBackToSimplified() {
        val chain = LocaleFallback.chainFor(LocaleTag.parse("zh-Hant")).map { it.tag }
        assertEquals(listOf("zh-Hant", "und"), chain)
    }

    @Test
    fun traditionalChineseRegionFallback() {
        val chain = LocaleFallback.chainFor(LocaleTag.parse("zh-Hant-TW")).map { it.tag }
        assertEquals(listOf("zh-Hant-TW", "zh-Hant", "und"), chain)
    }

    @Test
    fun portugueseMozambiqueFallsBackToEuropean() {
        val chain = LocaleFallback.chainFor(LocaleTag.parse("pt-MZ")).map { it.tag }
        assertEquals(listOf("pt-MZ", "pt-PT", "pt", "und"), chain)
    }

    @Test
    fun hinglishInheritsIndianEnglish() {
        val chain = LocaleFallback.chainFor(LocaleTag.parse("hi-Latn")).map { it.tag }
        assertEquals(listOf("hi-Latn", "en-IN", "en-001", "en", "und"), chain)
    }

    @Test
    fun norwegianMacrolanguage() {
        val chainNB = LocaleFallback.chainFor(LocaleTag.parse("nb")).map { it.tag }
        assertEquals(listOf("nb", "no", "und"), chainNB)

        val chainNN = LocaleFallback.chainFor(LocaleTag.parse("nn")).map { it.tag }
        assertEquals(listOf("nn", "no", "und"), chainNN)
    }
}
