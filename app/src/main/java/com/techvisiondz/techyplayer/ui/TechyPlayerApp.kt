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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.LanguageMode
import com.techvisiondz.techyplayer.data.ThemeMode
import com.techvisiondz.techyplayer.media.viewmodel.LyricsViewModel
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoPlayerViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.MiniPlayer
import com.techvisiondz.techyplayer.ui.screen.EqualizerScreen
import com.techvisiondz.techyplayer.ui.screen.HomeScreen
import com.techvisiondz.techyplayer.ui.screen.LyricsScreen
import com.techvisiondz.techyplayer.ui.screen.MusicLibraryScreen
import com.techvisiondz.techyplayer.ui.screen.NowPlayingScreen
import com.techvisiondz.techyplayer.ui.screen.PlaylistsScreen
import com.techvisiondz.techyplayer.ui.screen.PrivacyPolicyScreen
import com.techvisiondz.techyplayer.ui.screen.QueueSheetContent
import com.techvisiondz.techyplayer.ui.screen.SettingsScreen
import com.techvisiondz.techyplayer.ui.screen.SleepTimerDialog
import com.techvisiondz.techyplayer.ui.screen.ThemeScreen
import com.techvisiondz.techyplayer.ui.screen.VideoPlayerScreen
import com.techvisiondz.techyplayer.ui.screen.VideosScreen

