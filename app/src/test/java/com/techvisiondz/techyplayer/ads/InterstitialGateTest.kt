package com.techvisiondz.techyplayer.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InterstitialGateTest {

    private val now = 10_000_000L

    private fun allowed(
        audioPlaybackActive: Boolean = false,
        videoPlayerOpen: Boolean = false,
        videoPlaying: Boolean = false,
        appResumed: Boolean = true,
        initialized: Boolean = true,
        consentAllowsAds: Boolean = true,
        loaded: Boolean = true,
        showing: Boolean = false,
        nowMs: Long = now,
        lastImpressionAtMs: Long? = null
    ) = InterstitialGate(
        audioPlaybackActive = audioPlaybackActive,
        videoPlayerOpen = videoPlayerOpen,
        videoPlaying = videoPlaying,
        appResumed = appResumed,
        initialized = initialized,
        consentAllowsAds = consentAllowsAds,
        loaded = loaded,
        showing = showing,
        nowMs = nowMs,
        lastImpressionAtMs = lastImpressionAtMs
    )

    @Test
    fun allowsDisplayWhenIdleAndAllConditionsAreMet() {
        assertTrue(allowed().allowsDisplay())
    }

    @Test
    fun blocksWhileAudioPlaybackIsActive() {
        assertFalse(allowed(audioPlaybackActive = true).allowsDisplay())
    }

    @Test
    fun blocksWhileVideoPlayerIsOpen() {
        assertFalse(allowed(videoPlayerOpen = true).allowsDisplay())
    }

    @Test
    fun blocksWhileVideoIsPlayingEvenIfNotOpen() {
        assertFalse(allowed(videoPlaying = true).allowsDisplay())
    }

    @Test
    fun blocksWhenAppIsNotResumed() {
        assertFalse(allowed(appResumed = false).allowsDisplay())
    }

    @Test
    fun blocksWhenSdkIsNotInitialized() {
        assertFalse(allowed(initialized = false).allowsDisplay())
    }

    @Test
    fun blocksWhenConsentDoesNotAllowAds() {
        assertFalse(allowed(consentAllowsAds = false).allowsDisplay())
    }

    @Test
    fun blocksWhenConsentDisallowedEvenWithoutImpressionHistory() {
        assertFalse(
            allowed(consentAllowsAds = false, lastImpressionAtMs = null).allowsDisplay()
        )
    }

    @Test
    fun blocksWhenConsentDisallowedEvenAfterCooldownWindow() {
        val last = now - (InterstitialGate.DEFAULT_COOLDOWN_MS * 2)
        assertFalse(
            allowed(consentAllowsAds = false, lastImpressionAtMs = last).allowsDisplay()
        )
    }

    @Test
    fun blocksWhenInterstitialIsNotLoaded() {
        assertFalse(allowed(loaded = false).allowsDisplay())
    }

    @Test
    fun blocksDuplicateDisplayWhileAlreadyShowing() {
        assertFalse(allowed(showing = true).allowsDisplay())
    }

    @Test
    fun allowsFirstImpressionWithoutCooldownHistory() {
        assertTrue(allowed(lastImpressionAtMs = null).allowsDisplay())
    }

    @Test
    fun blocksWithinCooldownWindow() {
        val last = now - InterstitialGate.DEFAULT_COOLDOWN_MS + 1
        assertFalse(allowed(lastImpressionAtMs = last).allowsDisplay())
    }

    @Test
    fun allowsExactlyAtCooldownBoundary() {
        val last = now - InterstitialGate.DEFAULT_COOLDOWN_MS
        assertTrue(allowed(lastImpressionAtMs = last).allowsDisplay())
    }

    @Test
    fun allowsAfterCooldownWindow() {
        val last = now - (InterstitialGate.DEFAULT_COOLDOWN_MS * 2)
        assertTrue(allowed(lastImpressionAtMs = last).allowsDisplay())
    }

    @Test
    fun blocksWhenClockMovedBackwards() {
        assertFalse(allowed(lastImpressionAtMs = now + 1_000L).allowsDisplay())
    }

    @Test
    fun blockingReasonsIsEmptyWhenDisplayIsAllowed() {
        assertTrue(allowed().blockingReasons().isEmpty())
    }

    @Test
    fun blockingReasonsIdentifyEveryCondition() {
        assertEquals(
            listOf(
                InterstitialBlockReason.AUDIO_PLAYBACK_ACTIVE,
                InterstitialBlockReason.VIDEO_PLAYER_OPEN,
                InterstitialBlockReason.VIDEO_PLAYING,
                InterstitialBlockReason.ACTIVITY_NOT_RESUMED,
                InterstitialBlockReason.SDK_NOT_INITIALIZED,
                InterstitialBlockReason.CONSENT_NOT_GRANTED_OR_UNKNOWN,
                InterstitialBlockReason.INTERSTITIAL_NOT_LOADED,
                InterstitialBlockReason.ANOTHER_AD_SHOWING,
                InterstitialBlockReason.COOLDOWN_NOT_ELAPSED
            ),
            allowed(
                audioPlaybackActive = true,
                videoPlayerOpen = true,
                videoPlaying = true,
                appResumed = false,
                initialized = false,
                consentAllowsAds = false,
                loaded = false,
                showing = true,
                lastImpressionAtMs = now - InterstitialGate.DEFAULT_COOLDOWN_MS + 1
            ).blockingReasons()
        )
    }

    @Test
    fun blockingReasonsDistinguishBackwardsClock() {
        assertEquals(
            listOf(InterstitialBlockReason.COOLDOWN_CLOCK_MOVED_BACKWARDS),
            allowed(lastImpressionAtMs = now + 1_000L).blockingReasons()
        )
    }
}
