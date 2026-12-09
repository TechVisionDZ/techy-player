package com.techvisiondz.techyplayer.ui.screen

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.VideoAspectRatio
import com.techvisiondz.techyplayer.media.model.VideoPlaybackStatus
import com.techvisiondz.techyplayer.media.model.VideoPlayerNotice
import com.techvisiondz.techyplayer.media.model.VideoPlayerUiState
import com.techvisiondz.techyplayer.media.viewmodel.VideoPlayerViewModel
import com.techvisiondz.techyplayer.ui.util.VIDEO_RESTART_THRESHOLD_MS
import com.techvisiondz.techyplayer.ui.util.VIDEO_SEEK_STEP_MS
import com.techvisiondz.techyplayer.ui.util.findActivity
import com.techvisiondz.techyplayer.ui.util.formatDuration
import com.techvisiondz.techyplayer.ui.util.formatPlaybackSpeed
import com.techvisiondz.techyplayer.ui.util.seekTargetMs
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

private enum class VideoSheet {
    AUDIO,
    SUBTITLES,
    SPEED,
    ASPECT,
    SETTINGS
}

private enum class DragMode {
    NONE,
    SEEK,
    BRIGHTNESS,
    VOLUME
}

private sealed interface GestureFeedback {
    data class Seek(val targetMs: Long, val durationMs: Long) : GestureFeedback
    data class Brightness(val percent: Int) : GestureFeedback
    data class Volume(val percent: Int) : GestureFeedback
    data class Step(val forward: Boolean, val seconds: Int) : GestureFeedback
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    viewModel: VideoPlayerViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val player by viewModel.player.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var controlsVisible by remember { mutableStateOf(true) }
    var interactionKey by remember { mutableIntStateOf(0) }
    var activeSheet by remember { mutableStateOf<VideoSheet?>(null) }
    var feedback by remember { mutableStateOf<GestureFeedback?>(null) }
    var sliderPosition by remember { mutableStateOf<Float?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val latestPosition by rememberUpdatedState(uiState.positionMs)
    val latestDuration by rememberUpdatedState(uiState.durationMs)
    val latestActivity by rememberUpdatedState(activity)
    val latestContext by rememberUpdatedState(context)

    val subtitlePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.addSubtitle(uri)
        }
    }

    fun markInteraction() {
        interactionKey++
    }

    BackHandler {
        if (activeSheet != null) {
            activeSheet = null
        } else {
            onClose()
        }
    }

    DisposableEffect(activity) {
        if (activity == null) return@DisposableEffect onDispose {}
        val window = activity.window
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (!activity.isChangingConfigurations) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            window.attributes = window.attributes.apply {
                screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
        }
    }

    DisposableEffect(lifecycleOwner, activity) {
        val observer = LifecycleEventObserver { _, event ->
            // Configuration changes keep playback alive; leaving the app pauses it.
            if (event == Lifecycle.Event.ON_STOP &&
                activity?.isChangingConfigurations != true
            ) {
                viewModel.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(controlsVisible, uiState.isPlaying, interactionKey, activeSheet) {
        if (controlsVisible && uiState.isPlaying && activeSheet == null) {
            delay(CONTROLS_HIDE_DELAY_MS)
            controlsVisible = false
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(FEEDBACK_VISIBLE_MS)
            feedback = null
        }
    }

    val noticeMessage = when (uiState.notice) {
        VideoPlayerNotice.SUBTITLE_INVALID -> stringResource(R.string.video_subtitle_invalid)
        VideoPlayerNotice.SUBTITLE_ADDED -> stringResource(R.string.video_subtitle_added)
        VideoPlayerNotice.POSITION_RESET -> stringResource(R.string.video_position_reset)
        null -> null
    }

    LaunchedEffect(uiState.noticeId) {
        val message = noticeMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeNotice()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val currentPlayer = player
        if (currentPlayer != null) {
            VideoSurface(
                player = currentPlayer,
                aspectRatio = uiState.aspectRatio,
                videoWidth = uiState.videoWidth,
                videoHeight = uiState.videoHeight,
                pixelWidthHeightRatio = uiState.pixelWidthHeightRatio,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(uiState.gesturesEnabled) {
                    coroutineScope {
                        launch {
                            detectTapGestures(
                                onTap = {
                                    controlsVisible = !controlsVisible
                                    markInteraction()
                                },
                                onDoubleTap = if (uiState.gesturesEnabled) {
                                    { offset ->
                                        val forward = offset.x >= size.width / 2f
                                        val duration = latestDuration
                                        val target = seekTargetMs(
                                            latestPosition,
                                            if (forward) {
                                                VIDEO_SEEK_STEP_MS
                                            } else {
                                                -VIDEO_SEEK_STEP_MS
                                            },
                                            duration
                                        )
                                        viewModel.seekTo(target)
                                        feedback = GestureFeedback.Step(
                                            forward = forward,
                                            seconds = (VIDEO_SEEK_STEP_MS / 1_000L).toInt()
                                        )
                                        markInteraction()
                                    }
                                } else {
                                    null
                                }
                            )
                        }

                        if (uiState.gesturesEnabled) {
                            launch {
                                var mode = DragMode.NONE
                                var startOffset = Offset.Zero
                                var startPosition = 0L
                                var startBrightness = 0f
                                var startVolume = 0
                                var startVolumeMax = 1
                                var accumulated = Offset.Zero
                                var seekTarget = 0L

                                detectDragGestures(
                                    onDragStart = { offset ->
                                        startOffset = offset
                                        startPosition = latestPosition
                                        startBrightness = currentWindowBrightness(latestActivity)
                                        val audioManager = latestContext
                                            .getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                                        startVolumeMax = audioManager
                                            ?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                            ?.coerceAtLeast(1)
                                            ?: 1
                                        startVolume = audioManager
                                            ?.getStreamVolume(AudioManager.STREAM_MUSIC)
                                            ?: 0
                                        accumulated = Offset.Zero
                                        seekTarget = startPosition
                                        mode = DragMode.NONE
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        accumulated += dragAmount
                                        if (mode == DragMode.NONE) {
                                            mode = if (abs(accumulated.x) > abs(accumulated.y)) {
                                                DragMode.SEEK
                                            } else if (startOffset.x < size.width / 2f) {
                                                DragMode.BRIGHTNESS
                                            } else {
                                                DragMode.VOLUME
                                            }
                                        }
                                        when (mode) {
                                            DragMode.SEEK -> {
                                                val duration = latestDuration
                                                    .takeIf { it > 0L }
                                                    ?: FALLBACK_SEEK_DURATION_MS
                                                val delta = (accumulated.x / size.width) * duration
                                                seekTarget = (startPosition + delta.toLong())
                                                    .coerceIn(0L, duration)
                                                feedback = GestureFeedback.Seek(
                                                    targetMs = seekTarget,
                                                    durationMs = duration
                                                )
                                            }

                                            DragMode.BRIGHTNESS -> {
                                                val value = (
                                                    startBrightness -
                                                        accumulated.y / size.height
                                                    ).coerceIn(0.01f, 1f)
                                                applyWindowBrightness(latestActivity, value)
                                                feedback = GestureFeedback.Brightness(
                                                    percent = (value * 100).roundToInt()
                                                )
                                            }

                                            DragMode.VOLUME -> {
                                                val delta =
                                                    (-accumulated.y / size.height) * startVolumeMax
                                                val value = (startVolume + delta)
                                                    .roundToInt()
                                                    .coerceIn(0, startVolumeMax)
                                                (latestContext.getSystemService(Context.AUDIO_SERVICE)
                                                    as? AudioManager)?.let { audioManager ->
                                                    runCatching {
                                                        audioManager.setStreamVolume(
                                                            AudioManager.STREAM_MUSIC,
                                                            value,
                                                            0
                                                        )
                                                    }
                                                }
                                                feedback = GestureFeedback.Volume(
                                                    percent = (value * 100f / startVolumeMax)
                                                        .roundToInt()
                                                        .coerceIn(0, 100)
                                                )
                                            }

                                            DragMode.NONE -> Unit
                                        }
                                    },
                                    onDragEnd = {
                                        if (mode == DragMode.SEEK) {
                                            viewModel.seekTo(seekTarget)
                                        }
                                        mode = DragMode.NONE
                                    },
                                    onDragCancel = {
                                        mode = DragMode.NONE
                                    }
                                )
                            }
                        }
                    }
                }
        )

        if (!uiState.hasError &&
            (uiState.status == VideoPlaybackStatus.BUFFERING ||
                uiState.status == VideoPlaybackStatus.IDLE)
        ) {
            LoadingOverlay(
                buffering = uiState.status == VideoPlaybackStatus.BUFFERING,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            PlayerControls(
                state = uiState,
                sliderPosition = sliderPosition,
                onBack = onClose,
                onPlayPause = {
                    viewModel.togglePlayPause()
                    markInteraction()
                },
                onSeekBy = {
                    viewModel.seekBy(it)
                    markInteraction()
                },
                onPrevious = {
                    viewModel.seekToPrevious()
                    markInteraction()
                },
                onNext = {
                    viewModel.seekToNext()
                    markInteraction()
                },
                onSliderPositionChange = {
                    sliderPosition = it
                    markInteraction()
                },
                onSliderPositionFinished = {
                    sliderPosition?.let { value -> viewModel.seekTo(value.toLong()) }
                    sliderPosition = null
                    markInteraction()
                },
                onRotate = {
                    activity?.requestedOrientation = if (isLandscape) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    }
                    markInteraction()
                },
                onOpenSpeed = { activeSheet = VideoSheet.SPEED; markInteraction() },
                onOpenAudio = { activeSheet = VideoSheet.AUDIO; markInteraction() },
                onOpenSubtitles = { activeSheet = VideoSheet.SUBTITLES; markInteraction() },
                onOpenAspect = { activeSheet = VideoSheet.ASPECT; markInteraction() },
                onOpenSettings = { activeSheet = VideoSheet.SETTINGS; markInteraction() }
            )
        }

        feedback?.let { current ->
            GestureFeedbackOverlay(
                feedback = current,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (uiState.hasError) {
            ErrorOverlay(
                state = uiState,
                onRetry = {
                    viewModel.retry()
                    markInteraction()
                },
                onNext = {
                    viewModel.seekToNext()
                    viewModel.retry()
                    markInteraction()
                },
                onBack = onClose,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 96.dp)
        )

        val sheet = activeSheet
        if (sheet != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { activeSheet = null },
                sheetState = sheetState
            ) {
                when (sheet) {
                    VideoSheet.AUDIO -> VideoAudioSheet(
                        state = uiState,
                        onAuto = {
                            viewModel.useAutoAudio()
                            activeSheet = null
                        },
                        onSelect = { option ->
                            viewModel.selectAudioTrack(option)
                            activeSheet = null
                        }
                    )

                    VideoSheet.SUBTITLES -> VideoSubtitlesSheet(
                        state = uiState,
                        onOff = { viewModel.setSubtitlesEnabled(false) },
                        onAuto = { viewModel.useAutoSubtitles() },
                        onSelect = { option -> viewModel.selectTextTrack(option) },
                        onAddSubtitle = {
                            activeSheet = null
                            subtitlePicker.launch(arrayOf("*/*"))
                        }
                    )

                    VideoSheet.SPEED -> VideoSpeedSheet(
                        currentSpeed = uiState.speed,
                        onSelect = { speed ->
                            viewModel.setPlaybackSpeed(speed)
                            activeSheet = null
                        }
                    )

                    VideoSheet.ASPECT -> VideoAspectSheet(
                        current = uiState.aspectRatio,
                        onSelect = { aspect ->
                            viewModel.setAspectRatio(aspect)
                            activeSheet = null
                        }
                    )

                    VideoSheet.SETTINGS -> VideoSettingsSheet(
                        state = uiState,
                        onGesturesChange = { enabled ->
                            viewModel.setGesturesEnabled(enabled)
                        },
                        onAddSubtitle = {
                            activeSheet = null
                            subtitlePicker.launch(arrayOf("*/*"))
                        },
                        onResetPosition = {
                            viewModel.clearSavedPosition()
                        }
                    )
                }
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun VideoSurface(
    player: ExoPlayer,
    aspectRatio: VideoAspectRatio,
    videoWidth: Int,
    videoHeight: Int,
    pixelWidthHeightRatio: Float,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val hasVideoSize = videoWidth > 0 && videoHeight > 0
        val ratio = pixelWidthHeightRatio.takeIf { it > 0f } ?: 1f
        val effectiveWidth = videoWidth * ratio
        val effectiveHeight = videoHeight.toFloat()
        val useOriginalSize = aspectRatio == VideoAspectRatio.ORIGINAL &&
            hasVideoSize &&
            constraints.hasBoundedWidth &&
            constraints.hasBoundedHeight

        val targetModifier = if (useOriginalSize) {
            val maxWidthPx = constraints.maxWidth.toFloat()
            val maxHeightPx = constraints.maxHeight.toFloat()
            val scale = min(
                1f,
                min(
                    maxWidthPx / effectiveWidth.coerceAtLeast(1f),
                    maxHeightPx / effectiveHeight.coerceAtLeast(1f)
                )
            )
            val widthDp = with(density) { (effectiveWidth * scale).toDp() }
            val heightDp = with(density) { (effectiveHeight * scale).toDp() }
            Modifier.size(widthDp, heightDp)
        } else {
            Modifier.fillMaxSize()
        }

        val playerView = remember { mutableStateOf<PlayerView?>(null) }

        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    useController = false
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                    keepScreenOn = true
                }.also { view -> playerView.value = view }
            },
            modifier = targetModifier,
            update = { view ->
                view.player = player
                view.resizeMode = when (aspectRatio) {
                    VideoAspectRatio.FIT,
                    VideoAspectRatio.ORIGINAL -> AspectRatioFrameLayout.RESIZE_MODE_FIT

                    VideoAspectRatio.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    VideoAspectRatio.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                }
            }
        )

        DisposableEffect(player) {
            onDispose {
                playerView.value?.player = null
            }
        }
    }
}

@Composable
private fun PlayerControls(
    state: VideoPlayerUiState,
    sliderPosition: Float?,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSliderPositionChange: (Float) -> Unit,
    onSliderPositionFinished: () -> Unit,
    onRotate: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenAspect: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.78f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(Color.White.copy(alpha = 0.14f), CircleShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.video_close_player),
                    tint = Color.White
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = state.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (state.queueSize > 1 && state.queueIndex >= 0) {
                    Text(
                        text = stringResource(
                            R.string.video_now_playing_index,
                            state.queueIndex + 1,
                            state.queueSize
                        ),
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            IconButton(
                onClick = onRotate,
                modifier = Modifier.background(Color.White.copy(alpha = 0.14f), CircleShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_rotate_screen),
                    contentDescription = stringResource(R.string.video_rotate),
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.background(Color.White.copy(alpha = 0.14f), CircleShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings),
                    contentDescription = stringResource(R.string.video_settings_description),
                    tint = Color.White
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevious,
                enabled = state.hasPrevious || state.positionMs > VIDEO_RESTART_THRESHOLD_MS
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_previous),
                    contentDescription = stringResource(R.string.previous),
                    tint = if (state.hasPrevious ||
                        state.positionMs > VIDEO_RESTART_THRESHOLD_MS
                    ) {
                        Color.White
                    } else {
                        Color.White.copy(alpha = 0.35f)
                    }
                )
            }
            IconButton(onClick = { onSeekBy(-VIDEO_SEEK_STEP_MS) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_replay_10),
                    contentDescription = stringResource(R.string.video_rewind_10),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            FilledIconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(64.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    painter = painterResource(
                        if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                    ),
                    contentDescription = stringResource(
                        if (state.isPlaying) R.string.pause else R.string.play
                    ),
                    modifier = Modifier.size(32.dp)
                )
            }
            IconButton(onClick = { onSeekBy(VIDEO_SEEK_STEP_MS) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_forward_10),
                    contentDescription = stringResource(R.string.video_forward_10),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(
                onClick = onNext,
                enabled = state.hasNext
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_next),
                    contentDescription = stringResource(R.string.next),
                    tint = if (state.hasNext) {
                        Color.White
                    } else {
                        Color.White.copy(alpha = 0.35f)
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val duration = state.durationMs
            val maxValue = if (duration > 0L) duration.toFloat() else 1f
            val currentValue = (sliderPosition ?: state.positionMs.toFloat())
                .coerceIn(0f, maxValue)
            val currentLabel = if (duration > 0L) {
                formatDuration((sliderPosition ?: state.positionMs.toFloat()).toLong())
            } else {
                stringResource(R.string.video_time_unknown)
            }
            val durationLabel = if (duration > 0L) {
                formatDuration(duration)
            } else {
                stringResource(R.string.video_time_unknown)
            }
            val seekBarDescription = stringResource(R.string.video_seek_bar)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = currentLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = currentValue,
                    onValueChange = onSliderPositionChange,
                    onValueChangeFinished = onSliderPositionFinished,
                    valueRange = 0f..maxValue,
                    enabled = duration > 0L,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                        .semantics { contentDescription = seekBarDescription }
                )
                Text(
                    text = durationLabel,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayerActionChip(
                    iconRes = R.drawable.ic_speed,
                    label = formatPlaybackSpeed(state.speed),
                    contentDescription = stringResource(
                        R.string.video_speed_description,
                        formatPlaybackSpeed(state.speed)
                    ),
                    onClick = onOpenSpeed
                )
                PlayerActionChip(
                    iconRes = R.drawable.ic_audio_track,
                    label = stringResource(R.string.video_audio_track),
                    contentDescription = stringResource(R.string.video_audio_description),
                    onClick = onOpenAudio
                )
                PlayerActionChip(
                    iconRes = R.drawable.ic_subtitles,
                    label = stringResource(R.string.video_subtitles),
                    contentDescription = stringResource(R.string.video_subtitles_description),
                    onClick = onOpenSubtitles
                )
                PlayerActionChip(
                    iconRes = R.drawable.ic_aspect_ratio,
                    label = stringResource(state.aspectRatio.labelRes()),
                    contentDescription = stringResource(R.string.video_aspect_description),
                    onClick = onOpenAspect
                )
                PlayerActionChip(
                    iconRes = R.drawable.ic_settings,
                    label = null,
                    contentDescription = stringResource(R.string.video_settings_description),
                    onClick = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun PlayerActionChip(
    iconRes: Int,
    label: String?,
    contentDescription: String,
    onClick: () -> Unit
) {
    val description = contentDescription
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.16f),
        contentColor = Color.White,
        modifier = Modifier
            .semantics { this.contentDescription = description }
            .clickable(
                role = Role.Button,
                onClickLabel = description,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            if (label != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LoadingOverlay(
    buffering: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(
                if (buffering) R.string.video_buffering else R.string.video_loading
            ),
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorOverlay(
    state: VideoPlayerUiState,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.padding(24.dp),
        shape = MaterialTheme.shapes.large,
        color = Color.Black.copy(alpha = 0.86f),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.video_error_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.video_error_body),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
            state.errorCode?.let { code ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.video_error_code, code),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onRetry) {
                    Text(stringResource(R.string.video_error_retry))
                }
                if (state.hasNext) {
                    OutlinedButton(onClick = onNext) {
                        Text(stringResource(R.string.video_error_next))
                    }
                }
            }
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.back))
            }
        }
    }
}

@Composable
private fun GestureFeedbackOverlay(
    feedback: GestureFeedback,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.padding(24.dp),
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.74f),
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (feedback) {
                is GestureFeedback.Seek -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_forward_10),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            R.string.video_seek_preview,
                            formatDuration(feedback.targetMs),
                            formatDuration(feedback.durationMs)
                        ),
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                is GestureFeedback.Step -> {
                    Icon(
                        painter = painterResource(
                            if (feedback.forward) {
                                R.drawable.ic_forward_10
                            } else {
                                R.drawable.ic_replay_10
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(
                            if (feedback.forward) {
                                R.string.video_seek_forward_feedback
                            } else {
                                R.string.video_seek_backward_feedback
                            },
                            feedback.seconds
                        ),
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                is GestureFeedback.Brightness -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_brightness),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    FeedbackProgress(
                        label = stringResource(R.string.video_brightness),
                        percent = feedback.percent
                    )
                }

                is GestureFeedback.Volume -> {
                    Icon(
                        painter = painterResource(R.drawable.ic_volume_up),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    FeedbackProgress(
                        label = stringResource(R.string.video_volume),
                        percent = feedback.percent
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedbackProgress(label: String, percent: Int) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.video_percent, percent),
                style = MaterialTheme.typography.labelMedium
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { percent.coerceIn(0, 100) / 100f },
            modifier = Modifier.width(120.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = Color.White.copy(alpha = 0.24f)
        )
    }
}

private fun currentWindowBrightness(activity: Activity?): Float {
    val window = activity?.window ?: return 1f
    val current = window.attributes.screenBrightness
    if (current in 0f..1f) return current
    val system = runCatching {
        Settings.System.getInt(
            activity.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS
        )
    }.getOrDefault(128)
    return (system / 255f).coerceIn(0.01f, 1f)
}

private fun applyWindowBrightness(activity: Activity?, value: Float) {
    activity ?: return
    activity.window.attributes = activity.window.attributes.apply {
        screenBrightness = value.coerceIn(0.01f, 1f)
    }
}

private const val CONTROLS_HIDE_DELAY_MS = 3_500L
private const val FEEDBACK_VISIBLE_MS = 900L
private const val FALLBACK_SEEK_DURATION_MS = 120_000L
