package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FallbackTerminationTest {

    @Test
    fun verifyExhaustiveTermination() {
        val sampleTags = listOf(
            "en", "en-US", "en-GB", "en-150",
            "zh-Hant", "zh-Hant-TW", "zh-Hans", "zh-CN",
            "pt-BR", "pt-MZ", "pt-PT",
            "hi-Latn", "sr-Latn", "nb", "nn", "no",
            "az-IR", "sd-IN", "root", "und"
        )

        for (tagStr in sampleTags) {
            val tag = LocaleTag.parse(tagStr)
            val chain = LocaleFallback.chainFor(tag)
            assertTrue(chain.isNotEmpty(), "Chain should not be empty for $tagStr")
            assertEquals("und", chain.last().tag, "Chain for $tagStr must terminate at 'und'")
            // Verify no duplicates (acyclic)
            val tagsInChain = chain.map { it.tag }
            assertEquals(tagsInChain.size, tagsInChain.toSet().size, "Chain for $tagStr must not contain duplicate tags")
        }
    }
}
