package com.techvisiondz.techyplayer.ui.screen

import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.AppPreferences
import com.techvisiondz.techyplayer.data.LanguageMode
import com.techvisiondz.techyplayer.data.RepeatMode
import com.techvisiondz.techyplayer.data.ThemeMode
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.ScreenHeader
import com.techvisiondz.techyplayer.ui.util.findActivity
import com.techvisiondz.techyplayer.ui.util.formatDuration
import com.techvisiondz.techyplayer.update.UpdateManager
import com.techvisiondz.techyplayer.update.UpdateState
import com.techvisiondz.techyplayer.update.UpdateStore
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    languageMode: LanguageMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageModeChange: (LanguageMode) -> Unit,
    playbackViewModel: PlaybackViewModel,
    onOpenNotificationSettings: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shuffleEnabled by playbackViewModel.shuffleEnabled.collectAsStateWithLifecycle()
    val repeatMode by playbackViewModel.repeatMode.collectAsStateWithLifecycle()
    val equalizerState by playbackViewModel.equalizerState.collectAsStateWithLifecycle()
    val queue by playbackViewModel.queue.collectAsStateWithLifecycle()
    val sleepTimerRemainingMs by
        playbackViewModel.sleepTimerRemainingMs.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appVersion = remember { readVersionName(context.packageManager, context.packageName) }
    val appPreferences = remember(context) { AppPreferences(context) }
    val updateManager = remember(context) { UpdateManager(appPreferences) }
    val updateState by updateManager.updateState.collectAsStateWithLifecycle()
    var preferredStore by remember { mutableStateOf(updateManager.getPreferredStore()) }
    val coroutineScope = rememberCoroutineScope()

    val equalizerSummary = when {
        !equalizerState.queried -> stringResource(R.string.loading)
        !equalizerState.supported -> stringResource(R.string.equalizer_unavailable_title)
        equalizerState.enabled -> stringResource(R.string.option_on)
        else -> stringResource(R.string.option_off)
    }
    val queueSummary = if (queue.isEmpty()) {
        stringResource(R.string.queue_nothing_queued)
    } else {
        pluralStringResource(R.plurals.queue_count, queue.size, queue.size)
    }
    val sleepTimerSummary = sleepTimerRemainingMs?.let { remaining ->
        stringResource(R.string.sleep_timer_active, formatDuration(remaining))
    } ?: stringResource(R.string.sleep_timer_off)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                ScreenHeader(title = stringResource(R.string.settings_title))
            }

            item {
                SettingsSection(
                    title = stringResource(R.string.settings_appearance),
                    iconRes = R.drawable.ic_palette
                ) {
                    SettingsChoiceRow(
                        label = stringResource(R.string.settings_theme_system),
                        selected = themeMode == ThemeMode.SYSTEM,
                        onClick = { onThemeModeChange(ThemeMode.SYSTEM) }
                    )
                    SettingsChoiceRow(
                        label = stringResource(R.string.settings_theme_light),
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = { onThemeModeChange(ThemeMode.LIGHT) }
                    )
                    SettingsChoiceRow(
                        label = stringResource(R.string.settings_theme_dark),
                        selected = themeMode == ThemeMode.DARK,
                        onClick = { onThemeModeChange(ThemeMode.DARK) }
                    )
                }
            }

            item {
                SettingsSection(
                    title = stringResource(R.string.settings_language),
                    iconRes = R.drawable.ic_language
                ) {
                    SettingsChoiceRow(
                        label = stringResource(R.string.settings_language_system),
                        selected = languageMode == LanguageMode.SYSTEM,
                        onClick = { onLanguageModeChange(LanguageMode.SYSTEM) }
                    )
                    SettingsChoiceRow(
                        label = stringResource(R.string.language_english),
                        selected = languageMode == LanguageMode.ENGLISH,
                        onClick = { onLanguageModeChange(LanguageMode.ENGLISH) }
                    )
                    SettingsChoiceRow(
                        label = stringResource(R.string.language_arabic),
                        selected = languageMode == LanguageMode.ARABIC,
                        onClick = { onLanguageModeChange(LanguageMode.ARABIC) }
                    )
                    SettingsChoiceRow(
                        label = stringResource(R.string.language_french),
                        selected = languageMode == LanguageMode.FRENCH,
                        onClick = { onLanguageModeChange(LanguageMode.FRENCH) }
                    )
                    SettingsChoiceRow(
                        label = stringResource(R.string.language_russian),
                        selected = languageMode == LanguageMode.RUSSIAN,
                        onClick = { onLanguageModeChange(LanguageMode.RUSSIAN) }
                    )
                }
            }

            item {
                SettingsSection(
                    title = stringResource(R.string.settings_playback),
                    iconRes = R.drawable.ic_equalizer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = shuffleEnabled,
                                role = Role.Switch,
                                onValueChange = playbackViewModel::setShuffleEnabled
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_shuffle),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_shuffle),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = stringResource(R.string.settings_shuffle_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = shuffleEnabled,
                            onCheckedChange = null
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_repeat),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_repeat),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = stringResource(R.string.settings_repeat_description),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RepeatChip(
                                label = stringResource(R.string.option_off),
                                selected = repeatMode == RepeatMode.OFF,
                                onClick = { playbackViewModel.setRepeatMode(RepeatMode.OFF) }
                            )
                            RepeatChip(
                                label = stringResource(R.string.option_all),
                                selected = repeatMode == RepeatMode.ALL,
                                onClick = { playbackViewModel.setRepeatMode(RepeatMode.ALL) }
                            )
                            RepeatChip(
                                label = stringResource(R.string.option_one),
                                selected = repeatMode == RepeatMode.ONE,
                                onClick = { playbackViewModel.setRepeatMode(RepeatMode.ONE) }
                            )
                        }
                    }
                }
            }

            item {
                SettingsSection(
                    title = stringResource(R.string.settings_audio_tools),
                    iconRes = R.drawable.ic_equalizer
                ) {
                    SettingsNavigationRow(
                        iconRes = R.drawable.ic_equalizer,
                        title = stringResource(R.string.equalizer_title),
                        subtitle = equalizerSummary,
                        onClick = onOpenEqualizer
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    SettingsNavigationRow(
                        iconRes = R.drawable.ic_queue_music,
                        title = stringResource(R.string.queue_title),
                        subtitle = queueSummary,
                        onClick = onOpenQueue
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                    SettingsNavigationRow(
                        iconRes = R.drawable.ic_timer,
                        title = stringResource(R.string.sleep_timer_title),
                        subtitle = sleepTimerSummary,
                        onClick = onOpenSleepTimer
                    )
                }
            }

            item {
                SettingsSection(
                    title = stringResource(R.string.settings_notifications),
                    iconRes = R.drawable.ic_notifications
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_notifications),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.settings_notifications_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onOpenNotificationSettings,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.settings_notification_settings))
                        }
                    }
                }
            }

            item {
                SettingsSection(
                    title = stringResource(R.string.settings_app_updates),
                    iconRes = R.drawable.ic_info
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_preferred_store),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SettingsChoiceRow(
                            label = stringResource(R.string.update_store_automatic),
                            selected = preferredStore == UpdateStore.AUTOMATIC,
                            onClick = {
                                preferredStore = UpdateStore.AUTOMATIC
                                updateManager.setPreferredStore(UpdateStore.AUTOMATIC)
                            }
                        )
                        SettingsChoiceRow(
                            label = stringResource(R.string.update_store_google_play),
                            selected = preferredStore == UpdateStore.GOOGLE_PLAY,
                            onClick = {
                                preferredStore = UpdateStore.GOOGLE_PLAY
                                updateManager.setPreferredStore(UpdateStore.GOOGLE_PLAY)
                            }
                        )
                        SettingsChoiceRow(
                            label = stringResource(R.string.update_store_rustore),
                            selected = preferredStore == UpdateStore.RUSTORE,
                            onClick = {
                                preferredStore = UpdateStore.RUSTORE
                                updateManager.setPreferredStore(UpdateStore.RUSTORE)
                            }
                        )
                        SettingsChoiceRow(
                            label = stringResource(R.string.update_store_apkpure),
                            selected = preferredStore == UpdateStore.APK_PURE,
                            onClick = {
                                preferredStore = UpdateStore.APK_PURE
                                updateManager.setPreferredStore(UpdateStore.APK_PURE)
                            }
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        val statusText = when (val state = updateState) {
                            UpdateState.Idle -> stringResource(R.string.update_status_idle)
                            UpdateState.Checking -> stringResource(R.string.update_status_checking)
                            UpdateState.UpToDate -> stringResource(R.string.update_status_uptodate)
                            is UpdateState.UpdateAvailable -> stringResource(
                                R.string.update_status_available,
                                state.latestVersionName
                            )
                            is UpdateState.Unsupported -> state.reason
                            is UpdateState.Failed -> state.message
                        }

                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val availableState = updateState as? UpdateState.UpdateAvailable
                        if (availableState?.releaseNotes != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        shape = MaterialTheme.shapes.small
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.update_release_notes),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = availableState.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    coroutineScope.launch {
                                        updateManager.checkUpdate(context).collect()
                                    }
                                }
                            ) {
                                Text(stringResource(R.string.update_check_button))
                            }

                            if (availableState?.canUpdateInApp == true) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        context.findActivity()?.let { activity ->
                                            coroutineScope.launch {
                                                updateManager.startUpdate(activity).collect()
                                            }
                                        }
                                    }
                                ) {
                                    Text(stringResource(R.string.update_now_button))
                                }
                            }
                        }
                    }
                }
            }

            item {
                SettingsSection(
                    title = stringResource(R.string.settings_about),
                    iconRes = R.drawable.ic_info
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.settings_about_description),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        AboutRow(
                            label = stringResource(R.string.settings_app_label),
                            value = stringResource(R.string.app_name)
                        )
                        AboutRow(
                            label = stringResource(R.string.settings_version),
                            value = appVersion
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.about_developed_by),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.about_copyright),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    @DrawableRes iconRes: Int,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsNavigationRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
private fun RepeatChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) }
    )
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Suppress("DEPRECATION")
private fun readVersionName(packageManager: PackageManager, packageName: String): String {
    return runCatching {
        packageManager.getPackageInfo(packageName, 0).versionName
    }.getOrNull().orEmpty()
}
