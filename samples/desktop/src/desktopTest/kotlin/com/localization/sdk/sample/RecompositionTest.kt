package com.localization.sdk.sample

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.localization.sdk.loccommon.LocaleTag
import org.junit.Rule
import kotlin.test.Test

class RecompositionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun localeSwitchTriggersInstantRecomposition() {
        val localization = createSampleLocalization()

        composeTestRule.setContent {
            SampleContent(localization = localization)
        }

        // Verify initial English text
        composeTestRule.onNodeWithText("Welcome to Localization SDK").assertIsDisplayed()
        composeTestRule.onNodeWithText("21 files selected").assertIsDisplayed()

        // Switch to Portuguese
        localization.localeManager.setOverride(LocaleTag.parse("pt-PT"))

        // Verify instant recomposition to Portuguese
        composeTestRule.onNodeWithText("Bem-vindo ao SDK de Localização").assertIsDisplayed()
        composeTestRule.onNodeWithText("21 ficheiros selecionados").assertIsDisplayed()
    }
}
