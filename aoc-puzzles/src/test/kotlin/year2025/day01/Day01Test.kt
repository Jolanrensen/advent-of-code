package nl.jolanrensen.app.year2025.day01

import kotlin.test.Test
import kotlin.test.assertEquals

class Day01Test {

    /** The example from the puzzle text. */
    private val example =
        """
        L68
        L30
        R48
        L5
        R60
        L55
        L1
        L99
        R14
        L82
        """.trimIndent()

    @Test
    fun `part 1 counts the rotations that end pointing at zero`() {
        assertEquals(3, Day01().part1Solution(example))
    }

    @Test
    fun `part 2 counts every click that points the dial at zero`() {
        assertEquals(6, Day01().part2Solution(example))
    }

    @Test
    fun `part 2 counts every wrap of a long rotation`() {
        // From the puzzle text: from 50, a single rotation like R1000 points at 0 ten times.
        assertEquals(10, Day01().part2Solution("R1000"))
    }
}
