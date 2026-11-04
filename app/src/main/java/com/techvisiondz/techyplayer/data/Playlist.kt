package com.techvisiondz.techyplayer.data

/**
 * A local playlist. Only track ids are stored so the playlist always reflects
 * the current contents of the device media library.
 */
data class Playlist(
    val id: String,
    val name: String,
    val trackIds: List<String>,
    val createdAtMs: Long
) {
    val trackCount: Int get() = trackIds.size
}
