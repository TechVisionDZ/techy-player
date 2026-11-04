package com.techvisiondz.techyplayer

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Resources
import com.techvisiondz.techyplayer.data.AppPreferences
import com.techvisiondz.techyplayer.update.APKPureUpdateProvider
import com.techvisiondz.techyplayer.update.GooglePlayUpdateProvider
import com.techvisiondz.techyplayer.update.InstallerSourceDetector
import com.techvisiondz.techyplayer.update.RuStoreUpdateProvider
import com.techvisiondz.techyplayer.update.UpdateManager
import com.techvisiondz.techyplayer.update.UpdateState
import com.techvisiondz.techyplayer.update.UpdateStore
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateManagerTest {

    private val detector = InstallerSourceDetector()

    @Suppress("DEPRECATION")
    private class FakeContext : ContextWrapper(null) {
        private val prefs = HashMap<String, Any?>()
        private val sp = object : SharedPreferences {
            override fun getAll(): MutableMap<String, *> = prefs
            override fun getString(key: String?, defValue: String?): String? = (prefs[key] as? String) ?: defValue
            @Suppress("UNCHECKED_CAST")
            override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = (prefs[key] as? MutableSet<String>) ?: defValues
            override fun getInt(key: String?, defValue: Int): Int = (prefs[key] as? Int) ?: defValue
            override fun getLong(key: String?, defValue: Long): Long = (prefs[key] as? Long) ?: defValue
            override fun getFloat(key: String?, defValue: Float): Float = (prefs[key] as? Float) ?: defValue
            override fun getBoolean(key: String?, defValue: Boolean): Boolean = (prefs[key] as? Boolean) ?: defValue
            override fun contains(key: String?): Boolean = prefs.containsKey(key)
            override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
                override fun putString(key: String?, value: String?) = apply { if (key != null) if (value != null) prefs[key] = value else prefs.remove(key) }
                override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) if (values != null) prefs[key] = values else prefs.remove(key) }
                override fun putInt(key: String?, value: Int) = apply { if (key != null) prefs[key] = value }
                override fun putLong(key: String?, value: Long) = apply { if (key != null) prefs[key] = value }
                override fun putFloat(key: String?, value: Float) = apply { if (key != null) prefs[key] = value }
                override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) prefs[key] = value }
                override fun remove(key: String?) = apply { if (key != null) prefs.remove(key) }
                override fun clear() = apply { prefs.clear() }
                override fun commit(): Boolean = true
                override fun apply() {}
            }
            override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
            override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
        }

        private val fakeResources = object : Resources(null, null, null) {
            override fun getString(id: Int): String = "Installation source unknown. Please select your preferred update store above to check for updates."
        }

        override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = sp
        override fun getApplicationContext(): Context = this
        override fun getPackageName(): String = "com.techvisiondz.techyplayer"
        override fun getPackageManager(): PackageManager? = null
        override fun getResources(): Resources = fakeResources
    }

    @Test
    fun installerSourceDetector_mapsRecognizedPackages() {
        assertEquals(UpdateStore.GOOGLE_PLAY, detector.mapInstallerToStore("com.android.vending"))
        assertEquals(UpdateStore.RUSTORE, detector.mapInstallerToStore("ru.rustore.app"))
        assertEquals(UpdateStore.APK_PURE, detector.mapInstallerToStore("com.apkpure.aegon"))
    }

    @Test
    fun installerSourceDetector_mapsUnknownNullOrSideloadedToUnknown() {
        assertEquals(UpdateStore.UNKNOWN, detector.mapInstallerToStore(null))
        assertEquals(UpdateStore.UNKNOWN, detector.mapInstallerToStore("com.unknown.installer"))
        assertEquals(UpdateStore.UNKNOWN, detector.mapInstallerToStore("com.google.android.packageinstaller"))
        assertEquals(UpdateStore.UNKNOWN, detector.mapInstallerToStore("com.android.packageinstaller"))
    }

    @Test
    fun updateManager_manualOverrideAndReturnToAutomatic() {
        val context = FakeContext()
        val appPreferences = AppPreferences(context)
        val manager = UpdateManager(appPreferences, detector)

        // Default mode is Automatic
        assertEquals(UpdateStore.AUTOMATIC, manager.getPreferredStore())
        // Automatic mode with null/unknown installer resolves to UNKNOWN
        assertEquals(UpdateStore.UNKNOWN, manager.resolveActiveStore(context))

        // Manual override to Google Play
        manager.setPreferredStore(UpdateStore.GOOGLE_PLAY)
        assertEquals(UpdateStore.GOOGLE_PLAY, manager.getPreferredStore())
        assertEquals(UpdateStore.GOOGLE_PLAY, manager.resolveActiveStore(context))

        // Manual override to RuStore
        manager.setPreferredStore(UpdateStore.RUSTORE)
        assertEquals(UpdateStore.RUSTORE, manager.getPreferredStore())
        assertEquals(UpdateStore.RUSTORE, manager.resolveActiveStore(context))

        // Return to Automatic mode
        manager.setPreferredStore(UpdateStore.AUTOMATIC)
        assertEquals(UpdateStore.AUTOMATIC, manager.getPreferredStore())
        assertEquals(UpdateStore.UNKNOWN, manager.resolveActiveStore(context))
    }

    @Test
    fun updateManager_unknownSourceEmitsLocalizedUnsupportedState() = runBlocking {
        val context = FakeContext()
        val appPreferences = AppPreferences(context)
        val manager = UpdateManager(appPreferences, detector)

        val states = manager.checkUpdate(context).toList()

        assertEquals(2, states.size)
        assertEquals(UpdateState.Checking, states[0])
        assertTrue(states[1] is UpdateState.Unsupported)
        assertTrue((states[1] as UpdateState.Unsupported).reason.contains("unknown", ignoreCase = true))
    }

    @Test
    fun googlePlayProvider_returnsUnsupported() = runBlocking {
        val provider = GooglePlayUpdateProvider()
        assertEquals(UpdateStore.GOOGLE_PLAY, provider.store)

        val states = provider.checkUpdate(null).toList()
        assertEquals(2, states.size)
        assertEquals(UpdateState.Checking, states[0])
        assertTrue(states[1] is UpdateState.Unsupported)
    }

    @Test
    fun ruStoreProvider_returnsUnsupported() = runBlocking {
        val provider = RuStoreUpdateProvider()
        assertEquals(UpdateStore.RUSTORE, provider.store)

        val states = provider.checkUpdate(null).toList()
        assertEquals(2, states.size)
        assertEquals(UpdateState.Checking, states[0])
        assertTrue(states[1] is UpdateState.Unsupported)
    }

    @Test
    fun apkPureProvider_returnsUnsupported() = runBlocking {
        val provider = APKPureUpdateProvider()
        assertEquals(UpdateStore.APK_PURE, provider.store)

        val states = provider.checkUpdate(null).toList()
        assertEquals(2, states.size)
        assertEquals(UpdateState.Checking, states[0])
        assertTrue(states[1] is UpdateState.Unsupported)
    }
}
