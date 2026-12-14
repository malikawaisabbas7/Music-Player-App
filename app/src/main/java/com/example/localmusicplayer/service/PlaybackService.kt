
package com.example.localmusicplayer.service

import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.localmusicplayer.R
import com.example.localmusicplayer.data.local.MusicArtworkLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PlaybackService : MediaSessionService() {

    companion object {
        private const val TAG = "MusicPlayback"
    }

    private var mediaSession: MediaSession? = null

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private lateinit var artworkLoader: MusicArtworkLoader

    private var artworkJob: Job? = null

    private val fallbackArtworkBytes: ByteArray by lazy {
        resources.openRawResource(
            R.raw.music_artwork_fallback
        ).use { inputStream ->
            inputStream.readBytes()
        }
    }

    private val playerListener = object : Player.Listener {

        override fun onPlayerError(error: PlaybackException) {
            Log.e(
                TAG,
                "Playback failed: ${error.errorCodeName}",
                error
            )
        }

        override fun onMediaItemTransition(
            mediaItem: androidx.media3.common.MediaItem?,
            reason: Int
        ) {
            loadArtworkForCurrentSong()
        }
    }

    override fun onCreate() {
        super.onCreate()

        artworkLoader = MusicArtworkLoader(this)

        val player = ExoPlayer.Builder(this)
            .build()
            .apply {
                setAudioAttributes(
                    AudioAttributes.DEFAULT,
                    true
                )

                setHandleAudioBecomingNoisy(true)
                addListener(playerListener)
            }

        mediaSession = MediaSession.Builder(
            this,
            player
        ).build()
    }

    private fun loadArtworkForCurrentSong() {
        artworkJob?.cancel()

        val player = mediaSession?.player ?: return
        val mediaItem = player.currentMediaItem ?: return

        val mediaId = mediaItem.mediaId
        val musicUri = mediaItem.localConfiguration?.uri ?: return

        artworkJob = serviceScope.launch {

            val embeddedArtwork =
                artworkLoader.loadEmbeddedArtwork(musicUri)

            val currentItem = player.currentMediaItem ?: return@launch

            // Ignore an old artwork result after a song change.
            if (currentItem.mediaId != mediaId) {
                return@launch
            }

            val artworkBytes =
                embeddedArtwork ?: fallbackArtworkBytes

            val updatedMetadata = currentItem.mediaMetadata
                .buildUpon()
                .setArtworkData(
                    artworkBytes,
                    MediaMetadata.PICTURE_TYPE_FRONT_COVER
                )
                .setArtworkUri(null)
                .build()

            // Update metadata without replacing the playlist.
            player.replaceMediaItem(
                player.currentMediaItemIndex,
                currentItem.buildUpon()
                    .setMediaMetadata(updatedMetadata)
                    .build()
            )
        }
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {

        artworkJob?.cancel()
        serviceScope.cancel()

        mediaSession?.let { session ->
            session.player.removeListener(playerListener)
            session.player.release()
            session.release()
        }

        mediaSession = null

        super.onDestroy()
    }
}
