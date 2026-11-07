package com.techvisiondz.techyplayer.data

import android.content.Context
import com.techvisiondz.techyplayer.media.model.AudioTrack
import com.techvisiondz.techyplayer.media.model.Lyrics
import com.techvisiondz.techyplayer.media.model.LyricsParser
import com.techvisiondz.techyplayer.media.model.LyricsSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LyricsSearchResult(
    val id: Long,
    val trackName: String,
    val artistName: String,
    val albumName: String,
    val durationSeconds: Int,
    val syncedLyrics: String?,
    val plainLyrics: String?,
    val instrumental: Boolean
) {
    val hasSyncedLyrics: Boolean get() = !syncedLyrics.isNullOrBlank()
}

/**
 * Lyrics provider used by the app.
 *
 * Embedded tags are always preferred. When a track has no embedded lyrics the
 * app queries LRCLIB (https://lrclib.net), a free community lyrics API with a
 * documented public interface. Requests are only made for the currently
 * playing song or for a search the user explicitly starts.
 */
class LyricsRepository(context: Context) {

    private val appContext = context.applicationContext ?: context

    suspend fun loadEmbedded(track: AudioTrack): Lyrics? = withContext(Dispatchers.IO) {
        val text = EmbeddedLyricsReader.read(appContext, track.contentUri) ?: return@withContext null
        LyricsParser.parse(text, LyricsSource.EMBEDDED)
    }

    suspend fun search(title: String, artist: String): List<LyricsSearchResult> =
        withContext(Dispatchers.IO) {
            searchInternal(title, artist)
        }

    suspend fun lyricsFor(result: LyricsSearchResult): Lyrics? = withContext(Dispatchers.Default) {
        result.toLyrics()
    }

    private fun searchInternal(title: String, artist: String): List<LyricsSearchResult> {
        val query = listOf(title.trim(), artist.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
        if (query.isEmpty()) return emptyList()
        val json = get("$BASE_URL/search?q=" + encode(query)) ?: return emptyList()
        val array = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                parseResult(item)?.let { add(it) }
            }
        }
    }

    private fun parseResult(json: JSONObject): LyricsSearchResult? {
        val trackName = json.optString("trackName")
        if (trackName.isBlank()) return null
        return LyricsSearchResult(
            id = json.optLong("id", 0L),
            trackName = trackName,
            artistName = json.optString("artistName"),
            albumName = json.optString("albumName"),
            durationSeconds = json.optInt("duration", 0),
            syncedLyrics = json.optString("syncedLyrics").takeIf { it.isNotBlank() },
            plainLyrics = json.optString("plainLyrics").takeIf { it.isNotBlank() },
            instrumental = json.optBoolean("instrumental", false)
        )
    }

    private fun LyricsSearchResult.toLyrics(): Lyrics? {
        if (instrumental) return null
        val synced = syncedLyrics?.let { LyricsParser.parse(it, LyricsSource.ONLINE) }
        if (synced != null) return synced
        val plain = plainLyrics ?: return null
        return LyricsParser.parse(plain, LyricsSource.ONLINE)
    }

    private fun get(url: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val activeConnection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            connection = activeConnection
            if (activeConnection.responseCode !in 200..299) {
                null
            } else {
                activeConnection.inputStream.bufferedReader().use { it.readText() }
            }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())

    private companion object {
        const val BASE_URL = "https://lrclib.net/api"
        const val CONNECT_TIMEOUT_MS = 10_000
        const val READ_TIMEOUT_MS = 15_000
        const val USER_AGENT =
            "TechyPlayer/1.0.0 (Android; com.techvisiondz.techyplayer)"
    }
}
