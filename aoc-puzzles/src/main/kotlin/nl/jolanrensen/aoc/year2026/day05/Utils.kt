package nl.jolanrensen.aoc.year2026.day05

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.toPersistentList
import kotlin.math.pow

typealias Digit = Byte
typealias Screen = PersistentList<Digit>

val emptyScreen = screenOf(0)

fun screenOf(vararg digits: Digit) = digits.toList().toPersistentList()

sealed interface Button {

    fun executeOn(input: Screen): Screen

    data class Append(val digit: Digit) : Button {
        override fun executeOn(input: Screen): Screen =
            when {
                input.singleOrNull() == 0.toByte() -> screenOf(digit)

                // pt2
                input.size == 4 -> input

                else -> input.adding(digit)
            }

        override fun toString(): String = "[$digit]"
    }

    data class Multiply(val factor: Digit) : Button {
        override fun executeOn(input: Screen): Screen =
            input.asNumber { it * factor }
                // pt2
                .let { if (it.size > 4) input else it }

        override fun toString(): String = "[*$factor]"
    }

    data class Divide(val factor: Digit) : Button {
        override fun executeOn(input: Screen): Screen = input.asNumber { it / factor }

        override fun toString(): String = "[/$factor]"
    }

    data class Replace(val source: Digit, val target: Digit) : Button {
        override fun executeOn(input: Screen): Screen =
            input.mutate {
                it.replaceAll { if (it == source) target else it }
            }

        override fun toString(): String = "[$source->$target]"
    }

    data object ToOctal : Button {
        override fun executeOn(input: Screen): Screen =
            input.toOctal()
                // pt2
                .let { if (it.size > 4) input else it }

        override fun toString(): String = "[oct]"
    }

    data object Backspace : Button {
        override fun executeOn(input: Screen): Screen =
            if (input.size == 1) {
                emptyScreen
            } else {
                input.removingAt(input.lastIndex)
            }

        override fun toString(): String = "[bksp]"
    }

    companion object {
        fun parse(text: String): Button {
            val trimmed = text.removeSurrounding("[", "]")
            return when {
                trimmed.startsWith('*') -> Multiply(trimmed.last().digitToInt().toByte())

                trimmed.startsWith('/') -> Divide(trimmed.last().digitToInt().toByte())

                trimmed == "oct" -> ToOctal

                trimmed == "bksp" -> Backspace

                "->" in trimmed ->
                    Replace(
                        trimmed.first().digitToInt().toByte(),
                        trimmed.last().digitToInt().toByte(),
                    )

                else -> Append(trimmed.single().digitToInt().toByte())
            }
        }
    }
}

fun Screen.toNumber(): Int =
    withIndex().sumOf { (index, value) ->
        (value * 10.0.pow(lastIndex - index)).toInt()
    }

fun Int.toScreen(): Screen = toString().map { it.digitToInt().toByte() }.toPersistentList()

fun Screen.asNumber(block: (screen: Int) -> Int): Screen = block(this.toNumber()).toScreen()

fun Screen.toOctal(): Screen =
    buildList {
        var quotient = toNumber()
        while (quotient > 0) {
            this += quotient.rem(8).toByte()
            quotient /= 8
        }
    }.reversed()
        .toPersistentList()
        .let { if (it.isEmpty()) emptyScreen else it }

fun Screen.press(button: Button): Screen = button.executeOn(this)
