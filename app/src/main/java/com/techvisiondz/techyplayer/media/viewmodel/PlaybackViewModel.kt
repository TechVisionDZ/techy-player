package com.techvisiondz.techyplayer.media.viewmodel

import android.app.Application
import android.content.ComponentName
import android.database.ContentObserver
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import com.techvisiondz.techyplayer.data.AppPreferences
import com.techvisiondz.techyplayer.data.AudioRepository
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.data.PlaylistRepository
import com.techvisiondz.techyplayer.data.RepeatMode
import com.techvisiondz.techyplayer.media.PlaybackCommands
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.model.EqualizerBand
import com.techvisiondz.techyplayer.media.model.EqualizerState
import com.techvisiondz.techyplayer.media.model.QueueEntry
import com.techvisiondz.techyplayer.media.service.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutionException

/**
 * ViewModel for managing playback state and the music library.
 *
 * The playback engine is owned exclusively by [PlaybackService]. This class only
 * holds a [MediaController] and exposes observable state to Compose. Advanced
 * features (equalizer, sleep timer) also go through MediaController custom
 * commands, never through a second player instance.
 */
class PlaybackViewModel(application: Application) : AndroidViewModel(application) {

    private val audioRepository = AudioRepository(application)
    private val appPreferences = AppPreferences(application)
    private val playlistRepository = PlaylistRepository(application)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    /**
     * True while audio is playing or is about to play (including buffering).
     * Used by playback-safe UI decisions; false when paused, idle or ended.
     */
    private val _isPlaybackActive = MutableStateFlow(false)
    val isPlaybackActive: StateFlow<Boolean> = _isPlaybackActive.asStateFlow()

    private val _currentTrack = MutableStateFlow<AudioTrack?>(null)
    val currentTrack: StateFlow<AudioTrack?> = _currentTrack.asStateFlow()

    private val _tracks = MutableStateFlow<List<AudioTrack>>(emptyList())
    val tracks: StateFlow<List<AudioTrack>> = _tracks.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadError = MutableStateFlow(false)
    val loadError: StateFlow<Boolean> = _loadError.asStateFlow()

    private val _playbackError = MutableStateFlow(false)
    val playbackError: StateFlow<Boolean> = _playbackError.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(appPreferences.shuffleEnabled)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(appPreferences.repeatMode)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    private val _favoriteIds = MutableStateFlow(appPreferences.favoriteIds())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private val _recentTrackIds = MutableStateFlow(appPreferences.recentTrackIds())
    val recentTrackIds: StateFlow<List<String>> = _recentTrackIds.asStateFlow()

    private val _recentTracks = MutableStateFlow<List<AudioTrack>>(emptyList())
    val recentTracks: StateFlow<List<AudioTrack>> = _recentTracks.asStateFlow()

    private val _playlists = MutableStateFlow(playlistRepository.getPlaylists())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _queue = MutableStateFlow<List<QueueEntry>>(emptyList())
    val queue: StateFlow<List<QueueEntry>> = _queue.asStateFlow()

    private val _currentQueueIndex = MutableStateFlow(-1)
    val currentQueueIndex: StateFlow<Int> = _currentQueueIndex.asStateFlow()

    private val _equalizerState = MutableStateFlow(EqualizerState())
    val equalizerState: StateFlow<EqualizerState> = _equalizerState.asStateFlow()

    private val _sleepTimerRemainingMs = MutableStateFlow<Long?>(null)
    val sleepTimerRemainingMs: StateFlow<Long?> = _sleepTimerRemainingMs.asStateFlow()

    private var sleepTimerEndElapsedMs: Long? = null

    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var pendingSelection: AudioTrack? = null
    private var lastRecordedMediaId: String? = null

    /** Id -> track index, rebuilt only when the library changes. */
    private var tracksById: Map<String, AudioTrack> = emptyMap()

    /** Set when the player timeline changes so the queue is not rebuilt per tick. */
    private var queueDirty = true

    /** Coalesces the bursts of MediaStore notifications into one reload. */
    private var reloadJob: Job? = null

    /**
     * Keeps All/Artists/Albums/Folders synchronized when files are added,
     * removed or renamed outside the app.
     */
    private val libraryObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            reloadJob?.cancel()
            reloadJob = viewModelScope.launch {
                delay(LIBRARY_RELOAD_DEBOUNCE_MS)
                loadTracks()
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            syncPlaybackState()
        }

