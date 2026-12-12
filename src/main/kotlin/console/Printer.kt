package console

import model.*

private const val RESET = "\u001B[0m"
private const val BLUE = "\u001B[104;97m"
private const val GREEN = "\u001B[42;97m"
private const val RED = "\u001B[41;97m"
private const val ORANGE = "\u001B[48;5;208;30m"

private fun painted(state: CellState, symbol: Char = state.symbol): String {
    val style = when (state) {
        CellState.SHIP -> GREEN
        CellState.MISS -> BLUE
        CellState.HIT -> RED
        CellState.SUNK -> ORANGE
        else -> ""
    }
    return if (style.isEmpty()) "$symbol" else "$style $symbol $RESET"
}

private fun header(): String = "  " + (0 until FIELD_SIZE).joinToString(" ") { " $it " }

private fun fieldRow(player: Player, row: Int, hideShips: Boolean): String {
    var s = "$row "
    for (col in 0 until FIELD_SIZE) {
        val state = player.stateAt(Cell(row, col))
        val visible = if (hideShips && state == CellState.SHIP) CellState.EMPTY else state
        val bow = if (hideShips && state == CellState.SHIP) player.boardDirection(Cell(row, col)) else null
        val symbol = when (bow) {
            Direction.UP -> '↑'
            Direction.DOWN -> '↓'
            Direction.LEFT -> '←'
            Direction.RIGHT -> '→'
            null -> visible.symbol
        }
        s += painted(visible, symbol) + " "
    }
    return s
}

fun printField(player: Player, hideShips: Boolean) {
    println(header())
    for (row in 0 until FIELD_SIZE) println(fieldRow(player, row, hideShips))
}

fun printBothFields(player: Player, enemy: Player) {
    val gap = "  "
    println("=== ВАШЕ ПОЛЕ ===".padEnd(header().length) + gap + "=== ПОЛЕ КОМПЬЮТЕРА ===")
    println(header() + gap + header())
    for (row in 0 until FIELD_SIZE) {
        println(fieldRow(player, row, false) + gap + fieldRow(enemy, row, true))
    }
}

fun printSection(title: String) {
    println("\n\u001B[36m" + "~".repeat(68) + RESET)
    println("\u001B[36m$title$RESET")
    println("\u001B[36m" + "~".repeat(68) + RESET)
}

fun printRules() {
    printSection("МОРСКОЙ БОЙ | ТАКТИЧЕСКАЯ ВЕРСИЯ")
    println("Поле 10x10, координаты 0-9. Победа — уничтожение всего флота.")
    println("Корабли не касаются даже углами. Обломки остаются препятствиями.")
    println("Расстановка: строка столбец направление носа. Пример: 4 2 a.")
    println("  w - вверх, a - влево, s - вниз, d - вправо.")
    printSection("1. КОРАБЛИ И ИХ ВОЗМОЖНОСТИ")
    println("Катер    | 1 палуба | 1 выстрел | 1-2 шага, 90°/180°, комбинации")
    println("Эсминец  | 2 палубы | 1 выстрел | 1 шаг или поворот 90°")
    println("Крейсер  | 3 палубы | 2 выстрела | 1 шаг или поворот 90°")
    println("Линкор   | 4 палубы | 3 выстрела | 1 шаг или поворот 90°")
    printSection("2. ПРАВИЛА ХОДА И ПОВРЕЖДЕНИЙ")
    println("Выберите один живой корабль и одно действие: атаку или маневр.")
    println("Хотя бы одно попадание за залп даёт ровно один дополнительный ход.")
    println("Три попадания подряд дают три хода. Можно снова выбрать любой корабль.")
    println("Маневр или залп без попаданий передаёт ход. Овхбка ход не расходует.")
    println("Повреждения сохраняются при движении и повороте. Поворот вокруг носа.")
    println("Повторное попадание в поврежденную палубу: РАНЕН, без потери прочности.")
    println("УБИТ — все палубы повреждены. Выстрел в обломки не даёт бонуса.")
    println("После маневра старые промахи могут устареть; повторный выстрел разрешён.")
    println("Все промежуточные позиции проверяются; ошибочный маневр отменяется целиком.")
    printSection("3. КОМАНДЫ")
    println("fire - атака; f - шаг; q - поворот налево/направо на 90°.")
    println("Только катер: ff - два шага; u - разворот на 180°.")
    println("qf/ef - поворот, затем шаг; fq/fe - шаг, затем поворот.")
    println("back - отмена выбора; 0 - выход при выборе ID.")
    printSection("4. ПРИМЕР ЗАЛПА ЛИНКОРА")
    println("Выберите ID линкора, введите fire и нажмите Enter.")
    println("Цель 1: 2 3 [Enter]")
    println("Цель 2: 2 4 [Enter]")
    println("Цель 3: 2 5 [Enter]")
    println("Каждая цель — два числа через пробел. Все цели различны.")
    println("После ввода всех целей программа выполнит залп и покажет результат.")
    println("Крейсер запрашивает две цели, катер и эсминец — одну.")
    println("print - до завершения ввода отменяет весь залп.")
    printSection("5. ОБОЗНАЧЕНИЯ")
    val labels = mapOf(
        CellState.EMPTY to "Пустая клетка / неизвестно",
        CellState.SHIP to "Целая палуба",
        CellState.HIT to "Поврежденная палуба",
        CellState.MISS to "Промах",
        CellState.SUNK to "Уничтоженный корабль"
    )
    for ((state, label) in labels.entries) println("${painted(state)} - $label")
    println("Стрелки показывают направление носа вашего корабля.")
    printSection("6. РЕЖИМЫ ИГРЫ")
    println("1 - Легкий: случайный корабль и случайные цели.")
    println("2 - Сложный: максимальный огневой мощь, поиск рядом с попаданиями.")
    println("3 - Защитный: как сложный, но иногда маневрирует раненым кораблём.")
    println("4 - Тренировка: собственный флот, проверка маневров без противника.")
}