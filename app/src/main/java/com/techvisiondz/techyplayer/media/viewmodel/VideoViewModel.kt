package com.techvisiondz.techyplayer.media.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.techvisiondz.techyplayer.data.AppPreferences
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.data.PlaylistRepository
import com.techvisiondz.techyplayer.data.VideoRepository
import com.techvisiondz.techyplayer.media.model.VideoItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Backing ViewModel for the Video Library: media discovery, video playlists and
 * video favorites. Playback itself lives in [VideoPlayerViewModel].
 *
 * Playlists and favorites store MediaStore ids, so they survive restarts and
 * automatically drop entries that no longer exist on the device.
 */
class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private val videoRepository = VideoRepository(application)
    private val appPreferences = AppPreferences(application)
    private val playlistRepository =
        PlaylistRepository(application, PlaylistRepository.VIDEO_STORE)

    private val _videos = MutableStateFlow<List<VideoItem>>(emptyList())
    val videos: StateFlow<List<VideoItem>> = _videos.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadError = MutableStateFlow(false)
    val loadError: StateFlow<Boolean> = _loadError.asStateFlow()

    private val _playlists = MutableStateFlow(playlistRepository.getPlaylists())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _favoriteIds = MutableStateFlow(appPreferences.videoFavoriteIds())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private var hasLoaded = false

    fun loadVideos(force: Boolean = false) {
        if (hasLoaded && !force) return
        hasLoaded = true
        viewModelScope.launch {
            _isLoading.value = true
            _loadError.value = false
            try {
                val discovered = withContext(Dispatchers.IO) {
                    videoRepository.getAllVideos()
                }
                _videos.value = discovered
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _loadError.value = true
                Log.w(TAG, "Unable to load the video library", exception)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Reloads after a deletion or when returning to the library. */
    fun refresh() = loadVideos(force = true)

    fun hasReadPermission(): Boolean = videoRepository.hasReadPermission()

    // region Favorites

    fun toggleFavorite(videoId: Long) {
        _favoriteIds.value = appPreferences.toggleVideoFavorite(videoId)
    }

    fun isFavorite(videoId: Long): Boolean = _favoriteIds.value.contains(videoId.toString())

    val favoriteVideos: List<VideoItem>
        get() {
            val favorites = _favoriteIds.value
            return _videos.value.filter { favorites.contains(it.id.toString()) }
        }

    fun videosForIds(ids: Collection<String>): List<VideoItem> {
        if (ids.isEmpty()) return emptyList()
        val byId = _videos.value.associateBy { it.id.toString() }
        return ids.mapNotNull { byId[it] }
    }

    // endregion

    // region Playlists

    fun createPlaylist(name: String): Boolean {
        val created = playlistRepository.createPlaylist(name) ?: return false
        publish(_playlists.value + created)
        return true
    }

    fun createPlaylistWithVideo(name: String, videoId: Long): Boolean {
        val created = playlistRepository.createPlaylist(name) ?: return false
        publish(playlistRepository.addTrack(created.id, videoId.toString()))
        return true
    }

    fun renamePlaylist(playlistId: String, name: String) {
        publish(playlistRepository.renamePlaylist(playlistId, name))
    }

    fun deletePlaylist(playlistId: String) {
        publish(playlistRepository.deletePlaylist(playlistId))
    }

    fun addVideo(playlistId: String, videoId: Long) {
        publish(playlistRepository.addTrack(playlistId, videoId.toString()))
    }

    fun addVideos(playlistId: String, videoIds: List<Long>) {
        publish(
            playlistRepository.addTracks(playlistId, videoIds.map { it.toString() })
        )
    }

    fun removeVideo(playlistId: String, videoId: Long) {
        publish(playlistRepository.removeTrack(playlistId, videoId.toString()))
    }

    fun videosForPlaylist(playlist: Playlist): List<VideoItem> =
        videosForIds(playlist.trackIds)

    private fun publish(playlists: List<Playlist>) {
        _playlists.value = playlists.sortedBy { it.createdAtMs }
    }

    // endregion

    /** Finds a video by its content URI before playback starts. */
    fun findVideo(uri: Uri): VideoItem? = _videos.value.firstOrNull { it.contentUri == uri }

    private companion object {
        const val TAG = "VideoViewModel"
    }
}
