package model

abstract class Ship(
    val id: Int,
    val type: ShipType,
    position: Cell,
    direction: Direction
) : Movable {
    var position = position
        private set
    var direction = direction
        private set

    abstract val firepower: Int
    override fun manoeuvres() = setOf(Manoeuvre.FORWARD, Manoeuvre.LEFT, Manoeuvre.RIGHT)

    private val damaged = mutableSetOf<Int>()
    val size: Int get() = type.size
    val health: Int get() = size - damaged.size
    val isSunk: Boolean get() = health == 0

    internal fun relocate(pose: Pose) {
        position = pose.position
        direction = pose.direction
    }

    fun occupiedCells(pose: Pose = Pose(position, direction)): List<Cell> = (0 until size).map { index ->
        Cell(
            pose.position.row + index * pose.direction.dr,
            pose.position.col + index * pose.direction.dc
        )
    }

    fun isDamaged(cell: Cell): Boolean = occupiedCells().indexOf(cell) in damaged

    fun receiveHit(cell: Cell): ShotResult {
        if (isSunk) return ShotResult.AlreadyShot
        val index = occupiedCells().indexOf(cell)
        require(index >= 0) { "Клетка не принадлежит кораблю" }
        damaged.add(index)
        return if (isSunk) ShotResult.Sunk(occupiedCells()) else ShotResult.Hit
    }

    fun description(): String = "#$id $type: ${position} $direction, ${health}/$size, выстрелов: $firepower, маневры: ${manoeuvres()}"
}