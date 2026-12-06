import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// The browser app: ./gradlew :app:web:wasmJsBrowserDevelopmentRun, or wasmJsBrowserDistribution for a static site
// in build/dist/wasmJs/productionExecutable.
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

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.ui)
        }
    }
}
