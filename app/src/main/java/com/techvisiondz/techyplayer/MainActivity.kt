package com.techvisiondz.techyplayer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.appodeal.consent.ConsentDebugGeography
import com.techvisiondz.techyplayer.ads.AppodealInterstitialManager
import com.techvisiondz.techyplayer.data.AppPreferences
import com.techvisiondz.techyplayer.data.ThemeMode
import com.techvisiondz.techyplayer.media.viewmodel.LyricsViewModel
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoPlayerViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.TechyPlayerApp
import com.techvisiondz.techyplayer.ui.theme.TechyPlayerTheme

class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (BuildConfig.DEBUG) {
            when (intent?.getStringExtra("debug_geography")) {
                "EEA" -> AppodealInterstitialManager.setDebugGeography(ConsentDebugGeography.EEA)
                "REGULATED_US_STATE" -> AppodealInterstitialManager.setDebugGeography(ConsentDebugGeography.REGULATED_US_STATE)
                "OTHER" -> AppodealInterstitialManager.setDebugGeography(ConsentDebugGeography.OTHER)
            }
        }
        // Initializes once per application process; no-op when already initialized.
        AppodealInterstitialManager.initialize(this)
        setContent {
            val playbackViewModel: PlaybackViewModel = viewModel()
            val videoViewModel: VideoViewModel = viewModel()
            val videoPlayerViewModel: VideoPlayerViewModel = viewModel()
            val lyricsViewModel: LyricsViewModel = viewModel()
            val preferences = remember { AppPreferences(this) }
            var languageMode by remember { mutableStateOf(preferences.languageMode) }
            var themeMode by remember { mutableStateOf(preferences.themeMode) }

            val audioPermission = remember { audioPermissionForCurrentApi() }
            val videoPermission = remember { videoPermissionForCurrentApi() }
            val notificationPermission = remember { notificationPermissionForCurrentApi() }

            var hasAudioPermission by remember {
                mutableStateOf(isPermissionGranted(audioPermission))
            }
            var audioPermissionDenied by rememberSaveable { mutableStateOf(false) }
            var audioRequestStarted by rememberSaveable { mutableStateOf(false) }

            var hasVideoPermission by remember {
                mutableStateOf(isPermissionGranted(videoPermission))
            }
            var videoPermissionDenied by rememberSaveable { mutableStateOf(false) }

            var hasNotificationPermission by remember {
                mutableStateOf(
                    notificationPermission == null || isPermissionGranted(notificationPermission)
                )
            }
            var notificationRequestStarted by rememberSaveable { mutableStateOf(false) }

            val audioPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasAudioPermission = granted
                audioPermissionDenied = !granted
            }
            val videoPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasVideoPermission = granted
                videoPermissionDenied = !granted
            }
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasNotificationPermission = granted
            }

            DisposableEffect(Unit) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        val audioGranted = isPermissionGranted(audioPermission)
                        hasAudioPermission = audioGranted
                        if (audioGranted) audioPermissionDenied = false

                        val videoGranted = isPermissionGranted(videoPermission)
                        hasVideoPermission = videoGranted
                        if (videoGranted) videoPermissionDenied = false

                        hasNotificationPermission = notificationPermission == null ||
                            isPermissionGranted(notificationPermission)
                    }
                }
                lifecycle.addObserver(observer)
                onDispose { lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(hasAudioPermission) {
                if (hasAudioPermission) {
                    playbackViewModel.loadTracks()
                } else if (!audioRequestStarted) {
                    audioRequestStarted = true
                    audioPermissionLauncher.launch(audioPermission)
                }
            }

            LaunchedEffect(hasAudioPermission, hasNotificationPermission) {
                if (hasAudioPermission && !hasNotificationPermission &&
                    !notificationRequestStarted
                ) {
                    notificationPermission?.let { permission ->
                        notificationRequestStarted = true
                        notificationPermissionLauncher.launch(permission)
                    }
                }
            }

            LaunchedEffect(hasVideoPermission) {
                if (hasVideoPermission) {
                    videoViewModel.loadVideos()
                }
            }

            LaunchedEffect(Unit) {
                // Clean up the preference key left behind by the removed themes system.
                preferences.cleanupLegacyPreferences()
            }

            TechyPlayerTheme(themeMode = themeMode) {
                TechyPlayerApp(
                    playbackViewModel = playbackViewModel,
                    videoViewModel = videoViewModel,
                    videoPlayerViewModel = videoPlayerViewModel,
                    lyricsViewModel = lyricsViewModel,
                    hasAudioPermission = hasAudioPermission,
                    audioPermissionDenied = audioPermissionDenied,
                    hasVideoPermission = hasVideoPermission,
                    videoPermissionDenied = videoPermissionDenied,
                    hasNotificationPermission = hasNotificationPermission,
                    onRequestAudioPermission = {
                        audioPermissionDenied = false
                        audioPermissionLauncher.launch(audioPermission)
                    },
                    onRequestVideoPermission = {
                        videoPermissionDenied = false
                        videoPermissionLauncher.launch(videoPermission)
                    },
                    onRequestNotificationPermission = {
                        notificationPermission?.let { permission ->
                            notificationPermissionLauncher.launch(permission)
                        }
                    },
                    onOpenAppSettings = ::openAppSettings,
                    onOpenNotificationSettings = ::openNotificationSettings,
                    languageMode = languageMode,
                    onLanguageModeChange = { mode ->
                        if (mode != languageMode) {
                            preferences.languageMode = mode
                            languageMode = mode
                            this@MainActivity.recreate()
                        }
                    },
                    themeMode = themeMode,
                    onThemeModeChange = { mode: ThemeMode ->
                        preferences.themeMode = mode
                        themeMode = mode
                    }
                )
            }
        }
    }

    private fun isPermissionGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun audioPermissionForCurrentApi(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private fun videoPermissionForCurrentApi(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_VIDEO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private fun notificationPermissionForCurrentApi(): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        }

    private fun openAppSettings() {
        startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null)
            )
        )
    }

    private fun openNotificationSettings() {
        val notificationIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
        runCatching { startActivity(notificationIntent) }
            .onFailure { openAppSettings() }
    }
}
