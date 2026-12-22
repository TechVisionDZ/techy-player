package com.techvisiondz.techyplayer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.ads.AppodealInterstitialManager
import com.techvisiondz.techyplayer.ads.InterstitialPlacement
import com.techvisiondz.techyplayer.ads.PrivacyOptionsAvailability
import com.techvisiondz.techyplayer.ads.PrivacyOptionsOutcome
import com.techvisiondz.techyplayer.data.LanguageMode
import com.techvisiondz.techyplayer.data.ThemeMode
import com.techvisiondz.techyplayer.media.model.VideoItem
import com.techvisiondz.techyplayer.media.viewmodel.LyricsViewModel
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoPlayerViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.MiniPlayer
import com.techvisiondz.techyplayer.ui.component.TechyBackground
import com.techvisiondz.techyplayer.ui.component.TechySheet
import com.techvisiondz.techyplayer.ui.screen.EqualizerScreen
import com.techvisiondz.techyplayer.ui.screen.FavoriteVideosScreen
import com.techvisiondz.techyplayer.ui.screen.FavoritesScreen
import com.techvisiondz.techyplayer.ui.screen.HomeScreen
import com.techvisiondz.techyplayer.ui.screen.LyricsScreen
import com.techvisiondz.techyplayer.ui.screen.MusicLibraryScreen
import com.techvisiondz.techyplayer.ui.screen.NowPlayingScreen
import com.techvisiondz.techyplayer.ui.screen.PlaylistsScreen
import com.techvisiondz.techyplayer.ui.screen.PrivacyPolicyScreen
import com.techvisiondz.techyplayer.ui.screen.QueueSheetContent
import com.techvisiondz.techyplayer.ui.screen.SearchScreen
import com.techvisiondz.techyplayer.ui.screen.SettingsScreen
import com.techvisiondz.techyplayer.ui.screen.SleepTimerDialog
import com.techvisiondz.techyplayer.ui.screen.VideoPlaylistsScreen
import com.techvisiondz.techyplayer.ui.screen.VideoPlayerScreen
import com.techvisiondz.techyplayer.ui.screen.VideosScreen
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.findActivity
import kotlinx.coroutines.launch

/**
 * Application shell of the v1.2.0 redesign.
 *
 * A floating, frosted tab bar with a mini player sits above the content; every
 * secondary surface (player, playlists, favorites, search, equalizer, lyrics,
 * privacy, queue and sleep timer) opens as a full-screen layer or sheet.
 */
