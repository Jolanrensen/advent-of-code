package nl.jolanrensen.aoc

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

internal object AocHttp {

    /** adventofcode.com asks automated clients to identify themselves — consider pointing this at your own contact page. */
    private const val USER_AGENT = "aoc-framework/1.0 (https://github.com/Jolanrensen)"

    private const val HTTP_OK = 200

    private val client: HttpClient by lazy {
        HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(30))
            .build()
    }

    /** Fetches the raw puzzle input for the given year and day. */
    suspend fun fetchInput(year: Int, day: Int, session: String): String {
        val (status, body) = get("https://adventofcode.com/$year/day/$day/input", session)
        if (status != HTTP_OK) {
            throw AocException("fetching the puzzle input failed (HTTP $status): ${body.stripTags().trim().take(200)}")
        }
        return body
    }

    /** Opens the puzzle page for [year] and [day] in the default browser. */
    fun openInBrowser(year: Int, day: Int) {
        Desktop.getDesktop().browse(
            URI("https://adventofcode.com/$year/day/$day"),
        )
    }

    /** Posts the answer for [level] and classifies adventofcode.com's reply. */
    suspend fun submitAnswer(
        year: Int,
        day: Int,
        level: Int,
        answer: String,
        session: String,
    ): Result<SubmissionOutcome> {
        val form = "level=$level&answer=${URLEncoder.encode(answer, Charsets.UTF_8)}"
        val (status, body) = post("https://adventofcode.com/$year/day/$day/answer", form, session)
        if (status != HTTP_OK) {
            return Result.failure(
                AocException("submitting the answer failed (HTTP $status): ${body.stripTags().trim().take(200)}"),
            )
        }
        return Result.success(parseSubmissionOutcome(body))
    }

    private suspend fun get(url: String, session: String): Reply =
        request(
            HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Cookie", "session=$session")
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build(),
        )

    private suspend fun post(url: String, form: String, session: String): Reply =
        request(
            HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Cookie", "session=$session")
                .header("User-Agent", USER_AGENT)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build(),
        )

    private suspend fun request(request: HttpRequest): Reply =
        try {
            withContext(Dispatchers.IO) {
                val response = client.send(request, HttpResponse.BodyHandlers.ofString())
                Reply(response.statusCode(), response.body())
            }
        } catch (e: IOException) {
            throw AocException("the request to adventofcode.com failed: ${e.message}")
        }

    private data class Reply(val status: Int, val body: String)
}
