@file:OptIn(ExperimentalPowerAssert::class)

package nl.jolanrensen.aoc.year2026.day02

import nl.jolanrensen.aoc.Aoc
import kotlin.powerassert.ExperimentalPowerAssert
import kotlin.powerassert.PowerAssert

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
        // add the '-ea' VM option to run assert checks with Kotlin PowerAssert
        assert(part1Solution(parseInputData("obbvb")) == "16")
        assert(part1Solution(parseInputData("roygbv")) == "11")
        assert(part1Solution(parseInputData("vbgyor")) == "30")
        assert(part1Solution(parseInputData("vvvvvv")) == "35")

        println(runPart1Solution())
//        submitPart1Solution()

        assert(part2Solution(parseInputData("rybryb")) == "32")
        assert(part2Solution(parseInputData("vrvbvg")) == "33")
        assert(part2Solution(parseInputData("groovyyoyo")) == "55")
        assert(part2Solution(parseInputData("roygbvroygbvroygbv")) == "103")

        println(runPart2Solution())
//        submitPart2Solution()
    }

