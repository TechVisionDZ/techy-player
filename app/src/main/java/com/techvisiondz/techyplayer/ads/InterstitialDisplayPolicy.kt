package com.techvisiondz.techyplayer.ads

/** The only two situations in which an interstitial may be considered. */
enum class InterstitialPlacement {
    /** The user explicitly closed the full-screen video player. */
    VIDEO_SESSION_CLOSED,

    /** The user explicitly left the Now Playing screen while audio was paused or stopped. */
    NOW_PLAYING_EXITED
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

    companion object {
        /** Minimum time between two interstitial impressions. */
        const val DEFAULT_COOLDOWN_MS: Long = 3 * 60 * 1000L
    }
}
