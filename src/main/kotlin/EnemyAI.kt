package org.example

class EnemyAI {
    private val fired = mutableSetOf<Cell>()
    private val forbidden = mutableSetOf<Cell>()
    private val wounded = mutableSetOf<Cell>()

    fun chooseShot(): Cell? {
        val candidates = (0 until FIELD_SIZE).flatMap { r ->
            (0 until FIELD_SIZE).map { c -> Cell(r, c) }
        }.filter { it !in fired && it !in forbidden }

        if (candidates.isEmpty()) return null

        if (wounded.isNotEmpty()) {
            val hunt = huntCandidates().filter { it in candidates }
            if (hunt.isNotEmpty()) return hunt.first()
        }

        val checkerboard = candidates.filter { (it.row + it.col) % 2 == 0 }
        return (checkerboard.ifEmpty { candidates }).random()
    }

    private fun huntCandidates(): List<Cell> {
        if (wounded.size == 1) {
            val first = wounded.first()
            return Direction.entries.map { Cell(first.row + it.dr, first.col + it.dc) }
        }

        val rows = wounded.all { it.row == wounded.first().row }
        val cols = wounded.all { it.col == wounded.first().col }

        return when {
            rows -> {
                val row = wounded.first().row
                listOf(
                    Cell(row, wounded.minOf { it.col } - 1),
                    Cell(row, wounded.maxOf { it.col } + 1)
                )
            }
            cols -> {
                val col = wounded.first().col
                listOf(
                    Cell(wounded.minOf { it.row } - 1, col),
                    Cell(wounded.maxOf { it.row } + 1, col)
                )
            }
            else -> emptyList()
        }
    }

    fun onShotResult(cell: Cell, result: ShotResult) {
        when (result) {
            ShotResult.Miss -> {
                fired.add(cell)
            }
            is ShotResult.Hit -> {
                fired.add(cell)
                wounded.add(cell)
            }
            is ShotResult.Sunk -> {
                fired.add(cell)
                wounded.removeAll { result.cells.contains(it) }
                result.cells.forEach { sunkCell ->
                    forbidden.addAll(
                        (sunkCell.row - 1..sunkCell.row + 1).flatMap { r ->
                            (sunkCell.col - 1..sunkCell.col + 1).map { c -> Cell(r, c) }
                        }
                    )
                }
                forbidden.removeAll { result.cells.contains(it) }
            }
            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }

    fun reset() {
        fired.clear()
        forbidden.clear()
        wounded.clear()
    }
}