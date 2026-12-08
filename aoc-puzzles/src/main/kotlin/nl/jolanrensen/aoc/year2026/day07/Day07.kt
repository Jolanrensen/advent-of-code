package nl.jolanrensen.aoc.year2026.day07

import kodvent.grid.Position
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentSetOf
import nl.jolanrensen.aoc.Aoc
import nl.jolanrensen.aoc.year2026.day07.Instruction.Companion.expanded
import kotlin.also
import kotlin.math.abs

sealed class Instruction(open val key: String) {

    context(instructions: Instructions, _: PersistentSet<Instruction>)
    protected abstract fun getOrNull(): Position?

    context(instructions: Instructions, previousInstructions: PersistentSet<Instruction>)
    operator fun invoke(): Position? =
        if (this in previousInstructions) {
            null
//        } else if (previousInstructions.size > 75) {
//            null
        } else {
            context(previousInstructions.adding(this)) {
                getOrNull()
            }
        }

    data class Exact(override val key: String, val coordinates: Position) : Instruction(key) {
        context(instructions: Instructions, _: PersistentSet<Instruction>)
        override fun getOrNull(): Position = coordinates
    }

    data class Relative(override val key: String, val offset: Position, val fromOtherKey: String) : Instruction(key) {
        context(instructions: Instructions, _: PersistentSet<Instruction>)
        override fun getOrNull() = instructions[fromOtherKey]?.plus(offset)
    }

    /** [firstKey] <-> [key] <-> [secondKey] */
    data class Between(override val key: String, val firstKey: String, val secondKey: String) : Instruction(key) {
        context(instructions: Instructions, _: PersistentSet<Instruction>)
        override fun getOrNull(): Position? {
            val (firstX, firstY) = instructions[firstKey] ?: return null
            val (secondX, secondY) = instructions[secondKey] ?: return null
            if ((firstX + secondX) % 2 != 0) return null
            if ((firstY + secondY) % 2 != 0) return null
            return Position((firstX + secondX) / 2, (firstY + secondY) / 2)
        }
    }

    /** [key] = [a] + ([a] - [b]) */
    data class Between2(override val key: String, val a: String, val b: String) : Instruction(key) {
        context(instructions: Instructions, _: PersistentSet<Instruction>)
        override fun getOrNull(): Position? {
            val aPos = instructions[a] ?: return null
            val bPos = instructions[b] ?: return null
            return aPos + (aPos - bPos)
        }
    }

    data class Custom(
        override val key: String,
        val func: context(Instructions, PersistentSet<Instruction>) () -> Position?,
    ) : Instruction(key) {
        context(instructions: Instructions, _: PersistentSet<Instruction>)
        override fun getOrNull(): Position? = func()
    }

