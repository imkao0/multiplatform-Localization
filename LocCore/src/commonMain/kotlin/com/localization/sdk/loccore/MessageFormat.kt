package com.localization.sdk.loccore

/**
 * Positional argument substitution engine for localized message patterns.
 *
 * Supports positional specifiers (`%1$s`, `%2$d`), unindexed specifiers (`%s`, `%d`), and escaped percent (`%%`).
 */
public object MessageFormat {

    private val POSITIONAL_REGEX = Regex("""%(\d+\$)?[-#+ 0,(<]*\d*(\.\d+)?([a-zA-Z%])""")

    /**
     * Formats [pattern] by substituting [args].
     *
     * @throws IllegalArgumentException if required positional arguments are missing or invalid.
     */
    @Throws(IllegalArgumentException::class)
    public fun format(pattern: String, vararg args: Any?): String {
        if (args.isEmpty()) return pattern.replace("%%", "%")

        var autoIndex = 1
        val result = StringBuilder()
        var lastEnd = 0

        for (match in POSITIONAL_REGEX.findAll(pattern)) {
            result.append(pattern.substring(lastEnd, match.range.first))
            lastEnd = match.range.last + 1

            val token = match.value
            if (token == "%%") {
                result.append("%")
                continue
            }

            val indexGroup = match.groups[1]?.value
            val typeChar = match.groups[3]?.value?.firstOrNull() ?: 's'

            val argIndex = if (indexGroup != null) {
                indexGroup.removeSuffix("$").toIntOrNull() ?: autoIndex++
            } else {
                autoIndex++
            }

            val zeroBasedIndex = argIndex - 1
            if (zeroBasedIndex !in args.indices) {
                throw IllegalArgumentException(
                    "Missing argument at position %$argIndex for pattern '$pattern' (provided ${args.size} arguments)"
                )
            }

            val rawArg = args[zeroBasedIndex]
            val formatted = when (typeChar) {
                's', 'S' -> rawArg?.toString() ?: "null"
                'd', 'i' -> {
                    when (rawArg) {
                        is Number -> rawArg.toLong().toString()
                        else -> rawArg?.toString() ?: "null"
                    }
                }
                'f', 'g' -> {
                    when (rawArg) {
                        is Number -> rawArg.toDouble().toString()
                        else -> rawArg?.toString() ?: "null"
                    }
                }
                else -> rawArg?.toString() ?: "null"
            }

            result.append(formatted)
        }

        result.append(pattern.substring(lastEnd))
        return result.toString()
    }
}
