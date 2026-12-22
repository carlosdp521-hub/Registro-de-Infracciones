package com.example.carlos_dipiazza_herpm1305_15

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RutValidatorTest {
    @Test
    fun acceptsValidRutWithAndWithoutFormatting() {
        assertTrue(RutValidator.isValid("12.345.678-5"))
        assertTrue(RutValidator.isValid("123456785"))
        assertTrue(RutValidator.isValid("11.111.111-1"))
    }

    @Test
    fun rejectsInvalidCheckDigit() {
        assertFalse(RutValidator.isValid("12.345.678-4"))
    }

    @Test
    fun rejectsEmptyMalformedAndZeroRut() {
        listOf("", " ", "0-0", "123", "12.ABC.678-5", "123456789K").forEach {
            assertFalse("Expected invalid RUT: $it", RutValidator.isValid(it))
        }
    }

    @Test
    fun acceptsUppercaseKVerifier() {
        assertTrue(RutValidator.isValid("76.086.428-5"))
    }
}
