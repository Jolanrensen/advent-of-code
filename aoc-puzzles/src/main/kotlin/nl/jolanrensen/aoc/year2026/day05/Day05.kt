package nl.jolanrensen.aoc.year2026.day05

import nl.jolanrensen.aoc.Aoc

object Day05 : Aoc<Set<Button>>(year = 2026, day = 5) {

    override fun parseInputData(input: String): Set<Button> =
        input.trim()
            .split(" ")
            .map { Button.parse(it) }
            .toSet()

    override fun part1Solution(input: Set<Button>): String {
        val distinctResultingNumbers = buildSet {
            // 3 deep
            for (button1 in input) {
                // we can skip initial buttons that don't change the screen
                if (button1 !is Button.Append && button1 !is Button.Replace) continue

                for (button2 in input) {
                    for (button3 in input) {
                        val result = emptyScreen
                            .press(button1)
                            .press(button2)
                            .press(button3)
                        this += result.toNumber()
                    }
                }
            }
        }
        return distinctResultingNumbers.sum().toString()
    }

    override fun part2Solution(input: Set<Button>): String {
        val numbersFound = mutableSetOf<Int>()
        val todoList = ArrayDeque<Screen>()
            .also { it += emptyScreen }

        while (todoList.isNotEmpty()) {
            val screen = todoList.removeFirst()
            val buttons =
                if (screen == emptyScreen) {
                    input.filter { it is Button.Append || it is Button.Replace }.toSet()
                } else {
                    input
                }
            for (button in buttons) {
                val result = screen.press(button)
                val resultNumber = result.toNumber()

                // if a number is already found, there's no need to explore this path further
                if (result != screen && resultNumber !in numbersFound) {
                    numbersFound += resultNumber
                    todoList.addLast(result)
                }
            }
        }

        return numbersFound.sum().toString()
    }
}

suspend fun main(): Unit =
    with(Day05) {
//        println(runPart1Solution())
//        println(runPart2Solution())
    }
