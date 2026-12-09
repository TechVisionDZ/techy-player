package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.model.VideoItem
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.AlbumArtwork
import com.techvisiondz.techyplayer.ui.component.AlbumTile
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyLargeHeader
import com.techvisiondz.techyplayer.ui.component.TechyRoundAction
import com.techvisiondz.techyplayer.ui.component.TechySectionHeader
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.component.VideoCard
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback
import com.techvisiondz.techyplayer.ui.util.formatDuration
import com.techvisiondz.techyplayer.ui.util.greetingForHour
import java.util.Calendar

/**
 * Home dashboard. It opens with the apple-style large greeting, then a hero
 * card for the current track, quick shortcuts and horizontally scrolling rows
 * of recently played, recently added and video content.
 */
@Composable
fun HomeScreen(
    playbackViewModel: PlaybackViewModel,
    videoViewModel: VideoViewModel,
    hasAudioPermission: Boolean,
    audioPermissionDenied: Boolean,
    hasVideoPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSearch: () -> Unit,
    onPlayVideo: (List<VideoItem>, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    val tracks by playbackViewModel.tracks.collectAsStateWithLifecycle()
    val isLoading by playbackViewModel.isLoading.collectAsStateWithLifecycle()
    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val recentTracks by playbackViewModel.recentTracks.collectAsStateWithLifecycle()
    val favoriteIds by playbackViewModel.favoriteIds.collectAsStateWithLifecycle()
    val videos by videoViewModel.videos.collectAsStateWithLifecycle()

    val greeting = when (greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))) {
        com.techvisiondz.techyplayer.ui.util.Greeting.MORNING ->
            stringResource(R.string.home_greeting_morning)
        com.techvisiondz.techyplayer.ui.util.Greeting.AFTERNOON ->
            stringResource(R.string.home_greeting_afternoon)
        com.techvisiondz.techyplayer.ui.util.Greeting.EVENING ->
            stringResource(R.string.home_greeting_evening)
    }

    val recentlyAdded = remember(tracks) {
        tracks.sortedByDescending { it.dateAddedMs }
            .distinctBy { it.album to it.artist }
            .take(12)
    }
    val favorites = remember(tracks, favoriteIds) {
        tracks.filter { favoriteIds.contains(it.id) }
    }
    val heroTrack = currentTrack ?: recentTracks.firstOrNull() ?: tracks.firstOrNull()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                TechyLargeHeader(
                    title = greeting,
                    subtitle = stringResource(R.string.home_subline),
                    collapsed = collapsed,
                    actions = {
                        TechyIconButton(
                            icon = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.search),
                            onClick = onOpenSearch,
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                )
            }

            if (!hasAudioPermission) {
                item {
                    TechyStatePanel(
                        title = stringResource(R.string.audio_permission_title),
                        message = stringResource(
                            if (audioPermissionDenied) R.string.audio_permission_denied
                            else R.string.audio_permission_explanation
                        ),
                        icon = painterResource(R.drawable.ic_music_note),
                        primaryLabel = stringResource(R.string.retry_permission),
                        onPrimary = onRequestAudioPermission,
                        secondaryLabel = stringResource(R.string.open_app_settings),
                        onSecondary = onOpenAppSettings
                    )
                }
            } else if (isLoading && tracks.isEmpty()) {
                item {
                    com.techvisiondz.techyplayer.ui.component.TechyLoadingState(
                        message = stringResource(R.string.home_loading)
                    )
                }
            } else if (tracks.isEmpty()) {
                item {
                    TechyStatePanel(
                        title = stringResource(R.string.home_library_empty_title),
                        message = stringResource(R.string.home_library_empty_body),
                        icon = painterResource(R.drawable.ic_music_note),
                        primaryLabel = stringResource(R.string.retry_permission),
                        onPrimary = playbackViewModel::loadTracks
                    )
                }
            } else {
                if (heroTrack != null) {
                    item {
                        LiveHeroCard(
                            playbackViewModel = playbackViewModel,
                            heroTrack = heroTrack,
                            onOpen = onOpenNowPlaying,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 22.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ShortcutTile(
                                title = stringResource(R.string.home_favorites),
                                subtitle = pluralStringResource(
                                    R.plurals.music_track_count,
                                    favorites.size,
                                    favorites.size
                                ),
                                icon = painterResource(R.drawable.ic_music_note),
                                onClick = onOpenFavorites,
                                modifier = Modifier.weight(1f)
                            )
                            ShortcutTile(
                                title = stringResource(R.string.playlists_title),
                                subtitle = stringResource(R.string.playlists_open),
                                icon = painterResource(R.drawable.ic_playlist),
                                onClick = onOpenPlaylists,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ShortcutTile(
                                title = stringResource(R.string.nav_music),
                                subtitle = pluralStringResource(
                                    R.plurals.music_track_count,
                                    tracks.size,
                                    tracks.size
                                ),
                                icon = painterResource(R.drawable.ic_music_note),
                                onClick = onOpenMusic,
                                modifier = Modifier.weight(1f)
                            )
                            ShortcutTile(
                                title = stringResource(R.string.nav_videos),
                                subtitle = pluralStringResource(
                                    R.plurals.videos_count,
                                    videos.size,
                                    videos.size
                                ),
                                icon = painterResource(R.drawable.ic_video_library),
                                onClick = onOpenVideos,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (recentTracks.isNotEmpty()) {
                    item {
                        TechySectionHeader(
                            title = stringResource(R.string.home_recently_played),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(recentTracks, key = { it.id }) { track ->
                                AlbumTile(
                                    track = track,
                                    title = track.title.displayNameOrFallback(
                                        stringResource(R.string.unknown_title)
                                    ),
                                    subtitle = track.artist.displayNameOrFallback(
                                        stringResource(R.string.unknown_artist)
                                    ),
                                    onClick = {
                                        playbackViewModel.selectTrack(track)
                                        onOpenNowPlaying()
                                    }
                                )
                            }
                        }
                    }
                }

                if (recentlyAdded.isNotEmpty()) {
                    item {
                        TechySectionHeader(
                            title = stringResource(R.string.home_recently_added),
                            actionLabel = stringResource(R.string.see_all),
                            onAction = onOpenMusic,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(recentlyAdded, key = { "album-${it.id}" }) { track ->
                                AlbumTile(
                                    track = track,
                                    title = track.album.displayNameOrFallback(
                                        stringResource(R.string.unknown_album)
                                    ),
                                    subtitle = track.artist.displayNameOrFallback(
                                        stringResource(R.string.unknown_artist)
                                    ),
                                    onClick = { playbackViewModel.selectTrack(track) }
                                )
                            }
                        }
                    }
                }

                if (videos.isNotEmpty() && hasVideoPermission) {
                    item {
                        TechySectionHeader(
                            title = stringResource(R.string.nav_videos),
                            actionLabel = stringResource(R.string.see_all),
                            onAction = onOpenVideos,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(videos.take(8).withIndex().toList(), key = { it.value.id }) { entry ->
                                VideoCard(
                                    video = entry.value,
                                    isFavorite = false,
                                    onClick = { onPlayVideo(videos, entry.index) },
                                    onLongClick = { onPlayVideo(videos, entry.index) },
                                    onToggleFavorite = { videoViewModel.toggleFavorite(entry.value.id) },
                                    modifier = Modifier.width(230.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = stringResource(R.string.about_copyright),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun HeroCard(
    track: AudioTrack,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onOpen: () -> Unit,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    val progress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(brand.heroStart, brand.heroEnd)
                )
            )
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                track = track,
                cornerRadius = 18.dp,
                contentDescription = null,
                modifier = Modifier.size(86.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.now_playing).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = track.title.displayNameOrFallback(
                        stringResource(R.string.unknown_title)
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist.displayNameOrFallback(
                        stringResource(R.string.unknown_artist)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(3.dp)
                            .background(Color.White)
                    )
                }
                if (durationMs > 0L) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "${formatDuration(positionMs)} / ${formatDuration(durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            androidx.compose.material3.Surface(
                modifier = Modifier
                    .size(46.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable(onClick = onPlayPause),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color.White,
                contentColor = brand.heroStart,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(
                            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                        ),
                        contentDescription = stringResource(
                            if (isPlaying) R.string.pause else R.string.play
                        ),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Subscribes to the playback ticker on its own so the 500 ms progress update
 * recomposes only the hero card, not the whole Home list.
 */
@Composable
private fun LiveHeroCard(
    playbackViewModel: PlaybackViewModel,
    heroTrack: AudioTrack,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by playbackViewModel.isPlaying.collectAsStateWithLifecycle()
    val positionMs by playbackViewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by playbackViewModel.durationMs.collectAsStateWithLifecycle()
    val isCurrent = currentTrack?.id == heroTrack.id
    HeroCard(
        track = heroTrack,
        isPlaying = isPlaying && isCurrent,
        positionMs = if (isCurrent) positionMs else 0L,
        durationMs = if (isCurrent && durationMs > 0L) durationMs else heroTrack.durationMs,
        onOpen = onOpen,
        onPlayPause = {
            if (isCurrent) playbackViewModel.togglePlayPause()
            else playbackViewModel.selectTrack(heroTrack)
        },
        modifier = modifier
    )
}

@Composable
private fun ShortcutTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.painter.Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    androidx.compose.material3.Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(brand.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = brand.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
