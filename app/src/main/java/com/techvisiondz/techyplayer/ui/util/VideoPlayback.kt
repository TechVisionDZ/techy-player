package com.techvisiondz.techyplayer.ui.util

import java.util.Locale

/** Double-tap and button seek step used by the video player. */
const val VIDEO_SEEK_STEP_MS = 10_000L

/** Pressing previous after this point restarts the current video instead. */
const val VIDEO_RESTART_THRESHOLD_MS = 3_000L

private const val RESUME_END_THRESHOLD_MS = 10_000L

/**
 * Returns the position a video should resume from. Positions at the very end of
 * a video are treated as "finished" so the next open starts from the beginning.
 */
fun resumePositionMs(savedMs: Long, durationMs: Long): Long {
    if (savedMs <= 0L) return 0L
    if (durationMs <= 0L) return savedMs
    val threshold = minOf(RESUME_END_THRESHOLD_MS, durationMs / 10L).coerceAtLeast(1L)
    return if (savedMs >= durationMs - threshold) {
        0L
    } else {
        savedMs.coerceAtMost(durationMs)
    }
}

/** Clamps a relative seek to the known duration (or to zero when unknown). */
fun seekTargetMs(currentMs: Long, deltaMs: Long, durationMs: Long): Long {
    if (durationMs <= 0L) return (currentMs + deltaMs).coerceAtLeast(0L)
    return (currentMs + deltaMs).coerceIn(0L, durationMs)
}

/**
 * Formats a speed for the player chip, e.g. 0.5x, 0.75x, 1.0x, 1.25x.
 * The multiplication sign is used so the label reads naturally in RTL too.
 */
fun formatPlaybackSpeed(speed: Float): String {
    val hundredths = Math.round(speed * 100f)
    val pattern = if (hundredths % 10 == 0) "%.1f" else "%.2f"
    return String.format(Locale.ROOT, pattern, speed) + "\u00D7"
}

private val SRT_TIMESTAMP = Regex(
    """\d{1,2}:\d{2}:\d{2}[,.]\d{1,3}\s*-->\s*\d{1,2}:\d{2}:\d{2}[,.]\d{1,3}"""
)

/**
 * Lightweight guard used before handing a SAF file to Media3. It only checks
 * for a valid SRT timestamp line; Media3 remains responsible for parsing.
 */
fun isLikelySrtContent(content: String): Boolean {
    if (content.isBlank()) return false
    return SRT_TIMESTAMP.containsMatchIn(content.take(64 * 1024))
}
