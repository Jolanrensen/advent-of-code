package nl.jolanrensen.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import java.util.Locale
import kotlin.system.exitProcess
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.measureTimedValue

/** A framework failure with a message that is meant to be read as-is, such as a missing session or a failed request. */
public class AocException(message: String) : RuntimeException(message)

/** The two parts every Advent of Code puzzle has. [level] is the number adventofcode.com expects when submitting. */
@Serializable
public enum class Part(public val level: Int) {
    ONE(1),
    TWO(2),
}

/**
 * One Advent of Code puzzle.
 *
 * Implement both parts and give the day a `main` function:
 *
 * ```kotlin
 * class Day01 : Aoc(year = 2025, day = 1) {
 *     override fun part1Solution(input: String): Any = ...
 *     override fun part2Solution(input: String): Any = ...
 * }
 *
 * fun main() = Day01().run()
 * ```
 *
 * [run] fetches the puzzle input from adventofcode.com — cached under `inputs/` from then on —
 * solves both parts, prints the answers with timings, and offers to submit them. Fetching and
 * submitting need a session cookie: either the `session` key in `local.properties` at the
 * repository root, or the `AOC_SESSION` environment variable.
 */
public abstract class Aoc(
    /** The puzzle year, for example 2025. */
    public val year: Int,
    /** The puzzle day, 1 to 25. */
    public val day: Int,
) {
    init {
        require(year >= 2015) { "the first Advent of Code was in 2015, not $year" }
        require(day in 1..25) { "days run from 1 to 25, not $day" }
    }

    /** Solves [Part.ONE] of the puzzle for the raw [input]. */
    public abstract fun part1Solution(input: String): Any

    /** Solves [Part.TWO] of the puzzle for the raw [input]. */
    public abstract fun part2Solution(input: String): Any

    /**
     * The raw puzzle input: served from `inputs/<year>/day<DD>.txt` when cached, fetched from
     * adventofcode.com otherwise. If the puzzle has not unlocked yet, this first suspends with a
     * countdown — each puzzle unlocks at midnight US/Eastern.
     */
    public suspend fun fetchInputData(): String {
        inMemoryInput?.let { return it }
        AocFiles.readCachedInput(year, day)?.let {
            inMemoryInput = it
            return it
        }
        awaitUnlocked()
        val input = AocHttp.fetchInput(year, day, AocSession.resolve())
        AocFiles.writeCachedInput(year, day, input)
        println("fetched puzzle input from adventofcode.com (cached at ${AocFiles.inputPath(year, day)})")
        inMemoryInput = input
        return input
    }

    /**
     * Submits an answer for [Part.ONE] of this puzzle to adventofcode.com.
     *
     * If the submission is rejected only because of the per-puzzle rate limit, this suspends until
     * retrying is allowed and retries automatically.
     *
     * @param answer the answer to submit; it is converted to a string before being sent
     * @return the result of the submission, containing the classified adventofcode.com reply on
     * success or the failure that prevented submission
     */
    public suspend fun submitPart1Solution(answer: Any): Result<SubmissionOutcome> = submitSolution(Part.ONE, answer)

    /**
     * Submits an answer for [Part.TWO] of this puzzle to adventofcode.com.
     *
     * If the submission is rejected only because of the per-puzzle rate limit, this suspends until
     * retrying is allowed and retries automatically.
     *
     * @param answer the answer to submit; it is converted to a string before being sent
     * @return the result of the submission, containing the classified adventofcode.com reply on
     * success or the failure that prevented submission
     */
    public suspend fun submitPart2Solution(answer: Any): Result<SubmissionOutcome> = submitSolution(Part.TWO, answer)

    /**
     * Submits the answer for [part] to adventofcode.com. If the answer is rejected only because
     * of the per-puzzle rate limit, this waits and retries automatically.
     */
    public suspend fun submitSolution(part: Part, answer: Any): Result<SubmissionOutcome> {
        val session = AocSession.resolve()
        var attempts = 0
        while (true) {
            val result = AocHttp.submitAnswer(year, day, part.level, answer.toString(), session)
            val tooSoon = result.getOrNull() as? SubmissionOutcome.TooSoon ?: return result
            if (++attempts > MAX_SUBMIT_ATTEMPTS) return result
            println("adventofcode.com rate limited the answer — retrying in ${tooSoon.wait}")
            delay(tooSoon.wait)
        }
    }

    /**
     * Suspends until this puzzle unlocks. Advent of Code releases each day at midnight
     * US/Eastern (05:00 UTC in December), printing a live countdown while waiting.
     */
    public suspend fun awaitUnlocked() {
        val unlocksAt = Instant.parse("$year-12-${day.toString().padStart(2, '0')}T05:00:00Z")
        var countdownShown = false
        while (true) {
            val remaining = unlocksAt - Clock.System.now()
            if (remaining <= Duration.ZERO) break
            if (!countdownShown) {
                println("waiting for this puzzle to unlock (midnight US/Eastern)")
                countdownShown = true
            }
            print("\r  ${formatCountdown(remaining)} until the puzzle unlocks  ")
            System.out.flush()
            delay(minOf(remaining, 1.seconds))
        }
        if (countdownShown) println()
    }

    public fun openInBrowser() {
        AocHttp.openInBrowser(year, day)
    }

    /**
     * Entry point: fetches the input, solves both parts, prints the answers with timings, and —
     * for parts whose answers were never accepted by adventofcode.com — asks whether to submit
     * each answer. Answer `y` at the prompt to submit, anything else to skip.
     */
    public fun run() {
        runBlocking {
            try {
                execute()
            } catch (e: AocException) {
                System.err.println(e.message)
                exitProcess(1)
            }
        }
    }

    private var inMemoryInput: String? = null

    private suspend fun execute() {
        println("Advent of Code $year · day $day")
        val input = fetchInputData()
        println("input: ${input.length} characters")

        val knownAnswers = AocFiles.readAnswers(year, day)
        var failures = 0
        for (part in Part.entries) {
            val (answer, duration) = try {
                measureTimedValue { solve(part, input) }
            } catch (e: Throwable) {
                failures++
                System.err.println("part ${part.level} failed:")
                e.printStackTrace()
                continue
            }
            val answerText = answer.toString()
            val recorded = knownAnswers[part]
            val mark = when (recorded) {
                null -> ""
                answerText -> "  ✓ matches the recorded answer"
                else -> "  ✗ recorded answer was $recorded"
            }
            println("part ${part.level}: $answerText ($duration)$mark")
            if (recorded == null) offerSubmission(part, answer, knownAnswers)
        }
        if (failures > 0) exitProcess(1)
    }

    private fun solve(part: Part, input: String): Any =
        when (part) {
            Part.ONE -> part1Solution(input)
            Part.TWO -> part2Solution(input)
        }

    private suspend fun offerSubmission(part: Part, answer: Any, knownAnswers: Map<Part, String>) {
        print("submit part ${part.level} answer \"$answer\" to adventofcode.com? [y/N] ")
        val confirmed = readlnOrNull()?.trim()?.equals("y", ignoreCase = true) == true
        if (!confirmed) {
            println("skipped")
            return
        }
        val result = try {
            submitSolution(part, answer)
        } catch (e: AocException) {
            System.err.println("submitting part ${part.level} failed: ${e.message}")
            return
        }
        result.fold(
            onSuccess = { outcome ->
                println(outcome.message)
                if (outcome is SubmissionOutcome.Correct) {
                    AocFiles.writeAnswers(year, day, knownAnswers + (part to answer.toString()))
                    println("answer recorded in ${AocFiles.answersPath(year, day)}")
                }
            },
            onFailure = { e ->
                System.err.println("submitting part ${part.level} failed: ${e.message}")
            },
        )
    }

    private fun formatCountdown(remaining: Duration): String =
        remaining.toComponents { days, hours, minutes, seconds, _ ->
            String.format(Locale.ROOT, "%02d:%02d:%02d", days * 24 + hours, minutes, seconds)
        }

    private companion object {
        const val MAX_SUBMIT_ATTEMPTS = 3
    }
}
