package nl.jolanrensen.aoc.year2026.day01

import nl.jolanrensen.aoc.Aoc
import org.jetbrains.kotlinx.dataframe.DataColumn
import org.jetbrains.kotlinx.dataframe.api.take
import org.jetbrains.kotlinx.dataframe.api.toColumn
import org.jetbrains.kotlinx.dataframe.api.valueCounts

object Day01 : Aoc<DataColumn<Int>>(year = 2026, day = 1) {
    const val TEST_INPUT = "57\n57\n55\n57\n76\n78\n57\n45\n43\n78\n43\n76\n43\n78\n57\n45\n57\n76\n43\n43\n76"

    override fun parseInputData(input: String): DataColumn<Int> =
        input.lines().mapNotNull { it.toIntOrNull() }.toColumn("id")

    override fun part1Solution(input: DataColumn<Int>) =
        mostCommonIds(input)
            .toList()
            .reduce { acc, i -> acc * i }
            .toString()

    override fun part2Solution(input: DataColumn<Int>) =
        leastCommonIds(input)
            .toList()
            .reduce { acc, i -> acc * i }
            .toString()

    fun mostCommonIds(input: DataColumn<Int>) =
        input
            .valueCounts().get { "id"<Int>() }
            .take(3)

    fun leastCommonIds(input: DataColumn<Int>) =
        input
            .valueCounts(ascending = true).get { "id"<Int>() }
            .take(3)

}

suspend fun main(): Unit =
    with(Day01) {
        // submitPart1Solution()
        // submitPart2Solution()
    }
