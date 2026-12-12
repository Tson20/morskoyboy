package org.example.model

sealed interface ShotResult {
    data object Miss : ShotResult
    data class Hit(val cell: Cell) : ShotResult
    data class Sunk(val cells: List<Cell>) : ShotResult
    data object AlreadyShot : ShotResult
    data object OutOfBounds : ShotResult
}