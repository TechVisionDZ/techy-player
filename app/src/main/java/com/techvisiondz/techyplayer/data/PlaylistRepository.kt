package com.techvisiondz.techyplayer.data

import android.content.Context
import java.util.UUID

/**
 * Local-only playlist storage backed by SharedPreferences. Playlists reference
 * MediaStore item ids, so entries that disappear from the device are filtered
 * from the UI instead of leaving stale metadata behind.
 *
 * The repository is used for both audio and video playlists; [storeName]
 * selects the independent preference file.
 */
class PlaylistRepository(
    context: Context,
    storeName: String = AUDIO_STORE
) {

    private val preferences = (context.applicationContext ?: context)
        .getSharedPreferences(storeName, Context.MODE_PRIVATE)

    fun getPlaylists(): List<Playlist> =
        PlaylistCodec.decode(preferences.getString(KEY_PLAYLISTS, null))
            .sortedBy { it.createdAtMs }

    fun createPlaylist(name: String): Playlist? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return null
        val playlists = getPlaylists().toMutableList()
        val playlist = Playlist(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            trackIds = emptyList(),
            createdAtMs = System.currentTimeMillis()
        )
        playlists.add(playlist)
        save(playlists)
        return playlist
    }

    fun renamePlaylist(playlistId: String, name: String): List<Playlist> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return getPlaylists()
        return update(playlistId) { it.copy(name = trimmed) }
    }

    fun deletePlaylist(playlistId: String): List<Playlist> {
        val remaining = getPlaylists().filterNot { it.id == playlistId }
        save(remaining)
        return remaining
    }

    fun addTrack(playlistId: String, trackId: String): List<Playlist> =
        addTracks(playlistId, listOf(trackId))

    fun addTracks(playlistId: String, trackIds: List<String>): List<Playlist> =
        update(playlistId) { playlist ->
            val merged = (playlist.trackIds + trackIds).distinct()
            if (merged.size == playlist.trackIds.size) {
                playlist
            } else {
                playlist.copy(trackIds = merged)
            }
        }

    fun removeTrack(playlistId: String, trackId: String): List<Playlist> =
        update(playlistId) { playlist ->
            playlist.copy(trackIds = playlist.trackIds - trackId)
        }

    private fun update(
        playlistId: String,
        transform: (Playlist) -> Playlist
    ): List<Playlist> {
        val playlists = getPlaylists().map { playlist ->
            if (playlist.id == playlistId) transform(playlist) else playlist
        }
        save(playlists)
        return playlists
    }

    private fun save(playlists: List<Playlist>) {
        preferences.edit()
            .putString(KEY_PLAYLISTS, PlaylistCodec.encode(playlists))
            .apply()
    }

    companion object {
        const val AUDIO_STORE = "techy_player_playlists"
        const val VIDEO_STORE = "techy_player_video_playlists"
        private const val KEY_PLAYLISTS = "playlists"
    }
}
