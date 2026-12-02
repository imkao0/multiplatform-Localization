package com.localization.sdk.loccommon

/**
 * Immutable model representing a normalized BCP-47 language tag.
 *
 * Examples:
 * - `en` (language: "en")
 * - `en-US` (language: "en", region: "US")
 * - `zh-Hant-TW` (language: "zh", script: "Hant", region: "TW")
 * - `und` (undefined / root fallback tag)
 */
public data class LocaleTag(
    public val language: String,
    public val script: String? = null,
    public val region: String? = null,
    public val extensions: Map<Char, String> = emptyMap()
) : Comparable<LocaleTag> {

    /**
     * Canonical string representation (e.g. "zh-Hant-TW", "en-US", "und").
     */
    public val tag: String = buildString {
        append(language)
        if (script != null) {
            append('-')
            append(script)
        }
        if (region != null) {
            append('-')
            append(region)
        }
        if (extensions.isNotEmpty()) {
            for ((key, value) in extensions.entries.sortedBy { it.key }) {
                append('-')
                append(key)
                append('-')
                append(value)
            }
        }
    }

    public val isRoot: Boolean get() = language == ROOT_LANGUAGE

    override fun compareTo(other: LocaleTag): Int = tag.compareTo(other.tag)

    override fun toString(): String = tag

    public companion object {
        public const val ROOT_LANGUAGE: String = "und"

        public val ROOT: LocaleTag = LocaleTag(language = ROOT_LANGUAGE)

        /**
         * Parses a BCP-47 language tag string into a normalized [LocaleTag].
         *
         * Normalization rules:
         * - Language is lowercased (e.g. "ZH" -> "zh", "ROOT" -> "und", "" -> "und").
         * - Script is Titlecased 4-letter code (e.g. "hant" -> "Hant").
         * - Region is Uppercased 2-letter or 3-digit code (e.g. "tw" -> "TW").
         * - Legacy "root" or "" tag is mapped to [ROOT_LANGUAGE] ("und").
         */
        public fun parse(raw: String): LocaleTag {
            if (raw.isBlank()) return ROOT
            return parseOrNull(raw) ?: throw IllegalArgumentException("Invalid BCP-47 locale tag: '$raw'")
        }

        /**
         * Parses a BCP-47 tag, returning `null` if the tag is empty or malformed.
         */
        public fun parseOrNull(raw: String?): LocaleTag? {
            if (raw == null) return null
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return null
            if (trimmed.equals("root", ignoreCase = true) || trimmed.equals("und", ignoreCase = true)) {
                return ROOT
            }

            // Normalize delimiters (_ -> -)
            val parts = trimmed.replace('_', '-').split('-')
            if (parts.isEmpty()) return null

            val firstPart = parts[0].lowercase()
            val language = when (firstPart) {
                "root", "und" -> ROOT_LANGUAGE
                else -> {
                    if (!isValidSubtag(firstPart)) return null
                    firstPart
                }
            }

            var script: String? = null
            var region: String? = null
            val extensions = mutableMapOf<Char, String>()

            var index = 1
            // Check for script (4 letters)
            if (index < parts.size && parts[index].length == 4 && parts[index].all { it.isLetter() }) {
                script = parts[index].lowercase().replaceFirstChar { it.uppercase() }
                index++
            }

            // Check for region (2 letters or 3 digits)
            if (index < parts.size) {
                val candidate = parts[index]
                if ((candidate.length == 2 && candidate.all { it.isLetter() }) ||
                    (candidate.length == 3 && candidate.all { it.isDigit() })
                ) {
                    region = candidate.uppercase()
                    index++
                }
            }

            // Parse remaining singleton extensions (e.g. u-attr)
            while (index < parts.size) {
                val part = parts[index]
                if (part.length == 1 && part[0].isLetterOrDigit()) {
                    val key = part[0].lowercaseChar()
                    index++
                    val values = mutableListOf<String>()
                    while (index < parts.size && parts[index].length > 1) {
                        values.add(parts[index].lowercase())
                        index++
                    }
                    if (values.isNotEmpty()) {
                        extensions[key] = values.joinToString("-")
                    }
                } else {
                    index++
                }
            }

            return LocaleTag(
                language = language,
                script = script,
                region = region,
                extensions = extensions
            )
        }

        private fun isValidSubtag(str: String): Boolean {
            return str.length in 1..8 && str.all { it.isLetterOrDigit() }
        }
    }
}
