package nl.jolanrensen.aoc.year2026.day09

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Ignore
import kotlin.test.Test

class Day09Test : AocTest(Day09) {

    @Test
    fun `part 1 example 1`() {
        // From the puzzle description. Deduced board:
        //
        // F-7#F7
        // L.....
        // F..JF.
        // L..7..
        // F.....
        // L-J#LJ
        //
        // Counting the undamaged traces and the traces that can be deduced
        // (obstructions and undeducible damaged traces add nothing), the total
        // print time is 290521 microseconds.
        """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
        """.trimIndent().runningPart1() shouldBe "290521"
    }

    @Test
    fun `part 1 example 2`() {
        // Tiny mainboard with no damaged traces, only costing is needed:
        //
        // F-7
        // |#|
        // L-J
        //
        // e.g. the J in the bottom-right corner: 13 * (1 + 2 + 2000) = 26262.
        """
        F-7
        |#|
        L-J
        """.trimIndent().runningPart1() shouldBe "50104"
    }

    @Test
    fun `part 1 example 3`() {
        // Larger mainboard with many damaged traces:
        //
        // ..........
        // .|.F..|...
        // ..|....-..
        // ...L.F-..J
        // L...#...-.
        // .....-...|
        // ..7#L..|..
        // |.........
        // ..||..-.-.
        // ..........
        //
        // After deducing the shapes of as many traces as possible:
        //
        // F7F-.....7
        // |||F..|L..
        // ..||FJL-..
        // ...LJF-..J
        // L..7#L..-7
        // F..JF-.F7|
        // |F7#L..|||
        // |||F...JLJ
        // ||||..---7
        // LJLJL----J
        """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
        """.trimIndent().runningPart1() shouldBe "1853455"
    }

    @Test
    fun `part 1 handcrafted - fully damaged 2x2 board`() {
        // Every tile is a damaged trace and every tile is on a corner, so each
        // one has exactly one possible shape:
        //
        // F7    5 * 1 = 5
        // LJ    7 * 1001 = 7007
        //       11 * 2 = 22
        //       13 * 1002 = 13026
        //
        // total: 20060
        """
        ..
        ..
        """.trimIndent().runningPart1() shouldBe "20060"
    }

    @Test
    fun `part 1 handcrafted - fully damaged 3x3 board around an obstruction`() {
        // The obstruction forces every trace shape: e.g. the top edge tile has
        // no tile above it and an obstruction below it, so it can only be a -:
        //
        // F-7
        // |#|
        // L-J
        //
        // The result is the same board as example 2, so the total is 50104.
        """
        ...
        .#.
        ...
        """.trimIndent().runningPart1() shouldBe "50104"
    }

    @Test
    fun `part 1 handcrafted - undeducible traces add nothing`() {
        // The corners are forced (F, 7, L, J), but each of the four middle
        // tiles has multiple possible shapes, e.g. the top-left middle tile
        // connects to the F to its left but could then go right or down.
        //
        // F..7   5 * 1 = 5
        // ....   7 * 3001 = 21007
        // L..J   11 * 2 = 22
        //        13 * 3002 = 39026
        //
        // total: 60060
        """
        ....
        ....
        """.trimIndent().runningPart1() shouldBe "60060"
    }

    @Ignore // part 2 not unlocked yet - fill in the example input and answer once known
    @Test
    fun `part 2 example 1`() {
        // TODO: replace with the part 2 example from the puzzle description
        """
        """.trimIndent().runningPart2() shouldBe "TODO"
    }
}
