package com.localization.sdk.loccommon

internal object RtlLocales {

    val RTL_SCRIPTS: Set<String> = setOf(
        "Arab", "Hebr", "Thaa", "Syrc", "Adlm", "Rohg", "Nkoo", "Mand", "Mend", "Sarb", "Snbw", "Yezi"
    )

    val RTL_LANGUAGES: Set<String> = setOf(
        "ar", "he", "fa", "ur", "ps", "dv", "nqo", "yi", "ckb", "ks", "ug", "sd"
    )

    val REGION_RTL_OVERRIDES: Map<String, Boolean> = mapOf(
        "az-IR" to true,  // az-Arab-IR -> RTL
        "sd-IN" to false  // sd-Deva-IN -> LTR
    )

    fun isRtl(tag: LocaleTag): Boolean {
        // 1. Region override check
        val fullTag = tag.tag
        val regionOverride = REGION_RTL_OVERRIDES[fullTag]
        if (regionOverride != null) return regionOverride

        // 2. Explicit script check
        if (tag.script != null) {
            return RTL_SCRIPTS.contains(tag.script)
        }

        // 3. Primary language check
        return RTL_LANGUAGES.contains(tag.language)
    }
}
