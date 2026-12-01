package nl.jolanrensen.aoc

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AocFilesTest {

    @Test
    fun `caches inputs and answers under the data directory`(
        @TempDir tempDir: Path,
    ) = runBlocking {
        assertNull(AocFiles.readCachedInput(2025, 1, tempDir))
        assertEquals(emptyMap<Part, String>(), AocFiles.readAnswers(2025, 1, tempDir))

        AocFiles.writeCachedInput(2025, 1, "L68\n", tempDir)
        AocFiles.writeAnswers(2025, 1, mapOf(Part.ONE to "3"), tempDir)

        assertEquals("L68\n", AocFiles.readCachedInput(2025, 1, tempDir))
        assertEquals("L68\n", tempDir.resolve("inputs/2025/day01.txt").readText())
        assertEquals(mapOf(Part.ONE to "3"), AocFiles.readAnswers(2025, 1, tempDir))
    }
}
