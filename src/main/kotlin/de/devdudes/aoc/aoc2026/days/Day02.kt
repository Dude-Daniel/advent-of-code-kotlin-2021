package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus

class Day02 : Day(
    description = 2 - "Fulminating Farmland",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "Robots travel distance",
            input = "day02",
            testInput = "day02_test",
            expectedTestResult = 16,
            solutionResult = 3228,
            solution = { input ->
                if (isTest) {
                    fun checkTestData(input: String, distance: Int) {
                        RobotSolver(listOf(input)).calculateDistance().also {
                            check(it == distance) { "Wrong Distance: Should be: $distance but was $it (input:$input)" }
                        }
                    }

                    checkTestData("roygbv", 11)
                    checkTestData("vbgyor", 30)
                    checkTestData("vvvvvv", 35)
                }

                RobotSolver(input).calculateDistance()
            }
        )

        puzzle(
            description = 2 - "Robots longest travel distance",
            input = "day02",
            testInput = "day02_test",
            expectedTestResult = 25,
            solutionResult = 5443,
            solution = { input ->
                if (isTest) {
                    fun checkTestData(input: String, distance: Int) {
                        RobotSolver(listOf(input)).calculateLongestDistance().also {
                            check(it == distance) { "Wrong Distance: Should be: $distance but was $it (input:$input)" }
                        }
                    }

                    checkTestData("rybryb", 32)
                    checkTestData("vrvbvg", 33)
                    checkTestData("groovyyoyo", 55)
                    checkTestData("roygbvroygbvroygbv", 103)
                }

                RobotSolver(input).calculateLongestDistance()
            }
        )
    }
)

private class RobotSolver(input: List<String>) {
    private val waypoints = input.first().toCharArray().toList()

    fun calculateDistance(points: List<Char> = waypoints): Int =
        (listOf('r') + points).windowed(2) { (first, second) ->
            val firstPosition = COLORS.indexOf(first)
            val secondPosition = COLORS.indexOf(second)

            val distance = (secondPosition - firstPosition).mod(COLORS.size)
            distance.takeIf { it != 0 } ?: COLORS.size
        }.sum()

    fun calculateLongestDistance(): Int {
        val waypointsSortedByLongestDistance = waypoints.sortedBy { LONGEST_DISTANCE_TRAVEL_ORDER.indexOf(it) }
        return calculateDistance(waypointsSortedByLongestDistance)
    }

    private companion object {
        private val COLORS = "roygbv".toCharArray().toList()

        private val LONGEST_DISTANCE_TRAVEL_ORDER = "rvbgyo".toCharArray().toList()
    }
}
