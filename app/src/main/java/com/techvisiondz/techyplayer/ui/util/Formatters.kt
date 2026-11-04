package com.techvisiondz.techyplayer.ui.util

import java.util.Locale

/**
 * Pure formatting helpers kept free of Android dependencies so they can be unit
 * tested on the JVM.
 */
fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs.coerceAtLeast(0L) / 1_000L
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
    }
}

fun greetingForHour(hourOfDay: Int): Greeting {
    return when (hourOfDay) {
        in 5..11 -> Greeting.MORNING
        in 12..17 -> Greeting.AFTERNOON
        else -> Greeting.EVENING
    }
}

/**
 * MediaStore may expose empty values or the platform sentinel "Unknown".
 * Both are replaced by a localized fallback at the presentation layer.
 */
fun String?.displayNameOrFallback(fallback: String): String {
    if (isNullOrBlank()) return fallback
    if (equals("Unknown", ignoreCase = true) || equals("<unknown>", ignoreCase = true)) {
        return fallback
    }
    return this
}

fun String?.hasDisplayName(): Boolean {
    if (isNullOrBlank()) return false
    return !equals("Unknown", ignoreCase = true) && !equals("<unknown>", ignoreCase = true)
}

enum class Greeting {
    MORNING,
    AFTERNOON,
    EVENING
}

/**
 * Equalizer center frequencies are reported in millihertz. The label is kept
 * compact so it fits above a band slider on narrow screens.
 */
fun formatBandFrequency(centerMhz: Int): String {
    val hz = centerMhz / 1_000.0
    return if (hz >= 1_000.0) {
        val khz = hz / 1_000.0
        if (khz % 1.0 == 0.0) {
            String.format(Locale.ROOT, "%.0f kHz", khz)
        } else {
            String.format(Locale.ROOT, "%.1f kHz", khz)
        }
    } else {
        String.format(Locale.ROOT, "%.0f Hz", hz)
    }
}

/** Converts millibel band levels into a signed decibel label. */
fun formatBandLevelDb(levelMb: Int): String =
    String.format(Locale.ROOT, "%+.1f", levelMb / 100.0)

