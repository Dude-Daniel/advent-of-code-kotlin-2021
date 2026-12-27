package de.devdudes.aoc.aoc2026.days

import de.devdudes.aoc.core.Day
import de.devdudes.aoc.core.minus
import de.devdudes.aoc.helpers.Direction
import de.devdudes.aoc.helpers.Grid2D
import de.devdudes.aoc.helpers.MutableGrid2D
import de.devdudes.aoc.helpers.Point
import de.devdudes.aoc.helpers.copy
import de.devdudes.aoc.helpers.distanceTo
import de.devdudes.aoc.helpers.forEachIndexed
import de.devdudes.aoc.helpers.logging.LogColor
import de.devdudes.aoc.helpers.logging.colored
import de.devdudes.aoc.helpers.mapValuesIndexed
import de.devdudes.aoc.helpers.move
import de.devdudes.aoc.helpers.print
import de.devdudes.aoc.helpers.rangeTo
import de.devdudes.aoc.helpers.toMutableGrid

class Day09 : Day(
    description = 9 - "Peaceful Parlor",
    ignored = false,
    days = {
        puzzle(
            description = 1 - "Partially repaired Mainboard",
            input = "day09",
            testInput = "day09_test",
            expectedTestResult = 1_853_455L,
            solutionResult = 8_126_432_078L,
            solution = { input ->
                MainboardSolver(input).repairPartially()
            }
        )

        puzzle(
            description = 2 - "Fully repaired Mainboard",
            input = "day09",
            testInput = "day09_test",
            expectedTestResult = 2_663_193L,
            solutionResult = 8_780_638_291L,
            solution = { input ->
                MainboardSolver(input).repairFully()
            }
        )
    }
)

private class MainboardSolver(private val input: List<String>) {

    sealed class MainboardTile(val connections: List<Direction>) {
        object Obstruction : MainboardTile(connections = emptyList())
        object Damaged : MainboardTile(connections = emptyList())
        sealed class Trace(val printTime: Int, connections: List<Direction>) : MainboardTile(connections = connections) {
            object Vertical : Trace(printTime = 2, connections = listOf(Direction.TOP, Direction.BOTTOM))
            object Horizontal : Trace(printTime = 3, connections = listOf(Direction.LEFT, Direction.RIGHT))
            sealed class Corner(printTime: Int, connections: List<Direction>) : Trace(printTime = printTime, connections = connections) {
                object TopLeft : Corner(printTime = 13, connections = listOf(Direction.TOP, Direction.LEFT))
                object TopRight : Corner(printTime = 11, connections = listOf(Direction.TOP, Direction.RIGHT))
                object BottomLeft : Corner(printTime = 7, connections = listOf(Direction.BOTTOM, Direction.LEFT))
                object BottomRight : Corner(printTime = 5, connections = listOf(Direction.BOTTOM, Direction.RIGHT))
            }

            companion object {
                fun from(directionA: Direction, directionB: Direction): Trace =
                    listOf(Vertical, Horizontal, Corner.TopLeft, Corner.TopRight, Corner.BottomLeft, Corner.BottomRight).first {
                        it.connections.containsAll(listOf(directionA, directionB))
                    }

                fun from(connections: List<Direction>): Trace? {
                    if (connections.size != 2) return null

                    return listOf(Vertical, Horizontal, Corner.TopLeft, Corner.TopRight, Corner.BottomLeft, Corner.BottomRight).firstOrNull {
                        it.connections.containsAll(connections)
                    }
                }
            }
        }
    }

    private fun parseGrid(): MutableGrid2D<MainboardTile> =
        input.map { row ->
            row.toCharArray().map {
                when (it) {
                    '#' -> MainboardTile.Obstruction
                    '.' -> MainboardTile.Damaged
                    '|' -> MainboardTile.Trace.Vertical
                    '-' -> MainboardTile.Trace.Horizontal
                    'F' -> MainboardTile.Trace.Corner.BottomRight
                    '7' -> MainboardTile.Trace.Corner.BottomLeft
                    'L' -> MainboardTile.Trace.Corner.TopRight
                    'J' -> MainboardTile.Trace.Corner.TopLeft
                    else -> error("Unsupported Tile: $it")
                }
            }
        }.toMutableGrid()

    fun repairPartially(): Long {
        val grid = parseGrid()
        repairPartially(grid)

        grid.printMainboard()
        return grid.calculateTotalPrintTime()
    }

    private fun repairPartially(grid: MutableGrid2D<MainboardTile>) {
        var hasChanges: Boolean
        do {
            hasChanges = false
            grid.forEachIndexed { point, tile ->
                when (tile) {
                    MainboardTile.Damaged -> {
                        val damagedConnections = grid.getDamagedConnections(point)
                        val requiredConnections = grid.getRequiredConnections(point)

                        val foundTile = when {
                            requiredConnections.size > 2 -> error("Invalid state: There must be a maximum of 2 required connection for a tile. $point $requiredConnections")
                            requiredConnections.size == 2 -> MainboardTile.Trace.from(requiredConnections)
                            requiredConnections.size == 1 -> {
                                if (damagedConnections.size == 1) MainboardTile.Trace.from(requiredConnections + damagedConnections)
                                else null
                            }

                            damagedConnections.size == 2 -> MainboardTile.Trace.from(damagedConnections)
                            else -> null // current tile cannot be calculated
                        }

                        if (foundTile != null) {
                            grid[point] = foundTile
                            hasChanges = true
                        }
                    }

                    else -> Unit
                }
            }
        } while (hasChanges)
    }