@Composable
fun TechyPlayerApp(
    playbackViewModel: PlaybackViewModel,
    videoViewModel: VideoViewModel,
    videoPlayerViewModel: VideoPlayerViewModel,
    lyricsViewModel: LyricsViewModel,
    hasAudioPermission: Boolean,
    audioPermissionDenied: Boolean,
    hasVideoPermission: Boolean,
    videoPermissionDenied: Boolean,
    hasNotificationPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onRequestVideoPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    languageMode: LanguageMode,
    onLanguageModeChange: (LanguageMode) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    var selectedDestination by rememberSaveable { mutableStateOf(TechyDestination.HOME) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    var showPlaylists by rememberSaveable { mutableStateOf(false) }
    var showFavorites by rememberSaveable { mutableStateOf(false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var showEqualizer by rememberSaveable { mutableStateOf(false) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    var showVideoPlaylists by rememberSaveable { mutableStateOf(false) }
    var showVideoFavorites by rememberSaveable { mutableStateOf(false) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showSleepTimer by rememberSaveable { mutableStateOf(false) }

    val saveableStateHolder = rememberSaveableStateHolder()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val brand = LocalTechyBrand.current
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findActivity() }

    val privacyOptionsAvailability by AppodealInterstitialManager.privacyOptionsAvailability
        .collectAsStateWithLifecycle()
    var privacyOptionsOpening by remember { mutableStateOf(false) }

    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val playbackError by playbackViewModel.playbackError.collectAsStateWithLifecycle()
    val isVideoPlayerOpen by videoPlayerViewModel.isOpen.collectAsStateWithLifecycle()
    val audioPlaybackError = stringResource(R.string.audio_playback_error)
    val privacyOptionsUnavailable = stringResource(R.string.privacy_options_unavailable)
    val privacyOptionsError = stringResource(R.string.privacy_options_error)

    fun notify(message: String) {
        coroutineScope.launch {
            if (message.isNotBlank()) snackbarHostState.showSnackbar(message)
        }
    }

    /**
     * Evaluates the interstitial gate after an explicit playback exit. The
     * manager re-checks audio/video state, consent, availability and cooldown
     * and never shows an ad while playback is active.
     */
    fun requestInterstitial(placement: InterstitialPlacement) {
        if (hostActivity == null) return
        AppodealInterstitialManager.maybeShow(
            placement = placement,
            audioPlaybackActive = playbackViewModel.isPlaybackActive.value,
            videoPlayerOpen = videoPlayerViewModel.isOpen.value,
            videoPlaying = videoPlayerViewModel.uiState.value.isPlaying
        )
    }

    fun closeNowPlaying() {
        if (!showNowPlaying) return
        showNowPlaying = false
        requestInterstitial(InterstitialPlacement.NOW_PLAYING_EXITED)
    }

    fun closeVideoPlayer() {
        val wasOpen = videoPlayerViewModel.isOpen.value
        videoPlayerViewModel.close()
        if (wasOpen) {
            requestInterstitial(InterstitialPlacement.VIDEO_SESSION_CLOSED)
        }
    }

    fun openPrivacyOptions() {
        if (privacyOptionsOpening) return
        val activity = hostActivity
        if (activity == null) {
            notify(privacyOptionsUnavailable)
            return
        }
        privacyOptionsOpening = true
        AppodealInterstitialManager.showPrivacyOptions(activity) { outcome ->
            coroutineScope.launch {
                privacyOptionsOpening = false
                when (outcome) {
                    PrivacyOptionsOutcome.DISMISSED -> Unit
                    PrivacyOptionsOutcome.NOT_AVAILABLE -> notify(privacyOptionsUnavailable)
                    PrivacyOptionsOutcome.ERROR -> notify(privacyOptionsError)
                }
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(playbackError) {
        if (playbackError) {
            snackbarHostState.showSnackbar(audioPlaybackError)
            playbackViewModel.consumePlaybackError()
        }
    }

    val overlayOpen = showNowPlaying || showPlaylists || showFavorites || showSearch ||
        showEqualizer || showLyrics || showPrivacy || showVideoPlaylists ||
        showVideoFavorites

    BackHandler(enabled = overlayOpen) {
        when {
            showLyrics -> showLyrics = false
            showEqualizer -> showEqualizer = false
            showPrivacy -> showPrivacy = false
            showSearch -> showSearch = false
            showFavorites -> showFavorites = false
            showVideoFavorites -> showVideoFavorites = false
            showVideoPlaylists -> showVideoPlaylists = false
            showPlaylists -> showPlaylists = false
            showNowPlaying -> closeNowPlaying()
        }
    }
    BackHandler(enabled = !overlayOpen && selectedDestination != TechyDestination.HOME) {
        selectedDestination = TechyDestination.HOME
    }

    fun openVideo(videos: List<VideoItem>, index: Int) {
        playbackViewModel.pausePlayback()
        videoPlayerViewModel.open(videos, index)
    }

    TechyBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 96.dp)
                )
            },
            bottomBar = {
                if (!isVideoPlayerOpen) {
                    Column(
                        modifier = Modifier.background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                    ) {
                        if (currentTrack != null) {
                            MiniPlayerSection(
                                playbackViewModel = playbackViewModel,
                                onOpen = { showNowPlaying = true }
                            )
                        }
                        TechyFloatingTabBar(
                            selected = selectedDestination,
                            onSelect = { selectedDestination = it }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                AnimatedContent(
                    targetState = selectedDestination,
                    transitionSpec = {
                        val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                        (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { width ->
                            direction * width / 16
                        }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally(tween(200)) { width ->
                                -direction * width / 16
                            })
                    },
                    label = "tabs"
                ) { destination ->
                    saveableStateHolder.SaveableStateProvider(destination) {
                        when (destination) {
                            TechyDestination.HOME -> HomeScreen(
                                playbackViewModel = playbackViewModel,
                                videoViewModel = videoViewModel,
                                hasAudioPermission = hasAudioPermission,
                                audioPermissionDenied = audioPermissionDenied,
                                hasVideoPermission = hasVideoPermission,
                                onRequestAudioPermission = onRequestAudioPermission,
                                onOpenAppSettings = onOpenAppSettings,
                                onOpenMusic = { selectedDestination = TechyDestination.MUSIC },
                                onOpenVideos = { selectedDestination = TechyDestination.VIDEOS },
                                onOpenNowPlaying = { showNowPlaying = true },
                                onOpenFavorites = { showFavorites = true },
                                onOpenPlaylists = { showPlaylists = true },
                                onOpenSearch = { showSearch = true },
                                onPlayVideo = ::openVideo,
                                modifier = Modifier.fillMaxSize()
                            )

                            TechyDestination.MUSIC -> MusicLibraryScreen(
                                viewModel = playbackViewModel,
                                hasAudioPermission = hasAudioPermission,
                                permissionDenied = audioPermissionDenied,
                                onRequestPermission = onRequestAudioPermission,
                                onOpenSettings = onOpenAppSettings,
                                onNowPlaying = { showNowPlaying = true },
                                onOpenPlaylists = { showPlaylists = true },
                                onOpenFavorites = { showFavorites = true },
                                onOpenQueue = { showQueue = true },
                                onMessage = ::notify,
                                modifier = Modifier.fillMaxSize()
                            )

                            TechyDestination.VIDEOS -> VideosScreen(
                                viewModel = videoViewModel,
                                hasVideoPermission = hasVideoPermission,
                                permissionDenied = videoPermissionDenied,
                                onRequestPermission = onRequestVideoPermission,
                                onOpenSettings = onOpenAppSettings,
                                onPlayVideo = ::openVideo,
                                onOpenPlaylists = { showVideoPlaylists = true },
                                onOpenFavorites = { showVideoFavorites = true },
                                onMessage = ::notify,
                                modifier = Modifier.fillMaxSize()
                            )

                            TechyDestination.SETTINGS -> SettingsScreen(
                                languageMode = languageMode,
                                onLanguageModeChange = onLanguageModeChange,
                                themeMode = themeMode,
                                onThemeModeChange = onThemeModeChange,
                                playbackViewModel = playbackViewModel,
                                hasNotificationPermission = hasNotificationPermission,
                                onRequestNotificationPermission = onRequestNotificationPermission,
                                onOpenNotificationSettings = onOpenNotificationSettings,
                                onOpenPrivacyPolicy = { showPrivacy = true },
                                privacyOptionsRequired =
                                    privacyOptionsAvailability == PrivacyOptionsAvailability.REQUIRED,
                                privacyOptionsOpening = privacyOptionsOpening,
                                onOpenPrivacyOptions = ::openPrivacyOptions,
                                onOpenEqualizer = { showEqualizer = true },
                                onOpenQueue = { showQueue = true },
                                onOpenSleepTimer = { showSleepTimer = true },
                                onOpenSongs = { selectedDestination = TechyDestination.MUSIC },
                                onOpenPlaylists = { showPlaylists = true },
                                onOpenFavorites = { showFavorites = true },
                                onOpenManageMedia = { selectedDestination = TechyDestination.MUSIC },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // ── Full-screen layers ───────────────────────────────────────────────
        SlideLayer(visible = showNowPlaying) {
            NowPlayingScreen(
                viewModel = playbackViewModel,
                onBack = { closeNowPlaying() },
                onOpenQueue = { showQueue = true },
                onOpenEqualizer = { showEqualizer = true },
                onOpenSleepTimer = { showSleepTimer = true },
                onOpenLyrics = { showLyrics = true }
            )
        }

        SlideLayer(visible = showPlaylists) {
            PlaylistsScreen(
                viewModel = playbackViewModel,
                onBack = { showPlaylists = false },
                onOpenNowPlaying = {
                    showPlaylists = false
                    showNowPlaying = true
                }
            )
        }

        SlideLayer(visible = showFavorites) {
            FavoritesScreen(
                viewModel = playbackViewModel,
                onBack = { showFavorites = false },
                onOpenNowPlaying = {
                    showFavorites = false
                    showNowPlaying = true
                }
            )
        }

        SlideLayer(visible = showSearch) {
            SearchScreen(
                playbackViewModel = playbackViewModel,
                videoViewModel = videoViewModel,
                onBack = { showSearch = false },
                onOpenNowPlaying = {
                    showSearch = false
                    showNowPlaying = true
                },
                onPlayVideo = { videos, index ->
                    showSearch = false
                    openVideo(videos, index)
                }
            )
        }

        SlideLayer(visible = showVideoPlaylists) {
            VideoPlaylistsScreen(
                viewModel = videoViewModel,
                onBack = { showVideoPlaylists = false },
                onPlayVideo = { videos, index ->
                    showVideoPlaylists = false
                    openVideo(videos, index)
                }
            )
        }

        SlideLayer(visible = showVideoFavorites) {
            FavoriteVideosScreen(
                viewModel = videoViewModel,
                onBack = { showVideoFavorites = false },
                onPlayVideo = { videos, index ->
                    showVideoFavorites = false
                    openVideo(videos, index)
                }
            )
        }

        SlideLayer(visible = showEqualizer) {
            EqualizerScreen(
                viewModel = playbackViewModel,
                onBack = { showEqualizer = false }
            )
        }

        SlideLayer(visible = showLyrics) {
            LyricsScreen(
                playbackViewModel = playbackViewModel,
                lyricsViewModel = lyricsViewModel,
                onBack = { showLyrics = false }
            )
        }

        SlideLayer(visible = showPrivacy) {
            PrivacyPolicyScreen(onBack = { showPrivacy = false })
        }

        if (showQueue) {
            TechySheet(
                onDismiss = { showQueue = false },
                title = stringResource(R.string.queue_title)
            ) {
                QueueSheetContent(viewModel = playbackViewModel)
            }
        }

        if (showSleepTimer) {
            SleepTimerDialog(
                viewModel = playbackViewModel,
                onDismiss = { showSleepTimer = false }
            )
        }

        AnimatedVisibility(
            visible = isVideoPlayerOpen,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(160))
        ) {
            VideoPlayerScreen(
                viewModel = videoPlayerViewModel,
                onClose = { closeVideoPlayer() },
                modifier = Modifier.fillMaxSize()
            )
        }

        @Suppress("UNUSED_EXPRESSION")
        brand
    }
}

/**
 * Owns the mini player and the position ticker so playback progress never
 * recomposes the whole application shell or the content behind it.
 */
@Composable
private fun MiniPlayerSection(
    playbackViewModel: PlaybackViewModel,
    onOpen: () -> Unit
) {
    val track by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by playbackViewModel.isPlaying.collectAsStateWithLifecycle()
    val positionMs by playbackViewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by playbackViewModel.durationMs.collectAsStateWithLifecycle()
    val current = track ?: return
    MiniPlayer(
        track = current,
        isPlaying = isPlaying,
        positionMs = positionMs,
        durationMs = durationMs.takeIf { it > 0L } ?: current.durationMs,
        onPlayPause = playbackViewModel::togglePlayPause,
        onNext = playbackViewModel::skipToNext,
        onClick = onOpen
    )
}

/** Slides a full-screen surface up from the bottom, iOS-sheet style. */
@Composable
private fun SlideLayer(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(320)) { height -> height } + fadeIn(tween(200)),
        exit = slideOutVertically(tween(260)) { height -> height } + fadeOut(tween(160))
    ) {
        content()
    }
}

/**
 * Floating tab bar: a rounded capsule with four destinations and an accent
 * indicator for the selected item.
 */
@Composable
private fun TechyFloatingTabBar(
    selected: TechyDestination,
    onSelect: (TechyDestination) -> Unit
) {
    val brand = LocalTechyBrand.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = brand.tabBar,
            tonalElevation = 0.dp,
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TechyDestination.entries.forEach { destination ->
                    val isSelected = destination == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelect(destination) }
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .height(26.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) brand.accentSoft else Color.Transparent
                                )
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(destination.iconRes),
                                contentDescription = null,
                                tint = if (isSelected) {
                                    brand.accent
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(destination.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) {
                                brand.accent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}
