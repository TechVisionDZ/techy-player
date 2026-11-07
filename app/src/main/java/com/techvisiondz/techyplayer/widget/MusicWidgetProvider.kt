package com.techvisiondz.techyplayer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.util.Size
import android.util.SizeF
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.techvisiondz.techyplayer.MainActivity
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.service.PlaybackService
import java.util.concurrent.Executors

/**
 * Home screen music widget. It renders the current Media3 session state and
 * forwards transport taps to the existing playback service through
 * [WidgetActionReceiver], so no second player or service is introduced.
 */
class MusicWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(
                appWidgetId,
                buildIdleViews(context)
            )
        }
        refreshFromService(context)
    }

    companion object {
        private val executor = Executors.newSingleThreadExecutor()

        fun refresh(context: Context, player: Player) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, MusicWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return

            val metadata = player.currentMediaItem?.mediaMetadata
            val title = metadata?.title?.toString().orEmpty()
            val artist = metadata?.artist?.toString().orEmpty()
            val artworkUri = metadata?.artworkUri
            val isPlaying = player.isPlaying
            val hasPrevious = player.hasPreviousMediaItem()
            val hasNext = player.hasNextMediaItem()

            executor.execute {
                val artwork = loadArtwork(appContext, artworkUri)
                val views = buildRemoteViews(
                    appContext,
                    title = title,
                    artist = artist,
                    isPlaying = isPlaying,
                    hasPrevious = hasPrevious,
                    hasNext = hasNext,
                    artwork = artwork
                )
                ids.forEach { manager.updateAppWidget(it, views) }
            }
        }

        fun refreshFromService(context: Context) {
            val appContext = context.applicationContext
            val token = SessionToken(
                appContext,
                ComponentName(appContext, PlaybackService::class.java)
            )
            val future = MediaController.Builder(appContext, token).buildAsync()
            future.addListener({
                val controller = runCatching { future.get() }.getOrNull()
                if (controller != null) {
                    refresh(appContext, controller)
                    controller.release()
                }
            }, ContextCompat.getMainExecutor(appContext))
        }

        private fun buildIdleViews(context: Context): RemoteViews {
            val title = context.getString(R.string.widget_idle_title)
            val subtitle = context.getString(R.string.widget_idle_subtitle)
            return buildRemoteViews(
                context = context,
                title = title,
                artist = subtitle,
                isPlaying = false,
                hasPrevious = false,
                hasNext = false,
                artwork = null
            )
        }

        private fun buildRemoteViews(
            context: Context,
            title: String,
            artist: String,
            isPlaying: Boolean,
            hasPrevious: Boolean,
            hasNext: Boolean,
            artwork: Bitmap?
        ): RemoteViews {
            val small = buildViews(
                context,
                R.layout.widget_music_player,
                title,
                artist,
                isPlaying,
                hasPrevious,
                hasNext,
                artwork
            )
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return small
            val large = buildViews(
                context,
                R.layout.widget_music_player_large,
                title,
                artist,
                isPlaying,
                hasPrevious,
                hasNext,
                artwork
            )
            return RemoteViews(
                mapOf(
                    SizeF(180f, 96f) to small,
                    SizeF(250f, 120f) to small,
                    SizeF(320f, 160f) to large
                )
            )
        }

        private fun buildViews(
            context: Context,
            layoutRes: Int,
            title: String,
            artist: String,
            isPlaying: Boolean,
            hasPrevious: Boolean,
            hasNext: Boolean,
            artwork: Bitmap?
        ): RemoteViews {
            val views = RemoteViews(context.packageName, layoutRes)
            views.setTextViewText(
                R.id.widget_title,
                title.ifBlank { context.getString(R.string.widget_idle_title) }
            )
            views.setTextViewText(
                R.id.widget_artist,
                artist.ifBlank { context.getString(R.string.widget_idle_subtitle) }
            )
            if (artwork != null) {
                views.setImageViewBitmap(R.id.widget_artwork, artwork)
            } else {
                views.setImageViewResource(R.id.widget_artwork, R.drawable.widget_artwork_placeholder)
            }
            views.setImageViewResource(
                R.id.widget_play_pause,
                if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
            )
            listOf(
                R.id.widget_previous,
                R.id.widget_play_pause,
                R.id.widget_next
            ).forEach { id ->
                views.setInt(id, "setColorFilter", Color.WHITE)
            }
            views.setViewVisibility(
                R.id.widget_previous,
                if (hasPrevious) android.view.View.VISIBLE else android.view.View.INVISIBLE
            )
            views.setViewVisibility(
                R.id.widget_next,
                if (hasNext) android.view.View.VISIBLE else android.view.View.INVISIBLE
            )

            views.setOnClickPendingIntent(
                R.id.widget_root,
                activityPendingIntent(context)
            )
            views.setOnClickPendingIntent(
                R.id.widget_previous,
                actionPendingIntent(context, WidgetActionReceiver.ACTION_PREVIOUS, 1)
            )
            views.setOnClickPendingIntent(
                R.id.widget_play_pause,
                actionPendingIntent(context, WidgetActionReceiver.ACTION_TOGGLE, 2)
            )
            views.setOnClickPendingIntent(
                R.id.widget_next,
                actionPendingIntent(context, WidgetActionReceiver.ACTION_NEXT, 3)
            )
            return views
        }

        private fun activityPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                10,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun actionPendingIntent(
            context: Context,
            action: String,
            requestCode: Int
        ): PendingIntent {
            val intent = Intent(context, WidgetActionReceiver::class.java).setAction(action)
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun loadArtwork(context: Context, uri: Uri?): Bitmap? {
            if (uri == null) return null
            val resolver = context.contentResolver
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    resolver.loadThumbnail(uri, Size(256, 256), null)
                }.getOrNull()?.let { return it }
            }
            // Album-art content URIs do not always support loadThumbnail, so
            // fall back to decoding the artwork stream directly.
            return runCatching {
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
    }
}
