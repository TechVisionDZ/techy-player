package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.LanguageMode
import com.techvisiondz.techyplayer.data.RepeatMode
import com.techvisiondz.techyplayer.data.ThemeMode
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.TechyDivider
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconBadge
import com.techvisiondz.techyplayer.ui.component.TechyLargeHeader
import com.techvisiondz.techyplayer.ui.component.TechyRow
import com.techvisiondz.techyplayer.ui.component.TechySectionHeader
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand

/**
 * Settings for the unified design. The former theme picker is gone: the app has
 * one identity. Language, playback tools, notification access, privacy and
 * about remain.
 */
@Composable
fun SettingsScreen(
    languageMode: LanguageMode,
    onLanguageModeChange: (LanguageMode) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    playbackViewModel: PlaybackViewModel,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    privacyOptionsRequired: Boolean,
    privacyOptionsOpening: Boolean,
    onOpenPrivacyOptions: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenSongs: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenManageMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    val context = LocalContext.current
    val tracks by playbackViewModel.tracks.collectAsStateWithLifecycle()
    val repeatMode by playbackViewModel.repeatMode.collectAsStateWithLifecycle()
    val shuffleEnabled by playbackViewModel.shuffleEnabled.collectAsStateWithLifecycle()
    val playlists by playbackViewModel.playlists.collectAsStateWithLifecycle()
    val favorites by playbackViewModel.favoriteIds.collectAsStateWithLifecycle()

    val scrollState = androidx.compose.foundation.lazy.rememberLazyListState()
    val collapsed by remember { derivedStateOf { scrollState.firstVisibleItemIndex > 0 } }

    val versionName = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }

    LazyColumn(
        state = scrollState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            TechyLargeHeader(
                title = stringResource(R.string.settings_title),
                collapsed = collapsed
            )
        }

        item {
            TechyBrandCard(versionName = versionName)
        }

        item {
            TechySectionHeader(
                title = stringResource(R.string.settings_appearance),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                AppearanceOption(
                    label = stringResource(R.string.appearance_light),
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { onThemeModeChange(ThemeMode.LIGHT) }
                )
                TechyDivider(startIndent = 16.dp)
                AppearanceOption(
                    label = stringResource(R.string.appearance_dark),
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { onThemeModeChange(ThemeMode.DARK) }
                )
                TechyDivider(startIndent = 16.dp)
                AppearanceOption(
                    label = stringResource(R.string.appearance_system),
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { onThemeModeChange(ThemeMode.SYSTEM) }
                )
            }
            Text(
                text = stringResource(R.string.settings_appearance_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 26.dp, vertical = 8.dp)
            )
        }

        item {
            TechySectionHeader(
                title = stringResource(R.string.settings_playback),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                TechyRow(
                    title = stringResource(R.string.equalizer_title),
                    subtitle = stringResource(R.string.settings_equalizer_description),
                    leading = {
                        TechyIconBadge(painter = painterResource(R.drawable.ic_equalizer))
                    },
                    showChevron = true,
                    onClick = onOpenEqualizer
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.queue_title),
                    subtitle = stringResource(R.string.settings_queue_description),
                    leading = {
                        TechyIconBadge(painter = painterResource(R.drawable.ic_queue_music))
                    },
                    showChevron = true,
                    onClick = onOpenQueue
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.sleep_timer_title),
                    subtitle = stringResource(R.string.settings_sleep_timer_description),
                    leading = {
                        TechyIconBadge(painter = painterResource(R.drawable.ic_timer))
                    },
                    showChevron = true,
                    onClick = onOpenSleepTimer
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.settings_shuffle),
                    subtitle = stringResource(
                        if (shuffleEnabled) R.string.option_on
                        else R.string.option_off
                    ),
                    leading = {
                        TechyIconBadge(painter = painterResource(R.drawable.ic_shuffle))
                    },
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = shuffleEnabled,
                            onCheckedChange = { playbackViewModel.setShuffleEnabled(it) }
                        )
                    }
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.settings_repeat),
                    subtitle = stringResource(
                        when (repeatMode) {
                            RepeatMode.OFF -> R.string.option_off
                            RepeatMode.ALL -> R.string.option_all
                            RepeatMode.ONE -> R.string.option_one
                        }
                    ),
                    leading = {
                        TechyIconBadge(painter = painterResource(R.drawable.ic_repeat))
                    },
                    onClick = { playbackViewModel.cycleRepeatMode() },
                    showChevron = true
                )
            }
        }

        item {
            TechySectionHeader(
                title = stringResource(R.string.settings_library),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                TechyRow(
                    title = stringResource(R.string.settings_songs),
                    subtitle = pluralStringResource(
                        R.plurals.music_track_count,
                        tracks.size,
                        tracks.size
                    ),
                    leading = {
                        TechyIconBadge(painter = painterResource(R.drawable.ic_music_note))
                    },
                    showChevron = true,
                    onClick = onOpenSongs
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.playlists_title),
                    subtitle = pluralStringResource(
                        R.plurals.playlist_count,
                        playlists.size,
                        playlists.size
                    ),
                    leading = {
                        TechyIconBadge(painter = painterResource(R.drawable.ic_playlist))
                    },
                    showChevron = true,
                    onClick = onOpenPlaylists
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.home_favorites),
                    subtitle = pluralStringResource(
                        R.plurals.music_track_count,
                        favorites.size,
                        favorites.size
                    ),
                    leading = {
                        TechyIconBadge(icon = Icons.Filled.Check)
                    },
                    showChevron = true,
                    onClick = onOpenFavorites
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.settings_manage_media),
                    subtitle = stringResource(R.string.settings_manage_media_description),
                    leading = {
                        TechyIconBadge(
                            icon = Icons.Filled.Delete,
                            background = brand.destructive.copy(alpha = 0.12f),
                            tint = brand.destructive
                        )
                    },
                    showChevron = true,
                    onClick = onOpenManageMedia
                )
            }
        }

        item {
            TechySectionHeader(
                title = stringResource(R.string.settings_language),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                LanguageOption(
                    label = stringResource(R.string.settings_language_system),
                    selected = languageMode == LanguageMode.SYSTEM,
                    onClick = { onLanguageModeChange(LanguageMode.SYSTEM) }
                )
                TechyDivider(startIndent = 16.dp)
                LanguageOption(
                    label = stringResource(R.string.language_english),
                    selected = languageMode == LanguageMode.ENGLISH,
                    onClick = { onLanguageModeChange(LanguageMode.ENGLISH) }
                )
                TechyDivider(startIndent = 16.dp)
                LanguageOption(
                    label = stringResource(R.string.language_arabic),
                    selected = languageMode == LanguageMode.ARABIC,
                    onClick = { onLanguageModeChange(LanguageMode.ARABIC) }
                )
                TechyDivider(startIndent = 16.dp)
                LanguageOption(
                    label = stringResource(R.string.language_french),
                    selected = languageMode == LanguageMode.FRENCH,
                    onClick = { onLanguageModeChange(LanguageMode.FRENCH) }
                )
                TechyDivider(startIndent = 16.dp)
                LanguageOption(
                    label = stringResource(R.string.language_russian),
                    selected = languageMode == LanguageMode.RUSSIAN,
                    onClick = { onLanguageModeChange(LanguageMode.RUSSIAN) }
                )
            }
        }

        item {
            TechySectionHeader(
                title = stringResource(R.string.settings_notifications),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                TechyRow(
                    title = stringResource(R.string.settings_notifications),
                    subtitle = stringResource(
                        if (hasNotificationPermission) {
                            R.string.settings_notifications_description
                        } else {
                            R.string.notification_permission_missing
                        }
                    ),
                    leading = {
                        TechyIconBadge(icon = Icons.Filled.Notifications)
                    },
                    showChevron = true,
                    onClick = {
                        if (hasNotificationPermission) {
                            onOpenNotificationSettings()
                        } else {
                            onRequestNotificationPermission()
                        }
                    }
                )
            }
        }

        item {
            TechySectionHeader(
                title = stringResource(R.string.settings_privacy),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                TechyRow(
                    title = stringResource(R.string.privacy_policy_title),
                    subtitle = stringResource(R.string.privacy_policy_summary),
                    leading = {
                        TechyIconBadge(icon = Icons.Filled.Lock)
                    },
                    showChevron = true,
                    onClick = onOpenPrivacyPolicy
                )
                if (privacyOptionsRequired) {
                    TechyDivider(startIndent = 16.dp)
                    TechyRow(
                        title = stringResource(R.string.privacy_options_title),
                        subtitle = stringResource(
                            if (privacyOptionsOpening) {
                                R.string.privacy_options_loading
                            } else {
                                R.string.privacy_options_summary
                            }
                        ),
                        leading = {
                            TechyIconBadge(icon = Icons.Filled.Lock)
                        },
                        showChevron = true,
                        enabled = !privacyOptionsOpening,
                        onClick = onOpenPrivacyOptions
                    )
                }
            }
        }

        item {
            TechySectionHeader(
                title = stringResource(R.string.settings_about),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                TechyRow(
                    title = stringResource(R.string.settings_version),
                    subtitle = versionName,
                    leading = {
                        TechyIconBadge(icon = Icons.Filled.Info)
                    }
                )
                TechyDivider(startIndent = 16.dp)
                TechyRow(
                    title = stringResource(R.string.about_developed_by),
                    subtitle = stringResource(R.string.about_copyright),
                    leading = {
                        TechyIconBadge(
                            painter = painterResource(R.drawable.ic_info),
                            background = brand.accentSoft
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = stringResource(R.string.settings_about_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp)
            )
        }
    }
}

@Composable
private fun AppearanceOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    LanguageOption(label = label, selected = selected, onClick = onClick)
}

@Composable
private fun LanguageOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val brand = LocalTechyBrand.current
    TechyRow(
        title = label,
        onClick = onClick,
        showChevron = false,
        trailing = {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = brand.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    )
}

/** Brand identity card: the new logo, name and version, on a brand gradient. */
@Composable
fun TechyBrandCard(
    versionName: String,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(brand.heroStart, brand.heroEnd)))
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo_techy),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(46.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.about_developed_by),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = stringResource(R.string.settings_version) + " " + versionName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
    }
}
