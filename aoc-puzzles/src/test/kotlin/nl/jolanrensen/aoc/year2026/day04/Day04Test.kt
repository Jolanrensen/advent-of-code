package nl.jolanrensen.aoc.year2026.day04

import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Ignore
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

        val parsed = Day04.parseInputData(input)
        assert(parsed.joinToString("\n") { it.toString() } == input)
    }

    @Test
    fun `part 1 example 1`() =
        assertPart1(
            """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
            """.trimIndent(),
            16,
        )

    @Test
    fun `part 1 example 2`() = assertPart1("rgbrgbrgbr", 3)

    @Test
    fun `part 1 example 3`() = assertPart1("?rv", 2)

    @Test
    fun `part 1 example 4`() = assertPart1("o??v???y", 5)

    @Test
    fun `part 1 example 5`() = assertPart1("??bg?v??", 4)

    @Test
    fun `part 1 example 6`() = assertPart1("??b?????", 1)

    @Test
    fun `part 1 example 7`() = assertPart1("???", 1)

//    @Ignore
    @Test
    fun `part 2 example 1`() =
        assertPart2(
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
            """.trimIndent(),
            16,
        )
}
