package nl.jolanrensen.aoc.year2026.day06

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Test

class Day06Test : AocTest(Day06) {

    @Test
    fun `part 1 example 1`() {
        // 4--9--2
        // |  |  |
        // 1--6--5
        // |  |  |
        // 3--8--7
        """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
        """.trimIndent().runningPart1() shouldBe "6"
    }

    @Test
    fun `parse input`() {
        val input =
            """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
            """.trimIndent()
        println(Day06.parseInputData(input))
    }

    @Test
    fun `part 1 example 2`() {
        // a 5x5 grid, where only some of the lights have a line in the manual:
        //
        //  1-- 2-- 3-- 4-- 5
        //  |   |   |   |   |
        //  6-- 7-- 8-- 9- 10
        //  |   |   |   |   |
        // 11- 12- 13- 14- 15
        //  |   |   |   |   |
        // 16- 17- 18- 19- 20
        //  |   |   |   |   |
        // 21- 22- 23- 24- 25
        """
        13-8,12,14,18
        1-2,6
        21-16,22
        7-2,6,8,12
        15-10,14,20
        3-2,4,8
        25-20,24
        9-4,8,10,14
        17-12,16,18,22
        5-4,10
        23-18,22,24
        11-6,12,16
        19-14,18,20,24
        """.trimIndent().runningPart1() shouldBe "13"
    }

    @Test
    fun `part 2 example 1`() {
        // 4--9--2
        // |  |  |
        // 1--6--5
        // |  |  |
        // 3--8--7
        val input =
            """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
            """.trimIndent()
        val grid = LightGridWithCoordinates(
            lightGrid = Day06.parseInputData(input),
            knownCoordinates = mapOf(
                1 to Coordinate(11, 20),
                2 to Coordinate(10, 22),
                3 to Coordinate(12, 20),
            ), // 1 and 3 are connected, meaning a step "down" is (x+1, y+0)
            requestedId = 7,
        )
        Day06.part2Solution(grid) shouldBe "12,22"
    }

    @Test
    fun `part 2 example 2`() {
        // a 5x5 grid, where only some of the lights have a line in the manual:
        //
        //  1-- 2-- 3-- 4-- 5
        //  |   |   |   |   |
        //  6-- 7-- 8-- 9- 10
        //  |   |   |   |   |
        // 11- 12- 13- 14- 15
        //  |   |   |   |   |
        // 16- 17- 18- 19- 20
        //  |   |   |   |   |
        // 21- 22- 23- 24- 25
        val input =
            """
            13-8,12,14,18
            1-2,6
            21-16,22
            7-2,6,8,12
            15-10,14,20
            3-2,4,8
            25-20,24
            9-4,8,10,14
            17-12,16,18,22
            5-4,10
            23-18,22,24
            11-6,12,16
            19-14,18,20,24
            """.trimIndent()

        val grid = LightGridWithCoordinates(
            lightGrid = Day06.parseInputData(input),
            knownCoordinates = mapOf(),
            requestedId = -1,
        )

        Day06.part2Solution(grid) shouldBe "12,22"
    }
}
