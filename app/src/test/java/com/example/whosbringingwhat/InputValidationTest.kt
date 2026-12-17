package com.example.whosbringingwhat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InputValidationTest {
    @Test
    fun acceptsPositiveWholeQuantities() {
        val cases: Map<String, Int?> = mapOf(
            "1" to 1,
            "12" to 12,
            "0012" to 12,
            " 12 " to 12,
            Int.MAX_VALUE.toString() to Int.MAX_VALUE
        )
        cases.forEach { (input, expected) ->
            assertEquals("Quantity: $input", expected, parseItemQuantity(input))
        }
    }

    @Test
    fun rejectsZeroAndNegativeQuantities() {
        listOf("0", "00", "-1", "-12", Int.MIN_VALUE.toString()).forEach {
            assertNull("Quantity must be positive: $it", parseItemQuantity(it))
        }
    }

    @Test
    fun rejectsDecimalsInsteadOfTurningThemIntoLargerQuantities() {
        listOf("1.5", "0.5", "1,5", "2.0").forEach {
            assertNull("Decimal quantity: $it", parseItemQuantity(it))
        }
    }

    @Test
    fun rejectsBlankAndMalformedQuantities() {
        listOf("", " ", "one", "1a2", "1 2", "1_000", "1e3").forEach {
            assertNull("Malformed quantity: $it", parseItemQuantity(it))
        }
    }

    @Test
    fun rejectsQuantitiesOutsideTheIntegerRange() {
        listOf("2147483648", "99999999999999999999").forEach {
            assertNull("Quantity overflow: $it", parseItemQuantity(it))
        }
    }

    @Test
    fun acceptsRealCodeShapeAndNormalizesCase() {
        assertEquals("K7M2Q9", normalizeInviteCode("K7M2Q9"))
        assertEquals("K7M2Q9", normalizeInviteCode("k7m2q9"))
    }

    @Test
    fun acceptsPastedCodesWithSurroundingWhitespace() {
        assertEquals("K7M2Q9", normalizeInviteCode("  k7m2q9  "))
        assertEquals("K7M2Q9", normalizeInviteCode("\nK7M2Q9\r\n"))
    }

    @Test
    fun rejectsCodesWithTheWrongLengthInsteadOfTruncatingThem() {
        listOf("", " ", "K7M2Q", "K7M2Q9X").forEach {
            assertNull("Code length: $it", normalizeInviteCode(it))
        }
    }

    @Test
    fun rejectsPunctuationAndInternalWhitespace() {
        listOf("K7M-29", "K7M 29", "K7M.29", "K7M\n29").forEach {
            assertNull("Malformed code: $it", normalizeInviteCode(it))
        }
    }

    @Test
    fun rejectsNonAsciiCharactersBeforeUppercaseExpansion() {
        listOf("ßABCD", "K7M2Qé", "１２３４５６").forEach {
            assertNull("Unsupported code character: $it", normalizeInviteCode(it))
        }
    }
}
