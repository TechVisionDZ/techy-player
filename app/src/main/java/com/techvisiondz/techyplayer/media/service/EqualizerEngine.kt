package com.techvisiondz.techyplayer.media.service

import android.content.Context
import android.media.audiofx.Equalizer
import android.os.Bundle
import android.util.Log
import com.techvisiondz.techyplayer.media.PlaybackCommands

/**
 * Wraps Android's [Equalizer] effect for the audio session owned by
 * [PlaybackService]. The engine is created and released on the service's main
 * thread and never touches playback itself.
 *
 * Capabilities vary per device, so every call is defensive: unsupported
 * sessions simply report `supported = false` instead of affecting playback.
 */
class EqualizerEngine(context: Context) {

    private val preferences = (context.applicationContext ?: context)
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    private var equalizer: Equalizer? = null
    private var attachedSessionId: Int = 0
    private var presets: List<String> = emptyList()
    private var presetIndex: Int = PlaybackCommands.CUSTOM_PRESET
    private var minLevelMb: Int = 0
    private var maxLevelMb: Int = 0

    /**
     * Attaches the effect to a real audio session. Calling this again with the
     * same session is a no-op; a different session (for example after an output
     * route change) releases the previous effect first.
     */
    fun attach(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        if (audioSessionId == attachedSessionId && equalizer != null) return

        releaseEffect()
        attachedSessionId = audioSessionId

        runCatching {
            val effect = Equalizer(0, audioSessionId)
            equalizer = effect
            val range = effect.bandLevelRange
            minLevelMb = range[0].toInt()
            maxLevelMb = range[1].toInt()
            presets = (0 until effect.numberOfPresets.toInt()).mapNotNull { index ->
                runCatching { effect.getPresetName(index.toShort()) }.getOrNull()
            }
            applyPersistedSettings(effect)
        }.onFailure { error ->
            Log.w(TAG, "Equalizer is not available for this device", error)
            releaseEffect()
            attachedSessionId = 0
        }
    }

    fun setEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_ENABLED, enabled).apply()
        val effect = equalizer
        if (effect != null) {
            runCatching { effect.enabled = enabled }
                .onFailure { Log.w(TAG, "Unable to toggle equalizer", it) }
        }
    }

    fun setPreset(index: Int) {
        val effect = equalizer ?: return
        if (index !in presets.indices) return
        runCatching {
            effect.usePreset(index.toShort())
            presetIndex = index
            preferences.edit()
                .putString(KEY_PRESET_NAME, presets[index])
                .apply()
            persistBandLevels(effect)
        }.onFailure { Log.w(TAG, "Unable to apply equalizer preset", it) }
    }

    fun setBandLevel(bandIndex: Int, levelMb: Int) {
        val effect = equalizer ?: return
        if (bandIndex !in 0 until effect.numberOfBands.toInt()) return
        val clamped = levelMb.coerceIn(minLevelMb, maxLevelMb)
        runCatching {
            effect.setBandLevel(bandIndex.toShort(), clamped.toShort())
            // Manual tuning is no longer one of the device presets.
            presetIndex = PlaybackCommands.CUSTOM_PRESET
            preferences.edit().remove(KEY_PRESET_NAME).apply()
            persistBandLevels(effect)
        }.onFailure { Log.w(TAG, "Unable to change equalizer band", it) }
    }

    fun snapshot(): Bundle = buildSnapshot()

    fun release() {
        releaseEffect()
        attachedSessionId = 0
    }

    private fun applyPersistedSettings(effect: Equalizer) {
        val savedPreset = preferences.getString(KEY_PRESET_NAME, null)
        val savedPresetIndex = if (savedPreset != null) presets.indexOf(savedPreset) else -1
        val savedLevels = readBandLevels()

        if (savedPresetIndex >= 0) {
            runCatching { effect.usePreset(savedPresetIndex.toShort()) }
            presetIndex = savedPresetIndex
        } else if (savedLevels.isNotEmpty()) {
            for (band in 0 until effect.numberOfBands.toInt()) {
                val center = effect.getCenterFreq(band.toShort())
                val level = savedLevels[center] ?: continue
                runCatching {
                    effect.setBandLevel(band.toShort(), level.coerceIn(minLevelMb, maxLevelMb).toShort())
                }
            }
            presetIndex = PlaybackCommands.CUSTOM_PRESET
        } else {
            presetIndex = PlaybackCommands.CUSTOM_PRESET
        }

        val enabled = preferences.getBoolean(KEY_ENABLED, false)
        runCatching { effect.enabled = enabled }
            .onFailure { Log.w(TAG, "Unable to restore equalizer state", it) }
    }

    private fun buildSnapshot(): Bundle {
        val effect = equalizer
        val enabled = effect?.let { runCatching { it.enabled }.getOrDefault(false) }
            ?: preferences.getBoolean(KEY_ENABLED, false)

        val bundle = Bundle()
        bundle.putBoolean(PlaybackCommands.RESULT_ENABLED, enabled)

        if (effect == null) {
            bundle.putBoolean(PlaybackCommands.RESULT_SUPPORTED, false)
            return bundle
        }

        bundle.putBoolean(PlaybackCommands.RESULT_SUPPORTED, true)
        bundle.putInt(PlaybackCommands.RESULT_BAND_MIN_MB, minLevelMb)
        bundle.putInt(PlaybackCommands.RESULT_BAND_MAX_MB, maxLevelMb)
        bundle.putStringArrayList(PlaybackCommands.RESULT_PRESETS, ArrayList(presets))
        bundle.putInt(PlaybackCommands.RESULT_PRESET_INDEX, presetIndex)

        val bandCount = runCatching { effect.numberOfBands.toInt() }.getOrDefault(0)
        val centers = IntArray(bandCount)
        val levels = IntArray(bandCount)
        for (band in 0 until bandCount) {
            centers[band] = runCatching { effect.getCenterFreq(band.toShort()) }.getOrDefault(0)
            levels[band] = runCatching { effect.getBandLevel(band.toShort()).toInt() }.getOrDefault(0)
        }
        bundle.putIntArray(PlaybackCommands.RESULT_BAND_CENTERS_MHZ, centers)
        bundle.putIntArray(PlaybackCommands.RESULT_BAND_LEVELS_MB, levels)
        return bundle
    }

    private fun persistBandLevels(effect: Equalizer) {
        val values = (0 until effect.numberOfBands.toInt()).joinToString(LEVEL_SEPARATOR) { band ->
            val center = effect.getCenterFreq(band.toShort())
            val level = effect.getBandLevel(band.toShort()).toInt()
            "$center:$level"
        }
        preferences.edit().putString(KEY_BAND_LEVELS, values).apply()
    }

    private fun readBandLevels(): Map<Int, Int> =
        preferences.getString(KEY_BAND_LEVELS, null)
            ?.split(LEVEL_SEPARATOR)
            ?.mapNotNull { entry ->
                val parts = entry.split(':')
                val center = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
                val level = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
                center to level
            }
            ?.toMap()
            .orEmpty()

    private fun releaseEffect() {
        equalizer?.let { effect ->
            runCatching { effect.enabled = false }
            runCatching { effect.release() }
                .onFailure { Log.w(TAG, "Unable to release equalizer", it) }
        }
        equalizer = null
        presets = emptyList()
    }

    private companion object {
        const val TAG = "EqualizerEngine"
        const val PREFERENCES_NAME = "techy_player_equalizer"
        const val KEY_ENABLED = "enabled"
        const val KEY_PRESET_NAME = "preset_name"
        const val KEY_BAND_LEVELS = "band_levels"
        const val LEVEL_SEPARATOR = ","
    }
}
