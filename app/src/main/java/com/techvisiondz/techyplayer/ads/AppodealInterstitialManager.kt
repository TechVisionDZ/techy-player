package com.techvisiondz.techyplayer.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.security.NetworkSecurityPolicy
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
            debugDiagnostic {
                "interstitial callback onInterstitialLoaded: isPrecache=$isPrecache " +
                    "${stateSnapshot()} isLoaded=${safeIsLoaded()} " +
                    "isAutoCacheEnabled=${safeIsAutoCacheEnabled()} ${consentDiagnosticSnapshot()}"
            }
        }

        override fun onInterstitialFailedToLoad() {
            synchronized(lock) { interstitialLoaded = false }
            debugDiagnostic {
                "interstitial callback onInterstitialFailedToLoad: " +
                    "sdkErrorDetails=unavailable(callback has no error parameter) " +
                    "${stateSnapshot()} isLoaded=${safeIsLoaded()} " +
                    "isAutoCacheEnabled=${safeIsAutoCacheEnabled()} ${consentDiagnosticSnapshot()} " +
                    networkDiagnosticSnapshot()
            }
        }

        override fun onInterstitialShown() {
            synchronized(lock) { interstitialLoaded = false }
            debugDiagnostic {
                "interstitial callback onInterstitialShown: ${stateSnapshot()} " +
                    "isLoaded=${safeIsLoaded()} isAutoCacheEnabled=${safeIsAutoCacheEnabled()} " +
                    "${consentDiagnosticSnapshot()}"
            }
        }

        override fun onInterstitialShowFailed() {
            synchronized(lock) {
                interstitialShowing = false
                interstitialLoaded = safeIsLoaded()
            }
            debugDiagnostic {
                "interstitial callback onInterstitialShowFailed: " +
                    "sdkErrorDetails=unavailable(callback has no error parameter) " +
                    "${stateSnapshot()} isLoaded=${safeIsLoaded()} " +
                    "isAutoCacheEnabled=${safeIsAutoCacheEnabled()} ${consentDiagnosticSnapshot()} " +
                    networkDiagnosticSnapshot()
            }
        }

        override fun onInterstitialClicked() {
            debugDiagnostic { "interstitial callback onInterstitialClicked: ${stateSnapshot()}" }
        }

        override fun onInterstitialClosed() {
            synchronized(lock) {
                interstitialShowing = false
                interstitialLoaded = safeIsLoaded()
            }
            debugDiagnostic {
                "interstitial callback onInterstitialClosed: ${stateSnapshot()} " +
                    "isLoaded=${safeIsLoaded()} isAutoCacheEnabled=${safeIsAutoCacheEnabled()} " +
                    "${consentDiagnosticSnapshot()}"
            }
        }

        override fun onInterstitialExpired() {
            synchronized(lock) { interstitialLoaded = false }
            debugDiagnostic {
                "interstitial callback onInterstitialExpired: ${stateSnapshot()} " +
                    "isLoaded=${safeIsLoaded()} isAutoCacheEnabled=${safeIsAutoCacheEnabled()}"
            }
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

        debugDiagnostic {
            "initialize requested: appKeyPresent=${appKey.isNotEmpty()} " +
                "activityFinishing=${activity.isFinishing} activityDestroyed=${activity.isDestroyed} " +
                "sdkVersion=${runCatching { Appodeal.getVersion() }.getOrElse { "unavailable" }}"
        }

        var initOutcome = "started"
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
                initOutcome = "aborted_app_key_missing"
            } else if (initializationState != InitializationState.NOT_STARTED) {
                initOutcome = "skipped_already_${initializationState.name}"
            } else {
                initializationState = InitializationState.INITIALIZING
            }
        }

        if (initOutcome == "aborted_app_key_missing") {
            debugDiagnostic {
                "initialize aborted: appKeyPresent=false initializationState=FAILED"
            }
            return
        }
        if (initOutcome != "started") {
            debugDiagnostic {
                "initialize skipped: appKeyPresent=true initializationState=${initOutcome.removePrefix("skipped_")}"
            }
            return
        }

        debugDiagnostic {
            "initialize: SDK initialization flow started; initializationState=INITIALIZING; " +
                "testing=true sdkLogLevel=none; ${networkDiagnosticSnapshot()} " +
                consentDiagnosticSnapshot()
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

            debugDiagnostic {
                "ConsentManager.requestConsentInfoUpdate invoked; " +
                    consentDiagnosticSnapshot()
            }
            ConsentManager.requestConsentInfoUpdate(
                parameters = params,
                callback = object : ConsentInfoUpdateCallback {
                    override fun onUpdated() {
                        debugDiagnostic {
                            "Consent info update succeeded; ${consentDiagnosticSnapshot()} " +
                                "activityFinishing=${activity.isFinishing} " +
                                "activityDestroyed=${activity.isDestroyed}"
                        }
                        refreshPrivacyOptionsAvailability()
                        if (activity.isFinishing || activity.isDestroyed) {
                            debugDiagnostic {
                                "Consent form skipped because activity is finishing/destroyed; " +
                                    "starting Appodeal SDK without presenting form; " +
                                    consentDiagnosticSnapshot()
                            }
                            startAppodealSdk(activity, appKey)
                            return
                        }
                        debugDiagnostic {
                            "ConsentManager.loadAndShowConsentFormIfRequired invoked"
                        }
                        ConsentManager.loadAndShowConsentFormIfRequired(
                            activity = activity,
                            dismissedListener = object : OnConsentFormDismissedListener {
                                override fun onConsentFormDismissed(error: ConsentManagerError?) {
                                    debugDiagnostic {
                                        "Consent form dismissed: error=${consentErrorDetails(error)}; " +
                                            "${consentDiagnosticSnapshot()} " +
                                            "privacyOptionsAvailability=${_privacyOptionsAvailability.value}; " +
                                            "starting Appodeal SDK"
                                    }
                                    refreshPrivacyOptionsAvailability()
                                    startAppodealSdk(activity, appKey)
                                }
                            }
                        )
                    }

                    override fun onFailed(error: ConsentManagerError) {
                        Log.w(TAG, "Consent info update failed: ${error.message}")
                        debugDiagnostic {
                            "Consent info update failed: error=${consentErrorDetails(error)}; " +
                                "${consentDiagnosticSnapshot()}; continuing to Appodeal SDK initialization"
                        }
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
            debugDiagnostic {
                "initialize failed before Appodeal SDK callback: " +
                    "error=${error.javaClass.simpleName}: ${error.message}; " +
                    "${stateSnapshot()} appKeyPresent=true"
            }
        }
    }

    private fun startAppodealSdk(activity: Activity, appKey: String) {
        debugDiagnostic {
            "Appodeal.initialize invoked: adType=INTERSTITIAL appKeyPresent=${appKey.isNotEmpty()} " +
                "activityFinishing=${activity.isFinishing} activityDestroyed=${activity.isDestroyed} " +
                "${consentDiagnosticSnapshot()} ${networkDiagnosticSnapshot()}"
        }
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
            debugDiagnostic {
                "Appodeal SDK initialization threw before callback: " +
                    "error=${error.javaClass.simpleName}: ${error.message}; " +
                    "${stateSnapshot()} appKeyPresent=true"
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
        debugDiagnostic {
            val errorDetails = errors?.joinToString(prefix = "[", postfix = "]") { error ->
                runCatching { "${error::class.java.simpleName}: $error" }
                    .getOrElse { "unprintable:${error.javaClass.simpleName}" }
            } ?: "null"
            "Appodeal initialization callback completed: success=$ready " +
                "sdkInitialized=$sdkReady errorCount=${errors?.size ?: 0} errors=$errorDetails " +
                "${stateSnapshot()} isLoaded=${safeIsLoaded()} " +
                "isAutoCacheEnabled=${safeIsAutoCacheEnabled()} " +
                "${consentDiagnosticSnapshot()} " +
                "privacyOptionsAvailability=${_privacyOptionsAvailability.value} " +
                networkDiagnosticSnapshot()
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
        var activity: Activity? = null
        var blockedDiagnostic: String? = null
        var allowedDiagnostic: String? = null

        synchronized(lock) {
            val resumed = resumedActivityRef?.get()
            val initialized = initializationState == InitializationState.READY
            val canShowAds = safeCanShowAds()
            val loaded = safeIsLoaded()
            val now = System.currentTimeMillis()
            val gate = InterstitialGate(
                audioPlaybackActive = audioPlaybackActive,
                videoPlayerOpen = videoPlayerOpen,
                videoPlaying = videoPlaying,
                appResumed = resumed != null && !resumed.isFinishing && !resumed.isDestroyed,
                initialized = initialized,
                consentAllowsAds = initialized && canShowAds,
                loaded = initialized && loaded,
                showing = interstitialShowing,
                nowMs = now,
                lastImpressionAtMs = lastImpressionAtMs,
                cooldownMs = COOLDOWN_MS
            )
            val allowsDisplay = gate.allowsDisplay()
            if (resumed == null || !allowsDisplay) {
                if (BuildConfig.DEBUG) {
                    blockedDiagnostic = buildDisplayDiagnostic(
                        placement = placement,
                        gate = gate,
                        result = "BLOCKED",
                        resumed = resumed,
                        initialized = initialized,
                        canShowAds = canShowAds,
                        sdkLoaded = loaded
                    )
                }
            } else {
                interstitialShowing = true
                activity = resumed
                if (BuildConfig.DEBUG) {
                    allowedDiagnostic = buildDisplayDiagnostic(
                        placement = placement,
                        gate = gate,
                        result = "ALLOWED",
                        resumed = resumed,
                        initialized = initialized,
                        canShowAds = canShowAds,
                        sdkLoaded = loaded
                    )
                }
            }
        }

        blockedDiagnostic?.let { diagnostic ->
            debugDiagnostic { diagnostic }
            return
        }

        val targetActivity = activity ?: return
        allowedDiagnostic?.let { diagnostic -> debugDiagnostic { diagnostic } }

        var showError: Throwable? = null
        val shown = runCatching { Appodeal.show(targetActivity, Appodeal.INTERSTITIAL) }
            .onFailure { error ->
                showError = error
                Log.w(TAG, "Interstitial display failed", error)
            }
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
        debugDiagnostic {
            "maybeShow result: placement=$placement shown=$shown " +
                "showError=${showError?.let { "${it.javaClass.simpleName}: ${it.message}" } ?: "none"} " +
                "impressionRecorded=$shown ${stateSnapshot()} isLoaded=${safeIsLoaded()} " +
                "isAutoCacheEnabled=${safeIsAutoCacheEnabled()} ${consentDiagnosticSnapshot()} " +
                networkDiagnosticSnapshot()
        }
    }

    private fun buildDisplayDiagnostic(
        placement: InterstitialPlacement,
        gate: InterstitialGate,
        result: String,
        resumed: Activity?,
        initialized: Boolean,
        canShowAds: Boolean,
        sdkLoaded: Boolean
    ): String {
        val blockingReasons = gate.blockingReasons()
        val lastImpression = gate.lastImpressionAtMs
        val cooldownRemainingMs = when {
            lastImpression == null -> 0L
            gate.nowMs < lastImpression -> -1L
            else -> (gate.cooldownMs - (gate.nowMs - lastImpression)).coerceAtLeast(0L)
        }
        val activityState = when {
            resumed == null -> "none"
            resumed.isFinishing -> "finishing"
            resumed.isDestroyed -> "destroyed"
            else -> "resumed"
        }
        return "maybeShow $result placement=$placement blockingReasons=$blockingReasons " +
            "initialized=$initialized ${stateSnapshot()} " +
            "consentAllowsAds=${gate.consentAllowsAds} canShowAds=$canShowAds " +
            "${consentDiagnosticSnapshot()} " +
            "gateLoaded=${gate.loaded} sdkIsLoaded=$sdkLoaded " +
            "isAutoCacheEnabled=${safeIsAutoCacheEnabled()} " +
            "audioPlaybackActive=${gate.audioPlaybackActive} " +
            "videoPlayerOpen=${gate.videoPlayerOpen} videoPlaying=${gate.videoPlaying} " +
            "appResumed=${gate.appResumed} activityState=$activityState " +
            "showing=${gate.showing} lastImpressionAtMs=${lastImpression ?: "none"} " +
            "nowMs=${gate.nowMs} cooldownMs=${gate.cooldownMs} " +
            "cooldownRemainingMs=$cooldownRemainingMs " +
            networkDiagnosticSnapshot()
    }

    private fun safeIsLoaded(): Boolean =
        runCatching { Appodeal.isLoaded(Appodeal.INTERSTITIAL) }.getOrDefault(false)

    private fun safeCanShowAds(): Boolean =
        runCatching { ConsentManager.canShowAds() }.getOrDefault(false)

    private fun safeIsAutoCacheEnabled(): Boolean =
        runCatching { Appodeal.isAutoCacheEnabled(Appodeal.INTERSTITIAL) }.getOrDefault(false)

    /**
     * Requests the SDK's own privacy options form. The SDK decides whether a
     * form is required; this wrapper only maps errors to a safe UI outcome.
     */
    fun showPrivacyOptions(
        activity: Activity,
        onFinished: (PrivacyOptionsOutcome) -> Unit
    ) {
        debugDiagnostic {
            "Privacy options form requested; activityFinishing=${activity.isFinishing} " +
                "activityDestroyed=${activity.isDestroyed} ${consentDiagnosticSnapshot()} " +
                "privacyOptionsAvailability=${_privacyOptionsAvailability.value}"
        }
        if (activity.isFinishing || activity.isDestroyed) {
            debugDiagnostic {
                "Privacy options form skipped: activity is finishing/destroyed"
            }
            onFinished(PrivacyOptionsOutcome.ERROR)
            return
        }
        val started = runCatching {
            ConsentManager.showPrivacyOptionsForm(
                activity,
                object : OnConsentFormDismissedListener {
                    override fun onConsentFormDismissed(error: ConsentManagerError?) {
                        val outcome = PrivacyOptionsPolicy.classifyOutcome(error)
                        refreshPrivacyOptionsAvailability()
                        debugDiagnostic {
                            "Privacy options form dismissed: error=${consentErrorDetails(error)} " +
                                "outcome=$outcome ${consentDiagnosticSnapshot()} " +
                                "privacyOptionsAvailability=${_privacyOptionsAvailability.value}"
                        }
                        onFinished(outcome)
                    }
                }
            )
        }
        started.onFailure { error ->
            Log.w(TAG, "Privacy options form failed to open", error)
            refreshPrivacyOptionsAvailability()
            debugDiagnostic {
                "Privacy options form failed to open: " +
                    "error=${error.javaClass.simpleName}: ${error.message}; " +
                    "${consentDiagnosticSnapshot()}"
            }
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

    private inline fun debugDiagnostic(message: () -> String) {
        if (BuildConfig.DEBUG) {
            runCatching { Log.d(TAG, message()) }
        }
    }

    private fun stateSnapshot(): String = synchronized(lock) {
        "initializationState=$initializationState interstitialLoaded=$interstitialLoaded " +
            "interstitialShowing=$interstitialShowing"
    }

    private fun consentDiagnosticSnapshot(): String {
        val status = runCatching { ConsentManager.status.name }
            .getOrElse { "error:${it.javaClass.simpleName}" }
        val canShowAds = runCatching { ConsentManager.canShowAds() }
            .getOrElse { false }
        val privacyRequirement = runCatching {
            ConsentManager.getPrivacyOptionsRequirementStatus()?.name ?: "null"
        }.getOrElse { "error:${it.javaClass.simpleName}" }
        return "consentStatus=$status canShowAds=$canShowAds " +
            "consentBlocking=${!canShowAds} privacyOptionsRequirement=$privacyRequirement"
    }

    private fun consentErrorDetails(error: ConsentManagerError?): String =
        error?.let {
            runCatching { "${it::class.java.simpleName}: ${it.message ?: it.toString()}" }
                .getOrElse { it.javaClass.simpleName }
        } ?: "none"

    private fun networkDiagnosticSnapshot(): String {
        val context = synchronized(lock) { applicationContext }
        return runCatching {
            val cleartextPermitted =
                NetworkSecurityPolicy.getInstance().isCleartextTrafficPermitted()
            val connectivityManager =
                context?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val capabilities = connectivityManager?.activeNetwork?.let { network ->
                connectivityManager.getNetworkCapabilities(network)
            }
            val networkAvailable = capabilities
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            val networkValidated = capabilities
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
            "networkAvailable=$networkAvailable networkValidated=$networkValidated " +
                "cleartextTrafficPermitted=$cleartextPermitted"
        }.getOrElse {
            "networkDiagnostics=unavailable:${it.javaClass.simpleName}"
        }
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
