package nl.jolanrensen.aoc.year2026.day10

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Ignore
import kotlin.test.Test

/**
 * Icy Expanse: regions separated by blank lines, `.` paths, `#` crystals,
 * `@` robots, `S` shelters. One instruction moves a single robot one step;
 * robots may only stand on paths/shelters and never share a tile. Per region
 * the minimum number of instructions to get every robot onto a distinct
 * shelter is computed, and the answer is the product over all regions.
 *
 * Part 2 tests are not included: part 2 is still locked at the time of
 * writing, so no part 2 examples exist yet.
 */
class Day10Test : AocTest(Day10) {

    private val region1 =
        """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################
        """.trimIndent()

    private val region2 =
        """
        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################
        """.trimIndent()

    private val region3 =
        """
        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
        """.trimIndent()

    @Test
    fun `part 1 example - all three regions`() {
        // The example from the puzzle description: the regions take 28, 36
        // and 48 instructions respectively, and the answer is their product.
        // Regions are separated by a blank line.
        """
        ${region1.lines().joinToString("\n", prefix = "|")}
        |
        ${region2.lines().joinToString("\n", prefix = "|")}
        |
        ${region3.lines().joinToString("\n", prefix = "|")}
        """.trimMargin().runningPart1() shouldBe "48384"
    }

    @Test
    fun `part 1 example - first region only`() {
        // With a single region the answer is just that region's minimum:
        // 3 robots, 3 shelters, e.g. DDDDRRRR + RRRRDDDD + DDDDRRUURRDD.
        region1.runningPart1() shouldBe "28"
    }

    @Test
    fun `part 1 example - second region only`() {
        // 4 robots, 4 shelters, minimum 36 instructions.
        region2.runningPart1() shouldBe "36"
    }

    @Test
    fun `part 1 example - third region only`() {
        // 3 robots, 3 shelters, minimum 48 instructions.
        region3.runningPart1() shouldBe "48"
    }

    @Test
    fun `part 1 example - first two regions`() {
        // 28 * 36 = 1008.
        """
        ${region1.lines().joinToString("\n", prefix = "|")}
        |
        ${region2.lines().joinToString("\n", prefix = "|")}
        """.trimMargin().runningPart1() shouldBe "1008"
    }

    @Test
    fun `part 1 handcrafted - single robot straight corridor`() {
        // One robot, one shelter, four steps to the right: 4 instructions.
        """
        #######
        #@...S#
        #######
        """.trimIndent().runningPart1() shouldBe "4"
    }

    @Test
    fun `part 1 handcrafted - single robot detour around crystal`() {
        // The crystal blocks the direct route, so the robot must dip into
        // the lower row and come back up: Manhattan distance is 4, but the
        // shortest path costs 4 + 2 = 6 instructions.
        """
        #######
        #@.#.S#
        #.....#
        #######
        """.trimIndent().runningPart1() shouldBe "6"
    }
}
