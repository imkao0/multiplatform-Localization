package com.localization.sdk.loccatalog

/**
 * Pure Kotlin Base64 decoder for decoding chunked Base64 embedded binary bundles.
 * Zero platform code or java.util.Base64 dependency (commonMain pure).
 */
public object Base64Decoder {

    private const val BASE64_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    private val DECODE_TABLE = IntArray(256) { -1 }.apply {
        for (i in BASE64_ALPHABET.indices) {
            this[BASE64_ALPHABET[i].code] = i
        }
        this['='.code] = 0
    }

    /**
     * Decodes a array of Base64 chunks into a single byte array.
     */
    public fun decodeChunks(chunks: Array<String>): ByteArray {
        val fullBase64 = chunks.joinToString("")
        return decode(fullBase64)
    }

    /**
     * Decodes a Base64 string into a byte array.
     */
    public fun decode(input: String): ByteArray {
        val clean = input.filter { !it.isWhitespace() }
        if (clean.isEmpty()) return ByteArray(0)

        var padding = 0
        if (clean.endsWith("==")) {
            padding = 2
        } else if (clean.endsWith("=")) {
            padding = 1
        }

        val numBytes = (clean.length * 3 / 4) - padding
        val result = ByteArray(numBytes)

        var buffer = 0
        var bitsCollected = 0
        var outIndex = 0

        for (ch in clean) {
            val code = ch.code
            if (code !in DECODE_TABLE.indices) continue
            val value = DECODE_TABLE[code]
            if (value == -1 && ch != '=') continue

            buffer = (buffer shl 6) or (value and 0x3F)
            bitsCollected += 6

            if (bitsCollected >= 8) {
                bitsCollected -= 8
                if (outIndex < numBytes) {
                    result[outIndex++] = ((buffer shr bitsCollected) and 0xFF).toByte()
                }
            }
        }

        return result
    }
}
