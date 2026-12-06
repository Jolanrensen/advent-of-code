package nl.jolanrensen.aoc

import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds

class SubmissionOutcomeTest {

    @Test
    fun `classifies a correct answer`() {
        val html =
            """
            <main>
            <article><p>That&#39;s the <em>right answer</em>! You might be the 42nd person to solve this puzzle.</p></article>
            </main>
            """.trimIndent()

        val outcome = parseSubmissionOutcome(html).shouldBeInstanceOf<SubmissionOutcome.Correct>()
        outcome.message shouldBe "That's the right answer! You might be the 42nd person to solve this puzzle."
    }

    @Test
    fun `classifies an incorrect answer`() {
        val html =
            """<article><p>That&#39;s not the right answer. If you&#39;re stuck, make sure you read the tips carefully.</p></article>"""

        parseSubmissionOutcome(html).shouldBeInstanceOf<SubmissionOutcome.Incorrect>()
    }

    @Test
    fun `classifies a rate limited answer and extracts the wait`() {
        val html =
            """<article><p>You gave an answer too recently; you need to wait another 42 seconds before answering again.</p></article>"""

        val tooSoon = parseSubmissionOutcome(html).shouldBeInstanceOf<SubmissionOutcome.TooSoon>()
        tooSoon.wait shouldBe 42.seconds
    }

    @Test
    fun `falls back to Unexpected for replies it does not recognize`() {
        val html = """<article><p>You have already completed this puzzle.</p></article>"""

        val outcome = parseSubmissionOutcome(html).shouldBeInstanceOf<SubmissionOutcome.Unexpected>()
        outcome.message shouldBe "You have already completed this puzzle."
    }
}
