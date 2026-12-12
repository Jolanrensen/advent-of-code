package nl.jolanrensen.aoc.year2026.day11

import java.util.NavigableSet
import java.util.TreeSet

/**
 * Set of [Long] optimized by saving and operating on ranges.
 */
class MutableLongSet(private var rangeSet: NavigableSet<LongRange> = TreeSet(compareBy { it.first })) :
    Iterable<LongRange> {

    companion object {
        fun from(ranges: Iterable<LongRange>): MutableLongSet =
            MutableLongSet(ranges.toCollection(TreeSet(compareBy { it.first })))

        fun from(vararg longRanges: LongRange) = from(longRanges.asIterable())

        fun from(vararg longs: Long) = from(longs.map { longRangeOf(it) })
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

    private fun findRangeOrNull(number: Long): LongRange? =
        rangeSet
            .lower(longRangeOf(number))
            ?.takeIf { number in it }

    operator fun contains(number: Long): Boolean = findRangeOrNull(number) != null

    fun add(range: LongRange) {
        if (rangeSet.isEmpty()) {
            rangeSet += range
            return
        }

        val overlapping = buildSet<LongRange> {
            rangeSet
                .lower(longRangeOf(range.first))
                ?.takeIf { it.last >= range.first - 1L }
                ?.let { this += it }
            this += rangeSet.subSet(
                longRangeOf(range.first),
                longRangeOf(range.last + 2),
            )
        }
        if (overlapping.isEmpty()) {
            rangeSet += range
            return
        }

        // all overlapping ranges will be merged with the current range into one big new range
        rangeSet -= overlapping
        val newRangeStart = minOf(range.first, overlapping.first().first)
        val newRangeEnd = maxOf(range.last, overlapping.last().last)
        rangeSet += newRangeStart..newRangeEnd
    }

    fun filter(condition: Condition): MutableLongSet {
        val value = condition.value
        when (condition.comparison) {
            Comparison.LESS_THAN_OR_EQUAL_TO -> filter(Condition(Comparison.LESS_THAN, value + 1))

            Comparison.GREATER_THAN_OR_EQUAL_TO -> filter(Condition(Comparison.GREATER_THAN, value - 1))

            Comparison.LESS_THAN -> {
                rangeSet = TreeSet(rangeSet.headSet(longRangeOf(value)))

                // the last range may contain value, cut it at below value
                val prevRange = rangeSet.lastOrNull()
                if (prevRange != null && value in prevRange) {
                    rangeSet -= prevRange
                    rangeSet += prevRange.first..<value
                }
            }

            Comparison.GREATER_THAN -> {
                // the last range below value may contain value, keep the part above value
                val prevRange = rangeSet
                    .lower(longRangeOf(value))
                    ?.takeIf { it.last > value }

                rangeSet = TreeSet(rangeSet.tailSet(longRangeOf(value)))

                // a range starting at value must lose its first element
                val nextRange = rangeSet.firstOrNull()
                if (nextRange != null && nextRange.first == value) {
                    rangeSet -= nextRange
                    if (nextRange.last > value) {
                        rangeSet += value + 1..nextRange.last
                    }
                }
                if (prevRange != null) {
                    rangeSet += value + 1..prevRange.last
                }
            }
        }
        return this
    }
}
