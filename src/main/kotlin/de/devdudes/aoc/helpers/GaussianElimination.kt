package de.devdudes.aoc.helpers

import de.devdudes.aoc.helpers.logging.LogColor
import de.devdudes.aoc.helpers.logging.colored

private const val LOG_GAUSSIAN_ELIMINATION = false

class GaussianElimination(val equations: List<Equation>) {
    data class Term(val variableName: String, val value: Double)
    data class Equation(val result: List<Double>, val terms: List<Term>)
    data class SolvedTerm(val variableName: String, val results: List<Double>)

    fun solve(): List<SolvedTerm> {
        val variableOrder = equations.flatMap { it.terms.map(Term::variableName) }.distinct().toMutableList()

        val termMatrix = MutableGrid2D(columns = variableOrder.size, rows = equations.size) { (x, y) ->
            val variableName = variableOrder[x]
            equations[y].terms.firstOrNull { it.variableName == variableName }?.value ?: 0.0
        }.toMutableGrid()

        val resultsMatrix = equations.map { it.result }.toMutableGrid()

        printEquationMatrix(matrix = termMatrix, results = resultsMatrix, label = "Starting Gaussian Elimination (forward elimination) with:")
        val columnIndicesAtRow = solveForwardElimination(termMatrix, resultsMatrix)

        printEquationMatrix(matrix = termMatrix, results = resultsMatrix, label = "Starting Back Substitution (backward elimination) with:")
        solveBackwardElimination(termMatrix, resultsMatrix, columnIndicesAtRow)

        printEquationMatrix(matrix = termMatrix, results = resultsMatrix, label = "Solved matrix:")

        return columnIndicesAtRow.map { (row, column) ->
            SolvedTerm(
                variableName = variableOrder[column],
                results = resultsMatrix.valuesAtRow(row),
            )
        }
    }

    private fun solveForwardElimination(matrix: MutableGrid2D<Double>, results: MutableGrid2D<Double>): Map<Int, Int> {
        var pivotRow = 0
        var pivotColumn = 0
        val columnIndicesAtRow = mutableMapOf<Int, Int>()
        while (pivotRow < matrix.rows && pivotColumn < matrix.columns) {
            // Current row/col has value of 0, so search for non-zero value in following rows
            if (matrix[Point(pivotColumn, pivotRow)] == 0.0) {
                var hasPivot = false
                var newPivotRow = pivotRow
                while (++newPivotRow < matrix.rows) {
                    if (matrix[Point(pivotColumn, newPivotRow)] != 0.0) {
                        hasPivot = true
                        break
                    }
                }

                // System is either dependent or underdetermined. Try next variable
                if (!hasPivot) {
                    pivotColumn++
                    continue
                }

                // Swap into place
                matrix.swapRows(pivotRow, newPivotRow)
                results.swapRows(pivotRow, newPivotRow)
            }

            // Subtract current row from lower rows
            for (row in (pivotRow + 1)..<matrix.rows) {
                if (matrix[Point(pivotColumn, row)] != 0.0) {
                    val multiplier = -matrix[Point(pivotColumn, row)] / matrix[Point(pivotColumn, pivotRow)]
                    for (column in pivotColumn..<matrix.columns) {
                        matrix[Point(column, row)] += matrix[Point(column, pivotRow)] * multiplier
                    }
                    for (column in 0..<results.columns) {
                        results[Point(column, row)] += results[Point(column, pivotRow)] * multiplier
                    }
                }
            }

            // Make sure current pivot value is 1 -> adjust all values and result values accordingly
            val currentValue = matrix[Point(pivotColumn, pivotRow)]
            for (column in pivotColumn..<matrix.columns) {
                matrix[Point(column, pivotRow)] /= currentValue
            }
            for (column in 0..<results.columns) {
                results[Point(column, pivotRow)] /= currentValue
            }

            printEquationMatrix(matrix = matrix, results = results, label = "after row $pivotRow (col: $pivotColumn)".colored(LogColor.White))

            // continue with next pivot
            columnIndicesAtRow[pivotRow] = pivotColumn
            pivotRow++
            pivotColumn++
        }

        return columnIndicesAtRow
    }

    private fun solveBackwardElimination(matrix: MutableGrid2D<Double>, results: MutableGrid2D<Double>, columnIndicesAtRow: Map<Int, Int>) {
        for (row in columnIndicesAtRow.size - 1 downTo 0) {
            val pivotIndexToSolve = columnIndicesAtRow.getValue(row)

            val pivotPoint = Point(pivotIndexToSolve, row)
            val pivotValue = matrix[pivotPoint]

            val matrixValues = matrix.valuesAtRow(row).drop(pivotIndexToSolve + 1)
            val resultValues = results.valuesAtRow(row)

            resultValues.forEachIndexed { resultIndex, resultValue ->
                val sumOfSolvedTerms = matrixValues.foldRightIndexed(0.0) { index, matrixValue, acc ->
                    val solvedVariableRowIndex = columnIndicesAtRow.firstNotNullOfOrNull { (key, value) ->
                        key.takeIf { value == pivotIndexToSolve + index + 1 }
                    }

                    if (solvedVariableRowIndex != null) {
                        val solvedResultValue = results[Point(resultIndex, solvedVariableRowIndex)]
                        matrix[Point(pivotIndexToSolve + index + 1, row)] = 0.0
                        acc + (matrixValue * solvedResultValue)
                    } else acc
                }

                // set result value
                results[Point(resultIndex, row)] = (resultValue - sumOfSolvedTerms) / pivotValue
            }

            // set matrix value of pivot to 1
            matrix[pivotPoint] = 1.0
        }
    }

    private fun printEquationMatrix(matrix: Grid2D<Double>, results: Grid2D<Double>, label: String) {
        if (!LOG_GAUSSIAN_ELIMINATION) return

        println(label)

        val resultColumnMinWidths = results.columnValues().map { column -> column.maxOf { it.toString().length } }
        matrix.printIndexed(" ") { point, value ->
            val rowStart = if (point.x == 0) equations[point.y].result.toString().padEnd(30) else ""

            val cellValue = value.toString().padStart(3).colored(if (point.x == point.y) LogColor.Green else LogColor.White)

            val rowEnd = if (point.x == matrix.columns - 1) {
                val formattedResultValues = results.valuesAtRow(point.y)
                    .mapIndexed { index, value -> value.toString().padStart(resultColumnMinWidths[index]) }
                    .joinToString(separator = " ")
                " = [ $formattedResultValues ]".colored(LogColor.White)
            } else ""

            rowStart + cellValue + rowEnd
        }
    }
}
