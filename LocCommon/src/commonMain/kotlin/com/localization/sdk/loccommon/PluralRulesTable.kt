package com.localization.sdk.loccommon

internal object PluralRulesTable {

    fun evaluate(language: String, operands: PluralOperands): PluralCategory {
        return when (language) {
            "zh", "ja", "ko", "vi", "th", "id", "ms", "km", "lo", "my" -> PluralCategory.OTHER

            "en", "de", "nl", "sv", "da", "no", "nb", "nn", "sw", "es", "it", "pt", "el", "et", "fi", "fy", "gl", "ne", "sq" -> {
                if (operands.i == 1L && operands.v == 0) PluralCategory.ONE else PluralCategory.OTHER
            }

            "fr", "ca" -> {
                if (operands.i == 0L || operands.i == 1L) PluralCategory.ONE else PluralCategory.OTHER
            }

            "ru", "uk", "be" -> {
                if (operands.v == 0) {
                    val rem10 = operands.i % 10
                    val rem100 = operands.i % 100
                    if (rem10 == 1L && rem100 != 11L) {
                        PluralCategory.ONE
                    } else if (rem10 in 2..4 && rem100 !in 12..14) {
                        PluralCategory.FEW
                    } else if (rem10 == 0L || rem10 in 5..9 || rem100 in 11..14) {
                        PluralCategory.MANY
                    } else {
                        PluralCategory.OTHER
                    }
                } else {
                    PluralCategory.OTHER
                }
            }

            "pl" -> {
                if (operands.v == 0) {
                    val rem10 = operands.i % 10
                    val rem100 = operands.i % 100
                    if (operands.i == 1L) {
                        PluralCategory.ONE
                    } else if (rem10 in 2..4 && rem100 !in 12..14) {
                        PluralCategory.FEW
                    } else if ((operands.i != 1L && rem10 in 0..1) || rem10 in 5..9 || rem100 in 12..14) {
                        PluralCategory.MANY
                    } else {
                        PluralCategory.OTHER
                    }
                } else {
                    PluralCategory.OTHER
                }
            }

            "ar" -> {
                when {
                    operands.n == 0.0 -> PluralCategory.ZERO
                    operands.n == 1.0 -> PluralCategory.ONE
                    operands.n == 2.0 -> PluralCategory.TWO
                    operands.v == 0 -> {
                        val rem100 = operands.i % 100
                        when (rem100) {
                            in 3..10 -> PluralCategory.FEW
                            in 11..99 -> PluralCategory.MANY
                            else -> PluralCategory.OTHER
                        }
                    }
                    else -> PluralCategory.OTHER
                }
            }

            "he" -> {
                if (operands.v == 0) {
                    when {
                        operands.i == 1L -> PluralCategory.ONE
                        operands.i == 2L -> PluralCategory.TWO
                        operands.i != 0L && operands.i % 10 == 0L -> PluralCategory.MANY
                        else -> PluralCategory.OTHER
                    }
                } else {
                    PluralCategory.OTHER
                }
            }

            else -> {
                // Default cardinal plural rule (1 = ONE, else OTHER)
                if (operands.i == 1L && operands.v == 0) PluralCategory.ONE else PluralCategory.OTHER
            }
        }
    }
}
