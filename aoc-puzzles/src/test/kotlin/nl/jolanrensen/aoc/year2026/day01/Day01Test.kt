package nl.jolanrensen.aoc.year2026.day01

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Test

class Day01Test : AocTest(Day01) {

    @Test
    fun `part 1 example 1`() {
        """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
        """.trimIndent().runningPart1() shouldBe "186276"
    }

    @Test
    fun `part 2 example 1`() {
        """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
        """.trimIndent().runningPart2() shouldBe "193050"
    }
}
