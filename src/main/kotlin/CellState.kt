package org.example

enum class CellState(val symbol: Char) {
    EMPTY('.'),
    SHIP('#'),
    HIT('X'),
    MISS('O'),
    SUNK('*');

    fun toChar(): Char = symbol
}