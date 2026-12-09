package com.techvisiondz.techyplayer.data

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import com.techvisiondz.techyplayer.media.model.VideoAspectRatio
import java.util.Locale

enum class LanguageMode {
    SYSTEM,
    ENGLISH,
    ARABIC,
    FRENCH,
    RUSSIAN
}

/**
 * Simple appearance preference. This is not the removed v1.1 themes system: it
 * only chooses which of the two built-in Techy Blue palettes is used.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

/**
 * Small, local-only preference store. Everything the Settings screen exposes is
 * backed by a real value here; no placeholder switches are used.
 *
 * v1.2.0 removes the former theme system: the app has one unified visual
 * identity, so no appearance preference is persisted any more.
 */
class AppPreferences(context: Context) {

    private val appContext = context.applicationContext ?: context

    private val preferences = appContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var languageMode: LanguageMode
        get() = preferences.getString(KEY_LANGUAGE, null)
            ?.let { value -> LanguageMode.entries.firstOrNull { it.name == value } }
            ?: LanguageMode.SYSTEM
        set(value) = preferences.edit().putString(KEY_LANGUAGE, value.name).apply()

    var themeMode: ThemeMode
        get() = preferences.getString(KEY_APPEARANCE_MODE, null)
            ?.let { value -> ThemeMode.entries.firstOrNull { it.name == value } }
            ?: ThemeMode.SYSTEM
        set(value) = preferences.edit().putString(KEY_APPEARANCE_MODE, value.name).apply()

    var shuffleEnabled: Boolean
        get() = preferences.getBoolean(KEY_SHUFFLE, false)
        set(value) = preferences.edit().putBoolean(KEY_SHUFFLE, value).apply()

    var repeatMode: RepeatMode
        get() = preferences.getString(KEY_REPEAT, null)
            ?.let { value -> RepeatMode.entries.firstOrNull { it.name == value } }
            ?: RepeatMode.OFF
        set(value) = preferences.edit().putString(KEY_REPEAT, value.name).apply()

    // region Audio favorites

    fun favoriteIds(): Set<String> =
        preferences.getStringSet(KEY_FAVORITES, emptySet()).orEmpty().toSet()

    fun isFavorite(trackId: String): Boolean = favoriteIds().contains(trackId)

    fun toggleFavorite(trackId: String): Set<String> {
        val favorites = favoriteIds().toMutableSet()
        if (!favorites.add(trackId)) favorites.remove(trackId)
        preferences.edit().putStringSet(KEY_FAVORITES, favorites).apply()
        return favorites
    }

    fun clearFavorites() {
        preferences.edit().remove(KEY_FAVORITES).apply()
    }

    // endregion

    // region Video favorites

    fun videoFavoriteIds(): Set<String> =
        preferences.getStringSet(KEY_VIDEO_FAVORITES, emptySet()).orEmpty().toSet()

    fun toggleVideoFavorite(videoId: Long): Set<String> {
        val favorites = videoFavoriteIds().toMutableSet()
        if (!favorites.add(videoId.toString())) favorites.remove(videoId.toString())
        preferences.edit().putStringSet(KEY_VIDEO_FAVORITES, favorites).apply()
        return favorites
    }

    // endregion

    /**
     * Removes preference keys left behind by features that no longer exist
     * (the v1.1 theme system). Safe to call on every start.
     */
    fun cleanupLegacyPreferences() {
        val editor = preferences.edit()
        if (preferences.contains(KEY_LEGACY_THEME)) {
            editor.remove(KEY_LEGACY_THEME)
        }
        editor.apply()
    }

    fun recentTrackIds(): List<String> =
        preferences.getString(KEY_RECENT, null)
            ?.split(SEPARATOR)
            ?.filter { it.isNotBlank() }
            .orEmpty()

    /**
     * Records a played track at the front of the history and keeps the list
     * bounded so the Home dashboard stays snappy.
     */
    fun recordPlayed(trackId: String): List<String> {
        val current = recentTrackIds()
        if (current.firstOrNull() == trackId) return current
        val updated = (listOf(trackId) + current.filterNot { it == trackId })
            .take(MAX_RECENT_TRACKS)
        preferences.edit().putString(KEY_RECENT, updated.joinToString(SEPARATOR)).apply()
        return updated
    }

