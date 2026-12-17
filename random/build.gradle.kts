import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    id("convention")
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatformLibrary)
}

repositories {
    mavenCentral()
    google()
}

kotlin {
    applyDefaultHierarchyTemplate()

    jvmToolchain(25)
    jvm()

    android {
        namespace = "$group.random"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    js {
        browser()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    mingwX64()
    linuxX64()
    linuxArm64()

    sourceSets {
        webMain.dependencies {
            implementation(libs.kotlin.wrapper.browser)
        }
    }
}