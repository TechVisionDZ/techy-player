package com.techvisiondz.techyplayer.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.data.LyricsSearchResult
import com.techvisiondz.techyplayer.media.model.Lyrics
import com.techvisiondz.techyplayer.media.model.LyricsParser
import com.techvisiondz.techyplayer.media.model.LyricsSource
import com.techvisiondz.techyplayer.media.viewmodel.LyricsStatus
import com.techvisiondz.techyplayer.media.viewmodel.LyricsUiState
import com.techvisiondz.techyplayer.media.viewmodel.LyricsViewModel
import com.techvisiondz.techyplayer.media.viewmodel.PlaybackViewModel
import com.techvisiondz.techyplayer.ui.component.AlbumArtwork
import com.techvisiondz.techyplayer.ui.component.TechyGroup
import com.techvisiondz.techyplayer.ui.component.TechyIconButton
import com.techvisiondz.techyplayer.ui.component.TechyInlineBar
import com.techvisiondz.techyplayer.ui.component.TechyLoadingState
import com.techvisiondz.techyplayer.ui.component.TechySheet
import com.techvisiondz.techyplayer.ui.component.TechyStatePanel
import com.techvisiondz.techyplayer.ui.theme.LocalTechyBrand
import com.techvisiondz.techyplayer.ui.util.displayNameOrFallback

/**
 * Lyrics experience in the new design language.
 *
 * Synchronized lyrics highlight and scroll with playback and support
 * tap-to-seek; plain lyrics are shown as a calm reading column. Manual online
 * search opens in the shared bottom sheet.
 */
