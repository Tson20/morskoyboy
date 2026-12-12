package org.example

import org.example.model.Cell
import org.example.model.ShotResult
import org.example.model.Player
import org.example.engine.BattleModel
import org.example.ai.EnemyAI
import org.example.console.*

fun main() {
    val human = Player("Вы")
    val computer = Player("Компьютер")

    printRules()
    println("\n=== РАССТАНОВКА ВАШИХ КОРАБЛЕЙ ===")
    placePlayerShips(human)
    println("\n=== КОМПЬЮТЕР РАССТАВЛЯЕТ КОРАБЛИ ===")
    placeEnemyShips(computer)
    println("\n=== ИГРА НАЧАЛАСЬ ===")

    val ai = EnemyAI()
    val battle = BattleModel(human, computer)

    while (!battle.isFinished) {
        printBothFields(human, computer)

        if (battle.humanTurn) {
            println("\nВаш ход (строка столбец):")
            val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: continue
            if (parts.size != 2) continue
            val row = parts[0].toIntOrNull() ?: continue
            val col = parts[1].toIntOrNull() ?: continue

            val result = battle.fire(Cell(row, col))
            when (result) {
                ShotResult.Miss -> println("Мимо")
                is ShotResult.Hit -> println("Ранен")
                is ShotResult.Sunk -> println("Убит! (${result.cells.size} палуб)")
                ShotResult.AlreadyShot -> println("Уже стреляли")
                ShotResult.OutOfBounds -> println("За границей")
            }
        } else {
            println("\nХод компьютера...")
            val cell = ai.chooseShot() ?: break
            if (cell.isInside()) {
                println("Компьютер стреляет в (${cell.row}, ${cell.col})")
                val result = battle.fire(cell)
                ai.onShotResult(cell, result)
                when (result) {
                    ShotResult.Miss -> println("Компьютер промахнулся.")
                    is ShotResult.Hit -> println("Компьютер попал!")
                    is ShotResult.Sunk -> println("Компьютер убил ваш корабль!")
                    else -> Unit
                }
            }
        }
    }

    printBothFields(human, computer)
    if (human.hasShips()) {
        println("Вы победили!")
    } else {
        println("Победил компьютер!")
    }
    println(human.status())
    println(computer.status())
}