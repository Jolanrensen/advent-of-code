plugins {
    with(conventions.plugins.aocbuild) {
        alias(kotlin.jvm)
        alias(ktlint)
        alias(kotest)
    }
    alias(libs.plugins.kotlinPluginSerialization)
}

dependencies {
    implementation(libs.bundles.kotlinxEcosystem)
    testImplementation(kotlin("test"))
    testImplementation(libs.kotest.assertions.core)
}

kotlin {
    explicitApi()
}
