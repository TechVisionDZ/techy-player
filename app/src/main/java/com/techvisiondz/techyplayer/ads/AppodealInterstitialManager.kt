package com.techvisiondz.techyplayer.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import com.appodeal.ads.Appodeal
import com.appodeal.ads.InterstitialCallbacks
import com.appodeal.ads.initializing.ApdInitializationError
import com.appodeal.ads.utils.Log as AppodealLog
import com.appodeal.consent.ConsentDebugGeography
import com.appodeal.consent.ConsentDebugSettings
import com.appodeal.consent.ConsentInfoUpdateCallback
import com.appodeal.consent.ConsentManager
import com.appodeal.consent.ConsentManagerError
import com.appodeal.consent.ConsentUpdateRequestParameters
import com.appodeal.consent.OnConsentFormDismissedListener
import com.techvisiondz.techyplayer.BuildConfig
import java.lang.ref.WeakReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Isolated Appodeal interstitial coordinator.
 *
 * Responsibilities:
 *  - initialize Appodeal once per application process (Appodeal-mediated, interstitial-only);
 *  - request consent info update and present Stack Consent Manager (UMP) forms when required;
 *  - track the currently resumed Activity without leaking it;
 *  - apply consent, availability, cooldown and duplicate-display guards;
 *  - survive missing keys, failed initialization, failed loads and failed shows.
 *
 * Playback services and ViewModels never call this object. It is only invoked
 * from the UI layer after an explicit playback exit.
 */
object AppodealInterstitialManager {

    private const val TAG = "AppodealInterstitials"
    private const val PREFS_NAME = "techy_player_ads"
    private const val KEY_LAST_IMPRESSION_MS = "last_interstitial_impression_ms"
    private const val COOLDOWN_MS = InterstitialGate.DEFAULT_COOLDOWN_MS

    private val lock = Any()

    private enum class InitializationState { NOT_STARTED, INITIALIZING, READY, FAILED }

    private var initializationState = InitializationState.NOT_STARTED
    private var applicationContext: Context? = null
    private var lifecycleCallbacksRegistered = false
    private var resumedActivityRef: WeakReference<Activity>? = null
    private var lastImpressionAtMs: Long? = null
    private var interstitialLoaded = false
    private var interstitialShowing = false

    private val _privacyOptionsAvailability =
        MutableStateFlow(PrivacyOptionsAvailability.UNKNOWN)
    val privacyOptionsAvailability: StateFlow<PrivacyOptionsAvailability> =
        _privacyOptionsAvailability.asStateFlow()

    private val lifecycleCallbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
        override fun onActivityStarted(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        override fun onActivityStopped(activity: Activity) = Unit

        override fun onActivityResumed(activity: Activity) {
            synchronized(lock) {
                resumedActivityRef = WeakReference(activity)
            }
            refreshPrivacyOptionsAvailability()
        }

        override fun onActivityPaused(activity: Activity) {
            synchronized(lock) {
                if (resumedActivityRef?.get() === activity) {
                    resumedActivityRef = null
                }
            }
        }

        override fun onActivityDestroyed(activity: Activity) {
            synchronized(lock) {
                if (resumedActivityRef?.get() === activity) {
                    resumedActivityRef = null
                }
            }
        }
    }

    private val interstitialCallbacks = object : InterstitialCallbacks {
        override fun onInterstitialLoaded(isPrecache: Boolean) {
            synchronized(lock) { interstitialLoaded = true }
        }

        override fun onInterstitialFailedToLoad() {
            synchronized(lock) { interstitialLoaded = false }
        }

        override fun onInterstitialShown() {
            synchronized(lock) { interstitialLoaded = false }
        }

        override fun onInterstitialShowFailed() {
            synchronized(lock) {
                interstitialShowing = false
                interstitialLoaded = safeIsLoaded()
            }
        }

        override fun onInterstitialClicked() = Unit

        override fun onInterstitialClosed() {
            synchronized(lock) {
                interstitialShowing = false
                interstitialLoaded = safeIsLoaded()
            }
        }

        override fun onInterstitialExpired() {
            synchronized(lock) { interstitialLoaded = false }
        }
    }

