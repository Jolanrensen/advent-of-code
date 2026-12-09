plugins {
    with(conventions.plugins.aocbuild) {
        alias(kotlin.jvm)
        alias(ktlint)
        alias(kotest)
    }
    alias(libs.plugins.kotlin.dataframe)

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

dependencies {
    implementation(projects.aocFramework)
    implementation(libs.bundles.kotlinxEcosystem)
    implementation(libs.dataframe)
    implementation(libs.kodvent)
    implementation(libs.multik)
    implementation(libs.ojalgo)
    testImplementation(kotlin("test"))
    testImplementation(libs.kotest.assertions.core)
}
