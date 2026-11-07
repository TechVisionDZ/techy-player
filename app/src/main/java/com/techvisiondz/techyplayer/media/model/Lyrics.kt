package com.techvisiondz.techyplayer.media.model

import java.util.Locale

enum class LyricsSource {
    EMBEDDED,
    ONLINE
}

data class LyricsLine(
    val timeMs: Long?,
    val text: String
)

data class Lyrics(
    val lines: List<LyricsLine>,
    val synced: Boolean,
    val source: LyricsSource
) {
    val isEmpty: Boolean get() = lines.none { it.text.isNotBlank() }

    /**
     * Returns the index of the line that should be highlighted for [positionMs].
     * -1 means playback is before the first timestamp.
     */
    fun currentLineIndex(positionMs: Long): Int {
        if (!synced) return -1
        var current = -1
        lines.forEachIndexed { index, line ->
            val time = line.timeMs ?: return@forEachIndexed
            if (time <= positionMs) current = index
        }
        return current
    }

    companion object {
        fun fromPlainText(text: String, source: LyricsSource): Lyrics? {
            val lines = text.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { LyricsLine(timeMs = null, text = it) }
            return if (lines.isEmpty()) null else Lyrics(lines, synced = false, source = source)
        }
    }
}

/**
 * Parses both synchronized LRC documents and plain lyrics. LRC timestamps are
 * supported with one or more tags per line, fractional seconds of 1-3 digits,
 * an optional global offset, and metadata tags such as [ar:] or [ti:].
 */
object LyricsParser {

    private val timestampRegex = Regex("""\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?]""")
    private val offsetRegex = Regex("""^\[offset:([+-]?\d+)]$""", RegexOption.IGNORE_CASE)

    fun parse(text: String, source: LyricsSource): Lyrics? {
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n').trim()
        if (normalized.isEmpty()) return null

        var offsetMs = 0L
        val timedLines = mutableListOf<LyricsLine>()
        val plainLines = mutableListOf<String>()
        var foundTimestamp = false

        normalized.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            offsetRegex.matchEntire(line)?.let { match ->
                offsetMs = match.groupValues[1].toLongOrNull() ?: 0L
                return@forEach
            }

            val matches = timestampRegex.findAll(line).toList()
            if (matches.isEmpty()) {
                // Metadata tags such as [ar:Artist] are not lyrics.
                if (!line.startsWith("[") || !line.endsWith("]")) {
                    plainLines.add(line)
                }
                return@forEach
            }

            foundTimestamp = true
            val content = timestampRegex.replace(line, "").trim()
            matches.forEach { match ->
                val minutes = match.groupValues[1].toLongOrNull() ?: 0L
                val seconds = match.groupValues[2].toLongOrNull() ?: 0L
                val fractionRaw = match.groupValues[3]
                val fractionMs = when (fractionRaw.length) {
                    0 -> 0L
                    1 -> fractionRaw.toLongOrNull()?.times(100L) ?: 0L
                    2 -> fractionRaw.toLongOrNull()?.times(10L) ?: 0L
                    else -> fractionRaw.take(3).toLongOrNull() ?: 0L
                }
                timedLines.add(
                    LyricsLine(
                        timeMs = minutes * 60_000L + seconds * 1_000L + fractionMs + offsetMs,
                        text = content
                    )
                )
            }
        }

        return when {
            foundTimestamp && timedLines.isNotEmpty() -> {
                val sorted = timedLines
                    .filter { (it.timeMs ?: -1L) >= 0L }
                    .sortedBy { it.timeMs ?: 0L }
                if (sorted.isEmpty()) {
                    Lyrics.fromPlainText(plainLines.joinToString("\n"), source)
                } else {
                    Lyrics(lines = sorted, synced = true, source = source)
                }
            }
            plainLines.isNotEmpty() -> Lyrics.fromPlainText(
                plainLines.joinToString("\n"),
                source
            )
            else -> null
        }
    }

    /** Formats a timestamp as a stable, locale-independent label. */
    fun formatTimestamp(timeMs: Long): String {
        val totalSeconds = (timeMs.coerceAtLeast(0L)) / 1_000L
        return String.format(
            Locale.ROOT,
            "%d:%02d",
            totalSeconds / 60L,
            totalSeconds % 60L
        )
    }
}
