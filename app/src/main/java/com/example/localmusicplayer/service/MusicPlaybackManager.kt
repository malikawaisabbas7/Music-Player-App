package com.example.localmusicplayer.service

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.localmusicplayer.R
import com.example.localmusicplayer.data.model.Music
import com.google.common.util.concurrent.ListenableFuture
import com.example.localmusicplayer.presentation.MusicTitleFormatter
class MusicPlaybackManager(
    context: Context
) {

    companion object {
        private const val SEEK_INTERVAL_MS = 10_000L
        private const val UNKNOWN_ARTIST = "Unknown Artist"
    }

    private val appContext = context.applicationContext

    private var controller: MediaController? = null

    private var controllerFuture: ListenableFuture<MediaController>? = null

    private val fallbackArtworkUri: Uri by lazy {
        Uri.parse(
            "android.resource://${appContext.packageName}/${R.raw.music_artwork_fallback}"
        )
    }

    fun connect(
        onConnected: (MediaController) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        if (controllerFuture != null) return

        val sessionToken = SessionToken(
            appContext,
            ComponentName(
                appContext,
                PlaybackService::class.java
            )
        )

        val future = MediaController.Builder(
            appContext,
            sessionToken
        ).buildAsync()

        controllerFuture = future

        future.addListener(
            {
                // Ignore callbacks from a previous connection.
                if (controllerFuture !== future) {
                    return@addListener
                }

                try {
                    val connectedController = future.get()

                    if (controllerFuture !== future) {
                        return@addListener
                    }

                    controller = connectedController
                    onConnected(connectedController)

                } catch (exception: Exception) {

                    if (controllerFuture === future) {
                        controllerFuture = null
                        onError(exception)
                    }
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    fun playMusic(
        musicList: List<Music>,
        selectedIndex: Int
    ) {
        val player = controller ?: return

        if (musicList.isEmpty()) return
        if (selectedIndex !in musicList.indices) return

        val mediaItems = musicList.map { music ->
            createMediaItem(music)
        }

        player.setMediaItems(
            mediaItems,
            selectedIndex,
            0L
        )

        player.prepare()
        player.play()
    }


    private fun createMediaItem(music: Music): MediaItem {

        val artistName = music.artist
            .takeUnless {
                it.isBlank() ||
                        it.equals("<unknown>", ignoreCase = true) ||
                        it.equals("unknown", ignoreCase = true)
            }
            ?: UNKNOWN_ARTIST

        val metadata = MediaMetadata.Builder()
            .setTitle(
                MusicTitleFormatter.format(music.title)
            )
            .setArtist(artistName)
            .setAlbumTitle(music.album)
            .setArtworkData(
                fallbackArtworkBytes,
                MediaMetadata.PICTURE_TYPE_FRONT_COVER
            )
            .build()

        return MediaItem.Builder()
            .setMediaId(music.id.toString())
            .setUri(music.contentUri)
            .setMediaMetadata(metadata)
            .build()
    }


    private val fallbackArtworkBytes: ByteArray by lazy {
        appContext.resources.openRawResource(
            R.raw.music_artwork_fallback
        ).use { inputStream ->
            inputStream.readBytes()
        }
    }

    fun playPause() {
        val player = controller ?: return

        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun playNext() {
        controller?.seekToNextMediaItem()
    }

    fun playPrevious() {
        controller?.seekToPreviousMediaItem()
    }

    fun seekTo(position: Long) {
        controller?.seekTo(
            position.coerceAtLeast(0L)
        )
    }

    fun skipForward10Seconds() {
        val player = controller ?: return

        val newPosition =
            player.currentPosition + SEEK_INTERVAL_MS

        val duration = player.duration

        val targetPosition = if (duration > 0L) {
            newPosition.coerceAtMost(duration)
        } else {
            newPosition
        }

        player.seekTo(targetPosition)
    }

    fun skipBackward10Seconds() {
        val player = controller ?: return

        val targetPosition =
            (player.currentPosition - SEEK_INTERVAL_MS)
                .coerceAtLeast(0L)

        player.seekTo(targetPosition)
    }

    fun getCurrentPosition(): Long {
        return controller?.currentPosition ?: 0L
    }

    fun getDuration(): Long {
        return controller?.duration ?: 0L
    }

    fun getController(): MediaController? {
        return controller
    }

    fun release() {
        // Invalidate callbacks before releasing.
        val future = controllerFuture

        controllerFuture = null
        controller = null

        if (future != null) {
            MediaController.releaseFuture(future)
        }
    }
}
