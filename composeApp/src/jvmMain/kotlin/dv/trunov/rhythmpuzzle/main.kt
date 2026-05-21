package dv.trunov.rhythmpuzzle

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import dv.trunov.rhythmpuzzle.ui.RhythmPuzzleApp
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

fun main() {
    configurePortableDirectories()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Rhythm Puzzle",
            resizable = false,
            state = WindowState(size = DpSize(1280.dp, 920.dp))
        ) {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RhythmPuzzleApp()
                }
            }
        }
    }
}

private fun configurePortableDirectories() {
    val appDir = resolveAppDirectory()
    val dataDir = appDir.resolve("data")
    val tempDir = appDir.resolve("temp")

    runCatching {
        Files.createDirectories(dataDir)
        Files.createDirectories(tempDir)

        System.setProperty("user.home", dataDir.toString())
        System.setProperty("java.io.tmpdir", tempDir.toString())
        System.setProperty("rhythmpuzzle.app.dir", appDir.toString())
    }
}

private fun resolveAppDirectory(): Path {
    val fallback = Paths.get("").toAbsolutePath().normalize()
    val uri = runCatching { object {}.javaClass.protectionDomain.codeSource.location.toURI() }.getOrNull()
        ?: return fallback

    var path = runCatching { Paths.get(uri).toAbsolutePath().normalize() }.getOrNull()
        ?: return fallback

    if (Files.isRegularFile(path)) path = path.parent ?: return fallback

    if (path.fileName?.toString() == "lib" && path.parent != null) {
        return path.parent
    }
    if (path.fileName?.toString() == "app") {
        return path
    }

    return fallback
}
