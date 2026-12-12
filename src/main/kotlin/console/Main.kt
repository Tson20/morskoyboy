package console

import model.*
import engine.*
import ai.*

private val commands = mapOf(
    "f" to Manoeuvre.FORWARD,
    "ff" to Manoeuvre.DOUBLE_FORWARD,
    "q" to Manoeuvre.LEFT,
    "e" to Manoeuvre.RIGHT,
    "u" to Manoeuvre.ABOUT,
    "qf" to Manoeuvre.LEFT_FORWARD,
    "ef" to Manoeuvre.RIGHT_FORWARD,
    "fq" to Manoeuvre.FORWARD_LEFT,
    "fe" to Manoeuvre.FORWARD_RIGHT
)

private fun askAction(player: Player): GameAction? {
    while (true) {
        player.livingShips().forEach { println(it.description()) }
        print("ВАШ ХОД > ID корабля (0 - выход): ")
        val input = readlnOrNull() ?: return null
        if (input.trim() == "0") return null

        val ship = input.trim().toIntOrNull()?.let { player.ship(it) }
        if (ship == null || ship.isSunk) {
            println("Нет действующего корабля.")
            continue
        }

        val available = commands.filterValues { it in ship.manoeuvres() }
        print("fire - атака (${ship.firepower} выстр.); ")
        print("+ ${available.keys.joinToString(", ")} ")
        print("| ВАШ ХОД > Команда (back - отмена): ")

        val command = readlnOrNull()?.trim()?.lowercase() ?: return null
        if (command == "back") continue

        if (command == "fire") {
            val targets = mutableListOf<Cell>()
            while (targets.size < ship.firepower) {
                print("ВАШ ХОД > Цель ${targets.size+1}/${ship.firepower} (строка столбец; back - отмена): ")
                val line = readlnOrNull() ?: return null
                if (line.trim().lowercase() == "back") break

                val parts = line.trim().split(Regex("\\s+"))
                if (parts.size != 2) {
                    println("Введите два числа.")
                    continue
                }
                val r = parts[0].toIntOrNull()
                val c = parts[1].toIntOrNull()
                if (r == null || c == null) {
                    println("Неверный формат.")
                    continue
                }
                val cell = Cell(r, c)
                if (!cell.isInside() || cell in targets) {
                    println("Цель не подходит.")
                    continue
                }
                targets.add(cell)
            }
            if (targets.size == ship.firepower) return GameAction.Attack(ship.id, targets)
            continue
        }

        val move = available[command]
        if (move != null) return GameAction.Navigate(ship.id, move)
        println("Команда недоступна этому кораблю.")
    }
}

private fun whileMode(): String? {
    while (true) {
        print("\nРЕЖИМ > Введите 1, 2, 3 или 4: ")
        val mode = readlnOrNull()?.trim() ?: return null
        if (mode in setOf("1", "2", "3", "4")) return mode
        println("Неизвестный режим. Повторите ввод.")
    }
}

fun main() {
    printRules()
    val human = Player("Вы")
    val computer = Player("Компьютер")

    val mode = whileMode() ?: return
    if (mode == "4") {
        placePlayerShips(human)
        while (true) {
            printField(human, false)
            val action = askAction(human) ?: return
            if (action is GameAction.Navigate) {
                println(human.manoeuvre(action.shipId, action.manoeuvre))
            } else {
                println("В тренировке доступны только маневры.")
            }
        }
    }

    val ai: GameAI = when (mode) {
        "1" -> RandomAI()
        "3" -> DefensiveAI()
        else -> SmartAI()
    }

    while (true) {
        print("\nРАССТАНОВКА > 1 - вручную, 2 - автоматически: ")
        when (readlnOrNull()?.trim()) {
            "1" -> { placePlayerShips(human); break }
            "2" -> { placeEnemyShips(human); break }
            else -> println("Введите 1 или 2.")
        }
    }

    placeEnemyShips(computer)
    val battle = BattleModel(human, computer)

    while (!battle.isFinished) {
        printBothFields(human, computer)
        val isHuman = battle.humanTurn
        if (isHuman) println("\nВАШ ХОД")

        val action = if (isHuman) askAction(human) ?: return else ai.choose(computer)
        val result = battle.execute(action)

        when (result) {
            is ActionResult.Attacked -> result.results.forEach { (cell, shot) ->
                println("${if (isHuman) "Вы" else "Компьютер"}: $cell — $shot")
            }
            is ActionResult.Rejected -> println(result.reason)
            ActionResult.Moved -> println(if (isHuman) "Выполнен маневр" else "Противник маневрирует")
        }

        if (result is ActionResult.Attacked) {
            if (isHuman) {
                println("\nИтог залпа: ${result.results.joinToString { "${it.first} — ${it.second}" }}")
                println("Доп. ход: ${battle.humanTurn == isHuman}")
            } else {
                ai.observe(result)
            }
        } else if (result is ActionResult.Moved) {
            ai.opponentMoved()
        }

        if (!battle.isFinished) {
            printBothFields(human, computer)
        }
    }

    println("\n${if (human.hasShips()) "Вы победили!" else "Победил компьютер!"}")
    println(human.status()); println(computer.status())
}