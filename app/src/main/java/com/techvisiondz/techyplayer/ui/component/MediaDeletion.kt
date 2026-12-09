package com.techvisiondz.techyplayer.ui.component

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.techvisiondz.techyplayer.data.MediaDeletion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Outcome of a deletion attempt, reported back to the library screen. */
data class MediaDeleteOutcome(
    /** True when at least one file was actually removed. */
    val approved: Boolean,
    /** Number of files the user asked to delete. */
    val requested: Int,
    /** Number of files MediaStore confirmed as gone. */
    val deleted: Int = 0,
    /** True when the user dismissed the platform confirmation. */
    val cancelled: Boolean = false,
    /** True when a legacy write permission is still required. */
    val permissionDenied: Boolean = false
)

/**
 * Composable helper that performs audio/video deletion through the official
 * MediaStore flow. On Android 11+ the system dialog is shown by the platform;
 * on older versions the items are deleted directly after the runtime write
 * permission is granted.
 */
@Composable
fun rememberMediaDeleteAction(
    onResult: (MediaDeleteOutcome) -> Unit
): (List<Uri>) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    var pendingUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    val systemDeleter = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val targets = pendingUris
        pendingUris = emptyList()
        if (result.resultCode != Activity.RESULT_OK) {
            currentOnResult(
                MediaDeleteOutcome(
                    approved = false,
                    requested = targets.size,
                    cancelled = true
                )
            )
        } else {
            scope.launch {
                // RESULT_OK only means the request was granted: verify what is
                // really gone so partial deletions are reported honestly.
                val remaining = withContext(Dispatchers.IO) {
                    MediaDeletion.countRemaining(context, targets)
                }
                val deleted = (targets.size - remaining).coerceAtLeast(0)
                currentOnResult(
                    MediaDeleteOutcome(
                        approved = deleted > 0,
                        requested = targets.size,
                        deleted = deleted
                    )
                )
            }
        }
    }

    fun deleteDirectly(uris: List<Uri>) {
        scope.launch {
            val deleted = withContext(Dispatchers.IO) {
                MediaDeletion.deleteDirectly(context, uris)
            }
            currentOnResult(
                MediaDeleteOutcome(
                    approved = deleted > 0,
                    requested = uris.size,
                    deleted = deleted
                )
            )
        }
    }

    val legacyPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val uris = pendingUris
        pendingUris = emptyList()
        if (granted && uris.isNotEmpty()) {
            deleteDirectly(uris)
        } else {
            currentOnResult(
                MediaDeleteOutcome(
                    approved = false,
                    requested = uris.size,
                    permissionDenied = true
                )
            )
        }
    }

    return remember(context) {
        { uris: List<Uri> ->
            val targets = uris.filter { it.scheme == "content" }.distinct()
            when {
                targets.isEmpty() -> currentOnResult(
                    MediaDeleteOutcome(approved = false, requested = 0)
                )

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                    val sender = MediaDeletion.createDeleteRequest(context, targets)
                    if (sender == null) {
                        currentOnResult(
                            MediaDeleteOutcome(approved = false, requested = targets.size)
                        )
                    } else {
                        pendingUris = targets
                        systemDeleter.launch(
                            IntentSenderRequest.Builder(sender).build()
                        )
                    }
                }

                else -> {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        deleteDirectly(targets)
                    } else {
                        pendingUris = targets
                        legacyPermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                }
            }
        }
    }
}

/** True when the app may offer deletion without extra legacy permissions. */
fun canRequestDeletion(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED

@Suppress("unused")
private fun unusedIntent(): Intent = Intent()
