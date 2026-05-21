import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.gradle.api.tasks.bundling.Zip

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
}

kotlin {
    jvm()
    
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
        }
    }
}


compose.desktop {
    application {
        mainClass = "dv.trunov.rhythmpuzzle.MainKt"
        jvmArgs += listOf(
            "-Djava.io.tmpdir=./temp",
            "-Duser.home=./data"
        )

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb)
            packageName = "dv.trunov.rhythmpuzzle"
            packageVersion = "1.0.0"
            description = "Rhythm Puzzle portable desktop game"
            vendor = "RhythmPuzzle"

            windows {
                // Keep the app portable-like: no start menu group and no desktop shortcut.
                menu = false
                shortcut = false
                dirChooser = false
                perUserInstall = true
                upgradeUuid = "c6d24487-8a1f-4b74-9e3d-f6bf2d2917a8"
            }
        }
    }
}

tasks.register<Zip>("packagePortableWin") {
    group = "distribution"
    description = "Create a portable Windows zip (exe + bundled runtime, no installer required)."
    dependsOn("createReleaseDistributable")
    from(layout.buildDirectory.dir("compose/binaries/main-release/app"))
    archiveBaseName.set("RhythmPuzzle-windows-portable")
    archiveVersion.set("1.0.0")
    destinationDirectory.set(layout.buildDirectory.dir("distributions"))
}
