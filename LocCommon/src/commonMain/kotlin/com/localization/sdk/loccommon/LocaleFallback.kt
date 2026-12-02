package com.localization.sdk.loccommon

/**
 * Deterministic CLDR fallback chain generator.
 *
 * Computes the ordered sequence of fallback tags starting from a given [LocaleTag]
 * down to the root undefined tag ([LocaleTag.ROOT]).
 */
public object LocaleFallback {

    /**
     * Returns the complete ordered fallback chain for [startTag].
     *
     * Example:
     * - `pt-MZ` -> `[pt-MZ, pt-PT, pt, und]`
     * - `zh-Hant-TW` -> `[zh-Hant-TW, zh-Hant, und]` (script isolation: zh-Hant -> und)
     * - `en-US` -> `[en-US, en, und]`
     */
    public fun chainFor(startTag: LocaleTag): List<LocaleTag> {
        val result = mutableListOf<LocaleTag>()
        val visited = mutableSetOf<String>()

        var current: LocaleTag? = startTag
        while (current != null) {
            val tagStr = current.tag
            if (!visited.add(tagStr)) {
                // Prevent infinite loop if cyclic fallback occurs
                break
            }
            result.add(current)
            if (current.isRoot) {
                break
            }
            current = parentOf(current)
        }

        if (result.isEmpty() || !result.last().isRoot) {
            result.add(LocaleTag.ROOT)
        }

        return result
    }

    /**
     * Computes the immediate parent locale for [tag].
     *
     * Precedence:
     * 1. Explicit CLDR parent mapping from [ParentLocales] (e.g. `zh-Hant -> und`, `pt-MZ -> pt-PT`).
     * 2. Structural truncation:
     *    - `lang-Script-REGION` -> `lang-Script`
     *    - `lang-REGION` -> `lang`
     *    - `lang-Script` -> `lang`
     *    - `lang` -> `und`
     */
    public fun parentOf(tag: LocaleTag): LocaleTag {
        if (tag.isRoot) return LocaleTag.ROOT

        // 1. Explicit CLDR map lookup precedes structural truncation
        val explicitParent = ParentLocales.parentFor(tag.tag)
        if (explicitParent != null) {
            return LocaleTag.parse(explicitParent)
        }

        // 2. Structural truncation
        return when {
            tag.region != null && tag.script != null -> {
                LocaleTag(language = tag.language, script = tag.script)
            }
            tag.region != null -> {
                LocaleTag(language = tag.language)
            }
            tag.script != null -> {
                LocaleTag(language = tag.language)
            }
            else -> {
                LocaleTag.ROOT
            }
        }
    }
}
