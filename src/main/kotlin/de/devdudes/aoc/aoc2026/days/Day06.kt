package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus
import de.devdudes.aoc.helpers.Grid2D
import de.devdudes.aoc.helpers.Point
import de.devdudes.aoc.helpers.distanceTo
import de.devdudes.aoc.helpers.flippedHorizontally
import de.devdudes.aoc.helpers.minus
import de.devdudes.aoc.helpers.moveBottom
import de.devdudes.aoc.helpers.moveRight
import de.devdudes.aoc.helpers.neighborFour
import de.devdudes.aoc.helpers.plus
import de.devdudes.aoc.helpers.positionOf
import de.devdudes.aoc.helpers.print
import de.devdudes.aoc.helpers.rotatedClockwise

class Day06 : Day(
    description = 6 - "Obscured Airfield",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "Light Id at Center of LightningSystem",
            input = "day06",
            testInput = "day06_test",
            expectedTestResult = 6,
            solutionResult = 1252,
            solution = { input ->
                LightningSystem(input).getIdOfCenterLight()
            }
        )

        puzzle(
            description = 2 - "Light Id 2026 in flipped and shifted LightningSystem",
            input = "day06",
            testInput = "day06_test",
            expectedTestResult = "12,22",
            solutionResult = "42,40",
            solution = { input ->
                if (isTest) {
                    LightningSystem(input).getPositionOfNodeInTargetGrid(
                        node = "7",
                        referencePoints = listOf(
                            "1" to Point(11, 20),
                            "2" to Point(10, 22),
                            "3" to Point(12, 20),
                        )
                    )
                } else {
                    LightningSystem(input).getPositionOfNodeInTargetGrid(
                        node = "2026",
                        referencePoints = listOf(
                            "1" to Point(47, 30),
                            "2" to Point(29, 59),
                            "3" to Point(56, 35),
                        )
                    )
                }
            }
        )
    }
)

private class LightningSystem(input: List<String>) {

    private val connections: Map<String, Set<String>> = run {
        val connections = mutableMapOf<String, MutableSet<String>>()

        input.forEach { line ->
            val (node, connectionsString) = line.split("-")
            connectionsString.split(",")
                .forEach { c ->
                    connections.getOrPut(node) { mutableSetOf() }.add(c)
                    connections.getOrPut(c) { mutableSetOf() }.add(node)
                }
        }

        connections
    }

    fun getIdOfCenterLight(): Int {
        val grid = GridBuilder(connections).build().printLightningSystem()
        return grid.centerValue.toInt()
    }

    fun getPositionOfNodeInTargetGrid(node: String, referencePoints: List<Pair<String, Point>>): String {
        val gridOperations = listOf<Grid2D<String>.() -> Grid2D<String>>(
            { this }, // take the grid as it is
            { rotatedClockwise() },
            { rotatedClockwise() },
            { rotatedClockwise() },
            { flippedHorizontally() },
            { rotatedClockwise() },
            { rotatedClockwise() },
            { rotatedClockwise() },
        )

        val grid = GridBuilder(connections).build().printLightningSystem()
        gridOperations.fold(grid) { currentGrid, function ->
            val nextGrid = function(currentGrid)
            val position = getNodePositionInGrid(nextGrid, node, referencePoints)
            if (position != null) return "${position.x},${position.y}"
            nextGrid
        }

        error("Node $node not found in grid")
    }

    private fun getNodePositionInGrid(grid: Grid2D<String>, node: String, referencePoints: List<Pair<String, Point>>): Point? {
        val (firstRefNode, firstRefPosition) = referencePoints.first()
        val positionInGrid = grid.positionOf { it == firstRefNode } ?: error("Point $firstRefNode not found in grid")
        val offset = firstRefPosition - positionInGrid

        val gridOrientedCorrectly = referencePoints.drop(1).all { (name, position) ->
            grid.getOrNull(position - offset) == name
        }

        return when {
            gridOrientedCorrectly -> {
                val nodePosition = grid.positionOf { it == node } ?: error("Point $node not found in grid")
                nodePosition + offset
            }

            else -> null
        }
    }

    private fun Grid2D<String>.printLightningSystem() = also { grid ->
        if (PRINT_GRID) {
            val maxNodeLength = grid.maxOf { it.length }
            grid.print(separator = " ") {
                it.padEnd(maxNodeLength)
            }
        }
    }

    companion object {
        private const val PRINT_GRID = true
    }

    private class GridBuilder(private val connections: Map<String, Set<String>>) {
        private val positionOfNode = mutableMapOf<String, Point>()
        private val nodeAtPosition = mutableMapOf<Point, String>()

        val sortedConnections = connections.toList().sortedBy { it.second.size }

        fun build(): Grid2D<String> {
            val (firstNode, _) = sortedConnections.first()
            positionOfNode[firstNode] = Point(0, 0)
            nodeAtPosition[Point(0, 0)] = firstNode

            fillNext()

            return buildGrid()
        }

        private fun fillNext(): Boolean {
            if (positionOfNode.size == sortedConnections.size) return true

            val nextNode = getNextUnplacedNodeWithMostPlacedConnections()
            val placedNeighbors = connections.getValue(nextNode).filter { positionOfNode.containsKey(it) }

            if (placedNeighbors.isEmpty()) error("Grid seems to consist of multiple islands. Currently only one big connected grid is supported.")

            val position = positionOfNode.getValue(placedNeighbors.first())
            position.neighborFour().forEach { point ->
                if (canBePlacedAt(nextNode, point)) {
                    positionOfNode[nextNode] = point
                    nodeAtPosition[point] = nextNode

                    if (fillNext()) return true

                    positionOfNode.remove(nextNode)
                    nodeAtPosition.remove(point)
                }
            }

            return false
        }

        private fun canBePlacedAt(node: String, position: Point): Boolean {
            if (nodeAtPosition.containsKey(position)) return false // already occupied

            val neighbors = connections.getValue(node)
            neighbors.forEach { neighbor ->
                positionOfNode[neighbor]?.let { existingPosition ->
                    if (existingPosition.distanceTo(position) != 1) {
                        return false
                    }
                }
            }

            return true
        }

        private fun getNextUnplacedNodeWithMostPlacedConnections(): String {
            val unplaced = sortedConnections.filter { (node, _) -> !positionOfNode.containsKey(node) }
            val nextNode = unplaced.maxBy { (_, connections) ->
                connections.count { positionOfNode.containsKey(it) }
            }
            return nextNode.first
        }

        private fun buildGrid(): Grid2D<String> {
            val xMin = nodeAtPosition.keys.minOf { it.x }
            val xMax = nodeAtPosition.keys.maxOf { it.x }
            val yMin = nodeAtPosition.keys.minOf { it.y }
            val yMax = nodeAtPosition.keys.maxOf { it.y }

            return Grid2D(xMax - xMin + 1, yMax - yMin + 1) { point ->
                nodeAtPosition.getOrDefault(
                    key = point.moveRight(xMin).moveBottom(yMin),
                    defaultValue = "",
                )
            }
        }
    }
}
