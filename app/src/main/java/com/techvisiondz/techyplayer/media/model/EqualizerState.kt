package com.techvisiondz.techyplayer.media.model

/** One equalizer band reported by the device audio effect. */
data class EqualizerBand(
    val index: Int,
    /** Center frequency in millihertz, as reported by [android.media.audiofx.Equalizer]. */
    val centerMhz: Int,
    val levelMb: Int
)

/**
 * Snapshot of the device equalizer. When [supported] is false the rest of the
 * fields are empty and the UI shows a graceful unavailable state.
 */
data class EqualizerState(
    val queried: Boolean = false,
    val supported: Boolean = false,
    val enabled: Boolean = false,
    val bands: List<EqualizerBand> = emptyList(),
    val presets: List<String> = emptyList(),
    val presetIndex: Int = -1,
    val minLevelMb: Int = -1500,
    val maxLevelMb: Int = 1500
)
