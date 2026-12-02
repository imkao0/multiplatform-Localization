package com.localization.sdk.loccatalog

import com.localization.sdk.loccommon.LocaleFallback
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.PluralOperands
import com.localization.sdk.loccommon.PluralRules
import com.localization.sdk.loccommon.StringKey
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.cbor.Cbor

/**
 * Immutable in-memory snapshot holding compiled catalog bundles for all supported locales.
 */

@OptIn(ExperimentalSerializationApi::class)
public class CatalogSet(
    public val catalogs: Map<String, CatalogBundle>
) {

    public val supportedLocales: Set<LocaleTag> = catalogs.keys.map { LocaleTag.parse(it) }.toSet()

    /**
     * Resolves a translated string key by walking the [locale]'s CLDR fallback chain.
     */
    public fun getString(key: StringKey, locale: LocaleTag): String? {
        val chain = LocaleFallback.chainFor(locale)
        for (tag in chain) {
            val bundle = catalogs[tag.tag] ?: continue
            val value = bundle.strings[key.key]
            if (value != null) {
                return value
            }
        }
        return null
    }

    /**
     * Resolves a translated plural key by recomputing plural category at each step in the fallback chain.
     */
    public fun getPlural(key: PluralKey, operands: PluralOperands, locale: LocaleTag): String? {
        val chain = LocaleFallback.chainFor(locale)
        for (tag in chain) {
            val bundle = catalogs[tag.tag] ?: continue
            val pluralMap = bundle.plurals[key.key] ?: continue

            // Recompute plural category for current step in fallback chain
            val category = PluralRules.categoryFor(tag, operands)
            val categoryName = category.name.lowercase()

            val value = pluralMap[categoryName] ?: pluralMap["other"]
            if (value != null) {
                return value
            }
        }
        return null
    }

    public fun getPlural(key: PluralKey, count: Int, locale: LocaleTag): String? {
        return getPlural(key, PluralOperands.from(count), locale)
    }

    public fun getPlural(key: PluralKey, count: Long, locale: LocaleTag): String? {
        return getPlural(key, PluralOperands.from(count), locale)
    }

    public companion object {
        public val EMPTY: CatalogSet = CatalogSet(emptyMap())

        /**
         * Decodes a CBOR catalog bundle byte array.
         */
        public fun decodeBundle(cborBytes: ByteArray): CatalogBundle {
            return Cbor.decodeFromByteArray(CatalogBundle.serializer(), cborBytes)
        }

        /**
         * Creates a [CatalogSet] from a list of CBOR byte arrays.
         */
        public fun fromCborBundles(bundles: List<ByteArray>): CatalogSet {
            val map = bundles.map { decodeBundle(it) }.associateBy { it.localeTag }
            return CatalogSet(map)
        }

        /**
         * Creates a [CatalogSet] from chunked Base64 embedded strings.
         */
        public fun fromBase64Chunks(chunksMap: Map<String, Array<String>>): CatalogSet {
            val map = mutableMapOf<String, CatalogBundle>()
            for ((_, chunks) in chunksMap) {
                val bytes = Base64Decoder.decodeChunks(chunks)
                val bundle = decodeBundle(bytes)
                map[bundle.localeTag] = bundle
            }
            return CatalogSet(map)
        }
    }
}
