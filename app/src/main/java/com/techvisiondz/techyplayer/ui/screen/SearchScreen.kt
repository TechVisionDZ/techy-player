package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.LibraryOrganizer
import com.techvisiondz.techyplayer.media.model.VideoItem
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.TechyDivider
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyInlineBar
import com.techvisiondz.techyplayer.ui.component.TechySearchField
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.component.TrackRow
import com.techvisiondz.techyplayer.ui.component.VideoCard

/**
 * Unified search across songs and videos, opened from the Home header and from
 * the library bars. Results update as the user types.
 */
@Composable
fun SearchScreen(
    playbackViewModel: PlaybackViewModel,
    videoViewModel: VideoViewModel,
    onBack: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onPlayVideo: (List<VideoItem>, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val tracks by playbackViewModel.tracks.collectAsStateWithLifecycle()
    val videos by videoViewModel.videos.collectAsStateWithLifecycle()
    val favoriteIds by playbackViewModel.favoriteIds.collectAsStateWithLifecycle()
    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()

    val matchedTracks = LibraryOrganizer.filterTracks(tracks, query)
    val matchedVideos = if (query.isBlank()) {
        emptyList()
    } else {
        videos.filter { it.title.contains(query.trim(), ignoreCase = true) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TechyInlineBar(
            title = stringResource(R.string.search),
            leading = {
                TechyIconButton(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                    onClick = onBack
                )
            }
        )
        TechySearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = stringResource(R.string.search_placeholder),
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
        )

        if (query.isBlank()) {
            TechyStatePanel(
                title = stringResource(R.string.search_title),
                message = stringResource(R.string.search_body),
                icon = painterResource(R.drawable.ic_music_note)
            )
            return@Column
        }

        if (matchedTracks.isEmpty() && matchedVideos.isEmpty()) {
            TechyStatePanel(
                title = stringResource(R.string.music_no_results_title),
                message = stringResource(R.string.music_no_results_body),
                icon = painterResource(R.drawable.ic_music_note)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
        ) {
            if (matchedTracks.isNotEmpty()) {
                item {
                    com.techvisiondz.techyplayer.ui.component.TechySectionHeader(
                        title = stringResource(R.string.nav_music)
                    )
                    TechyGroup {
                        matchedTracks.take(30).forEachIndexed { index, track ->
                            TrackRow(
                                track = track,
                                isCurrent = track.id == currentTrack?.id,
                                isFavorite = favoriteIds.contains(track.id),
                                onClick = {
                                    playbackViewModel.selectTrack(track)
                                    onOpenNowPlaying()
                                },
                                onLongClick = {
                                    playbackViewModel.selectTrack(track)
                                    onOpenNowPlaying()
                                },
                                onToggleFavorite = {
                                    playbackViewModel.toggleFavorite(track.id)
                                },
                                onMore = {
                                    playbackViewModel.selectTrack(track)
                                    onOpenNowPlaying()
                                }
                            )
                            if (index != matchedTracks.take(30).lastIndex) {
                                TechyDivider(startIndent = 78.dp)
                            }
                        }
                    }
                }
            }
            if (matchedVideos.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(18.dp))
                    com.techvisiondz.techyplayer.ui.component.TechySectionHeader(
                        title = stringResource(R.string.nav_videos)
                    )
                    LazyVerticalGridPlaceholder(
                        videos = matchedVideos,
                        onPlayVideo = onPlayVideo
                    )
                }
            }
        }
    }
}

/**
 * A non-scrolling two-column mirror of the video grid used inside the search
 * list. Kept simple to avoid nested scrolling containers.
 */
@Composable
private fun LazyVerticalGridPlaceholder(
    videos: List<VideoItem>,
    onPlayVideo: (List<VideoItem>, Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        videos.chunked(2).forEach { rowVideos ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                rowVideos.forEach { video ->
                    Box(modifier = Modifier.weight(1f)) {
                        VideoCard(
                            video = video,
                            isFavorite = false,
                            onClick = {
                                val index = videos.indexOfFirst { it.id == video.id }
                                onPlayVideo(videos, index.coerceAtLeast(0))
                            },
                            onLongClick = {
                                val index = videos.indexOfFirst { it.id == video.id }
                                onPlayVideo(videos, index.coerceAtLeast(0))
                            },
                            onToggleFavorite = {}
                        )
                    }
                }
                if (rowVideos.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
