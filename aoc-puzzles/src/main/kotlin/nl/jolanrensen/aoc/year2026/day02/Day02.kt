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

    private fun distanceTraveled(input: Program): Int {
        val iterator = waypointSequence.iterator()
        val _ = iterator.next() // initial
        return input.sumOf {
            var distance = 0
            do {
                distance++
            } while (iterator.next() != it)
            // println("travelled $distance to $it")
            distance
        }
    }

    override fun part2Solution(input: Program): String {
        TODO("Not yet implemented")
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


    }

