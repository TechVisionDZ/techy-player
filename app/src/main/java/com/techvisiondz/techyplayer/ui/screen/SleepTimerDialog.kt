package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.util.formatDuration

private val SLEEP_TIMER_PRESETS_MINUTES = listOf(15, 30, 45, 60, 90)

@Composable
fun SleepTimerDialog(
    viewModel: PlaybackViewModel,
    onDismiss: () -> Unit
) {
    val remainingMs by viewModel.sleepTimerRemainingMs.collectAsStateWithLifecycle()
    var customMinutes by rememberSaveable { mutableStateOf("") }
    val parsedMinutes = customMinutes.toIntOrNull()
    val isCustomValid = parsedMinutes != null && parsedMinutes in 1..720

    fun startCustomTimer() {
        if (!isCustomValid) return
        viewModel.startSleepTimer((parsedMinutes ?: 0) * 60_000L)
        customMinutes = ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.sleep_timer_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.sleep_timer_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (remainingMs != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_timer),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    R.string.sleep_timer_active,
                                    formatDuration(remainingMs ?: 0L)
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SLEEP_TIMER_PRESETS_MINUTES) { minutes ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                viewModel.startSleepTimer(minutes * 60_000L)
                            },
                            label = {
                                Text(stringResource(R.string.sleep_timer_minutes, minutes))
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = customMinutes,
                        onValueChange = { value ->
                            customMinutes = value.filter(Char::isDigit).take(3)
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.sleep_timer_custom_hint)) },
                        singleLine = true,
                        isError = customMinutes.isNotEmpty() && !isCustomValid,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { startCustomTimer() })
                    )
                    Button(
                        onClick = { startCustomTimer() },
                        enabled = isCustomValid
                    ) {
                        Text(stringResource(R.string.sleep_timer_start))
                    }
                }
                if (customMinutes.isNotEmpty() && !isCustomValid) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.sleep_timer_invalid),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (remainingMs != null) {
                        viewModel.cancelSleepTimer()
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(
                    stringResource(
                        if (remainingMs != null) {
                            R.string.sleep_timer_cancel
                        } else {
                            R.string.cancel
                        }
                    )
                )
            }
        }
    )
}
