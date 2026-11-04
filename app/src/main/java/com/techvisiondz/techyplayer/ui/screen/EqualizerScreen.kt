package com.techvisiondz.techyplayer.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.EqualizerBand
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.EmptyState
import com.techvisiondz.techyplayer.ui.component.LoadingState
import com.techvisiondz.techyplayer.ui.util.formatBandFrequency
import com.techvisiondz.techyplayer.ui.util.formatBandLevelDb
import kotlin.math.roundToInt

/**
 * Full-screen equalizer overlay. The actual effect lives in PlaybackService;
 * this screen only observes a snapshot and sends session commands.
 */
@Composable
fun EqualizerScreen(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.equalizerState.collectAsStateWithLifecycle()

    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) {
        viewModel.refreshEqualizer()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
            Text(
                text = stringResource(R.string.equalizer_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        when {
            !state.queried -> {
                LoadingState(
                    label = stringResource(R.string.equalizer_loading),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            !state.supported -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        iconRes = R.drawable.ic_equalizer,
                        title = stringResource(R.string.equalizer_unavailable_title),
                        description = stringResource(R.string.equalizer_unavailable_body),
                        actionLabel = stringResource(R.string.refresh),
                        onAction = viewModel::refreshEqualizer
                    )
                }
            }

            else -> {
                EqualizerContent(
                    enabled = state.enabled,
                    bands = state.bands,
                    presets = state.presets,
                    presetIndex = state.presetIndex,
                    minLevelMb = state.minLevelMb,
                    maxLevelMb = state.maxLevelMb,
                    onEnabledChange = viewModel::setEqualizerEnabled,
                    onPresetSelected = viewModel::setEqualizerPreset,
                    onBandLevelCommitted = viewModel::setEqualizerBandLevel
                )
            }
        }
    }
}

@Composable
private fun EqualizerContent(
    enabled: Boolean,
    bands: List<EqualizerBand>,
    presets: List<String>,
    presetIndex: Int,
    minLevelMb: Int,
    maxLevelMb: Int,
    onEnabledChange: (Boolean) -> Unit,
    onPresetSelected: (Int) -> Unit,
    onBandLevelCommitted: (Int, Int) -> Unit
) {
    var localLevels by remember(bands) {
        mutableStateOf(bands.associate { it.index to it.levelMb })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.shapes.medium
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_equalizer),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.equalizer_enable),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = stringResource(R.string.equalizer_enable_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            }
        }

        if (presets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.equalizer_presets),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(presets) { index, preset ->
                    FilterChip(
                        selected = presetIndex == index,
                        onClick = { onPresetSelected(index) },
                        label = { Text(preset) }
                    )
                }
            }
            if (presetIndex == -1) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.equalizer_custom_tuning),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        bands.forEach { band ->
            EqualizerBandSlider(
                band = band,
                levelMb = localLevels[band.index] ?: band.levelMb,
                minLevelMb = minLevelMb,
                maxLevelMb = maxLevelMb,
                onLevelChange = { level ->
                    localLevels = localLevels + (band.index to level)
                },
                onLevelChangeFinished = {
                    onBandLevelCommitted(
                        band.index,
                        localLevels[band.index] ?: band.levelMb
                    )
                }
            )
        }
    }
}

@Composable
private fun EqualizerBandSlider(
    band: EqualizerBand,
    levelMb: Int,
    minLevelMb: Int,
    maxLevelMb: Int,
    onLevelChange: (Int) -> Unit,
    onLevelChangeFinished: () -> Unit
) {
    val label = formatBandFrequency(band.centerMhz)
    val bandDescription = stringResource(R.string.equalizer_band_content_description, label)
    val rangeStart = minLevelMb.toFloat()
    val rangeEnd = maxLevelMb.toFloat().takeIf { it > rangeStart } ?: (rangeStart + 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(
                    R.string.equalizer_level_db,
                    formatBandLevelDb(levelMb)
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = levelMb.toFloat().coerceIn(rangeStart, rangeEnd),
            onValueChange = { onLevelChange(it.roundToInt()) },
            onValueChangeFinished = onLevelChangeFinished,
            valueRange = rangeStart..rangeEnd,
            modifier = Modifier.semantics {
                contentDescription = bandDescription
            }
        )
    }
}
