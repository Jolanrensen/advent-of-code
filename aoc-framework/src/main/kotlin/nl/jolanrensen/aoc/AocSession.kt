package nl.jolanrensen.aoc

import java.nio.file.Files
import java.util.Properties

/** Resolves the session cookie that authenticates requests against adventofcode.com. */
internal object AocSession {

    /**
     * Looks for the session, in order, in:
     *
     * - the `AOC_SESSION` environment variable
     * - the `session` key in `local.properties` at the repository root
     *
     * The session value is the `session` cookie of a logged-in adventofcode.com browser session
     * (browser developer tools -> Cookies -> session).
     */
    fun resolve(): String {
        System.getenv("AOC_SESSION")
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        val propertiesFile = AocFiles.dataDir.resolve("local.properties")
        val properties = Properties()
        if (Files.exists(propertiesFile)) {
            Files.newInputStream(propertiesFile).use { properties.load(it) }
        }
        properties.getProperty("session")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { return it }

        throw AocException(
            """
            no Advent of Code session configured. While logged in on adventofcode.com, copy the
            value of the `session` cookie (browser developer tools -> Cookies -> session) and add
            it to ${propertiesFile.toAbsolutePath()}:

                session=<your session cookie>

            or set the AOC_SESSION environment variable instead.
            """.trimIndent(),
        )
    }
}
