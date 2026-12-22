package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus
import de.devdudes.aoc.helpers.GaussianElimination
import de.devdudes.aoc.helpers.Point
import de.devdudes.aoc.helpers.centerTo
import de.devdudes.aoc.helpers.plus

class Day07 : Day(
    description = 7 - "Lava Flows",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "Location of SHOVEL using Reduction",
            input = "day07",
            testInput = "day07_test",
            expectedTestResult = "10185,13797",
            solutionResult = "14174,16656",
            solution = { input ->
                BackupShovelLocationInstructions(input).findByReduction("SHOVEL")
            }
        )

        puzzle(
            description = 2 - "Location of X using Gaussian Elimination",
            input = "day07",
            testInput = "day07_test",
            expectedTestResult = Unit,
            solutionResult = "11427,19352",
            solution = { input ->
                if (isTest) {
                    Unit // no test data available for this case
                } else {
                    BackupShovelLocationInstructions(input).findByGaussianElimination("X")
                }
            }
        )
    }
)

private class BackupShovelLocationInstructions(input: List<String>) {

    sealed class Instruction {
        abstract val name: String

        data class Coordinates(override val name: String, val location: Point) : Instruction()
        data class BasedOn(override val name: String, val target: String, val offset: Point) : Instruction()
        data class Between(override val name: String, val targetA: String, val targetB: String) : Instruction()
    }

    private val instructions = input.map { row ->
        val (name, location) = row.split(" is ")
        when {
            location.startsWith("at") -> {
                val (x, y) = location.replace("at ", "").split(",")
                Instruction.Coordinates(name, Point(x.toInt(), y.toInt()))
            }

            location.contains("from") -> {
                val (point, target) = location.split(" from ")
                val (x, y) = point.split(",")
                Instruction.BasedOn(name, target, Point(x.toInt(), y.toInt()))
            }

            location.startsWith("between") -> {
                val (targetA, targetB) = location.replace("between ", "").split(" and ")
                Instruction.Between(name, targetA, targetB)
            }

            else -> error("Unknown instruction: $location")
        }
    }

    fun findByReduction(name: String): String {
        val coordinates: MutableMap<String, Point> = instructions.filterIsInstance<Instruction.Coordinates>()
            .associate { it.name to it.location }
            .toMutableMap()

        val remainingInstructions = instructions.filter { it !is Instruction.Coordinates }.toMutableSet()

        while (remainingInstructions.isNotEmpty()) {
            val instruction = getNextSolvableInstruction(coordinates, remainingInstructions) ?: break

            remainingInstructions.remove(instruction)
            coordinates[instruction.name] = when (instruction) {
                is Instruction.BasedOn -> coordinates.getValue(instruction.target) + instruction.offset
                is Instruction.Between -> coordinates.getValue(instruction.targetA).centerTo(coordinates.getValue(instruction.targetB))
                is Instruction.Coordinates -> error("There should be no Coordinates at this point.")
            }
        }

        return coordinates.getValue(name).let { "${it.x},${it.y}" }
    }

    private fun getNextSolvableInstruction(coordinates: Map<String, Point>, remainingInstructions: Set<Instruction>): Instruction? =
        remainingInstructions.firstOrNull { instruction ->
            when (instruction) {
                is Instruction.BasedOn -> coordinates.contains(instruction.target)
                is Instruction.Between -> coordinates.contains(instruction.targetA) && coordinates.contains(instruction.targetB)
                is Instruction.Coordinates -> error("There should be no Coordinates at this point.")
            }
        }

    fun findByGaussianElimination(name: String): String {
        val equations = instructions.map { instruction ->
            when (instruction) {
                is Instruction.BasedOn -> GaussianElimination.Equation(
                    result = listOf(instruction.offset.x.toDouble(), instruction.offset.y.toDouble()),
                    terms = listOf(
                        GaussianElimination.Term(instruction.name, 1.0),
                        GaussianElimination.Term(instruction.target, -1.0),
                    ),
                )

                is Instruction.Between -> GaussianElimination.Equation(
                    result = listOf(0.0, 0.0),
                    terms = listOf(
                        GaussianElimination.Term(instruction.name, 2.0),
                        GaussianElimination.Term(instruction.targetA, -1.0),
                        GaussianElimination.Term(instruction.targetB, -1.0),
                    ),
                )

                is Instruction.Coordinates -> GaussianElimination.Equation(
                    result = listOf(instruction.location.x.toDouble(), instruction.location.y.toDouble()),
                    terms = listOf(GaussianElimination.Term(instruction.name, 1.0)),
                )
            }
        }

        val solvedTerms = GaussianElimination(equations).solve()
        val term = solvedTerms.first { it.variableName == name }

        val x = term.results.first().toInt()
        val y = term.results.last().toInt()

        return "$x,$y"
    }
}
