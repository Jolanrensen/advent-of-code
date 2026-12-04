package nl.jolanrensen.aoc.year2026.day03

import nl.jolanrensen.aoc.year2026.AocTest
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
        assert(Day03.parseInputData(input).toString() == input)
    }

    @Test
    fun `part 1 example 1`() =
        assertPart1(
            """
            #...#
            .....
            .....
            .....
            #...#
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 1 example 2`() =
        assertPart1(
            """
            .#..#
            .....
            .....
            .#..#
            .....
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 1 example 3`() =
        assertPart1(
            """
            .....
            .....
            .##..
            .##..
            .....
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 1 example 4`() =
        assertPart1(
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 1 example 5`() =
        assertPart1(
            """
            #..#
            .##.
            .##.
            #..#
            """.trimIndent(),
            2,
        )

    @Test
    fun `part 1 example 6`() =
        assertPart1(
            """
            #...#
            .....
            ..#.#
            .....
            #.#.#
            """.trimIndent(),
            2,
        )

    @Test
    fun `part 1 example 7`() =
        assertPart1(
            """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
            """.trimIndent(),
            2,
        )

    @Test
    fun `part 1 example 8`() =
        assertPart1(
            """
            .##..
            .##.#
            .....
            #.##.
            ..##.
            """.trimIndent(),
            2,
        )

    @Test
    fun `part 1 example 9`() =
        assertPart1(
            """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
            """.trimIndent(),
            5,
        )

    @Test
    fun `part 1 example 10`() =
        assertPart1(
            """
            #####
            #####
            #####
            #####
            #####
            """.trimIndent(),
            30,
        )

    @Test
    fun `part 2 example 1`() =
        assertPart2(
            """
            #...#
            .....
            .....
            .....
            #...#
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 2 example 2`() =
        assertPart2(
            """
            .#...
            ....#
            .....
            #....
            ...#.
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 2 example 3`() =
        assertPart2(
            """
            ..#..
            .....
            #...#
            .....
            ..#..
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 2 example 4`() =
        assertPart2(
            """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
            """.trimIndent(),
            1,
        )

    @Test
    fun `part 2 example 5`() =
        assertPart2(
            """
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
            """.trimIndent(),
            6,
        )

    @Test
    fun `part 2 example 6`() =
        assertPart2(
            """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
            """.trimIndent(),
            6,
        )

    @Test
    fun `part 2 example 7`() =
        assertPart2(
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
            """.trimIndent(),
            5,
        )

    @Test
    fun `part 2 example 8`() =
        assertPart2(
            """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
            """.trimIndent(),
            196,
        )
}
