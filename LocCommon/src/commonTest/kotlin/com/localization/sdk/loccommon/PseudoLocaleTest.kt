package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertTrue

class PseudoLocaleTest {

    @Test
    fun enXaAccentsAndExpandsText() {
        val result = PseudoLocale.transform("Welcome", "en-XA")
        assertTrue(result.startsWith("[Ŵēľćōɱē"))
        assertTrue(result.endsWith("]"))
        assertTrue(result.length > "Welcome".length)
    }

    @Test
    fun arXbEnforcesRtlIsolation() {
        val result = PseudoLocale.transform("Welcome", "ar-XB")
        assertTrue(result.startsWith(BidiIsolation.RTI))
        assertTrue(result.endsWith(BidiIsolation.PDI))
        assertTrue(result.contains("emocleW"))
    }
}
