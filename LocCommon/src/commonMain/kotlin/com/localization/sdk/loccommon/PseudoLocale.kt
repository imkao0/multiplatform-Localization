package com.localization.sdk.loccommon

/**
 * Pseudo-locale transformation engine for testing layout overflow (`en-XA`) and RTL mirroring (`ar-XB`).
 */
public object PseudoLocale {

    public val EN_XA: LocaleTag = LocaleTag(language = "en", region = "XA")
    public val AR_XB: LocaleTag = LocaleTag(language = "ar", region = "XB")

    private val ACCENT_MAP = mapOf(
        'a' to 'ā', 'b' to 'ƀ', 'c' to 'ć', 'd' to 'đ', 'e' to 'ē', 'f' to 'ƒ',
        'g' to 'ğ', 'h' to 'ĥ', 'i' to 'ī', 'j' to 'ĵ', 'k' to 'ķ', 'l' to 'ľ',
        'm' to 'ɱ', 'n' to 'ñ', 'o' to 'ō', 'p' to 'ƥ', 'q' to 'ʠ', 'r' to 'ř',
        's' to 'ś', 't' to 'ŧ', 'u' to 'ū', 'v' to 'v', 'w' to 'ŵ', 'x' to 'x',
        'y' to 'ŷ', 'z' to 'ž',
        'A' to 'Ā', 'B' to 'Ɓ', 'C' to 'Ć', 'D' to 'Đ', 'E' to 'Ē', 'F' to 'Ƒ',
        'G' to 'Ğ', 'H' to 'Ĥ', 'I' to 'Ī', 'J' to 'Ĵ', 'K' to 'Ķ', 'L' to 'Ľ',
        'M' to 'Ʃ', 'N' to 'Ñ', 'O' to 'Ō', 'P' to 'Ƥ', 'Q' to 'Ǫ', 'R' to 'Ř',
        'S' to 'Ś', 'T' to 'Ŧ', 'U' to 'Ū', 'V' to 'V', 'W' to 'Ŵ', 'X' to 'X',
        'Y' to 'Ŷ', 'Z' to 'Ž'
    )

    public fun isPseudoLocale(tag: LocaleTag): Boolean {
        val str = tag.tag
        return str == "en-XA" || str == "ar-XB"
    }

    /**
     * Transforms [text] for pseudo-locale testing.
     * - `en-XA`: Accentuated characters + 40% length expansion (`[ŵōřľđ one two]`).
     * - `ar-XB`: RTL Bidi isolation + reversed characters (`[pľřōŴ]`).
     */
    public fun transform(text: String, pseudoTag: String): String {
        return when (pseudoTag) {
            "en-XA" -> transformEnXa(text)
            "ar-XB" -> transformArXb(text)
            else -> text
        }
    }

    private fun transformEnXa(text: String): String {
        val accented = text.map { ACCENT_MAP[it] ?: it }.joinToString("")
        val expansionLength = (text.length * 0.4).toInt().coerceAtLeast(4)
        val padding = " " + "one two three four five six seven eight nine ten".take(expansionLength)
        return "[$accented$padding]"
    }

    private fun transformArXb(text: String): String {
        val reversed = text.reversed()
        return "${BidiIsolation.RTI}[$reversed]${BidiIsolation.PDI}"
    }
}
