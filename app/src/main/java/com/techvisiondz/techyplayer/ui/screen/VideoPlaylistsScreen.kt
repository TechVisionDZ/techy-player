package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.media.model.VideoItem
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.TechyAlertDialog
import com.techvisiondz.techyplayer.ui.component.TechyDivider
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconBadge
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyInlineBar
import com.techvisiondz.techyplayer.ui.component.TechyPromptDialog
import com.techvisiondz.techyplayer.ui.component.TechyRow
import com.techvisiondz.techyplayer.ui.component.TechySheet
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand

/**
 * Video playlists: create, rename, delete and play. Playlists persist locally
 * and resolve their items against the current MediaStore contents.
 */
@Composable
fun VideoPlaylistsScreen(
    viewModel: VideoViewModel,
    onBack: () -> Unit,
    onPlayVideo: (List<VideoItem>, Int) -> Unit
) {
    val brand = LocalTechyBrand.current
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }
    var actionTarget by remember { mutableStateOf<Playlist?>(null) }
    var renameTarget by remember { mutableStateOf<Playlist?>(null) }
    var deleteTarget by remember { mutableStateOf<Playlist?>(null) }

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
                message = stringResource(R.string.video_playlists_empty_body),
                icon = painterResource(R.drawable.ic_playlist),
                primaryLabel = stringResource(R.string.playlist_create),
                onPrimary = { showCreate = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(playlists, key = { it.id }) { playlist ->
                    val items = viewModel.videosForPlaylist(playlist)
                    TechyGroup {
                        TechyRow(
                            title = playlist.name,
                            subtitle = pluralStringResource(
                                R.plurals.playlist_items_count,
                                items.size,
                                items.size,
                                stringResource(R.string.video_label)
                            ),
                            leading = {
                                TechyIconBadge(
                                    painter = painterResource(R.drawable.ic_playlist)
                                )
                            },
                            trailing = {
                                Row {
                                    IconButton(
                                        onClick = {
                                            if (items.isNotEmpty()) onPlayVideo(items, 0)
                                        }
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_play),
                                            contentDescription = stringResource(R.string.play_all),
                                            tint = brand.accent
                                        )
                                    }
                                    IconButton(onClick = { actionTarget = playlist }) {
                                        Icon(
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = stringResource(R.string.more_options),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            onClick = { if (items.isNotEmpty()) onPlayVideo(items, 0) }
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
        TechySheet(onDismiss = { actionTarget = null }, title = playlist.name) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                TechyGroup {
                    TechyRow(
                        title = stringResource(R.string.playlist_rename),
                        leading = {
                            TechyIconBadge(
                                icon = Icons.Filled.Edit,
                                background = MaterialTheme.colorScheme.surfaceContainerHighest,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        onClick = {
                            renameTarget = playlist
                            actionTarget = null
                        }
                    )
                    TechyDivider(startIndent = 16.dp)
                    TechyRow(
                        title = stringResource(R.string.playlist_delete),
                        destructive = true,
                        leading = {
                            TechyIconBadge(
                                icon = Icons.Filled.Delete,
                                background = brand.destructive.copy(alpha = 0.12f),
                                tint = brand.destructive
                            )
                        },
                        onClick = {
                            deleteTarget = playlist
                            actionTarget = null
                        }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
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
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
            destructive = true
        )
    }
}

/** Favorite videos shown as a grid. */
@Composable
fun FavoriteVideosScreen(
    viewModel: VideoViewModel,
    onBack: () -> Unit,
    onPlayVideo: (List<VideoItem>, Int) -> Unit
) {
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val favorites = videos.filter { favoriteIds.contains(it.id.toString()) }

    Column(modifier = Modifier.fillMaxSize()) {
        TechyInlineBar(
            title = stringResource(R.string.home_favorites),
            subtitle = pluralStringResource(
                R.plurals.videos_count,
                favorites.size,
                favorites.size
            ),
            leading = {
                TechyIconButton(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.back),
                    onClick = onBack
                )
            }
        )
        if (favorites.isEmpty()) {
            TechyStatePanel(
                title = stringResource(R.string.no_favorites_title),
                message = stringResource(R.string.no_video_favorites_body),
                icon = painterResource(R.drawable.ic_video_library)
            )
        } else {
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(favorites.size) { index ->
                    val video = favorites[index]
                    com.techvisiondz.techyplayer.ui.component.VideoCard(
                        video = video,
                        isFavorite = true,
                        onClick = { onPlayVideo(favorites, index) },
                        onLongClick = { onPlayVideo(favorites, index) },
                        onToggleFavorite = { viewModel.toggleFavorite(video.id) }
                    )
                }
            }
        }
    }
}
