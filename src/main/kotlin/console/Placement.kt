package org.example.console

import org.example.model.*

fun placePlayerShips(player: Player) {
    for ((index, size) in FLEET.withIndex()) {
        while (true) {
            println("\nКорабль №${index + 1}/${FLEET.size} (размер $size):")
            printField(player, false)
            println("Введите координаты и направление (например, 0 0 h или 0 0 v):")

            val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: continue
            if (parts.size != 3) {
                println("Нужно ровно 3 значения: строка, столбец, направление (h или v)!")
                continue
            }

            val row = parts[0].toIntOrNull()
            val col = parts[1].toIntOrNull()
            val direction = when (parts[2].lowercase()) {
                "h" -> Direction.RIGHT
                "v" -> Direction.DOWN
                else -> null
            }

            if (row == null || col == null || direction == null) {
                println("Неверный формат ввода. Попробуйте снова.")
                continue
            }

            val start = Cell(row, col)
            // Программа сама подставляет размер size из списка FLEET
            if (player.placeShip(start, size, direction)) {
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
                Direction.entries.any { dir -> enemy.placeShip(start, size, dir) }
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
    error("Не удалось расставить флот компьютера")
}