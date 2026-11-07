package com.techvisiondz.techyplayer.media.service

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.techvisiondz.techyplayer.MainActivity
import com.techvisiondz.techyplayer.R
import com.techvisiondz.techyplayer.media.PlaybackCommands
import com.techvisiondz.techyplayer.widget.MusicWidgetProvider

/**
 * Sole owner of the ExoPlayer instance and its audio session.
 *
 * Advanced audio features live here on purpose: the equalizer is attached to
 * the player's real audio session and the sleep timer must keep running while
 * the app is backgrounded. Controllers reach them through custom Media3
 * session commands.
 */
@androidx.annotation.OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var equalizerEngine: EqualizerEngine? = null
    private val handler = Handler(Looper.getMainLooper())
    private var sleepTimerRunnable: Runnable? = null

    override fun onCreate() {
        super.onCreate()

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val audioSessionId = audioManager?.generateAudioSessionId()
            ?: C.AUDIO_SESSION_ID_UNSET

        val player = ExoPlayer.Builder(this).build()
        if (audioSessionId > 0) {
            player.setAudioSessionId(audioSessionId)
        }

        PlaybackNotifications.ensureChannel(this)
        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(PlaybackNotifications.CHANNEL_ID)
            .setChannelName(R.string.notification_channel_name)
            .setNotificationId(PlaybackNotifications.NOTIFICATION_ID)
            .build()
            .apply { setSmallIcon(R.drawable.ic_music_note_light) }
        setMediaNotificationProvider(notificationProvider)

        val engine = EqualizerEngine(this)
        if (audioSessionId > 0) {
            engine.attach(audioSessionId)
        }
        equalizerEngine = engine

        // Output route changes can replace the audio session. Re-attach the
        // effect to the new session so the equalizer never controls a stale one.
        player.addAnalyticsListener(object : AnalyticsListener {
            override fun onAudioSessionIdChanged(
                eventTime: AnalyticsListener.EventTime,
                audioSessionId: Int
            ) {
                engine.attach(audioSessionId)
            }
        })

        // Some devices only allow the effect once an output track exists. Retry
        // attaching when playback becomes ready instead of giving up on failure.
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    engine.attach(player.audioSessionId)
                }
            }

            override fun onEvents(player: Player, events: Player.Events) {
                MusicWidgetProvider.refresh(this@PlaybackService, player)
            }
        })

        val sessionActivity = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setCallback(SessionCallback())
            .setSessionActivity(sessionActivity)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onDestroy() {
        cancelSleepTimer()
        equalizerEngine?.release()
        equalizerEngine = null
        mediaSession?.let { session ->
            session.player.release()
            session.release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private inner class SessionCallback : MediaSession.Callback {

        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            val availableCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS
                .buildUpon()
                .addSessionCommands(
                    PlaybackCommands.sessionCommands.map {
                        SessionCommand(it, Bundle.EMPTY)
                    }
                )
                .build()
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(availableCommands)
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {
            val extras = when (customCommand.customAction) {
                PlaybackCommands.EQUALIZER_QUERY -> equalizerEngine?.snapshot()
                    ?: unsupportedEqualizer()

                PlaybackCommands.EQUALIZER_SET_ENABLED -> {
                    equalizerEngine?.setEnabled(args.getBoolean(PlaybackCommands.ARG_ENABLED))
                    equalizerEngine?.snapshot() ?: unsupportedEqualizer()
                }

                PlaybackCommands.EQUALIZER_SET_BAND -> {
                    equalizerEngine?.setBandLevel(
                        args.getInt(PlaybackCommands.ARG_BAND_INDEX),
                        args.getInt(PlaybackCommands.ARG_BAND_LEVEL_MB)
                    )
                    equalizerEngine?.snapshot() ?: unsupportedEqualizer()
                }

                PlaybackCommands.EQUALIZER_SET_PRESET -> {
                    equalizerEngine?.setPreset(args.getInt(PlaybackCommands.ARG_PRESET_INDEX))
                    equalizerEngine?.snapshot() ?: unsupportedEqualizer()
                }

                PlaybackCommands.SLEEP_TIMER_SET -> {
                    startSleepTimer(args.getLong(PlaybackCommands.ARG_DURATION_MS))
                    Bundle.EMPTY
                }

                PlaybackCommands.SLEEP_TIMER_CANCEL -> {
                    cancelSleepTimer()
                    Bundle.EMPTY
                }

                else -> return Futures.immediateFuture(
                    SessionResult(SessionError.ERROR_NOT_SUPPORTED)
                )
            }
            return Futures.immediateFuture(
                SessionResult(SessionResult.RESULT_SUCCESS, extras)
            )
        }
    }

    /**
     * A single pending runnable is the only timer; starting a new one replaces
     * the previous timer instead of stacking duplicates.
     */
    private fun startSleepTimer(durationMs: Long) {
        cancelSleepTimer()
        if (durationMs <= 0L) return
        val runnable = Runnable {
            sleepTimerRunnable = null
            mediaSession?.player?.pause()
            Log.d(TAG, "Sleep timer expired; playback paused")
        }
        sleepTimerRunnable = runnable
        handler.postDelayed(runnable, durationMs)
    }

    private fun cancelSleepTimer() {
        sleepTimerRunnable?.let(handler::removeCallbacks)
        sleepTimerRunnable = null
    }

    private fun unsupportedEqualizer(): Bundle = Bundle().apply {
        putBoolean(PlaybackCommands.RESULT_SUPPORTED, false)
    }

    private companion object {
        const val TAG = "PlaybackService"
    }
}
