package nl.jolanrensen.aoc.year2026.day05

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Test

class Day05Test : AocTest(Day05) {

    @Test
    fun `part 1 example 1`() {
        "[9] [*9] [/2] [1->9] [oct] [bksp]".runningPart1() shouldBe "4268"
    }

    @Test
    fun `part 2 example 1`() {
        "[9] [*9] [/2] [1->9] [oct] [bksp]".runningPart2() shouldBe "35332647"
    }
}
