package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus
import de.devdudes.aoc.helpers.Point
import de.devdudes.aoc.helpers.mapValuesIndexed
import de.devdudes.aoc.helpers.moveBottom
import de.devdudes.aoc.helpers.moveBottomLeft
import de.devdudes.aoc.helpers.moveBottomRight
import de.devdudes.aoc.helpers.moveLeft
import de.devdudes.aoc.helpers.moveRight
import de.devdudes.aoc.helpers.toGrid
import kotlin.math.min

class Day03 : Day(
    description = 3 - "Foggy Forest",
    ignored = false,
    days = {
        val complexExample = listOf(
            "#######",
            "#######",
            "#######",
            "#######",
            "#######",
            "#######",
            "#######",
        )

        puzzle(
            description = 1 - "Square Constellations (rotations not allowed)",
            input = "day03",
            testInput = "day03_test",
            expectedTestResult = 5L,
            solutionResult = 384L,
            solution = { input ->
                if (isTest) {
                    val squareCount = FoggyForestSolver(complexExample).countSquareConstellations(allowRotation = false)
                    val expectedSquareCount = 91L
                    check(squareCount == expectedSquareCount) { "Example contains $expectedSquareCount squares but was $squareCount." }
                }

                FoggyForestSolver(input).countSquareConstellations(allowRotation = false)
            }
        )

        puzzle(
            description = 2 - "Square Constellations (rotations allowed)",
            input = "day03",
            testInput = "day03_test",
            expectedTestResult = 6L,
            solutionResult = 1785L,
            solution = { input ->
                if (isTest) {
                    val squareCount = FoggyForestSolver(complexExample).countSquareConstellations(allowRotation = true)
                    val expectedSquareCount = 196L
                    check(squareCount == expectedSquareCount) { "Example contains $expectedSquareCount squares but was $squareCount." }
                }

                FoggyForestSolver(input).countSquareConstellations(allowRotation = true)
            }
        )
    }
)

private sealed class FoggyForestTile {
    data object Tree : FoggyForestTile()
    data object Ground : FoggyForestTile()
}

private class FoggyForestSolver(input: List<String>) {
    private val forest = input.map { row ->
        row.toCharArray().map { tile ->
            when (tile) {
                '#' -> FoggyForestTile.Tree
                else -> FoggyForestTile.Ground
            }
        }
    }.toGrid()

    fun countSquareConstellations(allowRotation: Boolean): Long =
        forest.mapValuesIndexed { point, tile ->
            when (tile) {
                FoggyForestTile.Tree -> {
                    if (allowRotation) {
                        val maxRotation = min(forest.columns, forest.rows)
                        (0..maxRotation).sumOf { rotation ->
                            countSquareConstellations3(point, rotation)
                        }
                    } else {
                        countSquareConstellations3(point, 0)
                    }
                }

                else -> 0L
            }
        }.sum()

    private fun countSquareConstellations3(start: Point, rotationOffset: Int): Long {
        val maxSquareSize = min(forest.columns, forest.rows)
        var squares = 0L
        for (size in 1..maxSquareSize) {
            val topRight = start.moveRight(size).moveBottom(rotationOffset)
            val bottomLeft = start.moveBottom(size).moveLeft(rotationOffset)
            val bottomRight = start.moveBottomRight(size).moveBottomLeft(rotationOffset)

            if (forest.getOrNull(topRight) == FoggyForestTile.Tree &&
                forest.getOrNull(bottomLeft) == FoggyForestTile.Tree &&
                forest.getOrNull(bottomRight) == FoggyForestTile.Tree
            ) {
                squares++
            }
        }
        return squares
    }
}
