package com.techvisiondz.techyplayer.data

import android.content.ContentResolver
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log

/**
 * Media deletion built exclusively on Android's official media management
 * APIs.
 *
 * - Android 11 (API 30) and newer: the platform shows its own confirmation
 *   dialog through [MediaStore.createDeleteRequest]. The app can never bypass
 *   that prompt and only the user can approve the deletion.
 * - Android 10 and older: [ContentResolver.delete] on the MediaStore item,
 *   which requires the legacy write permission (declared with a max SDK of 29).
 *
 * Only the exact content URIs collected from MediaStore are ever touched, so
 * unrelated files can never be removed.
 */
object MediaDeletion {

    /** True when the platform requires its own confirmation sheet for deletion. */
    val requiresSystemConfirmation: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R

    /**
     * Builds the platform delete request for [uris]. Returns null on versions
     * that delete directly or when the request cannot be created.
     */
    fun createDeleteRequest(context: Context, uris: List<Uri>): IntentSender? {
        if (uris.isEmpty()) return null
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return runCatching {
            MediaStore.createDeleteRequest(context.contentResolver, uris).intentSender
        }.onFailure {
            Log.w(TAG, "Unable to create a MediaStore delete request", it)
        }.getOrNull()
    }

    /**
     * Deletes the given items directly. Only used on API levels where the
     * platform does not provide a confirmation flow. Returns the number of
     * successfully removed items.
     */
    fun deleteDirectly(context: Context, uris: List<Uri>): Int {
        if (uris.isEmpty()) return 0
        var deleted = 0
        uris.forEach { uri ->
            val removed = runCatching {
                context.contentResolver.delete(uri, null, null)
            }.onFailure {
                Log.w(TAG, "Unable to delete $uri", it)
            }.getOrDefault(0)
            if (removed > 0) deleted++
        }
        return deleted
    }

    /**
     * Counts how many of [uris] still exist after a delete request. The
     * platform can delete only part of a request, so success is verified
     * against MediaStore instead of trusting the result code alone.
     */
    fun countRemaining(context: Context, uris: List<Uri>): Int {
        if (uris.isEmpty()) return 0
        return uris.count { uri ->
            runCatching {
                context.contentResolver.query(
                    uri,
                    arrayOf(MediaStore.MediaColumns._ID),
                    null,
                    null,
                    null
                )?.use { cursor -> cursor.moveToFirst() } ?: false
            }.getOrDefault(false)
        }
    }

    private const val TAG = "MediaDeletion"
}
