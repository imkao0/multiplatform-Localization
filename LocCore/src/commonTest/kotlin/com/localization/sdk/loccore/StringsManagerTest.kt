package com.localization.sdk.loccore

import com.localization.sdk.loccatalog.CatalogBundle
import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StringsManagerTest {

    private val enTag = LocaleTag.parse("en")
    private val ptTag = LocaleTag.parse("pt-PT")

    private val catalogSet = CatalogSet(
        mapOf(
            "en" to CatalogBundle(
                localeTag = "en",
                strings = mapOf("greeting" to "Hello %1\$s!"),
                plurals = mapOf("files" to mapOf("one" to "1 file", "other" to "%1\$d files"))
            ),
            "pt-PT" to CatalogBundle(
                localeTag = "pt-PT",
                strings = mapOf("greeting" to "Olá %1\$s!"),
                plurals = mapOf("files" to mapOf("one" to "1 ficheiro", "other" to "%1\$d ficheiros"))
            )
        )
    )

    private val provider = StubSystemLocaleProvider(systemPreferences = listOf(enTag))
    private val store = MemoryLocalePreferenceStore()
    private val manager = LocaleManager(setOf(enTag, ptTag), enTag, provider, store)

    @Test
    fun formatsStringsAndPlurals() {
        val stringsManager = StringsManager(catalogSet, manager)

        val greetingKey = StringKey("greeting")
        assertEquals("Hello Alice!", stringsManager.getString(greetingKey, "Alice"))

        val pluralKey = PluralKey("files")
        assertEquals("1 file", stringsManager.getPlural(pluralKey, 1))
        assertEquals("5 files", stringsManager.getPlural(pluralKey, 5, 5))

        // Switch to Portuguese
        manager.setOverride(ptTag)
        assertEquals("Olá Alice!", stringsManager.getString(greetingKey, "Alice"))
        assertEquals("1 ficheiro", stringsManager.getPlural(pluralKey, 1))
        assertEquals("5 ficheiros", stringsManager.getPlural(pluralKey, 5, 5))
    }

    @Test
    fun appliesMissingKeySentinelPolicy() {
        val stringsManager = StringsManager(catalogSet, manager, missingKeyPolicy = MissingKeyPolicy.SENTINEL)
        val missingKey = StringKey("non_existent")

        assertEquals("!!non_existent!!", stringsManager.getString(missingKey))
    }

    @Test
    fun appliesMissingKeyThrowPolicy() {
        val stringsManager = StringsManager(catalogSet, manager, missingKeyPolicy = MissingKeyPolicy.THROW)
        val missingKey = StringKey("non_existent")

        assertFailsWith<IllegalArgumentException> {
            stringsManager.getString(missingKey)
        }
    }
}
