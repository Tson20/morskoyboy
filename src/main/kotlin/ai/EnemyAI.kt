package org.example.ai

import org.example.model.*

class EnemyAI {
    private val fired = mutableSetOf<Cell>()
    private val forbidden = mutableSetOf<Cell>()
    private val wounded = mutableSetOf<Cell>()
    private val calls = mutableListOf<Cell>()

    fun chooseShot(): Cell? {
        val candidates = allCells().filter { it !in fired && it !in forbidden }
        val available = candidates.toSet()

        if (available.isEmpty()) return null

        if (wounded.isNotEmpty()) {
            val hunt = huntCandidates().firstOrNull { it in available }
            if (hunt != null) {
                calls.add(hunt)
                return hunt
            }
        }

        val checkerboard = candidates.filter { (it.row + it.col) % 2 == 0 }
        val result = (checkerboard.ifEmpty { candidates }).random()
        calls.add(result)
        return result
    }

    private fun huntCandidates(): List<Cell> {
        if (wounded.size == 1) {
            val first = wounded.first()
            return Direction.entries.map { Cell(first.row + it.dr, first.col + it.dc) }
        }
        val sameRow = wounded.all { it.row == wounded.first().row }
        val sameCol = wounded.all { it.col == wounded.first().col }
        return when {
            sameRow -> {
                val row = wounded.first().row
                listOf(Cell(row, wounded.minOf { it.col } - 1), Cell(row, wounded.maxOf { it.col } + 1))
            }
            sameCol -> {
                val col = wounded.first().col
                listOf(Cell(wounded.minOf { it.row } - 1, col), Cell(wounded.maxOf { it.row } + 1, col))
            }
            else -> emptyList()
        }
    }

    fun onShotResult(cell: Cell, result: ShotResult) {
        when (result) {
            ShotResult.Miss -> fired.add(cell)
            is ShotResult.Hit -> {
                fired.add(cell)
                wounded.add(cell)
                // Ищем соседние клетки через функцию из Player (или напрямую)
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr != 0 || dc != 0) {
                            val neighbor = Cell(cell.row + dr, cell.col + dc)
                            if (neighbor.isInside() && neighbor !in fired && neighbor !in wounded) {
                                forbidden.add(neighbor)
                            }
                        }
                    }
                }
            }
            is ShotResult.Sunk -> {
                fired.add(cell)
                result.cells.forEach { sunkCell ->
                    for (dr in -1..1) {
                        for (dc in -1..1) {
                            if (dr != 0 || dc != 0) {
                                val neighbor = Cell(sunkCell.row + dr, sunkCell.col + dc)
                                if (neighbor.isInside() && neighbor !in fired) {
                                    forbidden.add(neighbor)
                                }
                            }
                        }
                    }
                }
                wounded.removeAll { result.cells.contains(it) }
            }
            ShotResult.AlreadyShot, ShotResult.OutOfBounds -> Unit
        }
    }

    fun isForbidden(cell: Cell): Boolean = cell in forbidden
    fun reset() { fired.clear(); forbidden.clear(); wounded.clear(); calls.clear() }

    private fun allCells(): List<Cell> = (0 until FIELD_SIZE).flatMap { r ->
        (0 until FIELD_SIZE).map { c -> Cell(r, c) }
    }
}