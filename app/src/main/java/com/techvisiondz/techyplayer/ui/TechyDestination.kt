package com.techvisiondz.techyplayer.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.techvisiondz.techyplayer.R

/** Primary tabs of the redesigned navigation bar. */
enum class TechyDestination(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int
) {
    HOME(R.string.nav_home, R.drawable.ic_home),
    MUSIC(R.string.nav_music, R.drawable.ic_music_note),
    VIDEOS(R.string.nav_videos, R.drawable.ic_video_library),
    SETTINGS(R.string.nav_settings, R.drawable.ic_settings)
}
