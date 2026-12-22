package com.example.carlos_dipiazza_herpm1305_15

import java.util.Locale

/**
 * Validates Chilean RUT values using the módulo 11 check digit.
 * Accepts common formatting with dots and an optional hyphen.
 */
object RutValidator {
    fun isValid(value: String): Boolean {
        val normalized = value.trim()
            .uppercase(Locale.ROOT)
            .replace(".", "")
            .replace("-", "")
            .replace(" ", "")

        if (!normalized.matches(Regex("""^\d{1,8}[0-9K]$"""))) {
            return false
        }

        val body = normalized.dropLast(1)
        val number = body.toLongOrNull() ?: return false
        if (number <= 0L) return false

        var factor = 2
        var sum = 0
        for (digit in body.reversed()) {
            sum += digit.digitToInt() * factor
            factor = if (factor == 7) 2 else factor + 1
        }

        val remainder = 11 - (sum % 11)
        val expected = when (remainder) {
            11 -> '0'
            10 -> 'K'
            else -> ('0'.code + remainder).toChar()
        }

        return normalized.last() == expected
    }
}
