package com.localization.sdk.loccommon

import kotlin.math.abs

/**
 * CLDR plural rule operands parsed from a number or decimal string representation.
 *
 * Operands according to Unicode TR35:
 * - `n`: Absolute value of the source number.
 * - `i`: Integer digits of `n`.
 * - `v`: Number of visible fraction digits, including trailing zeros.
 * - `w`: Number of visible fraction digits, excluding trailing zeros.
 * - `f`: Visible fraction digits as an integer with trailing zeros.
 * - `t`: Visible fraction digits as an integer without trailing zeros.
 * - `e`: Compact decimal exponent (default 0).
 */
public data class PluralOperands(
    public val n: Double,
    public val i: Long,
    public val v: Int = 0,
    public val w: Int = 0,
    public val f: Long = 0L,
    public val t: Long = 0L,
    public val e: Int = 0
) {

    public companion object {
        public fun from(value: Long): PluralOperands {
            val absVal = abs(value)
            return PluralOperands(
                n = absVal.toDouble(),
                i = absVal,
                v = 0,
                w = 0,
                f = 0L,
                t = 0L,
                e = 0
            )
        }

        public fun from(value: Int): PluralOperands = from(value.toLong())

        public fun from(value: Double): PluralOperands {
            val formatted = value.toString()
            return fromDecimalString(formatted)
        }

        public fun fromDecimalString(raw: String): PluralOperands {
            val trimmed = raw.trim()
            val clean = if (trimmed.startsWith('-')) trimmed.substring(1) else trimmed

            val dotIndex = clean.indexOf('.')
            if (dotIndex == -1) {
                val integerVal = clean.toLongOrNull() ?: 0L
                return PluralOperands(
                    n = integerVal.toDouble(),
                    i = integerVal,
                    v = 0,
                    w = 0,
                    f = 0L,
                    t = 0L,
                    e = 0
                )
            }

            val intPartStr = clean.substring(0, dotIndex)
            val fracPartStr = clean.substring(dotIndex + 1)

            val iVal = intPartStr.toLongOrNull() ?: 0L
            val nVal = clean.toDoubleOrNull() ?: iVal.toDouble()

            val vVal = fracPartStr.length
            val fVal = fracPartStr.toLongOrNull() ?: 0L

            val trimmedFrac = fracPartStr.trimEnd('0')
            val wVal = trimmedFrac.length
            val tVal = if (trimmedFrac.isEmpty()) 0L else trimmedFrac.toLongOrNull() ?: 0L

            return PluralOperands(
                n = abs(nVal),
                i = abs(iVal),
                v = vVal,
                w = wVal,
                f = fVal,
                t = tVal,
                e = 0
            )
        }
    }
}
