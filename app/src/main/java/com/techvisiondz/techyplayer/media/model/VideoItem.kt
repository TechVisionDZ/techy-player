package com.techvisiondz.techyplayer.media.model

import android.net.Uri

/**
 * Lightweight representation of a video discovered in the device media store.
 * The content URI is passed to the video player when the card is selected.
 */
data class VideoItem(
    val id: Long,
    val title: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val dateAddedMs: Long,
    val contentUri: Uri
)