    companion object {
        fun parse(text: String): Instruction {
            val key = text.substringBefore(' ')

            return when {
                "at" in text -> {
                    val (x, y) = text.substringAfter("at ").split(",").map { it.toInt() }
                    Exact(key = key, coordinates = Position(x, y))
                }

                "from" in text -> {
                    val split = text.split(' ')
                    val target = split.last()

                    val (xOffset, yOffset) = split[2].split(",").map { it.toInt() }
                    Relative(key = key, offset = Position(xOffset, yOffset), fromOtherKey = target)
                }

                "between" in text -> {
                    val split = text.split(' ')
                    val firstKey = split[3]
                    val secondKey = split.last()
                    Between(key = key, firstKey = firstKey, secondKey = secondKey)
                }

                else -> error("Unknown instruction: $text")
            }
        }

        fun Set<Instruction>.expanded(): Set<Instruction> {
            val expandedInstructions = this.toMutableSet()

            // add inverses and other forms of Relative and Between
            for (instruction in this) {
                when (instruction) {
                    is Relative -> {
                        // add the inverse too
                        expandedInstructions += Relative(
                            key = instruction.fromOtherKey,
                            offset = instruction.offset.times(-1),
                            fromOtherKey = instruction.key,
                        )
                    }

                    is Between -> {
                        // we know [firstKey] <-> [key] <-> [secondKey] (and thus [key] = ([firstKey] + [secondKey]) / 2)
                        // so also [secondKey] = [key] + ([key] - [firstKey])
                        val key = instruction.key
                        val firstKey = instruction.firstKey
                        val secondKey = instruction.secondKey

                        expandedInstructions += Between2(secondKey, key, firstKey)

                        // and [firstKey] = [key] - ([secondKey] - [key])
                        expandedInstructions += Between2(firstKey, key, secondKey)
                    }

                    else -> Unit
                }
            }

            // other ways to solve "in between"
            //     A is at 0,0
            //     B is +2,0 from C
            //     A is between B and C
            // can be solved like:
            //     A = x
            //     B = C + y
            //     A = (B + C) / 2
            //     C = x + 2y
            //
            //     B = x + 3y
            // additionally:
            //     A is at 0,0
            //     C is -2,0 from B
            //     A is between B and C
            // can be solved like:
            //     A = x
            //     C = B + y
            //     A = (C + B) / 2
            //     B = x + 2y
            //
            //     C = x + 3y

            for (instruction in expandedInstructions) {
                // A is between B and C
                if (instruction is Between) {
                    val a = instruction.key
                    val b = instruction.firstKey
                    val c = instruction.secondKey

                    // find A is at x
                    val xPos = expandedInstructions
                        .filterIsInstance<Exact>()
                        .find { it.key == a }
                        ?.coordinates
                        ?: continue

                    // find B is y from C
                    val yPos1 = expandedInstructions
                        .filterIsInstance<Relative>()
                        .find { it.key == b && it.fromOtherKey == c }
                        ?.offset
                    if (yPos1 != null) {
                        expandedInstructions += Exact(c, xPos + (yPos1 * 2))
                        expandedInstructions += Exact(b, xPos + (yPos1 * 3))
                    }

                    // find C is z from B
                    val yPos2 = expandedInstructions
                        .filterIsInstance<Relative>()
                        .find { it.key == c && it.fromOtherKey == b }
                        ?.offset
                    if (yPos2 != null) {
                        expandedInstructions += Exact(b, xPos + (yPos2 * 2))
                        expandedInstructions += Exact(c, xPos + (yPos2 * 3))
                    }
                }
            }

            return expandedInstructions
        }
    }
}

fun abs(position: Position) = Position(abs(position.x), abs(position.y))

operator fun Position.div(factor: Int): Position = Position(x / factor, y / factor)

class Instructions(val instructions: Map<String, List<Instruction>>) {

    val cache = mutableMapOf<String, Position>()

    context(previousInstructions: PersistentSet<Instruction>)
    operator fun get(key: String): Position? {
        if (key in cache) return cache[key]
        val new = instructions[key]
            ?.mapNotNull { it() }
            ?.distinct()
            ?.also {
                if (it.size > 1) error("Multiple positions for $key: $it")
            }
            ?.singleOrNull()

        if (new != null && key !in cache) {
            println("new key: $key")
            cache[key] = new
            println("Cache increased to ${cache.size}: $cache")
        }
        return new
    }
}

operator fun Instructions.get(key: String): Position? =
    context(persistentSetOf<Instruction>()) {
        get(key)
    }

object Day07 : Aoc<Instructions>(year = 2026, day = 7) {

    override fun parseInputData(input: String): Instructions =
        input.trim()
            .lines()
            .mapTo(mutableSetOf()) { Instruction.parse(it) }
            .expanded() // pt2
            .groupBy { it.key }
            .let { Instructions(it) }

    override fun part1Solution(input: Instructions): String {
        val (shovelX, shovelY) = input["SHOVEL"]!!
        return "$shovelX,$shovelY"
    }

    override fun part2Solution(input: Instructions): String {
//        // We need to find X but it is not a key
//        // We do know an instruction like "AAA is between BBB and X",
//        // so we just need to find this AAA and BBB and we're golden
//        // because we will know BBB <-> AAA <-> X
//        val instructionWithX = input.instructions.values
//            .flatten()
//            .filterIsInstance<Instruction.Between>() // this may be another instruction in your puzzle input
//            .single { it.firstKey == "X" || it.secondKey == "X" }
//        val otherKey = listOf(instructionWithX.firstKey, instructionWithX.secondKey).single { it != "X" }
//        val otherLocation = input[otherKey]!!
//        val keyLocation = input[instructionWithX.key]!!
//        val distance = otherLocation - keyLocation
//        val xLocation = keyLocation + distance
//
//        return "${xLocation.x},${xLocation.y}"

        val (shovelX, shovelY) = input["X"]!!
        return "$shovelX,$shovelY"
    }
}

suspend fun main(): Unit =
    with(Day07) {
//        awaitUnlocked()
//        openInBrowser()
//        println(runPart1Solution())
//        submitPart1Solution()

        println(runPart2Solution())
    }
