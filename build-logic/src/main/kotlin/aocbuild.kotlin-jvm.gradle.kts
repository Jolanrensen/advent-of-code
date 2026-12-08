import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    alias(conventions.plugins.aocbuild.base)
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    // Use a specific Java version to make it easier to work in different environments.
    jvmToolchain(25)

    compilerOptions {
        freeCompilerArgs.add("-Xfull-value-classes")
        freeCompilerArgs.add("-Xexplicit-context-arguments")
    }
}

tasks.withType<Test>().configureEach {
    // Configure all test Gradle tasks to use JUnitPlatform.
    useJUnitPlatform()

    // Log information about all test results, not only the failed ones.
    testLogging {
        events(
            TestLogEvent.FAILED,
            TestLogEvent.PASSED,
            TestLogEvent.SKIPPED,
        )
    }
}
