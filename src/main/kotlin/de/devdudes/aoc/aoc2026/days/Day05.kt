package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus

class Day05 : Day(
    description = 5 - "Rhythmic Factory",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "At most 3 button presses",
            input = "day05",
            testInput = "day05_test",
            expectedTestResult = 4_268,
            solutionResult = 24_972,
            solution = { input ->
                FancyMicrowave(input).calculateReachableNumbers(3)
            }
        )

        puzzle(
            description = 2 - "Any button presses with limit of 4 digits",
            input = "day05",
            testInput = "day05_test",
            expectedTestResult = 35_332_647,
            solutionResult = 38_828_852,
            solution = { input ->
                FancyMicrowave(input).calculateReachableNumbersWithAnyButtonPresses()
            }
        )
    }
)

private class FancyMicrowave(input: List<String>) {

    sealed class Operation(val applyTo: (value: Int) -> Int) {
        data object Del : Operation(applyTo = { it / 10 })
        data object Oct : Operation(applyTo = { it.toString(8).toInt() })
        data class Digit(val value: Char) : Operation(applyTo = { it * 10 + value.digitToInt() })
        data class Multiply(val value: Char) : Operation(applyTo = { it * value.digitToInt() })
        data class Divide(val value: Char) : Operation(applyTo = { it / value.digitToInt() })
        data class Replace(val old: Char, val new: Char) : Operation(applyTo = { it.toString().replace(old, new).toInt() })
    }

    private val operations = input.first()
        .split(" ")
        .map { rawOperation ->
            // remove "[" and "]"
            val trimmed = rawOperation.drop(1).dropLast(1)
            when {
                trimmed == "oct" -> Operation.Oct
                trimmed == "bksp" -> Operation.Del
                trimmed.contains("->") -> Operation.Replace(trimmed.first(), trimmed.last())
                trimmed.first().isDigit() -> Operation.Digit(trimmed.first())
                trimmed.first() == '*' -> Operation.Multiply(trimmed.last())
                trimmed.first() == '/' -> Operation.Divide(trimmed.last())
                else -> error("Unsupported operation: $rawOperation")
            }
        }

    fun calculateReachableNumbers(maxButtonPresses: Int): Int {
        val foundNumber = mutableSetOf(0)
        val queuedNumbers = mutableListOf(0 to 0) // number calculated and count of operations to reach it

        while (queuedNumbers.isNotEmpty()) {
            val (number, operationsApplied) = queuedNumbers.removeFirst()
            operations.forEach { operation ->
                val result = operation.applyTo(number)
                if (operationsApplied < maxButtonPresses && foundNumber.add(result)) {
                    queuedNumbers.add(result to operationsApplied + 1)
                }
            }
        }

        return foundNumber.sum()
    }

    fun calculateReachableNumbersWithAnyButtonPresses(): Int {
        val foundNumber = mutableSetOf(0)
        val queuedNumbers = mutableListOf(0)

        while (queuedNumbers.isNotEmpty()) {
            val number = queuedNumbers.removeFirst()
            operations.forEach { operation ->
                val result = operation.applyTo(number)
                if (result < 10_000 && foundNumber.add(result)) {
                    queuedNumbers.add(result)
                }
            }
        }

        return foundNumber.sum()
    }
}
