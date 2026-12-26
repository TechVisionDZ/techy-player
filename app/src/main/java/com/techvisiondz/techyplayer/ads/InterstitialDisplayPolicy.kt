package com.techvisiondz.techyplayer.ads

/** The only two situations in which an interstitial may be considered. */
enum class InterstitialPlacement {
    /** The user explicitly closed the full-screen video player. */
    VIDEO_SESSION_CLOSED,

    /** The user explicitly left the Now Playing screen while audio was paused or stopped. */
    NOW_PLAYING_EXITED
}

/** Machine-readable reason an interstitial gate condition blocked a display request. */
enum class InterstitialBlockReason {
    AUDIO_PLAYBACK_ACTIVE,
    VIDEO_PLAYER_OPEN,
    VIDEO_PLAYING,
    ACTIVITY_NOT_RESUMED,
    SDK_NOT_INITIALIZED,
    CONSENT_NOT_GRANTED_OR_UNKNOWN,
    INTERSTITIAL_NOT_LOADED,
    ANOTHER_AD_SHOWING,
    COOLDOWN_NOT_ELAPSED,
    COOLDOWN_CLOCK_MOVED_BACKWARDS
}

/**
 * Pure-JVM snapshot of every condition that must hold before an interstitial is
 * allowed to be displayed. Keeping the decision rule free of Android and SDK
 * types makes it directly unit-testable.
 */
data class InterstitialGate(
    val audioPlaybackActive: Boolean,
    val videoPlayerOpen: Boolean,
    val videoPlaying: Boolean,
    val appResumed: Boolean,
    val initialized: Boolean,
    val consentAllowsAds: Boolean,
    val loaded: Boolean,
    val showing: Boolean,
    val nowMs: Long,
    val lastImpressionAtMs: Long?,
    val cooldownMs: Long = DEFAULT_COOLDOWN_MS
) {
    fun allowsDisplay(): Boolean {
        if (audioPlaybackActive || videoPlayerOpen || videoPlaying) return false
        if (!appResumed || !initialized || !consentAllowsAds || !loaded || showing) return false
        val last = lastImpressionAtMs ?: return true
        // A clock moved backwards must never shorten the cooldown.
        if (nowMs < last) return false
        return nowMs - last >= cooldownMs.coerceAtLeast(0L)
    }

    /**
     * Diagnostic-only mirror of [allowsDisplay]. Returns every condition that
     * currently blocks display so debug logs can identify the exact blocker.
     */
    fun blockingReasons(): List<InterstitialBlockReason> = buildList {
        if (audioPlaybackActive) add(InterstitialBlockReason.AUDIO_PLAYBACK_ACTIVE)
        if (videoPlayerOpen) add(InterstitialBlockReason.VIDEO_PLAYER_OPEN)
        if (videoPlaying) add(InterstitialBlockReason.VIDEO_PLAYING)
        if (!appResumed) add(InterstitialBlockReason.ACTIVITY_NOT_RESUMED)
        if (!initialized) add(InterstitialBlockReason.SDK_NOT_INITIALIZED)
        if (!consentAllowsAds) add(InterstitialBlockReason.CONSENT_NOT_GRANTED_OR_UNKNOWN)
        if (!loaded) add(InterstitialBlockReason.INTERSTITIAL_NOT_LOADED)
        if (showing) add(InterstitialBlockReason.ANOTHER_AD_SHOWING)
        val last = lastImpressionAtMs ?: return@buildList
        if (nowMs < last) {
            add(InterstitialBlockReason.COOLDOWN_CLOCK_MOVED_BACKWARDS)
        } else if (nowMs - last < cooldownMs.coerceAtLeast(0L)) {
            add(InterstitialBlockReason.COOLDOWN_NOT_ELAPSED)
        }
    }

    companion object {
        /** Minimum time between two interstitial impressions. */
        const val DEFAULT_COOLDOWN_MS: Long = 3 * 60 * 1000L
    }
}
