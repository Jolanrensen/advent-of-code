@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertCompilationFilter

plugins {
    alias(conventions.plugins.aocbuild.base)
    alias(libs.plugins.kotlinPluginPowerAssert)
    alias(libs.plugins.kotest)
}

// The io.kotest plugin applies the power-assert compiler plugin itself, but only in
// afterEvaluate and pinned to the Kotlin version Kotest was built with (which does not
// register with this project's Kotlin Gradle plugin). Apply the power-assert plugin
// matching the project's Kotlin version here so the compiler plugin is registered
// correctly; the io.kotest plugin's own apply then becomes a no-op and only adds its
// extra configuration (e.g. io.kotest.matchers.shouldBe) on top.
powerAssert {
    functions = listOf(
        "kotlin.assert",
        "kotlin.test.assertTrue",
        "kotlin.test.assertEquals",
        "kotlin.test.assertNull",
        "io.kotest.matchers.shouldBe",
        "io.kotest.matchers.shouldNotBe",
        "io.kotest.matchers.shouldBeInstanceOf",
        "io.kotest.matchers.collections.shouldHaveSize",
        "io.kotest.matchers.collections.shouldContain",
        "io.kotest.matchers.collections.shouldContainExactly",
        "io.kotest.matchers.string.shouldContain",
    )
    compilationFilter = PowerAssertCompilationFilter.ALL
}

kotest {
    enablePowerAssert = true
}
