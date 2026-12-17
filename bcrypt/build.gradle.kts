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
        namespace = "$group.bcrypt"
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

    sourceSets {
        commonMain.dependencies {
            api(projects.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        jvmMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.bcrypt)
        }
        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.bcrypt)
        }
        webMain.dependencies {
            implementation(libs.kotlin.wrapper.browser)
        }
        jsMain.dependencies {
            implementation(npm("bcryptjs", "3.0.3"))
        }
        wasmJsMain.dependencies {
            implementation(projects.random)
            implementation(npm("hash-wasm", "4.13.0"))
        }
    }
}