    fun repairFully(): Long {
        val grid = parseGrid()
        repairPartially(grid)

        while (grid.any { it is MainboardTile.Damaged }) {
            val old = grid.copy()

            for (point in Point(0, 0)..grid.requireLastPoint) {
                if (grid.isEndOfPartialLoop(point)) {
                    val loop = grid.findLoop(point)

                    if (loop is Loop.Open) {
                        val nextStartPoint = loop.start.move(loop.startDirection)
                        val nextEndPoint = loop.end.move(loop.endDirection)

                        if (nextStartPoint.distanceTo(nextEndPoint) == 1) {
                            // next start and next end are next to each other. Next tiles are limited in movement so they do not connect to each other

                            val directionFromStartToEnd = when {
                                nextStartPoint.x < nextEndPoint.x -> Direction.RIGHT
                                nextStartPoint.x > nextEndPoint.x -> Direction.LEFT
                                nextStartPoint.y < nextEndPoint.y -> Direction.BOTTOM
                                nextStartPoint.y > nextEndPoint.y -> Direction.TOP
                                else -> error("next start and next end points must be different: $loop")
                            }

                            var changed = false

                            // when then next start point has only one valid way to go (not connecting to the next end point) then we found a new tile
                            val validNextStartDirections = grid.getDamagedConnections(nextStartPoint) - directionFromStartToEnd
                            if (validNextStartDirections.size == 1) {
                                grid[nextStartPoint] = MainboardTile.Trace.from(loop.startDirection.invert(), validNextStartDirections.first())
                                changed = true
                            }

                            // when then next end point has only one valid way to go (not connecting to the next start point) then we found a new tile
                            val validNextEndDirections = grid.getDamagedConnections(nextEndPoint) - directionFromStartToEnd.invert()
                            if (validNextEndDirections.size == 1) {
                                grid[nextEndPoint] = MainboardTile.Trace.from(loop.endDirection.invert(), validNextEndDirections.first())
                                changed = true
                            }

                            // we found some new tiles: abort the current loop and run the partial repair algorithm before continuing.
                            // this way we have a proper grid to start all over again
                            if (changed) break
                        }
                    }
                }
            }

            if (grid == old) {
                grid.printMainboard()
                error("Grid has not changed. Either the input data cannot be solved or the algorithm need further adjustment.")
            }

            repairPartially(grid)
        }

        grid.printMainboard()

        return grid.calculateTotalPrintTime()
    }

    private fun Grid2D<MainboardTile>.getDamagedConnections(point: Point): List<Direction> =
        Direction.ALL.filter { getOrNull(point.move(it)) is MainboardTile.Damaged }

    private fun Grid2D<MainboardTile>.getRequiredConnections(point: Point): List<Direction> =
        Direction.ALL.filter { direction ->
            getOrNull(point.move(direction))?.connections?.contains(direction.invert()) ?: false
        }

    private fun Grid2D<MainboardTile>.isEndOfPartialLoop(point: Point): Boolean {
        val tile = getOrNull(point) ?: return false
        return tile is MainboardTile.Trace && tile.connections.any { getOrNull(point.move(it)) is MainboardTile.Damaged }
    }

    private sealed class Loop {
        data class Open(val start: Point, val startDirection: Direction, val end: Point, val endDirection: Direction) : Loop()
        data object Closed : Loop()
    }

    private fun Grid2D<MainboardTile>.findLoop(point: Point): Loop {
        val tile = get(point)

        val loopEndDirections = tile.connections.mapNotNull { direction ->
            val connectedTile = get(point.move(direction))
            if (connectedTile is MainboardTile.Damaged) direction else null
        }

        if (loopEndDirections.isEmpty()) error("Tile is not a valid start or end point of a loop: $point")
        if (loopEndDirections.size == 2) return Loop.Open(
            start = point,
            startDirection = loopEndDirections.first(),
            end = point,
            endDirection = loopEndDirections.last()
        )

        val startDirection = loopEndDirections.first()

        var endFound = false
        var end = point
        var endDirection = (tile.connections - startDirection).first()

        while (!endFound) {
            val nextPoint = end.move(endDirection)

            if (nextPoint == point) return Loop.Closed

            val nextTile = get(nextPoint)
            if (nextTile is MainboardTile.Trace) {
                end = nextPoint
                endDirection = nextTile.connections.first { it != endDirection.invert() }
            } else {
                endFound = true
            }
        }

        return Loop.Open(
            start = point,
            startDirection = startDirection,
            end = end,
            endDirection = endDirection,
        )
    }

    private fun Grid2D<MainboardTile>.calculateTotalPrintTime(): Long =
        mapValuesIndexed { point, tile ->
            val multiplier = (point.x * 1000L) + point.y + 1
            val printTime = (tile as? MainboardTile.Trace)?.printTime ?: 0
            printTime * multiplier
        }.sum()

    private fun Grid2D<MainboardTile>.printMainboard() {
        println("Grid:")
        print {
            when (it) {
                MainboardTile.Obstruction -> "#"
                MainboardTile.Damaged -> ".".colored(LogColor.Red)
                MainboardTile.Trace.Horizontal -> "-"
                MainboardTile.Trace.Vertical -> "|"
                MainboardTile.Trace.Corner.BottomLeft -> "7"
                MainboardTile.Trace.Corner.BottomRight -> "F"
                MainboardTile.Trace.Corner.TopLeft -> "J"
                MainboardTile.Trace.Corner.TopRight -> "L"
            }
        }
    }
}