    /**
     * Configures test geography for verifying GDPR/EEA and CCPA/US consent flows.
     * Active ONLY when BuildConfig.DEBUG is true.
     */
    fun setDebugGeography(
        geography: ConsentDebugGeography?,
        testDeviceIds: List<String> = emptyList()
    ) {
        if (BuildConfig.DEBUG) {
            runCatching {
                ConsentManager.debugSettings = geography?.let {
                    ConsentDebugSettings(geography = it, testDeviceIds = testDeviceIds)
                }
            }
        }
    }

    /**
     * Initializes the SDK once per process. Safe to call from every
     * Activity.onCreate (configuration changes and locale recreation included).
     */
    fun initialize(activity: Activity) {
        val appContext = activity.applicationContext
        val appKey = BuildConfig.APPODEAL_APP_KEY.trim()

        synchronized(lock) {
            if (applicationContext == null) {
                applicationContext = appContext
                lastImpressionAtMs = readLastImpression(appContext)
            }
            if (!lifecycleCallbacksRegistered) {
                (appContext as? Application)?.registerActivityLifecycleCallbacks(lifecycleCallbacks)
                lifecycleCallbacksRegistered = true
            }
            if (appKey.isEmpty()) {
                initializationState = InitializationState.FAILED
                return
            }
            if (initializationState != InitializationState.NOT_STARTED) return
            initializationState = InitializationState.INITIALIZING
        }

        runCatching {
            if (BuildConfig.DEBUG) {
                // Development builds only: never request test traffic from a release.
                Appodeal.setTesting(true)
            }
            // Never enable SDK verbose logging: it could print build-time credentials.
            Appodeal.setLogLevel(AppodealLog.LogLevel.none)
            Appodeal.setInterstitialCallbacks(interstitialCallbacks)

            val params = ConsentUpdateRequestParameters(
                activity = activity,
                key = appKey,
                tagForUnderAgeOfConsent = false,
                sdk = "Appodeal",
                sdkVersion = Appodeal.getVersion()
            )

            ConsentManager.requestConsentInfoUpdate(
                parameters = params,
                callback = object : ConsentInfoUpdateCallback {
                    override fun onUpdated() {
                        refreshPrivacyOptionsAvailability()
                        if (activity.isFinishing || activity.isDestroyed) {
                            startAppodealSdk(activity, appKey)
                            return
                        }
                        ConsentManager.loadAndShowConsentFormIfRequired(
                            activity = activity,
                            dismissedListener = object : OnConsentFormDismissedListener {
                                override fun onConsentFormDismissed(error: ConsentManagerError?) {
                                    refreshPrivacyOptionsAvailability()
                                    startAppodealSdk(activity, appKey)
                                }
                            }
                        )
                    }

                    override fun onFailed(error: ConsentManagerError) {
                        Log.w(TAG, "Consent info update failed: ${error.message}")
                        refreshPrivacyOptionsAvailability()
                        startAppodealSdk(activity, appKey)
                    }
                }
            )
        }.onFailure { error ->
            Log.w(TAG, "Appodeal initialization failed", error)
            synchronized(lock) {
                initializationState = InitializationState.FAILED
                interstitialLoaded = false
            }
        }
    }

    private fun startAppodealSdk(activity: Activity, appKey: String) {
        runCatching {
            Appodeal.initialize(
                activity,
                appKey,
                Appodeal.INTERSTITIAL
            ) { errors: List<ApdInitializationError>? ->
                onInitializationFinished(errors)
            }
        }.onFailure { error ->
            Log.w(TAG, "Appodeal SDK initialization failed", error)
            synchronized(lock) {
                initializationState = InitializationState.FAILED
                interstitialLoaded = false
            }
        }
    }

    private fun onInitializationFinished(errors: List<ApdInitializationError>?) {
        val sdkReady = runCatching { Appodeal.isInitialized(Appodeal.INTERSTITIAL) }
            .getOrDefault(false)
        val ready = errors.isNullOrEmpty() || sdkReady
        synchronized(lock) {
            initializationState = if (ready) {
                InitializationState.READY
            } else {
                InitializationState.FAILED
            }
            interstitialLoaded = ready && safeIsLoaded()
        }
        refreshPrivacyOptionsAvailability()
        if (!errors.isNullOrEmpty()) {
            Log.w(TAG, "Appodeal initialization finished with ${errors.size} error(s)")
        }
    }

