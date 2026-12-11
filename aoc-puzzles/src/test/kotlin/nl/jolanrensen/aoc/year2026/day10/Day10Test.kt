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
 * Part 2 (broadcast mode): each instruction is sent to every robot in a
 * group simultaneously; every robot moves in the instructed direction if
 * it is able to (and otherwise does nothing). Robots in shelters still
 * follow instructions they are able to follow, leaving the shelter and
 * needing to be instructed back. Again the answer is the product over all
 * regions of the per-region broadcast minimums.
 *
 * Robots cannot bump into each other: they have their own separate
 * paths. Every handcrafted test below gives each robot its own
 * walled-off corridor, so no two robots can ever meet.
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

    @Test
    fun `part 2 example - all three regions`() {
        // The regions take 21, 16 and 34 broadcast instructions respectively
        // (e.g. RRRRDLLLLDDDDRRUURRDD for the first region), and the answer
        // is their product. Regions are separated by a blank line.
        """
        ${region1.lines().joinToString("\n", prefix = "|")}
        |
        ${region2.lines().joinToString("\n", prefix = "|")}
        |
        ${region3.lines().joinToString("\n", prefix = "|")}
        """.trimMargin().runningPart2() shouldBe "11424"
    }

    @Test
    fun `part 2 example - first region only`() {
        // With a single region the answer is just that region's minimum:
        // 3 robots, 3 shelters, 21 broadcast instructions.
        region1.runningPart2() shouldBe "21"
    }

    @Test
    fun `part 2 example - second region only`() {
        // 4 robots, 4 shelters, 16 broadcast instructions,
        // e.g. DDRRRRDDLLDRDRRR.
        region2.runningPart2() shouldBe "16"
    }

    @Test
    fun `part 2 example - third region only`() {
        // 3 robots, 3 shelters, 34 broadcast instructions,
        // e.g. RRRLDLLDDDDRRDDRRRRUULLLUURRRRDDDD.
        region3.runningPart2() shouldBe "34"
    }

    @Test
    fun `part 2 example - first two regions`() {
        // 21 * 16 = 336.
        """
        ${region1.lines().joinToString("\n", prefix = "|")}
        |
        ${region2.lines().joinToString("\n", prefix = "|")}
        """.trimMargin().runningPart2() shouldBe "336"
    }

    @Test
    fun `part 2 handcrafted - single robot straight corridor`() {
        // With a single robot, broadcast mode behaves like part 1: the robot
        // needs 4 instructions to reach the shelter, and no sequence of fewer
        // instructions can move it 4 tiles (it follows each instruction at
        // most once, so its walked path is at least 4 tiles long).
        """
        #######
        #@...S#
        #######
        """.trimIndent().runningPart2() shouldBe "4"
    }

    @Test
    fun `part 2 handcrafted - single robot detour around crystal`() {
        // Same detour as in part 1: BFS distance 6, and a broadcast sequence
        // must make the robot follow at least 6 moves.
        """
        #######
        #@.#.S#
        #.....#
        #######
        """.trimIndent().runningPart2() shouldBe "6"
    }

    @Test
    fun `part 2 handcrafted - two robots move in lockstep`() {
        // Both robots are 4 tiles left of the shelter in their own walled-off
        // row, so a single broadcast instruction moves both one step: RRRR
        // shelters both robots simultaneously in 4 instructions. Individually
        // each robot needs 4 moves, so 4 is optimal.
        """
        #######
        #@...S#
        #######
        #@...S#
        #######
        """.trimIndent().runningPart2() shouldBe "4"
    }

    @Test
    fun `part 2 handcrafted - two robots sheltered in a single instruction`() {
        // Both robots are exactly one tile left of the shelter in their own
        // walled-off row, so the single broadcast instruction R moves both
        // onto their shelters at the same time. Neither robot starts on a
        // shelter, so at least one instruction is required: 1 is optimal.
        """
        #######
        #@S####
        #######
        #@S####
        #######
        """.trimIndent().runningPart2() shouldBe "1"
    }

    @Test
    fun `part 2 handcrafted - blocked robot in shelter does nothing`() {
        // The bottom robot reaches its shelter with the first R, where the
        // crystal to its right blocks every further R: it stays put in its
        // own walled-off row while the top robot completes its three R
        // instructions. The top robot individually needs 3 moves, so 3 is
        // optimal.
        //   R: top robot -> col 2, bottom robot -> its shelter
        //   R: top robot -> col 3, bottom robot blocked by the crystal
        //   R: top robot -> its shelter
        """
        ########
        #@..S..#
        ########
        #@S#...#
        ########
        """.trimIndent().runningPart2() shouldBe "3"
    }

    @Test
    fun `part 2 handcrafted - independent corridors share one instruction sequence`() {
        // The top robot must detour through the middle row (BFS distance 7:
        // R D R R R R U), while the bottom robot in its own walled corridor
        // needs 5 R instructions and is blocked against the walls for the
        // vertical ones. Broadcasting R D R R R R U moves the bottom robot
        // along rightward with the R instructions (blocked for the D and
        // U), and it is sheltered exactly when the top robot's R run ends:
        //   R: top -> (1,2),   bottom -> col 2
        //   D: top -> (2,2),   bottom blocked by the wall above
        //   R: top -> (2,3),   bottom -> col 3
        //   R: top -> (2,4),   bottom -> col 4
        //   R: top -> (2,5),   bottom -> col 5
        //   R: top -> (2,6),   bottom -> its shelter
        //   U: top -> shelter, bottom blocked by the wall above
        // The top robot individually needs 7 moves, so 7 is optimal.
        """
        ########
        #@.#..S#
        #......#
        ########
        #@....S#
        ########
        """.trimIndent().runningPart2() shouldBe "7"
    }
}
