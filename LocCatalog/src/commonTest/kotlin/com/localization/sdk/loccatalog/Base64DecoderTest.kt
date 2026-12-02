package com.localization.sdk.loccatalog

import kotlin.test.Test
import kotlin.test.assertEquals

class Base64DecoderTest {

    @Test
    fun decodeString() {
        val input = "SGVsbG8gV29ybGQ=" // "Hello World"
        val bytes = Base64Decoder.decode(input)
        assertEquals("Hello World", bytes.decodeToString())
    }

    @Test
    fun decodeChunks() {
        val chunks = arrayOf("SGVsbG", "8gV29ybGQ=")
        val bytes = Base64Decoder.decodeChunks(chunks)
        assertEquals("Hello World", bytes.decodeToString())
    }
}
