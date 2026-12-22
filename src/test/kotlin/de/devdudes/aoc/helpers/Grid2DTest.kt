package de.devdudes.aoc.helpers

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private val GRID_RECT = Grid2D(
    listOf(
        listOf(1, 2, 3),
        listOf(4, 5, 6),
    )
)

private val GRID_NINE = Grid2D(
    listOf(
        listOf(1, 1, 1, 1, 1, 1, 1, 1, 1),
        listOf(2, 2, 2, 2, 2, 2, 2, 2, 2),
        listOf(3, 3, 3, 3, 3, 3, 3, 3, 3),
        listOf(4, 4, 4, 4, 4, 4, 4, 4, 4),
        listOf(5, 5, 5, 5, 5, 5, 5, 5, 5),
        listOf(6, 6, 6, 6, 6, 6, 6, 6, 6),
        listOf(7, 7, 7, 7, 7, 7, 7, 7, 7),
        listOf(8, 8, 8, 8, 8, 8, 8, 8, 8),
        listOf(9, 9, 9, 9, 9, 9, 9, 9, 9),
    )
)

class Grid2DTest {

    @Test
    fun `neighborFour - full matching area`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(0, 2, 0),
                    listOf(3, 0, 3),
                    listOf(0, 4, 0),
                )
            ),
            actual = GRID_NINE.neighborFour(center = Point(2, 2), emptyValue = 0),
        )
    }

    @Test
    fun `neighborFour - overlapping area`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(0, 1),
                    listOf(2, 0),
                )
            ),
            actual = GRID_NINE.neighborFour(center = Point(0, 0), emptyValue = 0),
        )
    }

    @Test
    fun `neighborEight - full matching area`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(2, 2, 2),
                    listOf(3, 0, 3),
                    listOf(4, 4, 4),
                )
            ),
            actual = GRID_NINE.neighborEight(center = Point(2, 2), emptyValue = 0),
        )
    }

    @Test
    fun `neighborEight - overlapping area`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(0, 1),
                    listOf(2, 2),
                )
            ),
            actual = GRID_NINE.neighborEight(center = Point(0, 0), emptyValue = 0),
        )
    }

    @Test
    fun `subGrid - single value`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(3),
                )
            ),
            actual = GRID_NINE.subGrid(center = Point(2, 2), rangeX = 0, rangeY = 0),
        )
    }

    @Test
    fun `subGrid - single row`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(3, 3, 3, 3, 3),
                )
            ),
            actual = GRID_NINE.subGrid(center = Point(2, 2), rangeX = 2, rangeY = 0),
        )
    }

    @Test
    fun `subGrid - single column`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(1),
                    listOf(2),
                    listOf(3),
                    listOf(4),
                    listOf(5),
                )
            ),
            actual = GRID_NINE.subGrid(center = Point(2, 2), rangeX = 0, rangeY = 2),
        )
    }

    @Test
    fun `subGrid - overlaps top left`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(1, 1, 1, 1),
                    listOf(2, 2, 2, 2),
                    listOf(3, 3, 3, 3),
                    listOf(4, 4, 4, 4),
                )
            ),
            actual = GRID_NINE.subGrid(center = Point(1, 1), rangeX = 2, rangeY = 2),
        )
    }

    @Test
    fun `subGrid - overlaps bottom right`() {
        assertEquals(
            expected = Grid2D(
                listOf(
                    listOf(6, 6, 6, 6),
                    listOf(7, 7, 7, 7),
                    listOf(8, 8, 8, 8),
                    listOf(9, 9, 9, 9),
                )
            ),
            actual = GRID_NINE.subGrid(center = Point(7, 7), rangeX = 2, rangeY = 2),
        )
    }

    @Test
    fun `valuesAtRow - valid index`() {
        assertEquals(
            expected = listOf(1, 2, 3),
            actual = GRID_RECT.valuesAtRow(0),
        )
        assertEquals(
            expected = listOf(4, 5, 6),
            actual = GRID_RECT.valuesAtRow(1),
        )
    }

    @Test
    fun `valuesAtRow - out of bounds`() {
        assertFailsWith<IllegalStateException> {
            GRID_RECT.valuesAtRow(-1)
        }
        assertFailsWith<IllegalStateException> {
            GRID_RECT.valuesAtRow(2)
        }
    }

    @Test
    fun `valuesAtColumn - valid index`() {
        assertEquals(
            expected = listOf(1, 4),
            actual = GRID_RECT.valuesAtColumn(0),
        )
        assertEquals(
            expected = listOf(2, 5),
            actual = GRID_RECT.valuesAtColumn(1),
        )
        assertEquals(
            expected = listOf(3, 6),
            actual = GRID_RECT.valuesAtColumn(2),
        )
    }

    @Test
    fun `valuesAtColumn - out of bounds`() {
        assertFailsWith<IllegalStateException> {
            GRID_RECT.valuesAtColumn(-1)
        }
        assertFailsWith<IllegalStateException> {
            GRID_RECT.valuesAtColumn(3)
        }
    }

    @Test
    fun `rowValues - returns all rows`() {
        assertEquals(
            expected = listOf(
                listOf(1, 2, 3),
                listOf(4, 5, 6),
            ),
            actual = GRID_RECT.rowValues(),
        )
    }

    @Test
    fun `columnValues - returns all columns`() {
        assertEquals(
            expected = listOf(
                listOf(1, 4),
                listOf(2, 5),
                listOf(3, 6),
            ),
            actual = GRID_RECT.columnValues(),
        )
    }

    @Test
    fun `swapRows - valid indices`() {
        val mutableGrid = GRID_RECT.toMutableGrid()
        val result = mutableGrid.swapRows(0, 1)

        val expected = MutableGrid2D(
            listOf(
                listOf(4, 5, 6),
                listOf(1, 2, 3),
            )
        )
        assertEquals(expected, result)
        assertEquals(expected, mutableGrid)
    }

    @Test
    fun `swapRows - same index`() {
        val mutableGrid = GRID_RECT.toMutableGrid()
        val result = mutableGrid.swapRows(0, 0)

        assertEquals(GRID_RECT.toMutableGrid(), result)
    }

    @Test
    fun `swapRows - out of bounds`() {
        assertFailsWith<IndexOutOfBoundsException> {
            GRID_RECT.toMutableGrid().swapRows(-1, 0)
        }
        assertFailsWith<IndexOutOfBoundsException> {
            GRID_RECT.toMutableGrid().swapRows(0, 2)
        }
    }

    @Test
    fun `swapColumns - valid indices`() {
        val mutableGrid = GRID_RECT.toMutableGrid()
        val result = mutableGrid.swapColumns(0, 2)

        val expected = MutableGrid2D(
            listOf(
                listOf(3, 2, 1),
                listOf(6, 5, 4),
            )
        )
        assertEquals(expected, result)
        assertEquals(expected, mutableGrid)
    }

    @Test
    fun `swapColumns - same index`() {
        val mutableGrid = GRID_RECT.toMutableGrid()
        val result = mutableGrid.swapColumns(1, 1)

        assertEquals(GRID_RECT.toMutableGrid(), result)
    }

    @Test
    fun `swapColumns - out of bounds`() {
        assertFailsWith<IndexOutOfBoundsException> {
            GRID_RECT.toMutableGrid().swapColumns(-1, 0)
        }
        assertFailsWith<IndexOutOfBoundsException> {
            GRID_RECT.toMutableGrid().swapColumns(0, 3)
        }
    }
}
