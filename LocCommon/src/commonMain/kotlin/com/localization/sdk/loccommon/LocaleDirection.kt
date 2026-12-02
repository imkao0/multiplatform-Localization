package com.localization.sdk.loccommon

public enum class Direction {
    LTR,
    RTL;

    public val isRtl: Boolean get() = this == RTL
    public val isLtr: Boolean get() = this == LTR
}

public object LocaleDirection {

    public fun of(tag: LocaleTag): Direction {
        return if (RtlLocales.isRtl(tag)) Direction.RTL else Direction.LTR
    }
}

/**
 * Unicode Bidi isolation markers for formatting mixed-direction strings safely.
 */
public object BidiIsolation {
    public const val LTI: String = "\u2066" // Left-to-Right Isolate
    public const val RTI: String = "\u2067" // Right-to-Left Isolate
    public const val FSI: String = "\u2068" // First Strong Isolate
    public const val PDI: String = "\u2069" // Pop Directional Isolate

    public fun isolate(text: String, direction: Direction): String {
        val prefix = if (direction == Direction.RTL) RTI else LTI
        return "$prefix$text$PDI"
    }
}
