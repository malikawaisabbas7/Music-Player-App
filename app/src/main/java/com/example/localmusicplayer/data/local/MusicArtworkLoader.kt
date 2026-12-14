package com.example.localmusicplayer.data.local

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MusicArtworkLoader(
    context: Context
) {

    companion object {
        private const val TAG = "MusicArtworkLoader"
    }

    private val appContext = context.applicationContext

    suspend fun loadEmbeddedArtwork(
        musicUri: Uri
    ): ByteArray? = withContext(Dispatchers.IO) {

        val retriever = MediaMetadataRetriever()

        try {
            retriever.setDataSource(
                appContext,
                musicUri
            )

            retriever.embeddedPicture

        } catch (exception: Exception) {
            Log.w(
                TAG,
                "Unable to load embedded artwork: $musicUri",
                exception
            )

            null

        } finally {
            try {
                retriever.release()
            } catch (exception: Exception) {
                Log.w(
                    TAG,
                    "Unable to release metadata retriever",
                    exception
                )
            }
        }
    }
}
