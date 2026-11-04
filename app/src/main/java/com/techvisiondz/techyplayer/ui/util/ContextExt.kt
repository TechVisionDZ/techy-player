package com.techvisiondz.techyplayer.ui.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/** Finds the hosting Activity from a Compose LocalContext. */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
