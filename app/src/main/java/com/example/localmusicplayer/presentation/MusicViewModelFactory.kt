package com.example.localmusicplayer.presentation


import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.localmusicplayer.data.local.MediaStoreDataSource
import com.example.localmusicplayer.data.repository.MusicRepositoryImpl
import com.example.localmusicplayer.domain.usecase.GetLocalMusicUseCase

class MusicViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(MusicViewModel::class.java)) {

            val dataSource = MediaStoreDataSource(context)

            val repository = MusicRepositoryImpl(dataSource)

            val useCase = GetLocalMusicUseCase(repository)

            @Suppress("UNCHECKED_CAST")
            return MusicViewModel(useCase) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}