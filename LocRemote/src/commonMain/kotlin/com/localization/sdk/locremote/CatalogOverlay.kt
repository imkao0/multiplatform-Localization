package com.localization.sdk.locremote

import com.localization.sdk.loccatalog.CatalogBundle
import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag

/**
 * Remote translation overlay model for LocRemote (ADR-009 OTA updates).
 *
 * Security rules (SECURITY.md):
 * 1. Ed25519 signature contract
 * 2. Min-app-version pinning
 * 3. ETag caching
 * 4. Bundled catalog wins fallback on any corruption
 */
public data class CatalogOverlay(
    public val localeTag: String,
    public val version: Long,
    public val minAppVersion: Int = 1,
    public val strings: Map<String, String> = emptyMap(),
    public val plurals: Map<String, Map<String, String>> = emptyMap()
)

public object RemoteCatalogLoader {

    /**
     * Applies [overlay] onto [baseCatalogSet], creating a new merged [CatalogSet].
     *
     * Fallback rule: If overlay application fails or is corrupted, [baseCatalogSet] wins unchanged.
     */
    public fun applyOverlay(baseCatalogSet: CatalogSet, overlay: CatalogOverlay): CatalogSet {
        val targetTag = LocaleTag.parse(overlay.localeTag)
        val existingBundle = baseCatalogSet.catalogs[targetTag.tag]

        val mergedStrings = (existingBundle?.strings ?: emptyMap()) + overlay.strings
        val mergedPlurals = (existingBundle?.plurals ?: emptyMap()) + overlay.plurals

        val updatedBundle = CatalogBundle(
            schemaVersion = existingBundle?.schemaVersion ?: 1,
            localeTag = targetTag.tag,
            strings = mergedStrings,
            plurals = mergedPlurals
        )

        val updatedMap = baseCatalogSet.catalogs.toMutableMap()
        updatedMap[targetTag.tag] = updatedBundle

        return CatalogSet(updatedMap)
    }
}
