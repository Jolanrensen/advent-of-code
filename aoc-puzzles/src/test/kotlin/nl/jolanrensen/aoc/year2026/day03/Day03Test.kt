package nl.jolanrensen.aoc.year2026.day03

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.assertEquals
import kotlin.test.Test

class Day03Test : AocTest(Day03) {

    @Test
    fun `test parsing`() {
        val input =
            """
            .#..#
            .....
            .....
            .#..#
            .....
            """.trimIndent()
        Day03.parseInputData(input).toString() shouldBe input
    }

    @Test
    fun `part 1 example 1`() {
        """
        #...#
        .....
        .....
        .....
        #...#
        """.trimIndent().runningPart1() shouldBe "1"
    }

    @Test
    fun `part 1 example 2`() {
        """
        .#..#
        .....
        .....
        .#..#
        .....
        """.trimIndent().runningPart1() shouldBe "1"
    }

    @Test
    fun `part 1 example 3`() {
        """
        .....
        .....
        .##..
        .##..
        .....
        """.trimIndent().runningPart1() shouldBe "1"
    }

    @Test
    fun `part 1 example 4`() {
        """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
        """.trimIndent().runningPart1() shouldBe "1"
    }

    @Test
    fun `part 1 example 5`() {
        """
        #..#
        .##.
        .##.
        #..#
        """.trimIndent().runningPart1() shouldBe "2"
    }

    @Test
    fun `part 1 example 6`() {
        """
        #...#
        .....
        ..#.#
        .....
        #.#.#
        """.trimIndent().runningPart1() shouldBe "2"
    }

    @Test
    fun `part 1 example 7`() {
        """
        #...#..
        .......
        ..#...#
        .......
        #...#..
        .......
        ..#...#
        """.trimIndent().runningPart1() shouldBe "2"
    }

    @Test
    fun `part 1 example 8`() {
        """
        .##..
        .##.#
        .....
        #.##.
        ..##.
        """.trimIndent().runningPart1() shouldBe "2"
    }

    @Test
    fun `part 1 example 9`() {
        """
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
        """.trimIndent().runningPart1() shouldBe "5"
    }

    @Test
    fun `part 1 example 10`() {
        """
        #####
        #####
        #####
        #####
        #####
        """.trimIndent().runningPart1() shouldBe "30"
    }

    @Test
    fun `part 2 example 1`() {
        """
        #...#
        .....
        .....
        .....
        #...#
        """.trimIndent().runningPart2() shouldBe "1"
    }

    @Test
    fun `part 2 example 2`() {
        """
        .#...
        ....#
        .....
        #....
        ...#.
        """.trimIndent().runningPart2() shouldBe "1"
    }

    @Test
    fun `part 2 example 3`() {
        """
        ..#..
        .....
        #...#
        .....
        ..#..
        """.trimIndent().runningPart2() shouldBe "1"
    }

    @Test
    fun `part 2 example 4`() {
        """
        ....#..
        .......
        #......
        .......
        ......#
        .......
        ..#....
        """.trimIndent().runningPart2() shouldBe "1"
    }

    @Test
    fun `part 2 example 5`() {
        """
        #..#..#
        .......
        .......
        #..#..#
        .......
        .......
        #..#..#
        """.trimIndent().runningPart2() shouldBe "6"
    }

    @Test
    fun `part 2 example 6`() {
        """
        ..#....
        ....#..
        .#....#
        ...#...
        #....#.
        ..#....
        ....#..
        """.trimIndent().runningPart2() shouldBe "6"
    }

    @Test
    fun `part 2 example 7`() {
        """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
        """.trimIndent().runningPart2() shouldBe "5"
    }

    @Test
    fun `part 2 example 8`() {
        """
        #######
        #######
        #######
        #######
        #######
        #######
        #######
        """.trimIndent().runningPart2() shouldBe "196"
    }
}
