package com.techvisiondz.techyplayer

import android.app.Application
import android.content.Context
import com.techvisiondz.techyplayer.data.AppPreferences
import com.techvisiondz.techyplayer.media.service.PlaybackNotifications

/**
 * Applies the saved in-app language to the application context so that
 * long-lived components (including the playback service notification) resolve
 * the same locale as the Compose UI.
 */
class TechyPlayerApplication : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppPreferences.wrapLocale(base))
    }

    override fun onCreate() {
        super.onCreate()
        PlaybackNotifications.ensureChannel(this)
    }
}
