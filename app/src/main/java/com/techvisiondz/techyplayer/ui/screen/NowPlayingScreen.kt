package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.RepeatMode
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AlbumArtwork
import com.techvisiondz.techyplayer.ui.component.TechyGlassChip
import com.techvisiondz.techyplayer.ui.component.TechyRoundAction
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback
import com.techvisiondz.techyplayer.ui.util.formatDuration

/**
 * Full-screen audio player. The artwork sits on a soft brand wash, with a
 * minimal transport row and a compact row of secondary actions (lyrics, queue,
 * equalizer, sleep timer) that match the rest of the redesigned interface.
 */
@Composable
fun NowPlayingScreen(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenLyrics: () -> Unit
) {
    val brand = LocalTechyBrand.current
    val track by viewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val positionMs by viewModel.positionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()
    val shuffleEnabled by viewModel.shuffleEnabled.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val sleepTimer by viewModel.sleepTimerRemainingMs.collectAsStateWithLifecycle()

    var sliderValue by remember { mutableStateOf<Float?>(null) }
    val current = track

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        brand.heroStart.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.techvisiondz.techyplayer.ui.component.TechyIconButton(
                    icon = Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.back),
                    onClick = onBack
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.now_playing).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (sleepTimer != null) {
                        Text(
                            text = stringResource(
                                R.string.sleep_timer_active,
                                formatDuration(sleepTimer ?: 0L)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = brand.accent
                        )
                    }
                }
                com.techvisiondz.techyplayer.ui.component.TechyIconButton(
                    icon = Icons.Filled.Favorite,
                    contentDescription = stringResource(
                        if (current?.let { favoriteIds.contains(it.id) } == true) {
                            R.string.remove_from_favorites
                        } else {
                            R.string.add_to_favorites
                        }
                    ),
                    onClick = { current?.let { viewModel.toggleFavorite(it.id) } },
                    tint = if (current?.let { favoriteIds.contains(it.id) } == true) {
                        brand.accent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            if (current == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.no_song_selected),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.select_song_from_library),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
                return@Column
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp),
                contentAlignment = Alignment.Center
            ) {
                AlbumArtwork(
                    track = current,
                    cornerRadius = 34.dp,
                    contentDescription = stringResource(
                        R.string.album_artwork_description,
                        current.title
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(34.dp))
                        .background(Color.Black.copy(alpha = 0.1f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 30.dp)
                    .padding(top = 18.dp)
            ) {
                Text(
                    text = current.title.displayNameOrFallback(
                        stringResource(R.string.unknown_title)
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = current.artist.displayNameOrFallback(
                        stringResource(R.string.unknown_artist)
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(14.dp))

                val total = durationMs.takeIf { it > 0L } ?: current.durationMs
                val maxValue = if (total > 0L) total.toFloat() else 1f
                val value = (sliderValue ?: positionMs.toFloat()).coerceIn(0f, maxValue)
                Slider(
                    value = value,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = {
                        sliderValue?.let { viewModel.seekTo(it.toLong()) }
                        sliderValue = null
                    },
                    valueRange = 0f..maxValue,
                    enabled = total > 0L,
                    colors = SliderDefaults.colors(
                        thumbColor = brand.accent,
                        activeTrackColor = brand.accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = formatDuration(value.toLong()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = formatDuration(total),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransportIcon(
                        iconRes = R.drawable.ic_shuffle,
                        description = stringResource(
                            if (shuffleEnabled) R.string.shuffle_on else R.string.shuffle_off
                        ),
                        active = shuffleEnabled,
                        onClick = { viewModel.setShuffleEnabled(!shuffleEnabled) }
                    )
                    TransportIcon(
                        iconRes = R.drawable.ic_skip_previous,
                        description = stringResource(R.string.previous),
                        onClick = viewModel::skipToPrevious
                    )
                    androidx.compose.material3.Surface(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable(onClick = viewModel::togglePlayPause),
                        shape = CircleShape,
                        color = brand.accent,
                        contentColor = Color.White,
                        shadowElevation = 12.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(
                                    if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                                ),
                                contentDescription = stringResource(
                                    if (isPlaying) R.string.pause else R.string.play
                                ),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    TransportIcon(
                        iconRes = R.drawable.ic_skip_next,
                        description = stringResource(R.string.next),
                        onClick = viewModel::skipToNext
                    )
                    TransportIcon(
                        iconRes = when (repeatMode) {
                            RepeatMode.ONE -> R.drawable.ic_repeat_one
                            else -> R.drawable.ic_repeat
                        },
                        description = stringResource(
                            when (repeatMode) {
                                RepeatMode.OFF -> R.string.repeat_off
                                RepeatMode.ALL -> R.string.repeat_all
                                RepeatMode.ONE -> R.string.repeat_one
                            }
                        ),
                        active = repeatMode != RepeatMode.OFF,
                        onClick = viewModel::cycleRepeatMode
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SecondaryAction(
                        iconRes = R.drawable.ic_lyrics,
                        label = stringResource(R.string.lyrics_title),
                        onClick = onOpenLyrics,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryAction(
                        iconRes = R.drawable.ic_queue_music,
                        label = stringResource(R.string.queue_short),
                        onClick = onOpenQueue,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryAction(
                        iconRes = R.drawable.ic_equalizer,
                        label = stringResource(R.string.equalizer_title),
                        onClick = onOpenEqualizer,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryAction(
                        iconRes = R.drawable.ic_timer,
                        label = stringResource(R.string.sleep_timer_title),
                        onClick = onOpenSleepTimer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (shuffleEnabled) {
            TechyGlassChip(
                text = stringResource(R.string.shuffle_on),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 4.dp, end = 12.dp)
            )
        }
    }
}

@Composable
private fun TransportIcon(
    iconRes: Int,
    description: String,
    onClick: () -> Unit,
    active: Boolean = false
) {
    val brand = LocalTechyBrand.current
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = description,
            tint = if (active) brand.accent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SecondaryAction(
    iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
