package nl.jolanrensen.aoc.year2026.day02

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.assertEquals
import kotlin.test.Test

class Day02Test : AocTest(Day02) {

    @Test
    fun `part 1 example 1`() {
        "obbvb".runningPart1() shouldBe "16"
    }

    @Test
    fun `part 1 example 2`() {
        "roygbv".runningPart1() shouldBe "11"
    }

    @Test
    fun `part 1 example 3`() {
        "vbgyor".runningPart1() shouldBe "30"
    }

    @Test
    fun `part 1 example 4`() {
        "vvvvvv".runningPart1() shouldBe "35"
    }

    @Test
    fun `part 2 example 1`() {
        "rybryb".runningPart2() shouldBe "32"
    }

    @Test
    fun `part 2 example 2`() {
        "vrvbvg".runningPart2() shouldBe "33"
    }

    @Test
    fun `part 2 example 3`() {
        "groovyyoyo".runningPart2() shouldBe "55"
    }

    @Test
    fun `part 2 example 4`() {
        "roygbvroygbvroygbv".runningPart2() shouldBe "103"
    }
}
