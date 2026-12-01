plugins {
    with(conventions.plugins.aocbuild) {
        alias(kotlin.jvm)
        alias(ktlint)
    }
    alias(libs.plugins.kotlin.dataframe)

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

dependencies {
    implementation(projects.aocFramework)
    implementation(libs.bundles.kotlinxEcosystem)
    testImplementation(kotlin("test"))
}

application {
    // Each day is run from its own `main`. From the command line, pick one with
    // -PmainClass=nl.jolanrensen.app.year<year>.day<DD>.Day01Kt — the 2025 demo runs by default.
    mainClass = providers.gradleProperty("mainClass")
        .orElse("nl.jolanrensen.app.year2025.day01.Day01Kt")
}

tasks.named<JavaExec>("run") {
    // Wire stdin so the interactive submit prompt works when running through Gradle too.
    standardInput = System.`in`
}
