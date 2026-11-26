package com.nurquran.core.player

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class QuranPlaybackService : MediaSessionService() {

    @Inject lateinit var audioController: QuranAudioController

    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var delayedPlayJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        val exoPlayer = ExoPlayer.Builder(this).build().apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    audioController.updatePlayingStatus(isPlaying)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        audioController.onCurrentAyahCompleted()
                    }
                }
            })
        }
        player = exoPlayer
        mediaSession = MediaSession.Builder(this, exoPlayer).build()

        audioController.onPlayAyahRequest = { ayah, pauseMs ->
            delayedPlayJob?.cancel()
            delayedPlayJob = serviceScope.launch {
                if (pauseMs > 0L) delay(pauseMs)
                val localFile = File(filesDir, "audio/${ayah.surahNumber}/${ayah.ayahNumber}.mp3")
                val uri = if (localFile.exists() && localFile.length() > 0L) {
                    Uri.fromFile(localFile)
                } else {
                    Uri.parse(ayah.audioUrl)
                }

                val mediaItem = MediaItem.Builder()
                    .setUri(uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle("Sure ${ayah.surahNumber} • Ayet ${ayah.ayahNumber}")
                            .setArtist("Nur Kur'an")
                            .build()
                    )
                    .build()

                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
                exoPlayer.play()
            }
        }

        audioController.onPauseToggleRequest = {
            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
            } else {
                exoPlayer.play()
            }
        }

        audioController.onStopRequest = {
            delayedPlayJob?.cancel()
            exoPlayer.stop()
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        serviceScope.cancel()
        mediaSession?.release()
        player?.release()
        super.onDestroy()
    }
}