@OptIn(ExperimentalMaterial3Api::class)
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
    themeMode: ThemeMode,
    languageMode: LanguageMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageModeChange: (LanguageMode) -> Unit
) {
    var selectedDestination by rememberSaveable { mutableStateOf(TechyDestination.HOME) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }
    var showPlaylists by rememberSaveable { mutableStateOf(false) }
    var showEqualizer by rememberSaveable { mutableStateOf(false) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var showThemes by rememberSaveable { mutableStateOf(false) }
    var showPrivacy by rememberSaveable { mutableStateOf(false) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showSleepTimer by rememberSaveable { mutableStateOf(false) }
    val saveableStateHolder = rememberSaveableStateHolder()
    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val playbackError by playbackViewModel.playbackError.collectAsStateWithLifecycle()
    val isVideoPlayerOpen by videoPlayerViewModel.isOpen.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val audioPlaybackError = stringResource(R.string.audio_playback_error)

    LaunchedEffect(playbackError) {
        if (playbackError) {
            snackbarHostState.showSnackbar(audioPlaybackError)
            playbackViewModel.consumePlaybackError()
        }
    }

    BackHandler(enabled = selectedDestination != TechyDestination.HOME) {
        selectedDestination = TechyDestination.HOME
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Column(
                    modifier = Modifier.background(MaterialTheme.colorScheme.background)
                ) {
                    if (currentTrack != null) {
                        MiniPlayerHost(
                            viewModel = playbackViewModel,
                            onClick = { showNowPlaying = true }
                        )
                    }
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        windowInsets = NavigationBarDefaults.windowInsets
                    ) {
                        TechyDestination.entries.forEach { destination ->
                            NavigationBarItem(
                                selected = selectedDestination == destination,
                                onClick = { selectedDestination = destination },
                                icon = {
                                    Icon(
                                        painter = painterResource(destination.iconRes),
                                        contentDescription = null
                                    )
                                },
                                label = {
                                    Text(text = stringResource(destination.labelRes))
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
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
                        (slideInHorizontally(animationSpec = tween(260)) { width ->
                            direction * width / 12
                        } + fadeIn(animationSpec = tween(220))) togetherWith
                            (slideOutHorizontally(animationSpec = tween(210)) { width ->
                                -direction * width / 12
                            } + fadeOut(animationSpec = tween(170)))
                    },
                    label = "main_tabs"
                ) { destination ->
                    saveableStateHolder.SaveableStateProvider(destination) {
                        when (destination) {
                            TechyDestination.HOME -> HomeScreen(
                                viewModel = playbackViewModel,
                                videoViewModel = videoViewModel,
                                hasAudioPermission = hasAudioPermission,
                                audioPermissionDenied = audioPermissionDenied,
                                hasVideoPermission = hasVideoPermission,
                                onRequestAudioPermission = onRequestAudioPermission,
                                onOpenAppSettings = onOpenAppSettings,
                                onOpenMusic = { selectedDestination = TechyDestination.MUSIC },
                                onOpenVideos = { selectedDestination = TechyDestination.VIDEOS },
                                onOpenNowPlaying = { showNowPlaying = true },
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
                                modifier = Modifier.fillMaxSize()
                            )

                            TechyDestination.VIDEOS -> VideosScreen(
                                viewModel = videoViewModel,
                                hasVideoPermission = hasVideoPermission,
                                permissionDenied = videoPermissionDenied,
                                onRequestPermission = onRequestVideoPermission,
                                onOpenSettings = onOpenAppSettings,
                                onPlayVideo = { videos, index ->
                                    playbackViewModel.pausePlayback()
                                    videoPlayerViewModel.open(videos, index)
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            TechyDestination.SETTINGS -> SettingsScreen(
                                themeMode = themeMode,
                                languageMode = languageMode,
                                onThemeModeChange = onThemeModeChange,
                                onLanguageModeChange = onLanguageModeChange,
                                playbackViewModel = playbackViewModel,
                                hasNotificationPermission = hasNotificationPermission,
                                onRequestNotificationPermission = onRequestNotificationPermission,
                                onOpenNotificationSettings = onOpenNotificationSettings,
                                onOpenThemes = { showThemes = true },
                                onOpenPrivacyPolicy = { showPrivacy = true },
                                onOpenEqualizer = { showEqualizer = true },
                                onOpenQueue = { showQueue = true },
                                onOpenSleepTimer = { showSleepTimer = true },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showNowPlaying,
            enter = slideInVertically(animationSpec = tween(320)) { height -> height } +
                fadeIn(animationSpec = tween(220)),
            exit = slideOutVertically(animationSpec = tween(280)) { height -> height } +
                fadeOut(animationSpec = tween(160))
        ) {
            NowPlayingScreen(
                viewModel = playbackViewModel,
                onBack = { showNowPlaying = false },
                onOpenQueue = { showQueue = true },
                onOpenEqualizer = { showEqualizer = true },
                onOpenSleepTimer = { showSleepTimer = true },
                onOpenLyrics = { showLyrics = true }
            )
        }

        AnimatedVisibility(
            visible = showPlaylists,
            enter = slideInVertically(animationSpec = tween(320)) { height -> height } +
                fadeIn(animationSpec = tween(220)),
            exit = slideOutVertically(animationSpec = tween(280)) { height -> height } +
                fadeOut(animationSpec = tween(160))
        ) {
            PlaylistsScreen(
                viewModel = playbackViewModel,
                onBack = { showPlaylists = false },
                onOpenNowPlaying = {
                    showPlaylists = false
                    showNowPlaying = true
                }
            )
        }

        AnimatedVisibility(
            visible = showEqualizer,
            enter = slideInVertically(animationSpec = tween(320)) { height -> height } +
                fadeIn(animationSpec = tween(220)),
            exit = slideOutVertically(animationSpec = tween(280)) { height -> height } +
                fadeOut(animationSpec = tween(160))
        ) {
            EqualizerScreen(
                viewModel = playbackViewModel,
                onBack = { showEqualizer = false }
            )
        }

        AnimatedVisibility(
            visible = showLyrics,
            enter = slideInVertically(animationSpec = tween(320)) { height -> height } +
                fadeIn(animationSpec = tween(220)),
            exit = slideOutVertically(animationSpec = tween(280)) { height -> height } +
                fadeOut(animationSpec = tween(160))
        ) {
            LyricsScreen(
                playbackViewModel = playbackViewModel,
                lyricsViewModel = lyricsViewModel,
                onBack = { showLyrics = false }
            )
        }

        AnimatedVisibility(
            visible = showThemes,
            enter = slideInVertically(animationSpec = tween(320)) { height -> height } +
                fadeIn(animationSpec = tween(220)),
            exit = slideOutVertically(animationSpec = tween(280)) { height -> height } +
                fadeOut(animationSpec = tween(160))
        ) {
            ThemeScreen(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                onBack = { showThemes = false }
            )
        }

        AnimatedVisibility(
            visible = showPrivacy,
            enter = slideInVertically(animationSpec = tween(320)) { height -> height } +
                fadeIn(animationSpec = tween(220)),
            exit = slideOutVertically(animationSpec = tween(280)) { height -> height } +
                fadeOut(animationSpec = tween(160))
        ) {
            PrivacyPolicyScreen(onBack = { showPrivacy = false })
        }

        if (showQueue) {
            ModalBottomSheet(
                onDismissRequest = { showQueue = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(160))
        ) {
            VideoPlayerScreen(
                viewModel = videoPlayerViewModel,
                onClose = videoPlayerViewModel::close,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MiniPlayerHost(
    viewModel: PlaybackViewModel,
    onClick: () -> Unit
) {
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val positionMs by viewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()

    val track = currentTrack ?: return
    MiniPlayer(
        track = track,
        isPlaying = isPlaying,
        positionMs = positionMs,
        durationMs = durationMs.takeIf { it > 0L } ?: track.durationMs,
        onPlayPause = viewModel::togglePlayPause,
        onNext = viewModel::skipToNext,
        onClick = onClick
    )
}
