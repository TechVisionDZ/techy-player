package com.techvisiondz.techyplayer.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback
import com.techvisiondz.techyplayer.ui.util.formatDuration

/**
 * Premium track row component.
 *
 * Visual improvements over the original:
 * - Animated background colour when track is current
 * - Violet primary tint on active equalizer icon
 * - Refined padding and spacing
 * - Favorite icon uses tertiary (amber) tint for warmth
 */
@Composable
fun TrackRow(
    track: AudioTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onPlayNext: (() -> Unit)? = null,
    onAddToQueue: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    onRemoveFromPlaylist: (() -> Unit)? = null
) {
    val unknownArtist = stringResource(R.string.unknown_artist)
    val unknownTitle  = stringResource(R.string.unknown_title)
    val artist        = track.artist.displayNameOrFallback(unknownArtist)
    val title         = track.title.displayNameOrFallback(unknownTitle)

    val hasMenu = onPlayNext != null || onAddToQueue != null ||
        onAddToPlaylist != null || onRemoveFromPlaylist != null
    var menuExpanded by remember { mutableStateOf(false) }

    // Animate surface colour transition
    val surfaceColor by animateColorAsState(
        targetValue = if (isCurrent) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = 300),
        label = "trackrow_bg"
    )

    Surface(
        onClick = onSelect,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = surfaceColor,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork
            AlbumArtwork(
                track = track,
                modifier = Modifier.size(50.dp),
                cornerRadius = 11.dp
            )
            Spacer(modifier = Modifier.width(12.dp))

            // Title + artist
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    // Animated equalizer badge when this track is active
                    if (isCurrent && isPlaying) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_equalizer),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Text(
                    text = artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Duration
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = formatDuration(track.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )

            // Favourite toggle
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite
                    else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.remove_from_favorites
                        else R.string.add_to_favorites
                    ),
                    tint = if (isFavorite) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    },
                    modifier = Modifier.size(18.dp)
                )
            }

            // Overflow menu
            if (hasMenu) {
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.more_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        onPlayNext?.let { action ->
                            TrackMenuItem(
                                label = stringResource(R.string.queue_play_next),
                                onClick = { menuExpanded = false; action() }
                            )
                        }
                        onAddToQueue?.let { action ->
                            TrackMenuItem(
                                label = stringResource(R.string.queue_add),
                                onClick = { menuExpanded = false; action() }
                            )
                        }
                        onAddToPlaylist?.let { action ->
                            TrackMenuItem(
                                label = stringResource(R.string.playlist_add_to),
                                onClick = { menuExpanded = false; action() }
                            )
                        }
                        onRemoveFromPlaylist?.let { action ->
                            TrackMenuItem(
                                label = stringResource(R.string.playlist_remove_track),
                                onClick = { menuExpanded = false; action() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackMenuItem(label: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label) },
        onClick = onClick
    )
}

/**
 * Compact card used in Home screen carousels (Recently Played, Favorites).
 */
@Composable
fun CompactTrackCard(
    track: AudioTrack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unknownArtist = stringResource(R.string.unknown_artist)
    val unknownTitle  = stringResource(R.string.unknown_title)
    Column(
        modifier = modifier
            .width(132.dp)
            .clickable(onClick = onClick)
    ) {
        AlbumArtwork(
            track = track,
            modifier = Modifier.size(132.dp),
            cornerRadius = 16.dp
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = track.title.displayNameOrFallback(unknownTitle),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = track.artist.displayNameOrFallback(unknownArtist),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
