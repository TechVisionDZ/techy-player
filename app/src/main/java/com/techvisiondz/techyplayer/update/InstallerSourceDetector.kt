package com.techvisiondz.techyplayer.update

import android.content.Context
import android.os.Build

class InstallerSourceDetector {

    fun detectInstallerPackage(context: Context?): String? {
        if (context == null) return null
        return try {
            val packageManager = context.packageManager ?: return null
            val packageName = context.packageName ?: return null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                packageManager.getInstallSourceInfo(packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                packageManager.getInstallerPackageName(packageName)
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun mapInstallerToStore(installerPackageName: String?): UpdateStore {
        return when (installerPackageName) {
            "com.android.vending" -> UpdateStore.GOOGLE_PLAY
            "ru.rustore.app" -> UpdateStore.RUSTORE
            "com.apkpure.aegon" -> UpdateStore.APK_PURE
            else -> UpdateStore.UNKNOWN
        }
    }
}