        override fun onTimelineChanged(timeline: Timeline, reason: Int) {
            queueDirty = true
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            queueDirty = true
        }

        override fun onPlayerError(error: PlaybackException) {
            _playbackError.value = true
            Log.w(TAG, "Audio playback failed", error)
        }
    }

    init {
        refreshRecentTracks()
        connectToPlaybackService()
        runCatching {
            getApplication<Application>().contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                true,
                libraryObserver
            )
        }.onFailure { Log.w(TAG, "Unable to observe the audio library", it) }
        viewModelScope.launch {
            while (isActive) {
                // Position and countdown only need frequent updates while active.
                val shouldTick = _isPlaying.value || _sleepTimerRemainingMs.value != null
                if (shouldTick) syncPlaybackState()
                delay(if (shouldTick) 500L else 1_000L)
            }
        }
    }

    // region Playback connection

    private fun connectToPlaybackService() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                controller = future.get().also { it.addListener(playerListener) }
                controller?.let { player ->
                    player.shuffleModeEnabled = appPreferences.shuffleEnabled
                    player.repeatMode = appPreferences.repeatMode.toPlayerRepeatMode()
                }
                syncPlaybackState()
                refreshEqualizer()
                pendingSelection?.let { track ->
                    pendingSelection = null
                    selectTrack(track)
                }
            } catch (exception: ExecutionException) {
                Log.e(TAG, "Unable to connect to the playback service", exception.cause ?: exception)
            } catch (exception: InterruptedException) {
                Thread.currentThread().interrupt()
                Log.w(TAG, "Interrupted while connecting to the playback service", exception)
            }
        }, androidx.core.content.ContextCompat.getMainExecutor(context))
    }

    // endregion

    // region Library

    fun loadTracks() {
        viewModelScope.launch {
            _isLoading.value = true
            _loadError.value = false
            try {
                val discoveredTracks = withContext(Dispatchers.IO) {
                    audioRepository.getAllTracks()
                }
                _tracks.value = discoveredTracks
                tracksById = discoveredTracks.associateBy { it.id }
                queueDirty = true
                refreshRecentTracks()
                syncPlaybackState()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _loadError.value = true
                Log.w(TAG, "Unable to load the audio library", exception)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectTrack(track: AudioTrack) {
        val library = _tracks.value
        val startIndex = library.indexOfFirst { it.id == track.id }
        if (startIndex < 0) {
            playTracks(listOf(track), 0)
        } else {
            playTracks(library, startIndex)
        }
    }

    /**
     * Replaces the Media3 queue with [tracks] and starts at [startIndex]. Used by
     * the library and by playlists (play all / play from a specific song).
     */
    fun playTracks(tracks: List<AudioTrack>, startIndex: Int = 0) {
        val requestedId = tracks.getOrNull(startIndex)?.id
        val playable = tracks.filter { it.contentUri != null }
        if (playable.isEmpty()) return

        val playbackController = controller
        if (playbackController == null) {
            pendingSelection = playable.getOrNull(startIndex) ?: playable.first()
            return
        }

        val playableStartIndex = playable
            .indexOfFirst { it.id == requestedId }
            .takeIf { it >= 0 }
            ?: startIndex.coerceIn(0, playable.lastIndex)

        playbackController.setMediaItems(
            playable.map { it.toMediaItem() },
            playableStartIndex,
            0L
        )
        playbackController.prepare()
        playbackController.play()
        syncPlaybackState()
    }

    // endregion

    // region Transport

    fun togglePlayPause() {
        controller?.let { player ->
            if (player.isPlaying || player.playWhenReady) {
                player.pause()
                _isPlaybackActive.value = false
            } else {
                player.play()
                _isPlaybackActive.value = true
            }
        }
    }

    /**
     * Pauses music without altering the queue. Used when a local video starts so
     * the two players never output audio at the same time.
     */
    fun pausePlayback() {
        controller?.let { player ->
            if (player.isPlaying || player.playWhenReady) {
                player.pause()
                _isPlaybackActive.value = false
            }
        }
    }

    fun consumePlaybackError() {
        _playbackError.value = false
    }

    fun skipToNext() {
        controller?.seekToNextMediaItem()
    }

    fun skipToPrevious() {
        controller?.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) {
        controller?.let { player ->
            val duration = player.duration.takeIf { it >= 0L } ?: Long.MAX_VALUE
            player.seekTo(positionMs.coerceIn(0L, duration))
            syncPlaybackState()
        }
    }

    fun setShuffleEnabled(enabled: Boolean) {
        _shuffleEnabled.value = enabled
        appPreferences.shuffleEnabled = enabled
        controller?.shuffleModeEnabled = enabled
    }

    fun setRepeatMode(mode: RepeatMode) {
        _repeatMode.value = mode
        appPreferences.repeatMode = mode
        controller?.repeatMode = mode.toPlayerRepeatMode()
    }

    fun cycleRepeatMode() {
        setRepeatMode(
            when (_repeatMode.value) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
        )
    }

    fun toggleFavorite(trackId: String) {
        _favoriteIds.value = appPreferences.toggleFavorite(trackId)
    }

    // endregion

    // region Queue

    fun addToQueue(track: AudioTrack) {
        val player = controller ?: return
        player.addMediaItem(track.toMediaItem())
        player.prepareIfIdle()
        syncPlaybackState()
    }

    fun playNext(track: AudioTrack) {
        val player = controller ?: return
        val insertIndex = (player.currentMediaItemIndex + 1)
            .coerceIn(0, player.mediaItemCount)
        player.addMediaItem(insertIndex, track.toMediaItem())
        player.prepareIfIdle()
        syncPlaybackState()
    }

    fun playQueueItem(index: Int) {
        val player = controller ?: return
        if (index !in 0 until player.mediaItemCount) return
        player.seekToDefaultPosition(index)
        player.prepareIfIdle()
        player.play()
        syncPlaybackState()
    }

    fun removeQueueItem(index: Int) {
        val player = controller ?: return
        if (index !in 0 until player.mediaItemCount) return
        player.removeMediaItem(index)
        syncPlaybackState()
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val player = controller ?: return
        if (fromIndex !in 0 until player.mediaItemCount) return
        if (toIndex !in 0 until player.mediaItemCount) return
        if (fromIndex == toIndex) return
        player.moveMediaItem(fromIndex, toIndex)
        syncPlaybackState()
    }

    // endregion

    // region Playlists

    fun createPlaylist(name: String): Boolean {
        val created = playlistRepository.createPlaylist(name) ?: return false
        publishPlaylists(_playlists.value + created)
        return true
    }

    fun createPlaylistWithTrack(name: String, trackId: String): Boolean {
        val created = playlistRepository.createPlaylist(name) ?: return false
        publishPlaylists(playlistRepository.addTrack(created.id, trackId))
        return true
    }

    fun renamePlaylist(playlistId: String, name: String) {
        publishPlaylists(playlistRepository.renamePlaylist(playlistId, name))
    }

    fun deletePlaylist(playlistId: String) {
        publishPlaylists(playlistRepository.deletePlaylist(playlistId))
    }

    fun addToPlaylist(playlistId: String, trackId: String) {
        publishPlaylists(playlistRepository.addTrack(playlistId, trackId))
    }

    fun removeFromPlaylist(playlistId: String, trackId: String) {
        publishPlaylists(playlistRepository.removeTrack(playlistId, trackId))
    }

    fun tracksForPlaylist(playlist: Playlist): List<AudioTrack> =
        playlist.trackIds.mapNotNull { tracksById[it] }

    /** Bulk add used by the library multi-selection toolbar. */
    fun addTracksToPlaylist(playlistId: String, trackIds: List<String>) {
        if (trackIds.isEmpty()) return
        publishPlaylists(playlistRepository.addTracks(playlistId, trackIds))
    }

    /** Resolves a set of track ids against the current library. */
    fun tracksForIds(ids: Collection<String>): List<AudioTrack> {
        if (ids.isEmpty()) return emptyList()
        return ids.mapNotNull { tracksById[it] }
    }

    val favoriteTracks: List<AudioTrack>
        get() {
            val favorites = _favoriteIds.value
            return _tracks.value.filter { favorites.contains(it.id) }
        }

    /** Starts a collection with an explicit shuffle preference. */
    fun playCollection(tracks: List<AudioTrack>, shuffle: Boolean, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        setShuffleEnabled(shuffle)
        playTracks(tracks, startIndex.coerceIn(0, tracks.lastIndex))
    }

    /** Reloads the library after files were deleted through MediaStore. */
    fun refreshAfterDeletion() {
        loadTracks()
    }

    fun playPlaylist(playlist: Playlist, startTrackId: String? = null) {
        val playlistTracks = tracksForPlaylist(playlist)
        if (playlistTracks.isEmpty()) return
        val startIndex = startTrackId
            ?.let { id -> playlistTracks.indexOfFirst { it.id == id } }
            ?.takeIf { it >= 0 }
            ?: 0
        playTracks(playlistTracks, startIndex)
    }

    private fun publishPlaylists(playlists: List<Playlist>) {
        _playlists.value = playlists.sortedBy { it.createdAtMs }
    }

    // endregion

    // region Equalizer

    fun refreshEqualizer() {
        sendCustomCommand(PlaybackCommands.EQUALIZER_QUERY) { bundle ->
            publishEqualizerState(bundle)
        }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        sendCustomCommand(
            PlaybackCommands.EQUALIZER_SET_ENABLED,
            Bundle().apply { putBoolean(PlaybackCommands.ARG_ENABLED, enabled) }
        ) { bundle -> publishEqualizerState(bundle) }
    }

    fun setEqualizerPreset(presetIndex: Int) {
        sendCustomCommand(
            PlaybackCommands.EQUALIZER_SET_PRESET,
            Bundle().apply { putInt(PlaybackCommands.ARG_PRESET_INDEX, presetIndex) }
        ) { bundle -> publishEqualizerState(bundle) }
    }

    fun setEqualizerBandLevel(bandIndex: Int, levelMb: Int) {
        sendCustomCommand(
            PlaybackCommands.EQUALIZER_SET_BAND,
            Bundle().apply {
                putInt(PlaybackCommands.ARG_BAND_INDEX, bandIndex)
                putInt(PlaybackCommands.ARG_BAND_LEVEL_MB, levelMb)
            }
        ) { bundle -> publishEqualizerState(bundle) }
    }

    private fun publishEqualizerState(bundle: Bundle) {
        val centers = bundle.getIntArray(PlaybackCommands.RESULT_BAND_CENTERS_MHZ)
            ?: IntArray(0)
        val levels = bundle.getIntArray(PlaybackCommands.RESULT_BAND_LEVELS_MB)
            ?: IntArray(0)
        val bands = centers.indices.map { index ->
            EqualizerBand(
                index = index,
                centerMhz = centers[index],
                levelMb = levels.getOrElse(index) { 0 }
            )
        }
        _equalizerState.value = EqualizerState(
            queried = true,
            supported = bundle.getBoolean(PlaybackCommands.RESULT_SUPPORTED, false),
            enabled = bundle.getBoolean(PlaybackCommands.RESULT_ENABLED, false),
            bands = bands,
            presets = bundle.getStringArrayList(PlaybackCommands.RESULT_PRESETS).orEmpty(),
            presetIndex = bundle.getInt(
                PlaybackCommands.RESULT_PRESET_INDEX,
                PlaybackCommands.CUSTOM_PRESET
            ),
            minLevelMb = bundle.getInt(PlaybackCommands.RESULT_BAND_MIN_MB, -1500),
            maxLevelMb = bundle.getInt(PlaybackCommands.RESULT_BAND_MAX_MB, 1500)
        )
    }

    // endregion

    // region Sleep timer

    /**
     * The countdown shown in the UI is derived from an elapsed-realtime
     * deadline, while the service owns the actual timer. The service keeps
     * running when the app is backgrounded and pauses playback on expiry.
     */
    fun startSleepTimer(durationMs: Long) {
        if (durationMs <= 0L) return
        val controller = controller ?: return
        sleepTimerEndElapsedMs = SystemClock.elapsedRealtime() + durationMs
        _sleepTimerRemainingMs.value = durationMs
        sendCustomCommand(
            PlaybackCommands.SLEEP_TIMER_SET,
            Bundle().apply { putLong(PlaybackCommands.ARG_DURATION_MS, durationMs) }
        )
    }

    fun cancelSleepTimer() {
        sleepTimerEndElapsedMs = null
        _sleepTimerRemainingMs.value = null
        sendCustomCommand(PlaybackCommands.SLEEP_TIMER_CANCEL)
    }

    private fun updateSleepTimerRemaining() {
        val deadline = sleepTimerEndElapsedMs ?: return
        val remaining = deadline - SystemClock.elapsedRealtime()
        if (remaining <= 0L) {
            sleepTimerEndElapsedMs = null
            _sleepTimerRemainingMs.value = null
        } else {
            _sleepTimerRemainingMs.value = remaining
        }
    }

    // endregion

    private fun sendCustomCommand(
        command: String,
        args: Bundle = Bundle.EMPTY,
        onResult: ((Bundle) -> Unit)? = null
    ) {
        val player = controller ?: return
        val future = player.sendCustomCommand(SessionCommand(command, Bundle.EMPTY), args)
        future.addListener({
            runCatching { future.get() }
                .onSuccess { result ->
                    if (result.resultCode == SessionResult.RESULT_SUCCESS) {
                        onResult?.invoke(result.extras)
                    }
                }
                .onFailure { Log.w(TAG, "Custom command failed: $command", it) }
        }, androidx.core.content.ContextCompat.getMainExecutor(getApplication()))
    }

    private fun refreshRecentTracks() {
        _recentTracks.value = _recentTrackIds.value.mapNotNull { tracksById[it] }
    }

    private fun syncPlaybackState() {
        val player = controller
        val wasPlaying = _isPlaying.value
        val nowPlaying = player?.isPlaying == true
        _isPlaying.value = nowPlaying
        _isPlaybackActive.value = player != null &&
            player.playbackState != Player.STATE_IDLE &&
            player.playbackState != Player.STATE_ENDED &&
            (player.isPlaying || player.playWhenReady)
        _positionMs.value = player?.currentPosition?.coerceAtLeast(0L) ?: 0L
        _durationMs.value = player?.duration?.takeIf { it >= 0L } ?: 0L
        if (player != null) {
            _shuffleEnabled.value = player.shuffleModeEnabled
            _repeatMode.value = player.repeatMode.toAppRepeatMode()
        }
        if (nowPlaying && !wasPlaying && !_equalizerState.value.supported) {
            // The effect may only become available once a track is playing.
            refreshEqualizer()
        }
        val mediaId = player?.currentMediaItem?.mediaId
        if (mediaId != null && mediaId != lastRecordedMediaId) {
            lastRecordedMediaId = mediaId
            _recentTrackIds.value = appPreferences.recordPlayed(mediaId)
            refreshRecentTracks()
        }
        _currentTrack.value = mediaId?.let { tracksById[it] }
        syncQueue(player)
        updateSleepTimerRemaining()
    }

    private fun syncQueue(player: Player?) {
        if (player == null) {
            if (_queue.value.isNotEmpty()) _queue.value = emptyList()
            _currentQueueIndex.value = -1
            return
        }

        val count = player.mediaItemCount
        if (queueDirty || _queue.value.size != count) {
            queueDirty = false
            val index = tracksById
            val entries = buildList(count) {
                for (position in 0 until count) {
                    val item = player.getMediaItemAt(position)
                    val track = index[item.mediaId]
                    add(
                        QueueEntry(
                            index = position,
                            mediaId = item.mediaId,
                            track = track,
                            title = track?.title
                                ?: item.mediaMetadata.title?.toString().orEmpty(),
                            artist = track?.artist
                                ?: item.mediaMetadata.artist?.toString().orEmpty(),
                            durationMs = track?.durationMs ?: 0L
                        )
                    )
                }
            }
            if (_queue.value != entries) _queue.value = entries
        }
        val currentIndex =
            player.currentMediaItemIndex.takeIf { it in 0 until count } ?: -1
        if (_currentQueueIndex.value != currentIndex) {
            _currentQueueIndex.value = currentIndex
        }
    }

    override fun onCleared() {
        runCatching {
            getApplication<Application>().contentResolver.unregisterContentObserver(libraryObserver)
        }
        controller?.removeListener(playerListener)
        controllerFuture?.let(MediaController::releaseFuture)
        controller = null
        controllerFuture = null
        pendingSelection = null
        super.onCleared()
    }

    private fun AudioTrack.toMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(id)
            .setUri(contentUri.toString())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title.takeIf { it.isNotBlank() })
                    .setArtist(artist.takeIf { it.isNotBlank() })
                    .setAlbumTitle(album.takeIf { it.isNotBlank() })
                    .setArtworkUri(albumArtUri)
                    .build()
            )
            .build()

    private fun Player.prepareIfIdle() {
        if (mediaItemCount > 0 && playbackState == Player.STATE_IDLE) {
            prepare()
        }
    }

    private fun RepeatMode.toPlayerRepeatMode(): Int = when (this) {
        RepeatMode.OFF -> Player.REPEAT_MODE_OFF
        RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        RepeatMode.ONE -> Player.REPEAT_MODE_ONE
    }

    private fun Int.toAppRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }

    private companion object {
        const val TAG = "PlaybackViewModel"
        const val LIBRARY_RELOAD_DEBOUNCE_MS = 350L
    }
}
