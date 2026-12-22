// Top-level build file. Individual module build files apply the plugins they need.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

// Pin every module's Kotlin compiler output to JVM 17, matching the
// Java compileOptions (sourceCompatibility/targetCompatibility VERSION_17)
// set in each module's build.gradle.kts. Without this, Kotlin picks a
// default JVM target from whatever JDK Gradle happens to run under
// (which can change across machines/IDE restarts — e.g. an "Invalid
// Gradle JDK configuration" state), causing an "Inconsistent JVM Target
// Compatibility Between Java and Kotlin" failure. Setting it centrally
// here means it can't drift out of sync per-module.
subprojects {
    plugins.withId("org.jetbrains.kotlin.android") {
        extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension> {
            compilerOptions {
                jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
            }
        }
    }
}
