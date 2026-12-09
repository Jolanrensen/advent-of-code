package nl.jolanrensen.aoc.year2026.day08

import nl.jolanrensen.aoc.Aoc

data class Instruction(val seed: String, val passwordStart: Int, val passwordLength: Int)

object Day08 : Aoc<Instruction>(year = 2026, day = 8) {
    override fun parseInputData(input: String): Instruction {
        val (seedString, passwordStartString, passwordLengthString) = input.trim().lines()
        return Instruction(
            seedString.substringAfter(": "),
            passwordStartString.substringAfter(": ").toInt(),
            passwordLengthString.substringAfter(": ").toInt(),
        )
    }

    fun passwordGenerator(seed: String): Sequence<String> {
        var step = 1
        var password = seed
        return sequence {
            yield(password)
            while (true) {
                val copy = password.subSequence(step - 1, step - 1 + step)
                password += copy.reversed()
                yield(password)
                step++
            }
        }
    }

    override fun part1Solution(input: Instruction): String = findPassword(input)

    private fun findPassword(input: Instruction): String {
        val generator = passwordGenerator(input.seed).iterator()

        while (true) {
            val next = generator.next()
            if (next.length > (input.passwordStart + input.passwordLength)) break
        }
        val finalSequence = generator.next()
        return finalSequence.substring(input.passwordStart - 1, input.passwordStart + input.passwordLength - 1)
    }

    override fun part2Solution(input: Instruction): String = findLongPassword(input)

    private fun findLongPassword(input: Instruction): String {
        val passwordStart = input.passwordStart.toLong() + 100000000000000L

        return buildString {
            for (i in passwordStart..<passwordStart + input.passwordLength) {
                append(getCharAt(i - 1, input.seed))
            }
        }
    }
}

/**
 * Sum of n + n-1 + n-2 ... 0
 */
fun triangularNumber(n: Long): Long = n * (n + 1) / 2

/**
 * Returns the step number where the char at index [i] is written.
 *
 * The result can be used to figure out where it came from, namely from s..<2s, (reversed)
 */
fun stepNumberOf(seedSize: Long, i: Long): Long {
    var step = 0L
    while (i - seedSize >= triangularNumber(step)) {
        step++
    }
    return step
}

fun getCharAt(i: Long, seed: String): Char {
    val seedLength = seed.length.toLong()
    var charIndex = i
    while (charIndex > seed.lastIndex) {
        // in which step was this char written?
        val step = stepNumberOf(seedLength, charIndex)
        val stepStartIndex = seedLength + triangularNumber(step - 1)
        val relativeCharIndex = charIndex - stepStartIndex
        val originalCharIndex = 2 * step - 1 - relativeCharIndex - 1
        charIndex = originalCharIndex
    }
    return seed[charIndex.toInt()]
}

suspend fun main(): Unit =
    with(Day08) {
//        awaitUnlocked()
//        openInBrowser()
        println(runPart1Solution())

        println(runPart2Solution())
    }
