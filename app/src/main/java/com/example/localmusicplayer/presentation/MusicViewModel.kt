package com.example.localmusicplayer.presentation


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localmusicplayer.data.model.Music
import com.example.localmusicplayer.domain.usecase.GetLocalMusicUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MusicUiState {
    data object Loading : MusicUiState

    data class Success(
        val music: List<Music>
    ) : MusicUiState

    data object Empty : MusicUiState

    data class Error(
        val message: String
    ) : MusicUiState
}

class MusicViewModel(
    private val getLocalMusicUseCase: GetLocalMusicUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<MusicUiState>(MusicUiState.Loading)

    val uiState: StateFlow<MusicUiState> =
        _uiState.asStateFlow()

    fun loadMusic() {
        viewModelScope.launch {
            _uiState.value = MusicUiState.Loading

            try {
                val songs = getLocalMusicUseCase()

                _uiState.value = if (songs.isEmpty()) {
                    MusicUiState.Empty
                } else {
                    MusicUiState.Success(songs)
                }

            } catch (exception: Exception) {
                _uiState.value = MusicUiState.Error(
                    exception.message ?: "Unable to load music"
                )
            }
        }
    }
}