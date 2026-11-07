package com.techvisiondz.techyplayer.media.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.techvisiondz.techyplayer.data.LyricsRepository
import com.techvisiondz.techyplayer.data.LyricsSearchResult
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.model.Lyrics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class LyricsStatus {
    IDLE,
    LOADING,
    READY,
    NOT_FOUND,
    ERROR
}

data class LyricsUiState(
    val track: AudioTrack? = null,
    val status: LyricsStatus = LyricsStatus.IDLE,
    val lyrics: Lyrics? = null,
    val isSearching: Boolean = false,
    val searchResults: List<LyricsSearchResult> = emptyList(),
    val searchAttempted: Boolean = false
)

/**
 * Loads lyrics for the current song. Embedded tags are checked first; the
 * online provider is only used when no embedded lyrics exist. Manual searches
 * are independent of the automatic load so a user can always retry.
 */
class LyricsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LyricsRepository(application)
    private val _state = MutableStateFlow(LyricsUiState())
    val state: StateFlow<LyricsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var searchJob: Job? = null

    fun loadForTrack(track: AudioTrack?, force: Boolean = false) {
        val current = _state.value
        if (!force && current.track?.id == track?.id &&
            current.status != LyricsStatus.IDLE
        ) {
            return
        }
        loadJob?.cancel()
        if (track == null) {
            _state.value = LyricsUiState()
            return
        }

        _state.value = LyricsUiState(track = track, status = LyricsStatus.LOADING)
        loadJob = viewModelScope.launch {
            try {
                // Online lookups are only made when the user explicitly starts
                // a search, so opening or changing a song never sends data out.
                val embedded = repository.loadEmbedded(track)
                _state.value = LyricsUiState(
                    track = track,
                    status = if (embedded != null) {
                        LyricsStatus.READY
                    } else {
                        LyricsStatus.NOT_FOUND
                    },
                    lyrics = embedded
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _state.value = LyricsUiState(
                    track = track,
                    status = LyricsStatus.ERROR
                )
            }
        }
    }

    fun retry() {
        val track = _state.value.track ?: return
        loadForTrack(track, force = true)
    }

    fun search(title: String, artist: String) {
        val track = _state.value.track
        if (title.isBlank() && artist.isBlank()) return
        searchJob?.cancel()
        _state.value = _state.value.copy(
            isSearching = true,
            searchAttempted = true,
            searchResults = emptyList()
        )
        searchJob = viewModelScope.launch {
            try {
                val results = repository.search(
                    title.ifBlank { track?.title.orEmpty() },
                    artist.ifBlank { track?.artist.orEmpty() }
                )
                _state.value = _state.value.copy(
                    isSearching = false,
                    searchResults = results
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    isSearching = false,
                    searchResults = emptyList()
                )
            }
        }
    }

    fun useSearchResult(result: LyricsSearchResult) {
        viewModelScope.launch {
            val lyrics = repository.lyricsFor(result)
            _state.value = _state.value.copy(
                status = if (lyrics != null) LyricsStatus.READY else LyricsStatus.NOT_FOUND,
                lyrics = lyrics,
                searchResults = emptyList(),
                searchAttempted = false
            )
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _state.value = _state.value.copy(
            isSearching = false,
            searchResults = emptyList(),
            searchAttempted = false
        )
    }
}
