package org.example
import kotlin.random.Random

fun placePlayerShips(player: Player) {
    for ((index, size) in FLEET.withIndex()) {
        while (true) {
            println("\nКорабль №${index + 1}/${FLEET.size} (размер $size):")
            printField(player, false)
            println("Введите координаты, размер и направление: 4 2 h (вправо) или 4 2 v (вниз)")

            val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: continue
            if (parts.size != 3) {
                println("Нужно ровно 3 значения!")
                continue
            }

            val row = parts[0].toIntOrNull()
            val col = parts[1].toIntOrNull()
            val direction = parts[2].lowercase()

            if (row == null || col == null || direction !in listOf("h", "v")) {
                println("Неверный формат ввода. Попробуйте снова.")
                continue
            }

            val horizontal = direction == "h"
            val start = Cell(row, col)

            if (player.placeShip(start, size, horizontal)) {
                println("Корабль поставлен!")
                break
            } else {
                println("Нельзя поставить корабль здесь (за границей или касается другого корабля).")
            }
        }
    }
    println("Все корабли расставлены!")
    printField(player, false)
}

fun placeEnemyShips(enemy: Player) {
    repeat(100) {
        enemy.reset()
        var success = true

        for (size in FLEET.shuffled()) {
            val choices = (0 until FIELD_SIZE).flatMap { r ->
                (0 until FIELD_SIZE).map { c -> Cell(r, c) }
            }.shuffled()

            val placed = choices.any { start ->
                enemy.placeShip(start, size, true) || enemy.placeShip(start, size, false)
            }

            if (!placed) {
                success = false
                break
            }
        }

        if (success) {
            println("Компьютер расставил корабли.")
            return
        }
    }
    error("Не удалось расставить корабли компьютера")
}