    /**
     * Considers showing an interstitial for an approved placement.
     *
     * Callers must pass the live playback state; this method refuses to show
     * while any audio or video playback is active or while the video player is
     * still open.
     */
    fun maybeShow(
        placement: InterstitialPlacement,
        audioPlaybackActive: Boolean,
        videoPlayerOpen: Boolean,
        videoPlaying: Boolean
    ) {
        val activity: Activity
        synchronized(lock) {
            val resumed = resumedActivityRef?.get()
            val initialized = initializationState == InitializationState.READY
            val now = System.currentTimeMillis()
            val gate = InterstitialGate(
                audioPlaybackActive = audioPlaybackActive,
                videoPlayerOpen = videoPlayerOpen,
                videoPlaying = videoPlaying,
                appResumed = resumed != null && !resumed.isFinishing && !resumed.isDestroyed,
                initialized = initialized,
                consentAllowsAds = initialized && safeCanShowAds(),
                loaded = initialized && safeIsLoaded(),
                showing = interstitialShowing,
                nowMs = now,
                lastImpressionAtMs = lastImpressionAtMs,
                cooldownMs = COOLDOWN_MS
            )
            if (resumed == null || !gate.allowsDisplay()) return
            interstitialShowing = true
            activity = resumed
        }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Requesting interstitial for $placement")
        }
        val shown = runCatching { Appodeal.show(activity, Appodeal.INTERSTITIAL) }
            .onFailure { error -> Log.w(TAG, "Interstitial display failed", error) }
            .getOrDefault(false)

        synchronized(lock) {
            if (shown) {
                val shownAt = System.currentTimeMillis()
                lastImpressionAtMs = shownAt
                writeLastImpression(shownAt)
                interstitialLoaded = false
                // interstitialShowing stays true until onInterstitialClosed /
                // onInterstitialShowFailed so duplicate requests are rejected.
            } else {
                interstitialShowing = false
                interstitialLoaded = safeIsLoaded()
            }
        }
    }

    private fun safeIsLoaded(): Boolean =
        runCatching { Appodeal.isLoaded(Appodeal.INTERSTITIAL) }.getOrDefault(false)

    private fun safeCanShowAds(): Boolean =
        runCatching { ConsentManager.canShowAds() }.getOrDefault(false)

    /**
     * Requests the SDK's own privacy options form. The SDK decides whether a
     * form is required; this wrapper only maps errors to a safe UI outcome.
     */
    fun showPrivacyOptions(
        activity: Activity,
        onFinished: (PrivacyOptionsOutcome) -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            onFinished(PrivacyOptionsOutcome.ERROR)
            return
        }
        val started = runCatching {
            ConsentManager.showPrivacyOptionsForm(
                activity,
                object : OnConsentFormDismissedListener {
                    override fun onConsentFormDismissed(error: ConsentManagerError?) {
                        refreshPrivacyOptionsAvailability()
                        onFinished(PrivacyOptionsPolicy.classifyOutcome(error))
                    }
                }
            )
        }
        started.onFailure { error ->
            Log.w(TAG, "Privacy options form failed to open", error)
            refreshPrivacyOptionsAvailability()
            onFinished(PrivacyOptionsOutcome.ERROR)
        }
    }

    private fun refreshPrivacyOptionsAvailability() {
        val availability = runCatching {
            PrivacyOptionsPolicy.availability(
                ConsentManager.getPrivacyOptionsRequirementStatus()
            )
        }.getOrDefault(PrivacyOptionsAvailability.UNKNOWN)
        _privacyOptionsAvailability.value = availability
    }

    private fun readLastImpression(context: Context): Long? = runCatching {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_LAST_IMPRESSION_MS)) return null
        prefs.getLong(KEY_LAST_IMPRESSION_MS, 0L).takeIf { it > 0L }
    }.getOrNull()

    private fun writeLastImpression(timestampMs: Long) {
        val context = synchronized(lock) { applicationContext } ?: return
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_IMPRESSION_MS, timestampMs)
                .apply()
        }
    }
}
