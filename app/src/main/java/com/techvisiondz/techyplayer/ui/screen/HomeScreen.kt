package com.techvisiondz.techyplayer.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.CompactTrackCard
import com.techvisiondz.techyplayer.ui.component.EmptyState
import com.techvisiondz.techyplayer.ui.component.LoadingState
import com.techvisiondz.techyplayer.ui.component.PermissionPrompt
import com.techvisiondz.techyplayer.ui.component.SectionHeader
import com.techvisiondz.techyplayer.ui.component.TrackRow
import com.techvisiondz.techyplayer.ui.util.Greeting
import com.techvisiondz.techyplayer.ui.util.greetingForHour
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: PlaybackViewModel,
    videoViewModel: VideoViewModel,
    hasAudioPermission: Boolean,
    audioPermissionDenied: Boolean,
    hasVideoPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tracks        by viewModel.tracks.collectAsStateWithLifecycle()
    val isLoading     by viewModel.isLoading.collectAsStateWithLifecycle()
    val loadError     by viewModel.loadError.collectAsStateWithLifecycle()
    val recentTracks  by viewModel.recentTracks.collectAsStateWithLifecycle()
    val favoriteIds   by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val currentTrack  by viewModel.currentTrack.collectAsStateWithLifecycle()
    val isPlaying     by viewModel.isPlaying.collectAsStateWithLifecycle()
    val videos        by videoViewModel.videos.collectAsStateWithLifecycle()
    val videosLoading by videoViewModel.isLoading.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val audioPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val showRationale = (context as? ComponentActivity)
        ?.shouldShowRequestPermissionRationale(audioPermission) == true

    val recentlyAdded = remember(tracks) {
        tracks.sortedByDescending { it.dateAddedMs }.take(5)
    }
    val favoriteTracks = remember(tracks, favoriteIds) {
        tracks.filter { it.id in favoriteIds }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ── Header ──────────────────────────────────────────────────
            item { HomeHeader() }

            // ── Quick access cards ──────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessCard(
                        iconRes = R.drawable.ic_music_note,
                        title = stringResource(R.string.home_quick_music),
                        subtitle = when {
                            !hasAudioPermission -> stringResource(R.string.home_browse)
                            isLoading -> stringResource(R.string.loading)
                            else -> pluralStringResource(
                                R.plurals.music_track_count, tracks.size, tracks.size
                            )
                        },
                        onClick = onOpenMusic,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessCard(
                        iconRes = R.drawable.ic_video_library,
                        title = stringResource(R.string.home_quick_videos),
                        subtitle = when {
                            !hasVideoPermission -> stringResource(R.string.home_browse)
                            videosLoading -> stringResource(R.string.loading)
                            else -> pluralStringResource(
                                R.plurals.videos_count, videos.size, videos.size
                            )
                        },
                        onClick = onOpenVideos,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── State-dependent content ─────────────────────────────────
            when {
                !hasAudioPermission -> item {
                    PermissionPrompt(
                        iconRes = R.drawable.ic_music_note,
                        title = stringResource(R.string.audio_permission_title),
                        description = stringResource(
                            if (audioPermissionDenied) R.string.audio_permission_denied
                            else R.string.audio_permission_required
                        ),
                        actionLabel = stringResource(R.string.retry_permission),
                        onAction = onRequestAudioPermission,
                        showSettingsHint = audioPermissionDenied && !showRationale,
                        settingsLabel = stringResource(R.string.open_app_settings),
                        onOpenSettings = onOpenAppSettings
                    )
                }

                isLoading -> item {
                    LoadingState(label = stringResource(R.string.home_loading))
                }

                loadError && tracks.isEmpty() -> item {
                    EmptyState(
                        iconRes = R.drawable.ic_info,
                        title = stringResource(R.string.library_load_error_title),
                        description = stringResource(R.string.library_load_error_body),
                        actionLabel = stringResource(R.string.refresh),
                        onAction = viewModel::loadTracks
                    )
                }

                tracks.isEmpty() -> item {
                    EmptyState(
                        iconRes = R.drawable.ic_music_note,
                        title = stringResource(R.string.home_library_empty_title),
                        description = stringResource(R.string.home_library_empty_body),
                        actionLabel = stringResource(R.string.refresh),
                        onAction = viewModel::loadTracks
                    )
                }

                else -> {
                    // Recently played carousel
                    item {
                        SectionHeader(
                            title = stringResource(R.string.home_recently_played),
                            actionLabel = stringResource(R.string.see_all),
                            onAction = onOpenMusic
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        if (recentTracks.isEmpty()) {
                            SectionHint(stringResource(R.string.home_no_recent))
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(recentTracks, key = { it.id }) { track ->
                                    CompactTrackCard(
                                        track = track,
                                        onClick = {
                                            viewModel.selectTrack(track)
                                            onOpenNowPlaying()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Recently added list
                    item {
                        SectionHeader(title = stringResource(R.string.home_recently_added))
                        Spacer(modifier = Modifier.height(12.dp))
                        if (recentlyAdded.isEmpty()) {
                            SectionHint(stringResource(R.string.home_no_recent_added))
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                recentlyAdded.forEach { track ->
                                    TrackRow(
                                        track = track,
                                        isCurrent = currentTrack?.id == track.id,
                                        isPlaying = isPlaying,
                                        isFavorite = track.id in favoriteIds,
                                        onSelect = {
                                            viewModel.selectTrack(track)
                                            onOpenNowPlaying()
                                        },
                                        onToggleFavorite = { viewModel.toggleFavorite(track.id) }
                                    )
                                }
                            }
                        }
                    }

                    // Favorites carousel
                    item {
                        SectionHeader(title = stringResource(R.string.home_favorites))
                        Spacer(modifier = Modifier.height(12.dp))
                        if (favoriteTracks.isEmpty()) {
                            SectionHint(stringResource(R.string.home_no_favorites))
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(favoriteTracks, key = { it.id }) { track ->
                                    CompactTrackCard(
                                        track = track,
                                        onClick = {
                                            viewModel.selectTrack(track)
                                            onOpenNowPlaying()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HomeHeader — greeting + app title with violet accent
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun HomeHeader() {
    val greeting = remember {
        greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
    }
    val greetingText = stringResource(
        when (greeting) {
            Greeting.MORNING   -> R.string.home_greeting_morning
            Greeting.AFTERNOON -> R.string.home_greeting_afternoon
            Greeting.EVENING   -> R.string.home_greeting_evening
        }
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Greeting pill label
            Text(
                text = greetingText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        // Gradient icon badge
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_music_note),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// QuickAccessCard — music / video library shortcut cards
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun QuickAccessCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SectionHint — small inline hint when section is empty
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun SectionHint(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_music_note),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
