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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.media.model.VideoItem
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.PlaylistPickerSheet
import com.techvisiondz.techyplayer.ui.component.TechyAlertDialog
import com.techvisiondz.techyplayer.ui.component.TechyDivider
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconBadge
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyLargeHeader
import com.techvisiondz.techyplayer.ui.component.TechyLoadingState
import com.techvisiondz.techyplayer.ui.component.TechyRow
import com.techvisiondz.techyplayer.ui.component.TechySearchField
import com.techvisiondz.techyplayer.ui.component.TechySelectionBar
import com.techvisiondz.techyplayer.ui.component.TechySheet
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.component.VideoCard
import com.techvisiondz.techyplayer.ui.component.rememberMediaDeleteAction
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand

private enum class VideoSort { NEWEST, OLDEST, NAME, LONGEST }

/**
 * Video library with a two-column card grid, search, sorting, playlists and
 * favorites entry points, and long-press multi-selection for deletion.
 */
@Composable
fun VideosScreen(
    viewModel: VideoViewModel,
    hasVideoPermission: Boolean,
    permissionDenied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayVideo: (List<VideoItem>, Int) -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenFavorites: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val loadError by viewModel.loadError.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    var showSearch by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(VideoSort.NEWEST) }
    var showSortMenu by rememberSaveable { mutableStateOf(false) }
    var selectionActive by rememberSaveable { mutableStateOf(false) }
    var selectedIds by rememberSaveable { mutableStateOf(setOf<Long>()) }
    var pendingDelete by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var pickerVideos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var actionVideo by remember { mutableStateOf<VideoItem?>(null) }

    val gridState = rememberLazyGridState()
    val collapsed by remember {
        derivedStateOf { !showSearch && gridState.firstVisibleItemIndex > 0 }
    }

    val filtered = remember(videos, query, sort) {
        val base = if (query.isBlank()) {
            videos
        } else {
            videos.filter { it.title.contains(query.trim(), ignoreCase = true) }
        }
        when (sort) {
            VideoSort.NEWEST -> base.sortedByDescending { it.dateAddedMs }
            VideoSort.OLDEST -> base.sortedBy { it.dateAddedMs }
            VideoSort.NAME -> base.sortedBy { it.title.lowercase() }
            VideoSort.LONGEST -> base.sortedByDescending { it.durationMs }
        }
    }

    val resources = androidx.compose.ui.platform.LocalResources.current
    val deleteAction = rememberMediaDeleteAction { outcome ->
        pendingDelete = emptyList()
        if (outcome.deleted > 0) {
            selectionActive = false
            selectedIds = emptySet()
            viewModel.refresh()
            if (outcome.deleted == outcome.requested) {
                onMessage(
                    resources.getQuantityString(
                        R.plurals.delete_media_success,
                        outcome.deleted,
                        outcome.deleted
                    )
                )
            } else {
                onMessage(
                    resources.getString(
                        R.string.delete_media_partial,
                        outcome.deleted,
                        outcome.requested
                    )
                )
            }
        } else if (outcome.cancelled) {
            onMessage(resources.getString(R.string.delete_media_cancelled))
        } else {
            onMessage(resources.getString(R.string.delete_permission_denied))
        }
    }

    fun toggleSelection(id: Long) {
        selectionActive = true
        selectedIds = if (selectedIds.contains(id)) selectedIds - id else selectedIds + id
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (selectionActive) {
            TechySelectionBar(
                count = selectedIds.size,
                onCancel = {
                    selectionActive = false
                    selectedIds = emptySet()
                },
                onSelectAll = { selectedIds = filtered.map { it.id }.toSet() }
            ) {
                IconButton(
                    onClick = { pickerVideos = filtered.filter { selectedIds.contains(it.id) } }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_playlist),
                        contentDescription = stringResource(R.string.playlist_add_to),
                        tint = brand.accent
                    )
                }
                IconButton(
                    onClick = { pendingDelete = filtered.filter { selectedIds.contains(it.id) } }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.delete_action),
                        tint = brand.destructive
                    )
                }
            }
        } else {
            TechyLargeHeader(
                title = stringResource(R.string.videos_title),
                subtitle = pluralStringResource(
                    R.plurals.videos_count,
                    videos.size,
                    videos.size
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
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_newest)) },
                                onClick = { sort = VideoSort.NEWEST; showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_oldest)) },
                                onClick = { sort = VideoSort.OLDEST; showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_name)) },
                                onClick = { sort = VideoSort.NAME; showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.sort_longest)) },
                                onClick = { sort = VideoSort.LONGEST; showSortMenu = false }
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
                placeholder = stringResource(R.string.videos_search_hint),
                onCancel = {
                    showSearch = false
                    query = ""
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }

        when {
            !hasVideoPermission -> TechyStatePanel(
                title = stringResource(R.string.video_permission_title),
                message = stringResource(
                    if (permissionDenied) R.string.video_permission_denied
                    else R.string.video_permission_explanation
                ),
                icon = painterResource(R.drawable.ic_video_library),
                primaryLabel = stringResource(R.string.retry_permission),
                onPrimary = onRequestPermission,
                secondaryLabel = stringResource(R.string.open_app_settings),
                onSecondary = onOpenSettings
            )

            isLoading && videos.isEmpty() ->
                TechyLoadingState(message = stringResource(R.string.videos_loading))

            loadError && videos.isEmpty() -> TechyStatePanel(
                title = stringResource(R.string.video_load_error_title),
                message = stringResource(R.string.video_load_error_body),
                icon = painterResource(R.drawable.ic_video_library),
                primaryLabel = stringResource(R.string.retry_permission),
                onPrimary = viewModel::refresh
            )

            videos.isEmpty() -> TechyStatePanel(
                title = stringResource(R.string.no_videos_title),
                message = stringResource(R.string.no_videos_body),
                icon = painterResource(R.drawable.ic_video_library),
                primaryLabel = stringResource(R.string.retry_permission),
                onPrimary = viewModel::refresh
            )

            filtered.isEmpty() -> TechyStatePanel(
                title = stringResource(R.string.video_no_results_title),
                message = stringResource(R.string.video_no_results_body),
                icon = painterResource(R.drawable.ic_video_library)
            )

            else -> LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                itemsIndexed(filtered, key = { _, video -> video.id }) { index, video ->
                    VideoCard(
                        video = video,
                        isFavorite = favoriteIds.contains(video.id.toString()),
                        selectionMode = selectionActive,
                        selected = selectedIds.contains(video.id),
                        onClick = {
                            if (selectionActive) {
                                toggleSelection(video.id)
                            } else {
                                onPlayVideo(filtered, index)
                            }
                        },
                        onLongClick = { toggleSelection(video.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(video.id) },
                        onMore = { actionVideo = video }
                    )
                }
            }
        }
    }

    if (pendingDelete.isNotEmpty()) {
        val count = pendingDelete.size
        TechyAlertDialog(
            title = stringResource(R.string.delete_media_title),
            message = pluralStringResource(R.plurals.delete_media_body, count, count),
            confirmLabel = stringResource(R.string.delete_action),
            onConfirm = { deleteAction(pendingDelete.map { it.contentUri }) },
            onDismiss = { pendingDelete = emptyList() },
            destructive = true
        )
    }

    if (pickerVideos.isNotEmpty()) {
        PlaylistPickerSheet(
            playlists = playlists,
            title = stringResource(R.string.playlist_add_to),
            itemLabel = stringResource(R.string.video_label),
            onDismiss = { pickerVideos = emptyList() },
            onPick = { playlist ->
                viewModel.addVideos(playlist.id, pickerVideos.map { it.id })
                pickerVideos = emptyList()
                selectionActive = false
                selectedIds = emptySet()
            },
            onCreateNew = { pickerVideos = emptyList() }
        )
    }

    actionVideo?.let { video ->
        TechySheet(onDismiss = { actionVideo = null }, title = video.title) {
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
                            actionVideo = null
                            val index = filtered.indexOfFirst { it.id == video.id }
                            onPlayVideo(filtered, index.coerceAtLeast(0))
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
                            pickerVideos = listOf(video)
                            actionVideo = null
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
                            pendingDelete = listOf(video)
                            actionVideo = null
                        }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
