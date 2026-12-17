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
        binaries.library()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.library()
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
            implementation(libs.bcrypt)
        }
        androidMain.dependencies {
            implementation(libs.bcrypt)
        }
        webMain.dependencies {
            implementation(npm("bcryptjs", "3.0.3"))
        }
    }
}