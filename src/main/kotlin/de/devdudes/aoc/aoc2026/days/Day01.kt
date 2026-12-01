package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus
import de.devdudes.aoc.helpers.productOf

class Day01 : Day(
    description = 1 - "Dusty Shed",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "Three most common IDs",
            input = "day01",
            testInput = "day01_test",
            expectedTestResult = 186_276L,
            solutionResult = 399_060_480L,
            solution = { input ->
                input.map { it.toLong() }
                    .groupBy { it }
                    .entries.sortedBy { it.value.size }
                    .takeLast(3)
                    .productOf { it.key }
            }
        )

        puzzle(
            description = 2 - "Three least common IDs",
            input = "day01",
            testInput = "day01_test",
            expectedTestResult = 193_050L,
            solutionResult = 539_944_710L,
            solution = { input ->
                input.map { it.toLong() }
                    .groupBy { it }
                    .entries.sortedByDescending { it.value.size }
                    .takeLast(3)
                    .productOf { it.key }
            }
        )
    }
)
