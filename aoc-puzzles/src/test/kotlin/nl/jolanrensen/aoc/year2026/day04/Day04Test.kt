package nl.jolanrensen.aoc.year2026.day04

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Test

class Day04Test : AocTest(Day04) {

    @Test
    fun `test parsing`() {
        val input =
            """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
            """.trimIndent()

        Day04.parseInputData(input).joinToString("\n") { it.toString() } shouldBe input
    }

    @Test
    fun `part 1 example 1`() {
        """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
        """.trimIndent().runningPart1() shouldBe "16"
    }

    @Test
    fun `part 1 example 2`() {
        "rgbrgbrgbr".runningPart1() shouldBe "3"
    }

    @Test
    fun `part 1 example 3`() {
        "?rv".runningPart1() shouldBe "2"
    }

    @Test
    fun `part 1 example 4`() {
        "o??v???y".runningPart1() shouldBe "5"
    }

    @Test
    fun `part 1 example 5`() {
        "??bg?v??".runningPart1() shouldBe "4"
    }

    @Test
    fun `part 1 example 6`() {
        "??b?????".runningPart1() shouldBe "1"
    }

    @Test
    fun `part 1 example 7`() {
        "???".runningPart1() shouldBe "1"
    }

    @Test
    fun `part 2 example 1`() {
        """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
        """.trimIndent().runningPart2() shouldBe "16"
    }
}
