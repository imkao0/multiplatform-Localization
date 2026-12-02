package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals

class PluralOperandsTest {

    @Test
    fun integerOperands() {
        val ops = PluralOperands.from(101L)
        assertEquals(101.0, ops.n)
        assertEquals(101L, ops.i)
        assertEquals(0, ops.v)
        assertEquals(0, ops.w)
        assertEquals(0L, ops.f)
        assertEquals(0L, ops.t)
    }

    @Test
    fun decimalStringOperandsWithTrailingZeros() {
        val ops = PluralOperands.fromDecimalString("1.00")
        assertEquals(1.0, ops.n)
        assertEquals(1L, ops.i)
        assertEquals(2, ops.v) // two visible fraction digits
        assertEquals(0, ops.w) // zero non-zero fraction digits
        assertEquals(0L, ops.f)
        assertEquals(0L, ops.t)
    }

    @Test
    fun decimalStringOperandsWithFraction() {
        val ops = PluralOperands.fromDecimalString("1.050")
        assertEquals(1.05, ops.n)
        assertEquals(1L, ops.i)
        assertEquals(3, ops.v)
        assertEquals(2, ops.w) // "05" -> length 2
        assertEquals(50L, ops.f)
        assertEquals(5L, ops.t) // "05" -> 5
    }
}
