package com.localization.sdk.loccatalog

import kotlinx.serialization.Serializable

/**
 * CBOR-serializable catalog schema v1 containing translated strings and plurals for a single locale tag.
 */
@Serializable
public data class CatalogBundle(
    public val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    public val localeTag: String,
    public val strings: Map<String, String> = emptyMap(),
    public val plurals: Map<String, Map<String, String>> = emptyMap()
) {

    public companion object {
        public const val CURRENT_SCHEMA_VERSION: Int = 1
    }
}
