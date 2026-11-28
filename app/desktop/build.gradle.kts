import com.gusak.lab.radarnebo.buildlogic.launchAs
import javax.inject.Inject
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        allWarningsAsErrors.set(true)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// The name and icon macOS shows in the Dock and app switcher, instead of "MainKt" and the Java cup.
// -Xdock is macOS-only; other JVMs refuse to start with it.
val dockArgs = if (System.getProperty("os.name").startsWith("Mac")) {
    listOf("-Xdock:name=RadarNebo", "-Xdock:icon=${file("icons/radarnebo.png").absolutePath}")
} else {
    emptyList()
}

// Every way of starting the app needs these too, not only `run` (which gets compose.desktop's jvmArgs):
// Compose Hot Reload's hotRun/hotDev, which the IDE's "[hot]" run configuration uses.
tasks.withType<JavaExec>().configureEach {
    jvmArgs("--add-exports=java.desktop/com.apple.eawt.event=ALL-UNNAMED")
    jvmArgs(dockArgs)
    // Turns on the request inspector. Packaged apps only get compose.desktop's jvmArgs, so they never have this.
    // A system property, not a jvmArg: Compose replaces the jvmArgs of `run` after this.
    if (name != "runRelease") systemProperty("radarnebo.debug", "true")
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.logback.classic)

    testImplementation(libs.kotlin.test)
    testImplementation(libs.androidx.lifecycle.viewmodelCompose)
    testImplementation(libs.compose.uiTestJunit4)
    testImplementation(libs.koin.test)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.test {
    jvmArgs("--add-exports=java.desktop/com.apple.eawt.event=ALL-UNNAMED")
    // Where the headless snapshot test writes its PNGs.
    systemProperty("snapshot.dir", layout.buildDirectory.dir("snapshots").get().asFile.absolutePath)
    // Previews are found from their source, since @Preview isn't visible to reflection.
    systemProperty("preview.sources", rootProject.file("shared/src/commonMain/kotlin").absolutePath)
    // ./gradlew :app:desktop:test -PupdateReadmeScreenshots regenerates the README's screenshots.
    if (providers.gradleProperty("updateReadmeScreenshots").isPresent) {
        systemProperty("readme.screenshots.dir", rootProject.file("docs/screenshots").absolutePath)
        outputs.upToDateWhen { false }
    }
}

// A Mac App Store package: ./gradlew :app:desktop:packagePkg -PmacAppStore -PclientProfile=ios
// -PmacProfile=<embedded.provisionprofile> -PmacKeychain=<keychain> -PmacBuildNumber=<n>.
// Without -PmacAppStore nothing changes.
val macAppStore = providers.gradleProperty("macAppStore").isPresent

// The desktop widget in the app bundle: ./gradlew :app:desktop:runDistributable -PmacWidget, or packageDmg. It is built
// from app/ios with Xcode, so only on macOS. The Mac App Store package can't take it yet: there the widget needs its
// own App ID and provisioning profile.
val macWidget = providers.gradleProperty("macWidget").isPresent
require(!(macWidget && macAppStore)) { "-PmacWidget doesn't work with -PmacAppStore yet" }

val appVersion: String = providers.gradleProperty("appVersion").getOrElse("1.0.0")

compose.desktop {
    application {
        mainClass = "com.gusak.lab.radarnebo.desktop.MainKt"
        jvmArgs("--add-exports=java.desktop/com.apple.eawt.event=ALL-UNNAMED")
        // dockArgs name a file in this checkout, which a shipped app doesn't have; its bundle sets the name and icon.
        if (!macAppStore) jvmArgs(*dockArgs.toTypedArray())
        System.getProperty("radarnebo.settings")?.let { jvmArgs("-Dradarnebo.settings=$it") }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Pkg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "RadarNebo"
            // The Linux release workflow passes the tag's version: -PappVersion=1.2.3 for tag v1.2.3.
            packageVersion = appVersion
            // The packaged app ships a trimmed JDK. `suggestRuntimeModules` finds the first three; logback needs
            // java.naming (loaded reflectively, so not detected) and HTTPS tile servers need jdk.crypto.ec.
            modules("java.instrument", "java.management", "jdk.unsupported", "java.naming", "jdk.crypto.ec")
            // Regenerate with tools/make-icons.sh.
            macOS {
                iconFile.set(project.file("icons/radarnebo.icns"))
                bundleID = "com.gusak.lab.radarnebo"
                if (macAppStore) {
                    appStore = true
                    infoPlist {
                        // Standard HTTPS only, as in the iOS app's Info.plist.
                        extraKeysRawXml = "<key>ITSAppUsesNonExemptEncryption</key><false/>"
                    }
                    // The same App ID as the iOS app, so one App Store listing covers both.
                    bundleID = "com.gusak.lab.radarnebo.RadarNebo"
                    iconFile.set(project.file("icons/radarnebo-appstore.icns"))
                    appCategory = "public.app-category.utilities"
                    minimumSystemVersion = "12.0"
                    packageBuildVersion = providers.gradleProperty("macBuildNumber").getOrElse("1")
                    entitlementsFile.set(project.file("macos/entitlements.plist"))
                    runtimeEntitlementsFile.set(project.file("macos/runtime-entitlements.plist"))
                    provisioningProfile.set(file(providers.gradleProperty("macProfile").get()))
                    runtimeProvisioningProfile.set(file(providers.gradleProperty("macProfile").get()))
                    signing {
                        sign.set(true)
                        identity.set("GUSAK LAB LLC")
                        keychain.set(providers.gradleProperty("macKeychain").get())
                    }
                }
            }
            windows { iconFile.set(project.file("icons/radarnebo.ico")) }
            linux { iconFile.set(project.file("icons/radarnebo.png")) }
        }
    }
}

