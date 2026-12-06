package nl.jolanrensen.aoc.year2026

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.Aoc

abstract class AocTest(val day: Aoc<*>) {

    @Suppress("UNCHECKED_CAST")
    protected fun assertPart1(input: String, expected: Int) =
        (day as Aoc<Any?>).part1Solution(day.parseInputData(input)) shouldBe expected.toString()

    @Suppress("UNCHECKED_CAST")
    protected fun assertPart2(input: String, expected: Int) =
        (day as Aoc<Any?>).part2Solution(day.parseInputData(input)) shouldBe expected.toString()
}
