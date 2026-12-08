package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus
import kotlin.math.sqrt

class Day08 : Day(
    description = 8 - "Word Pass",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "Password",
            input = "day08",
            testInput = "day08_test",
            expectedTestResult = "dceacbed",
            solutionResult = "hnnrsmtrnbhrpsmh",
            solution = { input ->
                PassPasswordWordSolver(input).calculatePassword()
            }
        )

        puzzle(
            description = 2 - "Password with index offset 100_000_000_000_000L",
            input = "day08",
            testInput = "day08_test",
            expectedTestResult = "edebcaac",
            solutionResult = "shmtrnbpprhmtbps",
            solution = { input ->
                PassPasswordWordSolver(input).calculatePasswordFast(startOffset = 100_000_000_000_000L)
            }
        )
    }
)

private class PassPasswordWordSolver(input: List<String>) {
    private val seed = input[0].split(" ").last()
    private val start = input[1].split(" ").last().toInt()
    private val length = input[2].split(" ").last().toInt()

    fun calculatePassword(): String {
        var sequence = seed
        var step = 1
        while (sequence.length < start + length + 1) {
            sequence += sequence.substring(step - 1, 2 * step - 1).reversed()
            step++
        }
        return sequence.substring(start - 1, start + length - 1)
    }

    fun calculatePasswordFast(startOffset: Long = 0): String {
        // calculate index recursively (password algorithm constructs triangle numbers. Each iteration creates one additional char
        // -> so when all added strings places under each other a triangle appears):
        //                      abcde
        //                        a
        //                       cb
        //                       edc
        //                      caed
        //                      ebcae
        //                     cdebca
        //                     accdebc
        //                    deaccdeb
        //                    bedeaccde
        //                   acbedeaccd
        // Triangle formula: T(n) = n(n+1)/2
        // Inverse triangle formula: n = (-1 +/- sqrt(1+8*T(n))) / 2
        return (0 until length)
            .map { n -> seed[getTriangleIndex(start + startOffset + n - 1)] }
            .joinToString("")
    }

    private fun getTriangleIndex(index: Long): Int {
        if (index < seed.length) return index.toInt()
        val iteration = ((1 + sqrt((1 + 8 * (index - seed.length)).toDouble())).toLong()) / 2
        val triangleIndex = iteration * (iteration + 3) / 2
        val fromIndex = seed.length - 2 - index + triangleIndex
        return getTriangleIndex(fromIndex)
    }
}
