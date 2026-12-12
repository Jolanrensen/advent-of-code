package nl.jolanrensen.aoc.year2026.day11

import io.kotest.matchers.shouldBe
import nl.jolanrensen.aoc.year2026.AocTest
import kotlin.test.Test

/**
 * Sprawling Warehouse: the input is a program for a single-register machine,
 * executed for item number 2026. The register is the accumulator (`acc`), and
 * the instructions run from top to bottom:
 * - `acc = acc + X` adds X to the accumulator.
 * - `acc = X - acc` stores X minus the accumulator.
 * Any instruction may end in a single condition, `if acc < Y` or
 * `if acc > Y`, a strict comparison against the current accumulator value; an
 * instruction whose condition does not hold does nothing. The accumulator
 * starts at the item number 2026 and its value after the last instruction is
 * the location ID.
 *
 * Part 2 tests are not included: part 2 is still locked at the time of
 * writing, so no part 2 examples exist yet.
 */
class Day11Test : AocTest(Day11) {

    private val example =
        """
        acc = acc + 48 if acc < 460
        acc = 1538 - acc
        acc = 2109 - acc if acc > 1055
        acc = acc + 513
        acc = acc + -8 if acc > 1554
        acc = 3937 - acc
        acc = 4773 - acc if acc > 2385
        acc = acc + 1 if acc > 2380
        acc = 4765 - acc if acc < 2382
        acc = acc + -1 if acc < 2384
        acc = 4769 - acc if acc < 2385
        acc = acc + -359
        """.trimIndent()

    @Test
    fun `part 1 example`() {
        // From the puzzle description, run for item number 2026:
        //   acc = acc + 48 if acc < 460:     2026 < 460 is false, no-op
        //   acc = 1538 - acc:                 1538 - 2026 = -488
        //   acc = 2109 - acc if acc > 1055:  -488 > 1055 is false, no-op
        //   acc = acc + 513:                  -488 + 513 = 25
        //   acc = acc + -8 if acc > 1554:    25 > 1554 is false, no-op
        //   acc = 3937 - acc:                 3937 - 25 = 3912
        //   acc = 4773 - acc if acc > 2385:  3912 > 2385, so 4773 - 3912 = 861
        //   acc = acc + 1 if acc > 2380:     861 > 2380 is false, no-op
        //   acc = 4765 - acc if acc < 2382:  861 < 2382, so 4765 - 861 = 3904
        //   acc = acc + -1 if acc < 2384:    3904 < 2384 is false, no-op
        //   acc = 4769 - acc if acc < 2385:  3904 < 2385 is false, no-op
        //   acc = acc + -359:                 3904 - 359 = 3545
        example.runningPart1() shouldBe "3545"
    }

    @Test
    fun `part 1 handcrafted - unmet condition leaves the accumulator at the item number`() {
        // 2026 > 3000 is false, so the only instruction does nothing and the
        // accumulator keeps its initial value of 2026.
        "acc = acc + 1 if acc > 3000".runningPart1() shouldBe "2026"
    }

    @Test
    fun `part 1 handcrafted - unconditional add`() {
        // 2026 + 100 = 2126.
        "acc = acc + 100".runningPart1() shouldBe "2126"
    }

    @Test
    fun `part 1 handcrafted - subtract can drive the accumulator negative`() {
        // 100 - 2026 = -1926.
        "acc = 100 - acc".runningPart1() shouldBe "-1926"
    }

    @Test
    fun `part 1 handcrafted - add a negative constant`() {
        // 2026 + -100 = 1926.
        "acc = acc + -100".runningPart1() shouldBe "1926"
    }

    @Test
    fun `part 1 handcrafted - subtract from a negative constant`() {
        // -100 - 2026 = -2126.
        "acc = -100 - acc".runningPart1() shouldBe "-2126"
    }

    @Test
    fun `part 1 handcrafted - condition acc less than Y holds`() {
        // 2026 < 3000, so the instruction runs: 2026 + 1 = 2027.
        "acc = acc + 1 if acc < 3000".runningPart1() shouldBe "2027"
    }

    @Test
    fun `part 1 handcrafted - condition acc less than Y is strict`() {
        // 2026 < 2026 is false: equality does not count as less than.
        "acc = acc + 1 if acc < 2026".runningPart1() shouldBe "2026"
    }

    @Test
    fun `part 1 handcrafted - condition acc greater than Y holds`() {
        // 2026 > 2000, so the instruction runs: 2026 + 1 = 2027.
        "acc = acc + 1 if acc > 2000".runningPart1() shouldBe "2027"
    }

    @Test
    fun `part 1 handcrafted - condition acc greater than Y is strict`() {
        // 2026 > 2026 is false: equality does not count as greater than.
        "acc = acc + 1 if acc > 2026".runningPart1() shouldBe "2026"
    }

    @Test
    fun `part 1 handcrafted - conditions compare the running accumulator`() {
        // The condition sees the 3026 produced by the first instruction, not
        // the initial 2026: 2026 + 1000 = 3026, then 3026 > 2500 holds and
        // 3026 + 1 = 3027.
        """
        acc = acc + 1000
        acc = acc + 1 if acc > 2500
        """.trimIndent().runningPart1() shouldBe "3027"
    }

    @Test
    fun `part 1 handcrafted - subtract reads the running accumulator`() {
        // 2026 + 74 = 2100, then 4000 - 2100 = 1900: the subtract uses the
        // updated accumulator, not the initial 2026 (which would give 1974).
        """
        acc = acc + 74 if acc < 2500
        acc = 4000 - acc
        """.trimIndent().runningPart1() shouldBe "1900"
    }

    @Test
    fun `part 1 handcrafted - chained subtract instructions`() {
        // 100 - 2026 = -1926, then 200 - -1926 = 2126.
        """
        acc = 100 - acc
        acc = 200 - acc
        """.trimIndent().runningPart1() shouldBe "2126"
    }

    @Test
    fun `part 1 handcrafted - unmet condition makes the subtract form a no-op too`() {
        // 2026 < 0 is false, so the subtract does nothing and the add sees
        // the untouched 2026: 2026 + 1 = 2027.
        """
        acc = 0 - acc if acc < 0
        acc = acc + 1
        """.trimIndent().runningPart1() shouldBe "2027"
    }

    @Test
    fun `part 1 handcrafted - conditions against a negative accumulator`() {
        // 0 - 2026 = -2026; -2026 < 0 holds, so -2026 + 1 = -2025; then
        // -2025 > 0 is false, so it does nothing.
        """
        acc = 0 - acc
        acc = acc + 1 if acc < 0
        acc = acc + 1 if acc > 0
        """.trimIndent().runningPart1() shouldBe "-2025"
    }

    @Test
    fun `part 1 handcrafted - trailing newline like the real puzzle input`() {
        // Puzzle inputs from adventofcode.com end with a newline, so parsing
        // must not mistake it for a thirteenth instruction.
        (example + "\n").runningPart1() shouldBe "3545"
    }

    @Test
    fun `part 2 example`() {
        // there are 40 location IDs that produce 2026:
        // 412, 415, 416, 421, 422, 423, 424, 429, 430, 433, 438, 441, 442, 447,
        // 448, 449, 450, 455, 456, 459, 460, 463, 464, 469, 470, 471, 472, 477,
        // 478, 481, 486, 489, 490, 495, 496, 497, 498, 503, 504, 507
        example.runningPart2() shouldBe "40"
    }
}
