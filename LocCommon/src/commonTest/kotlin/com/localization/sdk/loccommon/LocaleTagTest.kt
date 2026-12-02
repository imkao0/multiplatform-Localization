package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LocaleTagTest {

    @Test
    fun parseSimpleLanguageTag() {
        val tag = LocaleTag.parse("en")
        assertEquals("en", tag.language)
        assertNull(tag.script)
        assertNull(tag.region)
        assertEquals("en", tag.tag)
    }

    @Test
    fun parseLanguageAndRegionTag() {
        val tag = LocaleTag.parse("en-us")
        assertEquals("en", tag.language)
        assertNull(tag.script)
        assertEquals("US", tag.region)
        assertEquals("en-US", tag.tag)
    }

    @Test
    fun parseLanguageScriptRegionTag() {
        val tag = LocaleTag.parse("ZH-hant-tw")
        assertEquals("zh", tag.language)
        assertEquals("Hant", tag.script)
        assertEquals("TW", tag.region)
        assertEquals("zh-Hant-TW", tag.tag)
    }

    @Test
    fun parseRootTag() {
        assertEquals("und", LocaleTag.parse("root").tag)
        assertEquals("und", LocaleTag.parse("und").tag)
        assertEquals("und", LocaleTag.parse("").tag)
        assertTrue(LocaleTag.ROOT.isRoot)
    }

    @Test
    fun invalidTagsReturnNull() {
        assertNull(LocaleTag.parseOrNull(null))
        assertNull(LocaleTag.parseOrNull("   "))
        assertNull(LocaleTag.parseOrNull("1234567890"))
    }
}
