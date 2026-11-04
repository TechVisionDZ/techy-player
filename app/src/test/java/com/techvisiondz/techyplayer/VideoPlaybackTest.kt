package com.techvisiondz.techyplayer

import com.techvisiondz.techyplayer.ui.util.formatPlaybackSpeed
import com.techvisiondz.techyplayer.ui.util.isLikelySrtContent
import com.techvisiondz.techyplayer.ui.util.resumePositionMs
import com.techvisiondz.techyplayer.ui.util.seekTargetMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoPlaybackTest {

    @Test
    fun resumePosition_startsAtZeroForNewOrFinishedVideos() {
        assertEquals(0L, resumePositionMs(0L, 120_000L))
        assertEquals(0L, resumePositionMs(119_000L, 120_000L))
    }

    @Test
    fun resumePosition_keepsValidMidVideoPosition() {
        assertEquals(30_000L, resumePositionMs(30_000L, 120_000L))
        assertEquals(30_000L, resumePositionMs(30_000L, 0L))
    }

    @Test
    fun resumePosition_usesShortThresholdForShortVideos() {
        assertEquals(10_000L, resumePositionMs(10_000L, 15_000L))
        assertEquals(0L, resumePositionMs(14_500L, 15_000L))
    }

    @Test
    fun seekTarget_clampsToDurationAndZero() {
        assertEquals(0L, seekTargetMs(5_000L, -10_000L, 60_000L))
        assertEquals(60_000L, seekTargetMs(55_000L, 10_000L, 60_000L))
        assertEquals(15_000L, seekTargetMs(5_000L, 10_000L, 60_000L))
        assertEquals(0L, seekTargetMs(5_000L, -10_000L, 0L))
    }

    @Test
    fun formatPlaybackSpeed_usesOneOrTwoDecimals() {
        assertEquals("0.5×", formatPlaybackSpeed(0.5f))
        assertEquals("0.75×", formatPlaybackSpeed(0.75f))
        assertEquals("1.0×", formatPlaybackSpeed(1f))
        assertEquals("1.25×", formatPlaybackSpeed(1.25f))
        assertEquals("2.0×", formatPlaybackSpeed(2f))
    }

    @Test
    fun isLikelySrtContent_acceptsTimestampLines() {
        val srt = """
            1
            00:00:01,000 --> 00:00:04,000
            Hello
        """.trimIndent()
        assertTrue(isLikelySrtContent(srt))
        assertTrue(
            isLikelySrtContent("00:00:01.500 --> 00:00:02.500\nDot separator")
        )
    }

    @Test
    fun isLikelySrtContent_rejectsPlainTextAndEmptyContent() {
        assertFalse(isLikelySrtContent(""))
        assertFalse(isLikelySrtContent("This is not a subtitle file."))
    }
}
