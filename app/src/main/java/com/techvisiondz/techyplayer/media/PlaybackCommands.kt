package com.techvisiondz.techyplayer.media

/**
 * Custom Media3 session commands used by the UI layer.
 *
 * The service owns the ExoPlayer instance, its audio session and the sleep
 * timer. Controllers talk to those features through the same MediaSession they
 * already use for playback, so no second player or binder is introduced.
 */
object PlaybackCommands {

    const val EQUALIZER_QUERY = "com.techvisiondz.techyplayer.command.EQUALIZER_QUERY"
    const val EQUALIZER_SET_ENABLED = "com.techvisiondz.techyplayer.command.EQUALIZER_SET_ENABLED"
    const val EQUALIZER_SET_BAND = "com.techvisiondz.techyplayer.command.EQUALIZER_SET_BAND"
    const val EQUALIZER_SET_PRESET = "com.techvisiondz.techyplayer.command.EQUALIZER_SET_PRESET"

    const val SLEEP_TIMER_SET = "com.techvisiondz.techyplayer.command.SLEEP_TIMER_SET"
    const val SLEEP_TIMER_CANCEL = "com.techvisiondz.techyplayer.command.SLEEP_TIMER_CANCEL"

    const val ARG_ENABLED = "enabled"
    const val ARG_BAND_INDEX = "band_index"
    const val ARG_BAND_LEVEL_MB = "band_level_mb"
    const val ARG_PRESET_INDEX = "preset_index"
    const val ARG_DURATION_MS = "duration_ms"

    const val RESULT_SUPPORTED = "supported"
    const val RESULT_ENABLED = "enabled"
    const val RESULT_BAND_CENTERS_MHZ = "band_centers_mhz"
    const val RESULT_BAND_LEVELS_MB = "band_levels_mb"
    const val RESULT_BAND_MIN_MB = "band_min_mb"
    const val RESULT_BAND_MAX_MB = "band_max_mb"
    const val RESULT_PRESETS = "presets"
    const val RESULT_PRESET_INDEX = "preset_index"

    const val CUSTOM_PRESET = -1

    val sessionCommands: List<String> = listOf(
        EQUALIZER_QUERY,
        EQUALIZER_SET_ENABLED,
        EQUALIZER_SET_BAND,
        EQUALIZER_SET_PRESET,
        SLEEP_TIMER_SET,
        SLEEP_TIMER_CANCEL
    )
}
