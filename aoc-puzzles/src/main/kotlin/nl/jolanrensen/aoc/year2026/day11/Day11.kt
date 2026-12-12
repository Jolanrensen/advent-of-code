@file:OptIn(ExperimentalStdlibApi::class)

package nl.jolanrensen.aoc.year2026.day11

import nl.jolanrensen.aoc.Aoc
import nl.jolanrensen.aoc.year2026.day11.AccumulatorModification.MINUS
import nl.jolanrensen.aoc.year2026.day11.AccumulatorModification.PLUS
import nl.jolanrensen.aoc.year2026.day11.Comparison.GREATER_THAN
import nl.jolanrensen.aoc.year2026.day11.Comparison.GREATER_THAN_OR_EQUAL_TO
import nl.jolanrensen.aoc.year2026.day11.Comparison.LESS_THAN
import nl.jolanrensen.aoc.year2026.day11.Comparison.LESS_THAN_OR_EQUAL_TO
import java.util.SortedSet
import kotlin.ranges.rangeTo

enum class AccumulatorModification {
    // acc + value
    PLUS,

    // value - acc
    MINUS,
}

enum class Comparison {
    // acc < value
    LESS_THAN,

    // acc > value
    GREATER_THAN,

    LESS_THAN_OR_EQUAL_TO,

    GREATER_THAN_OR_EQUAL_TO,

    ;

    companion object {
        fun parse(string: String): Comparison =
            when (string) {
                "<" -> LESS_THAN
                ">" -> GREATER_THAN
                "<=" -> LESS_THAN_OR_EQUAL_TO
                ">=" -> GREATER_THAN_OR_EQUAL_TO
                else -> throw IllegalArgumentException("Invalid comparison: $string")
            }
    }

    override fun toString(): String =
        when (this) {
            LESS_THAN -> "<"
            GREATER_THAN -> ">"
            LESS_THAN_OR_EQUAL_TO -> "<="
            GREATER_THAN_OR_EQUAL_TO -> ">="
        }
}

/**
 * if acc [comparison] [value]
 */
value class Condition(val comparison: Comparison, val value: Long) {
    fun appliesTo(acc: Long): Boolean =
        when (comparison) {
            LESS_THAN -> acc < value
            GREATER_THAN -> acc > value
            LESS_THAN_OR_EQUAL_TO -> acc <= value
            GREATER_THAN_OR_EQUAL_TO -> acc >= value
        }

    fun inversed(): Condition =
        when (comparison) {
            LESS_THAN -> Condition(GREATER_THAN_OR_EQUAL_TO, value)
            GREATER_THAN -> Condition(LESS_THAN_OR_EQUAL_TO, value)
            LESS_THAN_OR_EQUAL_TO -> Condition(GREATER_THAN, value)
            GREATER_THAN_OR_EQUAL_TO -> Condition(LESS_THAN, value)
        }
}

/**
 * acc = (acc + [value]) or ([value] - acc) (if [condition])
 */
value class Instruction(val accModification: AccumulatorModification, val value: Long, val condition: Condition?) {
    companion object {
        fun parse(string: String): Instruction {
            val split = string.split(" ")

            val accModification: AccumulatorModification
            val value: Long
            if (split[3] == "+") {
                accModification = PLUS
                value = split[4].toLong()
            } else {
                accModification = MINUS
                value = split[2].toLong()
            }
            val hasCondition = split.size > 5
            val condition = ifOrNull(hasCondition) {
                Condition(
                    comparison = Comparison.parse(split[7]),
                    value = split[8].toLong(),
                )
            }
            return Instruction(accModification, value, condition)
        }
    }

    fun appliedTo(acc: Long): Long {
        if (condition?.appliesTo(acc) == false) {
            return acc
        }
        return when (accModification) {
            PLUS -> acc + value
            MINUS -> value - acc
        }
    }

    fun reverseAppliedTo(result: Long): Long =
        when (accModification) {
            PLUS -> result - value
            MINUS -> value - result
        }

    fun reverseAppliedTo(result: LongRange): LongRange =
        when (accModification) {
            PLUS -> result.first - value..result.last - value

            // value - acc is decreasing, so the range is reversed
            MINUS -> value - result.last..value - result.first
        }

    fun possibleInputs(results: MutableLongSet): MutableLongSet =
        if (condition == null) {
            results
                .map { reverseAppliedTo(it) } // the result remains split and sorted
                .let { MutableLongSet.from(it) }
        } else {
            // check when condition applies
            val newSet = results
                .map { reverseAppliedTo(it) }
                .let { MutableLongSet.from(it) }
                .filter(condition)

            // check when condition does not apply
            results.filter(condition.inversed())
                .forEach {
                    newSet.add(it)
                }
            newSet
        }

    override fun toString(): String =
        buildString {
            append("acc = ")
            when (accModification) {
                PLUS -> append("acc + $value")
                MINUS -> append("$value - acc")
            }
            if (condition != null) {
                append(" if acc ")
                append(condition.comparison.toString())
                append(" ")
                append(condition.value)
            }
        }
}

fun Long.applyInstruction(instruction: Instruction): Long = instruction.appliedTo(this)

object Day11 : Aoc<List<Instruction>>(year = 2026, day = 11) {
    override fun parseInputData(input: String): List<Instruction> = input.trim().lines().map { Instruction.parse(it) }