@Composable
fun LyricsScreen(
    playbackViewModel: PlaybackViewModel,
    lyricsViewModel: LyricsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    val currentTrack by playbackViewModel.currentTrack.collectAsStateWithLifecycle()
    val positionMs by playbackViewModel.positionMs.collectAsStateWithLifecycle()
    val lyricsState by lyricsViewModel.state.collectAsStateWithLifecycle()
    var showSearch by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = onBack)
    LaunchedEffect(currentTrack?.id) {
        lyricsViewModel.loadForTrack(currentTrack)
    }

    fun openSearch() {
        lyricsViewModel.clearSearch()
        showSearch = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        brand.heroStart.copy(alpha = 0.18f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TechyInlineBar(
                title = stringResource(R.string.lyrics_title),
                leading = {
                    TechyIconButton(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack
                    )
                },
                actions = {
                    TechyIconButton(
                        icon = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.lyrics_search),
                        onClick = ::openSearch,
                        tint = brand.accent
                    )
                }
            )

            val track = currentTrack
            if (track == null) {
                TechyStatePanel(
                    title = stringResource(R.string.no_song_selected),
                    message = stringResource(R.string.select_song_from_library),
                    icon = painterResource(R.drawable.ic_music_note)
                )
            } else {
                val unknownTitle = stringResource(R.string.unknown_title)
                val unknownArtist = stringResource(R.string.unknown_artist)

                TechyGroup(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArtwork(
                            track = track,
                            modifier = Modifier.size(50.dp),
                            cornerRadius = 14.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title.displayNameOrFallback(unknownTitle),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist.displayNameOrFallback(unknownArtist),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        lyricsState.lyrics?.let { lyrics ->
                            val label = stringResource(
                                if (lyrics.source == LyricsSource.EMBEDDED) {
                                    R.string.lyrics_source_embedded
                                } else {
                                    R.string.lyrics_source_online
                                }
                            )
                            Surface(
                                shape = CircleShape,
                                color = brand.accentSoft,
                                contentColor = brand.accent
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                when (lyricsState.status) {
                    LyricsStatus.IDLE, LyricsStatus.LOADING -> TechyLoadingState(
                        message = stringResource(R.string.lyrics_loading)
                    )

                    LyricsStatus.READY -> {
                        val lyrics = lyricsState.lyrics
                        if (lyrics == null || lyrics.isEmpty) {
                            LyricsMessage(
                                title = stringResource(R.string.lyrics_not_found_title),
                                message = stringResource(R.string.lyrics_not_found_body),
                                onRetry = lyricsViewModel::retry,
                                onSearch = ::openSearch
                            )
                        } else {
                            LyricsContent(
                                lyrics = lyrics,
                                positionMs = positionMs,
                                onSeek = playbackViewModel::seekTo,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    LyricsStatus.NOT_FOUND -> LyricsMessage(
                        title = stringResource(R.string.lyrics_not_found_title),
                        message = stringResource(R.string.lyrics_not_found_body),
                        onRetry = lyricsViewModel::retry,
                        onSearch = ::openSearch
                    )

                    LyricsStatus.ERROR -> LyricsMessage(
                        title = stringResource(R.string.lyrics_error_title),
                        message = stringResource(R.string.lyrics_error_body),
                        onRetry = lyricsViewModel::retry,
                        onSearch = ::openSearch
                    )
                }
            }
        }
    }

    if (showSearch) {
        LyricsSearchSheet(
            state = lyricsState,
            initialTitle = currentTrack?.title.orEmpty(),
            initialArtist = currentTrack?.artist.orEmpty(),
            onSearch = lyricsViewModel::search,
            onSelect = { result ->
                lyricsViewModel.useSearchResult(result)
                showSearch = false
            },
            onDismiss = {
                lyricsViewModel.clearSearch()
                showSearch = false
            }
        )
    }
}

@Composable
private fun LyricsMessage(
    title: String,
    message: String,
    onRetry: () -> Unit,
    onSearch: () -> Unit
) {
    TechyStatePanel(
        title = title,
        message = message,
        icon = painterResource(R.drawable.ic_lyrics),
        primaryLabel = stringResource(R.string.lyrics_search),
        onPrimary = onSearch,
        secondaryLabel = stringResource(R.string.lyrics_retry),
        onSecondary = onRetry
    )
}

@Composable
private fun LyricsContent(
    lyrics: Lyrics,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val brand = LocalTechyBrand.current
    if (lyrics.synced) {
        val listState = rememberLazyListState()
        val currentLine = remember(lyrics, positionMs) {
            lyrics.currentLineIndex(positionMs)
        }
        LaunchedEffect(currentLine) {
            if (currentLine >= 0) {
                listState.animateScrollToItem((currentLine - 2).coerceAtLeast(0))
            }
        }
        LazyColumn(
            state = listState,
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(lyrics.lines) { index, line ->
                val active = index == currentLine
                val textColor by animateColorAsState(
                    targetValue = if (active) {
                        brand.accent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
                    },
                    animationSpec = tween(280),
                    label = "lyricColor"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = line.timeMs != null) {
                            line.timeMs?.let(onSeek)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LyricsParser.formatTimestamp(line.timeMs ?: 0L),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) {
                            brand.accent.copy(alpha = 0.8f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.width(44.dp)
                    )
                    Text(
                        text = line.text.ifBlank { "♪" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (active) 18.sp else 15.sp
                        ),
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = textColor
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
        ) {
            item {
                TechyGroup {
                    Column(modifier = Modifier.padding(20.dp)) {
                        lyrics.lines.forEach { line ->
                            Text(
                                text = line.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun LyricsSearchSheet(
    state: LyricsUiState,
    initialTitle: String,
    initialArtist: String,
    onSearch: (String, String) -> Unit,
    onSelect: (LyricsSearchResult) -> Unit,
    onDismiss: () -> Unit
) {
    var title by rememberSaveable(initialTitle) { mutableStateOf(initialTitle) }
    var artist by rememberSaveable(initialArtist) { mutableStateOf(initialArtist) }
    val brand = LocalTechyBrand.current

    TechySheet(onDismiss = onDismiss, title = stringResource(R.string.lyrics_search_title)) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.lyrics_search_song_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = artist,
                onValueChange = { artist = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.lyrics_search_artist_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = { onSearch(title, artist) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSearching,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = brand.accent)
            ) {
                Text(stringResource(R.string.lyrics_search_action))
            }
            if (state.isSearching) {
                Spacer(modifier = Modifier.height(14.dp))
                CircularProgressIndicator(
                    color = brand.accent,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(26.dp)
                )
            }
            if (!state.isSearching && state.searchAttempted && state.searchResults.isEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.lyrics_no_results),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (state.searchResults.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.lyrics_search_results),
                    style = MaterialTheme.typography.labelLarge,
                    color = brand.accent
                )
                Spacer(modifier = Modifier.height(8.dp))
                state.searchResults.forEach { result ->
                    SearchResultRow(result = result, onClick = { onSelect(result) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    result: LyricsSearchResult,
    onClick: () -> Unit
) {
    val brand = LocalTechyBrand.current
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.trackName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(result.artistName, result.albumName)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (result.hasSyncedLyrics) {
                Spacer(modifier = Modifier.width(10.dp))
                Surface(shape = CircleShape, color = brand.accentSoft) {
                    Text(
                        text = stringResource(R.string.lyrics_synced_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = brand.accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Suppress("unused")
private val unusedColor = Color.Transparent
