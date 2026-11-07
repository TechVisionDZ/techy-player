package com.techvisiondz.techyplayer.widget

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.techvisiondz.techyplayer.media.service.PlaybackService
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Receives widget transport taps and forwards them to the Media3 session.
 * A short-lived MediaController is used so the widget does not need to keep a
 * second player alive. The controller connects to the same PlaybackService.
 */
class WidgetActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != ACTION_PREVIOUS && action != ACTION_TOGGLE && action != ACTION_NEXT) {
            return
        }

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        val handler = Handler(Looper.getMainLooper())
        val finished = AtomicBoolean(false)
        val token = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )
        val future = MediaController.Builder(appContext, token).buildAsync()
        var controller: MediaController? = null

        fun finish() {
            if (!finished.compareAndSet(false, true)) return
            handler.removeCallbacksAndMessages(null)
            if (controller == null && !future.isDone) {
                MediaController.releaseFuture(future)
            }
            pendingResult.finish()
        }

        // Never hold the broadcast receiver longer than Android allows.
        handler.postDelayed({ finish() }, 5_000L)

        future.addListener({
            controller = runCatching { future.get() }.getOrNull()
            controller?.let { player ->
                when (action) {
                    ACTION_TOGGLE -> {
                        if (player.isPlaying || player.playWhenReady) player.pause() else player.play()
                    }
                    ACTION_NEXT -> {
                        if (player.hasNextMediaItem()) player.seekToNextMediaItem()
                    }
                    ACTION_PREVIOUS -> {
                        if (player.currentPosition > 3_000L || !player.hasPreviousMediaItem()) {
                            player.seekTo(0L)
                        } else {
                            player.seekToPreviousMediaItem()
                        }
                    }
                }
                player.release()
                controller = null
            }
            finish()
        }, ContextCompat.getMainExecutor(appContext))
    }

    companion object {
        const val ACTION_PREVIOUS = "com.techvisiondz.techyplayer.action.WIDGET_PREVIOUS"
        const val ACTION_TOGGLE = "com.techvisiondz.techyplayer.action.WIDGET_TOGGLE"
        const val ACTION_NEXT = "com.techvisiondz.techyplayer.action.WIDGET_NEXT"
    }
}
