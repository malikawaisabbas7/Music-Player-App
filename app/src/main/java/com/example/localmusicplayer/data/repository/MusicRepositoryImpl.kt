package com.example.localmusicplayer.data.repository

import com.example.localmusicplayer.data.local.MediaStoreDataSource
import com.example.localmusicplayer.data.model.Music

class MusicRepositoryImpl(
    private val mediaStoreDataSource: MediaStoreDataSource
) : MusicRepository {

    override suspend fun getLocalMusic(): List<Music> {
        return mediaStoreDataSource.getLocalMusic()
    }
}