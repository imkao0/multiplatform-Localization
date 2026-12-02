package com.localization.sdk.loccore

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MessageFormatTest {

    @Test
    fun formatsPositionalArguments() {
        val result = MessageFormat.format("Hello %1\$s, you have %2\$d items", "Alice", 5)
        assertEquals("Hello Alice, you have 5 items", result)
    }

    @Test
    fun formatsReorderedArguments() {
        val result = MessageFormat.format("Item %2\$d belongs to %1\$s", "Bob", 42)
        assertEquals("Item 42 belongs to Bob", result)
    }

    @Test
    fun handlesEscapedPercent() {
        val result = MessageFormat.format("Discount of 50%% applied to %1\$s", "Shoes")
        assertEquals("Discount of 50% applied to Shoes", result)
    }

    @Test
    fun throwsOnMissingArgument() {
        assertFailsWith<IllegalArgumentException> {
            MessageFormat.format("Need two args: %1\$s and %2\$s", "OnlyOne")
        }
    }
}
