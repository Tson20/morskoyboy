package org.example.model

class Player(val name: String) {
    private val fleet = Fleet()
    private val misses = mutableSetOf<Cell>()
    var shots = 0
        private set
    var hits = 0
        private set

    fun accuracy(): Double = if (shots == 0) 0.0 else hits * 100.0 / shots
    fun status(): String = "Игрок $name: выстрелов $shots, попаданий $hits, точность ${"%.1f".format(accuracy())}%"

    fun stateAt(cell: Cell): CellState {
        require(cell.isInside())
        val ship = fleet.find(cell)
        return when {
            ship == null -> if (cell in misses) CellState.MISS else CellState.EMPTY
            ship.isSunk -> CellState.SUNK
            ship.takeDamage(cell) is ShotResult.Hit -> CellState.HIT
            else -> CellState.EMPTY
        }
    }

    fun hit(cell: Cell): Boolean {
        if (!cell.isInside()) return false
        val ship = fleet.find(cell) ?: return false
        return ship.takeDamage(cell) is ShotResult.Hit
    }

    fun hasShips(): Boolean = fleet.hasShips()

    fun receiveShot(cell: Cell): ShotResult {
        if (!cell.isInside()) return ShotResult.OutOfBounds
        if (!canShoot(cell)) return ShotResult.AlreadyShot
        val ship = fleet.find(cell)
        return if (ship != null) ship.takeDamage(cell) else {
            misses.add(cell)
            ShotResult.Miss
        }
    }

    // ИСПРАВЛЕНИЕ ЗДЕСЬ: добавили "is" перед ShotResult.Hit
    fun recordShot(result: ShotResult) {
        when (result) {
            ShotResult.Miss -> shots++
            is ShotResult.Hit, is ShotResult.Sunk -> { shots++; hits++ }
            else -> Unit
        }
    }

    fun neighborsIncludingDiagonal(cell: Cell): List<Cell> = buildList {
        for (dr in -1..1) for (dc in -1..1) {
            if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
        }
    }

    fun reset() {
        fleet.reset()
        misses.clear()
        shots = 0
        hits = 0
    }

    fun placeShip(start: Cell, size: Int, direction: Direction): Boolean {
        val type = ShipType.fromSize(size) ?: return false
        return fleet.place(type, start, direction)
    }

    fun boardDirection(cell: Cell): Direction? = fleet.find(cell)?.direction
    fun canShoot(cell: Cell): Boolean = cell.isInside() && stateAt(cell) !in setOf(CellState.HIT, CellState.MISS, CellState.SUNK)
}