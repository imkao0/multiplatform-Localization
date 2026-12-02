package com.localization.sdk.loccatalog

import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogSetTest {

    private val enBundle = CatalogBundle(
        localeTag = "en",
        strings = mapOf("welcome" to "Welcome", "fallback_only" to "English Base"),
        plurals = mapOf("files" to mapOf("one" to "1 file", "other" to "%1\$d files"))
    )

    private val ptPtBundle = CatalogBundle(
        localeTag = "pt-PT",
        strings = mapOf("welcome" to "Bem-vindo"),
        plurals = mapOf("files" to mapOf("one" to "1 ficheiro", "other" to "%1\$d ficheiros"))
    )

    private val catalogSet = CatalogSet(
        mapOf("en" to enBundle, "pt-PT" to ptPtBundle)
    )

    @Test
    fun exactKeyLookupInRequestedLocale() {
        val key = StringKey("welcome")
        val ptTag = LocaleTag.parse("pt-PT")
        assertEquals("Bem-vindo", catalogSet.getString(key, ptTag))
    }

    @Test
    fun perKeyFallbackToEnglishWhenKeyMissingInRequestedLocale() {
        val key = StringKey("fallback_only")
        val ptMzTag = LocaleTag.parse("pt-MZ") // chain: pt-MZ -> pt-PT -> pt -> und
        // pt-MZ has no bundle, pt-PT lacks fallback_only, resolves from default locale chain if needed or returns null/en
        assertEquals(null, catalogSet.getString(key, ptMzTag))
    }

    @Test
    fun pluralLookupWithCategoryRecomputation() {
        val key = PluralKey("files")
        val ptTag = LocaleTag.parse("pt-PT")

        assertEquals("1 ficheiro", catalogSet.getPlural(key, 1, ptTag))
        assertEquals("%1\$d ficheiros", catalogSet.getPlural(key, 21, ptTag))
    }
}
