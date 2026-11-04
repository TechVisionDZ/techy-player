package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.RepeatMode
import com.techvisiondz.techyplayer.ui.util.formatDuration

/**
 * Full transport controls used by the Now Playing screen. All actions are
 * forwarded to [com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel],
 * which talks to the single MediaController session.
 */
@Composable
fun PlaybackControls(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    enabled: Boolean,
    shuffleEnabled: Boolean,
    onToggleShuffle: () -> Unit,
    repeatMode: RepeatMode,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val seekLimit = durationMs.coerceAtLeast(1L).toFloat()
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }
    LaunchedEffect(positionMs, durationMs, isSeeking) {
        if (!isSeeking) {
            sliderPosition = positionMs.coerceIn(0L, durationMs.coerceAtLeast(0L)).toFloat()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Slider(
            value = sliderPosition.coerceIn(0f, seekLimit),
            onValueChange = {
                sliderPosition = it
                isSeeking = true
            },
            onValueChangeFinished = {
                onSeek(sliderPosition.toLong())
                isSeeking = false
            },
            valueRange = 0f..seekLimit,
            enabled = enabled && durationMs > 0L,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(sliderPosition.toLong()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatDuration(durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleShuffle,
                enabled = enabled,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_shuffle),
                    contentDescription = stringResource(
                        if (shuffleEnabled) R.string.shuffle_on else R.string.shuffle_off
                    ),
                    tint = if (shuffleEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(23.dp)
                )
            }

            IconButton(
                onClick = onPrevious,
                enabled = enabled,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_previous),
                    contentDescription = stringResource(R.string.previous),
                    modifier = Modifier.size(31.dp)
                )
            }

            FilledIconButton(
                onClick = onPlayPause,
                enabled = enabled,
                modifier = Modifier.size(76.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isPlaying) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pause),
                        contentDescription = stringResource(R.string.pause),
                        modifier = Modifier.size(36.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.play),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            IconButton(
                onClick = onNext,
                enabled = enabled,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_next),
                    contentDescription = stringResource(R.string.next),
                    modifier = Modifier.size(31.dp)
                )
            }

            IconButton(
                onClick = onCycleRepeat,
                enabled = enabled,
                modifier = Modifier.size(48.dp)
            ) {
                val description = when (repeatMode) {
                    RepeatMode.OFF -> stringResource(R.string.repeat_off)
                    RepeatMode.ALL -> stringResource(R.string.repeat_all)
                    RepeatMode.ONE -> stringResource(R.string.repeat_one)
                }
                Icon(
                    painter = painterResource(
                        if (repeatMode == RepeatMode.ONE) {
                            R.drawable.ic_repeat_one
                        } else {
                            R.drawable.ic_repeat
                        }
                    ),
                    contentDescription = description,
                    tint = if (repeatMode == RepeatMode.OFF) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    }
}
