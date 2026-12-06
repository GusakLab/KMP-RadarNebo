import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// The browser app, built twice: Kotlin/Wasm (radarnebo.js) for most browsers and Kotlin/JS (radarnebo-js.js) for
// Safari, which shows a blank screen on the Wasm build. index.html picks one.
// ./gradlew :app:web:webDistribution writes the static site to build/dist/web.
kotlin {
    compilerOptions {
        allWarningsAsErrors.set(true)
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "radarnebo.js"
            }
        }
        binaries.executable()
    }

    js {
        browser {
            commonWebpackConfig {
                outputFileName = "radarnebo-js.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        webMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.ui)
        }
    }
}

// Both builds in one folder. Their files don't clash apart from index.html and composeResources, which are the same.
val webDistribution = tasks.register<Sync>("webDistribution") {
    from(tasks.named("jsBrowserDistribution"))
    from(tasks.named("wasmJsBrowserDistribution"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    into(layout.buildDirectory.dir("dist/web"))
}
