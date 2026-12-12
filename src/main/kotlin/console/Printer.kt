package org.example.console

import org.example.model.*

private const val RESET = "\u001B[0m"
private const val BLUE = "\u001B[44;37m"
private const val RED = "\u001B[41;37m"
private const val ORANGE = "\u001B[48;5;208;30m"

private fun paint(state: CellState): String {
    val style = when (state) {
        CellState.MISS -> BLUE
        CellState.HIT -> RED
        CellState.SUNK -> ORANGE
        else -> ""
    }
    return if (style.isEmpty()) "${state.symbol}" else "$style ${state.symbol} $RESET"
}

fun printField(player: Player, hideShips: Boolean) {
    println("\n=== ${player.name.uppercase()} ===")
    print("   ")
    for (c in 0 until FIELD_SIZE) print("$c ")
    println()
    for (r in 0 until FIELD_SIZE) {
        print("$r  ")
        for (c in 0 until FIELD_SIZE) {
            val state = player.stateAt(Cell(r, c))
            val shown = if (hideShips && state == CellState.SHIP) CellState.EMPTY else state
            print("${paint(shown)} ")
        }
        println()
    }
}

fun printBothFields(player: Player, enemy: Player) {
    println("\n=== ПОЛЕ ИГРОКА ===")
    printField(player, false)
    println("\n=== ПОЛЕ КОМПЬЮТЕРА ===")
    printField(enemy, true)
}

fun printRules() {
    println("--- МОРСКОЙ БОЙ — ${FIELD_SIZE}x${FIELD_SIZE} ---")
    println("Корабли: ${FLEET.joinToString(", ")}. Всего кораблей: ${FLEET.size}.")
    println("Запрещено: ставить корабли вплотную, стрелять в одно место.")
    println("Ввод: координаты (row col), например: 3 5")
    println("Цвета: синий — промах, красный — ранен, оранжевый — убит.")
    println("Терминал должен поддерживать ANSI-цвета.")
}