/**
 * Builds the macOS widget extension from app/ios with xcodebuild and puts it in [appBundle], the distributable, which
 * it changes in place. The bundle's signature covers what it holds, so the bundle is signed again as Compose signs it
 * without a signing identity: ad hoc, with the entitlements it had.
 */
abstract class EmbedMacWidget : DefaultTask() {
    @get:Internal
    abstract val xcodeProject: DirectoryProperty

    @get:Input
    abstract val version: Property<String>

    @get:Internal
    abstract val appBundle: DirectoryProperty

    @get:Internal
    abstract val derivedData: DirectoryProperty

    @get:Inject
    abstract val exec: ExecOperations

    @TaskAction
    fun embed() {
        exec.exec {
            commandLine(
                "xcodebuild", "-quiet",
                "-project", xcodeProject.get().asFile.path,
                "-scheme", "RadarNeboWidget",
                "-configuration", "Release",
                "-destination", "generic/platform=macOS",
                "-derivedDataPath", derivedData.get().asFile.path,
                "MARKETING_VERSION=${version.get()}",
                "CODE_SIGN_IDENTITY=-", "CODE_SIGN_STYLE=Manual", "DEVELOPMENT_TEAM=",
                // No debugger entitlement in a bundle that may be packaged.
                "CODE_SIGN_INJECT_BASE_ENTITLEMENTS=NO",
                "build",
            )
        }
        val built = derivedData.get().dir("Build/Products/Release/$WIDGET").asFile
        val app = appBundle.get().asFile
        val widget = app.resolve("Contents/PlugIns/$WIDGET")
        widget.deleteRecursively()
        // ditto copies a bundle as it is, symlinks and signature included.
        exec.exec { commandLine("ditto", built.path, widget.path) }
        signAgain(app)
    }

    /** Compose signs the bundle only on Apple silicon; an unsigned one stays unsigned. */
    private fun signAgain(app: File) {
        val entitlements = temporaryDir.resolve("entitlements.plist")
        val signed = exec.exec {
            commandLine("codesign", "--display", "--entitlements", entitlements.path, "--xml", app.path)
            isIgnoreExitValue = true
        }
        if (signed.exitValue != 0) return
        exec.exec {
            commandLine(
                "codesign", "--force", "--sign", "-", "--options", "runtime",
                "--entitlements", entitlements.path, app.path,
            )
        }
    }

    private companion object {
        const val WIDGET = "RadarNeboWidget.appex"
    }
}

if (macWidget) {
    val embedMacWidget = tasks.register<EmbedMacWidget>("embedMacWidget") {
        dependsOn("createDistributable")
        xcodeProject.set(rootProject.layout.projectDirectory.dir("app/ios/iosApp.xcodeproj"))
        version.set(appVersion)
        // Where createDistributable puts the app bundle.
        appBundle.set(layout.buildDirectory.dir("compose/binaries/main/app/RadarNebo.app"))
        derivedData.set(layout.buildDirectory.dir("macWidget"))
    }
    // Compose adds its tasks once the project is evaluated, hence matching by name.
    tasks.matching { it.name in setOf("runDistributable", "packageDmg", "packagePkg") }
        .configureEach { dependsOn(embedMacWidget) }
}

// The process is called "RadarNebo" rather than "java"
// (buildSrc/src/main/kotlin/com/gusak/lab/radarnebo/buildlogic/LaunchAs.kt).
launchAs("RadarNebo")
