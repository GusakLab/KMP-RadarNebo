import java.util.Properties
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

// client.properties at the repo root (gitignored; see client.properties.example) sets the server address and access key
// the apps start with. They're generated into ClientConfig.kt; without the file both are blank.
// A public App Store build uses its own revocable key from the file's ios.* entries: -PclientProfile=ios.
val clientProfile = providers.gradleProperty("clientProfile").map { "$it." }.orElse("")
val clientProperties = providers.fileContents(rootProject.layout.projectDirectory.file("client.properties")).asText
    .map { text -> Properties().apply { load(text.reader()) } }

/** The profile's value for [key], or the plain [key]'s when the profile leaves it blank. */
fun clientProperty(key: String): Provider<String> = clientProperties.zip(clientProfile) { props, profile ->
    props.getProperty(profile + key).orEmpty().trim().ifEmpty { props.getProperty(key).orEmpty().trim() }
}.orElse("")

val generateClientConfig = tasks.register("generateClientConfig") {
    val serverUrl = clientProperty("server.url")
    val accessKey = clientProperty("server.accessKey")
    val outputDir = layout.buildDirectory.dir("generated/clientConfig")
    inputs.property("serverUrl", serverUrl)
    inputs.property("accessKey", accessKey)
    outputs.dir(outputDir)
    doLast {
        fun literal(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\""
        val file = outputDir.get().file("com/gusak/lab/radarnebo/data/ClientConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.gusak.lab.radarnebo.data
            |
            |/** Generated from client.properties by :shared:generateClientConfig. Blank values mean "not set". */
            |internal object ClientConfig {
            |    const val SERVER_URL = ${literal(serverUrl.get())}
            |    const val ACCESS_KEY = ${literal(accessKey.get())}
            |}
            |""".trimMargin()
        )
    }
}

// Compose Multiplatform's iOS libraries depend both on Google's androidx annotation, collection, savedstate and
// navigationevent and on JetBrains' copies of them. Each pair shares a klib name, so the iOS metadata compilation
// warned about duplicates, and warnings fail the build. The Google artifacts replace the copies on those classpaths;
// the JVM and Android variants of the copies already resolve to Google's.
val googleAndroidx = mapOf(
    "org.jetbrains.compose.annotation-internal:annotation" to libs.androidx.annotation,
    "org.jetbrains.compose.collection-internal:collection" to libs.androidx.collection,
    "org.jetbrains.androidx.navigationevent:navigationevent-compose" to libs.androidx.navigationevent.compose,
    "org.jetbrains.androidx.savedstate:savedstate" to libs.androidx.savedstate.asProvider(),
    "org.jetbrains.androidx.savedstate:savedstate-compose" to libs.androidx.savedstate.compose,
)
configurations
    .matching { it.name.contains("ios", ignoreCase = true) || it.name.contains("Metadata") }
    .configureEach {
        resolutionStrategy.dependencySubstitution {
            googleAndroidx.forEach { (copy, google) ->
                val target = google.get()
                val coordinates = "${target.module}:${target.versionConstraint.requiredVersion}"
                substitute(module(copy)).using(module(coordinates)).because("same klib as Google's")
            }
        }
    }

kotlin {
    // Every compilation of this module (main and test, on every target) fails on a compiler warning.
    compilerOptions {
        allWarningsAsErrors.set(true)
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    // Safari 27 runs Compose on Kotlin/Wasm with a blank screen, so the web app ships a Kotlin/JS build for it.
    js {
        browser()
    }

    android {
        namespace = "com.gusak.lab.radarnebo.shared"
        // Compose 1.13 (from material3 1.13.0-beta01) needs API 37.1 or later to compile against.
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) { minorApiLevel = 2 }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateClientConfig)
        }
        all {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            api(libs.koin.android)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            api(project(":core"))
            implementation(libs.kotlinx.datetime)
            api(libs.koin.core)
            api(libs.koin.compose)
            api(libs.koin.compose.viewmodel)
        }
        // Desktop needs no Compose artifact of its own: commonMain's ui and foundation carry the binaries for every
        // desktop OS.
        jvmMain.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        webMain.dependencies {
            implementation(libs.ktor.client.js)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(libs.compose.uiTestJunit4)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

// A phone set to Russian shows the Ukrainian text rather than the English default: the resources are built from a
// copy that adds the Ukrainian strings as values-ru.
val composeResourcesWithRussian = tasks.register<Sync>("composeResourcesWithRussian") {
    val resources = layout.projectDirectory.dir("src/commonMain/composeResources")
    from(resources)
    from(resources.dir("values-uk")) { into("values-ru") }
    into(layout.buildDirectory.dir("generated/composeResourcesWithRussian"))
}
compose.resources {
    customDirectory("commonMain", layout.dir(composeResourcesWithRussian.map { it.destinationDir }))
}
// Targets JVM 11 like the Kotlin code. The macOS trackpad pinch bridge (jvmMain's MacTrackpad.java) reaches the
// JDK-internal com.apple.eawt.event package by reflection, so it compiles on any JDK; apps running it need
// --add-exports java.desktop/com.apple.eawt.event=ALL-UNNAMED at run time.
tasks.withType<JavaCompile>().configureEach {
    sourceCompatibility = "11"
    targetCompatibility = "11"
}

// The WCAG contrast check runs only on request: ./gradlew :shared:jvmTest --tests '*.ContrastTest' -PcontrastCheck
tasks.withType<Test>().configureEach {
    if (!providers.gradleProperty("contrastCheck").isPresent) {
        filter {
            excludeTestsMatching("*.ContrastTest")
            // It is the only common test, so testAndroidHostTest has none left without it.
            isFailOnNoMatchingTests = false
        }
    }
}

// ./gradlew :shared:jvmTest --tests '*MapBackgroundPreviewsTest*' -PmapBackgroundPreviews renders the Kyiv pictures
// Settings shows for each map background into composeResources/drawable (downloading satellite tiles).
tasks.named<Test>("jvmTest") {
    if (providers.gradleProperty("mapBackgroundPreviews").isPresent) {
        val drawables = layout.projectDirectory.dir("src/commonMain/composeResources/drawable")
        systemProperty("map.previews.dir", drawables.asFile.absolutePath)
        systemProperty("kotlinx.coroutines.test.default_timeout", "20m")
        outputs.upToDateWhen { false }
    }
}

// ./gradlew :shared:jvmTest --tests '*ContrastScreenshotsTest*' -PcontrastScreenshots[=Radar,Nord,…] renders every
// overlay and dialog per map background and theme (downloading satellite tiles) into build/contrast.
tasks.named<Test>("jvmTest") {
    providers.gradleProperty("contrastScreenshots").orNull?.let { palettes ->
        systemProperty("contrast.screenshots.dir", layout.buildDirectory.dir("contrast").get().asFile.absolutePath)
        if (palettes.isNotBlank()) systemProperty("contrast.palettes", palettes)
        // Each combination takes over a minute, longer than runTest allows by default.
        systemProperty("kotlinx.coroutines.test.default_timeout", "20m")
        outputs.upToDateWhen { false }
    }
}
