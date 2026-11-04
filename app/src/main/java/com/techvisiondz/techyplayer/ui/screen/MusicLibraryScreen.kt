package com.techvisiondz.techyplayer.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.ComponentActivity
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AddToPlaylistDialog
import com.techvisiondz.techyplayer.ui.component.EmptyState
import com.techvisiondz.techyplayer.ui.component.LoadingState
import com.techvisiondz.techyplayer.ui.component.PermissionPrompt
import com.techvisiondz.techyplayer.ui.component.ScreenHeader
import com.techvisiondz.techyplayer.ui.component.TrackRow
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback

@Composable
fun MusicLibraryScreen(
    viewModel: PlaybackViewModel,
    hasAudioPermission: Boolean,
    permissionDenied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onNowPlaying: () -> Unit,
    onOpenPlaylists: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val loadError by viewModel.loadError.collectAsStateWithLifecycle()
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var addToPlaylistTrackId by rememberSaveable { mutableStateOf<String?>(null) }
    val filteredTracks = remember(tracks, searchQuery) {
        val query = searchQuery.trim()
        if (query.isEmpty()) {
            tracks
        } else {
            tracks.filter { track ->
                track.title.contains(query, ignoreCase = true) ||
                    track.artist.contains(query, ignoreCase = true) ||
                    track.album.contains(query, ignoreCase = true)
            }
        }
    }

    val context = LocalContext.current
    val audioPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }
    val showRationale = (context as? ComponentActivity)
        ?.shouldShowRequestPermissionRationale(audioPermission) == true

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(modifier = Modifier.weight(1f)) {
                    ScreenHeader(
                        title = stringResource(R.string.music_title),
                        subtitle = if (hasAudioPermission && !isLoading) {
                            pluralStringResource(
                                R.plurals.music_track_count,
                                tracks.size,
                                tracks.size
                            )
                        } else {
                            null
                        }
                    )
                }
                IconButton(onClick = onOpenPlaylists) {
                    Icon(
                        painter = painterResource(R.drawable.ic_playlist),
                        contentDescription = stringResource(R.string.playlists_open),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (hasAudioPermission) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.music_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )
            }
        }

        when {
            !hasAudioPermission -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PermissionPrompt(
                        iconRes = R.drawable.ic_music_note,
                        title = stringResource(R.string.audio_permission_title),
                        description = stringResource(
                            if (permissionDenied) {
                                R.string.audio_permission_denied
                            } else {
                                R.string.audio_permission_required
                            }
                        ),
                        actionLabel = stringResource(R.string.retry_permission),
                        onAction = onRequestPermission,
                        showSettingsHint = permissionDenied && !showRationale,
                        settingsLabel = stringResource(R.string.open_app_settings),
                        onOpenSettings = onOpenSettings
                    )
                }
            }

            isLoading -> {
                LoadingState(
                    label = stringResource(R.string.music_loading),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            loadError && tracks.isEmpty() -> {
                EmptyState(
                    iconRes = R.drawable.ic_info,
                    title = stringResource(R.string.library_load_error_title),
                    description = stringResource(R.string.library_load_error_body),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = viewModel::loadTracks,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            tracks.isEmpty() -> {
                EmptyState(
                    iconRes = R.drawable.ic_music_note,
                    title = stringResource(R.string.no_tracks_title),
                    description = stringResource(R.string.no_audio_files),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = viewModel::loadTracks,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            filteredTracks.isEmpty() -> {
                EmptyState(
                    iconRes = R.drawable.ic_music_note,
                    title = stringResource(R.string.music_no_results_title),
                    description = stringResource(R.string.music_no_results_body),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(filteredTracks, key = { it.id }) { track ->
                        TrackRow(
                            track = track,
                            isCurrent = currentTrack?.id == track.id,
                            isPlaying = isPlaying,
                            isFavorite = track.id in favoriteIds,
                            onSelect = {
                                viewModel.selectTrack(track)
                                onNowPlaying()
                            },
                            onToggleFavorite = { viewModel.toggleFavorite(track.id) },
                            onPlayNext = { viewModel.playNext(track) },
                            onAddToQueue = { viewModel.addToQueue(track) },
                            onAddToPlaylist = { addToPlaylistTrackId = track.id }
                        )
                    }
                }
            }
        }
    }

    val addTrack = tracks.firstOrNull { it.id == addToPlaylistTrackId }
    if (addTrack != null) {
        val unknownTitle = stringResource(R.string.unknown_title)
        AddToPlaylistDialog(
            playlists = playlists,
            trackTitle = addTrack.title.displayNameOrFallback(unknownTitle),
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
