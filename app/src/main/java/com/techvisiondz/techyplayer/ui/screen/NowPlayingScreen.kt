package com.techvisiondz.techyplayer.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AlbumArtwork
import com.techvisiondz.techyplayer.ui.component.EmptyState
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback
import com.techvisiondz.techyplayer.ui.util.hasDisplayName

@Composable
fun NowPlayingScreen(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenLyrics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPlaying      by viewModel.isPlaying.collectAsStateWithLifecycle()
    val currentTrack   by viewModel.currentTrack.collectAsStateWithLifecycle()
    val positionMs     by viewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs     by viewModel.durationMs.collectAsStateWithLifecycle()
    val favoriteIds    by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val shuffleEnabled by viewModel.shuffleEnabled.collectAsStateWithLifecycle()
    val repeatMode     by viewModel.repeatMode.collectAsStateWithLifecycle()

    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Blurred "ambient" artwork glow in the top-third ──────────────
        // This recreates the feel of a large artwork reflecting light on
        // the background without introducing expensive runtime blur.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        0.6f to MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
                        1.0f to MaterialTheme.colorScheme.background
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // ── Top bar ──────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = stringResource(R.string.now_playing),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )
                val track = currentTrack
                if (track != null) {
                    val isFavorite = track.id in favoriteIds
                    IconButton(
                        onClick = { viewModel.toggleFavorite(track.id) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite
                            else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.remove_from_favorites
                                else R.string.add_to_favorites
                            ),
                            tint = if (isFavorite) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            // ── Content ──────────────────────────────────────────────────
            val track = currentTrack
            if (track == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        iconRes = R.drawable.ic_music_note,
                        title = stringResource(R.string.no_song_selected),
                        description = stringResource(R.string.select_song_from_library)
                    )
                }
            } else {
                val unknownArtist = stringResource(R.string.unknown_artist)
                val unknownTitle  = stringResource(R.string.unknown_title)
                val title         = track.title.displayNameOrFallback(unknownTitle)
                val artist        = track.artist.displayNameOrFallback(unknownArtist)
                val album         = track.album.takeIf { it.hasDisplayName() }
                val totalDuration = durationMs.takeIf { it > 0L } ?: track.durationMs

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 28.dp)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // ── Artwork ───────────────────────────────────────────
                    // Track id drives the animated crossfade when track changes
                    AnimatedContent(
                        targetState = track.id,
                        transitionSpec = {
                            fadeIn(tween(400)) togetherWith fadeOut(tween(300))
                        },
                        label = "artwork_crossfade"
                    ) { artworkKey ->
                        // artworkKey is track.id — drives crossfade when track changes
                        @Suppress("UNUSED_EXPRESSION") artworkKey
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .widthIn(max = 360.dp)
                                .aspectRatio(1f)
                                // Soft ambient shadow
                                .shadow(
                                    elevation = 32.dp,
                                    shape = RoundedCornerShape(28.dp),
                                    clip = false,
                                    ambientColor = MaterialTheme.colorScheme.primary.copy(0.3f),
                                    spotColor = MaterialTheme.colorScheme.primary.copy(0.4f)
                                )
                        ) {
                            AlbumArtwork(
                                track = track,
                                modifier = Modifier.fillMaxSize(),
                                cornerRadius = 28.dp,
                                contentDescription = stringResource(
                                    R.string.album_artwork_description, title
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // ── Track info ────────────────────────────────────────
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (album != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = album,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ── Playback controls ─────────────────────────────────
                    PlaybackControls(
                        isPlaying = isPlaying,
                        onPlayPause = viewModel::togglePlayPause,
                        onPrevious = viewModel::skipToPrevious,
                        onNext = viewModel::skipToNext,
                        positionMs = positionMs,
                        durationMs = totalDuration,
                        onSeek = viewModel::seekTo,
                        enabled = true,
                        shuffleEnabled = shuffleEnabled,
                        onToggleShuffle = { viewModel.setShuffleEnabled(!shuffleEnabled) },
                        repeatMode = repeatMode,
                        onCycleRepeat = viewModel::cycleRepeatMode
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // ── Tool buttons row ──────────────────────────────────
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PlayerToolButton(
                            iconRes = R.drawable.ic_queue_music,
                            label = stringResource(R.string.queue_short),
                            onClick = onOpenQueue,
                            modifier = Modifier.weight(1f)
                        )
                        PlayerToolButton(
                            iconRes = R.drawable.ic_equalizer,
                            label = stringResource(R.string.equalizer_title),
                            onClick = onOpenEqualizer,
                            modifier = Modifier.weight(1f)
                        )
                        PlayerToolButton(
                            iconRes = R.drawable.ic_lyrics,
                            label = stringResource(R.string.lyrics_title),
                            onClick = onOpenLyrics,
                            modifier = Modifier.weight(1f)
                        )
                        PlayerToolButton(
                            iconRes = R.drawable.ic_timer,
                            label = stringResource(R.string.sleep_timer_title),
                            onClick = onOpenSleepTimer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun PlayerToolButton(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(onClick = onClick, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
