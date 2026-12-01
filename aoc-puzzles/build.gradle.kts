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

tasks.named<JavaExec>("run") {
    // Wire stdin so the interactive submit prompt works when running through Gradle too.
    standardInput = System.`in`
}
