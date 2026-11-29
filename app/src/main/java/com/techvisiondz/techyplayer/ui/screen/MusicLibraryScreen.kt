package com.techvisiondz.techyplayer.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.AlbumGroup
import com.techvisiondz.techyplayer.media.model.ArtistGroup
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.model.FolderNode
import com.techvisiondz.techyplayer.media.model.LibraryOrganizer
import com.techvisiondz.techyplayer.media.model.MusicSort
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AddToPlaylistDialog
import com.techvisiondz.techyplayer.ui.component.AlbumArtwork
import com.techvisiondz.techyplayer.ui.component.EmptyState
import com.techvisiondz.techyplayer.ui.component.LoadingState
import com.techvisiondz.techyplayer.ui.component.PermissionPrompt
import com.techvisiondz.techyplayer.ui.component.ScreenHeader
import com.techvisiondz.techyplayer.ui.component.TrackRow
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback

private enum class LibraryTab(@param:StringRes val labelRes: Int) {
    ALL(R.string.library_tab_all),
    ARTISTS(R.string.library_tab_artists),
    ALBUMS(R.string.library_tab_albums),
    FOLDERS(R.string.library_tab_folders)
}

/**
 * Premium Modern Music Library screen.
 *
 * Supports All Tracks, Artists, Albums, and Folders tabs.
 * Refinements:
 * - Custom styled primary tabs with rounded indicator
 * - Sleek, pill-shaped search field
 * - High-polish Artist & Album cards with elevation and soft borders
 * - Consistent playback & playlist integration
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedArtistKey by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedAlbumKey by rememberSaveable { mutableStateOf<String?>(null) }
    var currentFolder by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(MusicSort.TITLE) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val selectedTab = LibraryTab.entries[selectedTabIndex.coerceIn(0, LibraryTab.entries.lastIndex)]
    val filteredTracks = remember(tracks, searchQuery) {
        LibraryOrganizer.filterTracks(tracks, searchQuery)
    }
    val sortedTracks = remember(filteredTracks, sort) {
        LibraryOrganizer.sortTracks(filteredTracks, sort)
    }
    val artistGroups = remember(filteredTracks) {
        LibraryOrganizer.groupByArtist(filteredTracks)
    }
    val albumGroups = remember(filteredTracks) {
        LibraryOrganizer.groupByAlbum(filteredTracks)
    }
    val folderInfoAvailable = remember(tracks) {
        tracks.any { !it.folderPath.isNullOrBlank() }
    }

    val closeDetail = {
        selectedArtistKey = null
        selectedAlbumKey = null
    }
    val detailOpen = selectedArtistKey != null || selectedAlbumKey != null
    BackHandler(enabled = detailOpen || currentFolder.isNotEmpty()) {
        when {
            detailOpen -> closeDetail()
            currentFolder.isNotEmpty() -> {
                currentFolder = LibraryOrganizer.parentFolder(currentFolder)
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

    val onTrackSelected: (AudioTrack) -> Unit = { track ->
        viewModel.selectTrack(track)
        onNowPlaying()
    }
    val onPlayAll: (List<AudioTrack>) -> Unit = { list ->
        if (list.isNotEmpty()) {
            viewModel.playTracks(list)
            onNowPlaying()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        if (!hasAudioPermission) {
            LibraryHeader(
                trackCount = null,
                onOpenPlaylists = onOpenPlaylists
            )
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
        } else {
            val artistDetail = selectedArtistKey?.let { key ->
                artistGroups.firstOrNull { it.name == key }
            }
            val albumDetail = selectedAlbumKey?.let { key ->
                albumGroups.firstOrNull {
                    LibraryOrganizer.albumKey(it.name, it.artist) == key
                }
            }

            when {
                artistDetail != null -> GroupDetail(
                    title = artistDetail.name.ifBlank {
                        stringResource(R.string.unknown_artist)
                    },
                    subtitle = pluralStringResource(
                        R.plurals.music_track_count,
                        artistDetail.tracks.size,
                        artistDetail.tracks.size
                    ),
                    tracks = artistDetail.tracks,
                    currentTrack = currentTrack,
                    isPlaying = isPlaying,
                    favoriteIds = favoriteIds,
                    onBack = closeDetail,
                    onPlayAll = { onPlayAll(artistDetail.tracks) },
                    onSelect = onTrackSelected,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onPlayNext = viewModel::playNext,
                    onAddToQueue = viewModel::addToQueue,
                    onAddToPlaylist = { addToPlaylistTrackId = it.id }
                )

                albumDetail != null -> GroupDetail(
                    title = albumDetail.name.ifBlank {
                        stringResource(R.string.unknown_album)
                    },
                    subtitle = listOf(
                        albumDetail.artist.ifBlank {
                            stringResource(R.string.unknown_artist)
                        },
                        pluralStringResource(
                            R.plurals.music_track_count,
                            albumDetail.tracks.size,
                            albumDetail.tracks.size
                        )
                    ).joinToString(" • "),
                    tracks = albumDetail.tracks,
                    currentTrack = currentTrack,
                    isPlaying = isPlaying,
                    favoriteIds = favoriteIds,
                    onBack = closeDetail,
                    onPlayAll = { onPlayAll(albumDetail.tracks) },
                    onSelect = onTrackSelected,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onPlayNext = viewModel::playNext,
                    onAddToQueue = viewModel::addToQueue,
                    onAddToPlaylist = { addToPlaylistTrackId = it.id }
                )

                else -> {
                    LibraryHeader(
                        trackCount = if (isLoading) null else tracks.size,
                        onOpenPlaylists = onOpenPlaylists
                    )

                    PrimaryTabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = MaterialTheme.colorScheme.background,
                        divider = {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        }
                    ) {
                        LibraryTab.entries.forEachIndexed { index, tab ->
                            val isSelected = selectedTabIndex == index
                            Tab(
                                selected = isSelected,
                                onClick = {
                                    selectedTabIndex = index
                                    sortMenuExpanded = false
                                },
                                text = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.music_search_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.clear_search),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    when {
                        isLoading && tracks.isEmpty() -> {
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

                        else -> {
                            when (selectedTab) {
                                LibraryTab.ALL -> AllTracksTab(
                                    tracks = sortedTracks,
                                    currentTrack = currentTrack,
                                    isPlaying = isPlaying,
                                    favoriteIds = favoriteIds,
                                    sort = sort,
                                    sortMenuExpanded = sortMenuExpanded,
                                    onSortMenuExpandedChange = { sortMenuExpanded = it },
                                    onSortChange = {
                                        sort = it
                                        sortMenuExpanded = false
                                    },
                                    onSelect = onTrackSelected,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onAddToPlaylist = { addToPlaylistTrackId = it.id }
                                )

                                LibraryTab.ARTISTS -> ArtistListTab(
                                    artists = artistGroups,
                                    onOpenArtist = { selectedArtistKey = it.name }
                                )

                                LibraryTab.ALBUMS -> AlbumListTab(
                                    albums = albumGroups,
                                    onOpenAlbum = {
                                        selectedAlbumKey = LibraryOrganizer.albumKey(
                                            it.name,
                                            it.artist
                                        )
                                    }
                                )

                                LibraryTab.FOLDERS -> FolderTab(
                                    tracks = filteredTracks,
                                    currentFolder = currentFolder,
                                    folderInfoAvailable = folderInfoAvailable,
                                    onOpenFolder = { currentFolder = it.path },
                                    onNavigateTo = { currentFolder = it },
                                    onPlayAll = onPlayAll,
                                    currentTrack = currentTrack,
                                    isPlaying = isPlaying,
                                    favoriteIds = favoriteIds,
                                    onSelect = onTrackSelected,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onPlayNext = viewModel::playNext,
                                    onAddToQueue = viewModel::addToQueue,
                                    onAddToPlaylist = { addToPlaylistTrackId = it.id }
                                )
                            }
                        }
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

@Composable
private fun LibraryHeader(
    trackCount: Int?,
    onOpenPlaylists: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            ScreenHeader(
                title = stringResource(R.string.music_title),
                subtitle = trackCount?.let {
                    pluralStringResource(R.plurals.music_track_count, it, it)
                }
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onOpenPlaylists) {
                Icon(
                    painter = painterResource(R.drawable.ic_playlist),
                    contentDescription = stringResource(R.string.playlists_open),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AllTracksTab(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    sort: MusicSort,
    sortMenuExpanded: Boolean,
    onSortMenuExpandedChange: (Boolean) -> Unit,
    onSortChange: (MusicSort) -> Unit,
    onSelect: (AudioTrack) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPlayNext: (AudioTrack) -> Unit,
    onAddToQueue: (AudioTrack) -> Unit,
    onAddToPlaylist: (AudioTrack) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pluralStringResource(R.plurals.music_track_count, tracks.size, tracks.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Box {
                TextButton(
                    onClick = { onSortMenuExpandedChange(true) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_equalizer),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(sortLabelRes(sort)),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { onSortMenuExpandedChange(false) }
                ) {
                    MusicSort.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(stringResource(sortLabelRes(option))) },
                            onClick = { onSortChange(option) }
                        )
                    }
                }
            }
        }

        if (tracks.isEmpty()) {
            EmptyState(
                iconRes = R.drawable.ic_music_note,
                title = stringResource(R.string.music_no_results_title),
                description = stringResource(R.string.music_no_results_body),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        } else {
            TrackList(
                tracks = tracks,
                currentTrack = currentTrack,
                isPlaying = isPlaying,
                favoriteIds = favoriteIds,
                onSelect = onSelect,
                onToggleFavorite = onToggleFavorite,
                onPlayNext = onPlayNext,
                onAddToQueue = onAddToQueue,
                onAddToPlaylist = onAddToPlaylist
            )
        }
    }
}

@Composable
private fun ArtistListTab(
    artists: List<ArtistGroup>,
    onOpenArtist: (ArtistGroup) -> Unit
) {
    if (artists.isEmpty()) {
        EmptyState(
            iconRes = R.drawable.ic_music_note,
            title = stringResource(R.string.music_no_results_title),
            description = stringResource(R.string.music_no_results_body),
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(artists, key = { it.name }) { artist ->
            ArtistRow(artist = artist, onClick = { onOpenArtist(artist) })
        }
    }
}

@Composable
private fun ArtistRow(
    artist: ArtistGroup,
    onClick: () -> Unit
) {
    val unknownArtist = stringResource(R.string.unknown_artist)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            artist.tracks.firstOrNull()?.let { track ->
                AlbumArtwork(
                    track = track,
                    modifier = Modifier.size(54.dp),
                    cornerRadius = 27.dp
                )
            } ?: Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_music_note),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = artist.name.displayNameOrFallback(unknownArtist),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = pluralStringResource(
                        R.plurals.music_track_count,
                        artist.tracks.size,
                        artist.tracks.size
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AlbumListTab(
    albums: List<AlbumGroup>,
    onOpenAlbum: (AlbumGroup) -> Unit
) {
    if (albums.isEmpty()) {
        EmptyState(
            iconRes = R.drawable.ic_music_note,
            title = stringResource(R.string.music_no_results_title),
            description = stringResource(R.string.music_no_results_body),
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(albums, key = { LibraryOrganizer.albumKey(it.name, it.artist) }) { album ->
            AlbumRow(album = album, onClick = { onOpenAlbum(album) })
        }
    }
}

@Composable
private fun AlbumRow(
    album: AlbumGroup,
    onClick: () -> Unit
) {
    val unknownAlbum = stringResource(R.string.unknown_album)
    val unknownArtist = stringResource(R.string.unknown_artist)
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            album.artworkTrack?.let { track ->
                AlbumArtwork(
                    track = track,
                    modifier = Modifier.size(56.dp),
                    cornerRadius = 14.dp
                )
            } ?: Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_music_note),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = album.name.displayNameOrFallback(unknownAlbum),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = listOf(
                        album.artist.displayNameOrFallback(unknownArtist),
                        pluralStringResource(
                            R.plurals.music_track_count,
                            album.tracks.size,
                            album.tracks.size
                        )
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FolderTab(
    tracks: List<AudioTrack>,
    currentFolder: String,
    folderInfoAvailable: Boolean,
    onOpenFolder: (FolderNode) -> Unit,
    onNavigateTo: (String) -> Unit,
    onPlayAll: (List<AudioTrack>) -> Unit,
    currentTrack: AudioTrack?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    onSelect: (AudioTrack) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPlayNext: (AudioTrack) -> Unit,
    onAddToQueue: (AudioTrack) -> Unit,
    onAddToPlaylist: (AudioTrack) -> Unit
) {
    if (!folderInfoAvailable) {
        EmptyState(
            iconRes = R.drawable.ic_folder,
            title = stringResource(R.string.folders_unavailable_title),
            description = stringResource(R.string.folders_unavailable_body),
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        return
    }

    val folderNodes = remember(tracks, currentFolder) {
        LibraryOrganizer.folderNodes(tracks, currentFolder)
    }
    val folderTracks = remember(tracks, currentFolder) {
        LibraryOrganizer.tracksInFolder(tracks, currentFolder)
    }
    val allFolderTracks = remember(tracks, currentFolder) {
        LibraryOrganizer.allTracksInFolder(tracks, currentFolder)
    }
    val crumbs = remember(currentFolder) {
        LibraryOrganizer.breadcrumbs(currentFolder)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onNavigateTo("") },
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.folders_root),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                crumbs.forEach { crumb ->
                    Text(
                        text = "/",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(
                        onClick = { onNavigateTo(crumb.path) },
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text(
                            text = crumb.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            if (allFolderTracks.isNotEmpty()) {
                Button(
                    onClick = { onPlayAll(allFolderTracks) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.play_all))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(folderNodes, key = { it.path }) { node ->
                FolderRow(node = node, onClick = { onOpenFolder(node) })
            }
            if (folderNodes.isNotEmpty() && folderTracks.isNotEmpty()) {
                item(key = "divider") {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                }
            }
            items(folderTracks, key = { it.id }) { track ->
                TrackRow(
                    track = track,
                    isCurrent = currentTrack?.id == track.id,
                    isPlaying = isPlaying,
                    isFavorite = track.id in favoriteIds,
                    onSelect = { onSelect(track) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onPlayNext = { onPlayNext(track) },
                    onAddToQueue = { onAddToQueue(track) },
                    onAddToPlaylist = { onAddToPlaylist(track) }
                )
            }
            if (folderNodes.isEmpty() && folderTracks.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        iconRes = R.drawable.ic_folder,
                        title = stringResource(R.string.folder_empty_title),
                        description = stringResource(R.string.folder_empty_body)
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderRow(
    node: FolderNode,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_folder),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = node.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val details = buildList {
                    add(
                        pluralStringResource(
                            R.plurals.music_track_count,
                            node.trackCount,
                            node.trackCount
                        )
                    )
                    if (node.subfolderCount > 0) {
                        add(
                            pluralStringResource(
                                R.plurals.folder_subfolder_count,
                                node.subfolderCount,
                                node.subfolderCount
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = details.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GroupDetail(
    title: String,
    subtitle: String,
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onSelect: (AudioTrack) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPlayNext: (AudioTrack) -> Unit,
    onAddToQueue: (AudioTrack) -> Unit,
    onAddToPlaylist: (AudioTrack) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (tracks.isNotEmpty()) {
                Button(
                    onClick = onPlayAll,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.play_all))
                }
            }
        }

        TrackList(
            tracks = tracks,
            currentTrack = currentTrack,
            isPlaying = isPlaying,
            favoriteIds = favoriteIds,
            onSelect = onSelect,
            onToggleFavorite = onToggleFavorite,
            onPlayNext = onPlayNext,
            onAddToQueue = onAddToQueue,
            onAddToPlaylist = onAddToPlaylist
        )
    }
}

@Composable
private fun TrackList(
    tracks: List<AudioTrack>,
    currentTrack: AudioTrack?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    onSelect: (AudioTrack) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPlayNext: (AudioTrack) -> Unit,
    onAddToQueue: (AudioTrack) -> Unit,
    onAddToPlaylist: (AudioTrack) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(tracks, key = { it.id }) { track ->
            TrackRow(
                track = track,
                isCurrent = currentTrack?.id == track.id,
                isPlaying = isPlaying,
                isFavorite = track.id in favoriteIds,
                onSelect = { onSelect(track) },
                onToggleFavorite = { onToggleFavorite(track.id) },
                onPlayNext = { onPlayNext(track) },
                onAddToQueue = { onAddToQueue(track) },
                onAddToPlaylist = { onAddToPlaylist(track) }
            )
        }
    }
}

@StringRes
private fun sortLabelRes(sort: MusicSort): Int = when (sort) {
    MusicSort.TITLE -> R.string.sort_title
    MusicSort.ARTIST -> R.string.sort_artist
    MusicSort.ALBUM -> R.string.sort_album
    MusicSort.DURATION -> R.string.sort_duration
    MusicSort.RECENTLY_ADDED -> R.string.sort_recent
}
