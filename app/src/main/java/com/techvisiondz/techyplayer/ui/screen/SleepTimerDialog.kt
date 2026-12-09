package com.techvisiondz.techyplayer.ui.screen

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.formatDuration

/**
 * Sleep timer with quick presets, a custom duration field and the remaining
 * time when a timer is already running.
 */
@Composable
fun SleepTimerDialog(
    viewModel: PlaybackViewModel,
    onDismiss: () -> Unit
) {
    val brand = LocalTechyBrand.current
    val remaining by viewModel.sleepTimerRemainingMs.collectAsStateWithLifecycle()
    var customMinutes by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }

    val presets = listOf(5, 10, 15, 30, 45, 60)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 24.dp
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = stringResource(R.string.sleep_timer_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.sleep_timer_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (remaining != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(
                            R.string.sleep_timer_active,
                            formatDuration(remaining ?: 0L)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = brand.accent
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.take(3).forEach { minutes ->
                        PresetChip(minutes) {
                            viewModel.startSleepTimer(minutes * 60_000L)
                            onDismiss()
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.drop(3).forEach { minutes ->
                        PresetChip(minutes) {
                            viewModel.startSleepTimer(minutes * 60_000L)
                            onDismiss()
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = customMinutes,
                    onValueChange = {
                        customMinutes = it.filter(Char::isDigit).take(3)
                        invalid = false
                    },
                    label = { Text(stringResource(R.string.sleep_timer_custom_hint)) },
                    singleLine = true,
                    isError = invalid,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                if (invalid) {
                    Text(
                        text = stringResource(R.string.sleep_timer_invalid),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = stringResource(R.string.cancel),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (remaining != null) {
                        TextButton(
                            onClick = {
                                viewModel.cancelSleepTimer()
                                onDismiss()
                            }
                        ) {
                            Text(
                                text = stringResource(R.string.sleep_timer_cancel),
                                color = brand.destructive
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            val minutes = customMinutes.toIntOrNull()
                            if (minutes == null || minutes !in 1..720) {
                                invalid = true
                            } else {
                                viewModel.startSleepTimer(minutes * 60_000L)
                                onDismiss()
                            }
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.sleep_timer_start),
                            color = brand.accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(minutes: Int, onClick: () -> Unit) {
    val brand = LocalTechyBrand.current
    Box(
        modifier = Modifier
            .width(64.dp)
            .clip(CircleShape)
            .background(brand.accentSoft)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.sleep_timer_minutes, minutes),
            style = MaterialTheme.typography.labelMedium,
            color = brand.accent
        )
    }
}
