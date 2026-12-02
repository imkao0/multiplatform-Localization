package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals

class LocaleResolverTest {

    private val supported = setOf("en", "fr", "pt-PT", "pt-BR").map { LocaleTag.parse(it) }.toSet()
    private val default = LocaleTag.parse("en")

    @Test
    fun manualOverrideTakesTopPrecedence() {
        val resolved = LocaleResolver.resolve(
            override = LocaleTag.parse("fr"),
            systemPerApp = LocaleTag.parse("pt-PT"),
            systemPreferences = listOf(LocaleTag.parse("en")),
            supported = supported,
            default = default
        )
        assertEquals("fr", resolved.tag)
    }

    @Test
    fun systemPerAppTakesPrecedenceOverSystemPreferences() {
        val resolved = LocaleResolver.resolve(
            override = null,
            systemPerApp = LocaleTag.parse("pt-MZ"),
            systemPreferences = listOf(LocaleTag.parse("en")),
            supported = supported,
            default = default
        )
        assertEquals("pt-PT", resolved.tag)
    }

    @Test
    fun systemPreferencesEvaluatesWhenNoOverrideOrPerApp() {
        val resolved = LocaleResolver.resolve(
            override = null,
            systemPerApp = null,
            systemPreferences = listOf(LocaleTag.parse("pt-BR")),
            supported = supported,
            default = default
        )
        assertEquals("pt-BR", resolved.tag)
    }
}
