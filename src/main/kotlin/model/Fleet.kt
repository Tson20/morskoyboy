package org.example.model

class Fleet {
    private val ships = mutableMapOf<Int, Ship>()
    private var nextId = 1

    fun find(cell: Cell): Ship? = ships.values.firstOrNull { cell in it.occupiedCells() }

    fun findDirection(cell: Cell): Direction? = find(cell)?.let { ship ->
        if (ship.position == cell && ship.isSunk) ship.direction else null
    }

    fun hasShips(): Boolean = ships.values.any { !it.isSunk }

    fun canPlace(ship: Ship): Boolean = ship.occupiedCells().all { cell ->
        cell.isInside() && find(cell) == null &&
                neighborsIncludingDiagonal(cell).none { find(it) != null }
    }

    fun place(type: ShipType, start: Cell, direction: Direction): Boolean {
        val ship = Ship(nextId, type, start, direction)
        if (!canPlace(ship)) return false
        ships[nextId] = ship
        nextId++
        return true
    }

    fun reset() {
        ships.clear()
        nextId = 1
    }

    // Добавили этот метод, чтобы Fleet знал, как искать соседей
    private fun neighborsIncludingDiagonal(cell: Cell): List<Cell> = buildList {
        for (dr in -1..1) for (dc in -1..1) {
            if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
        }
    }
}