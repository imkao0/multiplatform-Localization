package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals

class LocaleDirectionTest {

    @Test
    fun standardDirections() {
        assertEquals(Direction.LTR, LocaleDirection.of(LocaleTag.parse("en")))
        assertEquals(Direction.LTR, LocaleDirection.of(LocaleTag.parse("fr")))

        assertEquals(Direction.RTL, LocaleDirection.of(LocaleTag.parse("ar")))
        assertEquals(Direction.RTL, LocaleDirection.of(LocaleTag.parse("he")))
        assertEquals(Direction.RTL, LocaleDirection.of(LocaleTag.parse("fa")))
    }

    @Test
    fun rtlGoldensTest() {
        val rtlTags = listOf(
            "he", "fa", "ur", "ps", "dv", "nqo", "yi", "ckb", "uz-Arab", "ff-Adlm", "pa-Arab"
        )
        for (tagStr in rtlTags) {
            val tag = LocaleTag.parse(tagStr)
            assertEquals(Direction.RTL, LocaleDirection.of(tag), "Tag $tagStr should resolve to RTL direction")
        }
    }

    @Test
    fun regionDrivenScriptOverrides() {
        // sd-IN is Devanagari script -> LTR
        assertEquals(Direction.LTR, LocaleDirection.of(LocaleTag.parse("sd-IN")))
        // sd defaults to Arabic script -> RTL
        assertEquals(Direction.RTL, LocaleDirection.of(LocaleTag.parse("sd")))

        // az-IR is Arabic script -> RTL
        assertEquals(Direction.RTL, LocaleDirection.of(LocaleTag.parse("az-IR")))
        // az defaults to Latin script -> LTR
        assertEquals(Direction.LTR, LocaleDirection.of(LocaleTag.parse("az")))
    }
}
