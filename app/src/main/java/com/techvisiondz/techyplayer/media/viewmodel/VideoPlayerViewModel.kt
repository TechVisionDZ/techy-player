package com.techvisiondz.techyplayer.media.viewmodel

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.AppPreferences
import com.techvisiondz.techyplayer.data.SubtitleFileReader
import com.techvisiondz.techyplayer.media.model.VideoAspectRatio
import com.techvisiondz.techyplayer.media.model.VideoItem
import com.techvisiondz.techyplayer.media.model.VideoPlaybackStatus
import com.techvisiondz.techyplayer.media.model.VideoPlayerNotice
import com.techvisiondz.techyplayer.media.model.VideoPlayerUiState
import com.techvisiondz.techyplayer.media.model.VideoTrackOption
import com.techvisiondz.techyplayer.ui.util.VIDEO_RESTART_THRESHOLD_MS
import com.techvisiondz.techyplayer.ui.util.isLikelySrtContent
import com.techvisiondz.techyplayer.ui.util.resumePositionMs
import com.techvisiondz.techyplayer.ui.util.seekTargetMs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Owns the single video [ExoPlayer] used by the local video player.
 *
 * This player is intentionally independent from [com.techvisiondz.techyplayer.media.service.PlaybackService]:
 * the service remains the sole owner of music playback, its equalizer and its
 * sleep timer. The video player is scoped to the UI lifecycle and releases its
 * resources when the player screen closes or the Activity is destroyed.
 */
class VideoPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val appPreferences = AppPreferences(application)

    private val _uiState = MutableStateFlow(VideoPlayerUiState())
    val uiState: StateFlow<VideoPlayerUiState> = _uiState.asStateFlow()

    private val _isOpen = MutableStateFlow(false)
    val isOpen: StateFlow<Boolean> = _isOpen.asStateFlow()

    private val _player = MutableStateFlow<ExoPlayer?>(null)
    val player: StateFlow<ExoPlayer?> = _player.asStateFlow()

    private var exoPlayer: ExoPlayer? = null
    private var queue: List<VideoItem> = emptyList()
    private var currentVideoId: Long? = null
    private var lastKnownPositionMs = 0L
    private var lastKnownDurationMs = 0L
    private var lastPersistedAtMs = 0L
    private var lastPersistedPositionMs = -1L
    private var tickerJob: Job? = null
    private var pendingSubtitleId: String? = null
    private var pendingSeekAfterReplaceMs: Long? = null
    private var resumeAppliedMediaId: String? = null

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            publishState()
            if (playbackState == Player.STATE_ENDED) {
                saveLastKnownPosition()
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            publishState()
            if (!isPlaying) saveLastKnownPosition()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            saveLastKnownPosition()
            val mediaId = mediaItem?.mediaId
            val videoId = mediaId?.toLongOrNull()
            currentVideoId = videoId
            lastKnownPositionMs = 0L
            lastPersistedPositionMs = -1L
            val video = queue.firstOrNull { it.id == videoId }
            lastKnownDurationMs = video?.durationMs ?: 0L

            if (mediaId != null && mediaId != resumeAppliedMediaId) {
                val resume = pendingSeekAfterReplaceMs ?: resumePositionMs(
                    appPreferences.videoPosition(videoId ?: -1L),
                    video?.durationMs ?: 0L
                )
                if (resume > 0L) {
                    exoPlayer?.seekTo(resume)
                    lastKnownPositionMs = resume
                }
                resumeAppliedMediaId = mediaId
            }
            pendingSeekAfterReplaceMs = null

            publishState()
            refreshTracks()
        }

        override fun onTracksChanged(tracks: Tracks) {
            refreshTracks()
            publishState()
        }

        override fun onTrackSelectionParametersChanged(parameters: androidx.media3.common.TrackSelectionParameters) {
            refreshTrackSelection()
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            publishState()
        }

        override fun onPlayerError(error: PlaybackException) {
            saveLastKnownPosition()
            _uiState.update {
                it.copy(
                    hasError = true,
                    errorCode = error.errorCodeName,
                    status = VideoPlaybackStatus.IDLE
                )
            }
        }
    }

    // region Opening and releasing

    fun open(videos: List<VideoItem>, startIndex: Int) {
        if (videos.isEmpty()) return
        releasePlayer(savePosition = true)

        queue = videos
        val safeIndex = startIndex.coerceIn(0, videos.lastIndex)
        val video = videos[safeIndex]
        val speed = appPreferences.videoPlaybackSpeed
        val aspectRatio = appPreferences.videoAspectRatio
        val gesturesEnabled = appPreferences.videoGesturesEnabled

        currentVideoId = null
        lastKnownPositionMs = 0L
        lastKnownDurationMs = video.durationMs
        lastPersistedAtMs = SystemClock.elapsedRealtime()
        lastPersistedPositionMs = -1L
        pendingSubtitleId = null
        pendingSeekAfterReplaceMs = null
        resumeAppliedMediaId = video.id.toString()

        val exoPlayer = ExoPlayer.Builder(getApplication()).build().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            setHandleAudioBecomingNoisy(true)
            setPlaybackSpeed(speed)
            trackSelectionParameters = trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
            addListener(playerListener)
        }
        this.exoPlayer = exoPlayer
        _player.value = exoPlayer

        _uiState.value = VideoPlayerUiState(
            isOpen = true,
            title = video.title,
            durationMs = video.durationMs,
            queueIndex = safeIndex,
            queueSize = videos.size,
            speed = speed,
            aspectRatio = aspectRatio,
            gesturesEnabled = gesturesEnabled,
            hasNext = safeIndex < videos.lastIndex,
            hasPrevious = safeIndex > 0
        )
        _isOpen.value = true

        exoPlayer.setMediaItems(videos.map { it.toMediaItem() }, safeIndex, 0L)
        exoPlayer.prepare()
        val resume = resumePositionMs(
            appPreferences.videoPosition(video.id),
            video.durationMs
        )
        if (resume > 0L) {
            exoPlayer.seekTo(safeIndex, resume)
            lastKnownPositionMs = resume
        }
        exoPlayer.playWhenReady = true
        startTicker()
    }

    fun close() {
        releasePlayer(savePosition = true)
        _uiState.value = VideoPlayerUiState()
        _isOpen.value = false
    }

    private fun releasePlayer(savePosition: Boolean) {
        if (savePosition) saveLastKnownPosition()
        tickerJob?.cancel()
        tickerJob = null
        val player = exoPlayer
        exoPlayer = null
        _player.value = null
        player?.removeListener(playerListener)
        player?.release()
        queue = emptyList()
        currentVideoId = null
        lastKnownPositionMs = 0L
        lastKnownDurationMs = 0L
        lastPersistedPositionMs = -1L
        pendingSubtitleId = null
        pendingSeekAfterReplaceMs = null
        resumeAppliedMediaId = null
    }

    override fun onCleared() {
        releasePlayer(savePosition = true)
        super.onCleared()
    }

    // endregion

    // region Transport

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        when {
            player.playbackState == Player.STATE_ENDED -> {
                player.seekTo(0L)
                player.play()
            }

            player.isPlaying || player.playWhenReady -> player.pause()
            else -> player.play()
        }
        publishState()
    }

    fun pause() {
        exoPlayer?.pause()
    }

    fun seekTo(positionMs: Long) {
        val player = exoPlayer ?: return
        val duration = player.duration.takeIf { it > 0L }
            ?: currentVideo()?.durationMs
            ?: 0L
        player.seekTo(seekTargetMs(0L, positionMs, duration))
        lastKnownPositionMs = player.currentPosition
        publishState()
    }

    fun seekBy(deltaMs: Long) {
        val player = exoPlayer ?: return
        val duration = player.duration.takeIf { it > 0L }
            ?: currentVideo()?.durationMs
            ?: 0L
        val target = seekTargetMs(player.currentPosition, deltaMs, duration)
        player.seekTo(target)
        lastKnownPositionMs = target
        publishState()
    }

    fun seekToNext() {
        val player = exoPlayer ?: return
        if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
            publishState()
        }
    }

    fun seekToPrevious() {
        val player = exoPlayer ?: return
        if (player.currentPosition > VIDEO_RESTART_THRESHOLD_MS) {
            player.seekTo(0L)
        } else if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
        } else {
            player.seekTo(0L)
        }
        publishState()
    }

    fun retry() {
        _uiState.update { it.copy(hasError = false, errorCode = null) }
        exoPlayer?.prepare()
        exoPlayer?.play()
    }

    // endregion

    // region Preferences

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 4f)
        exoPlayer?.setPlaybackSpeed(clamped)
        appPreferences.videoPlaybackSpeed = clamped
        _uiState.update { it.copy(speed = clamped) }
    }

    fun setAspectRatio(aspectRatio: VideoAspectRatio) {
        appPreferences.videoAspectRatio = aspectRatio
        _uiState.update { it.copy(aspectRatio = aspectRatio) }
    }

    fun setGesturesEnabled(enabled: Boolean) {
        appPreferences.videoGesturesEnabled = enabled
        _uiState.update { it.copy(gesturesEnabled = enabled) }
    }

    fun clearSavedPosition() {
        val videoId = currentVideoId
            ?: queue.getOrNull(_uiState.value.queueIndex)?.id
            ?: return
        appPreferences.clearVideoPosition(videoId)
        lastKnownPositionMs = 0L
        lastPersistedPositionMs = -1L
        exoPlayer?.seekTo(0L)
        _uiState.update {
            it.copy(
                notice = VideoPlayerNotice.POSITION_RESET,
                noticeId = SystemClock.elapsedRealtime()
            )
        }
    }

    fun consumeNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    // endregion

    // region Tracks

    fun useAutoAudio() {
        val player = exoPlayer ?: return
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
            .build()
        refreshTracks()
    }

    fun selectAudioTrack(option: VideoTrackOption) {
        val player = exoPlayer ?: return
        val group = player.currentTracks.groups.getOrNull(option.groupIndex) ?: return
        if (group.type != C.TRACK_TYPE_AUDIO || option.trackIndex !in 0 until group.length) return
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
            .addOverride(TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex))
            .build()
        refreshTracks()
    }

    fun setSubtitlesEnabled(enabled: Boolean) {
        val player = exoPlayer ?: return
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !enabled)
            .apply { if (!enabled) clearOverridesOfType(C.TRACK_TYPE_TEXT) }
            .build()
        _uiState.update {
            it.copy(
                subtitlesEnabled = enabled,
                textAutoSelected = enabled
            )
        }
        refreshTracks()
    }

    fun useAutoSubtitles() {
        val player = exoPlayer ?: return
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .build()
        _uiState.update { it.copy(subtitlesEnabled = true, textAutoSelected = true) }
        refreshTracks()
    }

    fun selectTextTrack(option: VideoTrackOption) {
        val player = exoPlayer ?: return
        val group = player.currentTracks.groups.getOrNull(option.groupIndex) ?: return
        if (group.type != C.TRACK_TYPE_TEXT || option.trackIndex !in 0 until group.length) return
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .addOverride(TrackSelectionOverride(group.mediaTrackGroup, option.trackIndex))
            .build()
        _uiState.update { it.copy(subtitlesEnabled = true, textAutoSelected = false) }
        refreshTracks()
    }

    private fun refreshTracks() {
        val player = exoPlayer ?: return
        val tracks = player.currentTracks
        val audio = mutableListOf<VideoTrackOption>()
        val text = mutableListOf<VideoTrackOption>()

        tracks.groups.forEachIndexed { groupIndex, group ->
            when (group.type) {
                C.TRACK_TYPE_AUDIO -> audio += group.toOptions(groupIndex, isText = false)
                C.TRACK_TYPE_TEXT -> text += group.toOptions(groupIndex, isText = true)
            }
        }

        val pending = pendingSubtitleId
        val pendingOption = pending?.let { id -> text.firstOrNull { it.id == id } }
        if (pendingOption != null) {
            pendingSubtitleId = null
            selectTextTrack(pendingOption)
            return
        }

        val parameters = player.trackSelectionParameters
        val subtitlesEnabled = !parameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)
        val audioAuto = parameters.overrides.values.none { it.type == C.TRACK_TYPE_AUDIO }
        val textAuto = subtitlesEnabled &&
            parameters.overrides.values.none { it.type == C.TRACK_TYPE_TEXT }

        _uiState.update {
            it.copy(
                audioTracks = audio,
                textTracks = text,
                subtitlesEnabled = subtitlesEnabled,
                audioAutoSelected = audioAuto,
                textAutoSelected = textAuto
            )
        }
    }

    private fun refreshTrackSelection() {
        val player = exoPlayer ?: return
        val parameters = player.trackSelectionParameters
        val subtitlesEnabled = !parameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)
        val audioAuto = parameters.overrides.values.none { it.type == C.TRACK_TYPE_AUDIO }
        val textAuto = subtitlesEnabled &&
            parameters.overrides.values.none { it.type == C.TRACK_TYPE_TEXT }
        _uiState.update {
            it.copy(
                subtitlesEnabled = subtitlesEnabled,
                audioAutoSelected = audioAuto,
                textAutoSelected = textAuto,
                audioTracks = it.audioTracks.map { option -> option.withSelection(parameters) },
                textTracks = it.textTracks.map { option -> option.withSelection(parameters) }
            )
        }
    }

    private fun Tracks.Group.toOptions(groupIndex: Int, isText: Boolean): List<VideoTrackOption> {
        val type = if (isText) "t" else "a"
        return (0 until length).map { trackIndex ->
            val format = getTrackFormat(trackIndex)
            VideoTrackOption(
                id = "$type:$groupIndex:$trackIndex",
                label = buildTrackLabel(format, trackIndex, isText),
                groupIndex = groupIndex,
                trackIndex = trackIndex,
                selected = isTrackSelected(trackIndex),
                supported = isTrackSupported(trackIndex)
            )
        }
    }

    private fun VideoTrackOption.withSelection(
        parameters: androidx.media3.common.TrackSelectionParameters
    ): VideoTrackOption {
        val selected = parameters.overrides.values.any { override ->
            override.mediaTrackGroup == exoPlayer?.currentTracks?.groups
                ?.getOrNull(groupIndex)?.mediaTrackGroup &&
                override.trackIndices.contains(trackIndex)
        }
        return copy(selected = selected)
    }

    private fun buildTrackLabel(format: Format, trackIndex: Int, isText: Boolean): String {
        val language = format.language
            ?.takeIf { it.isNotBlank() && it != "und" }
            ?.let { Locale.forLanguageTag(it).displayName }
        val base = format.label?.takeIf { it.isNotBlank() }
            ?: language?.takeIf { it.isNotBlank() }
            ?: getApplication<Application>().getString(
                R.string.video_track_number,
                trackIndex + 1
            )
        val codec = (format.codecs ?: format.sampleMimeType)
            ?.substringAfterLast('/')
            ?.uppercase(Locale.ROOT)
            ?.takeIf { it.isNotBlank() && !base.contains(it, ignoreCase = true) }
        return if (codec != null && !isText) "$base · $codec" else base
    }

    // endregion

    // region External subtitles

    fun addSubtitle(uri: Uri) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val sample = withContext(Dispatchers.IO) {
                SubtitleFileReader.readSample(context, uri)
            }
            if (sample == null || !isLikelySrtContent(sample)) {
                _uiState.update {
                    it.copy(
                        notice = VideoPlayerNotice.SUBTITLE_INVALID,
                        noticeId = SystemClock.elapsedRealtime()
                    )
                }
                return@launch
            }

            val player = exoPlayer ?: return@launch
            val mediaItem = player.currentMediaItem ?: return@launch
            val displayName = withContext(Dispatchers.IO) {
                SubtitleFileReader.displayName(context, uri)
            } ?: context.getString(R.string.video_subtitle_external)
            val label = displayName.substringBeforeLast('.', displayName)
            val id = "external-srt-${SystemClock.elapsedRealtime()}"
            val configuration = MediaItem.SubtitleConfiguration.Builder(uri)
                .setId(id)
                .setMimeType(MimeTypes.APPLICATION_SUBRIP)
                .setLabel(label)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
            val configurations =
                (mediaItem.localConfiguration?.subtitleConfigurations ?: emptyList()) +
                    configuration
            val updated = mediaItem.buildUpon()
                .setSubtitleConfigurations(configurations)
                .build()

            val position = player.currentPosition
            val index = player.currentMediaItemIndex
            pendingSubtitleId = id
            pendingSeekAfterReplaceMs = position
            player.replaceMediaItem(index, updated)
            player.seekTo(index, position)
            setSubtitlesEnabled(true)
            _uiState.update {
                it.copy(
                    notice = VideoPlayerNotice.SUBTITLE_ADDED,
                    noticeId = SystemClock.elapsedRealtime()
                )
            }
        }
    }

    // endregion

    // region State helpers

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val player = exoPlayer ?: break
                lastKnownPositionMs = player.currentPosition.coerceAtLeast(0L)
                lastKnownDurationMs = player.duration.takeIf { it > 0L }
                    ?: currentVideo()?.durationMs
                    ?: 0L
                publishState()
                val now = SystemClock.elapsedRealtime()
                if (now - lastPersistedAtMs >= POSITION_PERSIST_INTERVAL_MS) {
                    saveLastKnownPosition()
                    lastPersistedAtMs = now
                }
                delay(POSITION_TICK_MS)
            }
        }
    }

    private fun publishState() {
        val player = exoPlayer ?: return
        val video = currentVideo()
        val duration = player.duration.takeIf { it > 0L }
            ?: video?.durationMs
            ?: 0L
        val status = when (player.playbackState) {
            Player.STATE_BUFFERING -> VideoPlaybackStatus.BUFFERING
            Player.STATE_READY -> VideoPlaybackStatus.READY
            Player.STATE_ENDED -> VideoPlaybackStatus.ENDED
            else -> VideoPlaybackStatus.IDLE
        }
        val videoSize = player.videoSize
        _uiState.update { state ->
            state.copy(
                status = if (state.hasError) VideoPlaybackStatus.IDLE else status,
                isPlaying = player.isPlaying,
                positionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = duration,
                bufferedPositionMs = player.bufferedPosition.coerceAtLeast(0L),
                title = video?.title ?: state.title,
                queueIndex = player.currentMediaItemIndex,
                queueSize = player.mediaItemCount,
                hasNext = player.hasNextMediaItem(),
                hasPrevious = player.hasPreviousMediaItem(),
                videoWidth = videoSize.width,
                videoHeight = videoSize.height,
                pixelWidthHeightRatio = videoSize.pixelWidthHeightRatio,
                speed = player.playbackParameters.speed
            )
        }
    }

    private fun saveLastKnownPosition() {
        val videoId = currentVideoId ?: return
        val duration = lastKnownDurationMs
        val position = lastKnownPositionMs
        val persisted = if (duration > 0L && position >= duration - END_THRESHOLD_MS) {
            0L
        } else {
            position
        }
        if (persisted == lastPersistedPositionMs) return
        lastPersistedPositionMs = persisted
        appPreferences.setVideoPosition(videoId, persisted)
    }

    private fun currentVideo(): VideoItem? =
        currentVideoId?.let { id -> queue.firstOrNull { it.id == id } }
            ?: queue.getOrNull(_uiState.value.queueIndex)

    private fun VideoItem.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(contentUri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title.takeIf { it.isNotBlank() })
                    .build()
            )
            .build()

    // endregion

    private companion object {
        const val POSITION_TICK_MS = 500L
        const val POSITION_PERSIST_INTERVAL_MS = 5_000L
        const val END_THRESHOLD_MS = 10_000L
    }
}
