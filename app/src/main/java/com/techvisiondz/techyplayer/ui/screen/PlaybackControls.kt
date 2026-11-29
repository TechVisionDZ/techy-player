package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.RepeatMode
import com.techvisiondz.techyplayer.ui.util.formatDuration

/**
 * Premium playback controls for the Now Playing screen.
 *
 * Visual improvements:
 * - Play/pause button: larger (80 dp), violet-filled with scale spring on press
 * - Prev/Next: 58 dp touch targets, solid onSurface tint
 * - Shuffle / Repeat: violet when active, dimmed when off
 * - Slider: violet thumb + active track, faint inactive track
 * - Progress labels: labelMedium, spaced at extremes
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

    // Animate play button scale for a satisfying press feedback
    val playButtonScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.96f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f),
        label = "play_btn_scale"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Seek Slider ───────────────────────────────────────────────────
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
                thumbColor         = MaterialTheme.colorScheme.primary,
                activeTrackColor   = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            )
        )

        // ── Time labels ───────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text  = formatDuration(sliderPosition.toLong()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text  = formatDuration(durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ── Main transport row ─────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle
            val shuffleTint by animateColorAsState(
                targetValue = if (shuffleEnabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                animationSpec = tween(200),
                label = "shuffle_tint"
            )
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
                    tint = shuffleTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Previous
            IconButton(
                onClick = onPrevious,
                enabled = enabled,
                modifier = Modifier.size(58.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_previous),
                    contentDescription = stringResource(R.string.previous),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(34.dp)
                )
            }

            // Play / Pause (hero button)
            Box(contentAlignment = Alignment.Center) {
                // Outer glow ring
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            CircleShape
                        )
                )
                FilledIconButton(
                    onClick = onPlayPause,
                    enabled = enabled,
                    modifier = Modifier
                        .size(72.dp)
                        .scale(playButtonScale),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor   = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (isPlaying) {
                        Icon(
                            painter = painterResource(R.drawable.ic_pause),
                            contentDescription = stringResource(R.string.pause),
                            modifier = Modifier.size(34.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.play),
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }

            // Next
            IconButton(
                onClick = onNext,
                enabled = enabled,
                modifier = Modifier.size(58.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_skip_next),
                    contentDescription = stringResource(R.string.next),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(34.dp)
                )
            }

            // Repeat
            val repeatTint by animateColorAsState(
                targetValue = if (repeatMode == RepeatMode.OFF)
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.primary,
                animationSpec = tween(200),
                label = "repeat_tint"
            )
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
                        if (repeatMode == RepeatMode.ONE) R.drawable.ic_repeat_one
                        else R.drawable.ic_repeat
                    ),
                    contentDescription = description,
                    tint = repeatTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
