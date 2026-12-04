package nl.jolanrensen.aoc.year2026.day04

import nl.jolanrensen.aoc.Aoc
import kotlin.sequences.take

enum class Color(val char: Char) {
    RED('r'),
    ORANGE('o'),
    YELLOW('y'),
    GREEN('g'),
    BLUE('b'),
    VIOLET('v'),
    ;

    override fun toString(): String = char.toString()
}

class Barcode(colors: Sequence<Color?>, val size: Int) : Sequence<Color?> by colors {
    constructor(input: String) : this(
        input.map { char ->
            Color.entries.firstOrNull { it.char == char }
        }.asSequence(),
        input.length,
    )

    override fun toString(): String = this.joinToString("") { it?.char?.toString() ?: "?" }
}

infix fun Barcode.matches(other: Barcode): Boolean {
    if (this.size != other.size) return false

    val thisIterator = this.iterator()
    val otherIterator = other.iterator()

    while (thisIterator.hasNext() && otherIterator.hasNext()) {
        val color = thisIterator.next()
        val otherColor = otherIterator.next()
        when {
            // still matching
            color == null -> Unit

            // still matching
            otherColor == null -> Unit

            // still matching
            color == otherColor -> Unit

            // not matching
            else -> return false
        }
    }
    if (thisIterator.hasNext() || otherIterator.hasNext()) {
        return false
    }
    return true
}

infix fun List<Color?>.matches(other: List<Color?>): Boolean {
    val thisIterator = this.iterator()
    val otherIterator = other.iterator()

    while (thisIterator.hasNext() && otherIterator.hasNext()) {
        val color = thisIterator.next()
        val otherColor = otherIterator.next()
        when {
            // still matching
            color == null -> Unit

            // still matching
            otherColor == null -> Unit

            // still matching
            color == otherColor -> Unit

            // not matching
            else -> return false
        }
    }
    return true
}

object Day04 : Aoc<List<Barcode>>(year = 2026, day = 4) {

    override fun parseInputData(input: String): List<Barcode> = input.trim().lines().map(::Barcode)

    override fun part1Solution(input: List<Barcode>): String =
        input.sumOf {
//            smallestNumberOfInstructions(it)
            smallestNumberOfInstructionsSmarter(it)
        }.toString()

    context(scope: SequenceScope<Sequence<Color>>)
    private suspend fun generateAllColorPatterns(
        instructionSize: Int,
        prefixSize: Int = 0,
        prefix: Sequence<Color> = emptySequence(),
    ) {
        if (prefixSize == instructionSize) {
            scope.yield(prefix)
            return
        }
        for (color in Color.entries) {
            generateAllColorPatterns(
                instructionSize = instructionSize,
                prefixSize = prefixSize + 1,
                prefix = prefix + color,
            )
        }
    }

    private fun getAllColorPatterns(instructionSize: Int) = sequence { generateAllColorPatterns(instructionSize) }

    fun smallestNumberOfInstructions(barcode: Barcode): Int {
        // brute force approach, made somewhat efficient with sequences, but that probably won't work for part 2 XD
        for (instructionSize in 1..barcode.size) {
            val patternGenerator = getAllColorPatterns(instructionSize)

            for (pattern in patternGenerator) {
                val generated = Barcode(
                    sequence { while (true) yieldAll(pattern) }
                        .take(barcode.size),
                    barcode.size,
                )
                if (generated matches barcode) return instructionSize
            }
        }
        error("No solution found")
    }

    override fun part2Solution(input: List<Barcode>): String {
        val actualInput = Barcode(input.asSequence().flatten().toList().asSequence(), input.sumOf { it.size })

//        return smallestNumberOfInstructionsSmarter(actualInput).toString()
        return smallestNumberOfInstructionsEvenSmartest(actualInput).toString()
    }

    // hmm, this works faster, but still not fast enough for part 2. It takes 3 minutes for part 2 example 1
    context(scope: SequenceScope<Sequence<Color>>)
    private suspend fun generateSmarterColorPatterns(
        instructionSize: Int,
        goal: List<Color?>,
        prefixSize: Int = 0,
        prefix: Sequence<Color> = emptySequence(),
    ) {
        if (prefixSize == instructionSize) {
            scope.yield(prefix)
            return
        }
        if (goal[prefixSize] != null) {
            generateSmarterColorPatterns(
                goal = goal,
                instructionSize = instructionSize,
                prefixSize = prefixSize + 1,
                prefix = prefix + goal[prefixSize]!!,
            )
        } else {
            for (color in Color.entries) {
                generateSmarterColorPatterns(
                    goal = goal,
                    instructionSize = instructionSize,
                    prefixSize = prefixSize + 1,
                    prefix = prefix + color,
                )
            }
        }
    }

    private fun getSmarterColorPatterns(instructionSize: Int, goal: List<Color?>) =
        sequence { generateSmarterColorPatterns(instructionSize, goal) }

    fun smallestNumberOfInstructionsSmarter(barcode: Barcode): Int {
        val goal = barcode.toList()
        for (instructionSize in 1..barcode.size) {
            println("instructionSize $instructionSize")
            val patternGenerator = getSmarterColorPatterns(instructionSize, goal)

            for (pattern in patternGenerator) {
                val generated = Barcode(
                    sequence { while (true) yieldAll(pattern) }
                        .take(barcode.size),
                    barcode.size,
                )
                if (generated matches barcode) return instructionSize
            }
        }

        error("No solution found")
    }

    fun smallestNumberOfInstructionsEvenSmartest(barcode: Barcode): Int {
        val goal = barcode.toList()
        instructionSize@ for (instructionSize in 1..barcode.size) {
            val windows = goal.windowed(instructionSize, instructionSize, partialWindows = true)

            // find a "template" window from as many non-null colors as possible
            // this will be used as a "stamp" on the other windows. If a single one doesn't succeed,
            // we cannot find a solution for this instruction size
            val template = List(instructionSize) { i ->
                windows.firstOrNull { it.getOrNull(i) != null }?.getOrNull(i)
            }

            for (window in windows) {
                if (!(window matches template)) continue@instructionSize
            }
            return instructionSize
        }

        error("No solution found")
    }
}

suspend fun main(): Unit =
    with(Day04) {
//        awaitUnlocked()
//        openInBrowser()
        println(runPart1Solution())
        println(runPart2Solution())
    }
