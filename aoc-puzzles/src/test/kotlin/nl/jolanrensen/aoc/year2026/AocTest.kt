package nl.jolanrensen.aoc.year2026

import nl.jolanrensen.aoc.Aoc
import kotlin.test.assertEquals

abstract class AocTest(val day: Aoc<*>) {

    @Suppress("UNCHECKED_CAST")
    protected fun assertPart1(input: String, expected: Int) =
        assertEquals(expected.toString(), (day as Aoc<Any?>).part1Solution(day.parseInputData(input)))

    @Suppress("UNCHECKED_CAST")
    protected fun assertPart2(input: String, expected: Int) =
        assertEquals(expected.toString(), (day as Aoc<Any?>).part2Solution(day.parseInputData(input)))

}
