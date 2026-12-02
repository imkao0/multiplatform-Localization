package com.localization.sdk.loccommon

/**
 * Evaluates the CLDR plural category for a target [LocaleTag] and numeric input.
 */
public object PluralRules {

    public fun categoryFor(tag: LocaleTag, value: Int): PluralCategory {
        return categoryFor(tag, PluralOperands.from(value))
    }

    public fun categoryFor(tag: LocaleTag, value: Long): PluralCategory {
        return categoryFor(tag, PluralOperands.from(value))
    }

    public fun categoryFor(tag: LocaleTag, value: Double): PluralCategory {
        return categoryFor(tag, PluralOperands.from(value))
    }

    public fun categoryFor(tag: LocaleTag, decimalString: String): PluralCategory {
        return categoryFor(tag, PluralOperands.fromDecimalString(decimalString))
    }

    public fun categoryFor(tag: LocaleTag, operands: PluralOperands): PluralCategory {
        return PluralRulesTable.evaluate(tag.language, operands)
    }
}
