package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus

class Day04 : Day(
    description = 4 - "Perilous Pier",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "Separate Barcodes",
            input = "day04",
            testInput = "day04_test_01",
            expectedTestResult = 16,
            solutionResult = 7835,
            solution = { input ->
                BarcodeSolver(input).instructionsForSeparateBarcodes()
            }
        )

        puzzle(
            description = 2 - "One Large Barcode",
            input = "day04",
            testInput = "day04_test_02",
            expectedTestResult = 16,
            solutionResult = 1832,
            solution = { input ->
                BarcodeSolver(input).instructionsForSingleBarcode()
            }
        )
    }
)

private class BarcodeSolver(private val barcodes: List<String>) {

    fun instructionsForSeparateBarcodes(): Int {
        return barcodes.sumOf { findShortestPatternLength(it) }
    }

    fun instructionsForSingleBarcode(): Int {
        return findShortestPatternLength(barcodes.joinToString(separator = ""))
    }

    fun findShortestPatternLength(barcode: String): Int {
        fun isValidPatternLength(patternLength: Int): Boolean {
            val pattern = barcode.take(patternLength).toCharArray()
            for (i in patternLength until barcode.length) {
                val patternIndex = i % patternLength
                val char = barcode[i]
                if (pattern[patternIndex] == '?') {
                    pattern[patternIndex] = char
                } else if (char != '?' && pattern[patternIndex] != char) {
                    return false
                }
            }
            return true
        }

        return (1..barcode.length).firstOrNull(::isValidPatternLength) ?: 0
    }
}
