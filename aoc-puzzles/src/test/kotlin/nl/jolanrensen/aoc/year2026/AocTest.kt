package nl.jolanrensen.aoc.year2026

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.Aoc

@Suppress("UNCHECKED_CAST")
abstract class AocTest(val day: Aoc<*>) {

    fun String.runningPart1(): String =
        withClue({ day.parseInputData(this) }) {
            (day as Aoc<Any?>).part1Solution(day.parseInputData(this))
        }

    fun String.runningPart2(): String =
        withClue({ day.parseInputData(this) }) {
            (day as Aoc<Any?>).part2Solution(day.parseInputData(this))
        }

    @Deprecated("", ReplaceWith("input.runningPart1() shouldBe expected.toString()"), DeprecationLevel.WARNING)
    protected fun assertPart1(input: String, expected: Int) =
        (day as Aoc<Any?>).part1Solution(day.parseInputData(input)) shouldBe expected.toString()

    @Deprecated("", ReplaceWith("input.runningPart2() shouldBe expected.toString()"), DeprecationLevel.WARNING)
    @Suppress("UNCHECKED_CAST")
    protected fun assertPart2(input: String, expected: Int) =
        (day as Aoc<Any?>).part2Solution(day.parseInputData(input)) shouldBe expected.toString()
}
