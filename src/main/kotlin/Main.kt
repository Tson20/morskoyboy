package org.example

fun readCell(): Cell? {
    val parts = readlnOrNull()?.trim()?.split(Regex("\\s+")) ?: return null
    if (parts.size != 2) return null
    val row = parts[0].toIntOrNull() ?: return null
    val col = parts[1].toIntOrNull() ?: return null
    return Cell(row, col)
}

private fun resultToString(result: ShotResult): String = when (result) {
    ShotResult.Miss -> "Мимо"
    is ShotResult.Hit -> "Ранен"
    is ShotResult.Sunk -> "Убит! ${result.cells.joinToString { "${it.row},${it.col}" }}"
    ShotResult.AlreadyShot -> "Уже стреляли"
    ShotResult.OutOfBounds -> "За границей поля"
}

private fun reportFormat(actual: ShotResult): ShotResult {
    println("Компьютер: координаты (r - номер, c - номер, y - убит)?")
    val answer = readlnOrNull()?.trim()?.lowercase() ?: return actual

    if (answer == "m") return ShotResult.Miss

    if (answer == "r" || answer == "y") {
        // Если корабль реально убит
        if (actual is ShotResult.Sunk) {
            return actual
        }
        // Если игрок врет и говорит "убит", когда корабль только ранен
        else if (actual is ShotResult.Hit) {
            if (answer == "y") {
                println("Игрок не может соврать про убийство, корабль ещё не потоплен!")
            }
            return actual
        }
    }

    return actual
}

fun main() {
    val human = Player("Вы")
    val computer = Player("Компьютер")
    val ai = EnemyAI()

    printRules()
    println("\n=== РАССТАНОВКА ВАШИХ КОРАБЛЕЙ ===")
    placePlayerShips(human)
    println("\n=== КОМПЬЮТЕР РАССТАВЛЯЕТ КОРАБЛИ ===")
    placeEnemyShips(computer)
    println("\n=== ИГРА НАЧАЛАСЬ ===")

    var humanTurn = true
    while (human.hasShips() && computer.hasShips()) {
        printBothFields(human, computer)

        if (humanTurn) {
            println("\nВаш ход (строка столбец):")
            val cell = readCell() ?: continue
            val result = computer.shoot(cell)
            println("Вы: ${resultToString(result)}")
            if (result is ShotResult.Miss) humanTurn = false
        } else {
            println("\nХод компьютера...")
            val cell = ai.chooseShot() ?: break
            if (cell.isInside()) {
                println("Компьютер стреляет в (${cell.row}, ${cell.col})")
                val actual = human.shoot(cell)
                val reported = reportFormat(actual)
                ai.onShotResult(cell, reported)
                println("Результат: ${resultToString(reported)}")
                if (reported is ShotResult.Miss) humanTurn = true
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