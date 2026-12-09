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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.media.model.AlbumGroup
import com.techvisiondz.techyplayer.media.model.ArtistGroup
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.model.FolderNode
import com.techvisiondz.techyplayer.media.model.LibraryOrganizer
import com.techvisiondz.techyplayer.media.model.MusicSort
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AlbumArtwork
import com.techvisiondz.techyplayer.ui.component.AlbumTile
import com.techvisiondz.techyplayer.ui.component.PlaylistPickerSheet
import com.techvisiondz.techyplayer.ui.component.SelectionMark
import com.techvisiondz.techyplayer.ui.component.TechyAlertDialog
import com.techvisiondz.techyplayer.ui.component.TechyDivider
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconBadge
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyLargeHeader
import com.techvisiondz.techyplayer.ui.component.TechyLoadingState
import com.techvisiondz.techyplayer.ui.component.TechyRow
import com.techvisiondz.techyplayer.ui.component.TechySearchField
import com.techvisiondz.techyplayer.ui.component.TechySegmentedControl
import com.techvisiondz.techyplayer.ui.component.TechySelectionBar
import com.techvisiondz.techyplayer.ui.component.TechySheet
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.component.TrackRow
import com.techvisiondz.techyplayer.ui.component.rememberMediaDeleteAction
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback
import com.techvisiondz.techyplayer.ui.util.formatDuration

private enum class MusicTab(val labelRes: Int) {
    SONGS(R.string.library_tab_all),
    ALBUMS(R.string.library_tab_albums),
    ARTISTS(R.string.library_tab_artists),
    FOLDERS(R.string.library_tab_folders)
}

/**
 * The music library. Songs, albums, artists and folders share one header,
 * search field and selection toolbar. Long-press starts a multi-selection that
 * can be deleted or added to a playlist in one operation.
 */
