package org.example.model

enum class CellState(val symbol: Char) {
    EMPTY('.'), SHIP('#'), HIT('X'), MISS('O'), SUNK('*');
    fun toChar(): Char = symbol
}