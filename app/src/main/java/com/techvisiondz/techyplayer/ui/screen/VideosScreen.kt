package com.techvisiondz.techyplayer.ui.screen

import android.Manifest
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.VideoItem
import com.techvisiondz.techyplayer.media.viewmodel.VideoViewModel
import com.techvisiondz.techyplayer.ui.component.EmptyState
import com.techvisiondz.techyplayer.ui.component.LoadingState
import com.techvisiondz.techyplayer.ui.component.PermissionPrompt
import com.techvisiondz.techyplayer.ui.component.ScreenHeader
import com.techvisiondz.techyplayer.ui.component.VideoCard

private enum class VideoSort(@param:StringRes val labelRes: Int) {
    NEWEST(R.string.sort_newest),
    OLDEST(R.string.sort_oldest),
    NAME(R.string.sort_name),
    LONGEST(R.string.sort_longest)
}

@Composable
fun VideosScreen(
    viewModel: VideoViewModel,
    hasVideoPermission: Boolean,
    permissionDenied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayVideo: (List<VideoItem>, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val loadError by viewModel.loadError.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortIndex by rememberSaveable { mutableIntStateOf(0) }
    val sort = VideoSort.entries[sortIndex.coerceIn(0, VideoSort.entries.lastIndex)]

    val visibleVideos = remember(videos, searchQuery, sort) {
        val query = searchQuery.trim()
        val filtered = if (query.isEmpty()) {
            videos
        } else {
            videos.filter { it.title.contains(query, ignoreCase = true) }
        }
        when (sort) {
            VideoSort.NEWEST -> filtered.sortedByDescending { it.dateAddedMs }
            VideoSort.OLDEST -> filtered.sortedBy { it.dateAddedMs }
            VideoSort.NAME -> filtered.sortedBy { it.title.lowercase() }
            VideoSort.LONGEST -> filtered.sortedByDescending { it.durationMs }
        }
    }

    val context = LocalContext.current
    val videoPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_VIDEO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }
    val showRationale = (context as? ComponentActivity)
        ?.shouldShowRequestPermissionRationale(videoPermission) == true

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            ScreenHeader(
                title = stringResource(R.string.videos_title),
                subtitle = if (hasVideoPermission && !isLoading) {
                    pluralStringResource(R.plurals.videos_count, videos.size, videos.size)
                } else {
                    null
                }
            )
            if (hasVideoPermission) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.videos_search_hint)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VideoSort.entries.size) { index ->
                        val option = VideoSort.entries[index]
                        FilterChip(
                            selected = sort == option,
                            onClick = { sortIndex = index },
                            label = { Text(stringResource(option.labelRes)) }
                        )
                    }
                }
            }
        }

        when {
            !hasVideoPermission -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PermissionPrompt(
                        iconRes = R.drawable.ic_video_library,
                        title = stringResource(R.string.video_permission_title),
                        description = stringResource(
                            if (permissionDenied) {
                                R.string.video_permission_denied
                            } else {
                                R.string.video_permission_required
                            }
                        ),
                        actionLabel = stringResource(R.string.retry_permission),
                        onAction = onRequestPermission,
                        showSettingsHint = permissionDenied && !showRationale,
                        settingsLabel = stringResource(R.string.open_app_settings),
                        onOpenSettings = onOpenSettings
                    )
                }
            }

            isLoading -> {
                LoadingState(
                    label = stringResource(R.string.videos_loading),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            loadError && videos.isEmpty() -> {
                EmptyState(
                    iconRes = R.drawable.ic_info,
                    title = stringResource(R.string.video_load_error_title),
                    description = stringResource(R.string.video_load_error_body),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = { viewModel.loadVideos(force = true) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            videos.isEmpty() -> {
                EmptyState(
                    iconRes = R.drawable.ic_video_library,
                    title = stringResource(R.string.no_videos_title),
                    description = stringResource(R.string.no_videos_body),
                    actionLabel = stringResource(R.string.refresh),
                    onAction = { viewModel.loadVideos(force = true) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            visibleVideos.isEmpty() -> {
                EmptyState(
                    iconRes = R.drawable.ic_video_library,
                    title = stringResource(R.string.video_no_results_title),
                    description = stringResource(R.string.video_no_results_body),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 168.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 6.dp,
                        bottom = 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(visibleVideos, key = { _, video -> video.id }) { index, video ->
                        VideoCard(
                            video = video,
                            onClick = { onPlayVideo(visibleVideos, index) }
                        )
                    }
                }
            }
        }
    }
}
