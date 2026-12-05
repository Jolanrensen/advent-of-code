package nl.jolanrensen.aoc.year2026.day05

import io.kotest.matchers.shouldBe
import kotlinx.collections.immutable.persistentListOf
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

    @Test
    fun `Screen Int conversion`() {
        persistentListOf<Byte>(1, 2, 3, 4).toNumber() shouldBe 1234
        persistentListOf<Byte>(1, 2, 3, 4) shouldBe 1234.toScreen()
    }

    @Test
    fun `Screen Octal conversion`() {
        100.toScreen().toOctal() shouldBe 144.toScreen()
        123.toScreen().toOctal() shouldBe 173.toScreen()
        173.toScreen().toOctal() shouldBe 255.toScreen()
    }

    @Test
    fun parsing() {
        val input = "[9] [*9] [/2] [1->9] [oct] [bksp]"
        Day05.parseInputData(input).joinToString(" ") shouldBe input
    }
}
