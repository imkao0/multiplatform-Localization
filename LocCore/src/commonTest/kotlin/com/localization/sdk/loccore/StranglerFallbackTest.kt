package com.localization.sdk.loccore

import com.localization.sdk.loccatalog.CatalogBundle
import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey
import kotlin.test.Test
import kotlin.test.assertEquals

class StranglerFallbackTest {

    private val enTag = LocaleTag.parse("en")

    private val catalogSet = CatalogSet(
        mapOf(
            "en" to CatalogBundle(
                localeTag = "en",
                strings = mapOf("migrated_key" to "New Catalog Value")
            )
        )
    )

    private val mockLegacySource = object : StringSource {
        override fun getString(key: StringKey, locale: LocaleTag): String? {
            return if (key.key == "legacy_key") "Legacy Res Value" else null
        }

        override fun getPlural(key: PluralKey, count: Int, locale: LocaleTag): String? {
            return if (key.key == "legacy_plural") "Legacy Plural Value" else null
        }
    }

    private val provider = StubSystemLocaleProvider(systemPreferences = listOf(enTag))
    private val store = MemoryLocalePreferenceStore()
    private val manager = LocaleManager(setOf(enTag), enTag, provider, store)

    @Test
    fun compiledCatalogWinsOverLegacySource() {
        val stringsManager = StringsManager(
            catalogSet = catalogSet,
            localeManager = manager,
            legacySource = mockLegacySource
        )

        val migratedKey = StringKey("migrated_key")
        assertEquals("New Catalog Value", stringsManager.getString(migratedKey))
    }

    @Test
    fun legacySourceFillsUnmigratedGaps() {
        val stringsManager = StringsManager(
            catalogSet = catalogSet,
            localeManager = manager,
            legacySource = mockLegacySource
        )

        val legacyKey = StringKey("legacy_key")
        assertEquals("Legacy Res Value", stringsManager.getString(legacyKey))

        val legacyPluralKey = PluralKey("legacy_plural")
        assertEquals("Legacy Plural Value", stringsManager.getPlural(legacyPluralKey, 1))
    }

    @Test
    fun sentinelPolicyTriggersWhenMissingInBoth() {
        val stringsManager = StringsManager(
            catalogSet = catalogSet,
            localeManager = manager,
            legacySource = mockLegacySource,
            missingKeyPolicy = MissingKeyPolicy.SENTINEL
        )

        val unmappedKey = StringKey("completely_unknown")
        assertEquals("!!completely_unknown!!", stringsManager.getString(unmappedKey))
    }
}
