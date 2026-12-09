package com.techvisiondz.techyplayer.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.formatDuration

/**
 * Playback queue rendered inside the standard bottom sheet. The current item is
 * highlighted with the brand accent and every row can be played, moved or
 * removed.
 */
@Composable
fun QueueSheetContent(
    viewModel: PlaybackViewModel,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    val queue by viewModel.queue.collectAsStateWithLifecycle()
    val currentIndex by viewModel.currentQueueIndex.collectAsStateWithLifecycle()

    if (queue.isEmpty()) {
        TechyStatePanel(
            title = stringResource(R.string.queue_empty_title),
            message = stringResource(R.string.queue_empty_body),
            icon = painterResource(R.drawable.ic_queue_music)
        )
        return
    }

    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            text = androidx.compose.ui.res.pluralStringResource(
                R.plurals.queue_count,
                queue.size,
                queue.size
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
        )

        queue.forEachIndexed { index, entry ->
            val isCurrent = index == currentIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isCurrent) brand.accentSoft else androidx.compose.ui.graphics.Color.Transparent
                    )
                    .clickable { viewModel.playQueueItem(index) }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = (index + 1).toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCurrent) brand.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(26.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title.ifBlank { stringResource(R.string.unknown_title) },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isCurrent) brand.accent else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.artist.ifBlank { stringResource(R.string.unknown_artist) },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = formatDuration(entry.durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    QueueAction(
                        iconRes = R.drawable.ic_arrow_back,
                        description = stringResource(R.string.queue_move_up),
                        rotate = 90f,
                        enabled = index > 0,
                        onClick = { viewModel.moveQueueItem(index, index - 1) }
                    )
                    QueueAction(
                        iconRes = R.drawable.ic_arrow_back,
                        description = stringResource(R.string.queue_move_down),
                        rotate = -90f,
                        enabled = index < queue.lastIndex,
                        onClick = { viewModel.moveQueueItem(index, index + 1) }
                    )
                    QueueAction(
                        iconRes = R.drawable.ic_close,
                        description = stringResource(R.string.queue_remove),
                        rotate = 0f,
                        enabled = true,
                        onClick = { viewModel.removeQueueItem(index) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.size(12.dp))
    }
}

@Composable
private fun QueueAction(
    iconRes: Int,
    description: String,
    rotate: Float,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                alpha = if (enabled) 1f else 0.3f
            ),
            modifier = Modifier
                .size(16.dp)
                .then(if (rotate != 0f) Modifier.rotateDegrees(rotate) else Modifier)
        )
    }
}

private fun Modifier.rotateDegrees(degrees: Float): Modifier = this.rotate(degrees)
