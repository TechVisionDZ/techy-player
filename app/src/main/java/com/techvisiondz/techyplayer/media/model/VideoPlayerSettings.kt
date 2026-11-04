package com.techvisiondz.techyplayer.media.model

/**
 * Video-only playback settings. They are stored separately from the audio
 * preferences so the music player keeps its own state untouched.
 */
enum class VideoAspectRatio {
    FIT,
    FILL,
    ZOOM,
    ORIGINAL
}

enum class VideoPlaybackStatus {
    IDLE,
    BUFFERING,
    READY,
    ENDED
}

enum class VideoPlayerNotice {
    SUBTITLE_INVALID,
    SUBTITLE_ADDED,
    POSITION_RESET
}

/** A selectable audio or text track reported by Media3. */
data class VideoTrackOption(
    val id: String,
    val label: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val selected: Boolean,
    val supported: Boolean
)

data class VideoPlayerUiState(
    val isOpen: Boolean = false,
    val status: VideoPlaybackStatus = VideoPlaybackStatus.IDLE,
    val isPlaying: Boolean = false,
    val hasError: Boolean = false,
    val errorCode: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val title: String = "",
    val queueIndex: Int = -1,
    val queueSize: Int = 0,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val pixelWidthHeightRatio: Float = 1f,
    val speed: Float = 1f,
    val aspectRatio: VideoAspectRatio = VideoAspectRatio.FIT,
    val gesturesEnabled: Boolean = true,
    val subtitlesEnabled: Boolean = false,
    val audioTracks: List<VideoTrackOption> = emptyList(),
    val textTracks: List<VideoTrackOption> = emptyList(),
    val audioAutoSelected: Boolean = true,
    val textAutoSelected: Boolean = true,
    val notice: VideoPlayerNotice? = null,
    val noticeId: Long = 0L
)

/** Speeds offered by the player. Kept in one place so the UI and tests agree. */
val VIDEO_SPEED_OPTIONS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
