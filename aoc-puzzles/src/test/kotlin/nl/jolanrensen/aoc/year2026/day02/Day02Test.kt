package nl.jolanrensen.aoc.year2026.day02

import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.assertEquals
import kotlin.test.Test

class Day02Test : AocTest(Day02) {

    @Test
    fun `part 1 example 1`() = assertPart1("obbvb", 16)

    @Test
    fun `part 1 example 2`() = assertPart1("roygbv", 11)

    @Test
    fun `part 1 example 3`() = assertPart1("vbgyor", 30)

    @Test
    fun `part 1 example 4`() = assertPart1("vvvvvv", 35)

    @Test
    fun `part 2 example 1`() = assertPart2("rybryb", 32)

    @Test
    fun `part 2 example 2`() = assertPart2("vrvbvg", 33)

    @Test
    fun `part 2 example 3`() = assertPart2("groovyyoyo", 55)

    @Test
    fun `part 2 example 4`() = assertPart2("roygbvroygbvroygbv", 103)
}
