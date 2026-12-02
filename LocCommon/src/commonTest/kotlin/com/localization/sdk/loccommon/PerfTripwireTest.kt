package com.localization.sdk.loccommon

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.TimeSource

class PerfTripwireTest {

    @Test
    fun tagParsingTripwire() {
        val clock = TimeSource.Monotonic
        val mark = clock.markNow()

        val iterations = 100_000
        repeat(iterations) {
            LocaleTag.parse("zh-Hant-TW")
            LocaleTag.parse("pt-MZ")
            LocaleTag.parse("en-US")
        }

        val elapsed = mark.elapsedNow()
        assertTrue(
            elapsed.inWholeMilliseconds < 5000,
            "100k tag parses took ${elapsed.inWholeMilliseconds}ms (must be < 5000ms)"
        )
    }

    @Test
    fun fallbackChainTripwire() {
        val tag = LocaleTag.parse("pt-MZ")
        val clock = TimeSource.Monotonic
        val mark = clock.markNow()

        val iterations = 100_000
        repeat(iterations) {
            LocaleFallback.chainFor(tag)
        }

        val elapsed = mark.elapsedNow()
        assertTrue(
            elapsed.inWholeMilliseconds < 5000,
            "100k fallback chain generations took ${elapsed.inWholeMilliseconds}ms (must be < 5000ms)"
        )
    }

    @Test
    fun pluralRulesTripwire() {
        val ruTag = LocaleTag.parse("ru")
        val clock = TimeSource.Monotonic
        val mark = clock.markNow()

        val iterations = 100_000
        repeat(iterations) {
            PluralRules.categoryFor(ruTag, 101)
            PluralRules.categoryFor(ruTag, 21)
            PluralRules.categoryFor(ruTag, 5)
        }

        val elapsed = mark.elapsedNow()
        assertTrue(
            elapsed.inWholeMilliseconds < 5000,
            "100k plural evaluations took ${elapsed.inWholeMilliseconds}ms (must be < 5000ms)"
        )
    }
}
