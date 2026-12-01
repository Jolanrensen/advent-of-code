# aoc

Kotlin solutions for [Advent of Code](https://adventofcode.com), built on a small framework that
fetches puzzle inputs, times both parts, and submits answers for you.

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

Each day has its own `main`; run it from IntelliJ IDEA with the gutter icon next to it, or from
the command line:

```bash
./gradlew :aoc-puzzles:run                                    # the 2025 day 1 demo
./gradlew :aoc-puzzles:run -PmainClass=nl.jolanrensen.app.year2025.day01.Day01Kt
```

`run()` fetches the input (cached under `inputs/` from then on), solves both parts, prints the
answers with timings, and — for parts whose answers were never accepted — asks whether to submit
each answer to adventofcode.com (`y` submits, anything else skips). If the puzzle hasn't
unlocked yet, it waits and prints a countdown until midnight US/Eastern, then fetches the input
the moment it is available.

## Adding a day

Create `aoc-puzzles/src/main/kotlin/year<YYYY>/day<DD>/Day01.kt` with package
`nl.jolanrensen.app.year<YYYY>.day<DD>`:

```kotlin
package nl.jolanrensen.app.year2026.day01

import nl.jolanrensen.app.Aoc

class Day01 : Aoc(year = 2026, day = 1) {
    override fun part1Solution(input: String): Any = TODO()
    override fun part2Solution(input: String): Any = TODO()
}

fun main() = Day01().run()
```

## The framework

`Aoc` and friends live in [aoc-framework](aoc-framework):

- `part1Solution(input)` / `part2Solution(input)` — implement these, plain and unit-testable
- `fetchInputData()` — the raw puzzle input, cached at `inputs/<year>/day<DD>.txt`, with an
  unlock countdown when the day isn't out yet
- `submitSolution(part, answer)` — submit the answer for a [Part] (`Part.ONE` or `Part.TWO`) and
  classify adventofcode.com's reply as a `SubmissionOutcome` (`Correct`, `Incorrect`, `TooSoon`,
  ...); rate-limited answers are retried automatically after the wait the site reports
- `awaitUnlocked()` — suspend until the puzzle unlocks
- `run()` — the entry point that ties it all together

Everything runs on coroutines: fetching and submitting suspend on `Dispatchers.IO`, and the
unlock wait is a `delay` loop rather than a busy loop.

## Verifying

`./gradlew test` runs the unit tests, including the 2025 day 1 demo against the example input
from the puzzle text.
