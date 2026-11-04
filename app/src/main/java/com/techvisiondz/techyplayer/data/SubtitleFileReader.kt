package com.techvisiondz.techyplayer.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

/**
 * Reads a small sample of a SAF document and resolves its display name. Both
 * operations are deliberately defensive: a provider may disappear or return a
 * stream the app cannot read, and that must never crash playback.
 */
object SubtitleFileReader {

    fun readSample(context: Context, uri: Uri, maxChars: Int = 64 * 1024): String? =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).use { reader ->
                    val buffer = CharArray(maxChars)
                    val read = reader.read(buffer)
                    if (read > 0) String(buffer, 0, read) else ""
                }
            }
        }.getOrNull()

    fun displayName(context: Context, uri: Uri): String? {
        val fromProvider = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
        return fromProvider
            ?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
    }
}
