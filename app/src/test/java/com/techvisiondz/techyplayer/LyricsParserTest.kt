package com.techvisiondz.techyplayer

import com.techvisiondz.techyplayer.media.model.LyricsParser
import com.techvisiondz.techyplayer.media.model.LyricsSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LyricsParserTest {

    @Test
    fun parse_plainTextProducesUnsyncedLines() {
        val lyrics = LyricsParser.parse("First line\n\nSecond line\n", LyricsSource.EMBEDDED)
        assertNotNull(lyrics)
        assertFalse(lyrics!!.synced)
        assertEquals(listOf("First line", "Second line"), lyrics.lines.map { it.text })
    }

    @Test
    fun parse_syncedLrcUsesTimestamps() {
        val lyrics = LyricsParser.parse(
            """
            [ar:Artist]
            [ti:Song]
            [00:01.50]Hello
            [00:03.00]World
            """.trimIndent(),
            LyricsSource.ONLINE
        )
        assertNotNull(lyrics)
        assertTrue(lyrics!!.synced)
        assertEquals(2, lyrics.lines.size)
        assertEquals(1_500L, lyrics.lines[0].timeMs)
        assertEquals("Hello", lyrics.lines[0].text)
        assertEquals(3_000L, lyrics.lines[1].timeMs)
    }

    @Test
    fun parse_supportsMultipleTimestampsPerLine() {
        val lyrics = LyricsParser.parse(
            "[00:05.00][00:10.00]Chorus",
            LyricsSource.ONLINE
        )
        assertEquals(2, lyrics!!.lines.size)
        assertEquals(listOf(5_000L, 10_000L), lyrics.lines.map { it.timeMs })
    }

    @Test
    fun parse_appliesGlobalOffset() {
        val lyrics = LyricsParser.parse(
            """
            [offset:-500]
            [00:02.00]Late
            """.trimIndent(),
            LyricsSource.ONLINE
        )
        assertEquals(1_500L, lyrics!!.lines.single().timeMs)
    }

    @Test
    fun parse_supportsDifferentFractionLengths() {
        val lyrics = LyricsParser.parse(
            """
            [00:01.5]One
            [00:02.05]Two
            [00:03.125]Three
            """.trimIndent(),
            LyricsSource.ONLINE
        )
        assertEquals(listOf(1_500L, 2_050L, 3_125L), lyrics!!.lines.map { it.timeMs })
    }

    @Test
    fun parse_ignoresMetadataOnlyDocuments() {
        val lyrics = LyricsParser.parse("[ar:Artist]\n[ti:Song]", LyricsSource.EMBEDDED)
        assertNull(lyrics)
    }

    @Test
    fun parse_returnsNullForBlankInput() {
        assertNull(LyricsParser.parse("   \n\n", LyricsSource.EMBEDDED))
    }

    @Test
    fun parse_dropsLinesThatBecomeNegativeAfterOffset() {
        val lyrics = LyricsParser.parse(
            """
            [offset:-2000]
            [00:01.00]Gone
            [00:05.00]Kept
            """.trimIndent(),
            LyricsSource.ONLINE
        )
        assertEquals(listOf("Kept"), lyrics!!.lines.map { it.text })
        assertEquals(3_000L, lyrics.lines.single().timeMs)
    }

    @Test
    fun currentLineIndex_tracksPlaybackPosition() {
        val lyrics = LyricsParser.parse(
            """
            [00:01.00]One
            [00:05.00]Two
            [00:09.00]Three
            """.trimIndent(),
            LyricsSource.ONLINE
        )!!
        assertEquals(-1, lyrics.currentLineIndex(0L))
        assertEquals(0, lyrics.currentLineIndex(1_000L))
        assertEquals(0, lyrics.currentLineIndex(4_999L))
        assertEquals(1, lyrics.currentLineIndex(5_000L))
        assertEquals(2, lyrics.currentLineIndex(60_000L))
    }

    @Test
    fun currentLineIndex_returnsMinusOneForUnsyncedLyrics() {
        val lyrics = LyricsParser.parse("Just text", LyricsSource.EMBEDDED)!!
        assertEquals(-1, lyrics.currentLineIndex(10_000L))
    }

    @Test
    fun formatTimestamp_isMinuteSecondAndClampsNegatives() {
        assertEquals("0:00", LyricsParser.formatTimestamp(0L))
        assertEquals("0:09", LyricsParser.formatTimestamp(9_999L))
        assertEquals("1:05", LyricsParser.formatTimestamp(65_000L))
        assertEquals("0:00", LyricsParser.formatTimestamp(-1_000L))
    }

    @Test
    fun isEmpty_detectsBlankDocuments() {
        val lyrics = LyricsParser.parse("Song title only", LyricsSource.EMBEDDED)!!
        assertFalse(lyrics.isEmpty)
        assertTrue(lyrics.copy(lines = emptyList()).isEmpty)
    }
}