@Composable
fun MusicLibraryScreen(
    viewModel: PlaybackViewModel,
    hasAudioPermission: Boolean,
    permissionDenied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onNowPlaying: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenQueue: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val loadError by viewModel.loadError.collectAsStateWithLifecycle()
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    var tabIndex by rememberSaveable { mutableStateOf(0) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(MusicSort.TITLE) }
    var showSortMenu by rememberSaveable { mutableStateOf(false) }
    var selectedIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var selectionActive by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var pickerTracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var folderPath by rememberSaveable { mutableStateOf("") }
    var actionTrack by remember { mutableStateOf<AudioTrack?>(null) }

    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf {
            !showSearch && (listState.firstVisibleItemIndex > 0)
        }
    }

    val filtered = remember(tracks, query) { LibraryOrganizer.filterTracks(tracks, query) }
    val sorted = remember(filtered, sort) { LibraryOrganizer.sortTracks(filtered, sort) }
    val albums = remember(filtered) { LibraryOrganizer.groupByAlbum(filtered) }
    val artists = remember(filtered) { LibraryOrganizer.groupByArtist(filtered) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val deleteAction = rememberMediaDeleteAction { outcome ->
        pendingDelete = emptyList()
        if (outcome.deleted > 0) {
            selectedIds = emptySet()
            selectionActive = false
            viewModel.refreshAfterDeletion()
            if (outcome.deleted == outcome.requested) {
                onMessage(
                    context.resources.getQuantityString(
                        R.plurals.delete_media_success,
                        outcome.deleted,
                        outcome.deleted
                    )
                )
            } else {
                onMessage(
                    context.getString(
                        R.string.delete_media_partial,
                        outcome.deleted,
                        outcome.requested
                    )
                )
            }
        } else if (outcome.cancelled) {
            onMessage(context.getString(R.string.delete_media_cancelled))
        } else {
            onMessage(context.getString(R.string.delete_permission_denied))
        }
    }

    fun toggleSelection(id: String) {
        selectionActive = true
        selectedIds = if (selectedIds.contains(id)) selectedIds - id else selectedIds + id
    }

    fun playList(list: List<AudioTrack>, start: AudioTrack, shuffle: Boolean = false) {
        val index = list.indexOfFirst { it.id == start.id }.coerceAtLeast(0)
        viewModel.playCollection(list, shuffle, index)
        onNowPlaying()
    }

    Column(modifier = modifier.fillMaxSize()) {
        // The selection bar has to live inside this Column: as a sibling it was
        // laid out at the same origin as the list and got covered, which made
        // the delete action unreachable.
        if (selectionActive) {
            TechySelectionBar(
                count = selectedIds.size,
                onCancel = {
                    selectionActive = false
                    selectedIds = emptySet()
                },
                onSelectAll = {
                    selectedIds = sorted.map { it.id }.toSet()
                },
                modifier = Modifier
            ) {
                IconButton(
                    onClick = {
                        pickerTracks = viewModel.tracksForIds(selectedIds)
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_playlist),
                        contentDescription = stringResource(R.string.playlist_add_to),
                        tint = brand.accent
                    )
                }
                IconButton(
                    onClick = {
                        pendingDelete = viewModel.tracksForIds(selectedIds)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.delete_action),
                        tint = brand.destructive
                    )
                }
            }
        }

        if (!selectionActive) {
            TechyLargeHeader(
                title = stringResource(R.string.music_title),
                subtitle = pluralStringResource(
                    R.plurals.music_track_count,
                    tracks.size,
                    tracks.size
                ),
                collapsed = collapsed,
                actions = {
                    TechyIconButton(
                        icon = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search),
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) query = ""
                        }
                    )
                    TechyIconButton(
                        icon = Icons.Filled.Favorite,
                        contentDescription = stringResource(R.string.home_favorites),
                        onClick = onOpenFavorites
                    )
                    TechyIconButton(
                        painter = painterResource(R.drawable.ic_playlist),
                        contentDescription = stringResource(R.string.playlists_title),
                        onClick = onOpenPlaylists
                    )
                    Box {
                        TechyIconButton(
                            icon = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.more_options),
                            onClick = { showSortMenu = true }
                        )
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOption(R.string.sort_title, MusicSort.TITLE, sort) {
                                sort = it; showSortMenu = false
                            }
                            SortOption(R.string.sort_artist, MusicSort.ARTIST, sort) {
                                sort = it; showSortMenu = false
                            }
                            SortOption(R.string.sort_album, MusicSort.ALBUM, sort) {
                                sort = it; showSortMenu = false
                            }
                            SortOption(R.string.sort_duration, MusicSort.DURATION, sort) {
                                sort = it; showSortMenu = false
                            }
                            SortOption(R.string.sort_recent, MusicSort.RECENTLY_ADDED, sort) {
                                sort = it; showSortMenu = false
                            }
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.queue_short)) },
                                onClick = { showSortMenu = false; onOpenQueue() }
                            )
                        }
                    }
                }
            )
        }

        if (showSearch && !selectionActive) {
            TechySearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = stringResource(R.string.music_search_hint),
                onCancel = {
                    showSearch = false
                    query = ""
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        if (!hasAudioPermission) {
            TechyStatePanel(
                title = stringResource(R.string.audio_permission_title),
                message = stringResource(
                    if (permissionDenied) R.string.audio_permission_denied
                    else R.string.audio_permission_explanation
                ),
                icon = painterResource(R.drawable.ic_music_note),
                primaryLabel = stringResource(R.string.retry_permission),
                onPrimary = onRequestPermission,
                secondaryLabel = stringResource(R.string.open_app_settings),
                onSecondary = onOpenSettings
            )
            return@Column
        }

        if (isLoading && tracks.isEmpty()) {
            TechyLoadingState(message = stringResource(R.string.music_loading))
            return@Column
        }

        if (loadError && tracks.isEmpty()) {
            TechyStatePanel(
                title = stringResource(R.string.library_load_error_title),
                message = stringResource(R.string.library_load_error_body),
                icon = painterResource(R.drawable.ic_music_note),
                primaryLabel = stringResource(R.string.retry_permission),
                onPrimary = viewModel::loadTracks
            )
            return@Column
        }

        if (tracks.isEmpty()) {
            TechyStatePanel(
                title = stringResource(R.string.no_tracks_title),
                message = stringResource(R.string.no_audio_files),
                icon = painterResource(R.drawable.ic_music_note),
                primaryLabel = stringResource(R.string.retry_permission),
                onPrimary = viewModel::loadTracks
            )
            return@Column
        }

        if (!selectionActive) {
            TechySegmentedControl(
                options = MusicTab.entries.map { stringResource(it.labelRes) },
                selectedIndex = tabIndex,
                onSelect = {
                    tabIndex = it
                    query = ""
                    folderPath = ""
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        when (MusicTab.entries[tabIndex]) {
            MusicTab.SONGS -> SongsTab(
                listState = listState,
                tracks = sorted,
                currentId = currentTrack?.id,
                favoriteIds = favoriteIds,
                selectionActive = selectionActive,
                selectedIds = selectedIds,
                onPlay = { playList(sorted, it) },
                onToggleSelection = ::toggleSelection,
                onFavorite = viewModel::toggleFavorite,
                onMore = { actionTrack = it }
            )

            MusicTab.ALBUMS -> AlbumsTab(
                albums = albums,
                selectionActive = selectionActive,
                onPlay = { album ->
                    album.tracks.firstOrNull()?.let { playList(album.tracks, it) }
                }
            )

            MusicTab.ARTISTS -> ArtistsTab(
                artists = artists,
                onPlay = { artist ->
                    artist.tracks.firstOrNull()?.let { playList(artist.tracks, it) }
                }
            )

            MusicTab.FOLDERS -> FoldersTab(
                tracks = filtered,
                folderPath = folderPath,
                onNavigate = { folderPath = it },
                currentId = currentTrack?.id,
                favoriteIds = favoriteIds,
                onPlay = { track -> playList(sorted, track) },
                onFavorite = viewModel::toggleFavorite
            )
        }
    }

    // Delete confirmation dialog — always shown before the system prompt.
    if (pendingDelete.isNotEmpty()) {
        val count = pendingDelete.size
        TechyAlertDialog(
            title = stringResource(R.string.delete_media_title),
            message = pluralStringResource(
                R.plurals.delete_media_body,
                count,
                count
            ),
            confirmLabel = stringResource(R.string.delete_action),
            onConfirm = {
                val uris = pendingDelete.mapNotNull { it.contentUri }
                deleteAction(uris)
            },
            onDismiss = { pendingDelete = emptyList() },
            destructive = true
        )
    }

    if (pickerTracks.isNotEmpty()) {
        PlaylistPickerSheet(
            playlists = playlists,
            title = stringResource(R.string.playlist_add_to),
            itemLabel = stringResource(R.string.song_label),
            onDismiss = { pickerTracks = emptyList() },
            onPick = { playlist ->
                val count = pickerTracks.size
                viewModel.addTracksToPlaylist(playlist.id, pickerTracks.map { it.id })
                pickerTracks = emptyList()
                selectionActive = false
                selectedIds = emptySet()
                onMessage(
                    context.resources.getQuantityString(
                        R.plurals.playlist_added_count,
                        count,
                        count
                    )
                )
            },
            onCreateNew = { pickerTracks = emptyList() }
        )
    }

    actionTrack?.let { track ->
        TechySheet(
            onDismiss = { actionTrack = null },
            title = track.title.displayNameOrFallback(
                stringResource(R.string.unknown_title)
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                TechyGroup {
                    TechyRow(
                        title = stringResource(R.string.play),
                        leading = {
                            TechyIconBadge(
                                painter = painterResource(R.drawable.ic_play),
                                background = brand.accentSoft,
                                tint = brand.accent
                            )
                        },
                        onClick = {
                            playList(sorted, track)
                            actionTrack = null
                        }
                    )
                    TechyDivider(startIndent = 16.dp)
                    TechyRow(
                        title = stringResource(R.string.queue_play_next),
                        leading = {
                            TechyIconBadge(
                                painter = painterResource(R.drawable.ic_queue_music),
                                background = brand.accentSoft,
                                tint = brand.accent
                            )
                        },
                        onClick = {
                            viewModel.playNext(track)
                            actionTrack = null
                        }
                    )
                    TechyDivider(startIndent = 16.dp)
                    TechyRow(
                        title = stringResource(R.string.queue_add),
                        leading = {
                            TechyIconBadge(
                                icon = Icons.Filled.Add,
                                background = brand.accentSoft,
                                tint = brand.accent
                            )
                        },
                        onClick = {
                            viewModel.addToQueue(track)
                            actionTrack = null
                        }
                    )
                    TechyDivider(startIndent = 16.dp)
                    TechyRow(
                        title = stringResource(R.string.playlist_add_to),
                        leading = {
                            TechyIconBadge(
                                painter = painterResource(R.drawable.ic_playlist),
                                background = brand.accentSoft,
                                tint = brand.accent
                            )
                        },
                        onClick = {
                            pickerTracks = listOf(track)
                            actionTrack = null
                        }
                    )
                    TechyDivider(startIndent = 16.dp)
                    TechyRow(
                        title = stringResource(R.string.delete_action),
                        leading = {
                            TechyIconBadge(
                                icon = Icons.Filled.Delete,
                                background = brand.destructive.copy(alpha = 0.12f),
                                tint = brand.destructive
                            )
                        },
                        destructive = true,
                        onClick = {
                            pendingDelete = listOf(track)
                            actionTrack = null
                        }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    @Suppress("UNUSED_EXPRESSION")
    brand
}

@Composable
private fun SortOption(
    labelRes: Int,
    value: MusicSort,
    current: MusicSort,
    onSelect: (MusicSort) -> Unit
) {
    DropdownMenuItem(
        text = {
            Text(
                text = stringResource(labelRes),
                fontWeight = if (value == current) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        onClick = { onSelect(value) }
    )
}

@Composable
private fun SongsTab(
    listState: androidx.compose.foundation.lazy.LazyListState,
    tracks: List<AudioTrack>,
    currentId: String?,
    favoriteIds: Set<String>,
    selectionActive: Boolean,
    selectedIds: Set<String>,
    onPlay: (AudioTrack) -> Unit,
    onToggleSelection: (String) -> Unit,
    onFavorite: (String) -> Unit,
    onMore: (AudioTrack) -> Unit
) {
    if (tracks.isEmpty()) {
        TechyStatePanel(
            title = stringResource(R.string.music_no_results_title),
            message = stringResource(R.string.music_no_results_body),
            icon = painterResource(R.drawable.ic_music_note)
        )
        return
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                tracks.forEachIndexed { index, track ->
                    TrackRow(
                        track = track,
                        isCurrent = track.id == currentId,
                        isFavorite = favoriteIds.contains(track.id),
                        selectionMode = selectionActive,
                        selected = selectedIds.contains(track.id),
                        onClick = {
                            if (selectionActive) onToggleSelection(track.id) else onPlay(track)
                        },
                        onLongClick = { onToggleSelection(track.id) },
                        onToggleFavorite = { onFavorite(track.id) },
                        onMore = { onMore(track) }
                    )
                    if (index != tracks.lastIndex) {
                        TechyDivider(startIndent = 78.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumsTab(
    albums: List<AlbumGroup>,
    selectionActive: Boolean,
    onPlay: (AlbumGroup) -> Unit
) {
    if (albums.isEmpty()) {
        TechyStatePanel(
            title = stringResource(R.string.music_no_results_title),
            message = stringResource(R.string.music_no_results_body),
            icon = painterResource(R.drawable.ic_music_note)
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
    ) {
        items(albums, key = { "${it.name}-${it.artist}" }) { album ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onPlay(album) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtwork(
                    track = album.artworkTrack ?: return@Row,
                    cornerRadius = 14.dp,
                    contentDescription = null,
                    modifier = Modifier.size(58.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = album.name.displayNameOrFallback(
                            stringResource(R.string.unknown_album)
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${album.artist.displayNameOrFallback(
                            stringResource(R.string.unknown_artist)
                        )} · ${album.tracks.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
    @Suppress("UNUSED_EXPRESSION")
    selectionActive
}

@Composable
private fun ArtistsTab(
    artists: List<ArtistGroup>,
    onPlay: (ArtistGroup) -> Unit
) {
    if (artists.isEmpty()) {
        TechyStatePanel(
            title = stringResource(R.string.music_no_results_title),
            message = stringResource(R.string.music_no_results_body),
            icon = painterResource(R.drawable.ic_music_note)
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        items(artists, key = { it.name }) { artist ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onPlay(artist) }
                    .padding(vertical = 10.dp, horizontal = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(LocalTechyBrand.current.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_music_note),
                            contentDescription = null,
                            tint = LocalTechyBrand.current.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = artist.name.displayNameOrFallback(
                                stringResource(R.string.unknown_artist)
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FoldersTab(
    tracks: List<AudioTrack>,
    folderPath: String,
    onNavigate: (String) -> Unit,
    currentId: String?,
    favoriteIds: Set<String>,
    onPlay: (AudioTrack) -> Unit,
    onFavorite: (String) -> Unit
) {
    val hasFolderInfo = remember(tracks) {
        tracks.any { !it.folderPath.isNullOrBlank() }
    }
    if (!hasFolderInfo) {
        TechyStatePanel(
            title = stringResource(R.string.folders_unavailable_title),
            message = stringResource(R.string.folders_unavailable_body),
            icon = painterResource(R.drawable.ic_folder)
        )
        return
    }

    val folders: List<FolderNode> = remember(tracks, folderPath) {
        LibraryOrganizer.folderNodes(tracks, folderPath)
    }
    val songs = remember(tracks, folderPath) {
        LibraryOrganizer.tracksInFolder(tracks, folderPath)
    }
    val crumbs = remember(folderPath) { LibraryOrganizer.breadcrumbs(folderPath) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (folderPath.isNotEmpty()) {
                    TechyIconButton(
                        icon = Icons.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.back),
                        onClick = {
                            onNavigate(LibraryOrganizer.parentFolder(folderPath))
                        },
                        modifier = Modifier.rotate180()
                    )
                }
                Text(
                    text = crumbs.lastOrNull()?.name
                        ?: stringResource(R.string.folders_root),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
        }
        if (folders.isNotEmpty()) {
            item {
                TechyGroup {
                    folders.forEachIndexed { index, folder ->
                        TechyRow(
                            title = folder.name,
                            subtitle = pluralStringResource(
                                R.plurals.music_track_count,
                                folder.trackCount,
                                folder.trackCount
                            ),
                            leading = {
                                TechyIconBadge(
                                    painter = painterResource(R.drawable.ic_folder)
                                )
                            },
                            showChevron = true,
                            onClick = { onNavigate(folder.path) }
                        )
                        if (index != folders.lastIndex) TechyDivider(startIndent = 16.dp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        if (songs.isNotEmpty()) {
            item {
                TechyGroup {
                    songs.forEachIndexed { index, track ->
                        TrackRow(
                            track = track,
                            isCurrent = track.id == currentId,
                            isFavorite = favoriteIds.contains(track.id),
                            onClick = { onPlay(track) },
                            onLongClick = { onPlay(track) },
                            onToggleFavorite = { onFavorite(track.id) },
                            onMore = { onPlay(track) }
                        )
                        if (index != songs.lastIndex) TechyDivider(startIndent = 78.dp)
                    }
                }
            }
        }
        if (folders.isEmpty() && songs.isEmpty()) {
            item {
                TechyStatePanel(
                    title = stringResource(R.string.folder_empty_title),
                    message = stringResource(R.string.folder_empty_body),
                    icon = painterResource(R.drawable.ic_folder)
                )
            }
        }
    }
}

private fun Modifier.rotate180(): Modifier = this.rotate(180f)
