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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AlbumArtwork
import com.techvisiondz.techyplayer.ui.component.PlaylistActionsSheet
import com.techvisiondz.techyplayer.ui.component.PlaylistHeaderActions
import com.techvisiondz.techyplayer.ui.component.PlaylistTile
import com.techvisiondz.techyplayer.ui.component.TechyAlertDialog
import com.techvisiondz.techyplayer.ui.component.TechyDivider
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconBadge
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyInlineBar
import com.techvisiondz.techyplayer.ui.component.TechyPromptDialog
import com.techvisiondz.techyplayer.ui.component.TechyRow
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.component.TrackRow
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand

/**
 * Audio playlists screen. Shows the playlist grid and drills into a playlist,
 * where songs can be played, shuffled or removed.
 */
@Composable
fun PlaylistsScreen(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit,
    onOpenNowPlaying: () -> Unit
) {
    val brand = LocalTechyBrand.current
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    var openPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var actionTarget by remember { mutableStateOf<Playlist?>(null) }
    var renameTarget by remember { mutableStateOf<Playlist?>(null) }
    var deleteTarget by remember { mutableStateOf<Playlist?>(null) }

    val openPlaylist = playlists.firstOrNull { it.id == openPlaylistId }

    if (openPlaylist != null) {
        val playlistTracks = viewModel.tracksForPlaylist(openPlaylist)
        val missing = openPlaylist.trackCount - playlistTracks.size
        Column(modifier = Modifier.fillMaxSize()) {
            TechyInlineBar(
                title = openPlaylist.name,
                subtitle = pluralStringResource(
                    R.plurals.music_track_count,
                    playlistTracks.size,
                    playlistTracks.size
                ),
                leading = {
                    TechyIconButton(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        onClick = { openPlaylistId = null }
                    )
                },
                actions = {
                    TechyIconButton(
                        icon = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.playlist_options),
                        onClick = { actionTarget = openPlaylist }
                    )
                }
            )
            PlaylistHeaderActions(
                itemCount = playlistTracks.size,
                onPlay = {
                    viewModel.playPlaylist(openPlaylist)
                    onOpenNowPlaying()
                },
                onShuffle = {
                    viewModel.setShuffleEnabled(true)
                    viewModel.playPlaylist(openPlaylist)
                    onOpenNowPlaying()
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            if (missing > 0) {
                Text(
                    text = stringResource(R.string.playlist_unavailable),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp)
                )
            }
            if (playlistTracks.isEmpty()) {
                TechyStatePanel(
                    title = stringResource(R.string.playlist_empty_title),
                    message = stringResource(R.string.playlist_empty_body),
                    icon = painterResource(R.drawable.ic_playlist)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    item {
                        TechyGroup {
                            playlistTracks.forEachIndexed { index, track ->
                                TrackRow(
                                    track = track,
                                    isCurrent = track.id == currentTrack?.id,
                                    isFavorite = favoriteIds.contains(track.id),
                                    onClick = {
                                        viewModel.playPlaylist(openPlaylist, track.id)
                                        onOpenNowPlaying()
                                    },
                                    onLongClick = {
                                        viewModel.removeFromPlaylist(openPlaylist.id, track.id)
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(track.id) },
                                    onMore = {
                                        viewModel.removeFromPlaylist(openPlaylist.id, track.id)
                                    }
                                )
                                if (index != playlistTracks.lastIndex) {
                                    TechyDivider(startIndent = 78.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            TechyInlineBar(
                title = stringResource(R.string.playlists_title),
                subtitle = pluralStringResource(
                    R.plurals.playlist_count,
                    playlists.size,
                    playlists.size
                ),
                leading = {
                    TechyIconButton(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                },
                actions = {
                    TechyIconButton(
                        icon = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.playlist_create),
                        onClick = { showCreate = true },
                        tint = brand.accent
                    )
                }
            )

            if (playlists.isEmpty()) {
                TechyStatePanel(
                    title = stringResource(R.string.playlists_empty_title),
                    message = stringResource(R.string.playlists_empty_body),
                    icon = painterResource(R.drawable.ic_playlist),
                    primaryLabel = stringResource(R.string.playlist_create),
                    onPrimary = { showCreate = true }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        val playlistTracks = viewModel.tracksForPlaylist(playlist)
                        PlaylistTile(
                            playlist = playlist,
                            itemLabel = stringResource(R.string.song_label),
                            onClick = { openPlaylistId = playlist.id },
                            artwork = {
                                Box(contentAlignment = Alignment.Center) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        playlistTracks.take(2).forEach { track ->
                                            AlbumArtwork(
                                                track = track,
                                                cornerRadius = 10.dp,
                                                contentDescription = null,
                                                modifier = Modifier.size(46.dp)
                                            )
                                        }
                                        if (playlistTracks.isEmpty()) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_playlist),
                                                contentDescription = null,
                                                tint = brand.accent,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCreate) {
        TechyPromptDialog(
            title = stringResource(R.string.playlist_create_title),
            initialValue = "",
            placeholder = stringResource(R.string.playlist_name_hint),
            confirmLabel = stringResource(R.string.create),
            onConfirm = { name ->
                viewModel.createPlaylist(name)
                showCreate = false
            },
            onDismiss = { showCreate = false }
        )
    }

    actionTarget?.let { playlist ->
        PlaylistActionsSheet(
            playlist = playlist,
            itemLabel = stringResource(R.string.song_label),
            onDismiss = { actionTarget = null },
            onPlay = {
                viewModel.playPlaylist(playlist)
                actionTarget = null
                onOpenNowPlaying()
            },
            onShuffle = {
                viewModel.setShuffleEnabled(true)
                viewModel.playPlaylist(playlist)
                actionTarget = null
                onOpenNowPlaying()
            },
            onRename = {
                renameTarget = playlist
                actionTarget = null
            },
            onDelete = {
                deleteTarget = playlist
                actionTarget = null
            }
        )
    }

    renameTarget?.let { playlist ->
        TechyPromptDialog(
            title = stringResource(R.string.playlist_rename_title),
            initialValue = playlist.name,
            placeholder = stringResource(R.string.playlist_name_hint),
            confirmLabel = stringResource(R.string.save),
            onConfirm = { name ->
                viewModel.renamePlaylist(playlist.id, name)
                renameTarget = null
            },
            onDismiss = { renameTarget = null }
        )
    }

    deleteTarget?.let { playlist ->
        TechyAlertDialog(
            title = stringResource(R.string.playlist_delete_title),
            message = stringResource(R.string.playlist_delete_body, playlist.name),
            confirmLabel = stringResource(R.string.playlist_delete),
            onConfirm = {
                viewModel.deletePlaylist(playlist.id)
                if (openPlaylistId == playlist.id) openPlaylistId = null
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
            destructive = true
        )
    }

    @Suppress("UNUSED_EXPRESSION")
    tracks
}

/** Dedicated favorites section for audio. */
@Composable
fun FavoritesScreen(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit,
    onOpenNowPlaying: () -> Unit
) {
    val brand = LocalTechyBrand.current
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()

    val favorites = remember(tracks, favoriteIds) {
        tracks.filter { favoriteIds.contains(it.id) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TechyInlineBar(
            title = stringResource(R.string.home_favorites),
            subtitle = pluralStringResource(
                R.plurals.music_track_count,
                favorites.size,
                favorites.size
            ),
            leading = {
                TechyIconButton(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                    onClick = onBack
                )
            },
            actions = {
                if (favorites.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            viewModel.playCollection(favorites, shuffle = true)
                            onOpenNowPlaying()
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_shuffle),
                            contentDescription = stringResource(R.string.shuffle_play),
                            tint = brand.accent
                        )
                    }
                }
            }
        )

        if (favorites.isEmpty()) {
            TechyStatePanel(
                title = stringResource(R.string.no_favorites_title),
                message = stringResource(R.string.home_no_favorites),
                icon = painterResource(R.drawable.ic_music_note)
            )
        } else {
            PlaylistHeaderActions(
                itemCount = favorites.size,
                onPlay = {
                    viewModel.playCollection(favorites, shuffle = false)
                    onOpenNowPlaying()
                },
                onShuffle = {
                    viewModel.playCollection(favorites, shuffle = true)
                    onOpenNowPlaying()
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                item {
                    TechyGroup {
                        favorites.forEachIndexed { index, track ->
                            TrackRow(
                                track = track,
                                isCurrent = track.id == currentTrack?.id,
                                isFavorite = true,
                                onClick = {
                                    viewModel.playCollection(
                                        favorites,
                                        shuffle = false,
                                        startIndex = index
                                    )
                                    onOpenNowPlaying()
                                },
                                onLongClick = { viewModel.toggleFavorite(track.id) },
                                onToggleFavorite = { viewModel.toggleFavorite(track.id) },
                                onMore = { viewModel.toggleFavorite(track.id) }
                            )
                            if (index != favorites.lastIndex) {
                                TechyDivider(startIndent = 78.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
private fun unusedWidth() = Modifier.width(0.dp)

@Suppress("unused")
private fun unusedTouch(track: AudioTrack) = track.id
