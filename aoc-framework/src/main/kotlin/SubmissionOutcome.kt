package nl.jolanrensen.app

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Adventofcode.com's reply to a submitted answer, classified into the outcomes that matter.
 * [message] always carries the reply text itself.
 */
public sealed interface SubmissionOutcome {

    /** The answer was accepted. */
    public data class Correct(override val message: String) : SubmissionOutcome

    /** The answer was rejected. */
    public data class Incorrect(override val message: String) : SubmissionOutcome

    /** The answer was rejected only because a wrong answer was submitted recently; retry after [wait]. */
    public data class TooSoon(val wait: Duration, override val message: String) : SubmissionOutcome

    /** Anything else (already solved, wrong level, day locked, ...) — read [message]. */
    public data class Unexpected(override val message: String) : SubmissionOutcome

    /** The reply text from adventofcode.com. */
    public val message: String
}

/** Extracts and classifies the answer feedback from an adventofcode.com HTML page. */
internal fun parseSubmissionOutcome(html: String): SubmissionOutcome {
    val text = extractArticleText(html)
        ?: return SubmissionOutcome.Unexpected("unrecognized reply: ${html.stripTags().trim().take(300)}")

    return when {
        "That's the right answer" in text -> SubmissionOutcome.Correct(text)

        "That's not the right answer" in text -> SubmissionOutcome.Incorrect(text)

        "too recently" in text -> {
            val seconds = Regex("(\\d+) seconds?").find(text)?.groupValues?.get(1)?.toLongOrNull() ?: 60
            SubmissionOutcome.TooSoon(seconds.seconds, text)
        }

        else -> SubmissionOutcome.Unexpected(text)
    }
}

private fun extractArticleText(html: String): String? =
    Regex("<article[^>]*>([\\s\\S]*?)</article>")
        .find(html)
        ?.groupValues
        ?.get(1)
        ?.stripTags()
        ?.decodeEntities()
        ?.replace(Regex("\\n{3,}"), "\n\n")
        ?.trim()
        ?.takeIf { it.isNotEmpty() }

/** Removes all HTML tags from this string. */
internal fun String.stripTags(): String = replace(Regex("<[^>]*>"), "")

private fun String.decodeEntities(): String =
    this
        .replace("&quot;", "\"")
        .replace("&gt;", ">")
        .replace("&lt;", "<")
        .replace("&#39;", "'")
        .replace("&apos;", "'")
        .replace("&amp;", "&")
