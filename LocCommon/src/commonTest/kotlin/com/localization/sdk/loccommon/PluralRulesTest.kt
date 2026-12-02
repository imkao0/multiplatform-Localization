package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals

class PluralRulesTest {

    @Test
    fun englishPluralRulesWithFractionDigits() {
        val enTag = LocaleTag.parse("en")

        assertEquals(PluralCategory.ONE, PluralRules.categoryFor(enTag, 1))
        assertEquals(PluralCategory.OTHER, PluralRules.categoryFor(enTag, 2))

        // English "1.0" has visible fraction digits v=1, evaluating to OTHER
        assertEquals(PluralCategory.OTHER, PluralRules.categoryFor(enTag, "1.0"))
        // English "1" has v=0, evaluating to ONE
        assertEquals(PluralCategory.ONE, PluralRules.categoryFor(enTag, "1"))
    }

    @Test
    fun polishVsRussianOn101() {
        val ruTag = LocaleTag.parse("ru")
        val plTag = LocaleTag.parse("pl")

        // Russian 101 -> ONE
        assertEquals(PluralCategory.ONE, PluralRules.categoryFor(ruTag, 101))
        assertEquals(PluralCategory.MANY, PluralRules.categoryFor(ruTag, 5))

        // Polish 101 -> MANY
        assertEquals(PluralCategory.MANY, PluralRules.categoryFor(plTag, 101))
        assertEquals(PluralCategory.FEW, PluralRules.categoryFor(plTag, 22))
    }

    @Test
    fun frenchPluralRules() {
        val frTag = LocaleTag.parse("fr")

        assertEquals(PluralCategory.ONE, PluralRules.categoryFor(frTag, 0))
        assertEquals(PluralCategory.ONE, PluralRules.categoryFor(frTag, 1))
        assertEquals(PluralCategory.OTHER, PluralRules.categoryFor(frTag, 2))
    }

    @Test
    fun arabicPluralRules() {
        val arTag = LocaleTag.parse("ar")

        assertEquals(PluralCategory.ZERO, PluralRules.categoryFor(arTag, 0))
        assertEquals(PluralCategory.ONE, PluralRules.categoryFor(arTag, 1))
        assertEquals(PluralCategory.TWO, PluralRules.categoryFor(arTag, 2))
        assertEquals(PluralCategory.FEW, PluralRules.categoryFor(arTag, 5))
        assertEquals(PluralCategory.MANY, PluralRules.categoryFor(arTag, 11))
    }
}
