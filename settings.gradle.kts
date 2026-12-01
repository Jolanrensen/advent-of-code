dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    // Use the Foojay Toolchains plugin to automatically download JDKs required by subprojects.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

includeBuild("./build-logic")
include(":aoc-framework")
include(":aoc-puzzles")

rootProject.name = "aoc"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
