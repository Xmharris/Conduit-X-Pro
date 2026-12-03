package com.example.calculator

import kotlin.math.abs
import kotlin.math.roundToInt

object FractionFormatter {

    /**
     * Converts a decimal inch value to standard contractor fraction format (1/16" precision).
     * e.g. 14.375 -> 14 3/8"
     * e.g. 7.1875 -> 7 3/16"
     * e.g. 0.5 -> 1/2"
     */
    fun format(value: Double, showDecimalHint: Boolean = true): String {
        if (value.isNaN() || value.isInfinite()) return "0\""
        if (value < 0.0) return "-${format(-value, showDecimalHint)}"

        val wholePart = value.toInt()
        val fractionalPart = value - wholePart

        // Round to nearest 1/16
        var sixteenths = (fractionalPart * 16.0).roundToInt()
        var adjustedWhole = wholePart

        if (sixteenths == 16) {
            sixteenths = 0
            adjustedWhole += 1
        }

        val fractionString = when (sixteenths) {
            0 -> if (adjustedWhole == 0) "0\"" else "$adjustedWhole\""
            2 -> formatWithWhole(adjustedWhole, "1/8\"")
            4 -> formatWithWhole(adjustedWhole, "1/4\"")
            6 -> formatWithWhole(adjustedWhole, "3/8\"")
            8 -> formatWithWhole(adjustedWhole, "1/2\"")
            10 -> formatWithWhole(adjustedWhole, "5/8\"")
            12 -> formatWithWhole(adjustedWhole, "3/4\"")
            14 -> formatWithWhole(adjustedWhole, "7/8\"")
            else -> formatWithWhole(adjustedWhole, "$sixteenths/16\"")
        }

        return if (showDecimalHint && sixteenths != 0) {
            "$fractionString (${String.format("%.2f", value)}\")"
        } else {
            fractionString
        }
    }

    fun formatFractionOnly(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "0\""
        val wholePart = value.toInt()
        val fractionalPart = value - wholePart

        var sixteenths = (fractionalPart * 16.0).roundToInt()
        var adjustedWhole = wholePart

        if (sixteenths == 16) {
            sixteenths = 0
            adjustedWhole += 1
        }

        return when (sixteenths) {
            0 -> if (adjustedWhole == 0) "0\"" else "$adjustedWhole\""
            2 -> formatWithWhole(adjustedWhole, "1/8\"")
            4 -> formatWithWhole(adjustedWhole, "1/4\"")
            6 -> formatWithWhole(adjustedWhole, "3/8\"")
            8 -> formatWithWhole(adjustedWhole, "1/2\"")
            10 -> formatWithWhole(adjustedWhole, "5/8\"")
            12 -> formatWithWhole(adjustedWhole, "3/4\"")
            14 -> formatWithWhole(adjustedWhole, "7/8\"")
            else -> formatWithWhole(adjustedWhole, "$sixteenths/16\"")
        }
    }

    private fun formatWithWhole(whole: Int, fraction: String): String {
        return if (whole == 0) fraction else "$whole $fraction"
    }

    /**
     * Parses standard decimal or fraction string entered by user,
     * e.g., "14.375", "14 3/8", "3/4", "12"
     */
    fun parseInput(input: String): Double? {
        val trimmed = input.trim().replace("\"", "").replace("in", "")
        if (trimmed.isEmpty()) return null

        // Try direct double
        trimmed.toDoubleOrNull()?.let { return it }

        // Try fraction format like "14 3/8" or "3/8"
        val parts = trimmed.split(" ").filter { it.isNotBlank() }
        if (parts.size == 2) {
            val whole = parts[0].toDoubleOrNull() ?: return null
            val frac = parseFraction(parts[1]) ?: return null
            return whole + frac
        } else if (parts.size == 1 && parts[0].contains("/")) {
            return parseFraction(parts[0])
        }

        return null
    }

    private fun parseFraction(str: String): Double? {
        val slashIndex = str.indexOf('/')
        if (slashIndex <= 0 || slashIndex >= str.length - 1) return null
        val num = str.substring(0, slashIndex).toDoubleOrNull() ?: return null
        val den = str.substring(slashIndex + 1).toDoubleOrNull() ?: return null
        if (den == 0.0) return null
        return num / den
    }
}
