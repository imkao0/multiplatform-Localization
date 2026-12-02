package com.localization.sdk.loccommon

/**
 * Standard CLDR 49 plural categories.
 */
public enum class PluralCategory {
    ZERO,
    ONE,
    TWO,
    FEW,
    MANY,
    OTHER;

    public companion object {
        public fun fromNameOrNull(name: String): PluralCategory? {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
    }
}
