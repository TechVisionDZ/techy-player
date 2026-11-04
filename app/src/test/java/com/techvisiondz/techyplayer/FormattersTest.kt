package com.techvisiondz.techyplayer

import com.techvisiondz.techyplayer.ui.util.Greeting
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback
import com.techvisiondz.techyplayer.ui.util.formatBandFrequency
import com.techvisiondz.techyplayer.ui.util.formatBandLevelDb
import com.techvisiondz.techyplayer.ui.util.formatDuration
import com.techvisiondz.techyplayer.ui.util.greetingForHour
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun formatDuration_handlesMinutesAndSeconds() {
        assertEquals("0:00", formatDuration(0L))
        assertEquals("3:05", formatDuration(185_000L))
        assertEquals("59:59", formatDuration(3_599_000L))
    }

    @Test
    fun formatDuration_handlesHours() {
        assertEquals("1:00:00", formatDuration(3_600_000L))
        assertEquals("2:03:04", formatDuration(7_384_000L))
    }

    @Test
    fun formatDuration_clampsNegativeValues() {
        assertEquals("0:00", formatDuration(-5_000L))
    }

    @Test
    fun greetingForHour_changesAcrossTheDay() {
        assertEquals(Greeting.MORNING, greetingForHour(7))
        assertEquals(Greeting.AFTERNOON, greetingForHour(14))
        assertEquals(Greeting.EVENING, greetingForHour(21))
        assertEquals(Greeting.EVENING, greetingForHour(2))
    }

    @Test
    fun displayNameOrFallback_replacesEmptyAndPlatformSentinels() {
        assertEquals("Fallback", "".displayNameOrFallback("Fallback"))
        assertEquals("Fallback", "Unknown".displayNameOrFallback("Fallback"))
        assertEquals("Fallback", "<unknown>".displayNameOrFallback("Fallback"))
        assertEquals("Track", "Track".displayNameOrFallback("Fallback"))
    }

    @Test
    fun formatBandFrequency_usesHertzAndKilohertz() {
        assertEquals("60 Hz", formatBandFrequency(60_000))
        assertEquals("910 Hz", formatBandFrequency(910_000))
        assertEquals("1 kHz", formatBandFrequency(1_000_000))
        assertEquals("12.5 kHz", formatBandFrequency(12_500_000))
    }

    @Test
    fun formatBandLevelDb_signsMillibelValues() {
        assertEquals("+0.0", formatBandLevelDb(0))
        assertEquals("+3.0", formatBandLevelDb(300))
        assertEquals("-4.5", formatBandLevelDb(-450))
    }
}
