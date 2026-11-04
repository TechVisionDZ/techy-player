package com.techvisiondz.techyplayer.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AddToPlaylistDialog
import com.techvisiondz.techyplayer.ui.component.DeletePlaylistDialog
import com.techvisiondz.techyplayer.ui.component.EmptyState
import com.techvisiondz.techyplayer.ui.component.PlaylistNameDialog
import com.techvisiondz.techyplayer.ui.component.TrackRow

/**
 * Local playlist browser with an internal list/detail transition. Playlists are
 * persisted by [com.techvisiondz.techyplayer.data.PlaylistRepository].
 */
@Composable
fun PlaylistsScreen(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()

    var selectedPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var renameTargetId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteTargetId by rememberSaveable { mutableStateOf<String?>(null) }
    var addToPlaylistTrackId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedPlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }
    val renameTarget = playlists.firstOrNull { it.id == renameTargetId }
    val deleteTarget = playlists.firstOrNull { it.id == deleteTargetId }

    LaunchedEffect(playlists, selectedPlaylistId) {
        if (selectedPlaylistId != null && selectedPlaylist == null) {
            selectedPlaylistId = null
        }
    }

    BackHandler {
        if (selectedPlaylistId != null) {
            selectedPlaylistId = null
        } else {
            onBack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        if (selectedPlaylist != null) {
            PlaylistDetailHeader(
                playlist = selectedPlaylist,
                onBack = { selectedPlaylistId = null },
                onRename = { renameTargetId = selectedPlaylist.id },
                onDelete = { deleteTargetId = selectedPlaylist.id }
            )

            val playlistTracks = viewModel.tracksForPlaylist(selectedPlaylist)
            if (playlistTracks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        iconRes = R.drawable.ic_playlist,
                        title = stringResource(
                            if (selectedPlaylist.trackIds.isEmpty()) {
                                R.string.playlist_empty_title
                            } else {
                                R.string.playlist_unavailable
                            }
                        ),
                        description = stringResource(
                            if (selectedPlaylist.trackIds.isEmpty()) {
                                R.string.playlist_empty_body
                            } else {
                                R.string.playlist_unavailable_body
                            }
                        )
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                viewModel.playPlaylist(selectedPlaylist)
                                onOpenNowPlaying()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.playlist_play_all))
                        }
                    }
                    if (playlistTracks.size < selectedPlaylist.trackCount) {
                        item {
                            Text(
                                text = stringResource(R.string.playlist_unavailable),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }
                    items(playlistTracks, key = { it.id }) { track ->
                        TrackRow(
                            track = track,
                            isCurrent = currentTrack?.id == track.id,
                            isPlaying = isPlaying,
                            isFavorite = track.id in favoriteIds,
                            onSelect = {
                                viewModel.playPlaylist(selectedPlaylist, track.id)
                                onOpenNowPlaying()
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(track.id) },
                            onPlayNext = { viewModel.playNext(track) },
                            onAddToQueue = { viewModel.addToQueue(track) },
                            onAddToPlaylist = { addToPlaylistTrackId = track.id },
                            onRemoveFromPlaylist = {
                                viewModel.removeFromPlaylist(selectedPlaylist.id, track.id)
                            }
                        )
                    }
                }
            }
        } else {
            PlaylistsListHeader(
                onBack = onBack,
                onCreate = { showCreateDialog = true }
            )

            if (playlists.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        iconRes = R.drawable.ic_playlist,
                        title = stringResource(R.string.playlists_empty_title),
                        description = stringResource(R.string.playlists_empty_body),
                        actionLabel = stringResource(R.string.playlist_create),
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(playlists, key = { it.id }) { playlist ->
                        PlaylistCard(
                            playlist = playlist,
                            onClick = { selectedPlaylistId = playlist.id },
                            onRename = { renameTargetId = playlist.id },
                            onDelete = { deleteTargetId = playlist.id }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        PlaylistNameDialog(
            title = stringResource(R.string.playlist_create_title),
            confirmLabel = stringResource(R.string.create),
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                viewModel.createPlaylist(name)
                showCreateDialog = false
            }
        )
    }

    if (renameTarget != null) {
        PlaylistNameDialog(
            title = stringResource(R.string.playlist_rename_title),
            confirmLabel = stringResource(R.string.save),
            initialName = renameTarget.name,
            onDismiss = { renameTargetId = null },
            onConfirm = { name ->
                viewModel.renamePlaylist(renameTarget.id, name)
                renameTargetId = null
            }
        )
    }

    if (deleteTarget != null) {
        DeletePlaylistDialog(
            playlist = deleteTarget,
            onDismiss = { deleteTargetId = null },
            onConfirm = {
                if (selectedPlaylistId == deleteTarget.id) selectedPlaylistId = null
                viewModel.deletePlaylist(deleteTarget.id)
                deleteTargetId = null
            }
        )
    }

    val addTrack = tracks.firstOrNull { it.id == addToPlaylistTrackId }
    if (addTrack != null) {
        AddToPlaylistDialog(
            playlists = playlists,
            trackTitle = addTrack.title,
            onDismiss = { addToPlaylistTrackId = null },
            onPickPlaylist = { playlist ->
                viewModel.addToPlaylist(playlist.id, addTrack.id)
                addToPlaylistTrackId = null
            },
            onCreatePlaylist = { name ->
                viewModel.createPlaylistWithTrack(name, addTrack.id)
                addToPlaylistTrackId = null
            }
        )
    }
}

@Composable
private fun PlaylistsListHeader(onBack: () -> Unit, onCreate: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back)
            )
        }
        Text(
            text = stringResource(R.string.playlists_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onCreate) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.playlist_create)
            )
        }
    }
}

@Composable
private fun PlaylistDetailHeader(
    playlist: Playlist,
    onBack: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.playlist_options)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.playlist_rename)) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.playlist_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
        Text(
            text = pluralStringResource(
                R.plurals.music_track_count,
                playlist.trackCount,
                playlist.trackCount
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
        )
    }
}

@Composable
private fun PlaylistCard(
    playlist: Playlist,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_playlist),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.music_track_count,
                        playlist.trackCount,
                        playlist.trackCount
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = stringResource(R.string.playlist_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.playlist_rename)) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.playlist_delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
