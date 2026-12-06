package nl.jolanrensen.aoc

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.test.Test

class AocFilesTest {

    @Test
    fun `caches inputs and answers under the data directory`(
        @TempDir tempDir: Path,
    ): Unit =
        runBlocking {
            AocFiles.readCachedInput(2025, 1, tempDir) shouldBe null
            AocFiles.readAnswers(2025, 1, tempDir) shouldBe emptyMap<Part, String>()

            AocFiles.writeCachedInput(2025, 1, "L68\n", tempDir)
            AocFiles.writeAnswers(2025, 1, mapOf(Part.ONE to "3"), tempDir)

            AocFiles.readCachedInput(2025, 1, tempDir) shouldBe "L68\n"
            tempDir.resolve("inputs/2025/day01.txt").readText() shouldBe "L68\n"
            AocFiles.readAnswers(2025, 1, tempDir) shouldBe mapOf(Part.ONE to "3")
        }
}
