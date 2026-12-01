package nl.jolanrensen.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

/**
 * Access to the per-user Advent of Code data stored under the repository root: the cached puzzle
 * inputs and the answers that adventofcode.com has accepted so far.
 */
internal object AocFiles {
    private val json = Json { prettyPrint = true }

    private val answersSerializer = MapSerializer(Part.serializer(), String.serializer())

    /**
     * The repository root: the current working directory or its closest ancestor that contains
     * a Gradle settings file or a git directory. Keeps `inputs/` and `answers/` in one place
     * no matter which module a day is launched from.
     */
    val dataDir: Path by lazy { resolveDataDir() }

    fun inputPath(year: Int, day: Int): Path = inputPath(year, day, dataDir)

    fun answersPath(year: Int, day: Int): Path = answersPath(year, day, dataDir)

    suspend fun readCachedInput(year: Int, day: Int, dir: Path = dataDir): String? =
        withContext(Dispatchers.IO) {
            val path = inputPath(year, day, dir)
            if (path.exists()) path.readText() else null
        }

    suspend fun writeCachedInput(
        year: Int,
        day: Int,
        content: String,
        dir: Path = dataDir,
    ) {
        withContext(Dispatchers.IO) {
            inputPath(year, day, dir).createParentDirectories().writeText(content)
        }
    }

    /** The accepted answers recorded for this day so far, per part. */
    suspend fun readAnswers(year: Int, day: Int, dir: Path = dataDir): Map<Part, String> =
        withContext(Dispatchers.IO) {
            val path = answersPath(year, day, dir)
            if (!path.exists()) {
                emptyMap()
            } else {
                try {
                    json.decodeFromString(answersSerializer, path.readText())
                } catch (e: SerializationException) {
                    System.err.println("warning: could not read the recorded answers from $path: ${e.message}")
                    emptyMap()
                }
            }
        }

    suspend fun writeAnswers(
        year: Int,
        day: Int,
        answers: Map<Part, String>,
        dir: Path = dataDir,
    ) {
        withContext(Dispatchers.IO) {
            val path = answersPath(year, day, dir)
            val text = json.encodeToString(answersSerializer, answers)
            path.createParentDirectories().writeText(text)
        }
    }

    private fun inputPath(year: Int, day: Int, dir: Path): Path =
        dir.resolve("inputs").resolve("$year").resolve("day${dayNumber(day)}.txt")

    private fun answersPath(year: Int, day: Int, dir: Path): Path =
        dir.resolve("answers").resolve("$year").resolve("day${dayNumber(day)}.json")

    private fun dayNumber(day: Int) = day.toString().padStart(2, '0')

    private fun resolveDataDir(): Path {
        var dir: Path? = Path.of("").toAbsolutePath()
        while (dir != null) {
            if (Files.exists(dir.resolve(".git")) || Files.exists(dir.resolve("settings.gradle.kts"))) return dir
            dir = dir.parent
        }
        return Path.of("").toAbsolutePath()
    }
}
