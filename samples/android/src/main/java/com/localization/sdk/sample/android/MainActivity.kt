package com.localization.sdk.sample.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.localization.sdk.loccatalog.CatalogBundle
import com.localization.sdk.loccatalog.CatalogSet
import com.localization.sdk.loccommon.LocaleTag
import com.localization.sdk.loccommon.PluralKey
import com.localization.sdk.loccommon.StringKey
import com.localization.sdk.loccompose.LocalizationProvider
import com.localization.sdk.loccompose.localizedPlural
import com.localization.sdk.loccompose.localizedString
import com.localization.sdk.loccore.LocalizationInjection
import com.localization.sdk.loccore.MemoryLocalePreferenceStore
import com.localization.sdk.loccore.StubSystemLocaleProvider

object SampleKeys {
    val welcome = StringKey("welcome")
    val filesSelected = PluralKey("files_selected")
}

fun createSampleLocalization(): LocalizationInjection {
    val enCatalog = CatalogBundle(
        localeTag = "en",
        strings = mapOf("welcome" to "Welcome to Localization SDK"),
        plurals = mapOf("files_selected" to mapOf("one" to "1 file selected", "other" to "%1\$d files selected"))
    )

    val ptCatalog = CatalogBundle(
        localeTag = "pt-PT",
        strings = mapOf("welcome" to "Bem-vindo ao SDK de Localização"),
        plurals = mapOf("files_selected" to mapOf("one" to "1 ficheiro selecionado", "other" to "%1\$d ficheiros selecionados"))
    )

    val catalogSet = CatalogSet(
        mapOf("en" to enCatalog, "pt-PT" to ptCatalog)
    )

    val enTag = LocaleTag.parse("en")
    val ptTag = LocaleTag.parse("pt-PT")

    return LocalizationInjection.initialize(
        catalogSet = catalogSet,
        defaultLocale = enTag,
        supportedLocales = setOf(enTag, ptTag),
        systemLocaleProvider = StubSystemLocaleProvider(systemPreferences = listOf(enTag)),
        preferenceStore = MemoryLocalePreferenceStore()
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val localization = remember { createSampleLocalization() }
            MaterialTheme {
                LocalizationProvider(localization = localization) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = localizedString(SampleKeys.welcome))
                        Text(text = localizedPlural(SampleKeys.filesSelected, 21, 21))

                        Row(modifier = Modifier.padding(top = 16.dp)) {
                            Button(onClick = { localization.localeManager.setOverride(LocaleTag.parse("en")) }) {
                                Text("English")
                            }
                            Button(onClick = { localization.localeManager.setOverride(LocaleTag.parse("pt-PT")) }) {
                                Text("Portuguese")
                            }
                        }
                    }
                }
            }
        }
    }
}
