package org.example

data class Cell(val row: Int, val col: Int) {
    fun isInside(): Boolean = row in 0 until FIELD_SIZE && col in 0 until FIELD_SIZE
}

const val FIELD_SIZE = 10
val FLEET = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)

enum class Direction(val dr: Int, val dc: Int) {
    UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1)
}

class Player(val name: String) {
    val board: Array<Array<CellState>> = Array(FIELD_SIZE) { Array(FIELD_SIZE) { CellState.EMPTY } }
    val ships: MutableList<List<Cell>> = mutableListOf()

    private var shotsCount = 0
    private var hitsCount = 0

    val shots: Int get() = shotsCount
    val hits: Int get() = hitsCount

    fun accuracy(): Double = if (shotsCount == 0) 0.0 else hitsCount * 100.0 / shotsCount

    fun status(): String {
        val acc = String.format(java.util.Locale.US, "%.1f", accuracy())
        return "Игрок $name: выстрелов $shotsCount, попаданий $hitsCount, точность $acc%"
    }

    fun reset() {
        ships.clear()
        shotsCount = 0
        hitsCount = 0
        for (row in board) row.fill(CellState.EMPTY)
    }

    fun canPlaceShip(start: Cell, size: Int, horizontal: Boolean): Boolean {
        if (size !in 1..4) return false
        val cells = shipCells(start, size, horizontal)
        return cells.all { it.isInside() && board[it.row][it.col] == CellState.EMPTY } &&
                cells.all { cell ->
                    neighborsIncludingDiagonal(cell).all { board[it.row][it.col] != CellState.SHIP }
                }
    }

    private fun shipCells(start: Cell, size: Int, horizontal: Boolean): List<Cell> {
        return if (horizontal) start.copy(col = start.col + size - 1).let {
            (start.col..it.col).map { col -> Cell(start.row, col) }
        } else start.copy(row = start.row + size - 1).let {
            (start.row..it.row).map { row -> Cell(row, start.col) }
        }
    }

    fun placeShip(start: Cell, size: Int, horizontal: Boolean): Boolean {
        if (!canPlaceShip(start, size, horizontal)) return false
        val cells = shipCells(start, size, horizontal)
        cells.forEach { board[it.row][it.col] = CellState.SHIP }
        ships.add(cells)
        return true
    }

    fun hasShips(): Boolean = board.any { row -> row.any { it == CellState.SHIP } }

    fun shoot(cell: Cell): ShotResult {
        if (!cell.isInside()) return ShotResult.OutOfBounds
        if (board[cell.row][cell.col] == CellState.HIT || board[cell.row][cell.col] == CellState.MISS) {
            return ShotResult.AlreadyShot
        }

        shotsCount++
        return if (board[cell.row][cell.col] == CellState.SHIP) {
            hitsCount++
            board[cell.row][cell.col] = CellState.HIT

            val sunkShip = ships.find { ship -> ship.contains(cell) && ship.all { board[it.row][it.col] == CellState.HIT } }
            if (sunkShip != null) {
                sunkShip.forEach { board[it.row][it.col] = CellState.SUNK }
                ShotResult.Sunk(sunkShip)
            } else {
                ShotResult.Hit(cell)
            }
        } else {
            board[cell.row][cell.col] = CellState.MISS
            ShotResult.Miss
        }
    }

    fun neighborsIncludingDiagonal(cell: Cell): List<Cell> {
        val neighbors = mutableListOf<Cell>()
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = cell.row + dr
                val c = cell.col + dc
                if (r in 0 until FIELD_SIZE && c in 0 until FIELD_SIZE) {
                    neighbors.add(Cell(r, c))
                }
            }
        }
        return neighbors
    }
}