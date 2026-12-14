
package com.example.localmusicplayer.data.local

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.localmusicplayer.data.model.Music
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaStoreDataSource(
    private val context: Context
) {

    suspend fun getLocalMusic(): List<Music> =
        withContext(Dispatchers.IO) {

            val musicList = mutableListOf<Music>()

            val collection =
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION
            )

            val selection =
                "${MediaStore.Audio.Media.IS_MUSIC} != 0"

            val sortOrder =
                "${MediaStore.Audio.Media.TITLE} ASC"

            context.contentResolver.query(
                collection,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->

                val idColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media._ID
                )

                val titleColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.TITLE
                )

                val artistColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.ARTIST
                )

                val albumColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.ALBUM
                )

                val durationColumn = cursor.getColumnIndexOrThrow(
                    MediaStore.Audio.Media.DURATION
                )

                while (cursor.moveToNext()) {

                    val id = cursor.getLong(idColumn)

                    val contentUri = ContentUris.withAppendedId(
                        collection,
                        id
                    )

                    val title = normalizeMetadata(
                        cursor.getString(titleColumn),
                        "Unknown Title"
                    )

                    val artist = normalizeMetadata(
                        cursor.getString(artistColumn),
                        "Unknown Artist"
                    )

                    val album = normalizeMetadata(
                        cursor.getString(albumColumn),
                        "Unknown Album"
                    )

                    musicList.add(
                        Music(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            duration = cursor.getLong(
                                durationColumn
                            ),
                            contentUri = contentUri,
                            albumArtUri = null
                        )
                    )
                }
            }

            musicList
        }

    private fun normalizeMetadata(
        value: String?,
        fallback: String
    ): String {
        val normalized = value?.trim()

        return normalized
            ?.takeIf {
                it.isNotEmpty() &&
                        !it.equals(
                            "<unknown>",
                            ignoreCase = true
                        ) &&
                        !it.equals(
                            "unknown",
                            ignoreCase = true
                        )
            }
            ?: fallback
    }
}
