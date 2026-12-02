package nl.jolanrensen.aoc

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import java.util.Locale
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
 * Implement both parts, the input parser, and give the day a `main` function:
 *
 * ```kotlin
 * object Day01 : AocStringInput(year = 2025, day = 1) {
 *     override fun part1Solution(input: String) = ...
 *     override fun part2Solution(input: String) = ...
 * }
 *
 * suspend fun main(): Unit = with(Day01) {
 *     runPart1Solution()
 *     submitPart1Solution()
 * }
 * ```
 *
 * [runPart1Solution] and [runPart2Solution] each fetch the puzzle input from adventofcode.com —
 * cached under `inputs/` from then on — solve their part, and print the answer with its
 * timing: a timed dry run that submits nothing. [submitPart1Solution] and [submitPart2Solution]
 * run a part the same way and then submit its answer to adventofcode.com in one go. Fetching
 * and submitting need a session cookie: either the `session` key in `local.properties` at the
 * repository root, or the `AOC_SESSION` environment variable.
 */
public abstract class Aoc<I>(
    /** The puzzle year, for example 2025. */
    public val year: Int,
    /** The puzzle day, 1 to 25. */
    public val day: Int,
) {
    init {
        require(year >= 2015) { "the first Advent of Code was in 2015, not $year" }
        require(day in 1..25) { "days run from 1 to 25, not $day" }
    }

    /** Parses the raw input data into the input type [I]. */
    public abstract fun parseInputData(input: String): I

    /** Solves [Part.ONE] of the puzzle for the [parsed][parseInputData] [input]. */
    public abstract fun part1Solution(input: I): String

    /** Solves [Part.TWO] of the puzzle for the [parsed][parseInputData] [input]. */
    public abstract fun part2Solution(input: I): String

    /**
     * The raw puzzle input: served from `inputs/<year>/day<DD>.txt` when cached, fetched from
     * adventofcode.com otherwise. If the puzzle has not unlocked yet, this first suspends with a
     * countdown — each puzzle unlocks at midnight US/Eastern.
     */
    public suspend fun fetchRawInputData(): String {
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
     * Fetches the raw puzzle input and parses it into the input type [I].
     *
     * @return the parsed puzzle input
     */
    public suspend fun fetchInputData(): I = parseInputData(fetchRawInputData())

    /**
     * Runs [Part.ONE] of this puzzle for the real puzzle input as a timed dry run: fetches the
     * input, solves the part, and prints the answer with its timing — without submitting
     * anything.
     *
     * @return the computed answer
     */
    public suspend fun runPart1Solution(): String = runSolution(Part.ONE)

    /**
     * Runs [Part.TWO] of this puzzle for the real puzzle input as a timed dry run: fetches the
     * input, solves the part, and prints the answer with its timing — without submitting
     * anything.
     *
     * @return the computed answer
     */
    public suspend fun runPart2Solution(): String = runSolution(Part.TWO)

    /**
     * Runs [part] of this puzzle for the real puzzle input as a timed dry run: fetches the
     * input, solves the part, and prints the answer with its timing next to the recorded
     * answer, if any — without submitting anything. An exception thrown by the solution
     * propagates to the caller.
     *
     * @return the computed answer
     */
    public suspend fun runSolution(part: Part): String {
        val parsedInput = fetchInputData()

        val knownAnswers = AocFiles.readAnswers(year, day)
        val (value, duration) = solveTimed(part, parsedInput)
        val mark = when (val recorded = knownAnswers[part]) {
            null -> ""
            value -> "  ✓ matches the recorded answer"
            else -> "  ✗ recorded answer was $recorded"
        }
        println("part ${part.level}: $value ($duration)$mark")
        return value
    }

    /**
     * Solves [Part.ONE] of this puzzle for the real puzzle input and submits the answer to
     * adventofcode.com in one go.
     *
     * If the submission is rejected only because of the per-puzzle rate limit, this suspends until
     * retrying is allowed and retries automatically.
     *
     * @return the result of the submission, containing the classified adventofcode.com reply on
     * success or the failure that prevented submission
     */
    public suspend fun submitPart1Solution(): Result<SubmissionOutcome> = submitSolution(Part.ONE)

    /**
     * Solves [Part.TWO] of this puzzle for the real puzzle input and submits the answer to
     * adventofcode.com in one go.
     *
     * If the submission is rejected only because of the per-puzzle rate limit, this suspends until
     * retrying is allowed and retries automatically.
     *
     * @return the result of the submission, containing the classified adventofcode.com reply on
     * success or the failure that prevented submission
     */
    public suspend fun submitPart2Solution(): Result<SubmissionOutcome> = submitSolution(Part.TWO)

    /**
     * Runs [part] of this puzzle for the real puzzle input via [runSolution] and submits the
     * computed answer to adventofcode.com in one go.
     *
     * A part whose answer is already recorded as accepted is not submitted again: a matching
     * answer is reported as [SubmissionOutcome.Correct], a differing one as
     * [SubmissionOutcome.Incorrect]. If the submission is rejected only because of the per-puzzle
     * rate limit, this waits and retries automatically, and answers that adventofcode.com
     * accepts are recorded.
     *
     * @return the result of the submission, containing the classified adventofcode.com reply on
     * success or the failure that prevented submission
     */
    public suspend fun submitSolution(part: Part): Result<SubmissionOutcome> {
        val value = try {
            runSolution(part)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            System.err.println("part ${part.level} failed:")
            e.printStackTrace()
            return Result.failure(e)
        }
        val recorded = AocFiles.readAnswers(year, day)[part]
        if (recorded != null) {
            return Result.success(
                if (recorded == value) {
                    SubmissionOutcome.Correct("part ${part.level} was already solved — nothing was submitted")
                } else {
                    SubmissionOutcome.Incorrect("part ${part.level} was already solved with \"$recorded\"")
                },
            )
        }
        return submitAnswer(part, value)
    }

    /**
     * Suspends until this puzzle unlocks. Advent of Code releases each day at midnight
     * US/Eastern (05:00 UTC in December), printing a live countdown while waiting.
     */
    public suspend fun awaitUnlocked() {
        val unlocksAt = Instant.parse(
            "$year-12-${day.toString().padStart(2, '0')}T05:00:00Z",
        )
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

    /** Opens this puzzle's page on adventofcode.com in the default browser. */
    public fun openInBrowser() {
        AocHttp.openInBrowser(year, day)
    }

    private var inMemoryInput: String? = null

    private fun solve(part: Part, input: I) =
        when (part) {
            Part.ONE -> part1Solution(input)
            Part.TWO -> part2Solution(input)
        }

    private fun solveTimed(part: Part, input: I) =
        measureTimedValue {
            solve(part, input)
        }

    private suspend fun submitAnswer(part: Part, answer: Any): Result<SubmissionOutcome> {
        try {
            val session = AocSession.resolve()
            var attempts = 0
            while (true) {
                val result = AocHttp.submitAnswer(year, day, part.level, answer.toString(), session)
                val tooSoon = result.getOrNull() as? SubmissionOutcome.TooSoon
                    ?: return reportSubmission(part, answer, result)
                if (++attempts > MAX_SUBMIT_ATTEMPTS) return reportSubmission(part, answer, result)
                println("adventofcode.com rate limited the answer — retrying in ${tooSoon.wait}")
                delay(tooSoon.wait)
            }
        } catch (e: AocException) {
            System.err.println("submitting part ${part.level} failed: ${e.message}")
            return Result.failure(e)
        }
    }

    private suspend fun reportSubmission(
        part: Part,
        answer: Any,
        result: Result<SubmissionOutcome>,
    ): Result<SubmissionOutcome> {
        result.fold(
            onSuccess = { outcome ->
                println(outcome.message)
                if (outcome is SubmissionOutcome.Correct) {
                    // Read the recorded answers fresh, so submitting both parts in one run records both.
                    val answers = AocFiles.readAnswers(year, day)
                    AocFiles.writeAnswers(year, day, answers + (part to answer.toString()))
                    println("answer recorded in ${AocFiles.answersPath(year, day)}")
                }
            },
            onFailure = { e ->
                System.err.println("submitting part ${part.level} failed: ${e.message}")
            },
        )
        return result
    }

    private fun formatCountdown(remaining: Duration): String =
        remaining.toComponents { days, hours, minutes, seconds, _ ->
            String.format(Locale.ROOT, "%02d:%02d:%02d", days * 24 + hours, minutes, seconds)
        }

    private companion object {
        const val MAX_SUBMIT_ATTEMPTS = 3
    }
}

/** An [Aoc] puzzle that works on the raw input string directly, without a parsing step. */
public abstract class AocStringInput(
    /** The puzzle year, for example 2025. */
    year: Int,
    /** The puzzle day, 1 to 25. */
    day: Int,
) : Aoc<String>(year, day) {
    override fun parseInputData(input: String): String = input
}