    // region Video player preferences

    var videoPlaybackSpeed: Float
        get() = preferences.getFloat(KEY_VIDEO_SPEED, 1f)
            .coerceIn(MIN_VIDEO_SPEED, MAX_VIDEO_SPEED)
        set(value) = preferences.edit()
            .putFloat(KEY_VIDEO_SPEED, value.coerceIn(MIN_VIDEO_SPEED, MAX_VIDEO_SPEED))
            .apply()

    var videoGesturesEnabled: Boolean
        get() = preferences.getBoolean(KEY_VIDEO_GESTURES, true)
        set(value) = preferences.edit().putBoolean(KEY_VIDEO_GESTURES, value).apply()

    var videoAspectRatio: VideoAspectRatio
        get() = preferences.getString(KEY_VIDEO_ASPECT, null)
            ?.let { value -> VideoAspectRatio.entries.firstOrNull { it.name == value } }
            ?: VideoAspectRatio.FIT
        set(value) = preferences.edit().putString(KEY_VIDEO_ASPECT, value.name).apply()

    fun videoPosition(videoId: Long): Long =
        preferences.getLong(KEY_VIDEO_POSITION_PREFIX + videoId, 0L).coerceAtLeast(0L)

    fun setVideoPosition(videoId: Long, positionMs: Long) {
        if (positionMs <= 0L) {
            clearVideoPosition(videoId)
        } else {
            preferences.edit()
                .putLong(KEY_VIDEO_POSITION_PREFIX + videoId, positionMs)
                .apply()
        }
    }

    fun clearVideoPosition(videoId: Long) {
        preferences.edit().remove(KEY_VIDEO_POSITION_PREFIX + videoId).apply()
    }

    // endregion

    companion object {
        private const val PREFERENCES_NAME = "techy_player_preferences"
        private const val KEY_LANGUAGE = "language_mode"
        private const val KEY_APPEARANCE_MODE = "appearance_mode"
        private const val KEY_SHUFFLE = "shuffle_enabled"
        private const val KEY_REPEAT = "repeat_mode"
        private const val KEY_FAVORITES = "favorite_track_ids"
        private const val KEY_VIDEO_FAVORITES = "favorite_video_ids"
        private const val KEY_RECENT = "recent_track_ids"
        private const val KEY_VIDEO_SPEED = "video_playback_speed"
        private const val KEY_VIDEO_GESTURES = "video_gestures_enabled"
        private const val KEY_VIDEO_ASPECT = "video_aspect_ratio"
        private const val KEY_VIDEO_POSITION_PREFIX = "video_position_"
        private const val SEPARATOR = "|"
        private const val MAX_RECENT_TRACKS = 12
        private const val MIN_VIDEO_SPEED = 0.25f
        private const val MAX_VIDEO_SPEED = 4f

        /** Legacy key removed with the themes system; cleaned up on next start. */
        private const val KEY_LEGACY_THEME = "theme_mode"

        /**
         * Applies the saved in-app language to an Activity base context. Using
         * this in [android.content.ContextWrapper.attachBaseContext] keeps the
         * layout direction (RTL/LTR) and string resources correct on every
         * supported API level without adding an AppCompat dependency.
         */
        fun wrapLocale(context: Context): Context {
            val mode = AppPreferences(context).languageMode
            if (mode == LanguageMode.SYSTEM) {
                Locale.setDefault(systemLocale())
                return context
            }

            val tag = when (mode) {
                LanguageMode.ARABIC -> "ar"
                LanguageMode.FRENCH -> "fr"
                LanguageMode.RUSSIAN -> "ru"
                else -> "en"
            }
            val locale = Locale.forLanguageTag(tag)
            Locale.setDefault(locale)
            val configuration = Configuration(context.resources.configuration).apply {
                setLocale(locale)
                setLayoutDirection(locale)
            }
            return context.createConfigurationContext(configuration)
        }

        private fun systemLocale(): Locale {
            val configuration = Resources.getSystem().configuration
            val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                configuration.locales[0]
            } else {
                @Suppress("DEPRECATION")
                configuration.locale
            }
            return locale ?: Locale.getDefault()
        }
    }
}
