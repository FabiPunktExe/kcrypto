rootProject.name = "kcrypto"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention").version("1.0.0")
}

includeBuild("build-logic")
include(":aes")
include(":argon2")
include(":bcrypt")
include(":core")
include(":random")
include(":sha2")