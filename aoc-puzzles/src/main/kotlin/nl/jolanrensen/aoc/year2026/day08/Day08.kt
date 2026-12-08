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

    override fun part1Solution(input: Instruction): String {
        val generator = passwordGenerator(input.seed).iterator()

        while (true) {
            val next = generator.next()
            // println(next)
            if (next.length > (input.passwordStart + input.passwordLength)) break
        }
        val finalSequence = generator.next()
        return finalSequence.substring(input.passwordStart - 1, input.passwordStart + input.passwordLength - 1)
    }

    override fun part2Solution(input: Instruction): String {
        TODO("Not yet implemented")
    }
}

suspend fun main(): Unit =
    with(Day08) {
//        awaitUnlocked()
//        openInBrowser()
        println(runPart1Solution())
        submitPart1Solution()
    }
