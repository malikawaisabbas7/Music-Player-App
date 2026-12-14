package com.example.localmusicplayer.domain.usecase


import com.example.localmusicplayer.data.model.Music
import com.example.localmusicplayer.data.repository.MusicRepository

class GetLocalMusicUseCase(
    private val MusicRepository: MusicRepository
) {

    suspend operator fun invoke(): List<Music> {
        return MusicRepository.getLocalMusic()
    }
}