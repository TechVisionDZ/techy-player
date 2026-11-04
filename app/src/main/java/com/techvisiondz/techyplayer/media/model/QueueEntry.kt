package com.techvisiondz.techyplayer.media.model

/**
 * A single entry in the Media3 playback queue. [track] is resolved from the
 * local library so artwork and localization stay consistent across screens.
 */
data class QueueEntry(
    val index: Int,
    val mediaId: String,
    val track: AudioTrack?,
    val title: String,
    val artist: String,
    val durationMs: Long
)
