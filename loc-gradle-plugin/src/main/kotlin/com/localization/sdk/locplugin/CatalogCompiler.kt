package com.localization.sdk.locplugin

import java.util.Base64
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.cbor.Cbor

/**
 * CBOR-serializable catalog schema v1 for compiler output.
 */
@Serializable
public data class CatalogBundleData(
    public val schemaVersion: Int = 1,
    public val localeTag: String,
    public val strings: Map<String, String> = emptyMap(),
    public val plurals: Map<String, Map<String, String>> = emptyMap()
)

public data class CompiledCatalogOutput(
    public val localeTag: String,
    public val cborBytes: ByteArray,
    public val base64Chunks: Array<String>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CompiledCatalogOutput) return false
        if (localeTag != other.localeTag) return false
        if (!cborBytes.contentEquals(other.cborBytes)) return false
        if (!base64Chunks.contentEquals(other.base64Chunks)) return false
        return true
    }

    override fun hashCode(): Int {
        var result = localeTag.hashCode()
        result = 31 * result + cborBytes.contentHashCode()
        result = 31 * result + base64Chunks.contentHashCode()
        return result
    }
}

@OptIn(ExperimentalSerializationApi::class)
public object CatalogCompiler {

    public const val DEFAULT_CHUNK_SIZE: Int = 8192

    /**
     * Compiles [parsedCatalog] into a binary CBOR bundle and Base64 chunks.
     */
    public fun compile(
        parsedCatalog: ParsedResourceCatalog,
        chunkSize: Int = DEFAULT_CHUNK_SIZE
    ): CompiledCatalogOutput {
        val bundle = CatalogBundleData(
            schemaVersion = 1,
            localeTag = parsedCatalog.localeTag,
            strings = parsedCatalog.strings,
            plurals = parsedCatalog.plurals
        )

        val cborBytes = Cbor.encodeToByteArray(CatalogBundleData.serializer(), bundle)
        val base64Str = Base64.getEncoder().encodeToString(cborBytes)
        val chunks = encodeIntoChunks(base64Str, chunkSize)

        return CompiledCatalogOutput(
            localeTag = parsedCatalog.localeTag,
            cborBytes = cborBytes,
            base64Chunks = chunks
        )
    }

    /**
     * Chunks Base64 string into array of strings of max size [chunkSize].
     */
    public fun encodeIntoChunks(base64Str: String, chunkSize: Int = DEFAULT_CHUNK_SIZE): Array<String> {
        val list = mutableListOf<String>()
        var start = 0
        while (start < base64Str.length) {
            val end = minOf(start + chunkSize, base64Str.length)
            list.add(base64Str.substring(start, end))
            start = end
        }
        return list.toTypedArray()
    }
}
