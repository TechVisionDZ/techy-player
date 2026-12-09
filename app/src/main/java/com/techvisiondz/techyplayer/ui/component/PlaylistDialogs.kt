package com.techvisiondz.techyplayer.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.Playlist
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand

/**
 * Bottom sheet listing every playlist with a "new playlist" action. Used when
 * adding one or many songs (or videos) to a playlist.
 */
@Composable
fun PlaylistPickerSheet(
    playlists: List<Playlist>,
    onDismiss: () -> Unit,
    onPick: (Playlist) -> Unit,
    onCreateNew: () -> Unit,
    title: String,
    itemLabel: String
) {
    val brand = LocalTechyBrand.current
    TechySheet(onDismiss = onDismiss, title = title) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            TechyGroup {
                TechyRow(
                    title = stringResource(R.string.playlist_create),
                    leading = {
                        TechyIconBadge(
                            icon = Icons.Filled.Add,
                            background = brand.accentSoft,
                            tint = brand.accent
                        )
                    },
                    onClick = onCreateNew
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (playlists.isEmpty()) {
                Text(
                    text = stringResource(R.string.playlist_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                )
            } else {
                TechyGroup {
                    playlists.forEachIndexed { index, playlist ->
                        TechyRow(
                            title = playlist.name,
                            subtitle = pluralStringResource(
                                R.plurals.playlist_items_count,
                                playlist.trackCount,
                                playlist.trackCount,
                                itemLabel
                            ),
                            leading = {
                                TechyIconBadge(
                                    painter = painterResource(R.drawable.ic_playlist),
                                    background = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            onClick = { onPick(playlist) }
                        )
                        if (index != playlists.lastIndex) {
                            TechyDivider(startIndent = 16.dp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/** Action sheet for a playlist: play, shuffle, rename or delete. */
@Composable
fun PlaylistActionsSheet(
    playlist: Playlist,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    itemLabel: String
) {
    val brand = LocalTechyBrand.current
    TechySheet(onDismiss = onDismiss, title = playlist.name) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = pluralStringResource(
                    R.plurals.playlist_items_count,
                    playlist.trackCount,
                    playlist.trackCount,
                    itemLabel
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
            )
            TechyGroup {
                TechyRow(
                    title = stringResource(R.string.play_all),
                    leading = {
                        TechyIconBadge(
                            painter = painterResource(R.drawable.ic_play),
                            background = brand.accentSoft,
                            tint = brand.accent
                        )
                    },
                    onClick = onPlay
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.shuffle_play),
                    leading = {
                        TechyIconBadge(
                            painter = painterResource(R.drawable.ic_shuffle),
                            background = brand.accentSoft,
                            tint = brand.accent
                        )
                    },
                    onClick = onShuffle
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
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
                    onClick = onRename
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.playlist_delete),
                    leading = {
                        TechyIconBadge(
                            icon = Icons.Filled.Delete,
                            background = brand.destructive.copy(alpha = 0.12f),
                            tint = brand.destructive
                        )
                    },
                    onClick = onDelete,
                    destructive = true
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * Rounded playlist tile used by the audio and video playlist grids. The mosaic
 * preview is built from the first four artworks (or a plain brand tile).
 */
@Composable
fun PlaylistTile(
    playlist: Playlist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artwork: (@Composable () -> Unit)? = null,
    itemLabel: String
) {
    val brand = LocalTechyBrand.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .background(
                    color = brand.accentSoft,
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (artwork != null) {
                artwork()
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_playlist),
                    contentDescription = null,
                    tint = brand.accent,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = playlist.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = pluralStringResource(
                R.plurals.playlist_items_count,
                playlist.trackCount,
                playlist.trackCount,
                itemLabel
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Compact header for a playlist detail screen with play and shuffle actions. */
@Composable
fun PlaylistHeaderActions(
    itemCount: Int,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Button(
            onClick = onPlay,
            enabled = itemCount > 0,
            shape = CircleShape,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = brand.accent,
                contentColor = Color.White
            ),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(stringResource(R.string.play_all), style = MaterialTheme.typography.labelLarge)
        }
        androidx.compose.material3.OutlinedButton(
            onClick = onShuffle,
            enabled = itemCount > 0,
            shape = CircleShape,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_shuffle),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(stringResource(R.string.shuffle_play), style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Utility to render a small "more" affordance consistently. */
@Composable
fun MoreIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TechyIconButton(
        icon = Icons.Filled.MoreVert,
        contentDescription = stringResource(R.string.more_options),
        onClick = onClick,
        modifier = modifier
    )
}

@Suppress("unused")
private val unusedCheck = Icons.Filled.Check
