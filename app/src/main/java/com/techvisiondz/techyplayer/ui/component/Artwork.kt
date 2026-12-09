package com.techvisiondz.techyplayer.ui.component

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.model.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads and caches album artwork without adding an image-loading dependency.
 * It first asks MediaStore for a thumbnail, then falls back to embedded ID3
 * artwork, and finally to the branded fallback tile.
 */
private object ArtworkCache {
    /** Sized so a full screen of tiles plus the player stays resident. */
    private val cache = object : LruCache<String, ImageBitmap>(40) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = 1
    }

    /** Tracks known to have no artwork, so scrolling never retries them. */
    private val missing = object : LruCache<String, Boolean>(200) {
        override fun sizeOf(key: String, value: Boolean): Int = 1
    }

    fun get(trackId: String): ImageBitmap? = cache.get(trackId)

    fun isMissing(trackId: String): Boolean = missing.get(trackId) == true

    fun put(trackId: String, image: ImageBitmap) {
        cache.put(trackId, image)
    }

    fun putMissing(trackId: String) {
        missing.put(trackId, true)
    }
}

@Composable
fun AlbumArtwork(
    track: AudioTrack,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    contentDescription: String? = null
) {
    val context = LocalContext.current
    val artwork by produceState<ImageBitmap?>(
        initialValue = ArtworkCache.get(track.id),
        key1 = track.id
    ) {
        if (value == null && !ArtworkCache.isMissing(track.id)) {
            value = loadAlbumArtwork(context, track)
            if (value == null) ArtworkCache.putMissing(track.id)
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val image = artwork
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_music_note),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxSize(0.36f)
            )
        }
    }
}

private suspend fun loadAlbumArtwork(context: Context, track: AudioTrack): ImageBitmap? =
    withContext(Dispatchers.IO) {
        ArtworkCache.get(track.id)?.let { return@withContext it }

        val bitmap = runCatching { decodeArtwork(context, track) }.getOrNull()
            ?: return@withContext null
        val image = bitmap.asImageBitmap()
        ArtworkCache.put(track.id, image)
        image
    }

private fun decodeArtwork(context: Context, track: AudioTrack): Bitmap? {
    val resolver = context.contentResolver
    val albumArtUri: Uri? = track.albumArtUri
    val contentUri: Uri? = track.contentUri

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        listOfNotNull(albumArtUri, contentUri).forEach { uri ->
            runCatching {
                resolver.loadThumbnail(uri, Size(THUMBNAIL_SIZE, THUMBNAIL_SIZE), null)
            }.getOrNull()?.let { return it }
        }
    }

    albumArtUri?.let { uri ->
        runCatching {
            resolver.openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream) }
        }.getOrNull()?.let { return it }
    }

    if (contentUri == null) return null

    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, contentUri)
        val embedded = retriever.embeddedPicture
        embedded?.let { decodeSampled(it) }
    } catch (_: Exception) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

private fun decodeSampled(bytes: ByteArray): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    var sampleSize = 1
    while (bounds.outWidth / sampleSize > MAX_ARTWORK_SIZE ||
        bounds.outHeight / sampleSize > MAX_ARTWORK_SIZE
    ) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
}

private const val THUMBNAIL_SIZE = 512
private const val MAX_ARTWORK_SIZE = 768
