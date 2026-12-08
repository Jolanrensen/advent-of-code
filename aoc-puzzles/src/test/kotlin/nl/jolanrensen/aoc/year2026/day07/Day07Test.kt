package nl.jolanrensen.aoc.year2026.day07

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Test

class Day07Test : AocTest(Day07) {

    @Test
    fun `part 1 example 1`() {
        // from the puzzle description. Note that the instructions appear in no
        // particular order (C refers to D before D is defined) and that the
        // "G is +0,-0 from H" line is an unrelated distractor:
        //
        // B is +17,-161 from A (10606,13707), so B is at 10623,13546
        // D is halfway between E (10379,13888) and B, so D is at 10501,13717
        // C is -91,+60 from D, so C is at 10410,13777
        // SHOVEL is halfway between F (9960,13817) and C, so SHOVEL is at 10185,13797
        """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
        """.trimIndent().runningPart1() shouldBe "10185,13797"
    }

    @Test
    fun `part 1 handcrafted - SHOVEL at absolute location`() {
        """
        SHOVEL is at 10,20
        """.trimIndent().runningPart1() shouldBe "10,20"
    }

    @Test
    fun `part 1 handcrafted - SHOVEL relative to another location`() {
        """
        A is at 100,200
        SHOVEL is +5,-7 from A
        """.trimIndent().runningPart1() shouldBe "105,193"
    }

    @Test
    fun `part 1 handcrafted - SHOVEL halfway between two locations`() {
        // X is at 123,456, Y is at 121,464, so SHOVEL is exactly halfway at 122,460
        """
        X is at 123,456
        Y is -2,+8 from X
        SHOVEL is between X and Y
        """.trimIndent().runningPart1() shouldBe "122,460"
    }

    @Test
    fun `part 2 example 1`() {
        // from the puzzle description. Note that the instructions appear in no
        // particular order (C refers to D before D is defined) and that the
        // "G is +0,-0 from H" line is an unrelated distractor:
        //
        // B is +17,-161 from A (10606,13707), so B is at 10623,13546
        // D is halfway between E (10379,13888) and B, so D is at 10501,13717
        // C is -91,+60 from D, so C is at 10410,13777
        // SHOVEL is halfway between F (9960,13817) and C, so SHOVEL is at 10185,13797
        """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
        """.trimIndent().runningPart2() shouldBe "10185,13797"
    }
}
