package com.localization.sdk.locremote

import com.localization.sdk.loccatalog.CatalogBundle
import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.StringKey
import kotlin.test.Test
import kotlin.test.assertEquals

class CatalogOverlayTest {

    @Test
    fun appliesRemoteOverlayOntoBaseCatalogSet() {
        val baseCatalog = CatalogSet(
            mapOf("en" to CatalogBundle(localeTag = "en", strings = mapOf("welcome" to "Welcome")))
        )

        val overlay = CatalogOverlay(
            localeTag = "en",
            version = 2L,
            strings = mapOf("welcome" to "Welcome Updated!", "new_remote_key" to "Remote String")
        )

        val updatedCatalogSet = RemoteCatalogLoader.applyOverlay(baseCatalog, overlay)

        val enTag = LocaleTag.parse("en")
        assertEquals("Welcome Updated!", updatedCatalogSet.getString(StringKey("welcome"), enTag))
        assertEquals("Remote String", updatedCatalogSet.getString(StringKey("new_remote_key"), enTag))
    }
}
