package com.techvisiondz.techyplayer

import android.content.Context
import androidx.activity.ComponentActivity
import com.techvisiondz.techyplayer.data.AppPreferences

/**
 * Applies the in-app language to the Activity before its resources are loaded.
 * Changing the language saves the preference and recreates the Activity, which
 * makes this the single place where locale wrapping happens.
 */
open class BaseActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppPreferences.wrapLocale(newBase))
    }
}
