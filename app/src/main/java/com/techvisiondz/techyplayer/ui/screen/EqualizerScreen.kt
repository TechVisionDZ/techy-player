package com.techvisiondz.techyplayer.ui.screen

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.PlaybackCommands
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.TechyBackground
import com.techvisiondz.techyplayer.ui.component.TechyDivider
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconBadge
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyInlineBar
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.formatBandFrequency
import com.techvisiondz.techyplayer.ui.util.formatBandLevelDb

/**
 * Equalizer screen: an enable switch, horizontally scrolling presets and one
 * slider per frequency band, all rendered with the new card and control style.
 */
@Composable
fun EqualizerScreen(
    viewModel: PlaybackViewModel,
    onBack: () -> Unit
) {
    val brand = LocalTechyBrand.current
    val state by viewModel.equalizerState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.refreshEqualizer()
    }

    TechyBackground(accentAlpha = 0.08f) {
        Column(modifier = Modifier.fillMaxSize()) {
            TechyInlineBar(
                title = stringResource(R.string.equalizer_title),
                leading = {
                    TechyIconButton(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                }
            )

            when {
                !state.queried -> Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = brand.accent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.equalizer_loading),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                !state.supported -> TechyStatePanel(
                    title = stringResource(R.string.equalizer_unavailable_title),
                    message = stringResource(R.string.equalizer_unavailable_body),
                    icon = painterResource(R.drawable.ic_equalizer)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 26.dp)
                ) {
                    item {
                        TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TechyIconBadge(painter = painterResource(R.drawable.ic_equalizer))
                                Spacer(modifier = Modifier.width(13.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.equalizer_enable),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.equalizer_enable_description),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = state.enabled,
                                    onCheckedChange = { viewModel.setEqualizerEnabled(it) }
                                )
                            }
                            TechyDivider(startIndent = 16.dp)
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.equalizer_presets),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    itemsIndexed(state.presets) { index, preset ->
                                        val selected = state.presetIndex == index &&
                                            state.presetIndex != PlaybackCommands.CUSTOM_PRESET
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) {
                                                        brand.accent
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceContainerHighest
                                                    }
                                                )
                                                .clickable(enabled = state.enabled) {
                                                    viewModel.setEqualizerPreset(index)
                                                }
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = preset,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) {
                                                    androidx.compose.ui.graphics.Color.White
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = stringResource(R.string.equalizer_custom_tuning),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(start = 22.dp, top = 24.dp, bottom = 10.dp)
                        )
                    }

                    item {
                        val range = state.minLevelMb.toFloat()..state.maxLevelMb.toFloat()
                        TechyGroup(modifier = Modifier.padding(horizontal = 16.dp)) {
                            state.bands.forEachIndexed { index, band ->
                                val description = stringResource(
                                    R.string.equalizer_band_content_description,
                                    formatBandFrequency(band.centerMhz)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatBandFrequency(band.centerMhz),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(58.dp)
                                    )
                                    Slider(
                                        value = band.levelMb.toFloat().coerceIn(range),
                                        onValueChange = {
                                            viewModel.setEqualizerBandLevel(index, it.toInt())
                                        },
                                        valueRange = range,
                                        enabled = state.enabled,
                                        colors = SliderDefaults.colors(
                                            thumbColor = brand.accent,
                                            activeTrackColor = brand.accent,
                                            inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 6.dp)
                                            .semanticsDescription(description)
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.equalizer_level_db,
                                            formatBandLevelDb(band.levelMb)
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(52.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                                    )
                                }
                                if (index != state.bands.lastIndex) {
                                    TechyDivider(startIndent = 16.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.semanticsDescription(description: String): Modifier =
    this.semantics {
        contentDescription = description
    }
