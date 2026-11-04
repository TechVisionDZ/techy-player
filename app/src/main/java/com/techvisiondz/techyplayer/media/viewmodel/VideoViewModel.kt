package com.techvisiondz.techyplayer.media.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
 * Read-only ViewModel backing the Video Library. Playback lives in
 * [com.techvisiondz.techyplayer.media.viewmodel.VideoPlayerViewModel].
 */
class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private val videoRepository = VideoRepository(application)

    private val _videos = MutableStateFlow<List<VideoItem>>(emptyList())
    val videos: StateFlow<List<VideoItem>> = _videos.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadError = MutableStateFlow(false)
    val loadError: StateFlow<Boolean> = _loadError.asStateFlow()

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

    private companion object {
        const val TAG = "VideoViewModel"
    }
}
