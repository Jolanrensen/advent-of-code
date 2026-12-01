plugins {
    with(conventions.plugins.aocbuild) {
        alias(kotlin.jvm)
        alias(ktlint)
    }
    alias(libs.plugins.kotlinPluginSerialization)
}

dependencies {
    implementation(libs.bundles.kotlinxEcosystem)
    testImplementation(kotlin("test"))
}

kotlin {
    explicitApi()
}
