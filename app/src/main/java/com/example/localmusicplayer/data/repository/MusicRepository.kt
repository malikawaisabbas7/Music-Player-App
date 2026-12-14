package com.example.localmusicplayer.data.repository


import com.example.localmusicplayer.data.model.Music

interface MusicRepository {
    suspend fun getLocalMusic(): List<Music>
}