package com.techvisiondz.techyplayer

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the playback architecture against accidental advertising coupling:
 * the media service, playback ViewModels and notifications must never reference
 * Appodeal or interstitial APIs.
 */
class PlaybackIsolationTest {

    @Test
    fun mediaLayerNeverReferencesAdvertising() {
        val mediaDir = File(projectDir, "app/src/main/java/com/techvisiondz/techyplayer/media")
        assertTrue("Media source directory is missing: ${mediaDir.absolutePath}", mediaDir.isDirectory)

        val offending = mediaDir.walkTopDown()
            .filter { it.isFile && it.extension in setOf("kt", "java") }
            .filter { file ->
                val text = file.readText()
                FORBIDDEN_PATTERNS.any { pattern -> text.contains(pattern, ignoreCase = true) }
            }
            .map { it.relativeTo(projectDir).path }
            .toList()

        assertTrue(
            "Advertising references found in playback layer: $offending",
            offending.isEmpty()
        )
    }

    @Test
    fun playbackServiceHasNoAdvertisingImports() {
        val service = File(
            projectDir,
            "app/src/main/java/com/techvisiondz/techyplayer/media/service/PlaybackService.kt"
        )
        assertTrue("PlaybackService is missing", service.isFile)
        val text = service.readText()
        FORBIDDEN_PATTERNS.forEach { pattern ->
            assertFalse(
                "PlaybackService must not contain '$pattern'",
                text.contains(pattern, ignoreCase = true)
            )
        }
    }

    private companion object {
        val FORBIDDEN_PATTERNS = listOf(
            "appodeal",
            "interstitial",
            "com.appodeal",
            "AdMob",
            "ads.sdk"
        )

        val projectDir: File = run {
            var directory: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
            while (directory != null) {
                if (File(directory, "app/src/main/AndroidManifest.xml").isFile) {
                    return@run directory
                }
                directory = directory.parentFile
            }
            error("Could not locate the project root from ${System.getProperty("user.dir")}")
        }
    }
}
