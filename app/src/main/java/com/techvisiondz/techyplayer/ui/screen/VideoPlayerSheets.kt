package com.techvisiondz.techyplayer.ui.screen

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.VIDEO_SPEED_OPTIONS
import com.techvisiondz.techyplayer.media.model.VideoAspectRatio
import com.techvisiondz.techyplayer.media.model.VideoPlayerUiState
import com.techvisiondz.techyplayer.media.model.VideoTrackOption
import com.techvisiondz.techyplayer.ui.util.formatPlaybackSpeed

@StringRes
internal fun VideoAspectRatio.labelRes(): Int = when (this) {
    VideoAspectRatio.FIT -> R.string.video_aspect_fit
    VideoAspectRatio.FILL -> R.string.video_aspect_fill
    VideoAspectRatio.ZOOM -> R.string.video_aspect_zoom
    VideoAspectRatio.ORIGINAL -> R.string.video_aspect_original
}

@Composable
internal fun VideoAudioSheet(
    state: VideoPlayerUiState,
    onAuto: () -> Unit,
    onSelect: (VideoTrackOption) -> Unit
) {
    SheetColumn(title = stringResource(R.string.video_audio_tracks_title)) {
        TrackChoiceRow(
            label = stringResource(R.string.video_audio_auto),
            selected = state.audioAutoSelected,
            onClick = onAuto
        )
        if (state.audioTracks.isEmpty()) {
            Text(
                text = stringResource(R.string.video_audio_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )
        } else {
            state.audioTracks.forEach { option ->
                TrackChoiceRow(
                    label = option.label,
                    selected = option.selected && !state.audioAutoSelected,
                    enabled = option.supported,
                    onClick = { onSelect(option) }
                )
            }
        }
    }
}

@Composable
internal fun VideoSubtitlesSheet(
    state: VideoPlayerUiState,
    onOff: () -> Unit,
    onAuto: () -> Unit,
    onSelect: (VideoTrackOption) -> Unit,
    onAddSubtitle: () -> Unit
) {
    SheetColumn(title = stringResource(R.string.video_subtitles_title)) {
        TrackChoiceRow(
            label = stringResource(R.string.video_subtitles_off),
            selected = !state.subtitlesEnabled,
            onClick = onOff
        )
        TrackChoiceRow(
            label = stringResource(R.string.video_subtitles_auto),
            selected = state.subtitlesEnabled && state.textAutoSelected,
            onClick = onAuto
        )
        if (state.textTracks.isEmpty()) {
            Text(
                text = stringResource(R.string.video_subtitles_none),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )
        } else {
            state.textTracks.forEach { option ->
                TrackChoiceRow(
                    label = option.label,
                    selected = option.selected && state.subtitlesEnabled && !state.textAutoSelected,
                    enabled = option.supported,
                    onClick = { onSelect(option) }
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        OutlinedButton(
            onClick = onAddSubtitle,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_subtitles),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.video_subtitle_add))
        }
    }
}

@Composable
internal fun VideoSpeedSheet(
    currentSpeed: Float,
    onSelect: (Float) -> Unit
) {
    SheetColumn(title = stringResource(R.string.video_playback_speed)) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(VIDEO_SPEED_OPTIONS) { speed ->
                FilterChip(
                    selected = kotlin.math.abs(speed - currentSpeed) < 0.001f,
                    onClick = { onSelect(speed) },
                    label = { Text(formatPlaybackSpeed(speed)) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
internal fun VideoAspectSheet(
    current: VideoAspectRatio,
    onSelect: (VideoAspectRatio) -> Unit
) {
    SheetColumn(title = stringResource(R.string.video_aspect_ratio)) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(VideoAspectRatio.entries) { aspect ->
                FilterChip(
                    selected = aspect == current,
                    onClick = { onSelect(aspect) },
                    label = { Text(stringResource(aspect.labelRes())) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
internal fun VideoSettingsSheet(
    state: VideoPlayerUiState,
    onGesturesChange: (Boolean) -> Unit,
    onAddSubtitle: () -> Unit,
    onResetPosition: () -> Unit
) {
    SheetColumn(title = stringResource(R.string.video_settings_title)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.video_gestures),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = stringResource(R.string.video_gestures_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = state.gesturesEnabled,
                onCheckedChange = onGesturesChange
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        SettingsActionRow(
            iconRes = R.drawable.ic_subtitles,
            title = stringResource(R.string.video_subtitle_add),
            subtitle = stringResource(R.string.video_subtitle_add_description),
            onClick = onAddSubtitle
        )
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        SettingsActionRow(
            iconRes = R.drawable.ic_replay_10,
            title = stringResource(R.string.video_reset_position),
            subtitle = stringResource(R.string.video_reset_position_description),
            onClick = onResetPosition
        )
        Text(
            text = stringResource(R.string.video_settings_saved_locally),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }
}

@Composable
private fun SheetColumn(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun TrackChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            if (!enabled) {
                Text(
                    text = stringResource(R.string.video_track_unsupported),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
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
