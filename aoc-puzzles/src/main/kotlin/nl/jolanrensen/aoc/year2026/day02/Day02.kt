package nl.jolanrensen.aoc.year2026.day02

import nl.jolanrensen.aoc.Aoc

typealias Program = List<WaypointColor>

object Day02 : Aoc<Program>(year = 2026, day = 2) {

    val waypointSequence = sequence {
        while (true) yieldAll(WaypointColor.entries)
    }

    override fun parseInputData(input: String): Program =
        input.trim().map { WaypointColor.of(it) }

    override fun part1Solution(input: Program): String = distanceTraveled(input).toString()

    override fun part2Solution(input: Program): String =
        distanceTraveled(
            input.sortedByDescending {
                if (it == waypointSequence.first()) {
                    // since we're starting at RED, the max distance to travel is to the next RED
                    // so this should be first in the sequence, and since we're descending: MAX_VALUE
                    Int.MAX_VALUE
                } else {
                    // Else, the max distance to travel is simply the reversed order in the sequence of colors
                    WaypointColor.entries.indexOf(it)
                }
            }
        ).toString()

    private fun distanceTraveled(input: Program): Int {
        println("input: ${input.joinToString("") { it.letter.toString() }}")
        val iterator = waypointSequence.iterator()
        val _ = iterator.next() // initial
        return input.sumOf {
            var distance = 0
            do {
                distance++
            } while (iterator.next() != it)
//            println("travelled $distance to $it")
            distance
        }
    }
}

enum class WaypointColor(val letter: Char) {
    RED('r'),
    ORANGE('o'),
    YELLOW('y'),
    GREEN('g'),
    BLUE('b'),
    VIOLET('v');

    companion object {
        fun of(letter: Char): WaypointColor = entries.single { it.letter == letter }
    }
}

suspend fun main(): Unit =
    with(Day02) {
        println(runPart1Solution())
//        submitPart1Solution()

        println(runPart2Solution())
//        submitPart2Solution()
    }

