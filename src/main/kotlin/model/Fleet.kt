package model

class Fleet {
    private val ships = mutableMapOf<Int, Ship>()
    private var nextId = 1

    fun find(cell: Cell): Ship? = ships.values.firstOrNull { cell in it.occupiedCells() }
    fun findDirection(cell: Cell): Direction? = find(cell)?.let { ship ->
        if (ship.position == cell && ship.isSunk) ship.direction else null
    }

    fun hasShips(): Boolean = ships.values.any { !it.isSunk }
    fun living(): List<Ship> = ships.values.filter { !it.isSunk }
    fun find(id: Int): Ship? = ships[id]

    fun canPlace(ship: Ship): Boolean = ship.occupiedCells().all { cell ->
        cell.isInside() && find(cell) == null &&
                neighborsIncludingDiagonal(cell).none { find(it) != null }
    }

    fun place(type: ShipType, start: Cell, direction: Direction): Boolean {
        val ship = when (type) {
            ShipType.PATROL -> PatrolBoat(nextId, start, direction)
            ShipType.DESTROYER -> Destroyer(nextId, start, direction)
            ShipType.CRUISER -> Cruiser(nextId, start, direction)
            ShipType.BATTLESHIP -> Battleship(nextId, start, direction)
        }
        if (!canPlace(ship)) return false
        ships[nextId] = ship
        nextId++
        return true
    }

    fun manoeuvre(id: Int, action: Manoeuvre, commit: Boolean = true): Boolean {
        val ship = find(id) ?: return false
        var pos = Pose(ship.position, ship.direction)
        val steps = when (action) {
            Manoeuvre.DOUBLE_FORWARD -> listOf(Manoeuvre.FORWARD, Manoeuvre.FORWARD)
            Manoeuvre.LEFT_FORWARD -> listOf(Manoeuvre.LEFT, Manoeuvre.FORWARD)
            Manoeuvre.RIGHT_FORWARD -> listOf(Manoeuvre.RIGHT, Manoeuvre.FORWARD)
            Manoeuvre.FORWARD_LEFT -> listOf(Manoeuvre.FORWARD, Manoeuvre.LEFT)
            Manoeuvre.FORWARD_RIGHT -> listOf(Manoeuvre.FORWARD, Manoeuvre.RIGHT)
            Manoeuvre.LEFT_FORWARD_LEFT -> listOf(Manoeuvre.LEFT, Manoeuvre.FORWARD, Manoeuvre.LEFT)
            Manoeuvre.RIGHT_FORWARD_RIGHT -> listOf(Manoeuvre.RIGHT, Manoeuvre.FORWARD, Manoeuvre.RIGHT)
            else -> listOf(action)
        }

        val obstacles = ships.values.filter { it.id != id }.flatMap { it.occupiedCells() }.toSet()

        for (step in steps) {
            pos = when (step) {
                Manoeuvre.FORWARD -> pos.copy(position = Cell(pos.position.row + pos.direction.dr, pos.position.col + pos.direction.dc))
                Manoeuvre.LEFT -> pos.copy(direction = pos.direction.left())
                Manoeuvre.RIGHT -> pos.copy(direction = pos.direction.right())
                Manoeuvre.ABOUT -> pos.copy(direction = pos.direction.left().left())
                else -> error("Ожидался элементарный маневр")
            }
        }

        val newCells = ship.occupiedCells(pos)
        if (newCells.any { !it.isInside() } || newCells.any { it in obstacles } || newCells.any { cell -> neighborsIncludingDiagonal(cell).any { it in obstacles } }) return false

        if (commit) ship.relocate(pos)
        return true
    }

    fun reset() {
        ships.clear()
        nextId = 1
    }

    private fun neighborsIncludingDiagonal(cell: Cell): List<Cell> = buildList {
        for (dr in -1..1) for (dc in -1..1) {
            if (dr != 0 || dc != 0) add(Cell(cell.row + dr, cell.col + dc))
        }
    }
}