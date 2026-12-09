package nl.jolanrensen.aoc.year2026.day08

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Ignore
import kotlin.test.Test

class Day08Test : AocTest(Day08) {

    @Test
    fun `part 1 example 1`() {
        // Seed: abcde, password start: 60, password length: 8
        // Step 1: abcde -> abcdea
        // Step 2: abcdea -> abcdeacb
        // Step 3: abcdeacb -> abcdeacbedc
        // Step 4: -> abcdeacbedccaed
        // Step 5: -> abcdeacbedccaedebcae
        // Step 6: -> abcdeacbedccaedebcaecdebca
        // Step 7: -> abcdeacbedccaedebcaecdebcaaccdebc
        // Step 8: -> abcdeacbedccaedebcaecdebcaaccdebcdeaccdeb
        // Steps 9-11 continue until the string is long enough, ending with:
        // abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc
        """
        Seed: abcde
        Password start: 60
        Password length: 8
        """.trimIndent().runningPart1() shouldBe "dceacbed"
    }

    @Test
    fun `part 1 example 2`() {
        // Seed: abcde, password start: 10, password length: 6
        // Step 4 ends at abcdeacbedccaed (14 letters), not long enough,
        // so step 5 extends to abcdeacbedccaedebcae (19 letters).
        // The 6 letters starting at position 10 are "dccaed".
        """
        Seed: abcde
        Password start: 10
        Password length: 6
        """.trimIndent().runningPart1() shouldBe "dccaed"
    }

    @Ignore // disable '+ 10e15.toLong()' to run
    @Test
    fun `part 2 example 1`() {
        // Seed: abcde, password start: 60, password length: 8
        // Step 1: abcde -> abcdea
        // Step 2: abcdea -> abcdeacb
        // Step 3: abcdeacb -> abcdeacbedc
        // Step 4: -> abcdeacbedccaed
        // Step 5: -> abcdeacbedccaedebcae
        // Step 6: -> abcdeacbedccaedebcaecdebca
        // Step 7: -> abcdeacbedccaedebcaecdebcaaccdebc
        // Step 8: -> abcdeacbedccaedebcaecdebcaaccdebcdeaccdeb
        // Steps 9-11 continue until the string is long enough, ending with:
        // abcdeacbedccaedebcaecdebcaaccdebcdeaccdebbedeaccdeacbedeaccdceacbedeacc
        """
        Seed: abcde
        Password start: 60
        Password length: 8
        """.trimIndent().runningPart2() shouldBe "dceacbed"
    }

    @Ignore // disable '+ 10e15.toLong()' to run
    @Test
    fun `part 2 example 2`() {
        // Seed: abcde, password start: 10, password length: 6
        // Step 4 ends at abcdeacbedccaed (14 letters), not long enough,
        // so step 5 extends to abcdeacbedccaedebcae (19 letters).
        // The 6 letters starting at position 10 are "dccaed".
        """
        Seed: abcde
        Password start: 10
        Password length: 6
        """.trimIndent().runningPart2() shouldBe "dccaed"
    }
}
