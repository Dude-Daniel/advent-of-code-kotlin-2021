package de.devdudes.aoc.aoc2026

import de.devdudes.aoc.aoc2026.days.Day01
import de.devdudes.aoc.aoc2026.days.Day02
import de.devdudes.aoc.aoc2026.days.Day03
import de.devdudes.aoc.aoc2026.days.Day04
import de.devdudes.aoc.aoc2026.days.Day05
import de.devdudes.aoc.aoc2026.days.Day06
import de.devdudes.aoc.aoc2026.days.Day07
import de.devdudes.aoc.aoc2026.days.Day08
import de.devdudes.aoc.aoc2026.days.Day09
import de.devdudes.aoc.aoc2026.days.Day10
import de.devdudes.aoc.aoc2026.days.Day11
import de.devdudes.aoc.aoc2026.days.Day12
import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.Year

/**
 * Event: https://adventofcode.com/2026
 */
class AdventOfCode2026 : Year(resourceFolder = "2026") {

    override val days: List<Day>
        get() = listOf(
            Day01(),
            Day02(),
            Day03(),
            Day04(),
            Day05(),
            Day06(),
            Day07(),
            Day08(),
            Day09(),
            Day10(),
            Day11(),
            Day12(),
        )
}
