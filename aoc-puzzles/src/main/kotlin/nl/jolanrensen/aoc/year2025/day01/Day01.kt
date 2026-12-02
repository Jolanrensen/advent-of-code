package nl.jolanrensen.aoc.year2025.day01

import nl.jolanrensen.aoc.AocStringInput

/**
 * **NOTE**: This is AI generated, to test the framework, that's all.
 * Last year's AoC I did in Kotlin Notebook.
 *
 *
 *
 * [Day 1: Secret Entrance](https://adventofcode.com/2025/day/1).
 *
 * A safe has a circular dial with the numbers 0 to 99 and starts out pointing at 50. Each input
 * line is a rotation: an `L` or `R` for the direction, followed by the number of clicks to turn,
 * with the dial wrapping around at both ends.
 */
object Day01 : AocStringInput(year = 2025, day = 1) {

    /**
     * The safe turns out to be a decoy: the password is the number of rotations that leave the
     * dial pointing at 0.
     */
    override fun part1Solution(input: String): String = countRotationsEndingAtZero(input).toString()

    /**
     * Now every single click counts, also in the middle of a rotation — and rotations can wrap
     * around the dial many times, so `R1000` from 50 points at 0 ten times.
     */
    override fun part2Solution(input: String): String = countClicksPointingAtZero(input).toString()
}

private const val DIAL_SIZE = 100
private const val START = 50

private data class Rotation(val direction: Direction, val distance: Int)

private enum class Direction(val step: Int) {
    LEFT(-1),
    RIGHT(1),
}

private fun parseRotations(input: String): List<Rotation> =
    input.lineSequence()
        .filter { it.isNotBlank() }
        .map { line ->
            val direction = when (line.first()) {
                'L' -> Direction.LEFT
                'R' -> Direction.RIGHT
                else -> throw IllegalArgumentException("unexpected rotation: `$line`")
            }
            Rotation(direction, line.drop(1).trim().toInt())
        }
        .toList()

private fun countRotationsEndingAtZero(input: String): Int {
    var dial = START
    var password = 0
    for ((direction, distance) in parseRotations(input)) {
        dial = (dial + direction.step * distance).mod(DIAL_SIZE)
        if (dial == 0) password++
    }
    return password
}

private fun countClicksPointingAtZero(input: String): Int {
    var position = START
    var password = 0
    for ((direction, distance) in parseRotations(input)) {
        val end = position + direction.step * distance
        // Every click moves the dial one number towards `end`, and the dial points at 0 exactly
        // when the number it reaches is a multiple of 100. Counting the multiples crossed is
        // equivalent to simulating click by click, and stays cheap however often a rotation
        // wraps: a right turn crosses the multiples in (position, end], a left turn those in
        // [end, position).
        password += when (direction) {
            Direction.RIGHT -> end.floorDiv(DIAL_SIZE) - position.floorDiv(DIAL_SIZE)
            Direction.LEFT -> (position - 1).floorDiv(DIAL_SIZE) - (end - 1).floorDiv(DIAL_SIZE)
        }
        position = end
    }
    return password
}

suspend fun main(): Unit =
    with(Day01) {
        // submitPart1Solution()
        // submitPart2Solution()
    }
