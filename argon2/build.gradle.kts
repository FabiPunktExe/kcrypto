import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("convention")
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatformLibrary)
}

repositories {
    mavenCentral()
    google()
}

// Git submodule: https://github.com/P-H-C/phc-winner-argon2
val phcDir = file("src/nativeInterop/cinterop/phc-winner-argon2")
val phcSourceFiles = listOf(
    "src/argon2.c",
    "src/core.c",
    "src/blake2/blake2b.c",
    "src/encoding.c",
    "src/thread.c",
    "src/ref.c",
)
val argon2CompilerOptions = buildList {
    add("-xc")
    add("-DARGON2_NO_THREADS")
    add("-I${phcDir.resolve("include").absolutePath}")
    add("-I${phcDir.resolve("src").absolutePath}")
    add("-O3")
    add("-std=gnu99")
    add("-fPIC")
}
val argon2ExtraOpts = buildList {
    add("-Xccall-mode")
    add("indirect")
    for (sourceFile in phcSourceFiles) {
        add("-Xcompile-source")
        add(phcDir.resolve(sourceFile).absolutePath)
    }
    for (compilerOption in argon2CompilerOptions) {
        add("-Xsource-compiler-option")
        add(compilerOption)
    }
}

kotlin {
    applyDefaultHierarchyTemplate()

    jvmToolchain(25)
    jvm()

    android {
        namespace = "$group.argon2"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    mingwX64()
    linuxX64()
    linuxArm64()

    targets.withType<KotlinNativeTarget> {
        compilations["main"].cinterops.create("argon2") {
            defFile("src/nativeInterop/cinterop/argon2.def")
            includeDirs(phcDir.resolve("include"))
            extraOpts(argon2ExtraOpts)

            val cinteropName = name.replaceFirstChar(Char::uppercase)
            val targetName = targetName.replaceFirstChar(Char::uppercase)
            tasks.named("cinterop$cinteropName$targetName") {
                val phcSourceFileTree = fileTree(phcDir) {
                    include("**/*.c", "**/*.h")
                }
                inputs.files(phcSourceFileTree).withPropertyName("argon2CSources")
            }
        }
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
            implementation(libs.argon2Jvm)
        }
        androidMain.dependencies {
            implementation(libs.argon2kt)
        }
        wasmJsMain.dependencies {
            implementation(libs.kotlin.wrapper.browser)
            implementation(npm("hash-wasm", "4.13.0"))
        }
        nativeMain.dependencies {
            implementation(projects.random)
        }
    }
}