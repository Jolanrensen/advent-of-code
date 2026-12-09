package nl.jolanrensen.aoc.year2026.day09

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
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

    @Test
    fun `part 2 example 1`() {
        // From the puzzle description. The part 1 deduction leaves off at:
        //
        // F-7#F7
        // L.....
        // F..JF.
        // L..7..
        // F.....
        // L-J#LJ
        //
        // With the requirement that all traces form a single connected
        // circuit, the board is fully repaired as:
        //
        // F-7#F7
        // L7|FJ|
        // FJLJFJ
        // L7F7L7
        // FJ|L7|
        // L-J#LJ
        //
        // taking 662985 microseconds to print.
        """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
        """.trimIndent().runningPart2() shouldBe "662985"
    }

    @Test
    fun `part 2 example 2`() {
        // The larger example board from part 1, fully repaired:
        //
        // F7F-7F7F-7
        // |||FJ||L7|
        // ||||FJL-J|
        // |LJLJF---J
        // L--7#L---7
        // F--JF-7F7|
        // |F7#L7||||
        // |||F7|LJLJ
        // |||||L---7
        // LJLJL----J
        //
        // taking 2663193 microseconds to print.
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
        """.trimIndent().runningPart2() shouldBe "2663193"
    }

    @Test
    fun `part 2 handcrafted - fully damaged 2x3 board`() {
        // In part 1 only the corners are forced here: the top middle tile can
        // be a 7 or a -, and the bottom middle tile can be a J or a -.
        //
        // However, the top middle tile being a 7 forces the bottom middle to
        // be a J (each accepting the others' connection from above/below),
        // which would leave the 7 and J in the right column with only each
        // other to connect to - a second, disconnected circuit.
        //
        // So the single connected circuit can only be the border loop:
        //
        // F-7    5 * 1 = 5
        // L-J    3 * 1001 = 3003
        //        7 * 2001 = 14007
        //        11 * 2 = 22
        //        3 * 1002 = 3006
        //        13 * 2002 = 26026
        //
        // total: 46069
        """
        ...
        ...
        """.trimIndent().runningPart2() shouldBe "46069"
    }
}
