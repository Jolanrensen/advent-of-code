# aoc

Kotlin solutions for [Advent of Code](https://adventofcode.com), built on a small framework that
fetches puzzle inputs, times both parts, and submits answers for you.

## Branches

I keep `main` clean and spoiler-free: the 2026 day files here are stubs. The actual solutions for
2026 live in the [`solutions`](https://github.com/Jolanrensen/advent-of-code/tree/solutions)
branch.

## One-time setup

The framework needs the `session` cookie of a logged-in adventofcode.com browser session
(browser developer tools → Cookies → `session`). Put it in `local.properties` at the repository
root (gitignored):

```properties
session=<your session cookie>
```

or export it as the `AOC_SESSION` environment variable.

Puzzle inputs are cached under `inputs/`, and answers that adventofcode.com accepted are recorded
under `answers/` — both are per-user data and gitignored. On later runs the recorded answers are
shown next to the computed ones (`✓` when they match, `✗` when they don't), which makes
accidental regressions in a solution easy to spot.

## Running

Every day has its own `main()`, runnable from the IDE. Before a puzzle unlocks it waits out the
countdown and then opens the puzzle page in the browser:

```kotlin
suspend fun main(): Unit =
    with(Day02) {
        awaitUnlocked()
        openInBrowser()
    }
```

Once the solutions are written, call `runPart1Solution()` or `runPart2Solution()` from `main()`
for a timed dry run: each fetches the real puzzle input, solves that part, and prints the
answer with its timing. `submitPart1Solution()` and `submitPart2Solution()` run a part the same
way and then submit its answer to adventofcode.com in one go.

## Adding a day

Create `aoc-puzzles/src/main/kotlin/nl/jolanrensen/aoc/year<YYYY>/day<DD>/Day<DD>.kt` with
package `nl.jolanrensen.aoc.year<YYYY>.day<DD>`:

```kotlin
package nl.jolanrensen.aoc.year2026.day13

import nl.jolanrensen.aoc.Aoc

object Day13 : Aoc<Any>(year = 2026, day = 13) {

    override fun parseInputData(input: String): Any {
        TODO("Not yet implemented")
    }

    override fun part1Solution(input: Any): Any {
        TODO("Not yet implemented")
    }

    override fun part2Solution(input: Any): Any {
        TODO("Not yet implemented")
    }
}

suspend fun main(): Unit =
    with(Day13) {
        awaitUnlocked()
        openInBrowser()
    }
```

`Aoc<I>` parses the raw input once with `parseInputData` and hands the result to both parts. A
day that works on the raw input string as-is extends `AocStringInput` instead and omits
`parseInputData`.

## The framework

`Aoc` and friends live in [aoc-framework](aoc-framework):

- `parseInputData(input)` — turn the raw input into the type both parts work on
- `part1Solution(input)` / `part2Solution(input)` — implement these, plain and unit-testable
- `fetchRawInputData()` — the raw puzzle input, cached at `inputs/<year>/day<DD>.txt`, with an
  unlock countdown when the day isn't out yet
- `runPart1Solution()` / `runPart2Solution()` — a timed dry run: fetch the input, solve the
  part, print the answer with its timing next to the recorded answer, if any, and return it
- `submitPart1Solution()` / `submitPart2Solution()` / `submitSolution(part)` — solve a part for
  the real input and submit its answer in one go; a part whose answer is already recorded as
  accepted is not submitted again, rate-limited answers are retried automatically after the
  wait the site reports, and adventofcode.com's reply is classified as a `SubmissionOutcome`
  (`Correct`, `Incorrect`, `TooSoon`, ...)
- `awaitUnlocked()` / `openInBrowser()` — wait out the unlock countdown / open the puzzle page

Everything runs on coroutines: fetching and submitting suspend on `Dispatchers.IO`, and the
unlock wait is a `delay` loop rather than a busy loop.

## Verifying

`./gradlew test` runs the framework's unit tests: caching puzzle inputs and recorded answers on
disk, and classifying adventofcode.com's replies.