    override fun part1Solution(input: List<Instruction>): String {
        val number = 2026L

        return input.fold(number) { acc, instruction ->
            acc.applyInstruction(instruction)
        }.toString()
    }

    override fun part2Solution(input: List<Instruction>): String {
        val number = 2026L

        return input.reversed()
            .fold(
                initial = MutableLongSet.fromSorted(setOf(number)),
            ) { accs, instruction ->
                instruction.possibleInputs(accs)
            }
            .also {
                it
            }
            .size.toString()
    }
}

class MutableLongSet(
    private var rangeSet: SortedSet<LongRange> = mutableSetOf<LongRange>().toSortedSet(compareBy { it.first }),
) : Iterable<LongRange> {

    companion object {
        fun from(ranges: Iterable<LongRange>): MutableLongSet =
            MutableLongSet(ranges.toSortedSet(compareBy { it.first }))

        fun fromSorted(sortedNumbers: Iterable<Long>): MutableLongSet {
            var lastSeen = Long.MIN_VALUE

            val rangeSet = mutableSetOf<LongRange>().toSortedSet(compareBy { it.first })

            var currentRangeFirst: Long? = null
            var currentRangeLast: Long? = null
            for (number in sortedNumbers) {
                if (number < lastSeen) throw IllegalArgumentException("Numbers must be sorted")
                when {
                    currentRangeFirst == null -> {
                        currentRangeFirst = number
                        currentRangeLast = number
                    }

                    number - 1 == currentRangeLast!! -> {
                        currentRangeLast = number
                    }

                    else -> {
                        rangeSet += currentRangeFirst..currentRangeLast
                        currentRangeFirst = number
                        currentRangeLast = number
                    }
                }
                lastSeen = number
            }
            if (currentRangeFirst != null && currentRangeLast != null) {
                rangeSet += currentRangeFirst..currentRangeLast
            }

            return MutableLongSet(rangeSet)
        }
    }

    val size: Long
        get() = rangeSet.sumOf { it.last + 1 - it.first }

    fun longIterator(): Iterator<Long> =
        iterator {
            rangeSet.forEach {
                yieldAll(it)
            }
        }

    override fun iterator(): Iterator<LongRange> = rangeSet.iterator()

    fun longRangeOf(singleNumber: Long) = singleNumber..singleNumber

    private fun findRangeOrNull(number: Long): LongRange? =
        rangeSet
            .headSet(longRangeOf(number))
            .lastOrNull()
            ?.takeIf { number in it }
            ?: rangeSet
                .tailSet(longRangeOf(number))
                .firstOrNull()
                ?.takeIf { number in it }

    operator fun contains(number: Long): Boolean = findRangeOrNull(number) != null

    fun add(number: Long) {
        if (number in this) return

        val prevRange = rangeSet.headSet(number..number)
            .lastOrNull()
        if (prevRange != null && number == prevRange.last + 1L) {
            rangeSet -= prevRange
            rangeSet += prevRange.first..number
            return
        }

        val nextRange = rangeSet.tailSet(number..number)
            .firstOrNull()

        if (nextRange != null && number == nextRange.first - 1L) {
            rangeSet -= nextRange
            rangeSet += number..nextRange.last
            return
        }

        rangeSet.add(number..number)
    }

    fun add(range: LongRange) {
        if (rangeSet.isEmpty()) {
            rangeSet += range
            return
        }
        if (range.first == range.last) {
            return add(range.first)
        }

        // every range that overlaps or touches [range] merges with it into a single
        // contiguous range, because the ranges in [rangeSet] are disjoint
        val overlapping: List<LongRange> = rangeSet
            .filter { it.last >= range.first - 1L && it.first <= range.last + 1L }

        if (overlapping.isEmpty()) {
            rangeSet += range
            return
        }

        rangeSet -= overlapping
        val newRangeStart = minOf(
            range.first,
            overlapping.first().first,
        )
        val newRangeEnd = maxOf(
            range.last,
            overlapping.last().last,
        )
        rangeSet += newRangeStart..newRangeEnd
    }

    fun filter(condition: Condition): MutableLongSet {
        val value = condition.value
        when (condition.comparison) {
            LESS_THAN_OR_EQUAL_TO -> filter(Condition(LESS_THAN, value + 1))

            GREATER_THAN_OR_EQUAL_TO -> filter(Condition(GREATER_THAN, value - 1))

            LESS_THAN ->
                rangeSet = rangeSet
                    .mapNotNull { range ->
                        when {
                            range.last < value -> range

                            // entirely below
                            range.first < value -> range.first..value - 1

                            // straddles value
                            else -> null // entirely at or above value
                        }
                    }
                    .toSortedSet(compareBy { it.first })

            GREATER_THAN ->
                rangeSet = rangeSet
                    .mapNotNull { range ->
                        when {
                            range.first > value -> range

                            // entirely above
                            range.last > value -> value + 1..range.last

                            // straddles value
                            else -> null // entirely at or below value
                        }
                    }
                    .toSortedSet(compareBy { it.first })
        }
        return this
    }
}

suspend fun main(): Unit =
    with(Day11) {
//        awaitUnlocked()
//        openInBrowser()
//        println(
//            runPart1Solution(),
//        )
//        submitPart1Solution()
        println(runPart2Solution())
//        submitPart2Solution()
    }
