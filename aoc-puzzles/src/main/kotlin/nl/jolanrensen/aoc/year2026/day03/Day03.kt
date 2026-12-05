package nl.jolanrensen.aoc.year2026.day03

import nl.jolanrensen.aoc.Aoc

class TreeMap(private val map: Array<BooleanArray>) {
    val width = map.first().size
    val height = map.size

    val xIndices = 0..<width
    val yIndices = 0..<height

    val allIndices = xIndices
        .flatMap { x -> yIndices.map { y -> x to y } }

    fun getTopLeftTreeIndices(boxSize: Int) =
        (0..<width - boxSize)
            .flatMap { x -> (0..<height - boxSize).map { y -> x to y } }
            .filter { (x, y) -> get(x, y) }

    operator fun get(x: Int, y: Int) = map.getOrNull(y)?.getOrNull(x) == true

    operator fun get(treeIndex: Pair<Int, Int>) = get(treeIndex.first, treeIndex.second)

    override fun toString(): String =
        buildString {
            for (row in map) {
                for (cell in row) {
                    append(if (cell) '#' else '.')
                }
                appendLine()
            }
        }.trimEnd()
}

object Day03 : Aoc<TreeMap>(year = 2026, day = 3) {

    override fun parseInputData(input: String) =
        input.trim()
            .lines()
            .map { it.map { it == '#' }.toBooleanArray() }.toTypedArray()
            .let(::TreeMap)

    override fun part1Solution(input: TreeMap): String {
        val maxBoxSize = minOf(input.width, input.height)
        val boxSizes = 1..maxBoxSize

        var count = 0
        for (boxSize in boxSizes) {
            for ((treeX, treeY) in input.getTopLeftTreeIndices(boxSize)) {
                if (
                    input[treeX + boxSize, treeY] &&
                    input[treeX, treeY + boxSize] &&
                    input[treeX + boxSize, treeY + boxSize]
                ) {
                    count++
                }
            }
        }
        return count.toString()
    }

    override fun part2Solution(input: TreeMap): String {
        val maxBoxSize = minOf(input.width, input.height)
        val boxSizes = 1..maxBoxSize

        var count = 0
        for (boxSize in boxSizes) {
            for ((treeX, treeY) in input.allIndices) { // could be optimized
                for (rotation in 0..<boxSize) {
                    if (
                        input[treeX + rotation, treeY] &&
                        input[treeX + boxSize, treeY + rotation] &&
                        input[treeX + boxSize - rotation, treeY + boxSize] &&
                        input[treeX, treeY + boxSize - rotation]
                    ) {
                        count++
                    }
                }
            }
        }
        return count.toString()
    }
}

suspend fun main() {
    with(Day03) {
//        runPart1Solution()
//        submitPart1Solution()
//        runPart2Solution()
//        submitPart2Solution()
    }
}
